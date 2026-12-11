package com.ngntd.liveactivity.surface

import com.ngntd.liveactivity.core.FakeLiveActivityClock
import com.ngntd.liveactivity.core.LiveActivityManager
import com.ngntd.liveactivity.model.LiveActivity
import com.ngntd.liveactivity.model.LiveActivityId
import com.ngntd.liveactivity.model.LiveActivityPriority
import com.ngntd.liveactivity.model.LiveActivityProgress
import com.ngntd.liveactivity.model.LiveActivityStatus
import com.ngntd.liveactivity.model.LiveActivityType
import com.ngntd.liveactivity.renderer.LiveActivitySurface
import com.ngntd.liveactivity.surface.island.IslandActivityMapper
import com.ngntd.liveactivity.surface.island.IslandLiveActivityState
import com.ngntd.liveactivity.surface.standby.StandByActivityMapper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LiveActivitySurfaceMapperTest {
    @Test
    fun islandMapperCreatesPrimaryCompactExpandedAndOneSecondaryActivity() {
        val timer = activity("timer:1", LiveActivityType.Timer, title = "Pomodoro")
        val music = activity("music:1", LiveActivityType.Music, title = "Song")

        val state = IslandActivityMapper().map(listOf(timer, music))

        assertEquals(timer.id, state.primaryActivity?.id)
        assertEquals(timer.id, state.compact?.id)
        assertEquals("Pomodoro", state.expanded?.title)
        assertEquals(listOf(music.id), state.secondaryActivities.map { it.id })
    }

    @Test
    fun islandMapperReturnsEmptyStateForNoActivities() {
        assertEquals(IslandLiveActivityState.Empty, IslandActivityMapper().map(emptyList()))
    }

    @Test
    fun standbyMapperCreatesCardsAndDashboard() {
        val timer = activity("timer:1", LiveActivityType.Timer, title = "Timer")
        val download = activity(
            "download:1",
            LiveActivityType.Download,
            title = "Download",
            progress = LiveActivityProgress.Percent(0.75f)
        )

        val state = StandByActivityMapper().map(listOf(timer, download))

        assertEquals(2, state.cards.size)
        assertEquals(timer.id, state.focusedActivity?.id)
        assertEquals(2, state.dashboard.activeCount)
        assertEquals(0.75f, state.cards[1].progressFraction, 0.0001f)
    }

    @Test
    fun managerCanExposeSurfaceSpecificStateFlows() {
        val clock = FakeLiveActivityClock(nowMillis = 1_000L)
        val manager = LiveActivityManager(clock = clock)
        val music = activity("music:1", LiveActivityType.Music, title = "Song")

        manager.start(music)

        assertEquals(music.id, manager.observeForIsland().value.primaryActivity?.id)
        assertEquals(music.id, manager.observeForStandBy().value.focusedActivity?.id)
        assertNull(manager.observeForSurface(LiveActivitySurface.Notification).value.primaryId)
    }

    private fun activity(
        id: String,
        type: LiveActivityType,
        title: String,
        priority: LiveActivityPriority = LiveActivityPriority.Normal,
        progress: LiveActivityProgress = LiveActivityProgress.None
    ): LiveActivity = LiveActivity(
        id = LiveActivityId(id),
        type = type,
        title = title,
        subtitle = "Subtitle",
        status = LiveActivityStatus.Active,
        priority = priority,
        createdAtMillis = 1_000L,
        updatedAtMillis = 1_000L,
        progress = progress
    )
}
