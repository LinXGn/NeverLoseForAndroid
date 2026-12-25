package com.neverlose.android.presentation

import com.neverlose.android.database.RuleEntity

/**
 * Converts Quantumult X filter lines (e.g. HOST-SUFFIX,example.com,PROXY) into
 * Never Lose RuleEntity entries. Rules are created enabled and can be toggled in the
 * rule list (RouteScreen). Unsupported QX rule types are counted and skipped.
 */
object QxFilterParser {

    data class Result(val rules: List<RuleEntity>, val skipped: Int, val truncated: Boolean)

    private const val MAX_RULES = 1500

    fun parse(text: String): Result {
        val out = mutableListOf<RuleEntity>()
        var skipped = 0
        var truncated = false
        var sawSection = false
        var inFilterLocal = false

        fun next(): Boolean {
            if (out.size >= MAX_RULES) {
                truncated = true
                return false
            }
            return true
        }

        for (raw in text.lineSequence()) {
            var line = raw.trim()
            if (line.isEmpty() || line.startsWith("#") || line.startsWith("//") || line.startsWith(";")) continue

            if (line.startsWith("[")) {
                sawSection = true
                inFilterLocal = line.equals("[filter_local]", ignoreCase = true)
                continue
            }
            if (sawSection && !inFilterLocal) continue

            val parts = line.split(",").map { it.trim() }
            if (parts.size < 3) {
                skipped++
                continue
            }
            val type = parts[0].uppercase()
            val value = parts[1]
            if (value.isBlank()) {
                skipped++
                continue
            }
            val policy = parts[2].uppercase()

            var domains = ""
            var ip = ""
            var port = ""
            var sourcePort = ""
            var source = ""
            var protocol = ""
            when (type) {
                "DOMAIN", "HOST" -> domains = "full:${value.lowercase()}"
                "DOMAIN-SUFFIX", "HOST-SUFFIX" -> domains = "domain:${value.lowercase()}"
                "DOMAIN-KEYWORD", "HOST-KEYWORD" -> domains = "keyword:${value.lowercase()}"
                "DOMAIN-REGEX", "HOST-REGEX" -> domains = "regexp:${value.lowercase()}"
                "HOST-WILDCARD", "DOMAIN-WILDCARD" -> domains =
                    "regexp:" + value.lowercase().replace(".", "\\.").replace("*", ".*")
                "IP-CIDR", "IP6-CIDR", "IP-CIDR6", "CIDR" -> ip = value
                "GEOIP" -> ip = "geoip:${value.lowercase()}"
                "DST-PORT" -> port = value
                "SRC-PORT" -> sourcePort = value
                "SRC-IP" -> source = value
                "PROTOCOL" -> protocol = value.lowercase()
                else -> {
                    skipped++
                    continue
                }
            }

            if (type == "DST-PORT" || type == "SRC-PORT") {
                // QX allows a/b ranges and single ports; sing-box accepts 'a:b' ranges.
                val p = value.replace("/", ":")
                if (type == "DST-PORT") port = p else sourcePort = p
            }

            val lowerPolicy = policy.lowercase()
            val outbound = when {
                lowerPolicy.contains("direct") || lowerPolicy.contains("china") ||
                    lowerPolicy.contains("domestic") || lowerPolicy == "cn" -> -1L
                lowerPolicy.startsWith("reject") || lowerPolicy.contains("advert") ||
                    lowerPolicy == "ad" || lowerPolicy.contains("adblock") ||
                    lowerPolicy.contains("block") -> -2L
                else -> 0L // PROXY and other named QX strategies fall back to the default proxy
            }

            if (!next()) break
            out += RuleEntity(
                name = "QX · ${type.lowercase()} · $value",
                enabled = true,
                domains = domains,
                ip = ip,
                port = port,
                sourcePort = sourcePort,
                source = source,
                protocol = protocol,
                outbound = outbound,
            )
        }
        return Result(out, skipped, truncated)
    }
}
