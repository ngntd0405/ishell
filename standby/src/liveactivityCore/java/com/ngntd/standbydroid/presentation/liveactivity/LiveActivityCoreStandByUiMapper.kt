package com.ngntd.standbydroid.presentation.liveactivity

import com.ngntd.liveactivity.surface.standby.StandByCardState
import com.ngntd.liveactivity.surface.standby.StandByLiveActivityState
import java.util.Locale

/**
 * Maps the shared :liveactivity-core StandBy surface contract into disposable
 * StandByDroid UI state. This class contains no activity business logic and is
 * compiled only when :liveactivity-core is available.
 */
class LiveActivityCoreStandByUiMapper {
    fun map(state: StandByLiveActivityState): StandByLiveActivityUiState {
        val cards = state.cards
            .map(::mapCard)
            .filter { card -> card.title.isNotBlank() }

        return StandByLiveActivityUiState(cards = cards)
    }

    private fun mapCard(card: StandByCardState): StandByLiveActivityCardUiState {
        val title = card.title.asUiText()
        val id = card.id.value.trim().ifBlank { stableFallbackId(card.type, title) }

        return StandByLiveActivityCardUiState(
            id = id,
            type = mapType(card.type),
            title = title,
            subtitle = card.subtitle.asUiText(),
            primaryText = card.primaryText.asUiText(),
            secondaryText = card.secondaryText.asUiText(),
            progress = mapProgress(card.progressFraction),
            iconKey = card.iconKey.asUiText(),
            status = mapStatus(card.status),
            priority = mapPriority(card.priority)
        )
    }

    /**
     * Prefer the typed enum contract from :liveactivity-core. The fallback path
     * exists only to avoid crashing if the shared contract later becomes a value
     * class/string-backed type during development.
     */
    private fun mapType(value: Any?): StandByLiveActivityCardType {
        return (value as? Enum<*>)?.let(::mapTypeEnum)
            ?: mapTypeFallback(value)
    }

    private fun mapTypeEnum(value: Enum<*>): StandByLiveActivityCardType {
        return when (value.normalizedEnumName()) {
            "timer" -> StandByLiveActivityCardType.Timer
            "music", "media" -> StandByLiveActivityCardType.Music
            "charging", "battery" -> StandByLiveActivityCardType.Charging
            "download" -> StandByLiveActivityCardType.Download
            "navigation", "map", "route" -> StandByLiveActivityCardType.Navigation
            "delivery" -> StandByLiveActivityCardType.Delivery
            "workout", "fitness" -> StandByLiveActivityCardType.Workout
            else -> StandByLiveActivityCardType.Generic
        }
    }

    /** Defensive fallback only; typed enum mapping above is the expected path. */
    private fun mapTypeFallback(value: Any?): StandByLiveActivityCardType {
        return when (value.normalizedToken()) {
            "timer" -> StandByLiveActivityCardType.Timer
            "music", "media" -> StandByLiveActivityCardType.Music
            "charging", "battery" -> StandByLiveActivityCardType.Charging
            "download" -> StandByLiveActivityCardType.Download
            "navigation", "map", "route" -> StandByLiveActivityCardType.Navigation
            "delivery" -> StandByLiveActivityCardType.Delivery
            "workout", "fitness" -> StandByLiveActivityCardType.Workout
            else -> StandByLiveActivityCardType.Generic
        }
    }

    /**
     * Prefer the typed enum contract from :liveactivity-core. The fallback path
     * exists only as defensive compatibility while the shared module evolves.
     */
    private fun mapStatus(value: Any?): StandByLiveActivityCardStatus {
        return (value as? Enum<*>)?.let(::mapStatusEnum)
            ?: mapStatusFallback(value)
    }

