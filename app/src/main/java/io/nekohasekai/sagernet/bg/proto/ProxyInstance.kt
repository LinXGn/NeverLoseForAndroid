package io.nekohasekai.sagernet.bg.proto

import io.nekohasekai.sagernet.bg.BaseService
import io.nekohasekai.sagernet.bg.ServiceNotification
import io.nekohasekai.sagernet.database.ProxyEntity
import io.nekohasekai.sagernet.ktx.runOnDefaultDispatcher
import kotlinx.coroutines.runBlocking
import libbox.OverrideOptions
import libcore.Libcore

class ProxyInstance(profile: ProxyEntity, var service: BaseService.Interface? = null) :
    BoxInstance(profile) {

    private var started = false

    var lastSelectorGroupId = -1L
    var displayProfileName = ServiceNotification.genTitle(profile)

    // for TrafficLooper
    var looper: TrafficLooper? = null

    // keeps the tunnel alive (auto reconnect)
    private var stability: ConnectionStability? = null

    override fun buildConfig() {
        super.buildConfig()
        lastSelectorGroupId = super.config.selectorGroupId
    }

    // only use this in temporary instance
    fun buildConfigTmp() {
        buildConfig()
    }

    override suspend fun loadConfig() {
        io.nekohasekai.sagernet.SagerNet.application.awaitAssetsReady()
        super.loadConfig()
    }


    override fun startCore() {
        Libcore.startOrReloadService(config.config, OverrideOptions())
        started = true
    }

    override fun closeCore() {
        if (!started) return
        started = false
        Libcore.closeService()
    }

    override fun launch() {
        super.launch() // start core
        runOnDefaultDispatcher {
            val currentService = service
            looper = currentService?.let { TrafficLooper(it.data, this) }
            looper?.start()
            if (currentService != null) {
                stability = ConnectionStability(currentService, this).also { it.start() }
            }
        }
    }

    override fun close() {
        super.close()
        runBlocking {
            stability?.stop()
            stability = null
            looper?.stop()
            looper = null
        }
    }
}
