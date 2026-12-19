package com.neverlose.ui

import android.content.Context
import android.graphics.Color
import android.view.View
import androidx.activity.ComponentActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.core.view.WindowCompat
import androidx.fragment.app.Fragment
import com.google.android.material.bottomsheet.BottomSheetDialog

/** Applies the Never Loser Material3 color scheme to a composable subtree. */
@Composable
fun NeverLoseTheme(content: @Composable () -> Unit) {
    val palette = rememberQxPalette()
    val dark = isSystemInDarkTheme()
    val scheme = if (dark) {
        darkColorScheme(
            primary = palette.accent,
            onPrimary = androidx.compose.ui.graphics.Color(0xFF141A33),
            primaryContainer = androidx.compose.ui.graphics.Color(0xFF394672),
            onPrimaryContainer = androidx.compose.ui.graphics.Color(0xFFDDE2FF),
            secondary = palette.secondaryLabel,
            secondaryContainer = androidx.compose.ui.graphics.Color(0xFF3A4058),
            onSecondaryContainer = androidx.compose.ui.graphics.Color(0xFFDDE2F7),
            background = palette.background,
            surface = palette.card,
            surfaceVariant = palette.card,
            onSurface = palette.label,
            onSurfaceVariant = palette.secondaryLabel,
            outline = palette.separator,
            outlineVariant = palette.separator,
            error = palette.red,
        )
    } else {
        lightColorScheme(
            primary = palette.accent,
            onPrimary = androidx.compose.ui.graphics.Color.White,
            primaryContainer = androidx.compose.ui.graphics.Color(0xFFDDE2F7),
            onPrimaryContainer = androidx.compose.ui.graphics.Color(0xFF131A33),
            secondary = palette.secondaryLabel,
            secondaryContainer = androidx.compose.ui.graphics.Color(0xFFDFE3F2),
            onSecondaryContainer = androidx.compose.ui.graphics.Color(0xFF1B1F2E),
            background = palette.background,
            surface = palette.card,
            surfaceVariant = palette.card,
            onSurface = palette.label,
            onSurfaceVariant = palette.secondaryLabel,
            outline = palette.separator,
            outlineVariant = palette.separator,
            error = palette.red,
        )
    }
    MaterialTheme(colorScheme = scheme, content = content)
}

fun Fragment.qxComposeView(content: @Composable () -> Unit): ComposeView =
    requireContext().qxComposeView(content)

fun Context.qxComposeView(content: @Composable () -> Unit): ComposeView = ComposeView(this).apply {
    setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
    setContent {
        NeverLoseTheme(content = content)
    }
}

fun ComponentActivity.setQxContent(content: @Composable () -> Unit) {
    WindowCompat.setDecorFitsSystemWindows(window, false)
    @Suppress("DEPRECATION")
    window.statusBarColor = Color.TRANSPARENT
    setContentView(qxComposeView(content))
}

fun BottomSheetDialog.clearQxSheetBackground() {
    findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)?.setBackgroundColor(
        Color.TRANSPARENT
    )
}
