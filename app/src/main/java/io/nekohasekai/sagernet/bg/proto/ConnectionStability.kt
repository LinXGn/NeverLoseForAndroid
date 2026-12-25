package io.nekohasekai.sagernet.bg.proto

import io.nekohasekai.sagernet.SagerNet
import io.nekohasekai.sagernet.bg.BaseService
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.ktx.Logs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import libcore.Libcore

/** Only count failures on the same upstream, node and test URL. */
class ConnectionStability(
    private val service: BaseService.Interface,
    private val sc: CoroutineScope,
) {

    private var job: Job? = null

    fun start() {
        stop()
        val owner = service.data.proxy ?: return
        job = sc.launch(Dispatchers.IO) {
            var schedule = ProbeSchedule()
            var previous: ProbeTarget? = null
            var first = true
            while (isActive) {
                delay(if (first) 5_000L else schedule.delayMs(intervalMs()))
                first = false
                val target = currentTarget()
                if (target != previous) schedule = ProbeSchedule()
                previous = target
                if (target == null) continue

                val latency = probe(target.url)
                if (!isActive || currentTarget() != target) {
                    schedule = ProbeSchedule()
                    previous = null
                    continue
                }
                val restart = schedule.record(latency > 0)
                if (latency <= 0) Logs.w("stability: probe failed (${schedule.failures}/3)")
                if (restart) {
                    withContext(Dispatchers.Main.immediate) {
                        // reload() may just reselect the same outbound in selector mode.
                        if (service.data.proxy === owner && currentTarget() == target) {
                            service.stopRunner(restart = true)
                        }
                    }
                    return@launch
                }
            }
        }
    }

    private data class ProbeTarget(val network: android.net.Network, val id: Long, val url: String)

    private fun currentTarget(): ProbeTarget? {
        if (!DataStore.connectionStability || service.data.state != BaseService.State.Connected) return null
        val network = SagerNet.underlyingNetwork ?: return null
        return ProbeTarget(network, DataStore.selectedProxy, DataStore.connectionTestURL)
    }

    fun stop() {
        job?.cancel()
        job = null
    }

    private fun intervalMs(): Long =
        (DataStore.connectionStabilityInterval.coerceIn(10, 3600)) * 1000L

    private fun probe(url: String): Int {
        return try {
            Libcore.urlTestMain(url, PROBE_TIMEOUT_MS)
        } catch (e: Exception) {
            -1
        }
    }

    companion object {
        private const val PROBE_TIMEOUT_MS = 5_000
    }
}
