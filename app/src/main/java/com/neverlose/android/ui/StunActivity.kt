package com.neverlose.android.ui

import android.os.Bundle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.neverlose.android.ktx.onMainDispatcher
import com.neverlose.android.ktx.readableMessage
import com.neverlose.android.ktx.runOnDefaultDispatcher
import libcore.Libcore
import com.neverlose.android.ui.setQxContent
import com.neverlose.android.features.ui.page.tools.StunScreen
import com.neverlose.android.features.ui.page.tools.StunUiState

class StunActivity : ThemedActivity() {

    private var uiState by mutableStateOf(StunUiState())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setQxContent {
            StunScreen(
                state = uiState,
                onServerChange = { server ->
                    uiState = uiState.copy(server = server)
                },
                onStartTest = { doTest() },
                onDismissError = {
                    uiState = uiState.copy(errorMessage = null)
                },
                onBack = { finish() },
            )
        }
    }

    private fun doTest() {
        val server = uiState.server.trim()
        if (server.isEmpty() || uiState.isTesting) return
        uiState = uiState.copy(isTesting = true, errorMessage = null)

        runOnDefaultDispatcher {
            val result = runCatching {
                val res = Libcore.stunTest(server)
                if (res != null && res.success) {
                    res.text
                } else {
                    throw IllegalStateException(res?.text ?: "STUN test failed")
                }
            }
            onMainDispatcher {
                result.onSuccess { text ->
                    uiState = uiState.copy(isTesting = false, result = text)
                }.onFailure { err ->
                    uiState = uiState.copy(isTesting = false, errorMessage = err.readableMessage)
                }
            }
        }
    }
}
