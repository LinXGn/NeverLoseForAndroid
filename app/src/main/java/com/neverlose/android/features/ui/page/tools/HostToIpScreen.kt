package com.neverlose.android.features.ui.page.tools

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.neverlose.android.ui.QxCard
import com.neverlose.android.ui.rememberQxPalette

@Immutable
data class HostToIpUiState(
    val host: String = "",
    val isLoading: Boolean = false,
    val resultText: String = "",
    val inputError: String? = null,
)

@Composable
fun HostToIpScreen(
    state: HostToIpUiState,
    onHostChange: (String) -> Unit,
    onLookup: () -> Unit,
    onBack: () -> Unit,
) {
    val palette = rememberQxPalette()
    QxToolFrame(title = "域名解析", palette = palette, onBack = onBack) {
        QxCard(palette = palette) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                QxToolField("域名 / 主机名", state.host, palette, onHostChange)
                QxToolButton(
                    text = "开始解析",
                    palette = palette,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = state.host.isNotBlank(),
                    loading = state.isLoading,
                    onClick = onLookup,
                )
            }
        }
        state.inputError?.let { Text(it, color = palette.red, fontSize = 12.sp) }
        QxToolResultCard(title = "解析结果", text = state.resultText, palette = palette)
    }
}
