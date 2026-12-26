package com.neverlose.android.fmt.v2ray

import org.json.JSONObject
import org.json.JSONArray

internal fun isXhttp(type: String) = when (type.trim().lowercase()) {
    "xhttp", "splithttp", "split-http" -> true
    else -> false
}

internal fun xhttpMode(value: String?): String {
    val mode = value.orEmpty().trim().lowercase().ifBlank { "auto" }
    if (mode !in setOf("auto", "packet-up", "stream-up", "stream-one")) {
        throw RealityError("XHTTP 模式无效，请检查 mode")
    }
    return mode
}

// Only expose transport tuning. Nested downloadSettings may open sockets outside
// the sing-box mapping and must not be forwarded from untrusted subscriptions.
internal fun xhttpExtra(raw: String?): JSONObject? {
    if (raw.isNullOrBlank()) return null
    val extra = runCatching { JSONObject(raw) }.getOrNull() ?: throw RealityError("XHTTP extra 需要 JSON 对象")
    val allowed = setOf("headers", "xPaddingBytes", "noGRPCHeader", "noSSEHeader",
        "scMaxEachPostBytes", "scMinPostsIntervalMs", "scMaxBufferedPosts", "scStreamUpServerSecs", "xmux")
    if (extra.keys().asSequence().any { it !in allowed }) throw RealityError("XHTTP extra 含不支持的选项，暂不支持独立下载通道")
    return extra
}

internal fun VMessBean.xrayConfig(port: Int, password: String): String {
    require(isVLESS && isXhttp(type))
    require(finalAddress == "127.0.0.1" && finalPort in 1..65535) { "XHTTP 缺少本地映射" }
    require(encryption.isNullOrBlank() || encryption == "none") { "XHTTP 不支持 Vision，请使用无 Flow 的 VLESS 节点" }
    require(!enableECH && certificates.isNullOrBlank()) { "XHTTP 暂不支持 ECH 或自定义证书" }
    val xhttp = JSONObject().put("host", host.ifBlank { sni.ifBlank { serverAddress } })
        .put("path", path.ifBlank { "/" }).put("mode", xhttpMode(xhttpMode))
    xhttpExtra(xhttpExtra)?.let { xhttp.put("extra", it) }
    val stream = JSONObject().put("network", "xhttp").put("xhttpSettings", xhttp)
    when {
        security == "tls" && realityPubKey.isNotBlank() -> {
            val r = Reality.parse(realityPubKey, realityShortId, sni, serverAddress, utlsFingerprint)
            stream.put("security", "reality").put("realitySettings", JSONObject()
                .put("serverName", r.sni).put("publicKey", r.key).put("shortId", r.sid)
                .put("fingerprint", r.fingerprint))
        }
        security == "tls" -> {
            val tls = JSONObject().put("serverName", sni.ifBlank { serverAddress })
            require(!allowInsecure) { "XHTTP 要求验证 TLS 证书" }
            if (utlsFingerprint.isNotBlank()) tls.put("fingerprint", utlsFingerprint)
            if (alpn.isNotBlank()) {
                val protocols = alpn.split(',', '\n').map { it.trim() }.filter { it.isNotBlank() }
                require("h3" !in protocols) { "当前 XHTTP 映射仅支持 HTTP/1.1 和 HTTP/2" }
                tls.put("alpn", JSONArray(protocols))
            }
            stream.put("security", "tls").put("tlsSettings", tls)
        }
        security == "none" -> stream.put("security", "none")
        else -> error("XHTTP 安全设置无效")
    }
    val account = JSONObject().put("user", "nl").put("pass", password)
    val inbound = JSONObject().put("listen", "127.0.0.1").put("port", port).put("protocol", "socks")
        .put("settings", JSONObject().put("auth", "password").put("accounts", JSONArray().put(account))
            .put("udp", true).put("ip", "127.0.0.1"))
    val user = JSONObject().put("id", uuid).put("encryption", "none")
    val target = JSONObject().put("address", finalAddress).put("port", finalPort).put("users", JSONArray().put(user))
    val outbound = JSONObject().put("protocol", "vless").put("streamSettings", stream)
        .put("settings", JSONObject().put("vnext", JSONArray().put(target)))
    return JSONObject().put("log", JSONObject().put("loglevel", "none"))
        .put("inbounds", JSONArray().put(inbound)).put("outbounds", JSONArray().put(outbound)).toString()
}
