package com.neverlose.legacy.ui.page.tools

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.neverlose.ui.QxCard
import com.neverlose.ui.QxPalette
import com.neverlose.ui.rememberQxPalette
import java.util.Locale

@Immutable
data class SpeedTestUiState(
    val liveMbps: Float = 0f,
    val isRunning: Boolean = false,
    val downloadText: String = "",
    val uploadText: String = "",
    val pingText: String = "",
    val jitterText: String = "",
)

@Composable
fun SpeedTestScreen(
    state: SpeedTestUiState,
    onStartFull: () -> Unit,
    onStop: () -> Unit,
    onTestDownload: () -> Unit,
    onTestUpload: () -> Unit,
    onTestPing: () -> Unit,
    onTestJitter: () -> Unit,
    onBack: () -> Unit,
) {
    val palette = rememberQxPalette()
    QxToolFrame(title = "网速测试", palette = palette, onBack = onBack) {
        QxCard(palette = palette) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("实时速度", color = palette.secondaryLabel, fontSize = 12.sp)
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = String.format(Locale.US, "%.1f", state.liveMbps),
                        color = palette.label,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = " Mbps",
                        color = palette.secondaryLabel,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(bottom = 6.dp),
                    )
                }
                Spacer(Modifier.height(10.dp))
                QxToolButton(
                    text = if (state.isRunning) "停止测试" else "开始测速",
                    palette = palette,
                    modifier = Modifier.fillMaxWidth(),
                    loading = state.isRunning,
                    onClick = { if (state.isRunning) onStop() else onStartFull() },
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SpeedMetric("下载", state.downloadText, palette, Modifier.weight(1f))
            SpeedMetric("上传", state.uploadText, palette, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SpeedMetric("延迟", state.pingText, palette, Modifier.weight(1f))
            SpeedMetric("抖动", state.jitterText, palette, Modifier.weight(1f))
        }
        QxCard(palette = palette) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(
                    "下载" to onTestDownload,
                    "上传" to onTestUpload,
                    "延迟" to onTestPing,
                    "抖动" to onTestJitter,
                ).forEach { (label, action) ->
                    OutlinedButton(
                        onClick = action,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text(label, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun SpeedMetric(title: String, value: String, palette: QxPalette, modifier: Modifier) {
    QxCard(palette = palette, modifier = modifier) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, color = palette.secondaryLabel, fontSize = 11.sp)
            Spacer(Modifier.height(4.dp))
            Text(
                text = value.ifBlank { "--" },
                color = if (value.isBlank()) palette.secondaryLabel else palette.label,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}
