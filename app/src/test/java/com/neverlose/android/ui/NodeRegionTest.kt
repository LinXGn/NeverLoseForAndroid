package com.neverlose.android.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NodeRegionTest {
    @Test fun countryCodesOnly() {
        assertEquals("🇭🇰", NodeRegion.flag("HK"))
        assertEquals("🇯🇵", NodeRegion.flag("JP"))
        listOf("", "ZZ", "PRIVATE", "香港", "US01").forEach { assertNull(NodeRegion.flag(it)) }
    }

    @Test fun ipWinsWithoutDuplicatingFlags() {
        assertEquals("🇯🇵 香港 03", NodeRegion.label("🇭🇰 香港 03", "🇯🇵"))
        assertEquals("🇯🇵 03", NodeRegion.label("🇯🇵 03", "🇯🇵"))
    }

    @Test fun noIpKeepsOriginalName() {
        assertEquals("Tokyo HK", NodeRegion.label("Tokyo HK", null))
        assertEquals("🇭🇰 01", NodeRegion.label("🇭🇰 01", null))
    }
}
