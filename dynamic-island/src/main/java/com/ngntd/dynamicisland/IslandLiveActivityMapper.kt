package com.ngntd.dynamicisland

import com.ngntd.liveactivity.model.LiveActivity as CoreLiveActivity
import com.ngntd.liveactivity.model.LiveActivityAction as CoreLiveActivityAction
import com.ngntd.liveactivity.model.LiveActivityId as CoreLiveActivityId
import com.ngntd.liveactivity.model.LiveActivityMetadata as CoreLiveActivityMetadata
import com.ngntd.liveactivity.model.LiveActivityPriority as CoreLiveActivityPriority
import com.ngntd.liveactivity.model.LiveActivityProgress as CoreLiveActivityProgress
import com.ngntd.liveactivity.model.LiveActivityStatus as CoreLiveActivityStatus
import com.ngntd.liveactivity.model.LiveActivityType as CoreLiveActivityType
import com.ngntd.liveactivity.surface.island.IslandActivitySummary
import com.ngntd.liveactivity.surface.island.IslandCompactState
import com.ngntd.liveactivity.surface.island.IslandExpandedState
import com.ngntd.liveactivity.surface.island.IslandLiveActivityState

object IslandLiveActivityMapper {
    fun toCoreLiveActivity(activity: LiveActivity): CoreLiveActivity {
        return CoreLiveActivity(
            id = CoreLiveActivityId(activity.id),
            type = activity.type.toCoreType(),
            title = activity.title,
            subtitle = activity.subtitle.ifBlank { activity.appName },
            status = if (activity.isActive) CoreLiveActivityStatus.Active else CoreLiveActivityStatus.Paused,
            priority = if (activity.isImportant) CoreLiveActivityPriority.High else CoreLiveActivityPriority.Normal,
            createdAtMillis = activity.startedAtMs,
            updatedAtMillis = activity.updatedAtMs,
            expiresAtMillis = activity.expiresAtMs,
            progress = activity.progress.toCoreProgress(),
            metadata = CoreLiveActivityMetadata(
                sourcePackage = activity.packageName,
                sourceName = activity.appName,
                iconKey = activity.packageName ?: activity.appName.takeIf { it.isNotBlank() }
            ),
            actions = activity.actions.toCoreActions()
        )
    }

    fun toIslandState(activity: LiveActivity, isExpanded: Boolean): IslandState? {
        val coreType = activity.type.toCoreType()
        val id = CoreLiveActivityId(activity.id)
        val subtitle = activity.subtitle.ifBlank { activity.appName }
        val progressFraction = activity.progress.toIslandProgressFraction()
        val compact = IslandCompactState(
            id = id,
            type = coreType,
            title = activity.title,
            subtitle = subtitle,
            progressFraction = progressFraction,
            iconKey = activity.packageName
        )
        val expanded = IslandExpandedState(
            id = id,
            type = coreType,
            title = activity.title,
            subtitle = subtitle,
            progressFraction = progressFraction,
            primaryText = activity.title,
            secondaryText = subtitle,
            iconKey = activity.packageName
        )

        return IslandLiveActivityState(
            primaryActivity = IslandActivitySummary(
                id = id,
                type = coreType,
                status = if (activity.isActive) CoreLiveActivityStatus.Active else CoreLiveActivityStatus.Paused
            ),
            compact = compact,
            expanded = expanded,
            secondaryActivities = emptyList()
        ).toIslandState(isExpanded)
    }

    private fun LiveActivityType.toCoreType(): CoreLiveActivityType = when (this) {
        LiveActivityType.MEDIA -> CoreLiveActivityType.Music
        LiveActivityType.PROGRESS,
        LiveActivityType.GENERIC -> CoreLiveActivityType.Download
        LiveActivityType.TIMER,
        LiveActivityType.RECORDING,
        LiveActivityType.CALL -> CoreLiveActivityType.Timer
        LiveActivityType.CHARGING -> CoreLiveActivityType.Charging
    }

    private fun LiveActivityProgress?.toCoreProgress(): CoreLiveActivityProgress = when (this) {
        is LiveActivityProgress.Determinate -> CoreLiveActivityProgress.Ratio(current = current, max = max)
        LiveActivityProgress.Indeterminate -> CoreLiveActivityProgress.Indeterminate
        null -> CoreLiveActivityProgress.None
    }

    private fun LiveActivityProgress?.toIslandProgressFraction(): Float = when (this) {
        is LiveActivityProgress.Determinate -> fraction
        LiveActivityProgress.Indeterminate -> 0.42f
        null -> 0f
    }

    private fun Set<LiveActivityAction>.toCoreActions(): Set<CoreLiveActivityAction> =
        mapNotNull { action ->
            when (action) {
                LiveActivityAction.OPEN -> CoreLiveActivityAction.Open
                LiveActivityAction.DISMISS,
                LiveActivityAction.STOP -> CoreLiveActivityAction.Cancel
                LiveActivityAction.PAUSE -> CoreLiveActivityAction.Pause
                LiveActivityAction.RESUME -> CoreLiveActivityAction.Resume
                LiveActivityAction.PLAY_PAUSE,
                LiveActivityAction.SKIP_NEXT,
                LiveActivityAction.SKIP_PREVIOUS -> null
            }
        }.toSet()

    private fun IslandLiveActivityState.toIslandState(isExpanded: Boolean): IslandState? =
        if (isExpanded) {
            expanded?.let { IslandState.LiveActivityExpanded(it) }
                ?: compact?.let { IslandState.LiveActivityCompact(it) }
        } else {
            compact?.let { IslandState.LiveActivityCompact(it) }
        }
}
