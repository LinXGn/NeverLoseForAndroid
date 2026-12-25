package com.neverlose.android.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.activity.compose.BackHandler
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.neverlose.android.R
import com.neverlose.android.presentation.LogcatScreenCallbacks

@Composable
fun QxLogScreen(
    lines: List<String>,
    callbacks: LogcatScreenCallbacks,
    onBack: () -> Unit,
) {
    val palette = rememberQxPalette()
    var searchExpanded by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableIntStateOf(0) }

    var confirmClear by rememberSaveable { mutableStateOf(false) }
    val scroll = rememberLazyListState()
    LaunchedEffect(query, filter) { scroll.scrollToItem(0) }
    fun closeSearch() {
        query = ""
        searchExpanded = false
    }
    BackHandler(enabled = searchExpanded) { closeSearch() }
    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text(stringResource(R.string.dashboard_clear_logs)) },
            confirmButton = {
                TextButton(onClick = { confirmClear = false; callbacks.onClearLog() }) {
                    Text(stringResource(R.string.qx_clear), color = palette.red)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) { Text(stringResource(R.string.qx_cancel)) }
            },
        )
    }
    val filtered = remember(lines, query, filter) {
        val q = query.trim()
        lines.filter { line -> logSeverity(line) >= filter && line.contains(q, ignoreCase = true) }
    }

    QxScaffold(
        title = stringResource(R.string.qx_logs_title),
        palette = palette,
        onBack = onBack,
        actions = {
            QxIconButton(
                icon = if (searchExpanded) R.drawable.ic_navigation_close else R.drawable.ic_search_black_24,
                contentDescription = stringResource(if (searchExpanded) R.string.dashboard_close else R.string.dashboard_logs),
                tint = palette.accent,
                onClick = { if (searchExpanded) closeSearch() else searchExpanded = true },
            )
            QxIconButton(
                icon = R.drawable.ic_baseline_refresh_24,
                contentDescription = stringResource(R.string.qx_refresh),
                tint = palette.accent,
                onClick = callbacks.onRefresh,
            )
            QxIconButton(
                icon = R.drawable.ic_social_share,
                contentDescription = stringResource(R.string.qx_send_log),
                tint = palette.accent,
                onClick = callbacks.onSendLog,
            )
            QxIconButton(
                icon = R.drawable.ic_clear_black_24,
                contentDescription = stringResource(R.string.qx_clear),
                tint = palette.red,
                onClick = { confirmClear = true },
            )
        },
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            if (searchExpanded) {
                QxSearchField(query, R.string.dashboard_logs, palette) { query = it }
            }
            QxSegmented(
                options = listOf(stringResource(R.string.dashboard_every),
                    stringResource(R.string.dashboard_warnings), stringResource(R.string.dashboard_errors)),
                selectedIndex = filter, palette = palette,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                onSelect = { filter = it },
            )
            LazyColumn(
                state = scroll,
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (filtered.isEmpty()) {
                    item {
                        Text(
                            text = stringResource(if (lines.isEmpty()) R.string.qx_log_empty else R.string.dashboard_no_logs),
                            color = palette.secondaryLabel,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                }
                itemsIndexed(filtered) { _, line ->
                    SelectionContainer {
                        Text(
                            text = line,
                            color = when (logSeverity(line)) {
                                2 -> palette.red
                                1 -> palette.orange
                                else -> palette.label
                            },
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            lineHeight = 18.sp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(palette.card)
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }
                }
            }
        }
    }
}
