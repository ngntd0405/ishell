package com.ngntd.liveactivity.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LiveActivityModelTest {
    @Test
    fun percentProgressClampsIntoZeroToOneRange() {
        assertEquals(0f, LiveActivityProgress.Percent(-0.4f).fraction, 0.0001f)
        assertEquals(0.42f, LiveActivityProgress.Percent(0.42f).fraction, 0.0001f)
        assertEquals(1f, LiveActivityProgress.Percent(1.4f).fraction, 0.0001f)
    }

    @Test
    fun ratioProgressHandlesInvalidMaximumSafely() {
        assertEquals(0f, LiveActivityProgress.Ratio(current = 5L, max = 0L).fraction, 0.0001f)
        assertEquals(0.5f, LiveActivityProgress.Ratio(current = 5L, max = 10L).fraction, 0.0001f)
        assertEquals(1f, LiveActivityProgress.Ratio(current = 15L, max = 10L).fraction, 0.0001f)
    }

    @Test
    fun activityKnowsExpiredAndTerminalStatus() {
        val activity = LiveActivity(
            id = LiveActivityId("download:1"),
            type = LiveActivityType.Download,
            title = "Downloading",
            subtitle = "File",
            status = LiveActivityStatus.Active,
            priority = LiveActivityPriority.Normal,
            createdAtMillis = 1_000L,
            updatedAtMillis = 2_000L,
            expiresAtMillis = 3_000L,
            progress = LiveActivityProgress.Ratio(current = 4L, max = 10L),
            metadata = LiveActivityMetadata(sourcePackage = "com.example.download"),
            actions = setOf(LiveActivityAction.Open, LiveActivityAction.Cancel),
            payload = "payload-id"
        )

        assertFalse(activity.isExpired(nowMillis = 3_000L))
        assertTrue(activity.isExpired(nowMillis = 3_001L))
        assertFalse(activity.isTerminal)
        assertTrue(activity.copy(status = LiveActivityStatus.Completed).isTerminal)
        assertTrue(activity.copy(status = LiveActivityStatus.Cancelled).isTerminal)
        assertTrue(activity.copy(status = LiveActivityStatus.Failed).isTerminal)
    }
}
