package com.neverlose.android.features.ui.page.tools

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.neverlose.android.ui.QxCard
import com.neverlose.android.ui.rememberQxPalette

@Immutable
data class HostCheckerUiState(
    val host: String = "",
    val proxy: String = "",
    val isDirect: Boolean = true,
    val selectedMethod: String = "GET",
    val methods: List<String> = emptyList(),
    val isChecking: Boolean = false,
    val logs: List<String> = emptyList(),
)

@Composable
fun HostCheckerScreen(
    state: HostCheckerUiState,
    onHostChange: (String) -> Unit,
    onProxyChange: (String) -> Unit,
    onSelectDirect: (Boolean) -> Unit,
    onSelectMethod: (String) -> Unit,
    onCheck: () -> Unit,
    onClearLogs: () -> Unit,
    onBack: () -> Unit,
) {
    val palette = rememberQxPalette()
    QxToolFrame(title = "主机体检", palette = palette, onBack = onBack) {
        QxCard(palette = palette) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                QxToolField("主机", state.host, palette, onHostChange)
                QxToolField("代理（可选）", state.proxy, palette, onProxyChange)
                Text("连接方式", color = palette.secondaryLabel, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CheckChip("直连", state.isDirect, palette) { onSelectDirect(true) }
                    CheckChip("代理", !state.isDirect, palette) { onSelectDirect(false) }
                }
                if (state.methods.isNotEmpty()) {
                    Text("请求方式", color = palette.secondaryLabel, fontSize = 12.sp)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(state.methods) { method ->
                            CheckChip(method, method == state.selectedMethod, palette) {
                                onSelectMethod(method)
                            }
                        }
                    }
                }
                QxToolButton(
                    text = "开始体检",
                    palette = palette,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = state.host.isNotBlank(),
                    loading = state.isChecking,
                    onClick = onCheck,
                )
            }
        }
        QxCard(palette = palette) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Text(
                        text = "日志",
                        color = palette.label,
                        fontSize = 15.sp,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "清空",
                        color = palette.accent,
                        fontSize = 13.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onClearLogs() }
                            .padding(4.dp),
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = state.logs.ifEmpty { listOf("—") }.joinToString("\n"),
                    color = if (state.logs.isEmpty()) palette.secondaryLabel else palette.label,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                )
            }
        }
    }
}

@Composable
private fun CheckChip(label: String, selected: Boolean, palette: com.neverlose.android.ui.QxPalette, onClick: () -> Unit) {
    Text(
        text = label,
        color = if (selected) Color.White else palette.label,
        fontSize = 12.sp,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) palette.accent else palette.background)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
    )
}
