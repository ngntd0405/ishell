package com.ngntd.dynamicisland

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

class MediaSeekReconcilerTest {
    @Test
    fun `keeps optimistic position while stale callback arrives`() {
        val pending = pendingSeek(positionMs = 90_000L)

        val result = MediaSeekReconciler.reconcile(
            incomingPositionMs = 250L,
            durationMs = 180_000L,
            nowElapsedRealtimeMs = 10_500L,
            mediaIdentity = MEDIA_IDENTITY,
            pendingSeek = pending
        )

        assertEquals(90_000L, result.positionMs)
        assertSame(pending, result.pendingSeek)
    }

    @Test
    fun `accepts callback that confirms requested seek`() {
        val result = MediaSeekReconciler.reconcile(
            incomingPositionMs = 89_200L,
            durationMs = 180_000L,
            nowElapsedRealtimeMs = 10_500L,
            mediaIdentity = MEDIA_IDENTITY,
            pendingSeek = pendingSeek(positionMs = 90_000L)
        )

        assertEquals(89_200L, result.positionMs)
        assertNull(result.pendingSeek)
    }

    @Test
    fun `returns control to player after confirmation timeout`() {
        val result = MediaSeekReconciler.reconcile(
            incomingPositionMs = 12_000L,
            durationMs = 180_000L,
            nowElapsedRealtimeMs = 12_000L,
            mediaIdentity = MEDIA_IDENTITY,
            pendingSeek = pendingSeek(positionMs = 90_000L)
        )

        assertEquals(12_000L, result.positionMs)
        assertNull(result.pendingSeek)
    }

    @Test
    fun `drops pending seek when media identity changes`() {
        val result = MediaSeekReconciler.reconcile(
            incomingPositionMs = 0L,
            durationMs = 200_000L,
            nowElapsedRealtimeMs = 10_100L,
            mediaIdentity = "next song",
            pendingSeek = pendingSeek(positionMs = 90_000L)
        )

        assertEquals(0L, result.positionMs)
        assertNull(result.pendingSeek)
    }

    @Test
    fun `clamps requested and incoming positions to media bounds`() {
        val pending = MediaSeekReconciler.begin(
            positionMs = 250_000L,
            durationMs = 180_000L,
            nowElapsedRealtimeMs = 10_000L,
            mediaIdentity = MEDIA_IDENTITY
        )
        val result = MediaSeekReconciler.reconcile(
            incomingPositionMs = 200_000L,
            durationMs = 180_000L,
            nowElapsedRealtimeMs = 10_100L,
            mediaIdentity = MEDIA_IDENTITY,
            pendingSeek = pending
        )

        assertEquals(180_000L, pending.positionMs)
        assertEquals(180_000L, result.positionMs)
        assertNull(result.pendingSeek)
    }

    private fun pendingSeek(positionMs: Long): PendingMediaSeek =
        MediaSeekReconciler.begin(
            positionMs = positionMs,
            durationMs = 180_000L,
            nowElapsedRealtimeMs = 10_000L,
            mediaIdentity = MEDIA_IDENTITY
        )

    private companion object {
        const val MEDIA_IDENTITY = "song\u0000artist"
    }
}
