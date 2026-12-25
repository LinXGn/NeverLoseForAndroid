package com.neverlose.android.features.ui.page.apps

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.neverlose.android.ui.QxCard
import com.neverlose.android.ui.QxIconButton
import com.neverlose.android.ui.QxScaffold
import com.neverlose.android.ui.QxSwitch
import com.neverlose.android.ui.rememberQxPalette
import com.neverlose.android.R

enum class AppProxyMode { OFF, PROXY, BYPASS }

@Immutable
data class AppEntryUi(
    val packageName: String,
    val label: String,
    val uid: Int,
    val isSystem: Boolean,
    val selected: Boolean,
)

@Immutable
data class AppSelectorUiState(
    val title: String,
    val subtitle: String,
    val isLoading: Boolean = true,
    val apps: List<AppEntryUi> = emptyList(),
    val showSystemApps: Boolean = false,
    val showModeControls: Boolean = false,
    val proxyMode: AppProxyMode = AppProxyMode.PROXY,
    val statusMessage: String? = null,
)

data class AppSelectorCallbacks(
    val onBack: () -> Unit,
    val onToggleApp: (AppEntryUi) -> Unit,
    val onToggleSystemApps: (Boolean) -> Unit,
    val onSelectProxyMode: (AppProxyMode) -> Unit,
    val onAutoSelectProxyApps: () -> Unit,
    val onInvertSelections: () -> Unit,
    val onClearSelections: () -> Unit,
    val onExportClipboard: () -> Unit,
    val onImportClipboard: () -> Unit,
    val onOpenAppSettings: () -> Unit,
    val onDismissStatus: () -> Unit,
)

@Composable
fun AppSelectorScreen(
    state: AppSelectorUiState,
    callbacks: AppSelectorCallbacks,
) {
    val palette = rememberQxPalette()
    var query by rememberSaveable { mutableStateOf("") }
    var menuExpanded by remember { mutableStateOf(false) }
    val selectedCount = remember(state.apps) { state.apps.count { it.selected } }
    val visibleApps = remember(state.apps, state.showSystemApps, query) {
        val needle = query.trim()
        state.apps.filter { entry ->
            (state.showSystemApps || !entry.isSystem) &&
                (needle.isEmpty() || entry.label.contains(needle, ignoreCase = true) ||
                    entry.packageName.contains(needle, ignoreCase = true))
        }
    }
    val modes = listOf(
        AppProxyMode.OFF to "关闭",
        AppProxyMode.PROXY to "代理",
        AppProxyMode.BYPASS to "绕过",
    )

    QxScaffold(
        title = state.title,
        palette = palette,
        onBack = callbacks.onBack,
        actions = {
            Box {
                QxIconButton(
                    icon = R.drawable.ic_baseline_more_vert_24,
                    contentDescription = "更多操作",
                    tint = palette.accent,
                    onClick = { menuExpanded = true },
                )
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    containerColor = palette.card,
                ) {
                    val items = listOf(
                        "自动选择代理应用" to callbacks.onAutoSelectProxyApps,
                        "反选" to callbacks.onInvertSelections,
                        "清空选择" to callbacks.onClearSelections,
                        "导出到剪贴板" to callbacks.onExportClipboard,
                        "从剪贴板导入" to callbacks.onImportClipboard,
                        "打开应用设置" to callbacks.onOpenAppSettings,
                    )
                    items.forEach { (label, action) ->
                        DropdownMenuItem(
                            text = { Text(label, color = palette.label) },
                            onClick = {
                                menuExpanded = false
                                action()
                            },
                        )
                    }
                }
            }
        },
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item(key = "subtitle") {
                Text(
                    text = state.subtitle.ifBlank { "已选择 $selectedCount 个应用" },
                    color = palette.secondaryLabel,
                    fontSize = 12.sp,
                )
            }
            state.statusMessage?.let { message ->
                item(key = "status") {
                    QxCard(palette = palette) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = callbacks.onDismissStatus)
                                .padding(14.dp),
                        ) {
                            Text(message, color = palette.label, fontSize = 13.sp)
                        }
                    }
                }
            }
            item(key = "search") {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("搜索应用名称或包名", color = palette.tertiaryLabel) },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = palette.label,
                        unfocusedTextColor = palette.label,
                        focusedContainerColor = palette.card,
                        unfocusedContainerColor = palette.card,
                        focusedBorderColor = palette.accent,
                        unfocusedBorderColor = palette.separator,
                        cursorColor = palette.accent,
                    ),
                )
            }
            if (state.showModeControls) {
                item(key = "modes") {
                    QxCard(palette = palette) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            modes.forEach { (mode, label) ->
                                val active = state.proxyMode == mode
                                Text(
                                    text = label,
                                    color = if (active) androidx.compose.ui.graphics.Color.White else palette.label,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { callbacks.onSelectProxyMode(mode) }
                                        .padding(vertical = 10.dp),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                )
                            }
                        }
                    }
                }
            }
            item(key = "system") {
                QxCard(palette = palette) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "显示系统应用",
                            color = palette.label,
                            fontSize = 14.sp,
                            modifier = Modifier.weight(1f),
                        )
                        QxSwitch(
                            checked = state.showSystemApps,
                            palette = palette,
                            onCheckedChange = callbacks.onToggleSystemApps,
                        )
                    }
                }
            }
            if (state.isLoading) {
                item(key = "loading") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.width(28.dp),
                            color = palette.accent,
                        )
                    }
                }
            } else if (visibleApps.isEmpty()) {
                item(key = "empty") {
                    Text(
                        text = "没有匹配的应用",
                        color = palette.secondaryLabel,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(vertical = 24.dp, horizontal = 4.dp),
                    )
                }
            } else {
                items(visibleApps, key = { it.packageName }) { entry ->
                    QxCard(palette = palette) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { callbacks.onToggleApp(entry) }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = entry.label,
                                    color = palette.label,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = entry.packageName,
                                    color = palette.secondaryLabel,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            QxSwitch(
                                checked = entry.selected,
                                palette = palette,
                                onCheckedChange = { callbacks.onToggleApp(entry) },
                            )
                        }
                    }
                }
            }
        }
    }
}
