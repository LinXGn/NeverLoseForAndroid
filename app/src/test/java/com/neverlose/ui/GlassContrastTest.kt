package com.neverlose.ui

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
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
}
