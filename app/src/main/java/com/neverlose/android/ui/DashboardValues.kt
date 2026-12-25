package com.neverlose.android.ui

import java.util.Locale
import com.neverlose.android.database.ProxyEntity

internal fun isMeasured(status: Int, ping: Int) = status == 1 && ping > 0

internal fun latencyOrder(status: Int, ping: Int) = if (isMeasured(status, ping)) ping else Int.MAX_VALUE

internal fun orderProfiles(profiles: List<ProxyEntity>, order: Int): List<ProxyEntity> = when (order) {
    1 -> profiles.sortedBy { latencyOrder(it.status, it.ping) }
    2 -> profiles.sortedBy { it.displayName().lowercase() }
    else -> profiles
}

internal fun logSeverity(line: String): Int = when {
    line.contains(" E ") || line.contains(" F ") || line.contains("ERROR") || line.contains("FATAL") -> 2
    line.contains(" W ") || line.contains("WARN") -> 1
    else -> 0
}

fun qxFormatSpeed(bytesPerSecond: Long): String {
    val v = bytesPerSecond.coerceAtLeast(0L)
    return when {
        v < 1024L -> "$v B/s"
        v < 1024L * 1024L -> String.format(Locale.US, "%.1f KB/s", v / 1024.0)
        v < 1024L * 1024L * 1024L -> String.format(Locale.US, "%.2f MB/s", v / 1048576.0)
        else -> String.format(Locale.US, "%.2f GB/s", v / 1073741824.0)
    }
}

fun qxFormatBytes(bytes: Long): String {
    val v = bytes.coerceAtLeast(0L)
    return when {
        v < 1024L -> "$v B"
        v < 1024L * 1024L -> String.format(Locale.US, "%.1f KB", v / 1024.0)
        v < 1024L * 1024L * 1024L -> String.format(Locale.US, "%.1f MB", v / 1048576.0)
        else -> String.format(Locale.US, "%.2f GB", v / 1073741824.0)
    }
}
