package com.ngntd.dynamicisland

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IslandRecordingStateCalculatorTest {
    @Test
    fun `default display without mirroring is not recording`() {
        val recording = IslandRecordingStateCalculator.isRecording(
            displays = listOf(IslandDisplaySnapshot.defaultDisplay()),
            isMirroring = false
        )

        assertFalse(recording)
    }

    @Test
    fun `non default display is recording`() {
        val recording = IslandRecordingStateCalculator.isRecording(
            displays = listOf(IslandDisplaySnapshot(displayId = 42, flags = 0)),
            isMirroring = false
        )

        assertTrue(recording)
    }

    @Test
    fun `presentation display is recording`() {
        val recording = IslandRecordingStateCalculator.isRecording(
            displays = listOf(
                IslandDisplaySnapshot(
                    displayId = IslandRecordingStateCalculator.DEFAULT_DISPLAY_ID,
                    flags = IslandRecordingStateCalculator.PRESENTATION_FLAG
                )
            ),
            isMirroring = false
        )

        assertTrue(recording)
    }

    @Test
    fun `mirroring route is recording`() {
        val recording = IslandRecordingStateCalculator.isRecording(
            displays = listOf(IslandDisplaySnapshot.defaultDisplay()),
            isMirroring = true
        )

        assertTrue(recording)
    }
}
