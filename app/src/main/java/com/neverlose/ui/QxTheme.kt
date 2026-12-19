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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.nekohasekai.sagernet.R
import java.util.Locale

/** iOS / Quantumult X style palette, shared by every Never Loser screen. */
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
)

@Composable
fun rememberQxPalette(): QxPalette {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    return remember(dark) {
        if (dark) {
            QxPalette(
                background = Color(0xFF000000),
                card = Color(0xFF1C1C1E),
                separator = Color(0xFF38383A),
                label = Color(0xFFFFFFFF),
                secondaryLabel = Color(0xFF98989F),
                tertiaryLabel = Color(0xFF636366),
                accent = Color(0xFF0A84FF),
                teal = Color(0xFF40C4CE),
                purple = Color(0xFF9B7BEF),
                pink = Color(0xFFF06292),
                green = Color(0xFF30D158),
                orange = Color(0xFFFF9F0A),
                red = Color(0xFFFF453A),
            )
        } else {
            QxPalette(
                background = Color(0xFFF2F2F7),
                card = Color(0xFFFFFFFF),
                separator = Color(0xFFE5E5EA),
                label = Color(0xFF000000),
                secondaryLabel = Color(0xFF8E8E93),
                tertiaryLabel = Color(0xFFC7C7CC),
                accent = Color(0xFF007AFF),
                teal = Color(0xFF2DB7C4),
                purple = Color(0xFF7E57C2),
                pink = Color(0xFFEC407A),
                green = Color(0xFF34C759),
                orange = Color(0xFFFF9500),
                red = Color(0xFFFF3B30),
            )
        }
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
                .height(52.dp)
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
                fontSize = 20.sp,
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
            .clip(RoundedCornerShape(12.dp))
            .background(palette.card),
        content = content,
    )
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
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 14.dp, vertical = 11.dp),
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
    checkedThumbColor = Color.White,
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

data class QxDockItem(
    val icon: Int,
    val label: String,
    val tint: Color,
    val onClick: () -> Unit,
)

/** Quantumult X style bottom toolbar: white circular icon buttons floating on the page background. */
@Composable
fun QxBottomDock(palette: QxPalette, items: List<QxDockItem>) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEach { item ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(palette.card)
                        .border(0.5.dp, palette.separator, CircleShape)
                        .clickable(onClick = item.onClick),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(id = item.icon),
                        contentDescription = item.label,
                        tint = item.tint,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    }
}

fun qxFormatSpeed(bytesPerSecond: Long): String {
    val v = bytesPerSecond.coerceAtLeast(0L)
    return when {
        v < 1024L -> "$v B/s"
        v < 1024L * 1024L -> String.format(Locale.US, "%.1f KB/s", v / 1024.0)
        v < 1024L * 1024L * 1024L -> String.format(Locale.US, "%.2f MB/s", v / 1048576.0)
        else -> String.format(Locale.US, "%.2f GB/s", v / 1073741824.0)
    }
}

fun qxFormatBytes(bytes: Long): String {
    val v = bytes.coerceAtLeast(0L)
    return when {
        v < 1024L -> "$v B"
        v < 1024L * 1024L -> String.format(Locale.US, "%.1f KB", v / 1024.0)
        v < 1024L * 1024L * 1024L -> String.format(Locale.US, "%.1f MB", v / 1048576.0)
        else -> String.format(Locale.US, "%.2f GB", v / 1073741824.0)
    }
}
