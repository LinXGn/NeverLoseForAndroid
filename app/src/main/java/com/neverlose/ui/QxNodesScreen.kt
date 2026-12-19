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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.nekohasekai.sagernet.R
import top.nkbe.mikubox.ui.page.profiles.ProfilesScreenCallbacks
import top.nkbe.mikubox.ui.viewmodel.ProfilesViewModel

@Composable
fun QxNodesScreen(
    viewModel: ProfilesViewModel,
    callbacks: ProfilesScreenCallbacks,
    onBack: (() -> Unit)? = null,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val palette = rememberQxPalette()
    var menuFor by remember { mutableStateOf<Long?>(null) }

    QxScaffold(
        title = stringResource(R.string.qx_nodes_title),
        palette = palette,
        onBack = onBack,
        actions = {
            QxIconButton(
                icon = R.drawable.ic_baseline_refresh_24,
                contentDescription = stringResource(R.string.qx_speed_test),
                tint = palette.accent,
                onClick = callbacks.onSpeedTest,
            )
            QxIconButton(
                icon = R.drawable.ic_search_black_24,
                contentDescription = stringResource(R.string.search_apps),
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(bottom = 104.dp),
        ) {
            item(key = "groups") {
                LazyRow(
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
                                .padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = group.name,
                                color = if (selected) Color.White else palette.label,
                                fontSize = 13.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                maxLines = 1,
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = group.count.toString(),
                                color = if (selected) Color.White.copy(alpha = 0.8f) else palette.secondaryLabel,
                                fontSize = 11.sp,
                            )
                        }
                    }
                }
            }
            if (state.searchExpanded) {
                item(key = "search") {
                    OutlinedTextField(
                        value = state.searchQuery,
                        onValueChange = viewModel::updateSearchQuery,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        placeholder = {
                            Text(
                                text = stringResource(R.string.search_apps),
                                color = palette.secondaryLabel,
                            )
                        },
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
            }
            if (!state.isLoading && state.profiles.isEmpty()) {
                item(key = "empty") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 56.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = stringResource(R.string.qx_empty_proxies),
                            color = palette.label,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.qx_node_empty_hint),
                            color = palette.secondaryLabel,
                            fontSize = 13.sp,
                        )
                    }
                }
            } else {
                itemsIndexed(state.profiles, key = { _, item -> item.id }) { index, profile ->
                    val selected = profile.id == state.selectedProxyId
                    val tested = profile.status == 1 && profile.ping > 0
                    val pingColor = when {
                        !tested -> palette.secondaryLabel
                        profile.ping < 100 -> palette.green
                        profile.ping < 300 -> palette.orange
                        else -> palette.red
                    }
                    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(
                                    RoundedCornerShape(
                                        topStart = if (index == 0) 12.dp else 0.dp,
                                        topEnd = if (index == 0) 12.dp else 0.dp,
                                        bottomStart = if (index == state.profiles.lastIndex) 12.dp else 0.dp,
                                        bottomEnd = if (index == state.profiles.lastIndex) 12.dp else 0.dp,
                                    )
                                )
                                .background(palette.card)
                                .clickable { callbacks.onSelectProfile(profile) }
                                .padding(start = 14.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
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
                                Text(
                                    text = profile.displayName(),
                                    color = if (selected) palette.teal else palette.label,
                                    fontSize = 15.sp,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${profile.displayType()} · ${profile.displayAddress()}",
                                    color = palette.secondaryLabel,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Text(
                                text = if (tested) "${profile.ping} ms" else "--",
                                color = pingColor,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                            )
                            Box {
                                QxIconButton(
                                    icon = R.drawable.ic_baseline_more_vert_24,
                                    contentDescription = stringResource(R.string.qx_edit),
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
                        if (index != state.profiles.lastIndex) {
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
