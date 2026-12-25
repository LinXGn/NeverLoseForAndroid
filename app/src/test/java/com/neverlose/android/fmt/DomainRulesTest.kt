package com.neverlose.android.fmt

import com.neverlose.android.database.RuleEntity
import org.junit.Assert.assertEquals
import org.junit.Test
import com.neverlose.android.core.SingBoxOptions
import com.neverlose.android.core.makeSingBoxRule
import com.neverlose.android.core.utils.listByLineOrComma

class DomainRulesTest {
    private val block = RuleEntity(enabled = true, outbound = -2L, domains = "full:a.example")

    @Test fun largeListPreservesDomains() {
        val input = List(2000) { block.copy(domains = "full:$it.example") }
        val merged = compactDomainRules(input).single()
        assertEquals("full:0.example", input.first().domains)
        assertEquals(input.map { it.domains }, merged.domains.lines())
        val domains = merged.domains.listByLineOrComma()
        val expected = input.map { it.domains.removePrefix("full:") }
        assertEquals(expected, SingBoxOptions.Rule_DefaultOptions().apply { makeSingBoxRule(domains, false) }.domain)
        assertEquals(expected, SingBoxOptions.DNSRule_DefaultOptions().apply { makeSingBoxRule(domains) }.domain)
    }

    @Test fun preservesBoundaries() {
        for (other in listOf(block.copy(port = "443"), block.copy(outbound = -1L),
            block.copy(config = "{}"), block.copy(domains = "domain:example"),
            block.copy(packages = setOf("example.app")), block.copy(enabled = false))) {
            val input = listOf(block, other, block)
            assertEquals(input, compactDomainRules(input))
        }
    }
}
