package com.neverlose.ui

import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.IconToggleButton
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.Role
import io.nekohasekai.sagernet.bg.BaseService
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.compositeOver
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
    val context = LocalContext.current
    val prefs = remember(context) { context.getSharedPreferences("dashboard", 0) }
    var favorites by remember(prefs) { mutableStateOf(prefs.getStringSet("favorites", emptySet()).orEmpty().toSet()) }
    var favoritesOnly by rememberSaveable { mutableStateOf(false) }
    var region by rememberSaveable(state.selectedGroupId) { mutableStateOf("") }
    val flags = remember(state.profiles) {
        val flag = Regex("[🇦-🇿]{2}")
        state.profiles.associate { it.id to flag.find(it.displayName())?.value }
    }
    val activeRegion = region.takeIf { it in flags.values }.orEmpty()
    val orderKey = "profile_order_${state.selectedGroupId}"
    var order by remember(prefs, orderKey) { mutableIntStateOf(prefs.getInt(orderKey, 0)) }
    val visible = remember(state.profiles, flags, favoritesOnly, favorites, activeRegion, order) {
        val filtered = state.profiles.filter { profile ->
            (!favoritesOnly || profile.id.toString() in favorites) &&
                (activeRegion.isEmpty() || flags[profile.id] == activeRegion)
        }
        orderProfiles(filtered, order)
    }
    val selectedGroup = state.groups.firstOrNull { it.id == state.selectedGroupId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .navigationBarsPadding()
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
                    Text(
                        stringResource(R.string.qx_internal_name),
                        modifier = Modifier.weight(1f), color = palette.label,
                        fontWeight = FontWeight.Bold, fontSize = 26.sp, letterSpacing = (-0.8).sp,
                    )
                    QxIconButton(R.drawable.ic_baseline_grid_3x3_24,
                        stringResource(R.string.qx_atoms_title), palette.secondaryLabel, callbacks.onOpenAtoms)
                    QxIconButton(R.drawable.ic_action_settings,
                        stringResource(R.string.qx_nav_settings), palette.secondaryLabel, callbacks.onOpenSettings)
                }
            }
            item(key = "connection") {
                QxConnectionPanel(
                    runtime, selectedProfile?.displayName() ?: state.selectedProxyName,
                    state.isLoading, callbacks,
                )
            }
            item(key = "traffic") {
                QxTrafficCard(runtime, palette)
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
                        text = selectedGroup?.name?.takeIf { it.isNotBlank() } ?: stringResource(R.string.qx_nav_nodes),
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
            if (state.groups.size > 1) item(key = "group_switcher") {
                Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.groups.forEach { group ->
                        FilterChip(selected = group.id == state.selectedGroupId,
                            onClick = { viewModel.selectGroup(group.id) },
                            label = { Text(group.name) })
                    }
                }
            }
            if (selectedGroup?.isSubscription == true) item(key = "subscription_status") {
                val updated = selectedGroup.updatedAtSeconds
                val label = if (updated > 0) stringResource(R.string.dashboard_updated,
                    java.text.DateFormat.getDateTimeInstance(java.text.DateFormat.SHORT, java.text.DateFormat.SHORT)
                        .format(java.util.Date(updated * 1000L))) else stringResource(R.string.dashboard_never_updated)
                Text(label, Modifier.padding(horizontal = 20.dp).clickable(onClick = callbacks.onOpenGroups),
                    color = palette.secondaryLabel, fontSize = 13.sp)
            }
            if (state.isLoading) {
                item { LinearProgressIndicator(Modifier.fillMaxWidth().padding(horizontal = 16.dp), color = palette.accent) }
            } else if (state.profiles.isEmpty()) {
                item(key = "empty") {
                    QxCard(palette = palette, modifier = Modifier.padding(horizontal = 16.dp)) {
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
                                    contentColor = palette.onAccent,
                                ),
                            ) {
                                Text(text = stringResource(R.string.qx_add_profile))
                            }
                        }
                    }
                }
            } else {
                item(key = "order") {
                    QxSegmented(
                        options = listOf(stringResource(R.string.dashboard_default),
                            stringResource(R.string.dashboard_latency), stringResource(R.string.dashboard_name)),
                        selectedIndex = order,
                        palette = palette,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    ) { selected ->
                        order = selected
                        prefs.edit().putInt(orderKey, selected).apply()
                    }
                }
                item(key = "filters") {
                    Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = favoritesOnly, onClick = { favoritesOnly = !favoritesOnly },
                            label = { Text(stringResource(R.string.dashboard_favorites)) })
                        flags.values.filterNotNull().distinct().forEach { flag ->
                            FilterChip(selected = region == flag, onClick = { region = if (region == flag) "" else flag },
                                label = { Text(flag) })
                        }
                    }
                }
                if (visible.isEmpty()) item { Text(stringResource(R.string.dashboard_no_matches),
                    Modifier.padding(horizontal = 20.dp), color = palette.secondaryLabel) }
                items(visible, key = { it.id }) { profile ->
                    QxProfileRow(
                        profile = profile,
                        selected = profile.id == state.selectedProxyId,
                        palette = palette,
                        favorite = profile.id.toString() in favorites,
                        toggleFavorite = {
                            val id = profile.id.toString()
                            favorites = if (id in favorites) favorites - id else favorites + id
                            prefs.edit().putStringSet("favorites", favorites).apply()
                        },
                        onClick = { callbacks.onSelectProfile(profile) },
                    )
                }
            }
        }
    }
}

