package com.ngntd.dynamicisland

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class IslandAudioEventReducerTest {
    @Test
    fun `emits first observed music volume`() {
        val (state, event) = IslandAudioEventReducer.reduceMusicVolume(
            current = 7,
            max = 15,
            state = IslandAudioMonitorState()
        )

        assertEquals(IslandAudioMonitorState(lastVolume = 7), state)
        assertEquals(IslandEvent.OnVolumeChanged(level = 7, max = 15), event)
    }

    @Test
    fun `suppresses duplicate music volume`() {
        val (state, event) = IslandAudioEventReducer.reduceMusicVolume(
            current = 7,
            max = 15,
            state = IslandAudioMonitorState(lastVolume = 7)
        )

        assertEquals(IslandAudioMonitorState(lastVolume = 7), state)
        assertNull(event)
    }
}
