package com.neverlose.android.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GlassContrastTest {
    private fun palette(card: Color, text: Color, accent: Color) = QxPalette(
        background = card, card = card, separator = text, label = text,
        secondaryLabel = text, tertiaryLabel = text, accent = accent,
        teal = accent, purple = accent, pink = accent, green = accent,
        orange = accent, red = accent,
    )

    @Test fun tabLabelsRemainVisibleWithMatchingCustomColors() {
        assertEquals(Color.Black, palette(Color.White, Color.Black, Color.White).navAccent)
        assertEquals(Color.White, palette(Color.Black, Color.White, Color.Black).navAccent)
        assertEquals(Color.Blue, palette(Color.White, Color.Black, Color.Blue).navAccent)
    }

    @Test fun mediumGrayButtonsUseDarkText() {
        assertEquals(Color.Black, palette(Color.White, Color.Black, Color(0xFF808080)).onAccent)
    }

    @Test fun defaultTextAndActionsHaveReadableContrastInBothThemes() {
        for (dark in listOf(false, true)) {
            val colors = defaultQxPalette(dark)
            for (surface in listOf(colors.card, colors.background)) {
                for (ink in listOf(colors.label, colors.secondaryLabel, colors.accent)) {
                    val a = ink.luminance()
                    val b = surface.luminance()
                    val contrast = (maxOf(a, b) + .05f) / (minOf(a, b) + .05f)
                    assertTrue("$ink on $surface has contrast $contrast", contrast >= 4.5f)
                }
            }
        }
    }
}
