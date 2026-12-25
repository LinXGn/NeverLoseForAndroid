package com.neverlose.android.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.neverlose.android.R
import com.neverlose.android.ktx.onMainDispatcher
import com.neverlose.android.ktx.readableMessage
import com.neverlose.android.ktx.runOnDefaultDispatcher
import com.neverlose.android.ktx.snackbar
import libcore.Libcore
import com.neverlose.android.core.utils.SendLog
import com.neverlose.android.ui.qxComposeView
import com.neverlose.android.ui.QxLogScreen
import com.neverlose.android.presentation.LogcatScreenCallbacks

class LogcatFragment : ToolbarFragment() {

    private var logLines by mutableStateOf<List<String>>(emptyList())

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        reloadSession()
        return qxComposeView {
            QxLogScreen(
                lines = logLines,
                callbacks = LogcatScreenCallbacks(
                    onOpenMenu = {
                        (activity as? NavigationHost)?.showNavigationSheet()
                            ?: activity?.onBackPressedDispatcher?.onBackPressed()
                    },
                    onRefresh = { reloadSession() },
                    onSendLog = {
                        val ctx = requireContext()
                        runOnDefaultDispatcher {
                            SendLog.sendLog(ctx, "Never Lose")
                        }
                    },
                    onClearLog = { clearLog() },
                ),
                onBack = {
                    requireActivity().onBackPressedDispatcher.onBackPressed()
                },
            )
        }
    }

    private fun reloadSession() {
        runOnDefaultDispatcher {
            val raw = runCatching { String(SendLog.getNekoLog(50 * 1024)) }.getOrDefault("")
            val parsed = raw.lines().filter { it.isNotEmpty() }
            onMainDispatcher {
                logLines = parsed
            }
        }
    }

    private fun clearLog() {
        runOnDefaultDispatcher {
            try {
                Libcore.nekoLogClear()
                Runtime.getRuntime().exec("/system/bin/logcat -c")
            } catch (e: Exception) {
                onMainDispatcher {
                    snackbar(e.readableMessage).show()
                }
                return@runOnDefaultDispatcher
            }
            onMainDispatcher {
                logLines = emptyList()
            }
        }
    }
}
