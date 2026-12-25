package com.neverlose.android.features.ui.theme

import android.content.Context
import android.os.Build
import androidx.annotation.AttrRes
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.appcompat.R as AppCompatR
import com.google.android.material.R as MaterialR
import com.google.android.material.color.MaterialColors
import com.neverlose.android.database.DataStore
import com.neverlose.android.utils.Theme
import kotlin.math.max
import kotlin.math.min

import com.neverlose.android.features.ui.component.LocalQxBottomDockDp
import com.neverlose.android.features.ui.component.rememberQxBottomInsetDp

private val QxDarkInk = Color(0xFF0E1B18)

private fun qxContrastRatio(first: Color, second: Color): Float {
    val l1 = first.luminance()
    val l2 = second.luminance()
    return (max(l1, l2) + 0.05f) / (min(l1, l2) + 0.05f)
}

fun qxContrastColor(background: Color): Color {
    return if (background.luminance() > 0.28f) {
        QxDarkInk
    } else {
        Color.White
    }
}

private fun ensureReadableOn(foreground: Color, background: Color): Color {
    return if (qxContrastRatio(foreground, background) < 3.5f) {
        qxContrastColor(background)
    } else {
        foreground
    }
}

@Immutable
data class QxHeroPalette(
    val gradientStart: Color,
    val gradientMid: Color,
    val gradientEnd: Color,
    val onHero: Color,
    val onHeroMuted: Color,
    val glassContainer: Color,
    val glassBorder: Color,
    val watermarkTint: Color,
)

@Composable
fun rememberQxHeroPalette(
    primary: Color = MaterialTheme.colorScheme.primary,
): QxHeroPalette = remember(primary) {
    val isBrightPrimary = primary.luminance() > 0.28f
    val gradientStart = if (isBrightPrimary) {
        primary
    } else {
        lerp(primary, Color.White, 0.12f)
    }
    val gradientMid = if (isBrightPrimary) {
        lerp(primary, Color.Black, 0.10f)
    } else {
        primary
    }
    val gradientEnd = lerp(primary, Color.Black, if (isBrightPrimary) 0.34f else 0.30f)

    val effectiveLum =
        gradientStart.luminance() * 0.45f +
            gradientMid.luminance() * 0.40f +
            gradientEnd.luminance() * 0.15f
    val useDarkInk = effectiveLum > 0.28f
    val onHero = if (useDarkInk) QxDarkInk else Color.White

    QxHeroPalette(
        gradientStart = gradientStart,
        gradientMid = gradientMid,
        gradientEnd = gradientEnd,
        onHero = onHero,
        onHeroMuted = onHero.copy(alpha = if (useDarkInk) 0.76f else 0.85f),
        glassContainer = if (useDarkInk) {
            Color.Black.copy(alpha = 0.09f)
        } else {
            Color.White.copy(alpha = 0.18f)
        },
        glassBorder = if (useDarkInk) {
            Color.Black.copy(alpha = 0.16f)
        } else {
            Color.White.copy(alpha = 0.24f)
        },
        watermarkTint = if (useDarkInk) {
            Color.Black.copy(alpha = 0.08f)
        } else {
            Color.White.copy(alpha = 0.11f)
        },
    )
}

@Immutable
data class QxExtendedColors(
    val warning: Color,
    val onWarning: Color,
    val warningContainer: Color,
    val success: Color,
    val softPanel: Color,
)

private val LightQxExtended = QxExtendedColors(
    warning = Color(0xFFD97706),
    onWarning = Color.White,
    warningContainer = Color(0xFFFEF3C7),
    success = Color(0xFF00897B),
    softPanel = Color(0xFFF0F9F8),
)

private val DarkQxExtended = QxExtendedColors(
    warning = Color(0xFFFBBF24),
    onWarning = Color(0xFF1F1600),
    warningContainer = Color(0xFF3A2A06),
    success = Color(0xFF4DD0C4),
    softPanel = Color(0xFF132220),
)

val LocalQxExtendedColors = staticCompositionLocalOf { LightQxExtended }

val QxShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

private val DefaultQxLightColors = lightColorScheme(
    primary = Color(0xFF4B5A94),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDDE2F7),
    onPrimaryContainer = Color(0xFF131A33),
    secondary = Color(0xFF5B6178),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDFE3F2),
    onSecondaryContainer = Color(0xFF1B1F2E),
    surface = Color(0xFFF3F4FA),
    onSurface = Color(0xFF1B1D26),
    surfaceVariant = Color(0xFFE4E6F0),
    onSurfaceVariant = Color(0xFF7C8091),
)

private val DefaultQxDarkColors = darkColorScheme(
    primary = Color(0xFF8FA0F2),
    onPrimary = Color(0xFF141A33),
    primaryContainer = Color(0xFF394672),
    onPrimaryContainer = Color(0xFFDDE2FF),
    secondary = Color(0xFF9DA3BC),
    onSecondary = Color(0xFF1A1E2C),
    secondaryContainer = Color(0xFF3A4058),
    onSecondaryContainer = Color(0xFFDDE2F7),
    surface = Color(0xFF0F1117),
    onSurface = Color(0xFFF1F3F9),
    surfaceVariant = Color(0xFF2B2F3C),
    onSurfaceVariant = Color(0xFFA0A5B6),
)

