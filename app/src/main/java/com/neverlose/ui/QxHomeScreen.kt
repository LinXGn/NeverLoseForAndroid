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
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.bg.BaseService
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
            .background(Brush.verticalGradient(listOf(palette.background, palette.card)))
            .statusBarsPadding(),
    ) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 104.dp),
        ) {
            item(key = "top") {
                QxTopBar(
                    runtime = runtime,
                    profile = selectedProfile,
                    groupName = selectedGroup?.name.orEmpty(),
                    palette = palette,
                    onToggleConnection = callbacks.onToggleConnection,
                    onOpenAtoms = callbacks.onOpenAtoms,
                )
            }
            item(key = "traffic") {
                QxTrafficBar(runtime = runtime, palette = palette)
            }
            item(key = "modules") {
                QxModuleCards(palette = palette, callbacks = callbacks)
            }
            item(key = "proxy_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 8.dp, top = 16.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "PROXY",
                        color = palette.secondaryLabel,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp,
                    )
                    Text(
                        text = "▾",
                        color = palette.secondaryLabel,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(start = 4.dp),
                    )
                    Spacer(Modifier.weight(1f))
                    QxIconButton(
                        icon = R.drawable.ic_baseline_more_vert_24,
                        contentDescription = stringResource(R.string.qx_manage),
                        tint = palette.secondaryLabel,
                        onClick = callbacks.onOpenNodes,
                    )
                }
            }
            item(key = "group_card") {
                QxCard(palette = palette, modifier = Modifier.padding(horizontal = 16.dp)) {
                    QxRow(
                        title = selectedGroup?.name ?: stringResource(R.string.qx_ungrouped),
                        subtitle = stringResource(R.string.qx_node_count, selectedGroup?.count ?: 0),
                        palette = palette,
                        onClick = callbacks.onOpenGroups,
                        leading = {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(palette.teal),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "NL",
                                    color = Color.White,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        },
                        trailing = { QxChevron(palette) },
                    )
                }
            }
            if (!state.isLoading && state.profiles.isEmpty()) {
                item(key = "empty") {
                    QxCard(
                        palette = palette,
                        modifier = Modifier
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = stringResource(R.string.qx_empty_proxies),
                                color = palette.secondaryLabel,
                                fontSize = 14.sp,
                            )
                            Spacer(Modifier.height(10.dp))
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
                item(key = "list_header") {
                    Column(modifier = Modifier.padding(top = 10.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = selectedGroup?.name ?: "",
                                color = palette.secondaryLabel,
                                fontSize = 12.sp,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = stringResource(R.string.qx_node_count, state.profiles.size),
                                color = palette.secondaryLabel,
                                fontSize = 12.sp,
                            )
                        }
                    }
                }
                itemsIndexed(state.profiles, key = { _, item -> item.id }) { index, profile ->
                    val last = index == state.profiles.lastIndex
                    QxNodeRow(
                        profile = profile,
                        selected = profile.id == state.selectedProxyId,
                        palette = palette,
                        shape = RoundedCornerShape(
                            topStart = 12.dp,
                            topEnd = 12.dp,
                            bottomStart = if (last) 12.dp else 0.dp,
                            bottomEnd = if (last) 12.dp else 0.dp,
                        ),
                        showDivider = !last,
                        onClick = { callbacks.onSelectProfile(profile) },
                    )
                }
            }
        }
    }
}

@Composable
private fun QxTopBar(
    runtime: QxRuntimeState,
    profile: ProxyEntity?,
    groupName: String,
    palette: QxPalette,
    onToggleConnection: () -> Unit,
    onOpenAtoms: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 12.dp, top = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(palette.teal),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = profile?.displayName()?.take(1)?.uppercase() ?: "NL",
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = profile?.displayName() ?: stringResource(R.string.qx_no_proxy),
                color = if (runtime.serviceState.connected) palette.teal else palette.label,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = if (profile != null) {
                    "${profile.displayType()} · ${profile.displayAddress()}"
                } else {
                    groupName.ifBlank { stringResource(R.string.qx_home_subtitle) }
                },
                color = palette.secondaryLabel,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(8.dp))
        IconButton(onClick = onOpenAtoms) {
            Icon(
                painter = painterResource(R.drawable.ic_baseline_grid_3x3_24),
                contentDescription = stringResource(R.string.qx_atoms_title),
                tint = palette.label,
            )
        }
        QxSwitch(
            checked = runtime.serviceState.canStop,
            palette = palette,
            onCheckedChange = { onToggleConnection() },
        )
    }
}

