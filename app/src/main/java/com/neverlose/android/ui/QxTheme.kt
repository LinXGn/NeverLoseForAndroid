package com.neverlose.android.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.material.color.MaterialColors
import com.neverlose.android.R
import com.neverlose.android.database.DataStore
import com.neverlose.android.utils.Theme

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
    val tint = lerp(base, palette.accent, .045f * strength)
    return clipped.background(Brush.linearGradient(listOf(
        highlight.copy(alpha = 1f - .04f * strength),
        base.copy(alpha = 1f - .09f * strength),
        tint.copy(alpha = 1f - .07f * strength),
    )))
}

internal fun defaultQxPalette(dark: Boolean): QxPalette = if (dark) {
    QxPalette(
        background = Color(0xFF0E0E10),
        card = Color(0xFF1C1C1E),
        separator = Color(0xFF38383A),
        label = Color(0xFFFFFFFF),
        secondaryLabel = Color(0xFFAFAFB5),
        tertiaryLabel = Color(0xFF85858C),
        accent = Color(0xFF64ADFF),
        teal = Color(0xFF64D2FF),
        purple = Color(0xFFBF5AF2),
        pink = Color(0xFFEE8AA8),
        green = Color(0xFF30D158),
        orange = Color(0xFFF0A95A),
        red = Color(0xFFFF6B6B),
    )
} else {
    QxPalette(
        background = Color(0xFFF2F2F7),
        card = Color(0xFFFFFFFF),
        separator = Color(0xFFDCDCE0),
        label = Color(0xFF1C1C1E),
        secondaryLabel = Color(0xFF636368),
        tertiaryLabel = Color(0xFF898990),
        accent = Color(0xFF0066D6),
        teal = Color(0xFF007F98),
        purple = Color(0xFF7952C7),
        pink = Color(0xFFD62958),
        green = Color(0xFF138642),
        orange = Color(0xFFAE5700),
        red = Color(0xFFD32D26),
    )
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
        val base = defaultQxPalette(dark)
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
                .heightIn(min = if (onBack == null) 74.dp else 56.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(
                        painter = painterResource(R.drawable.qx_chevron_back),
                        contentDescription = stringResource(R.string.qx_back),
                        tint = palette.navAccent,
                    )
                }
            } else {
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = title,
                modifier = Modifier.weight(1f),
                color = palette.label,
                fontSize = if (onBack == null) 32.sp else 18.sp,
                letterSpacing = if (onBack == null) (-0.6).sp else 0.sp,
                fontWeight = if (onBack == null) FontWeight.Bold else FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            actions()
        }
        content()
    }
}

@Composable
internal fun QxIconTile(icon: Int, tint: Color) {
    Box(
        modifier = Modifier.size(30.dp).background(tint, RoundedCornerShape(7.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(icon), contentDescription = null, tint = if (tint.luminance() > .45f) Color.Black else Color.White, modifier = Modifier.size(20.dp))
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
        fontSize = 13.sp,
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
            .glassSurface(palette, RoundedCornerShape(16.dp)),
        content = content,
    )
}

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
            .selectableGroup()
            .background(palette.tertiaryLabel.copy(alpha = .18f), RoundedCornerShape(11.dp))
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        options.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .then(if (selected) Modifier.shadow(2.dp, RoundedCornerShape(8.dp)) else Modifier)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (selected) palette.card else Color.Transparent)
                    .selectable(selected, role = Role.Tab) { onSelect(index) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    color = if (selected) palette.label else palette.secondaryLabel,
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
    Icon(
        painterResource(R.drawable.qx_chevron_back),
        contentDescription = null,
        tint = palette.tertiaryLabel,
        modifier = Modifier.padding(start = 6.dp).size(17.dp).rotate(180f),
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
            .heightIn(min = 50.dp)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp, vertical = 10.dp),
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
                fontSize = 17.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    color = palette.secondaryLabel,
                    fontSize = 13.sp,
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
                fontSize = 15.sp,
                maxLines = 1,
            )
            Spacer(Modifier.width(4.dp))
        }
        trailing?.invoke()
    }
}

@Composable
fun QxSwitch(
    checked: Boolean,
    palette: QxPalette,
    onCheckedChange: ((Boolean) -> Unit)?,
    enabled: Boolean = true,
) {
    val track by animateColorAsState(
        if (checked) Color(0xFF34C759) else palette.tertiaryLabel.copy(alpha = .35f),
        label = "switchTrack",
    )
    val position by animateDpAsState(if (checked) 20.dp else 0.dp, label = "switchThumb")
    Box(
        Modifier.size(51.dp, 48.dp).alpha(if (enabled) 1f else .45f)
            .then(if (onCheckedChange == null) Modifier else Modifier.toggleable(
                checked, enabled = enabled, role = Role.Switch, onValueChange = onCheckedChange,
            )),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(51.dp, 31.dp).background(track, CircleShape).padding(2.dp)) {
            Box(Modifier.offset(x = position).size(27.dp).shadow(2.dp, CircleShape)
                .background(Color.White, CircleShape))
        }
    }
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
            .toggleable(checked, enabled = enabled, role = Role.Switch, onValueChange = onCheckedChange)
            .padding(horizontal = 16.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = if (enabled) palette.label else palette.tertiaryLabel,
                fontSize = 17.sp,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    color = palette.secondaryLabel,
                    fontSize = 13.sp,
                )
            }
        }
        QxSwitch(
            checked = checked,
            palette = palette,
            onCheckedChange = null,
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
        shape = RoundedCornerShape(20.dp),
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
        shape = RoundedCornerShape(20.dp),
        onDismissRequest = onDismiss,
        containerColor = palette.card,
        title = { Text(text = title, color = palette.label, fontWeight = FontWeight.SemiBold) },
        text = {
            OutlinedTextField(
                value = value,
                onValueChange = { value = it },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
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
    autoFocus: Boolean = true,
    onChange: (String) -> Unit,
) {
    val focus = remember { FocusRequester() }
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp).focusRequester(focus),
        placeholder = { Text(stringResource(hint), color = palette.secondaryLabel, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        leadingIcon = {
            Icon(painterResource(R.drawable.ic_search_black_24), null, tint = palette.secondaryLabel)
        },
        trailingIcon = {
            if (value.isNotEmpty()) {
                QxIconButton(R.drawable.ic_navigation_close, stringResource(R.string.dashboard_clear),
                    palette.secondaryLabel) { onChange("") }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = palette.label,
            unfocusedTextColor = palette.label,
            focusedContainerColor = palette.tertiaryLabel.copy(alpha = .12f),
            unfocusedContainerColor = palette.tertiaryLabel.copy(alpha = .12f),
            focusedBorderColor = Color.Transparent,
            unfocusedBorderColor = Color.Transparent,
            cursorColor = palette.accent,
        ),
    )
    if (autoFocus) LaunchedEffect(focus) { focus.requestFocus() }
}
