package com.ngntd.dynamicisland

import android.app.PendingIntent
import android.graphics.Bitmap
import android.graphics.drawable.Drawable

enum class LiveActivityType {
    MEDIA,
    PROGRESS,
    TIMER,
    RECORDING,
    CALL,
    CHARGING,
    GENERIC
}

enum class LiveActivityAction {
    OPEN,
    DISMISS,
    PLAY_PAUSE,
    SKIP_NEXT,
    SKIP_PREVIOUS,
    PAUSE,
    RESUME,
    STOP
}

sealed class LiveActivityProgress {
    data class Determinate(val current: Long, val max: Long) : LiveActivityProgress() {
        val fraction: Float
            get() = if (max <= 0L) 0f else (current.toFloat() / max.toFloat()).coerceIn(0f, 1f)
    }

    object Indeterminate : LiveActivityProgress()
}

data class LiveActivity(
    val id: String,
    val type: LiveActivityType,
    val appName: String,
    val packageName: String? = null,
    val title: String,
    val subtitle: String = "",
    val icon: Drawable? = null,
    val artwork: Bitmap? = null,
    val progress: LiveActivityProgress? = null,
    val isActive: Boolean = true,
    val startedAtMs: Long,
    val updatedAtMs: Long,
    val expiresAtMs: Long? = null,
    val isImportant: Boolean = false,
    val actions: Set<LiveActivityAction> = emptySet(),
    val contentIntent: PendingIntent? = null
) {
    fun isExpired(nowMs: Long): Boolean = expiresAtMs?.let { nowMs > it } == true
}
