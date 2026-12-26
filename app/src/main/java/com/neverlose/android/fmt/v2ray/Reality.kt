package com.neverlose.android.fmt.v2ray

import okhttp3.HttpUrl
import okio.ByteString.Companion.decodeBase64
import java.net.IDN

internal class RealityError(message: String) : IllegalArgumentException(message)

internal fun HttpUrl.firstParameter(vararg keys: String): String? =
    keys.firstNotNullOfOrNull { key -> queryParameter(key)?.trim()?.takeIf { it.isNotEmpty() } }

internal fun checkTransport(type: String) {
    if (type.lowercase() in setOf("xhttp", "splithttp", "split-http")) {
        throw RealityError("当前内核不支持 XHTTP / SplitHTTP，请使用服务端提供的 TCP 或 gRPC 节点")
    }
}

internal data class Reality(
    val key: String,
    val sid: String,
    val sni: String,
    val fingerprint: String,
) {
    companion object {
        private val fingerprints = setOf(
            "chrome", "firefox", "edge", "safari", "360", "qq", "ios", "android",
            "random", "randomized", "chrome_psk", "chrome_psk_shuffle",
            "chrome_padding_psk_shuffle", "chrome_pq", "chrome_pq_psk",
        )
        private val publicKey = Regex("[A-Za-z0-9_+/\\-]{43}=?")
        private val shortId = Regex("(?:[0-9a-fA-F]{2}){0,8}")
        fun parse(key: String, sid: String, sni: String, server: String, fp: String): Reality {
            val raw = key.trim()
            val bytes = raw.takeIf(publicKey::matches)?.decodeBase64()
            if (bytes == null || bytes.size != 32) throw RealityError("REALITY 公钥无效，请填写服务端提供的 32 字节 Base64 公钥（pbk）")
            val id = sid.trim()
            if (!shortId.matches(id)) throw RealityError("REALITY Short ID 应为偶数位十六进制，最多 16 位。仅在服务端允许时留空")
            val host = sni.trim().ifEmpty { server.trim() }
            val name = runCatching { IDN.toASCII(host, IDN.USE_STD3_ASCII_RULES) }.getOrNull()
            if (name.isNullOrBlank() || name.length > 253 || name.all { it.isDigit() || it == '.' }) {
                throw RealityError("REALITY 需要服务端允许的 SNI 域名，请勿填写 IP、端口或网址")
            }
            val agent = fp.trim().lowercase().ifEmpty { "chrome" }
            if (agent !in fingerprints) throw RealityError("当前内核不支持此 uTLS 指纹，请检查节点指纹设置")
            return Reality(bytes.base64Url().trimEnd('='), id.lowercase(), name, agent)
        }
    }
}
