package com.neverlose.android.presentation

import android.content.Context
import android.os.Build
import com.neverlose.android.BuildConfig
import com.neverlose.android.NeverLose
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.withContext

internal enum class UpdateError { UNAVAILABLE, LIMITED, EMPTY }

internal data class UpdateState(
    val automatic: Boolean,
    val release: GitHubRelease?,
    val checkedAt: Long,
    val checking: Boolean = false,
    val error: UpdateError? = null,
) {
    val available get() = release?.let { newerRelease(it.tag, BuildConfig.VERSION_NAME) } == true
}

internal object AppUpdates {
    private val prefs = NeverLose.application.getSharedPreferences("github_releases", Context.MODE_PRIVATE)
    private val lock = Mutex()
    private val current = MutableStateFlow(UpdateState(
        prefs.getBoolean("auto", true),
        prefs.getString("release", null)?.let { runCatching { parse(it) }.getOrNull() },
        prefs.getLong("checked", 0),
    ))
    val state = current.asStateFlow()
    private fun parse(raw: String) = parseRelease(raw, Build.SUPPORTED_ABIS.toList())

    fun setAutomatic(enabled: Boolean) {
        prefs.edit().putBoolean("auto", enabled).apply()
        current.update { it.copy(automatic = enabled) }
    }

    fun newNotice(): String? {
        val snapshot = current.value
        val tag = snapshot.release?.tag ?: return null
        if (!snapshot.automatic || !snapshot.available || snapshot.error != null ||
            prefs.getString("notified", null) == tag) return null
        prefs.edit().putString("notified", tag).apply()
        return tag
    }

    suspend fun check(manual: Boolean = false, onPage: Boolean = false) {
        if (!lock.tryLock()) return
        try {
            val now = System.currentTimeMillis()
            val age = now - prefs.getLong("attempt", 0)
            if (!manual && (!current.value.automatic ||
                    age in 0L until (if (onPage) 15_000L else 6 * 3_600_000L))) return
            if (prefs.getLong("retry", 0) > now) {
                current.update { it.copy(error = UpdateError.LIMITED) }
                return
            }
            prefs.edit().putLong("attempt", now).apply()
            current.update { it.copy(checking = true, error = null) }
            withContext(Dispatchers.IO) { fetch() }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            current.update { it.copy(error = UpdateError.UNAVAILABLE) }
        } finally {
            current.update { it.copy(checking = false) }
            lock.unlock()
        }
    }

    private fun fetch() {
        val conn = URL(LATEST_API).openConnection() as HttpURLConnection
        try {
            conn.connectTimeout = 8000
            conn.readTimeout = 10000
            conn.instanceFollowRedirects = false
            conn.setRequestProperty("Accept", "application/vnd.github+json")
            conn.setRequestProperty("User-Agent", "NeverLose-Android/" + BuildConfig.VERSION_NAME)
            if (current.value.release != null) {
                prefs.getString("etag", null)?.let { conn.setRequestProperty("If-None-Match", it) }
            }
            val edit = prefs.edit()
            val release = when (conn.responseCode) {
                200 -> {
                    val raw = conn.inputStream.bufferedReader().use { it.readText() }
                    val parsed = parse(raw)
                    edit.putString("release", raw).putString("etag", conn.getHeaderField("ETag"))
                    parsed
                }
                304 -> requireNotNull(current.value.release)
                404 -> {
                    edit.remove("release").remove("etag").remove("checked").apply()
                    current.update { it.copy(release = null, checkedAt = 0, error = UpdateError.EMPTY) }
                    return
                }
                403, 429 -> {
                    val now = System.currentTimeMillis()
                    val retry = conn.getHeaderField("Retry-After")?.toLongOrNull()?.let { now + it * 1000 }
                        ?: conn.getHeaderField("X-RateLimit-Reset")?.toLongOrNull()?.times(1000)
                    edit.putLong("retry", (retry ?: now + 120000).coerceIn(now + 60000, now + 3600000)).apply()
                    current.update { it.copy(error = UpdateError.LIMITED) }
                    return
                }
                else -> error("GitHub unavailable")
            }
            val checked = System.currentTimeMillis()
            edit.putLong("checked", checked).remove("retry").apply()
            current.update { it.copy(release = release, checkedAt = checked, error = null) }
        } finally {
            conn.disconnect()
        }
    }
}
