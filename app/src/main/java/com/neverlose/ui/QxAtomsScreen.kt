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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.nekohasekai.sagernet.R

data class QxAtomCallbacks(
    val onOpenNodes: () -> Unit,
    val onOpenGroups: () -> Unit,
    val onOpenRoute: () -> Unit,
    val onOpenLogs: () -> Unit,
    val onOpenTools: () -> Unit,
    val onOpenSettings: () -> Unit,
    val onOpenAbout: () -> Unit,
    val onQuickStart: () -> Unit,
    val onClose: () -> Unit,
)

private data class QxAtom(
    val id: String,
    val label: String,
    val icon: Int,
    val onClick: () -> Unit,
)

/** OriginOS style control-center panel: searchable grid of quick in-app functions. */
@Composable
fun QxAtomsScreen(callbacks: QxAtomCallbacks) {
    val palette = rememberQxPalette()
    var query by rememberSaveable { mutableStateOf("") }

    val atoms = listOf(
        QxAtom("nodes", stringResource(R.string.qx_nodes_title), R.drawable.ic_baseline_view_list_24, callbacks.onOpenNodes),
        QxAtom("route", stringResource(R.string.qx_module_route), R.drawable.ic_maps_directions, callbacks.onOpenRoute),
        QxAtom("groups", stringResource(R.string.qx_module_groups), R.drawable.ic_baseline_layers_24, callbacks.onOpenGroups),
        QxAtom("logs", stringResource(R.string.qx_module_logs), R.drawable.ic_baseline_bug_report_24, callbacks.onOpenLogs),
        QxAtom("tools", stringResource(R.string.qx_dock_network), R.drawable.baseline_public_24, callbacks.onOpenTools),
        QxAtom("settings", stringResource(R.string.qx_nav_settings), R.drawable.ic_action_settings, callbacks.onOpenSettings),
        QxAtom("quick", stringResource(R.string.qx_atom_quick_start), R.drawable.ic_qx_quickstart, callbacks.onQuickStart),
        QxAtom("about", stringResource(R.string.qx_about), R.drawable.ic_baseline_info_24, callbacks.onOpenAbout),
    ).filter { query.isBlank() || it.label.contains(query.trim(), ignoreCase = true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(palette.background, palette.card)))
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 10.dp, top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.qx_atoms_title),
                color = palette.label,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = callbacks.onClose) {
                Icon(
                    painter = painterResource(R.drawable.ic_navigation_close),
                    contentDescription = stringResource(R.string.qx_close),
                    tint = palette.label,
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .clip(RoundedCornerShape(50))
                .background(palette.card.copy(alpha = 0.78f))
                .border(1.dp, Color.White.copy(alpha = 0.55f), RoundedCornerShape(50))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_search_black_24),
                contentDescription = null,
                tint = palette.secondaryLabel,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            BasicTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                textStyle = TextStyle(color = palette.label, fontSize = 14.sp),
                cursorBrush = SolidColor(palette.accent),
                modifier = Modifier.weight(1f),
                decorationBox = { inner ->
                    if (query.isEmpty()) {
                        Text(
                            text = stringResource(R.string.qx_atoms_search),
                            color = palette.secondaryLabel,
                            fontSize = 14.sp,
                        )
                    }
                    inner()
                },
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(palette.accent),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_baseline_grid_3x3_24),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp),
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.qx_atoms_section),
                color = palette.label,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 10.dp, bottom = 30.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(atoms, key = { it.id }) { atom ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(palette.card.copy(alpha = 0.72f))
                            .border(1.dp, Color.White.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
                            .clickable {
                                atom.onClick()
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(atom.icon),
                            contentDescription = atom.label,
                            tint = palette.accent,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = atom.label,
                        color = palette.label,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
