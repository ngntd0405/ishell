package com.ngntd.liveactivity.core

import com.ngntd.liveactivity.model.LiveActivity
import com.ngntd.liveactivity.model.LiveActivityId
import com.ngntd.liveactivity.model.LiveActivityPriority
import com.ngntd.liveactivity.model.LiveActivityProgress
import com.ngntd.liveactivity.model.LiveActivityStatus
import com.ngntd.liveactivity.model.LiveActivityType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LiveActivityManagerTest {
    @Test
    fun startPublishesActiveActivityAndObserveByIdTracksIt() {
        val clock = FakeLiveActivityClock(nowMillis = 1_000L)
        val manager = LiveActivityManager(clock = clock)
        val timer = activity(id = "timer:focus", type = LiveActivityType.Timer)

        manager.start(timer)

        assertEquals(listOf(timer.copy(status = LiveActivityStatus.Active, updatedAtMillis = 1_000L)), manager.observeAll().value)
        assertEquals(LiveActivityStatus.Active, manager.observeById(timer.id).value?.status)
    }

    @Test
    fun updatePauseResumeCompleteAndCancelChangeLifecycleState() {
        val clock = FakeLiveActivityClock(nowMillis = 2_000L)
        val manager = LiveActivityManager(clock = clock)
        val download = activity(id = "download:apk", type = LiveActivityType.Download)
        manager.start(download)

        clock.nowMillis = 2_500L
        manager.update(
            download.id,
            LiveActivityUpdate(
                subtitle = "50%",
                progress = LiveActivityProgress.Percent(0.5f)
            )
        )
        assertEquals("50%", manager.observeById(download.id).value?.subtitle)
        assertEquals(0.5f, manager.observeById(download.id).value?.progress?.fraction ?: -1f, 0.0001f)

        manager.pause(download.id)
        assertEquals(LiveActivityStatus.Paused, manager.observeById(download.id).value?.status)

        manager.resume(download.id)
        assertEquals(LiveActivityStatus.Active, manager.observeById(download.id).value?.status)

        manager.complete(download.id)
        assertEquals(LiveActivityStatus.Completed, manager.observeById(download.id).value?.status)

        manager.cancel(download.id)
        assertNull(manager.observeById(download.id).value)
    }

    @Test
    fun observeAllExcludesExpiredAndSortsByMvpPriorityThenExplicitPriority() {
        val clock = FakeLiveActivityClock(nowMillis = 5_000L)
        val manager = LiveActivityManager(clock = clock)
        val download = activity(
            id = "download:1",
            type = LiveActivityType.Download,
            priority = LiveActivityPriority.Critical
        )
        val charging = activity(id = "charging:1", type = LiveActivityType.Charging)
        val music = activity(id = "music:1", type = LiveActivityType.Music)
        val timer = activity(id = "timer:1", type = LiveActivityType.Timer)
        val expiredTimer = activity(
            id = "timer:old",
            type = LiveActivityType.Timer,
            expiresAtMillis = 4_999L
        )

        listOf(download, charging, music, timer, expiredTimer).forEach(manager::start)

        assertEquals(
            listOf(timer.id, music.id, charging.id, download.id),
            manager.observeAll().value.map { it.id }
        )
        assertTrue(manager.observeAll().value.none { it.id == expiredTimer.id })
    }

    private fun activity(
        id: String,
        type: LiveActivityType,
        priority: LiveActivityPriority = LiveActivityPriority.Normal,
        expiresAtMillis: Long? = null
    ): LiveActivity = LiveActivity(
        id = LiveActivityId(id),
        type = type,
        title = id,
        subtitle = "",
        status = LiveActivityStatus.Created,
        priority = priority,
        createdAtMillis = 1_000L,
        updatedAtMillis = 1_000L,
        expiresAtMillis = expiresAtMillis
    )
}
