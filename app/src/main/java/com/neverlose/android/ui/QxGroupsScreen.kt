package com.neverlose.android.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.neverlose.android.R
import com.neverlose.android.presentation.GroupItemUi
import com.neverlose.android.presentation.GroupScreenCallbacks
import com.neverlose.android.presentation.GroupUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun QxGroupsScreen(
    state: GroupUiState,
    callbacks: GroupScreenCallbacks,
    onBack: () -> Unit,
) {
    val palette = rememberQxPalette()
    var menuFor by remember { mutableStateOf<Long?>(null) }

    QxScaffold(
        title = stringResource(R.string.qx_groups_title),
        palette = palette,
        onBack = onBack,
        actions = {
            QxIconButton(
                icon = R.drawable.ic_baseline_update_24,
                contentDescription = stringResource(R.string.qx_update_all),
                tint = palette.accent,
                onClick = callbacks.onUpdateAll,
            )
            QxIconButton(
                icon = R.drawable.ic_av_playlist_add,
                contentDescription = stringResource(R.string.qx_add_group),
                tint = palette.accent,
                onClick = callbacks.onCreateGroup,
            )
        },
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 24.dp),
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(10.dp),
        ) {
            if (state.groups.isEmpty()) {
                item(key = "empty") {
                    Text(
                        text = stringResource(R.string.qx_groups_empty),
                        color = palette.secondaryLabel,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(vertical = 48.dp, horizontal = 8.dp),
                    )
                }
            }
            itemsIndexed(state.groups, key = { _, item -> item.id }) { _, group ->
                QxGroupCard(
                    group = group,
                    palette = palette,
                    menuExpanded = menuFor == group.id,
                    onDismissMenu = { menuFor = null },
                    onOpenMenu = { menuFor = group.id },
                    callbacks = callbacks,
                )
            }
        }
    }
}

@Composable
private fun QxGroupCard(
    group: GroupItemUi,
    palette: QxPalette,
    menuExpanded: Boolean,
    onDismissMenu: () -> Unit,
    onOpenMenu: () -> Unit,
    callbacks: GroupScreenCallbacks,
) {
    QxCard(palette = palette) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { callbacks.onOpenGroup(group.id) }
                    .padding(start = 14.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(palette.accent.copy(alpha = .12f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(if (group.isSubscription) R.drawable.ic_cloud_download else R.drawable.ic_baseline_layers_24),
                        contentDescription = null,
                        tint = palette.accent,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = group.name,
                        color = palette.label,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = buildString {
                            append(
                                stringResource(
                                    if (group.isSubscription) R.string.qx_subscription else R.string.qx_local_group
                                )
                            )
                            append(" · ")
                            append(stringResource(R.string.qx_node_count, group.nodeCount))
                            if (group.isSubscription && group.lastUpdatedSec > 0) {
                                append(" · ")
                                append(
                                    stringResource(
                                        R.string.qx_updated_at,
                                        SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
                                            .format(Date(group.lastUpdatedSec * 1000L)),
                                    )
                                )
                            }
                        },
                        color = palette.secondaryLabel,
                        fontSize = 11.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                QxIconButton(
                    icon = R.drawable.ic_baseline_more_vert_24,
                    contentDescription = stringResource(R.string.qx_edit),
                    tint = palette.secondaryLabel,
                    onClick = onOpenMenu,
                )
                Box {
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = onDismissMenu,
                        containerColor = palette.card,
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.qx_update), color = palette.label) },
                            onClick = {
                                onDismissMenu()
                                callbacks.onUpdateGroup(group.id)
                            },
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.qx_edit), color = palette.label) },
                            onClick = {
                                onDismissMenu()
                                callbacks.onEditGroup(group.id)
                            },
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.qx_share_qr), color = palette.label) },
                            onClick = {
                                onDismissMenu()
                                callbacks.onShareUniversalQr(group)
                            },
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.qx_copy_link), color = palette.label) },
                            onClick = {
                                onDismissMenu()
                                callbacks.onCopyUniversalLink(group)
                            },
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.qx_export_clipboard), color = palette.label) },
                            onClick = {
                                onDismissMenu()
                                callbacks.onExportClipboard(group)
                            },
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.qx_export_file), color = palette.label) },
                            onClick = {
                                onDismissMenu()
                                callbacks.onExportFile(group)
                            },
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.qx_move_up), color = palette.label) },
                            onClick = {
                                onDismissMenu()
                                callbacks.onMoveGroup(group.id, -1)
                            },
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.qx_move_down), color = palette.label) },
                            onClick = {
                                onDismissMenu()
                                callbacks.onMoveGroup(group.id, 1)
                            },
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.qx_clear), color = palette.label) },
                            onClick = {
                                onDismissMenu()
                                callbacks.onClearGroup(group.id)
                            },
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.qx_delete), color = palette.red) },
                            onClick = {
                                onDismissMenu()
                                callbacks.onDeleteGroup(group.id)
                            },
                        )
                    }
                }
                Icon(
                    painter = painterResource(R.drawable.nl_arrow),
                    contentDescription = null,
                    tint = palette.tertiaryLabel,
                    modifier = Modifier.size(14.dp),
                )
            }
            if (group.isSubscription) {
                Column(
                    modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 12.dp),
                ) {
                    if (group.hasQuota && group.totalBytes > 0L) {
                        QxProgressBar(
                            progress = group.percent / 100f,
                            color = when {
                                group.percent >= 90 -> palette.red
                                group.percent >= 70 -> palette.orange
                                else -> palette.accent
                            },
                            track = palette.separator,
                        )
                        Spacer(Modifier.height(6.dp))
                        Row {
                            Text(
                                text = stringResource(
                                    R.string.qx_used_traffic,
                                    qxFormatBytes(group.usedBytes),
                                    qxFormatBytes(group.totalBytes),
                                ),
                                color = palette.secondaryLabel,
                                fontSize = 11.sp,
                                modifier = Modifier.weight(1f),
                            )
                            group.daysLeft?.let { days ->
                                Text(
                                    text = stringResource(R.string.qx_expired_days, days),
                                    color = if (days <= 3) palette.red else palette.secondaryLabel,
                                    fontSize = 11.sp,
                                )
                            }
                        }
                    } else {
                        Text(
                            text = stringResource(R.string.qx_node_count, group.nodeCount),
                            color = palette.secondaryLabel,
                            fontSize = 11.sp,
                        )
                    }
                    if (group.isUpdating) {
                        Spacer(Modifier.height(8.dp))
                        QxProgressBar(
                            progress = group.updateProgress ?: 0.3f,
                            color = palette.teal,
                            track = palette.separator,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QxProgressBar(progress: Float, color: Color, track: Color) {
    val clamped = progress.coerceIn(0f, 1f)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(4.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(track),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(if (clamped == 0f) 0.02f else clamped)
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(color),
        )
    }
}
