package io.nekohasekai.sagernet.fmt

import io.nekohasekai.sagernet.database.RuleEntity

private fun RuleEntity.isSimpleBlock() =
    enabled && outbound == -2L && config.isEmpty() && packages.isEmpty() &&
        ip.isEmpty() && port.isEmpty() && sourcePort.isEmpty() && network.isEmpty() &&
        source.isEmpty() && protocol.isEmpty() && domains.startsWith("full:") &&
        domains.length > 5 && domains.drop(5).all { it.isLetterOrDigit() || it in ".-_" }

// A domain list matches any member. Never move a match past another policy.
internal fun compactDomainRules(rules: List<RuleEntity>): List<RuleEntity> = buildList {
    var i = 0
    while (i < rules.size) {
        val start = i
        val first = rules[i++]
        if (first.isSimpleBlock()) {
            while (i < rules.size && rules[i].isSimpleBlock()) i++
        }
        add(if (i == start + 1) first else first.copy(
            domains = rules.subList(start, i).joinToString("\n") { it.domains }
        ))
    }
}