/**
 * Bridges QxBox's active Material3Expressive XML theme (22 accent themes, Material You dynamic,
 * dark mode, and AMOLED True Black) into Jetpack Compose so XML and Compose screens stay 100% consistent.
 */
@Composable
fun QxBoxTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    trueBlack: Boolean = remember { DataStore.trueBlackEnabled },
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current

    val colorScheme = remember(context, darkTheme, trueBlack) {
        val fallback = if (darkTheme) DefaultQxDarkColors else DefaultQxLightColors
        val base = resolveColorSchemeFromHostTheme(context, fallback)

        val contrastGuarded = base.copy(
            onPrimary = ensureReadableOn(base.onPrimary, base.primary),
            onSecondary = ensureReadableOn(base.onSecondary, base.secondary),
            onTertiary = ensureReadableOn(base.onTertiary, base.tertiary),
            onPrimaryContainer = ensureReadableOn(base.onPrimaryContainer, base.primaryContainer),
            onSecondaryContainer = ensureReadableOn(base.onSecondaryContainer, base.secondaryContainer),
            onTertiaryContainer = ensureReadableOn(base.onTertiaryContainer, base.tertiaryContainer),
        )

        if (darkTheme && trueBlack) {
            contrastGuarded.copy(
                background = Color.Black,
                surface = Color.Black,
                surfaceContainerLowest = Color.Black,
                surfaceContainerLow = Color(0xFF0A0A0A),
                surfaceContainer = Color(0xFF121212),
                surfaceContainerHigh = Color(0xFF181818),
                surfaceContainerHighest = Color(0xFF202020),
            )
        } else {
            contrastGuarded
        }
    }

    val extended = remember(darkTheme, trueBlack, colorScheme) {
        val baseExt = if (darkTheme) DarkQxExtended else LightQxExtended
        if (darkTheme && trueBlack) {
            baseExt.copy(softPanel = Color(0xFF101817))
        } else {
            baseExt.copy(
                softPanel = colorScheme.primaryContainer.copy(alpha = if (darkTheme) 0.22f else 0.35f),
            )
        }
    }

    val bottomDockDp = rememberQxBottomInsetDp()

    CompositionLocalProvider(
        LocalQxExtendedColors provides extended,
        LocalQxBottomDockDp provides bottomDockDp,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            shapes = QxShapes,
            typography = Typography(),
            content = content,
        )
    }
}

private fun resolveColorSchemeFromHostTheme(
    context: Context,
    fallback: ColorScheme,
): ColorScheme {
    fun attr(@AttrRes id: Int, defaultColor: Color): Color {
        val resolved = MaterialColors.getColor(context, id, defaultColor.toArgb())
        return Color(resolved)
    }

    return fallback.copy(
        primary = attr(AppCompatR.attr.colorPrimary, fallback.primary),
        onPrimary = attr(MaterialR.attr.colorOnPrimary, fallback.onPrimary),
        primaryContainer = attr(MaterialR.attr.colorPrimaryContainer, fallback.primaryContainer),
        onPrimaryContainer = attr(MaterialR.attr.colorOnPrimaryContainer, fallback.onPrimaryContainer),
        secondary = attr(MaterialR.attr.colorSecondary, fallback.secondary),
        onSecondary = attr(MaterialR.attr.colorOnSecondary, fallback.onSecondary),
        secondaryContainer = attr(MaterialR.attr.colorSecondaryContainer, fallback.secondaryContainer),
        onSecondaryContainer = attr(MaterialR.attr.colorOnSecondaryContainer, fallback.onSecondaryContainer),
        tertiary = attr(MaterialR.attr.colorTertiary, fallback.tertiary),
        onTertiary = attr(MaterialR.attr.colorOnTertiary, fallback.onTertiary),
        tertiaryContainer = attr(MaterialR.attr.colorTertiaryContainer, fallback.tertiaryContainer),
        onTertiaryContainer = attr(MaterialR.attr.colorOnTertiaryContainer, fallback.onTertiaryContainer),
        surface = attr(MaterialR.attr.colorSurface, fallback.surface),
        onSurface = attr(MaterialR.attr.colorOnSurface, fallback.onSurface),
        surfaceVariant = attr(MaterialR.attr.colorSurfaceVariant, fallback.surfaceVariant),
        onSurfaceVariant = attr(MaterialR.attr.colorOnSurfaceVariant, fallback.onSurfaceVariant),
        surfaceContainerLowest = attr(MaterialR.attr.colorSurfaceContainerLowest, fallback.surfaceContainerLowest),
        surfaceContainerLow = attr(MaterialR.attr.colorSurfaceContainerLow, fallback.surfaceContainerLow),
        surfaceContainer = attr(MaterialR.attr.colorSurfaceContainer, fallback.surfaceContainer),
        surfaceContainerHigh = attr(MaterialR.attr.colorSurfaceContainerHigh, fallback.surfaceContainerHigh),
        surfaceContainerHighest = attr(MaterialR.attr.colorSurfaceContainerHighest, fallback.surfaceContainerHighest),
        outline = attr(MaterialR.attr.colorOutline, fallback.outline),
        outlineVariant = attr(MaterialR.attr.colorOutlineVariant, fallback.outlineVariant),
        error = attr(AppCompatR.attr.colorError, fallback.error),
        onError = attr(MaterialR.attr.colorOnError, fallback.onError),
    )
}

object QxTheme {
    val extendedColors: QxExtendedColors
        @Composable get() = LocalQxExtendedColors.current
}