    private fun mapStatusEnum(value: Enum<*>): StandByLiveActivityCardStatus {
        return when (value.normalizedEnumName()) {
            "created", "new", "pending" -> StandByLiveActivityCardStatus.Created
            "active", "running", "in_progress", "inprogress" -> StandByLiveActivityCardStatus.Active
            "paused", "pause" -> StandByLiveActivityCardStatus.Paused
            "completed", "complete", "done", "finished" -> StandByLiveActivityCardStatus.Completed
            "cancelled", "canceled", "cancel" -> StandByLiveActivityCardStatus.Cancelled
            "expired", "timeout", "timed_out", "timedout" -> StandByLiveActivityCardStatus.Expired
            "failed", "error" -> StandByLiveActivityCardStatus.Failed
            else -> StandByLiveActivityCardStatus.Unknown
        }
    }

    /** Defensive fallback only; typed enum mapping above is the expected path. */
    private fun mapStatusFallback(value: Any?): StandByLiveActivityCardStatus {
        return when (value.normalizedToken()) {
            "created", "new", "pending" -> StandByLiveActivityCardStatus.Created
            "active", "running", "in_progress", "inprogress" -> StandByLiveActivityCardStatus.Active
            "paused", "pause" -> StandByLiveActivityCardStatus.Paused
            "completed", "complete", "done", "finished" -> StandByLiveActivityCardStatus.Completed
            "cancelled", "canceled", "cancel" -> StandByLiveActivityCardStatus.Cancelled
            "expired", "timeout", "timed_out", "timedout" -> StandByLiveActivityCardStatus.Expired
            "failed", "error" -> StandByLiveActivityCardStatus.Failed
            else -> StandByLiveActivityCardStatus.Unknown
        }
    }

    /**
     * Prefer the typed enum contract from :liveactivity-core. Numeric/string
     * fallback exists only as defensive compatibility for transitional builds.
     */
    private fun mapPriority(value: Any?): StandByLiveActivityCardPriority {
        return (value as? Enum<*>)?.let(::mapPriorityEnum)
            ?: mapPriorityFallback(value)
    }

    private fun mapPriorityEnum(value: Enum<*>): StandByLiveActivityCardPriority {
        return when (value.normalizedEnumName()) {
            "critical", "urgent" -> StandByLiveActivityCardPriority.Critical
            "high" -> StandByLiveActivityCardPriority.High
            "low" -> StandByLiveActivityCardPriority.Low
            "normal", "default", "medium" -> StandByLiveActivityCardPriority.Normal
            else -> StandByLiveActivityCardPriority.Normal
        }
    }

    /** Defensive fallback only; typed enum mapping above is the expected path. */
    private fun mapPriorityFallback(value: Any?): StandByLiveActivityCardPriority {
        val numericPriority = (value as? Number)?.toInt()
        if (numericPriority != null) {
            return when {
                numericPriority >= StandByLiveActivityCardPriority.Critical.weight ->
                    StandByLiveActivityCardPriority.Critical
                numericPriority == StandByLiveActivityCardPriority.High.weight ->
                    StandByLiveActivityCardPriority.High
                numericPriority <= StandByLiveActivityCardPriority.Low.weight ->
                    StandByLiveActivityCardPriority.Low
                else -> StandByLiveActivityCardPriority.Normal
            }
        }

        return when (value.normalizedToken()) {
            "critical", "urgent" -> StandByLiveActivityCardPriority.Critical
            "high" -> StandByLiveActivityCardPriority.High
            "low" -> StandByLiveActivityCardPriority.Low
            else -> StandByLiveActivityCardPriority.Normal
        }
    }

    private fun mapProgress(value: Number?): Float? {
        return value?.toFloat()?.coerceIn(0f, 1f)
    }

    private fun stableFallbackId(type: Any?, title: String): String {
        val source = "${type.asUiText()}:$title".ifBlank { "activity-card" }
        return source.lowercase(Locale.ROOT).replace(Regex("[^a-z0-9:_-]"), "-")
    }

    private fun Any?.asUiText(): String {
        if (this == null) return ""
        return when (this) {
            is CharSequence -> toString()
            is Enum<*> -> name
            else -> toString()
        }.trim()
    }

    private fun Enum<*>.normalizedEnumName(): String = name.toNormalizedToken()

    private fun Any?.normalizedToken(): String = asUiText().toNormalizedToken()

    private fun String.toNormalizedToken(): String = lowercase(Locale.ROOT)
        .replace('-', '_')
        .replace(' ', '_')
}
