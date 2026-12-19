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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.database.ProxyEntity
import com.neverlose.app.ProfilesViewModel

data class QxHomeCallbacks(
    val onToggleConnection: () -> Unit,
    val onOpenNodes: () -> Unit,
    val onOpenGroups: () -> Unit,
    val onOpenRoute: () -> Unit,
    val onOpenLogs: () -> Unit,
    val onOpenSettings: () -> Unit,
    val onAddProfile: () -> Unit,
    val onOpenAtoms: () -> Unit,
    val onSelectProfile: (ProxyEntity) -> Unit,
)

@Composable
fun QxHomeScreen(
    runtime: QxRuntimeState,
    viewModel: ProfilesViewModel,
    callbacks: QxHomeCallbacks,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val palette = rememberQxPalette()
    val selectedProfile = state.profiles.firstOrNull { it.id == state.selectedProxyId }
    val selectedGroup = state.groups.firstOrNull { it.id == state.selectedGroupId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(palette.background, palette.background, palette.card)))
            .statusBarsPadding(),
    ) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 10.dp, top = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.qx_internal_name),
                            color = palette.label,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = stringResource(R.string.qx_home_subtitle),
                            color = palette.secondaryLabel,
                            fontSize = 12.sp,
                        )
                    }
                    IconButton(onClick = callbacks.onOpenAtoms) {
                        Icon(
                            painter = painterResource(R.drawable.ic_baseline_grid_3x3_24),
                            contentDescription = stringResource(R.string.qx_atoms_title),
                            tint = palette.label,
                        )
                    }
                    QxSwitch(
                        checked = runtime.serviceState.canStop,
                        palette = palette,
                        onCheckedChange = { callbacks.onToggleConnection() },
                    )
                }
            }
            item(key = "current") {
                QxCurrentNodeCard(profile = selectedProfile, palette = palette)
            }
            item(key = "traffic") {
                QxTrafficCard(runtime = runtime, palette = palette)
            }
            item(key = "shortcuts") {
                QxShortcuts(palette = palette, callbacks = callbacks)
            }
            item(key = "nodes_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 20.dp, top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = selectedGroup?.name ?: stringResource(R.string.qx_nav_nodes),
                        color = palette.label,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = stringResource(R.string.qx_manage),
                        color = palette.accent,
                        fontSize = 13.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = callbacks.onOpenNodes)
                            .padding(4.dp),
                    )
                }
            }
            if (!state.isLoading && state.profiles.isEmpty()) {
                item(key = "empty") {
                    QxCard(palette = palette, modifier = Modifier.padding(horizontal = 20.dp)) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = stringResource(R.string.qx_empty_proxies),
                                color = palette.secondaryLabel,
                                fontSize = 13.sp,
                            )
                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = callbacks.onAddProfile,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = palette.accent,
                                    contentColor = Color.White,
                                ),
                            ) {
                                Text(text = stringResource(R.string.qx_add_profile))
                            }
                        }
                    }
                }
            } else {
                items(state.profiles, key = { it.id }) { profile ->
                    QxProfileRow(
                        profile = profile,
                        selected = profile.id == state.selectedProxyId,
                        palette = palette,
                        onClick = { callbacks.onSelectProfile(profile) },
                    )
                }
            }
        }
    }
}

@Composable
private fun QxCurrentNodeCard(profile: ProxyEntity?, palette: QxPalette) {
    QxCard(palette = palette, modifier = Modifier.padding(horizontal = 20.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.accent.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = profile?.displayName()?.take(1)?.uppercase() ?: "∞",
                    color = palette.accent,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = profile?.displayName() ?: stringResource(R.string.qx_no_proxy),
                    color = palette.label,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (profile != null) {
                        "${profile.displayType()} · ${profile.displayAddress()}"
                    } else {
                        "从下方选择一个节点"
                    },
                    color = palette.secondaryLabel,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (profile != null) {
                val tested = profile.status == 1 && profile.ping > 0
                Text(
                    text = if (tested) "${profile.ping} ms" else "--",
                    color = if (!tested) palette.secondaryLabel else if (profile.ping < 150) palette.green else palette.orange,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }
}

@Composable
private fun QxTrafficCard(runtime: QxRuntimeState, palette: QxPalette) {
    QxCard(palette = palette, modifier = Modifier.padding(horizontal = 20.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.Bottom) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "上传", color = palette.secondaryLabel, fontSize = 11.sp)
                    Text(
                        text = qxFormatSpeed(runtime.txRate),
                        color = palette.label,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Column {
                    Text(text = "下载", color = palette.secondaryLabel, fontSize = 11.sp)
                    Text(
                        text = qxFormatSpeed(runtime.rxRate),
                        color = palette.label,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            QxDivider(palette, inset = 0.dp)
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(
                        R.string.qx_session_traffic,
                        qxFormatBytes(runtime.txTotal),
                        qxFormatBytes(runtime.rxTotal),
                    ),
                    color = palette.secondaryLabel,
                    fontSize = 11.sp,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = stringResource(
                        R.string.qx_total_traffic,
                        qxFormatBytes(runtime.grandTx),
                        qxFormatBytes(runtime.grandRx),
                    ),
                    color = palette.secondaryLabel,
                    fontSize = 11.sp,
                )
            }
        }
    }
}

@Composable
private fun QxShortcuts(palette: QxPalette, callbacks: QxHomeCallbacks) {
    val entries = listOf(
        Triple("节点", R.drawable.ic_baseline_view_list_24, callbacks.onOpenNodes),
        Triple("分流", R.drawable.ic_maps_directions, callbacks.onOpenRoute),
        Triple("策略组", R.drawable.ic_baseline_layers_24, callbacks.onOpenGroups),
        Triple("日志", R.drawable.ic_baseline_bug_report_24, callbacks.onOpenLogs),
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        entries.forEach { (label, icon, action) ->
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(palette.card.copy(alpha = 0.9f))
                    .clickable(onClick = action)
                    .padding(vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(
                    painter = painterResource(icon),
                    contentDescription = label,
                    tint = palette.accent,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(Modifier.height(6.dp))
                Text(text = label, color = palette.label, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun QxProfileRow(
    profile: ProxyEntity,
    selected: Boolean,
    palette: QxPalette,
    onClick: () -> Unit,
) {
    val tested = profile.status == 1 && profile.ping > 0
    QxCard(
        palette = palette,
        modifier = Modifier
            .padding(horizontal = 20.dp)
            .border(
                width = if (selected) 1.dp else 0.dp,
                color = if (selected) palette.accent.copy(alpha = 0.45f) else Color.Transparent,
                shape = RoundedCornerShape(20.dp),
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .clickable(onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = profile.displayName(),
                    color = if (selected) palette.accent else palette.label,
                    fontSize = 15.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = profile.displayType(),
                    color = palette.secondaryLabel,
                    fontSize = 11.sp,
                )
            }
            Text(
                text = if (tested) "${profile.ping} ms" else "--",
                color = if (!tested) palette.secondaryLabel else if (profile.ping < 150) palette.green else palette.orange,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
            )
            Spacer(Modifier.width(8.dp))
            Icon(
                painter = painterResource(R.drawable.ic_mtrl_checked_circle),
                contentDescription = null,
                tint = if (selected) palette.accent else Color.Transparent,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}
