package com.ngntd.dynamicisland

object MediaProgressClock {
    fun displayPosition(
        anchorPositionMs: Long,
        anchorElapsedRealtimeMs: Long,
        nowElapsedRealtimeMs: Long,
        isPlaying: Boolean,
        durationMs: Long
    ): Long {
        val elapsedMs = if (isPlaying) {
            (nowElapsedRealtimeMs - anchorElapsedRealtimeMs).coerceAtLeast(0L)
        } else {
            0L
        }
        val rawPosition = (anchorPositionMs + elapsedMs).coerceAtLeast(0L)
        return if (durationMs > 0L) rawPosition.coerceAtMost(durationMs) else rawPosition
    }
}
