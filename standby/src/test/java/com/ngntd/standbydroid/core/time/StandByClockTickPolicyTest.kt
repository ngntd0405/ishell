package com.ngntd.standbydroid.core.time

import org.junit.Assert.assertEquals
import org.junit.Test

class StandByClockTickPolicyTest {
    @Test
    fun delayUntilNextMinuteAlignsToMinuteBoundary() {
        assertEquals(60_000L, StandByClockTickPolicy.delayUntilNextMinute(second = 0, nano = 0))
        assertEquals(1_000L, StandByClockTickPolicy.delayUntilNextMinute(second = 59, nano = 0))
        assertEquals(500L, StandByClockTickPolicy.delayUntilNextMinute(second = 59, nano = 500_000_000))
    }
}
