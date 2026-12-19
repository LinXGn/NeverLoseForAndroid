package com.neverlose.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.neko.hostnamefinder.HostnameFinder
import com.neko.hostpotproxy.ui.ProxySettings
import com.neko.hosttoip.HostToIP
import com.neko.ip.hostchecker.HostChecker
import com.neko.speedtest.SpeedTestActivity
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.ui.StunActivity
import top.nkbe.mikubox.ui.page.tools.ToolsCallbacks
import top.nkbe.mikubox.ui.page.tools.ToolsUiState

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
            Triple(R.string.stun_test, R.string.stun_test_summary, R.drawable.ic_baseline_nat_24) to StunActivity::class.java,
            Triple(R.string.hostname_finder, R.string.hostname_finder_summary, R.drawable.ic_domain) to HostnameFinder::class.java,
            Triple(R.string.host_to_ip, R.string.host_to_ip_summary, R.drawable.ic_ip_info) to HostToIP::class.java,
            Triple(R.string.hotspot_proxy_title, R.string.hotspot_proxy_summay, R.drawable.ic_wifi) to ProxySettings::class.java,
            Triple(R.string.hostchecker_title, R.string.hostchecker_summay, R.drawable.ic_baseline_security_24) to HostChecker::class.java,
            Triple(R.string.speedtest, R.string.summary_speed_test, R.drawable.ic_baseline_speed_24) to SpeedTestActivity::class.java,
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
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                QxSectionLabel(stringResource(R.string.qx_tools_network), palette, Modifier.padding(start = 0.dp, top = 0.dp))
            }
            item {
                QxCard(palette = palette) {
                    tools.forEachIndexed { index, (info, clazz) ->
                        val (titleRes, summaryRes, iconRes) = info
                        QxRow(
                            title = stringResource(titleRes),
                            subtitle = stringResource(summaryRes),
                            palette = palette,
                            onClick = { callbacks.onLaunchTool(clazz) },
                            leading = {
                                Icon(
                                    painter = painterResource(id = iconRes),
                                    contentDescription = null,
                                    tint = palette.accent,
                                    modifier = Modifier.size(20.dp),
                                )
                            },
                            trailing = { QxChevron(palette) },
                        )
                        if (index != tools.lastIndex) {
                            QxDivider(palette)
                        }
                    }
                }
            }
            item {
                QxSectionLabel(stringResource(R.string.qx_other), palette, Modifier.padding(start = 0.dp))
            }
            item {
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
            text = {
                Text(text = stringResource(R.string.qx_reset_confirm), color = palette.secondaryLabel)
            },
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
