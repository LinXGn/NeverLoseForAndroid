package com.neverlose.android.ui

/** Each sample is one complete URL test, not an individual packet RTT. */
internal data class RouteQuality(val id: Long, val median: Int, val spread: Int) {
    val cost: Long get() = median + spread / 2L
}

internal fun routeQuality(id: Long, samples: List<Int>): RouteQuality? {
    if (samples.size != 3 || samples.any { it <= 0 }) return null
    val sorted = samples.sorted()
    return RouteQuality(id, sorted[1], sorted.last() - sorted.first())
}

internal fun recommendRoute(results: List<RouteQuality>, currentId: Long): RouteQuality? {
    val best = results.minByOrNull { it.cost } ?: return null
    val current = results.find { it.id == currentId } ?: return best
    // Resist switching for improvements under 15 ms or 10% of current cost.
    return if (current.cost - best.cost >= maxOf(15L, (current.cost + 9) / 10)) best else current
}
