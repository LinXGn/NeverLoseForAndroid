package com.neverlose.android.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class RuleCaptionTest {
    @Test fun exactHostIsNotRepeated() {
        val host = "long-subdomain.example.org"
        assertEquals(RuleCaption(host, "拦截 · QX · HOST"),
            ruleCaption("QX · host · $host", "full:$host", "拦截"))
    }

    @Test fun compactLegacyPresetAndSuffix() {
        assertEquals(RuleCaption("QUIC", "拦截 · UDP 443"),
            ruleCaption("挡 QUIC", "dst port: 443\nnetwork: udp", "拦截"))
        assertEquals(RuleCaption("Example.org", "代理 · QX · HOST-SUFFIX"),
            ruleCaption("QX · host-suffix · Example.org", "domain:example.org", "代理"))
    }

    @Test fun preserveEditedNamesAndAdditionalConditions() {
        val name = "QX · host · example.org"
        assertEquals(RuleCaption(name, "直连 · full:example.org · network: udp"),
            ruleCaption(name, "full:example.org\nnetwork: udp", "直连"))
        assertEquals(RuleCaption("My QUIC", "拦截 · dst port: 443 · network: udp"),
            ruleCaption("My QUIC", "dst port: 443\nnetwork: udp", "拦截"))
    }
}
