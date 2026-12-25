package com.neverlose.android.bg.proto

import com.neverlose.android.NeverLose
import com.neverlose.android.bg.GuardedProcessPool
import com.neverlose.android.database.ProxyEntity
import com.neverlose.android.fmt.buildConfig
import com.neverlose.android.ktx.Logs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import libcore.Libcore
import libcore.TestBox

class TestInstance(profile: ProxyEntity, val link: String, private val timeout: Int) :
    BoxInstance(profile) {

    private var box: TestBox? = null

    suspend fun doTest(): Int = withContext(Dispatchers.IO) {
        processes = GuardedProcessPool {
            Logs.w(it)
        }
        try {
            init()
            launch()
            if (processes.processCount > 0) {
                // wait for plugin start
                delay(500)
            }
            Libcore.urlTest(box, link, timeout)
        } finally {
            runCatching { close() }
        }
    }

    override fun buildConfig() {
        config = buildConfig(profile, true)
    }

    override suspend fun loadConfig() {
        NeverLose.application.awaitAssetsReady()
        super.loadConfig()
        box = Libcore.newTestBox(config.config)
    }

    override fun startCore() {
        box?.start()
    }

    override fun closeCore() {
        runCatching { box?.close() }
        box = null
    }

}
