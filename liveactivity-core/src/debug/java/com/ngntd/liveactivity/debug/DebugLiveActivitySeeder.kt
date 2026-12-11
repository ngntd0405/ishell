package com.ngntd.liveactivity.debug

import com.ngntd.liveactivity.core.LiveActivityManager
import com.ngntd.liveactivity.model.LiveActivity
import com.ngntd.liveactivity.model.LiveActivityAction
import com.ngntd.liveactivity.model.LiveActivityId
import com.ngntd.liveactivity.model.LiveActivityMetadata
import com.ngntd.liveactivity.model.LiveActivityPriority
import com.ngntd.liveactivity.model.LiveActivityProgress
import com.ngntd.liveactivity.model.LiveActivityStatus
import com.ngntd.liveactivity.model.LiveActivityType

object DebugLiveActivitySeeder {
    fun seedMvpActivities(
        manager: LiveActivityManager,
        createdAtMillis: Long = System.currentTimeMillis()
    ) {
        listOf(
            timer(createdAtMillis),
            music(createdAtMillis),
            charging(createdAtMillis),
            download(createdAtMillis)
        ).forEach(manager::start)
    }

    fun timer(createdAtMillis: Long = System.currentTimeMillis()): LiveActivity =
        activity(
            id = "debug:timer:focus",
            type = LiveActivityType.Timer,
            title = "Focus Timer",
            subtitle = "24 min left",
            progress = LiveActivityProgress.Percent(0.18f),
            priority = LiveActivityPriority.High,
            iconKey = "timer",
            createdAtMillis = createdAtMillis
        )

    fun music(createdAtMillis: Long = System.currentTimeMillis()): LiveActivity =
        activity(
            id = "debug:music:now-playing",
            type = LiveActivityType.Music,
            title = "Dev Track",
            subtitle = "Dynamic Island Lab",
            progress = LiveActivityProgress.Ratio(current = 42_000L, max = 180_000L),
            iconKey = "music",
            createdAtMillis = createdAtMillis
        )

    fun charging(createdAtMillis: Long = System.currentTimeMillis()): LiveActivity =
        activity(
            id = "debug:charging:battery",
            type = LiveActivityType.Charging,
            title = "Charging",
            subtitle = "72%",
            progress = LiveActivityProgress.Percent(0.72f),
            iconKey = "charging",
            createdAtMillis = createdAtMillis
        )

    fun download(createdAtMillis: Long = System.currentTimeMillis()): LiveActivity =
        activity(
            id = "debug:download:export",
            type = LiveActivityType.Download,
            title = "Exporting video",
            subtitle = "64% complete",
            progress = LiveActivityProgress.Percent(0.64f),
            iconKey = "download",
            createdAtMillis = createdAtMillis
        )

    private fun activity(
        id: String,
        type: LiveActivityType,
        title: String,
        subtitle: String,
        progress: LiveActivityProgress,
        iconKey: String,
        createdAtMillis: Long,
        priority: LiveActivityPriority = LiveActivityPriority.Normal
    ): LiveActivity =
        LiveActivity(
            id = LiveActivityId(id),
            type = type,
            title = title,
            subtitle = subtitle,
            status = LiveActivityStatus.Created,
            priority = priority,
            createdAtMillis = createdAtMillis,
            updatedAtMillis = createdAtMillis,
            progress = progress,
            metadata = LiveActivityMetadata(
                sourcePackage = "debug.liveactivity",
                sourceName = "LiveActivity Debug",
                iconKey = iconKey
            ),
            actions = setOf(LiveActivityAction.Open, LiveActivityAction.Cancel)
        )
}
