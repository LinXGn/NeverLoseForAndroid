package io.nekohasekai.sagernet.bg.proto

import io.nekohasekai.sagernet.bg.BaseService
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.ktx.Logs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import libcore.Libcore

/**
 * Keeps the tunnel healthy while the service is connected.
 *
 * Every [PROBE_INTERVAL_MS] it probes the running service through the core
 * (the same path the "test connection" button uses). After [MAX_FAILURES]
 * consecutive failures it asks the service to reload, which restarts the core
 * and re-establishes the tunnel. A single slow probe is tolerated, and the
 * probe is skipped when the service is not connected.
 *
 * Toggle in Settings → Network → Connection stability.
 */
class ConnectionStability(
    private val service: BaseService.Interface,
    private val sc: CoroutineScope,
) {

    private var job: Job? = null

    fun start() {
        stop()
        job = sc.launch {
            var failures = 0
            var firstProbe = true
            while (isActive) {
                // Probe once shortly after connecting (warms up DNS and the
                // tunnel), then follow the configured interval.
                delay(if (firstProbe) 5_000L else intervalMs())
                firstProbe = false
                if (!DataStore.connectionStability) {
                    failures = 0
                    continue
                }
                if (service.data.state != BaseService.State.Connected) {
                    failures = 0
                    continue
                }
                val latency = probe()
                if (latency > 0) {
                    if (failures > 0) Logs.d("stability: tunnel recovered (${latency}ms)")
                    failures = 0
                } else {
                    failures++
                    Logs.w("stability: probe failed ($failures/$MAX_FAILURES)")
                    if (failures >= MAX_FAILURES) {
                        failures = 0
                        Logs.w("stability: restarting service")
                        runCatching { service.reload() }
                        // Give the restarted core time to come up before the
                        // next probe, otherwise a slow restart would count as
                        // another failure and reload again in a loop.
                        delay(RECOVERY_COOLDOWN_MS)
                    }
                }
            }
        }
    }

    fun stop() {
        job?.cancel()
        job = null
    }

    private fun intervalMs(): Long =
        (DataStore.connectionStabilityInterval.coerceIn(10, 3600)) * 1000L

    private fun probe(): Int {
        return try {
            Libcore.urlTestMain(DataStore.connectionTestURL, PROBE_TIMEOUT_MS)
        } catch (e: Exception) {
            -1
        }
    }

    companion object {
        private const val PROBE_TIMEOUT_MS = 5_000
        private const val MAX_FAILURES = 3
        private const val RECOVERY_COOLDOWN_MS = 30_000L
    }
}
