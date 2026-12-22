package com.neverlose.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.Text
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.nekohasekai.sagernet.R

@Composable
fun QxFloatingNav(
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
) {
    val palette = rememberQxPalette()
    val items = listOf(
        R.drawable.ic_baseline_home_24 to R.string.qx_nav_home,
        R.drawable.ic_baseline_view_list_24 to R.string.qx_nav_nodes,
        R.drawable.baseline_construction_24 to R.string.dashboard_tools,
        R.drawable.ic_action_settings to R.string.qx_nav_settings,
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .glassSurface(palette, androidx.compose.ui.graphics.RectangleShape)
            .navigationBarsPadding()
            .height(60.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEachIndexed { index, (iconRes, labelRes) ->
            val active = index == selectedIndex
            val interactionSource = remember { MutableInteractionSource() }
            val pressed by interactionSource.collectIsPressedAsState()
            val scale by animateFloatAsState(
                targetValue = if (pressed) 0.90f else 1f,
                animationSpec = spring(dampingRatio = 0.6f, stiffness = 520f),
                label = "navPressScale",
            )
            val tint by animateColorAsState(
                targetValue = if (active) palette.navAccent else palette.secondaryLabel,
                label = "navTint",
            )
            val label = stringResource(labelRes)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                    .selectable(
                        selected = active,
                        role = Role.Tab,
                        interactionSource = interactionSource,
                        indication = null,
                    ) { onSelect(index) },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(21.dp),
                )
                Text(
                    label, color = tint, fontSize = 11.sp, lineHeight = 15.sp,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                )
            }
        }
    }
}
