package com.neverlose.ui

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.nekohasekai.sagernet.R
import com.neverlose.app.RouteScreenCallbacks
import com.neverlose.app.RouteUiState
import com.neverlose.app.RuleItemUi

@Composable
fun QxRouteScreen(
    state: RouteUiState,
    callbacks: RouteScreenCallbacks,
    onBack: () -> Unit,
) {
    val palette = rememberQxPalette()
    var menuFor by remember { mutableStateOf<Long?>(null) }
    var headerMenu by remember { mutableStateOf(false) }
    var showQxEditor by remember { mutableStateOf(false) }
    val qxRules = remember(state.rules) {
        state.rules.filter { it.name.startsWith("QX · ") }
    }
    val qxEnabledCount = remember(qxRules) { qxRules.count { it.enabled } }

    if (showQxEditor) {
        QxRuleEditorScreen(
            initialText = state.qxText,
            onSave = { text ->
                callbacks.onSaveQxRules(text)
                showQxEditor = false
            },
            onCancel = { showQxEditor = false },
        )
        return
    }

    var searching by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    fun closeSearch() {
        searching = false
        query = ""
    }
    BackHandler(enabled = searching) { closeSearch() }
    val scroll = rememberLazyListState()
    LaunchedEffect(query, searching) { scroll.scrollToItem(0) }
    val visibleRules = remember(state.rules, query) {
        val term = query.trim()
        state.rules.withIndex().filter { (_, rule) ->
            term.isEmpty() || rule.name.contains(term, true) ||
                rule.summary.contains(term, true) || rule.outboundLabel.contains(term, true)
        }
    }
    QxScaffold(
        title = stringResource(R.string.qx_route_title),
        palette = palette,
        onBack = onBack,
        actions = {
            QxIconButton(
                if (searching) R.drawable.ic_navigation_close else R.drawable.ic_search_black_24,
                stringResource(if (searching) R.string.dashboard_close else R.string.dashboard_rules),
                palette.accent,
            ) { if (searching) closeSearch() else searching = true }
            QxIconButton(
                icon = R.drawable.ic_av_playlist_add,
                contentDescription = stringResource(R.string.qx_add_rule),
                tint = palette.accent,
                onClick = callbacks.onCreateRoute,
            )
            Box {
                QxIconButton(
                    icon = R.drawable.ic_baseline_more_vert_24,
                    contentDescription = stringResource(R.string.qx_manage_assets),
                    tint = palette.accent,
                    onClick = { headerMenu = true },
                )
                DropdownMenu(
                    expanded = headerMenu,
                    onDismissRequest = { headerMenu = false },
                    containerColor = palette.card,
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.qx_manage_assets), color = palette.label) },
                        onClick = {
                            headerMenu = false
                            callbacks.onManageAssets()
                        },
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.qx_import_qx_rules), color = palette.label) },
                        onClick = {
                            headerMenu = false
                            callbacks.onImportQxRules()
                        },
                    )
                    if (qxRules.isNotEmpty()) {
                        DropdownMenuItem(
                            text = { Text("编辑 Quantumult X 规则", color = palette.label) },
                            onClick = {
                                headerMenu = false
                                showQxEditor = true
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("清空 Quantumult X 规则", color = palette.red) },
                            onClick = {
                                headerMenu = false
                                callbacks.onClearQxRules()
                            },
                        )
                    }
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.qx_reset_rules), color = palette.label) },
                        onClick = {
                            headerMenu = false
                            callbacks.onResetRules()
                        },
                    )
                    DropdownMenuItem(
                        text = { Text("Route docs", color = palette.label) },
                        onClick = {
                            headerMenu = false
                            callbacks.onOpenDocs()
                        },
                    )
                }
            }
        },
    ) {
        if (searching) {
            QxSearchField(query, R.string.dashboard_rules, palette) { query = it }
        }
        LazyColumn(
            state = scroll,
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item(key = "assets") {
                QxCard(palette = palette) {
                    QxRow(
                        title = stringResource(R.string.qx_manage_assets),
                        subtitle = "GeoIP / Geosite / SRS",
                        palette = palette,
                        onClick = callbacks.onManageAssets,
                        trailing = { QxChevron(palette) },
                    )
                }
            }
            item(key = "qx_filter") {
                QxCard(palette = palette) {
                    QxRow(
                        title = "Quantumult X 分流",
                        subtitle = if (qxRules.isEmpty()) {
                            "未导入 · 点击从剪贴板导入"
                        } else {
                            "已导入 ${qxRules.size} 条 · 启用 $qxEnabledCount 条"
                        },
                        palette = palette,
                        onClick = {
                            if (qxRules.isEmpty()) {
                                callbacks.onImportQxRules()
                            } else {
                                showQxEditor = true
                            }
                        },
                        trailing = {
                            if (qxRules.isNotEmpty()) {
                                QxSwitch(
                                    checked = qxEnabledCount == qxRules.size,
                                    palette = palette,
                                    onCheckedChange = { callbacks.onSetQxRulesEnabled(it) },
                                )
                            } else {
                                QxChevron(palette)
                            }
                        },
                    )
                }
            }
            if (visibleRules.isEmpty()) {
                item(key = "empty") {
                    Text(
                        text = stringResource(if (state.rules.isEmpty()) R.string.qx_route_empty else R.string.dashboard_no_rules),
                        color = palette.secondaryLabel,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(vertical = 40.dp, horizontal = 8.dp),
                    )
                }
            }
            itemsIndexed(visibleRules, key = { _, item -> item.value.id }) { _, (index, rule) ->
                QxRuleCard(
                    rule = rule,
                    canMoveUp = query.isBlank() && index > 0,
                    canMoveDown = query.isBlank() && index < state.rules.lastIndex,
                    palette = palette,
                    menuExpanded = menuFor == rule.id,
                    onDismissMenu = { menuFor = null },
                    onOpenMenu = { menuFor = rule.id },
                    callbacks = callbacks,
                )
            }
        }
    }
}

