package io.nekohasekai.sagernet.bg.proto

/** Fast confirmation only after a known-good probe, never in a cold-start loop. */
internal class ProbeSchedule {
    private var healthy = false
    var failures = 0
        private set

    fun delayMs(intervalMs: Long): Long =
        if (healthy && failures > 0) minOf(intervalMs, 5_000L * failures) else intervalMs

    fun record(success: Boolean): Boolean {
        if (success) {
            healthy = true
            failures = 0
        } else {
            failures++
        }
        return failures >= 3
    }
}
