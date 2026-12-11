package com.ngntd.dynamicisland

import com.ngntd.liveactivity.model.LiveActivityAction as CoreLiveActivityAction
import com.ngntd.liveactivity.model.LiveActivityPriority as CoreLiveActivityPriority
import com.ngntd.liveactivity.model.LiveActivityProgress as CoreLiveActivityProgress
import com.ngntd.liveactivity.model.LiveActivityStatus as CoreLiveActivityStatus
import com.ngntd.liveactivity.model.LiveActivityType as CoreLiveActivityType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IslandLiveActivityMapperTest {
    @Test
    fun mapsDynamicIslandMediaActivityIntoCoreMusicActivity() {
        val activity = LiveActivity(
            id = "media:active",
            type = LiveActivityType.MEDIA,
            appName = "Music",
            packageName = "example.music",
            title = "Song",
            subtitle = "Artist",
            progress = LiveActivityProgress.Determinate(current = 25L, max = 100L),
            isActive = false,
            isImportant = true,
            startedAtMs = 1_000L,
            updatedAtMs = 2_000L,
            expiresAtMs = 3_000L,
            actions = setOf(LiveActivityAction.OPEN, LiveActivityAction.DISMISS)
        )

        val core = IslandLiveActivityMapper.toCoreLiveActivity(activity)

        assertEquals("media:active", core.id.value)
        assertEquals(CoreLiveActivityType.Music, core.type)
        assertEquals(CoreLiveActivityStatus.Paused, core.status)
        assertEquals(CoreLiveActivityPriority.High, core.priority)
        assertEquals(CoreLiveActivityProgress.Ratio(current = 25L, max = 100L), core.progress)
        assertEquals("example.music", core.metadata.sourcePackage)
        assertTrue(core.actions.contains(CoreLiveActivityAction.Open))
        assertTrue(core.actions.contains(CoreLiveActivityAction.Cancel))
    }

    @Test
    fun mapsDynamicIslandTimerActivityIntoExpandedIslandSurface() {
        val activity = LiveActivity(
            id = "timer",
            type = LiveActivityType.TIMER,
            appName = "Clock",
            title = "Timer",
            subtitle = "",
            progress = LiveActivityProgress.Indeterminate,
            isActive = true,
            startedAtMs = 1_000L,
            updatedAtMs = 1_000L
        )

        val state = IslandLiveActivityMapper.toIslandState(activity, isExpanded = true)

        val expanded = state?.let { it as? IslandState.LiveActivityExpanded }
        assertEquals("timer", expanded?.activity?.id?.value)
        assertEquals(CoreLiveActivityType.Timer, expanded?.activity?.type)
        assertEquals(0.42f, expanded?.activity?.progressFraction)
        assertEquals("Clock", expanded?.activity?.subtitle)
    }
}
