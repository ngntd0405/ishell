package com.ngntd.dynamicisland

data class IslandStylePreset(
    val name: String,
    val description: String,
    val style: IslandStyle
)

object IslandStylePresets {
    fun defaults(): List<IslandStylePreset> = listOf(
        IslandStylePreset(
            name = "Compact",
            description = "Small pill, calm footprint",
            style = IslandStyle(height = 34, idleWidth = 96, mediaWidth = 190, expandedWidth = 320)
        ),
        IslandStylePreset(
            name = "Balanced",
            description = "Default daily layout",
            style = IslandStyle(height = 38, idleWidth = 120, mediaWidth = 220, expandedWidth = 380)
        ),
        IslandStylePreset(
            name = "Wide Media",
            description = "More room for music controls",
            style = IslandStyle(height = 40, idleWidth = 120, mediaWidth = 260, expandedWidth = 430)
        ),
        IslandStylePreset(
            name = "Large Controls",
            description = "Bigger tap targets and text",
            style = IslandStyle(height = 46, idleWidth = 132, mediaWidth = 250, expandedWidth = 420)
        )
    )
}
