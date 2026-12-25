package com.neverlose.android.components.speedtest

import org.junit.Assert.assertEquals
import org.junit.Test

class SpeedMetricsTest {
    @Test fun preservesProbeOrder() {
        assertEquals(40L, calculateJitter(listOf(10L, 50L, 10L, 50L, 10L)))
        assertEquals(0L, calculateJitter(listOf(20L)))
    }

    @Test fun reportsMegabitsPerSecond() {
        assertEquals(4.0, measuredMbps(1_000_000, 2.0), 0.0001)
        assertEquals(0.0, measuredMbps(0, 2.0), 0.0)
        assertEquals(0.0, measuredMbps(1000, 0.0), 0.0)
    }
}