@Composable
private fun QxTrafficBar(runtime: QxRuntimeState, palette: QxPalette) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(palette.card.copy(alpha = 0.86f))
            .border(1.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "↑ " + qxFormatSpeed(runtime.txRate),
                color = palette.accent,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.width(14.dp))
            Text(
                text = "↓ " + qxFormatSpeed(runtime.rxRate),
                color = palette.green,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = stringResource(
                R.string.qx_session_traffic,
                qxFormatBytes(runtime.txTotal),
                qxFormatBytes(runtime.rxTotal),
            ),
            color = palette.secondaryLabel,
            fontSize = 11.sp,
        )
        Spacer(Modifier.height(2.dp))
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

@Composable
private fun QxModuleCards(palette: QxPalette, callbacks: QxHomeCallbacks) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        QxModuleCard(
            modifier = Modifier.weight(1f),
            color = palette.teal,
            icon = R.drawable.ic_baseline_view_list_24,
            label = stringResource(R.string.qx_module_nodes),
            onClick = callbacks.onOpenNodes,
        )
        QxModuleCard(
            modifier = Modifier.weight(1f),
            color = palette.purple,
            icon = R.drawable.ic_maps_directions,
            label = stringResource(R.string.qx_module_route),
            onClick = callbacks.onOpenRoute,
        )
        QxModuleCard(
            modifier = Modifier.weight(1f),
            color = palette.pink,
            icon = R.drawable.ic_baseline_layers_24,
            label = stringResource(R.string.qx_module_groups),
            onClick = callbacks.onOpenGroups,
        )
        QxModuleCard(
            modifier = Modifier.weight(1f),
            color = palette.accent,
            icon = R.drawable.ic_baseline_bug_report_24,
            label = stringResource(R.string.qx_module_logs),
            onClick = callbacks.onOpenLogs,
        )
    }
}

@Composable
private fun QxModuleCard(
    modifier: Modifier,
    color: Color,
    icon: Int,
    label: String,
    onClick: () -> Unit,
) {
    Column(
        modifier = modifier
            .height(62.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(color)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            painter = painterResource(id = icon),
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(22.dp),
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
        )
    }
}

@Composable
private fun QxNodeRow(
    profile: ProxyEntity,
    selected: Boolean,
    palette: QxPalette,
    shape: RoundedCornerShape,
    showDivider: Boolean,
    onClick: () -> Unit,
) {
    val tested = profile.status == 1 && profile.ping > 0
    val pingColor = when {
        !tested -> palette.secondaryLabel
        profile.ping < 100 -> palette.green
        profile.ping < 300 -> palette.orange
        else -> palette.red
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(palette.card)
                .clickable(onClick = onClick)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(palette.background),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = profile.displayName().take(1).uppercase(),
                    color = palette.accent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (selected) {
                        Icon(
                            painter = painterResource(R.drawable.ic_mtrl_checked_circle),
                            contentDescription = null,
                            tint = palette.teal,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                    }
                    Text(
                        text = profile.displayName(),
                        color = if (selected) palette.teal else palette.label,
                        fontSize = 15.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = profile.displayType(),
                    color = palette.secondaryLabel,
                    fontSize = 10.sp,
                    maxLines = 1,
                )
            }
            Text(
                text = if (tested) "${profile.ping} ms" else "--",
                color = pingColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
            )
        }
        if (showDivider) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 46.dp)
                    .height(0.5.dp)
                    .background(palette.separator),
            )
        }
    }
}
