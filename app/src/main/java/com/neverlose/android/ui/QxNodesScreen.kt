package com.neverlose.android.ui

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import com.neverlose.android.database.ProxyEntity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.neverlose.android.R
import com.neverlose.android.presentation.ProfilesScreenCallbacks
import com.neverlose.android.presentation.ProfilesViewModel

@Composable
fun QxNodesScreen(
    viewModel: ProfilesViewModel,
    callbacks: ProfilesScreenCallbacks,
    onBack: (() -> Unit)? = null,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val flags = rememberRegionFlags(state.profiles)
    val palette = rememberQxPalette()
    var menuFor by remember { mutableStateOf<Long?>(null) }

    var order by rememberSaveable { mutableIntStateOf(0) }
    val profiles = remember(state.profiles, order) {
        orderProfiles(state.profiles, order)
    }
    var selecting by rememberSaveable(state.selectedGroupId) { mutableStateOf(false) }
    var picked by remember(state.selectedGroupId) { mutableStateOf(emptySet<Long>()) }
    var confirm by remember(state.selectedGroupId) { mutableStateOf(false) }
    var comparing by remember(profiles, state.selectedProxyId) { mutableStateOf(false) }
    if (comparing) {
        RouteComparison(profiles, state.selectedProxyId, { comparing = false }, callbacks.onSelectProfile)
    }
    val visibleIds = remember(profiles) { profiles.map { it.id }.toSet() }
    val selectedIds = picked.intersect(visibleIds)
    fun finishSelection() { selecting = false; picked = emptySet(); confirm = false }
    if (confirm) androidx.compose.material3.AlertDialog(
        onDismissRequest = { confirm = false },
        title = { Text(stringResource(R.string.batch_confirm, selectedIds.size)) },
        confirmButton = { androidx.compose.material3.TextButton(enabled = selectedIds.isNotEmpty(), onClick = {
            viewModel.deleteProfiles(state.selectedGroupId, selectedIds)
            finishSelection()
        }) { Text(stringResource(R.string.qx_delete), color = palette.red) } },
        dismissButton = { androidx.compose.material3.TextButton(onClick = { confirm = false }) {
            Text(stringResource(android.R.string.cancel))
        } },
    )
    val listState = androidx.compose.runtime.key(state.selectedGroupId, state.searchQuery, order) {
        rememberLazyListState()
    }
    BackHandler(enabled = state.searchExpanded) { viewModel.toggleSearch() }

    BackHandler(enabled = selecting) { finishSelection() }

    QxScaffold(
        title = if (selecting) stringResource(R.string.batch_count, selectedIds.size) else stringResource(R.string.qx_nodes_title),
        palette = palette,
        onBack = if (selecting) ::finishSelection else onBack,
        actions = {
            if (selecting) {
                androidx.compose.material3.TextButton(onClick = {
                    picked = if (selectedIds == visibleIds) emptySet() else visibleIds
                }) { Text(stringResource(if (selectedIds.isNotEmpty() && selectedIds == visibleIds)
                    R.string.batch_none else R.string.batch_all)) }
                androidx.compose.material3.IconButton(enabled = selectedIds.isNotEmpty(), onClick = { confirm = true }) {
                    Icon(painterResource(R.drawable.ic_action_delete), stringResource(R.string.qx_delete))
                }
                return@QxScaffold
            }
            QxIconButton(R.drawable.ic_action_done, stringResource(R.string.batch_select), palette.accent) { selecting = true }
            QxIconButton(
                icon = R.drawable.ic_baseline_speed_24,
                contentDescription = stringResource(R.string.qx_speed_test),
                tint = palette.accent,
                onClick = callbacks.onSpeedTest,
            )
            QxIconButton(
                icon = if (state.searchExpanded) R.drawable.ic_navigation_close else R.drawable.ic_search_black_24,
                contentDescription = stringResource(if (state.searchExpanded) R.string.dashboard_close else R.string.dashboard_search),
                tint = palette.accent,
                onClick = viewModel::toggleSearch,
            )
            QxIconButton(
                icon = R.drawable.ic_av_playlist_add,
                contentDescription = stringResource(R.string.qx_add_profile),
                tint = palette.accent,
                onClick = callbacks.onAddProfile,
            )
        },
    ) {
        if (state.searchExpanded) {
            QxSearchField(state.searchQuery, R.string.dashboard_search, palette, onChange = viewModel::updateSearchQuery)
        }
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(bottom = 104.dp),
        ) {
            item(key = "groups") {
                val groups = rememberLazyListState()
                LaunchedEffect(state.selectedGroupId, state.groups) {
                    val active = state.groups.indexOfFirst { it.id == state.selectedGroupId }
                    if (active >= 0 && groups.layoutInfo.visibleItemsInfo.none { it.index == active }) {
                        groups.scrollToItem(active)
                    }
                }
                LazyRow(
                    state = groups,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(state.groups, key = { it.id }) { group ->
                        val selected = group.id == state.selectedGroupId
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (selected) palette.accent else palette.card)
                                .clickable { viewModel.selectGroup(group.id) }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = group.name,
                                color = if (selected) palette.onAccent else palette.label,
                                fontSize = 13.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                maxLines = 1,
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = group.count.toString(),
                                color = if (selected) palette.onAccent.copy(alpha = 0.8f) else palette.secondaryLabel,
                                fontSize = 12.sp,
                            )
                        }
                    }
                }
            }
            if (profiles.isNotEmpty()) {
                item(key = "order") {
                    QxSegmented(
                        options = listOf(stringResource(R.string.dashboard_default),
                            stringResource(R.string.dashboard_latency), stringResource(R.string.dashboard_name)),
                        selectedIndex = order, palette = palette,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        onSelect = { order = it },
                    )
                }
            }
            if (order == 1 && !selecting && !state.isLoading && profiles.isNotEmpty()) {
                item(key = "compare") {
                    val measured = profiles.first().hasLatency
                    QxCard(palette, Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                        QxRow(
                            title = stringResource(R.string.route_compare),
                            subtitle = stringResource(if (measured) R.string.route_hint else R.string.route_first),
                            palette = palette,
                            onClick = { if (measured) comparing = true else callbacks.onSpeedTest() },
                            trailing = { QxChevron(palette) },
                        )
                    }
                }
            }
            if (state.isLoading) {
                item { LinearProgressIndicator(Modifier.fillMaxWidth().padding(16.dp), color = palette.accent) }
            } else if (profiles.isEmpty()) {
                item(key = "empty") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 56.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        val filtering = state.searchQuery.isNotBlank()
                        Text(
                            text = stringResource(if (filtering) R.string.dashboard_none else R.string.qx_empty_proxies),
                            color = palette.label,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(
                            colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = palette.onAccent),
                            onClick = {
                                if (filtering) viewModel.updateSearchQuery("") else callbacks.onAddProfile()
                            },
                        ) {
                            Text(stringResource(if (filtering) R.string.dashboard_clear else R.string.qx_add_profile))
                        }
                    }
                }
            } else {
                itemsIndexed(profiles, key = { _, item -> item.id }) { index, profile ->
                    val selected = if (selecting) profile.id in selectedIds else profile.id == state.selectedProxyId
                    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(
                                    RoundedCornerShape(
                                        topStart = if (index == 0) 16.dp else 0.dp,
                                        topEnd = if (index == 0) 16.dp else 0.dp,
                                        bottomStart = if (index == profiles.lastIndex) 16.dp else 0.dp,
                                        bottomEnd = if (index == profiles.lastIndex) 16.dp else 0.dp,
                                    )
                                )
                                .background(palette.card)
                                .background(if (selected) palette.accent.copy(alpha = .09f) else Color.Transparent)
                                .clickable {
                                    if (selecting) picked = if (selected) picked - profile.id else picked + profile.id
                                    else callbacks.onSelectProfile(profile)
                                }
                                .padding(start = 14.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) palette.accent else palette.background),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    painterResource(if (selected) R.drawable.ic_mtrl_checked_circle else R.drawable.ic_baseline_layers_24),
                                    if (selecting && selected) stringResource(R.string.batch_count, 1) else if (selected) stringResource(R.string.dashboard_current) else null,
                                    tint = if (selected) palette.onAccent else palette.secondaryLabel,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = NodeRegion.label(profile.displayName(), flags[profile.id]),
                                    color = if (selected) palette.teal else palette.label,
                                    fontSize = 16.sp,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = if (state.alwaysShowAddress) "${profile.displayType()} · ${profile.displayAddress()}" else profile.displayType(),
                                    color = palette.secondaryLabel,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Text(
                                text = profile.qxLatencyLabel(),
                                color = profile.qxLatencyColor(palette),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                            )
                            if (!selecting) Box {
                                QxIconButton(
                                    icon = R.drawable.ic_baseline_more_vert_24,
                                    contentDescription = stringResource(R.string.dashboard_more),
                                    tint = palette.secondaryLabel,
                                    onClick = { menuFor = profile.id },
                                )
                                DropdownMenu(
                                    expanded = menuFor == profile.id,
                                    onDismissRequest = { menuFor = null },
                                    containerColor = palette.card,
                                ) {
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.qx_edit), color = palette.label) },
                                        onClick = {
                                            menuFor = null
                                            callbacks.onEditProfile(profile)
                                        },
                                    )
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.qx_share_qr), color = palette.label) },
                                        onClick = {
                                            menuFor = null
                                            callbacks.onShareProfileQr(profile)
                                        },
                                    )
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.qx_copy_link), color = palette.label) },
                                        onClick = {
                                            menuFor = null
                                            callbacks.onCopyProfileLink(profile)
                                        },
                                    )
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.qx_delete), color = palette.red) },
                                        onClick = {
                                            menuFor = null
                                            callbacks.onDeleteProfile(profile)
                                        },
                                    )
                                }
                            }
                        }
                        if (index != profiles.lastIndex) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 50.dp)
                                    .height(0.5.dp)
                                    .background(palette.separator),
                            )
                        }
                    }
                }
            }
        }
    }
}

private val ProxyEntity.hasLatency: Boolean
    get() = isMeasured(status, ping)

@Composable
internal fun ProxyEntity.qxLatencyLabel(): String = when {
    hasLatency -> "$ping ms"
    status == 2 || status == 3 -> stringResource(R.string.dashboard_failed)
    else -> stringResource(R.string.dashboard_untested)
}

internal fun ProxyEntity.qxLatencyColor(palette: QxPalette): Color = when {
    status == 2 || status == 3 -> palette.red
    !hasLatency -> palette.secondaryLabel
    ping < 100 -> palette.green
    ping < 300 -> palette.orange
    else -> palette.red
}
