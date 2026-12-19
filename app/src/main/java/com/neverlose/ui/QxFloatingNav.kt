package com.neverlose.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.LocalIndication
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.nekohasekai.sagernet.R

/**
 * Floating glass capsule navigation (Home / Nodes / Tools / Settings). The accent capsule
 * slides between tabs with a spring animation, and the whole bar fades/slides via the host.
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
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 22.dp, end = 22.dp, bottom = 12.dp),
    ) {
        val tabWidth = maxWidth / 4
        val indicatorOffset by animateDpAsState(
            targetValue = tabWidth * selectedIndex + 4.dp,
            animationSpec = spring(dampingRatio = 0.82f, stiffness = 420f),
            label = "navIndicator",
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .shadow(
                    14.dp,
                    RoundedCornerShape(32.dp),
                    ambientColor = Color.Black.copy(alpha = 0.14f),
                    spotColor = Color.Black.copy(alpha = 0.20f),
                )
                .clip(RoundedCornerShape(32.dp))
                .background(palette.card.copy(alpha = 0.78f))
                .border(1.dp, Color.White.copy(alpha = 0.55f), RoundedCornerShape(32.dp)),
        ) {
            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .padding(vertical = 5.dp)
                    .width(tabWidth - 8.dp)
                    .fillMaxHeight()
                    .shadow(
                        8.dp,
                        RoundedCornerShape(26.dp),
                        clip = false,
                        ambientColor = palette.accent.copy(alpha = 0.45f),
                        spotColor = palette.accent.copy(alpha = 0.55f),
                    )
                    .clip(RoundedCornerShape(26.dp))
                    .background(palette.accent),
            )
            Row(
                modifier = Modifier.fillMaxSize(),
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
                        targetValue = if (active) Color.White else palette.secondaryLabel,
                        label = "navTint",
                    )
                    val label = stringResource(labelRes)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                            }
                            .clickable(
                                interactionSource = interactionSource,
                                indication = LocalIndication.current,
                            ) { onSelect(index) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(id = iconRes),
                            contentDescription = label,
                            tint = tint,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
            }
        }
    }
}
