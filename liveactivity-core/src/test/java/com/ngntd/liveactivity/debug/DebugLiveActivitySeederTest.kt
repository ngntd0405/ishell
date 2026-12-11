package com.ngntd.liveactivity.debug

import com.ngntd.liveactivity.core.FakeLiveActivityClock
import com.ngntd.liveactivity.core.LiveActivityManager
import com.ngntd.liveactivity.model.LiveActivityType
import org.junit.Assert.assertEquals
import org.junit.Test

class DebugLiveActivitySeederTest {
    @Test
    fun seedMvpActivitiesStartsTimerMusicChargingAndDownloadActivities() {
        val manager = LiveActivityManager(clock = FakeLiveActivityClock(nowMillis = 10_000L))

        DebugLiveActivitySeeder.seedMvpActivities(manager, createdAtMillis = 9_000L)

        assertEquals(
            listOf(
                LiveActivityType.Timer,
                LiveActivityType.Music,
                LiveActivityType.Charging,
                LiveActivityType.Download
            ),
            manager.observeAll().value.map { it.type }
        )
        assertEquals(
            LiveActivityType.Timer,
            manager.observeForIsland().value.primaryActivity?.type
        )
        assertEquals(4, manager.observeForStandBy().value.cards.size)
    }
}
