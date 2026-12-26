package com.neverlose.android.fmt.v2ray

import com.neverlose.android.group.RawUpdater
import com.neverlose.android.database.ProxyEntity
import com.neverlose.android.core.XraySessions
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class XhttpTest {
    private val link = "vless://00000000-0000-4000-8000-000000000001@192.0.2.1:443?type=splithttp&path=%2Ftest&host=cdn.example.org&mode=stream-up"
    private fun node(query: String): VMessBean {
        val original = parseV2Ray(link + query) as VMessBean
        original.initializeDefaultValues()
        val copy = original.clone()
        val bean = parseV2Ray(copy.toUriVMessVLESSTrojan(false)) as VMessBean
        bean.initializeDefaultValues()
        bean.finalAddress = "127.0.0.1"
        bean.finalPort = 12345
        return bean
    }

    @Test fun regularProfilesDoNotLoadNativeXray() {
        val regular = parseV2Ray(link.replace("splithttp", "tcp"))
        assertFalse(ProxyEntity().putBean(regular).needExternal())
        assertTrue(ProxyEntity().putBean(node("&security=none")).needExternal())
        // No Android native library exists in this JVM test.
        XraySessions().use { it.launch(emptyList()) }
    }

    @Test fun tlsRoundTripAndMapping() {
        val bean = node("&security=tls&sni=edge.example.org&extra=%7B%22noGRPCHeader%22%3Atrue%7D")
        val config = JSONObject(bean.xrayConfig(3333, "test-password"))
        val inbound = config.getJSONArray("inbounds").getJSONObject(0)
        assertEquals("127.0.0.1", inbound.getString("listen"))
        assertEquals("password", inbound.getJSONObject("settings").getString("auth"))
        val outbound = config.getJSONArray("outbounds").getJSONObject(0)
        val target = outbound.getJSONObject("settings").getJSONArray("vnext").getJSONObject(0)
        assertEquals(12345, target.getInt("port"))
        val stream = outbound.getJSONObject("streamSettings")
        assertEquals("edge.example.org", stream.getJSONObject("tlsSettings").getString("serverName"))
        val x = stream.getJSONObject("xhttpSettings")
        assertEquals("stream-up", x.getString("mode"))
        assertEquals("/test", x.getString("path"))
        assertEquals("cdn.example.org", x.getString("host"))
        assertTrue(x.getJSONObject("extra").getBoolean("noGRPCHeader"))
    }

    @Test fun realityAndUnsupportedOptions() {
        val bean = node("&security=reality&pbk=AAECAwQFBgcICQoLDA0ODxAREhMUFRYXGBkaGxwdHh8&sid=0001&sni=edge.example.org")
        val stream = JSONObject(bean.xrayConfig(3333,"test")).getJSONArray("outbounds")
            .getJSONObject(0).getJSONObject("streamSettings")
        assertEquals("reality", stream.getString("security"))
        assertEquals("0001", stream.getJSONObject("realitySettings").getString("shortId"))
        assertThrows(RealityError::class.java) { xhttpExtra("""{"downloadSettings":{}}""") }
        assertThrows(IllegalArgumentException::class.java) { node("&flow=xtls-rprx-vision").xrayConfig(3333,"test") }
    }

    @Test fun clashImport() = runBlocking {
        val yaml = """
            proxies:
              - name: demo
                type: vless
                server: 192.0.2.1
                port: 443
                uuid: 00000000-0000-4000-8000-000000000001
                network: xhttp
                xhttp-opts: {path: /test, mode: packet-up}
        """.trimIndent()
        val bean = RawUpdater.parseRaw(yaml)!!.single() as VMessBean
        assertEquals("xhttp", bean.type)
        assertEquals("packet-up", bean.xhttpMode)
        assertEquals("/test", bean.path)
    }
}
