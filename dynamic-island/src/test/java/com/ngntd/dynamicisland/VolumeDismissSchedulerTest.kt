package com.ngntd.dynamicisland

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VolumeDismissSchedulerTest {
    @Test
    fun `fires timeout for current volume generation`() = runBlocking {
        val firedGeneration = CompletableDeferred<Long>()
        val scheduler = VolumeDismissScheduler(
            scope = this,
            timeoutMs = 1L,
            isAutoHideEnabled = { true },
            onTimeout = firedGeneration::complete
        )

        val generation = scheduler.restart()

        assertEquals(generation, withTimeout(1_000L) { firedGeneration.await() })
        assertTrue(scheduler.isCurrent(generation))
    }

    @Test
    fun `restarting invalidates stale volume dismiss event`() = runBlocking {
        val scheduler = VolumeDismissScheduler(
            scope = this,
            timeoutMs = 10_000L,
            isAutoHideEnabled = { true },
            onTimeout = {}
        )

        val staleGeneration = scheduler.restart()
        val currentGeneration = scheduler.restart()

        assertFalse(scheduler.isCurrent(staleGeneration))
        assertTrue(scheduler.isCurrent(currentGeneration))
        scheduler.cancel()
    }

    @Test
    fun `cancel invalidates pending volume dismiss event`() = runBlocking {
        val scheduler = VolumeDismissScheduler(
            scope = this,
            timeoutMs = 10_000L,
            isAutoHideEnabled = { true },
            onTimeout = {}
        )
        val generation = scheduler.restart()

        scheduler.cancel()

        assertFalse(scheduler.isCurrent(generation))
    }
}
