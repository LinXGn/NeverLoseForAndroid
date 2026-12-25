package com.neverlose.android.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PaletteValuesTest {
    @Test fun acceptsBothHexFormsAndPreservesLeadingZeros() {
        for (input in listOf("#000aEF", "000AEF")) {
            assertEquals(0x000AEF, parsePaletteRgb(input))
            assertEquals("000AEF", rgbHex(parsePaletteRgb(input)!!))
        }
        assertEquals("FFFFFF", rgbHex(-1))
    }

    @Test fun rejectsPartialAndNonRgbValues() {
        for (input in listOf("", "#", "123", "GG0000", "#12345678", " 123456")) {
            assertNull(parsePaletteRgb(input))
        }
    }
}
