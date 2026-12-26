package com.neverlose.android.fmt.v2ray

import com.neverlose.android.group.RawUpdater
import kotlinx.coroutines.runBlocking
import okio.ByteString.Companion.toByteString
import org.junit.Assert.*
import org.junit.Test

class RealityTest {
    private val key = ByteArray(32) { it.toByte() }.toByteString().base64Url().trimEnd('=')
    private val link = "vless://00000000-0000-4000-8000-000000000001@192.0.2.1:443?"

    @Test fun visionRoundTrip() {
        val bean = parseV2Ray(link + "security=reality&pbk=$key&sid=00ab&sni=example.org&flow=xtls-rprx-vision&type=tcp") as VMessBean
        bean.initializeDefaultValues()
        val copy = bean.clone()
        assertTrue(copy.isVLESS)
        assertEquals("xtls-rprx-vision", copy.encryption)
        val imported = parseV2Ray(copy.toUriVMessVLESSTrojan(false))
        imported.initializeDefaultValues()
        val tls = buildTLSOptions(imported, false)!!
        assertEquals("example.org", tls.server_name)
        assertEquals(true, tls.reality.enabled)
        assertEquals(key, tls.reality.public_key)
        assertEquals("00ab", tls.reality.short_id)
        assertEquals("chrome", tls.utls.fingerprint)
        assertEquals(false, tls.insecure)
    }

    @Test fun grpcAliases() {
        val bean = parseV2Ray(link + "security=REALITY&publicKey=$key&shortId=0012&serverName=example.org&fingerprint=Firefox&type=grpc&service_name=hello")
        bean.initializeDefaultValues()
        assertEquals("grpc", bean.type)
        assertEquals("hello", bean.path)
        val tls = buildTLSOptions(bean, false)!!
        assertEquals("0012", tls.reality.short_id)
        assertEquals("firefox", tls.utls.fingerprint)
    }

    @Test fun noSilentDowngrade() {
        for (query in listOf("security=reality", "security=reality&pbk=", "type=xhttp&mode=invalid", "type=splitHTTP&extra=invalid")) {
            assertThrows(RealityError::class.java) { parseV2Ray(link + query) }
        }
        val plain = parseV2Ray(link + "security=tls&sni=example.org")
        plain.initializeDefaultValues()
        assertNull(buildTLSOptions(plain, false)!!.reality)
        assertNull(buildTLSOptions(parseV2Ray(link + "security=none"), false))
    }

    @Test fun checksFieldsWithoutPrintingSecrets() {
        fun parse(k: String = key, id: String = "", host: String = "example.org", fp: String = "") =
            Reality.parse(k, id, host, "192.0.2.1", fp)
        assertEquals(key, parse(k = "$key=").key)
        assertEquals("", parse().sid)
        assertEquals("000011112222aaaa", parse(id = "000011112222AAAA").sid)
        for (bad in listOf("1", "zz", "010203040506070809")) {
            assertThrows(RealityError::class.java) { parse(id = bad) }
        }
        for (bad in listOf("", "192.0.2.1", "example.org:443", "https://example.org")) {
            assertThrows(RealityError::class.java) { parse(host = bad) }
        }
        assertThrows(RealityError::class.java) { parse(fp = "unknown") }
        assertFalse(assertThrows(RealityError::class.java) { parse(k = "secret") }.message!!.contains("secret"))
    }

    @Test fun clashOrderAndLeadingZero() = runBlocking {
        val yaml = """
            proxies:
              - name: example
                type: vless
                server: 192.0.2.1
                port: 443
                uuid: 00000000-0000-4000-8000-000000000001
                servername: example.org
                reality-opts: {public-key: "$key", short-id: "0012"}
                tls: false
        """.trimIndent()
        for (source in listOf(yaml, yaml.replace("\"0012\"", "0012"))) {
            val bean = RawUpdater.parseRaw(source)!!.single() as VMessBean
            assertEquals("0012", buildTLSOptions(bean, false)!!.reality.short_id)
        }
    }

    @Test fun mixedSubscriptionKeepsSupportedEntries() = runBlocking {
        val yaml = """
            proxies:
              - {name: unknown, type: vless, server: 192.0.2.1, port: 443, network: xhttp, xhttp-opts: {mode: invalid}}
              - {name: missing, type: vless, server: 192.0.2.1, port: 443, reality-opts: {}}
              - {name: good, type: vless, server: 192.0.2.1, port: 443, tls: true}
        """.trimIndent()
        assertEquals("good", RawUpdater.parseRaw(yaml)!!.single().name)
    }
}
