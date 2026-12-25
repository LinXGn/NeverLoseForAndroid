package com.neverlose.android.ui

internal data class RuleCaption(val title: String, val detail: String)

internal fun ruleCaption(name: String, summary: String, action: String): RuleCaption {
    // Older installs store the original localized preset name in the database.
    if (name in listOf("挡 QUIC", "拦截 QUIC") && summary == "dst port: 443\nnetwork: udp") {
        return RuleCaption("QUIC", "$action · UDP 443")
    }
    if (name.startsWith("QX · ")) {
        val type = name.removePrefix("QX · ").substringBefore(" · ")
        val value = name.substringAfter("QX · $type · ", "")
        val prefix = when (type) {
            "host", "domain" -> "full:"
            "host-suffix", "domain-suffix" -> "domain:"
            "host-keyword", "domain-keyword" -> "keyword:"
            else -> null
        }
        if (prefix != null && value.isNotBlank() && summary == prefix + value.lowercase()) {
            return RuleCaption(value, "$action · QX · ${type.uppercase()}")
        }
    }
    val conditions = summary.lineSequence().filter { it.isNotBlank() }.joinToString(" · ")
    return RuleCaption(name, listOf(action, conditions).filter { it.isNotBlank() }.joinToString(" · "))
}
