package io.nekohasekai.sagernet.bg.proto

import org.junit.Assert.*
import org.junit.Test

class ProbeScheduleTest {
    @Test fun coldStartUsesConfiguredInterval() {
        val schedule = ProbeSchedule()
        assertFalse(schedule.record(false))
        assertEquals(60_000L, schedule.delayMs(60_000L))
        assertFalse(schedule.record(false))
        assertTrue(schedule.record(false))
    }

    @Test fun onlyPersistentFailuresTriggerRestart() {
        val schedule = ProbeSchedule()
        assertFalse(schedule.record(true))
        assertFalse(schedule.record(false))
        assertEquals(5_000L, schedule.delayMs(60_000L))
        assertFalse(schedule.record(false))
        assertEquals(10_000L, schedule.delayMs(60_000L))
        assertFalse(schedule.record(true))
        assertEquals(60_000L, schedule.delayMs(60_000L))
        assertFalse(schedule.record(false))
        assertFalse(schedule.record(false))
        assertTrue(schedule.record(false))
    }
}
