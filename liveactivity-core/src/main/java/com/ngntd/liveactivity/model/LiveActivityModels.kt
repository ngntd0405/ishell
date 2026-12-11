package com.ngntd.liveactivity.model

@JvmInline
value class LiveActivityId(val value: String) {
    init {
        require(value.isNotBlank()) { "LiveActivityId cannot be blank." }
    }
}

enum class LiveActivityType {
    Timer,
    Music,
    Charging,
    Download
}

enum class LiveActivityStatus {
    Created,
    Active,
    Paused,
    Completed,
    Cancelled,
    Expired,
    Failed
}

enum class LiveActivityPriority(val rank: Int) {
    Low(0),
    Normal(10),
    High(20),
    Critical(30)
}

enum class LiveActivityAction {
    Open,
    Pause,
    Resume,
    Complete,
    Cancel
}

sealed class LiveActivityProgress {
    abstract val fraction: Float

    data object None : LiveActivityProgress() {
        override val fraction: Float = 0f
    }

    data object Indeterminate : LiveActivityProgress() {
        override val fraction: Float = 0f
    }

    data class Percent(private val rawFraction: Float) : LiveActivityProgress() {
        override val fraction: Float = rawFraction.coerceIn(0f, 1f)
    }

    data class Ratio(val current: Long, val max: Long) : LiveActivityProgress() {
        override val fraction: Float =
            if (max <= 0L) 0f else (current.toFloat() / max.toFloat()).coerceIn(0f, 1f)
    }
}

data class LiveActivityMetadata(
    val sourcePackage: String? = null,
    val sourceName: String? = null,
    val iconKey: String? = null,
    val artworkUri: String? = null,
    val extras: Map<String, String> = emptyMap()
)

data class LiveActivity(
    val id: LiveActivityId,
    val type: LiveActivityType,
    val title: String,
    val subtitle: String,
    val status: LiveActivityStatus,
    val priority: LiveActivityPriority,
    val createdAtMillis: Long,
    val updatedAtMillis: Long,
    val expiresAtMillis: Long? = null,
    val progress: LiveActivityProgress = LiveActivityProgress.None,
    val metadata: LiveActivityMetadata = LiveActivityMetadata(),
    val actions: Set<LiveActivityAction> = emptySet(),
    val payload: String? = null
) {
    val isTerminal: Boolean
        get() = status == LiveActivityStatus.Completed ||
            status == LiveActivityStatus.Cancelled ||
            status == LiveActivityStatus.Expired ||
            status == LiveActivityStatus.Failed

    fun isExpired(nowMillis: Long): Boolean = expiresAtMillis?.let { nowMillis > it } == true
}
