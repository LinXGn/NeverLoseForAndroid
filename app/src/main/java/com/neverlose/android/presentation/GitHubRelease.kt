package com.neverlose.android.presentation

import com.google.gson.JsonParser

internal const val RELEASES_URL = "https://github.com/LinXGn/NeverLoseForAndroid/releases"
internal const val LATEST_API = "https://api.github.com/repos/LinXGn/NeverLoseForAndroid/releases/latest"

internal data class GitHubRelease(
    val tag: String,
    val published: String,
    val notes: String,
    val abi: String?,
    val apk: String?,
) {
    val page get() = "$RELEASES_URL/tag/$tag"
}

private fun versionParts(value: String): List<Int> {
    val version = value.removePrefix("v")
    require(version.matches(Regex("[0-9]+[.][0-9]+[.][0-9]+")))
    return version.split('.').map(String::toInt)
}

internal fun newerRelease(tag: String, installed: String): Boolean {
    val remote = versionParts(tag)
    val local = versionParts(installed)
    for (i in remote.indices) {
        if (remote[i] != local[i]) return remote[i] > local[i]
    }
    return false
}

internal fun parseRelease(json: String, supported: List<String>): GitHubRelease {
    val root = JsonParser.parseString(json).asJsonObject
    require(!root["draft"].asBoolean && !root["prerelease"].asBoolean)
    val tag = root["tag_name"].asString
    versionParts(tag)
    val version = tag.removePrefix("v")
    val assets = root.getAsJsonArray("assets").map { it.asJsonObject }
    // Only use official release asset URLs. Never open arbitrary links supplied by the notes.
    val match = supported.firstNotNullOfOrNull { abi ->
        val name = "NeverLose-$version-$abi.apk"
        val url = "$RELEASES_URL/download/$tag/$name"
        if (assets.any {
            it["name"]?.asString == name && it["state"]?.asString == "uploaded" &&
                it["browser_download_url"]?.asString == url && it["size"].asLong > 0
        }) abi to url else null
    }
    return GitHubRelease(
        tag, root["published_at"].asString.take(10),
        root["body"]?.takeUnless { it.isJsonNull }?.asString.orEmpty().trim(),
        match?.first, match?.second,
    )
}
