package com.neverlose.android.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RouteQualityTest {
    @Test fun rejectsMissingAndFailedRounds() {
        assertNull(routeQuality(1, listOf(10, 20)))
        assertNull(routeQuality(1, listOf(10, 0, 20)))
        assertNull(routeQuality(1, listOf(-1, 30, 20)))
        assertNull(recommendRoute(emptyList(), 1))
    }

    @Test fun stableRouteBeatsLuckyMinimum() {
        val uneven = routeQuality(1, listOf(120, 15, 35))!!
        val steady = routeQuality(2, listOf(49, 48, 50))!!
        assertEquals(RouteQuality(1, 35, 105), uneven)
        assertEquals(steady, recommendRoute(listOf(uneven, steady), 1))
        assertEquals(steady, recommendRoute(listOf(steady), 99))
    }

    @Test fun resistsSmallChangesInBothFastAndSlowNetworks() {
        fun compare(old: Int, new: Int) = recommendRoute(
            listOf(RouteQuality(1, old, 0), RouteQuality(2, new, 0)), 1
        )?.id
        assertEquals(1L, compare(40, 30))
        assertEquals(1L, compare(400, 370))
        assertEquals(2L, compare(400, 360))
        assertEquals(2L, compare(40, 25))
    }
}
