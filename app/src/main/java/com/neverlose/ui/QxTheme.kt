package com.neverlose.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import com.google.android.material.color.MaterialColors
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.utils.Theme
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.nekohasekai.sagernet.R

/** iOS / Quantumult X style palette, shared by every Never Lose screen. */
data class QxPalette(
    val background: Color,
    val card: Color,
    val separator: Color,
    val label: Color,
    val secondaryLabel: Color,
    val tertiaryLabel: Color,
    val accent: Color,
    val teal: Color,
    val purple: Color,
    val pink: Color,
    val green: Color,
    val orange: Color,
    val red: Color,
    val panel: Color? = null,
    val glass: Float = 0.55f,
)

val QxPalette.onAccent: Color
    get() = if (accent.luminance() >= 0.179f) Color.Black else Color.White

internal val QxPalette.navAccent: Color
    get() {
        val foreground = accent.luminance()
        val surface = card.luminance()
        val contrast = (maxOf(foreground, surface) + .05f) / (minOf(foreground, surface) + .05f)
        return if (contrast >= 4.5f) accent else label
    }

internal fun Modifier.glassSurface(palette: QxPalette, shape: Shape, base: Color = palette.card): Modifier {
    val strength = palette.glass
    val clipped = clip(shape)
    if (strength == 0f) return clipped.background(base)
    val highlight = lerp(base, Color.White, .09f * strength)
    val tint = lerp(base, palette.accent, .11f * strength)
    return clipped.background(Brush.linearGradient(listOf(
        highlight.copy(alpha = 1f - .04f * strength),
        base.copy(alpha = 1f - .09f * strength),
        tint.copy(alpha = 1f - .12f * strength),
    )))
}

@Composable
fun rememberQxPalette(): QxPalette {
    val dark = androidx.compose.foundation.isSystemInDarkTheme()
    val context = LocalContext.current
    val colors = PalettePreferences.get(context)
    val custom = colors.color(dark, PaletteSlot.Accent)
    val panel = colors.color(dark, PaletteSlot.Panel)
    val glass = colors.glassPercent / 100f
    return remember(context, dark, custom, panel, glass) {
        val base = if (dark) {
            QxPalette(
                background = Color(0xFF151916),
                card = Color(0xFF202622),
                separator = Color(0xFF37423B),
                label = Color(0xFFF1F7FB),
                secondaryLabel = Color(0xFFA4BAC9),
                tertiaryLabel = Color(0xFF839BAB),
                accent = Color(0xFF62DCC9),
                teal = Color(0xFF62C6D0),
                purple = Color(0xFFA895F0),
                pink = Color(0xFFEE8AA8),
                green = Color(0xFF52D08A),
                orange = Color(0xFFF0A95A),
                red = Color(0xFFFF6B6B),
            )
        } else {
            QxPalette(
                background = Color(0xFFF7F8F4),
                card = Color(0xFFFFFFFF),
                separator = Color(0xFFDEE5DD),
                label = Color(0xFF203127),
                secondaryLabel = Color(0xFF53645A),
                tertiaryLabel = Color(0xFF728797),
                accent = Color(0xFF006F69),
                teal = Color(0xFF007A80),
                purple = Color(0xFF7E6BC4),
                pink = Color(0xFFD9648C),
                green = Color(0xFF08784D),
                orange = Color(0xFFA45C09),
                red = Color(0xFFBD3844),
            )
        }
        val accent = when (DataStore.appTheme) {
            0, Theme.TEAL -> base.accent
            else -> Color(MaterialColors.getColor(context, androidx.appcompat.R.attr.colorPrimary, base.accent.toArgb()))
        }
        base.copy(
            glass = glass,
            panel = panel?.let { Color(it) },
            accent = custom?.let { Color(it) } ?: accent,
            background = if (dark && DataStore.trueBlackEnabled) Color.Black else base.background,
        )
    }
}

@Composable
fun QxScaffold(
    title: String,
    palette: QxPalette,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 60.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(
                        painter = painterResource(R.drawable.baseline_arrow_back_24),
                        contentDescription = stringResource(R.string.qx_back),
                        tint = palette.accent,
                    )
                }
            } else {
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = title,
                modifier = Modifier.weight(1f),
                color = palette.label,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            actions()
        }
        content()
    }
}

@Composable
fun QxIconButton(
    icon: Int,
    contentDescription: String?,
    tint: Color,
    onClick: () -> Unit,
) {
    IconButton(onClick = onClick) {
        Icon(
            painter = painterResource(id = icon),
            contentDescription = contentDescription,
            tint = tint,
        )
    }
}

@Composable
fun QxSectionLabel(text: String, palette: QxPalette, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier.padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 6.dp),
        color = palette.secondaryLabel,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
    )
}

@Composable
fun QxCard(
    palette: QxPalette,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .glassSurface(palette, RoundedCornerShape(20.dp)),
        content = content,
    )
}

