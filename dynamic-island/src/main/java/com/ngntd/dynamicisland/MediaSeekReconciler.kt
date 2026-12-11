package com.ngntd.dynamicisland

import kotlin.math.abs

internal data class PendingMediaSeek(
    val positionMs: Long,
    val requestedAtElapsedRealtimeMs: Long,
    val mediaIdentity: String
)

internal data class MediaSeekResolution(
    val positionMs: Long,
    val pendingSeek: PendingMediaSeek?
)

internal object MediaSeekReconciler {
    const val ConfirmationToleranceMs = 1_500L
    const val ConfirmationTimeoutMs = 2_000L

    fun begin(
        positionMs: Long,
        durationMs: Long,
        nowElapsedRealtimeMs: Long,
        mediaIdentity: String
    ): PendingMediaSeek = PendingMediaSeek(
        positionMs = clampPosition(positionMs, durationMs),
        requestedAtElapsedRealtimeMs = nowElapsedRealtimeMs,
        mediaIdentity = mediaIdentity
    )

    fun reconcile(
        incomingPositionMs: Long,
        durationMs: Long,
        nowElapsedRealtimeMs: Long,
        mediaIdentity: String,
        pendingSeek: PendingMediaSeek?
    ): MediaSeekResolution {
        val incomingPosition = clampPosition(incomingPositionMs, durationMs)
        if (pendingSeek == null || pendingSeek.mediaIdentity != mediaIdentity) {
            return MediaSeekResolution(incomingPosition, null)
        }

        val requestedPosition = clampPosition(pendingSeek.positionMs, durationMs)
        val confirmationAgeMs =
            (nowElapsedRealtimeMs - pendingSeek.requestedAtElapsedRealtimeMs).coerceAtLeast(0L)
        val isConfirmed = abs(incomingPosition - requestedPosition) <= ConfirmationToleranceMs
        val hasTimedOut = confirmationAgeMs >= ConfirmationTimeoutMs

        return if (isConfirmed || hasTimedOut) {
            MediaSeekResolution(incomingPosition, null)
        } else {
            val retainedSeek = if (pendingSeek.positionMs == requestedPosition) {
                pendingSeek
            } else {
                pendingSeek.copy(positionMs = requestedPosition)
            }
            MediaSeekResolution(
                positionMs = requestedPosition,
                pendingSeek = retainedSeek
            )
        }
    }

    private fun clampPosition(positionMs: Long, durationMs: Long): Long {
        val nonNegativePosition = positionMs.coerceAtLeast(0L)
        return if (durationMs > 0L) {
            nonNegativePosition.coerceAtMost(durationMs)
        } else {
            nonNegativePosition
        }
    }
}
