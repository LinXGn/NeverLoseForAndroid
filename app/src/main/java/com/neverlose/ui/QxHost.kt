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

/** Applies the Never Lose Material3 color scheme to a composable subtree. */
@Composable
fun NeverLoseTheme(content: @Composable () -> Unit) {
    val palette = rememberQxPalette()
    val dark = isSystemInDarkTheme()
    val scheme = if (dark) {
        darkColorScheme(
            primary = palette.accent,
            onPrimary = palette.onAccent,
            primaryContainer = androidx.compose.ui.graphics.Color(0xFF124943),
            onPrimaryContainer = androidx.compose.ui.graphics.Color(0xFFA9F5E6),
            secondary = palette.secondaryLabel,
            secondaryContainer = androidx.compose.ui.graphics.Color(0xFF243B4C),
            onSecondaryContainer = androidx.compose.ui.graphics.Color(0xFFD1F2EB),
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
            onPrimary = palette.onAccent,
            primaryContainer = androidx.compose.ui.graphics.Color(0xFFD1F2EB),
            onPrimaryContainer = androidx.compose.ui.graphics.Color(0xFF073D38),
            secondary = palette.secondaryLabel,
            secondaryContainer = androidx.compose.ui.graphics.Color(0xFFDBE9F0),
            onSecondaryContainer = androidx.compose.ui.graphics.Color(0xFF10263A),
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
    requireContext().qxComposeView(content).apply { id = io.nekohasekai.sagernet.R.id.qx_fragment_content }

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
