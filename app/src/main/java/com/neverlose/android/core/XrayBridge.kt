package com.neverlose.android.core

import androidx.annotation.Keep

@Keep
internal object XrayBridge {
    init { System.loadLibrary("nlxray") }
    external fun start(config: ByteArray): Long
    external fun stop(handle: Long)
}

/** Ownership is per BoxInstance, including temporary URL tests. */
internal class XraySessions : AutoCloseable {
    private val handles = mutableListOf<Long>()
    private var closed = false

    @Synchronized
    fun launch(configs: Collection<String>) {
        check(!closed && handles.isEmpty())
        try {
            for (config in configs) {
                val handle = XrayBridge.start(config.toByteArray())
                check(handle != 0L) { "Xray 启动失败，请检查 VLESS、XHTTP 和 TLS 参数或本机端口冲突" }
                handles.add(handle)
            }
        } catch (failure: Throwable) {
            close()
            if (failure is LinkageError) error("未能加载 Xray 原生库，请检查安装包架构")
            throw failure
        }
    }

    @Synchronized
    override fun close() {
        closed = true
        handles.forEach { XrayBridge.stop(it) }
        handles.clear()
    }
}
