package com.ngntd.dynamicisland

import android.app.PendingIntent
import android.graphics.drawable.Drawable

data class LiveActivityNotificationData(
    val packageName: String,
    val notificationId: Int,
    val appName: String,
    val title: String,
    val text: String,
    val progress: Int,
    val progressMax: Int,
    val progressIndeterminate: Boolean,
    val isOngoing: Boolean,
    val postedAtMs: Long,
    val icon: Drawable? = null,
    val contentIntent: PendingIntent? = null
)

object LiveActivityNotificationMapper {
    fun from(data: LiveActivityNotificationData): LiveActivity? {
        if (!data.isOngoing) return null

        val progress = when {
            data.progressIndeterminate -> LiveActivityProgress.Indeterminate
            data.progressMax > 0 -> LiveActivityProgress.Determinate(
                current = data.progress.coerceIn(0, data.progressMax).toLong(),
                max = data.progressMax.toLong()
            )
            else -> null
        } ?: return null

        val cleanTitle = data.title.ifBlank { data.appName }
        val nowMs = System.currentTimeMillis()

        return LiveActivity(
            id = "notification:${data.packageName}:${data.notificationId}",
            type = LiveActivityType.PROGRESS,
            appName = data.appName,
            packageName = data.packageName,
            title = cleanTitle,
            subtitle = data.text,
            icon = data.icon,
            progress = progress,
            isActive = true,
            startedAtMs = data.postedAtMs.takeIf { it > 0L } ?: nowMs,
            updatedAtMs = nowMs,
            isImportant = false,
            actions = setOf(LiveActivityAction.OPEN, LiveActivityAction.DISMISS),
            contentIntent = data.contentIntent
        )
    }
}
