package com.neverlose.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.nekohasekai.sagernet.R

/**
 * Floating capsule bottom navigation (Home / Nodes / Tools / Settings), shown on the
 * four root screens. Mirrors the glass style bar used by the reference UI.
 */
@Composable
fun QxFloatingNav(
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
) {
    val palette = rememberQxPalette()
    val items = listOf(
        R.drawable.ic_baseline_home_24 to R.string.qx_nav_home,
        R.drawable.ic_baseline_view_list_24 to R.string.qx_nav_nodes,
        R.drawable.baseline_construction_24 to R.string.qx_dock_network,
        R.drawable.ic_action_settings to R.string.qx_nav_settings,
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 22.dp, end = 22.dp, bottom = 12.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(10.dp, RoundedCornerShape(32.dp), ambientColor = Color.Black.copy(alpha = 0.12f), spotColor = Color.Black.copy(alpha = 0.16f))
                .clip(RoundedCornerShape(32.dp))
                .background(palette.card.copy(alpha = 0.94f))
                .border(1.dp, palette.separator, RoundedCornerShape(32.dp))
                .padding(6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEachIndexed { index, (iconRes, labelRes) ->
                val active = index == selectedIndex
                val label = stringResource(labelRes)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(if (active) palette.accent else Color.Transparent)
                        .clickable { onSelect(index) },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(id = iconRes),
                        contentDescription = label,
                        tint = if (active) Color.White else palette.secondaryLabel,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        }
    }
}