@Composable
private fun QxConnectionPanel(
    runtime: QxRuntimeState,
    nodeName: String,
    loading: Boolean,
    callbacks: QxHomeCallbacks,
) {
    val service = runtime.serviceState
    val connected = service.connected
    val stopping = service == BaseService.State.Stopping
    val add = !loading && nodeName.isBlank() && !service.canStop && !stopping
    val palette = rememberQxPalette()
    val highlight = if (connected) palette.accent else palette.secondaryLabel
    val surface = palette.panel ?: palette.accent.copy(alpha = if (connected) .10f else .045f).compositeOver(palette.card)
    val panelInk = if (palette.panel == null) palette.label else if (surface.luminance() > .179f) Color.Black else Color.White
    val statusInk = if (palette.panel == null) highlight else panelInk
    val status = when (service) {
        BaseService.State.Connected -> R.string.qx_status_connected
        BaseService.State.Connecting -> R.string.qx_status_connecting
        BaseService.State.Stopping -> R.string.qx_status_stopping
        else -> R.string.qx_status_idle
    }
    val action = when {
        stopping -> R.string.qx_status_stopping
        service.canStop -> R.string.dashboard_stop
        add -> R.string.qx_add_profile
        else -> R.string.connect
    }
    Box(
        Modifier.padding(horizontal = 16.dp).fillMaxWidth().clip(RoundedCornerShape(26.dp))
            .background(surface),
    ) {
        Column(Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).clickable(
                    enabled = !stopping && (!loading || service.canStop),
                    role = Role.Button, onClickLabel = stringResource(action),
                    onClick = if (add) callbacks.onAddProfile else callbacks.onToggleConnection,
                ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f).padding(end = 8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(8.dp).background(statusInk, CircleShape))
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(status), color = statusInk, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                    if (connected && runtime.connectedSince > 0) {
                        val seconds by produceState(0L, runtime.connectedSince) {
                            while (true) {
                                value = (android.os.SystemClock.elapsedRealtime() - runtime.connectedSince).coerceAtLeast(0) / 1000
                                kotlinx.coroutines.delay(1000)
                            }
                        }
                        Text("%02d:%02d:%02d".format(seconds / 3600, seconds / 60 % 60, seconds % 60),
                            color = panelInk, fontSize = 16.sp)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(stringResource(action), color = panelInk, fontSize = 26.sp,
                        lineHeight = 32.sp, fontWeight = FontWeight.Bold)
                }
                Box(
                    Modifier.size(76.dp).clip(CircleShape).background(highlight.copy(alpha = .17f))
                        .padding(7.dp).background(palette.card, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(Modifier.size(30.dp)) {
                        val ink = highlight
                        val line = 2.8.dp.toPx()
                        if (add) {
                            drawLine(ink, Offset(0f, center.y), Offset(size.width, center.y), line, StrokeCap.Round)
                        } else {
                            drawArc(ink, -52f, 284f, false, style = Stroke(line, cap = StrokeCap.Round))
                        }
                        drawLine(ink, Offset(center.x, 0f),
                            Offset(center.x, if (add) size.height else center.y), line, StrokeCap.Round)
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                    .background(palette.card)
                    .clickable(onClick = if (add) callbacks.onAddProfile else callbacks.onOpenNodes)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(painterResource(R.drawable.ic_baseline_layers_24), null, tint = highlight)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.dashboard_current), color = palette.secondaryLabel, fontSize = 11.sp)
                    Text(nodeName.ifBlank { stringResource(R.string.qx_no_proxy) },
                        color = palette.label, fontSize = 16.sp, fontWeight = FontWeight.SemiBold,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Text("›", color = palette.label, fontSize = 24.sp)
            }
        }
    }
}

