package com.neverlose.android.components.speedtest

import kotlin.math.abs

internal fun calculateJitter(latencies: List<Long>): Long {
    if (latencies.size < 2) return 0L
    return latencies.zipWithNext { a, b -> abs(a - b) }.sum() / (latencies.size - 1)
}

internal fun measuredMbps(bytes: Long, durationSeconds: Double): Double =
    if (bytes > 0 && durationSeconds > 0) bytes * 8.0 / (durationSeconds * 1_000_000.0) else 0.0
