package com.neverlose.android.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.neverlose.android.components.hostnamefinder.HostnameFinder
import com.neverlose.android.components.hostpotproxy.ui.ProxySettings
import com.neverlose.android.components.hosttoip.HostToIP
import com.neverlose.android.components.ip.hostchecker.HostChecker
import com.neverlose.android.components.speedtest.SpeedTestActivity
import com.neverlose.android.R
import com.neverlose.android.ui.StunActivity
import com.neverlose.android.presentation.MieruPlugin
import com.neverlose.android.presentation.ToolsCallbacks
import com.neverlose.android.presentation.ToolsUiState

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
            tools.chunked(2).forEachIndexed { rowIndex, pair ->
                item(key = "tools_$rowIndex") {
                    Row(Modifier.height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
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
                val bundled = remember { MieruPlugin.isBundled(context) }
                QxCard(palette = palette) {
                    QxRow(
                        title = "Mieru 插件",
                        subtitle = when {
                            installed -> "已安装"
                            bundled -> "3.40.0 · arm64-v8a · 点击安装"
                            else -> "当前安装包未包含适用的插件"
                        },
                        palette = palette,
                        onClick = if (bundled) {
                            {
                                runCatching { MieruPlugin.install(context) }.onFailure {
                                    android.widget.Toast.makeText(context, "无法打开安装程序", android.widget.Toast.LENGTH_SHORT).show()
                                }
                            }
                        } else null,
                        leading = {
                            QxIconTile(R.drawable.ic_hardware_router, palette.navAccent)
                        },
                        trailing = { if (bundled) QxChevron(palette) },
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
            .fillMaxHeight()
            .glassSurface(palette, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(14.dp),
    ) {
        val tileColor = when (tool.icon) {
            R.drawable.ic_domain -> palette.purple
            R.drawable.ic_ip_info -> palette.teal
            R.drawable.ic_wifi -> palette.green
            R.drawable.ic_baseline_security_24 -> palette.orange
            R.drawable.ic_baseline_speed_24 -> palette.pink
            else -> palette.navAccent
        }
        QxIconTile(tool.icon, tileColor)
        Spacer(Modifier.height(10.dp))
        Text(
            text = tool.label,
            color = palette.label,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = tool.desc,
            color = palette.secondaryLabel,
            fontSize = 12.sp,
            lineHeight = 17.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