@Composable
private fun QxTrafficCard(runtime: QxRuntimeState, palette: QxPalette) {
    var mode by rememberSaveable { mutableIntStateOf(0) }
    val (tx, rx) = when (mode) {
        1 -> qxFormatBytes(runtime.txTotal) to qxFormatBytes(runtime.rxTotal)
        2 -> qxFormatBytes(runtime.grandTx) to qxFormatBytes(runtime.grandRx)
        else -> if (runtime.serviceState.connected) {
            qxFormatSpeed(runtime.txRate) to qxFormatSpeed(runtime.rxRate)
        } else {
            qxFormatSpeed(0) to qxFormatSpeed(0)
        }
    }
    QxCard(palette, Modifier.padding(horizontal = 16.dp)) {
        Row(Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
            listOf(R.string.dashboard_live, R.string.dashboard_session, R.string.dashboard_all)
                .forEachIndexed { index, title ->
                    val active = mode == index
                    Box(
                        Modifier.weight(1f).clip(RoundedCornerShape(14.dp))
                            .background(if (active) palette.accent.copy(alpha = .12f) else Color.Transparent)
                            .selectable(active, role = Role.Tab, onClick = { mode = index })
                            .padding(vertical = 11.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(stringResource(title), fontSize = 13.sp, fontWeight = FontWeight.Medium,
                            color = if (active) palette.accent else palette.secondaryLabel)
                    }
                }
        }
        if (mode == 0 && runtime.samples.size > 1) {
            Canvas(Modifier.fillMaxWidth().padding(horizontal = 20.dp).height(56.dp)) {
                val peak = runtime.samples.maxOf { maxOf(it.first, it.second, 1L) }.toFloat()
                runtime.samples.zipWithNext().forEachIndexed { index, (a, b) ->
                    val x = size.width * index / 59
                    val next = size.width * (index + 1) / 59
                    fun y(rate: Long) = size.height * (1f - rate / peak)
                    drawLine(palette.teal, Offset(x, y(a.first)), Offset(next, y(b.first)), 2.dp.toPx())
                    drawLine(palette.purple, Offset(x, y(a.second)), Offset(next, y(b.second)), 2.dp.toPx())
                }
            }
        }
        Row(Modifier.padding(start = 20.dp, end = 12.dp, top = 6.dp, bottom = 18.dp)) {
            listOf(R.string.qx_download to rx, R.string.qx_upload to tx).forEachIndexed { i, (label, value) ->
                Column(Modifier.weight(1f)) {
                    Text((if (i == 0) "↓  " else "↑  ") + stringResource(label),
                        fontSize = 13.sp, color = if (i == 0) palette.teal else palette.purple)
                    Text(value, color = palette.label, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun QxShortcuts(palette: QxPalette, callbacks: QxHomeCallbacks) {
    val entries = listOf(
        Triple(stringResource(R.string.dashboard_add), R.drawable.ic_av_playlist_add, callbacks.onAddProfile),
        Triple(stringResource(R.string.qx_nav_route), R.drawable.ic_maps_directions, callbacks.onOpenRoute),
        Triple(stringResource(R.string.dashboard_groups), R.drawable.ic_baseline_layers_24, callbacks.onOpenGroups),
        Triple(stringResource(R.string.qx_logs_title), R.drawable.ic_baseline_bug_report_24, callbacks.onOpenLogs),
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        entries.forEachIndexed { index, (label, icon, action) ->
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(palette.card)
                    .clickable(onClick = action)
                    .padding(vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(
                    painter = painterResource(icon),
                    contentDescription = null,
                    tint = listOf(palette.accent, palette.purple, palette.orange, palette.teal)[index],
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
    favorite: Boolean,
    toggleFavorite: () -> Unit,
    palette: QxPalette,
    onClick: () -> Unit,
) {
    val favoriteLabel = stringResource(R.string.dashboard_favorites)
    QxCard(
        palette = palette,
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(20.dp)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(if (selected) palette.accent.copy(alpha = .09f) else Color.Transparent)
                .selectable(selected, role = Role.RadioButton, onClick = onClick)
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
            IconToggleButton(checked = favorite, onCheckedChange = { toggleFavorite() },
                modifier = Modifier.semantics { contentDescription = favoriteLabel }) {
                Text(if (favorite) "★" else "☆", color = if (favorite) palette.orange else palette.secondaryLabel, fontSize = 22.sp)
            }
            Text(
                text = profile.qxLatencyLabel(),
                color = profile.qxLatencyColor(palette),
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
