package com.ngntd.standbydroid.presentation.liveactivity

/**
 * Presentation-only state consumed by StandByDroid UI.
 *
 * This is intentionally not a LiveActivity SDK model. The future shared module
 * remains responsible for domain/source-of-truth models under
 * com.ngntd.liveactivity.
 */
data class StandByLiveActivityUiState(
    val cards: List<StandByLiveActivityCardUiState> = emptyList()
)

/**
 * UI adapter state for cards rendered on the StandBy surface.
 *
 * Keep this model disposable: it exists only to render StandByDroid UI and can
 * be mapped from :liveactivity-core when that module is wired into the app.
 */
data class StandByLiveActivityCardUiState(
    val id: String,
    val type: StandByLiveActivityCardType = StandByLiveActivityCardType.Generic,
    val title: String,
    val subtitle: String = "",
    val primaryText: String = "",
    val secondaryText: String = "",
    val progress: Float? = null,
    val iconKey: String = "",
    val status: StandByLiveActivityCardStatus = StandByLiveActivityCardStatus.Active,
    val priority: StandByLiveActivityCardPriority = StandByLiveActivityCardPriority.Normal
)

enum class StandByLiveActivityCardType {
    Timer,
    Music,
    Charging,
    Download,
    Navigation,
    Delivery,
    Workout,
    Generic
}

enum class StandByLiveActivityCardStatus {
    Created,
    Active,
    Paused,
    Completed,
    Cancelled,
    Expired,
    Failed,
    Unknown
}

enum class StandByLiveActivityCardPriority(val weight: Int) {
    Low(0),
    Normal(1),
    High(2),
    Critical(3)
}
