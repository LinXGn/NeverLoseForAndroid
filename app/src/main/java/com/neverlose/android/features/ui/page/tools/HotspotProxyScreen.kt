package com.neverlose.android.features.ui.page.tools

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
import com.neverlose.android.ui.QxCard
import com.neverlose.android.ui.rememberQxPalette

@Immutable
data class HotspotProxyUiState(
    val localIp: String = "127.0.0.1",
    val isRunning: Boolean = false,
    val port: Int = 0,
    val isBound: Boolean = false,
)

@Composable
fun HotspotProxyScreen(
    state: HotspotProxyUiState,
    onToggleProxy: () -> Unit,
    onCopyIp: () -> Unit,
    onBack: () -> Unit,
) {
    val palette = rememberQxPalette()
    QxToolFrame(title = "热点共享", palette = palette, onBack = onBack) {
        QxCard(palette = palette) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text("本机代理地址", color = palette.secondaryLabel, fontSize = 12.sp)
                Text(
                    text = state.localIp,
                    color = palette.label,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = buildString {
                        append(if (state.isRunning) "共享已开启" else "共享未开启")
                        if (state.port > 0) append(" · 端口 ${state.port}")
                        if (state.isBound) append(" · 已绑定")
                    },
                    color = palette.secondaryLabel,
                    fontSize = 12.sp,
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    QxToolButton(
                        text = if (state.isRunning) "停止共享" else "开始共享",
                        palette = palette,
                        modifier = Modifier.weight(1f),
                        onClick = onToggleProxy,
                    )
                    OutlinedButton(
                        onClick = onCopyIp,
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Text("复制地址")
                    }
                }
            }
        }
        Text(
            text = "把本机代理共享给同一热点下的其他设备。",
            color = palette.secondaryLabel,
            fontSize = 12.sp,
        )
    }
}
