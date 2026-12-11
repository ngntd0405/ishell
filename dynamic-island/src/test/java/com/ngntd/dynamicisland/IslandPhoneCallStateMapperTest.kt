package com.ngntd.dynamicisland

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class IslandPhoneCallStateMapperTest {
    @Test
    fun `maps offhook state to ongoing call event`() {
        val event = IslandPhoneCallStateMapper.toEvent(
            state = IslandPhoneCallStateMapper.CALL_STATE_OFFHOOK,
            nowMs = 123L
        )

        assertEquals(IslandEvent.OnCallOngoing(startTime = 123L), event)
    }

    @Test
    fun `maps idle state to call ended event`() {
        val event = IslandPhoneCallStateMapper.toEvent(
            state = IslandPhoneCallStateMapper.CALL_STATE_IDLE,
            nowMs = 123L
        )

        assertEquals(IslandEvent.OnCallEnded, event)
    }

    @Test
    fun `ignores ringing state`() {
        val event = IslandPhoneCallStateMapper.toEvent(
            state = IslandPhoneCallStateMapper.CALL_STATE_RINGING,
            nowMs = 123L
        )

        assertNull(event)
    }
}
