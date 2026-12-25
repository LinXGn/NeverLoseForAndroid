package com.neverlose.android.presentation

import org.junit.Assert.*
import org.junit.Test

class GitHubReleaseTest {
    private fun asset(abi: String): String {
        val name = "NeverLose-2.10.0-$abi.apk"
        return """{"name":"$name","state":"uploaded","size":42,
            "browser_download_url":"$RELEASES_URL/download/v2.10.0/$name"}"""
    }
    private val release = """{
        "tag_name":"v2.10.0", "published_at":"2027-01-02T00:00:00Z",
        "draft":false, "prerelease":false, "body":"Release notes",
        "assets":[${asset("armeabi-v7a")},${asset("arm64-v8a")}]}"""

    @Test fun numericVersions() {
        assertTrue(newerRelease("v2.10.0", "2.9.9"))
        assertTrue(newerRelease("3.0.0", "2.10.0"))
        assertFalse(newerRelease("v2.5.0", "2.5.0"))
        assertFalse(newerRelease("v2.4.9", "2.5.0"))
    }

    @Test fun prefersDeviceOrderOverAssetOrder() {
        val result = parseRelease(release, listOf("arm64-v8a", "armeabi-v7a"))
        assertEquals("arm64-v8a", result.abi)
        assertEquals("2027-01-02", result.published)
        assertEquals("Release notes", result.notes)
        assertNull(parseRelease(release, listOf("x86_64")).apk)
    }

    @Test fun rejectsUntrustedOrIncompleteAssets() {
        for (raw in listOf(release.replace("github.com", "example.org"), release.replace("uploaded", "new"))) {
            assertNull(parseRelease(raw, listOf("arm64-v8a")).apk)
        }
    }

    @Test fun rejectsNonStableAndMalformedReleases() {
        for (raw in listOf("{}", release.replace("v2.10.0", "../bad"),
            release.replace("\"draft\":false", "\"draft\":true"),
            release.replace("\"prerelease\":false", "\"prerelease\":true"))) {
            assertTrue(runCatching { parseRelease(raw, emptyList()) }.isFailure)
        }
    }
}
