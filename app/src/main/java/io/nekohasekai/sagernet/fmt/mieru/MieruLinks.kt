package io.nekohasekai.sagernet.fmt.mieru

import okio.ByteString.Companion.decodeBase64
import java.io.InputStream
import com.google.protobuf.DescriptorProtos.FileDescriptorSet
import com.google.protobuf.Descriptors.Descriptor
import com.google.protobuf.Descriptors.FileDescriptor
import com.google.protobuf.DynamicMessage
import com.google.protobuf.util.JsonFormat
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.SagerNet
import okhttp3.HttpUrl.Companion.toHttpUrl
import org.json.JSONArray
import org.json.JSONObject

// Descriptor set generated with protoc --include_imports from mieru's
// pkg/appctl/proto/clientcfg.proto and base.proto (github.com/enfein/mieru).
private val schema by lazy {
    SagerNet.application.resources.openRawResource(R.raw.mieru_schema).use(::loadMieruSchema)
}

internal fun loadMieruSchema(input: InputStream): Map<String, Descriptor> {
    val files = mutableMapOf<String, FileDescriptor>()
    FileDescriptorSet.parseFrom(input).fileList.forEach { file ->
        files[file.name] = FileDescriptor.buildFrom(file, file.dependencyList.map(files::getValue).toTypedArray())
    }
    return files.values.flatMap { it.messageTypes }.associateBy { it.name }
}

private fun decodeMessage(schema: Map<String, Descriptor>, type: String, encoded: String): JSONObject {
    require(encoded.length <= 2_000_000)
    val bytes = requireNotNull(encoded.decodeBase64()).toByteArray()
    val message = DynamicMessage.parseFrom(schema.getValue(type), bytes)
    return JSONObject(JsonFormat.printer().print(message))
}

private fun simpleProfile(link: String, schema: Map<String, Descriptor>): JSONObject {
    val url = ("https://" + link.substringAfter("://")).toHttpUrl()
    val ports = url.queryParameterValues("port")
    val protocols = url.queryParameterValues("protocol")
    require(ports.isNotEmpty() && ports.size == protocols.size)
    val bindings = JSONArray()
    ports.forEachIndexed { i, port ->
        bindings.put(JSONObject().apply {
            put("protocol", protocols[i])
            if (port?.contains('-') == true) put("portRange", port) else put("port", port?.toInt())
        })
    }
    return JSONObject().apply {
        put("profileName", url.queryParameter("profile"))
        put("user", JSONObject().put("name", url.username).put("password", url.password))
        put("servers", JSONArray().put(JSONObject().put("domainName", url.host).put("portBindings", bindings)))
        url.queryParameter("mtu")?.let { put("mtu", it.toInt()) }
        url.queryParameter("multiplexing")?.let { put("multiplexing", JSONObject().put("level", it)) }
        url.queryParameter("handshake-mode")?.let { put("handshakeMode", it) }
        url.queryParameter("traffic-pattern")?.let { put("trafficPattern", decodeMessage(schema, "TrafficPattern", it)) }
    }
}

fun parseMieru(link: String): List<MieruBean> = parseMieru(link, schema)

internal fun parseMieru(link: String, schema: Map<String, Descriptor>): List<MieruBean> {
    val profiles = if (link.startsWith("mierus://", true)) JSONArray().put(simpleProfile(link, schema))
        else decodeMessage(schema, "ClientConfig", link.substringAfter("://")).getJSONArray("profiles")
    return buildList {
        for (i in 0 until profiles.length()) {
            val profile = profiles.getJSONObject(i)
            val user = profile.getJSONObject("user")
            val servers = profile.getJSONArray("servers")
            val options = JSONObject()
            for (key in listOf("multiplexing", "handshakeMode", "trafficPattern", "dialer")) {
                if (profile.has(key)) options.put(key, profile.get(key))
            }
            for (j in 0 until servers.length()) {
                val server = servers.getJSONObject(j)
                val address = server.optString("domainName").ifBlank { server.getString("ipAddress") }
                val bindings = server.getJSONArray("portBindings")
                for (k in 0 until bindings.length()) {
                    val binding = bindings.getJSONObject(k)
                    val range = binding.optString("portRange")
                    val ports = if (range.isEmpty()) listOf(binding.getInt("port"))
                        else range.split('-').map(String::toInt).also { require(it.size == 2 && it.first() <= it.last()) }
                    require(ports.all { it in 1..65535 })
                    add(MieruBean().apply {
                        serverAddress = address.also { require(it.isNotBlank()) }
                        serverPort = ports.first()
                        portRange = range
                        protocol = binding.getString("protocol").also { require(it == "TCP" || it == "UDP") }
                        username = user.getString("name").also { require(it.isNotEmpty()) }
                        password = user.getString("password").also { require(it.isNotEmpty()) }
                        mtu = profile.optInt("mtu", 1400)
                        name = profile.getString("profileName")
                        if (servers.length() > 1 || bindings.length() > 1) name += " · $address:$serverPort/$protocol"
                        profileOptions = options.toString()
                    })
                }
            }
        }
    }
}
