package com.neverlose.android.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class DashboardValuesTest {
    @Test
    fun validMeasurementsComeFirstAndUnknownNodesKeepTheirOrder() {
        val nodes = listOf(2 to 1, 1 to 300, 0 to 0, 1 to 0, 1 to 42, 3 to 7)
        assertEquals(
            listOf(1 to 42, 1 to 300, 2 to 1, 0 to 0, 1 to 0, 3 to 7),
            nodes.sortedBy { (status, ping) -> latencyOrder(status, ping) },
        )
    }

    @Test
    fun errorsIncludeFatalAndWarningsAreSeparate() {
        assertEquals(0, logSeverity(" I Service started"))
        assertEquals(1, logSeverity(" W Service retry"))
        assertEquals(1, logSeverity("WARN timeout"))
        assertEquals(2, logSeverity(" F Service crashed"))
        assertEquals(2, logSeverity(" E Service failed"))
        assertEquals(2, logSeverity("FATAL exception"))
        assertEquals(2, logSeverity("ERROR connection refused"))
    }

    @Test
    fun ratesAndTotalsUseDifferentUnitsAndNeverGoNegative() {
        assertEquals("0 B/s", qxFormatSpeed(-1))
        assertEquals("0 B", qxFormatBytes(-1))
        assertEquals("1023 B/s", qxFormatSpeed(1023))
        assertEquals("1.0 KB/s", qxFormatSpeed(1024))
        assertEquals("1.00 MB/s", qxFormatSpeed(1048576))
        assertEquals("1.0 MB", qxFormatBytes(1048576))
        assertEquals("1.00 GB", qxFormatBytes(1073741824))
    }
}
