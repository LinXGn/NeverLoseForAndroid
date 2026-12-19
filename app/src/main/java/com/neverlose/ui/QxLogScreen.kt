package com.neverlose.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.nekohasekai.sagernet.R
import top.nkbe.mikubox.ui.page.logs.LogcatScreenCallbacks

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

    val filtered = remember(lines, query, filter) {
        val q = query.trim().lowercase()
        lines.filter { line ->
            val matchesFilter = when (filter) {
                1 -> line.contains(" E ") || line.contains("ERROR") || line.contains(" W ") || line.contains("WARN")
                2 -> line.contains(" E ") || line.contains("ERROR")
                else -> true
            }
            matchesFilter && (q.isEmpty() || line.lowercase().contains(q))
        }
    }

    QxScaffold(
        title = stringResource(R.string.qx_logs_title),
        palette = palette,
        onBack = onBack,
        actions = {
            QxIconButton(
                icon = R.drawable.ic_search_black_24,
                contentDescription = stringResource(R.string.search_apps),
                tint = palette.accent,
                onClick = { searchExpanded = !searchExpanded },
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
                onClick = callbacks.onClearLog,
            )
        },
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            if (searchExpanded) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    placeholder = { Text(stringResource(R.string.search_apps), color = palette.secondaryLabel) },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf("ALL" to 0, "WARN" to 1, "ERROR" to 2).forEach { (label, value) ->
                    val selected = filter == value
                    Text(
                        text = label,
                        color = if (selected) Color.White else palette.label,
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (selected) palette.accent else palette.card)
                            .clickable { filter = value }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (filtered.isEmpty()) {
                    item {
                        Text(
                            text = stringResource(R.string.qx_log_empty),
                            color = palette.secondaryLabel,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                }
                itemsIndexed(filtered) { index, line ->
                    val isError = line.contains(" E ") || line.contains("ERROR") || line.contains("FATAL")
                    val isWarn = line.contains(" W ") || line.contains("WARN")
                    SelectionContainer {
                        Text(
                            text = line,
                            color = when {
                                isError -> palette.red
                                isWarn -> palette.orange
                                else -> palette.label
                            },
                            fontSize = 10.5.sp,
                            fontFamily = FontFamily.Monospace,
                            lineHeight = 14.sp,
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