@Composable
private fun QxRuleCard(
    rule: RuleItemUi,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    palette: QxPalette,
    menuExpanded: Boolean,
    onDismissMenu: () -> Unit,
    onOpenMenu: () -> Unit,
    callbacks: RouteScreenCallbacks,
) {
    QxCard(palette = palette) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { callbacks.onEditRule(rule.id) }
                .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = rule.name,
                        color = palette.label,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = rule.outboundLabel,
                        color = palette.accent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
                if (rule.summary.isNotBlank()) {
                    Text(
                        text = rule.summary,
                        color = palette.secondaryLabel,
                        fontSize = 11.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            QxSwitch(
                checked = rule.enabled,
                palette = palette,
                onCheckedChange = { callbacks.onToggleRule(rule.id, it) },
            )
            Box {
                QxIconButton(
                    icon = R.drawable.ic_baseline_more_vert_24,
                    contentDescription = stringResource(R.string.qx_edit),
                    tint = palette.secondaryLabel,
                    onClick = onOpenMenu,
                )
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = onDismissMenu,
                    containerColor = palette.card,
                ) {
                    if (canMoveUp) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.qx_move_up), color = palette.label) },
                            onClick = {
                                onDismissMenu()
                                callbacks.onMoveRule(rule.id, -1)
                            },
                        )
                    }
                    if (canMoveDown) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.qx_move_down), color = palette.label) },
                            onClick = {
                                onDismissMenu()
                                callbacks.onMoveRule(rule.id, 1)
                            },
                        )
                    }
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.qx_edit), color = palette.label) },
                        onClick = {
                            onDismissMenu()
                            callbacks.onEditRule(rule.id)
                        },
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.qx_delete), color = palette.red) },
                        onClick = {
                            onDismissMenu()
                            callbacks.onDeleteRule(rule.id)
                        },
                    )
                }
            }
        }
    }
}
