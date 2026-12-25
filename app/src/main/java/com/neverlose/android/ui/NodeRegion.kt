package com.neverlose.android.ui

import android.util.LruCache
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.neverlose.android.NeverLose
import com.neverlose.android.database.ProxyEntity
import com.neverlose.android.ktx.unwrapIPV6Host
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.withContext
import libcore.Libcore
import java.io.File
import java.util.Locale

internal object NodeRegion {
    private val explicit = Regex("[🇦-🇿]{2}")
    private val countries by lazy { Locale.getISOCountries().toSet() }

    fun flag(code: String): String? {
        if (code !in countries) return null
        return buildString { code.forEach { appendCodePoint(0x1F1E6 + (it - 'A')) } }
    }

    fun existing(name: String) = explicit.find(name)?.value

    fun label(name: String, flag: String?): String {
        if (flag == null || existing(name) == flag) return name
        return "$flag ${explicit.replace(name, "").trim()}".trimEnd()
    }
}

// Only reuse addresses already resolved by a TCP test. Never initiate DNS for decoration.
internal object RegionCache {
    private val addresses = LruCache<String, String>(2048)
    private val results = LruCache<String, String>(4096)
    val revision = MutableStateFlow(0)

    fun record(host: String, ip: String) {
        addresses.put(host, ip)
    }

    private const val asset = "dbip-country-lite-202612.mmdb"

    @Synchronized
    private fun database(): File {
        val app = NeverLose.application
        val custom = File(app.externalAssets, "geoip.db")
        if (custom.isFile) return custom
        val file = File(app.cacheDir, asset)
        if (!file.isFile) {
            val tmp = File(app.cacheDir, "$asset.tmp")
            app.assets.open(asset).use { input ->
                tmp.outputStream().use { input.copyTo(it) }
            }
            check(tmp.renameTo(file))
        }
        return file
    }

    suspend fun lookup(profiles: List<ProxyEntity>): Map<Long, String?> = withContext(Dispatchers.IO) {
        val source by lazy {
            runCatching { database() }.getOrNull()?.let { it.path to it.lastModified() }
        }
        profiles.associate { profile ->
            ensureActive()
            val host = runCatching { profile.requireBean().serverAddress.orEmpty().unwrapIPV6Host() }.getOrNull()
            // Cheap prefilter only. net.ParseIP in libcore validates the literal.
            val ip = host?.let { address ->
                addresses.get(address) ?: address.takeIf {
                    ':' in it || ('.' in it && it.all { c -> c == '.' || c in '0'..'9' })
                }
            }
            val code = if (ip == null) null else source?.let { (path, timestamp) ->
                val key = "$path:$timestamp:$ip"
                results.get(key) ?: Libcore.lookupRegion(path, ip).also { results.put(key, it) }
            }
            profile.id to (code?.let(NodeRegion::flag) ?: NodeRegion.existing(profile.displayName()))
        }
    }
}

@Composable
internal fun rememberRegionFlags(profiles: List<ProxyEntity>): Map<Long, String?> {
    val revision by RegionCache.revision.collectAsStateWithLifecycle()
    val flags by produceState(emptyMap<Long, String?>(), profiles, revision) {
        delay(500)
        value = RegionCache.lookup(profiles)
    }
    return flags
}
