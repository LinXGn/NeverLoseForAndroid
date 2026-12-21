package io.nekohasekai.sagernet.fmt.mieru

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MieruLinksTest {
    private val schema = File("src/main/res/raw/mieru_schema.pb").inputStream().use(::loadMieruSchema)

    @Test fun fullConfigurationPreservesEveryBinding() {
        // Serialized with protoc against upstream ClientConfig.
        val link = "mieru://Cj4KBk9mZmljZRIMCgRkZW1vEgR0ZXN0GiMSC2V4YW1wbGUub3JnGgUIuwMQAhoNEAEaCTgwMDAtODAwMyDGCg=="
        val nodes = parseMieru(link, schema)
        assertEquals(listOf(443, 8000), nodes.map { it.serverPort })
        assertEquals(listOf("TCP", "UDP"), nodes.map { it.protocol })
        assertEquals("8000-8003", nodes.last().portRange)
        assertTrue(nodes.all { it.serverAddress == "example.org" && it.mtu == 1350 })
    }

    @Test fun simpleLinkDecodesCredentialsAndIPv6() {
        val node = parseMieru("mierus://user%40mail:p%3A%2B@[2001:db8::1]?profile=A+B&port=443&protocol=TCP", schema).single()
        assertEquals("user@mail", node.username)
        assertEquals("p:+", node.password)
        assertEquals("2001:db8::1", node.serverAddress)
        assertEquals("A B", node.name)
    }

    @Test(expected = IllegalArgumentException::class)
    fun mismatchedBindingsAreRejected() {
        parseMieru("mierus://a:b@example.org?profile=X&port=1&port=2&protocol=UDP", schema)
    }
}