/** Pill shaped segmented control (iOS / Material 3 style), used on settings pages. */
@Composable
fun QxSegmented(
    options: List<String>,
    selectedIndex: Int,
    palette: QxPalette,
    modifier: Modifier = Modifier,
    onSelect: (Int) -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(50))
            .background(palette.card)
            .border(1.dp, palette.separator, RoundedCornerShape(50))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        options.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(50))
                    .background(if (selected) palette.accent else Color.Transparent)
                    .clickable { onSelect(index) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    color = if (selected) palette.onAccent else palette.secondaryLabel,
                    fontSize = 13.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
fun QxDivider(palette: QxPalette, inset: Dp = 14.dp) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = inset)
            .height(0.5.dp)
            .background(palette.separator),
    )
}

@Composable
fun QxChevron(palette: QxPalette) {
    Text(
        text = "›",
        color = palette.tertiaryLabel,
        fontSize = 22.sp,
        fontWeight = FontWeight.Light,
        modifier = Modifier.padding(start = 6.dp),
    )
}

@Composable
fun QxRow(
    title: String,
    palette: QxPalette,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    value: String? = null,
    onClick: (() -> Unit)? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) {
            leading()
            Spacer(Modifier.width(10.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = palette.label,
                fontSize = 16.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    color = palette.secondaryLabel,
                    fontSize = 12.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (value != null) {
            Text(
                text = value,
                modifier = Modifier.widthIn(max = 144.dp),
                overflow = TextOverflow.Ellipsis,
                color = palette.secondaryLabel,
                fontSize = 14.sp,
                maxLines = 1,
            )
            Spacer(Modifier.width(4.dp))
        }
        trailing?.invoke()
    }
}

@Composable
fun qxSwitchColors(palette: QxPalette) = SwitchDefaults.colors(
    checkedThumbColor = palette.onAccent,
    checkedTrackColor = palette.accent,
    uncheckedThumbColor = Color.White,
    uncheckedTrackColor = palette.tertiaryLabel.copy(alpha = 0.45f),
    uncheckedBorderColor = Color.Transparent,
)

@Composable
fun QxSwitch(
    checked: Boolean,
    palette: QxPalette,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true,
) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        enabled = enabled,
        colors = qxSwitchColors(palette),
    )
}

@Composable
fun QxSwitchRow(
    title: String,
    checked: Boolean,
    palette: QxPalette,
    onCheckedChange: (Boolean) -> Unit,
    subtitle: String? = null,
    enabled: Boolean = true,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = if (enabled) palette.label else palette.tertiaryLabel,
                fontSize = 16.sp,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    color = palette.secondaryLabel,
                    fontSize = 12.sp,
                )
            }
        }
        QxSwitch(
            checked = checked,
            palette = palette,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
        )
    }
}

@Composable
fun <T> QxChoiceDialog(
    title: String,
    options: List<Pair<String, T>>,
    selected: T,
    palette: QxPalette,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.card,
        titleContentColor = palette.label,
        textContentColor = palette.label,
        title = {
            Text(text = title, fontWeight = FontWeight.SemiBold)
        },
        text = {
            Column {
                options.forEachIndexed { index, (label, value) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(value) }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = label,
                            color = palette.label,
                            modifier = Modifier.weight(1f),
                            fontSize = 15.sp,
                        )
                        if (value == selected) {
                            Icon(
                                painter = painterResource(R.drawable.ic_mtrl_checked_circle),
                                contentDescription = null,
                                tint = palette.accent,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    if (index != options.lastIndex) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(0.5.dp)
                                .background(palette.separator),
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.qx_close), color = palette.accent)
            }
        },
    )
}

@Composable
fun QxInputDialog(
    title: String,
    initial: String,
    palette: QxPalette,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var value by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.card,
        title = { Text(text = title, color = palette.label, fontWeight = FontWeight.SemiBold) },
        text = {
            OutlinedTextField(
                value = value,
                onValueChange = { value = it },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = palette.label,
                    unfocusedTextColor = palette.label,
                    focusedBorderColor = palette.accent,
                    unfocusedBorderColor = palette.separator,
                    cursorColor = palette.accent,
                ),
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(value) }) {
                Text(text = stringResource(R.string.qx_ok), color = palette.accent)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.qx_cancel), color = palette.secondaryLabel)
            }
        },
    )
}

@Composable
internal fun QxSearchField(
    value: String,
    hint: Int,
    palette: QxPalette,
    onChange: (String) -> Unit,
) {
    val focus = remember { FocusRequester() }
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp).focusRequester(focus),
        placeholder = { Text(stringResource(hint), color = palette.secondaryLabel, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        trailingIcon = {
            if (value.isNotEmpty()) {
                QxIconButton(R.drawable.ic_navigation_close, stringResource(R.string.dashboard_clear),
                    palette.secondaryLabel) { onChange("") }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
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
    LaunchedEffect(focus) { focus.requestFocus() }
}
