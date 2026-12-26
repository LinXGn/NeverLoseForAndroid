package com.neverlose.android.core

import android.content.Context
import com.neverlose.android.R
import com.neverlose.android.database.ProxyEntity.Companion.TYPE_NEKO
import com.neverlose.android.fmt.AbstractBean
import com.neverlose.android.ktx.app
import com.neverlose.android.ktx.getColorAttr
import com.neverlose.android.core.proxy.config.ConfigBean

// Settings for all protocols, built-in or plugin
object Protocols {

    // Deduplication

    class Deduplication(
        val bean: AbstractBean, val type: String
    ) {

        fun hash(): String {
            if (bean is ConfigBean) {
                return bean.config
            }
            return bean.serverAddress + bean.serverPort + type
        }

        override fun hashCode(): Int {
            return hash().toByteArray().contentHashCode()
        }

        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (javaClass != other?.javaClass) return false

            other as Deduplication

            return hash() == other.hash()
        }

    }

    // Display

    fun Context.getProtocolColor(type: Int): Int {
        return when (type) {
            TYPE_NEKO -> getColorAttr(android.R.attr.textColorPrimary)
            else -> getColorAttr(R.attr.accentOrTextSecondary)
        }
    }

    private fun realityFailure(message: String): String? = when {
        "reality verification failed" in message -> "REALITY 验证失败，请核对公钥、Short ID、SNI 和设备时间"
        "utls is required by reality" in message -> "REALITY 需要启用 uTLS 指纹"
        "unknown utls fingerprint" in message -> "当前内核不支持该 uTLS 指纹"
        else -> null
    }

    // Test

    fun genFriendlyMsg(msg: String): String {
        val msgL = msg.lowercase()
        realityFailure(msgL)?.let { return it }
        return when {
            msgL.contains("timeout") || msgL.contains("deadline") -> {
                app.getString(R.string.connection_test_timeout)
            }

            msgL.contains("refused") || msgL.contains("closed pipe") -> {
                app.getString(R.string.connection_test_refused)
            }

            else -> msg
        }
    }

    // Map the raw core error surfaced by BaseService to something actionable.
    // Anything unknown is returned unchanged.
    fun genCoreError(msg: String): String {
        val msgL = msg.lowercase()
        realityFailure(msgL)?.let { return it }
        return when {
            msgL.contains("unknown outbound type") -> {
                val type = msg.substringAfter("unknown outbound type", "")
                    .trim().trimStart(':').trim().trimEnd('.')
                app.getString(R.string.core_error_unknown_outbound, type)
            }

            msgL.contains("detour to an empty direct outbound") -> {
                app.getString(R.string.core_error_empty_detour)
            }

            else -> msg
        }
    }

}