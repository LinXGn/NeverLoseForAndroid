package com.neverlose.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.neko.hostnamefinder.HostnameFinder
import com.neko.hostpotproxy.ui.ProxySettings
import com.neko.hosttoip.HostToIP
import com.neko.ip.hostchecker.HostChecker
import com.neko.speedtest.SpeedTestActivity
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.ui.StunActivity
import com.neverlose.app.MieruPlugin
import com.neverlose.app.ToolsCallbacks
import com.neverlose.app.ToolsUiState

private data class QxTool(
    val label: String,
    val desc: String,
    val icon: Int,
    val target: Class<*>,
)

@Composable
fun QxToolsScreen(
    state: ToolsUiState,
    callbacks: ToolsCallbacks,
    onBack: (() -> Unit)? = null,
) {
    val palette = rememberQxPalette()
    var showResetConfirm by rememberSaveable { mutableStateOf(false) }

    val tools = remember {
        listOf(
            QxTool("STUN 测试", "探测当前网络的 NAT 类型", R.drawable.ic_baseline_nat_24, StunActivity::class.java),
            QxTool("主机名探测", "查找同一服务器上的其他站点", R.drawable.ic_domain, HostnameFinder::class.java),
            QxTool("域名解析", "把主机名解析成 IP 地址", R.drawable.ic_ip_info, HostToIP::class.java),
            QxTool("热点共享", "把本机代理共享给其他设备", R.drawable.ic_wifi, ProxySettings::class.java),
            QxTool("主机体检", "检查主机名的连通与状态", R.drawable.ic_baseline_security_24, HostChecker::class.java),
            QxTool("网速测试", "测量当前连接速率", R.drawable.ic_baseline_speed_24, SpeedTestActivity::class.java),
        )
    }

    QxScaffold(
        title = stringResource(R.string.qx_tools_title),
        palette = palette,
        onBack = onBack,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "hero") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(Brush.linearGradient(listOf(palette.accent, palette.purple)))
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "∞",
                        color = Color.White,
                        fontSize = 46.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "无限工具箱",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "更快 · 更稳 · 更轻",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 12.sp,
                        )
                    }
                }
            }
            tools.chunked(2).forEachIndexed { rowIndex, pair ->
                item(key = "tools_$rowIndex") {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEach { tool ->
                            QxToolCard(
                                modifier = Modifier.weight(1f),
                                tool = tool,
                                palette = palette,
                                onClick = { callbacks.onLaunchTool(tool.target) },
                            )
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
            item(key = "mieru") {
                val context = LocalContext.current
                val installed = remember { MieruPlugin.isInstalled(context) }
                QxCard(palette = palette) {
                    QxRow(
                        title = "Mieru 插件",
                        subtitle = if (installed) {
                            "已安装 · 点击重新安装或更新"
                        } else {
                            "内置 3.40.0 (arm64-v8a) · 点击安装"
                        },
                        palette = palette,
                        onClick = { MieruPlugin.install(context) },
                        leading = {
                            Icon(
                                painter = painterResource(R.drawable.ic_hardware_router),
                                contentDescription = null,
                                tint = palette.accent,
                                modifier = Modifier.size(20.dp),
                            )
                        },
                        trailing = { QxChevron(palette) },
                    )
                }
            }
            item(key = "other_label") {
                QxSectionLabel(
                    text = stringResource(R.string.qx_other),
                    palette = palette,
                    modifier = Modifier.padding(start = 2.dp, top = 4.dp),
                )
            }
            item(key = "backup") {
                QxCard(palette = palette) {
                    QxRow(
                        title = stringResource(R.string.qx_tools_backup),
                        subtitle = stringResource(R.string.qx_backup_all_hint),
                        palette = palette,
                        onClick = { callbacks.onExportBackup(true, true, true) },
                        trailing = { QxChevron(palette) },
                    )
                    QxDivider(palette)
                    QxRow(
                        title = stringResource(R.string.qx_share_backup),
                        palette = palette,
                        onClick = { callbacks.onShareBackup(true, true, true) },
                        trailing = { QxChevron(palette) },
                    )
                    QxDivider(palette)
                    QxRow(
                        title = stringResource(R.string.qx_tools_restore),
                        subtitle = if (state.isImporting) stringResource(R.string.qx_importing) else null,
                        palette = palette,
                        onClick = { if (!state.isImporting) callbacks.onPickImportFile() },
                        trailing = { QxChevron(palette) },
                    )
                    QxDivider(palette)
                    QxRow(
                        title = stringResource(R.string.qx_tools_reset),
                        palette = palette,
                        onClick = { showResetConfirm = true },
                        trailing = { QxChevron(palette) },
                    )
                }
            }
        }
    }

    state.importCandidate?.let { candidate ->
        val parts = buildList {
            if (candidate.hasProfiles) add(stringResource(R.string.qx_nodes_title))
            if (candidate.hasRules) add(stringResource(R.string.qx_rules))
            if (candidate.hasSettings) add(stringResource(R.string.qx_settings_title))
        }
        AlertDialog(
            onDismissRequest = callbacks.onDismissImport,
            containerColor = palette.card,
            title = { Text(stringResource(R.string.qx_tools_restore), color = palette.label, fontWeight = FontWeight.SemiBold) },
            text = {
                Text(
                    text = stringResource(R.string.qx_import_confirm, parts.joinToString(" / ")),
                    color = palette.secondaryLabel,
                )
            },
            confirmButton = {
                TextButton(onClick = { callbacks.onConfirmImport(true, true, true) }) {
                    Text(stringResource(R.string.qx_ok), color = palette.accent)
                }
            },
            dismissButton = {
                TextButton(onClick = callbacks.onDismissImport) {
                    Text(stringResource(R.string.qx_cancel), color = palette.secondaryLabel)
                }
            },
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = palette.card,
            title = { Text(stringResource(R.string.qx_tools_reset), color = palette.label, fontWeight = FontWeight.SemiBold) },
            text = { Text(text = stringResource(R.string.qx_reset_confirm), color = palette.secondaryLabel) },
            confirmButton = {
                TextButton(onClick = {
                    showResetConfirm = false
                    callbacks.onResetSettings()
                }) {
                    Text(stringResource(R.string.qx_ok), color = palette.red)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text(stringResource(R.string.qx_cancel), color = palette.secondaryLabel)
                }
            },
        )
    }
}

@Composable
private fun QxToolCard(
    modifier: Modifier,
    tool: QxTool,
    palette: QxPalette,
    onClick: () -> Unit,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(palette.card.copy(alpha = 0.86f))
            .border(1.dp, Color.White.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(14.dp),
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(palette.accent.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(tool.icon),
                contentDescription = tool.label,
                tint = palette.accent,
                modifier = Modifier.size(22.dp),
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = tool.label,
            color = palette.label,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = tool.desc,
            color = palette.secondaryLabel,
            fontSize = 11.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
