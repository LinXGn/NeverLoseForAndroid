package com.neverlose.android.features.ui.page.tools

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import com.neverlose.android.ui.QxRow
import com.neverlose.android.ui.QxChevron
import com.neverlose.android.ui.QxDivider
import com.neverlose.android.R
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.neverlose.android.ui.QxCard
import com.neverlose.android.ui.QxPalette
import com.neverlose.android.ui.rememberQxPalette
import java.util.Locale

@Immutable
data class SpeedTestUiState(
    val liveMbps: Float = 0f,
    val isRunning: Boolean = false,
    val message: String? = null,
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
    val results = listOf(state.downloadText, state.uploadText, state.pingText, state.jitterText)
    val error = state.message ?: if (!state.isRunning && results.any { it == "Error" || it == "N/A" })
        "部分测试未取得有效数据，请检查网络或更换线路后重试" else null
    QxToolFrame(title = "网速测试", palette = palette, onBack = onBack) {
        QxCard(palette = palette) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(if (state.isRunning) "测速中" else "实时速度", color = palette.secondaryLabel, fontSize = 12.sp)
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
                if (error != null) {
                    Text(error, color = palette.red, fontSize = 13.sp)
                }
                if (state.isRunning) {
                    androidx.compose.material3.LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        color = palette.accent, trackColor = palette.separator,
                    )
                }
                Spacer(Modifier.height(10.dp))
                QxToolButton(
                    text = if (state.isRunning) "停止测试" else "开始测速",
                    palette = palette,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { if (state.isRunning) onStop() else onStartFull() },
                )
            }
        }
        QxCard(palette = palette) {
            SpeedMetric("下载", state.downloadText, R.drawable.ic_download, palette.accent,
                palette, state.isRunning, onTestDownload)
            QxDivider(palette, 60.dp)
            SpeedMetric("上传", state.uploadText, R.drawable.ic_upload, palette.green,
                palette, state.isRunning, onTestUpload)
            QxDivider(palette, 60.dp)
            SpeedMetric("延迟", state.pingText, R.drawable.ic_baseline_speed_24, palette.orange,
                palette, state.isRunning, onTestPing)
            QxDivider(palette, 60.dp)
            SpeedMetric("抖动", state.jitterText, R.drawable.ic_baseline_shutter_speed_24, palette.purple,
                palette, state.isRunning, onTestJitter)
        }
        Text(
            if (state.isRunning) "测试进行中，可随时停止" else "轻点单项可单独测试。测速会消耗流量。",
            color = palette.secondaryLabel,
            fontSize = 13.sp,
            modifier = Modifier.padding(horizontal = 12.dp),
        )
    }
}

@Composable
private fun SpeedMetric(
    title: String,
    value: String,
    icon: Int,
    tint: Color,
    palette: QxPalette,
    running: Boolean,
    test: () -> Unit,
) {
    QxRow(
        title = title,
        palette = palette,
        value = when (value) {
            "" -> "—"
            "Error" -> "测试失败"
            "N/A" -> "暂无数据"
            else -> value
        },
        leading = {
            Icon(
                painterResource(icon), contentDescription = null, tint = tint,
                modifier = Modifier.size(34.dp)
                    .background(tint.copy(alpha = .12f), RoundedCornerShape(10.dp))
                    .padding(6.dp),
            )
        },
        trailing = { if (!running) QxChevron(palette) },
        onClick = if (running) null else test,
    )
}
