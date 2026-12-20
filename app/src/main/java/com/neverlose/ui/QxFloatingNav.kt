package com.neverlose.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.Text
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.LocalIndication
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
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
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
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
                .height(66.dp)
                .shadow(
                    14.dp,
                    RoundedCornerShape(24.dp),
                    ambientColor = Color.Black.copy(alpha = 0.14f),
                    spotColor = Color.Black.copy(alpha = 0.20f),
                )
                .clip(RoundedCornerShape(24.dp))
                .background(palette.card)
                .border(1.dp, palette.separator, RoundedCornerShape(24.dp)),
        ) {
            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .padding(vertical = 5.dp)
                    .width(tabWidth - 8.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(19.dp))
                    .background(palette.accent.copy(alpha = 0.12f)),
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
                        targetValue = if (active) palette.accent else palette.secondaryLabel,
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
                                indication = LocalIndication.current,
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
    }
}
