package com.ngntd.standbydroid.presentation.standby.widgets

object StandByWidgetLayoutDefaults {
    fun dashboard(): StandByWidgetLayout = StandByWidgetLayout(
        widgets = dashboardWidgets()
    )

    fun dashboardBoard(): StandByWidgetBoardLayout = StandByWidgetBoardLayout(
        pages = listOf(
            StandByWidgetPage(
                id = StandByWidgetPageDefaults.FirstPageId,
                widgets = dashboardWidgets()
            )
        ),
        currentPageIndex = 0
    )

    /**
     * Video-inspired default: a large left clock stack and two right utility stacks.
     * The grid remains 12x6 so later edit mode can still drag/resize precisely.
     */
    private fun dashboardWidgets(): List<StandByWidgetInstance> = listOf(
        StandByWidgetInstance(
            id = "clock-xl",
            type = StandByWidgetType.Clock,
            bounds = StandByWidgetBounds(x = 0, y = 0, widthCells = 6, heightCells = 6)
        ),
        StandByWidgetInstance(
            id = "battery",
            type = StandByWidgetType.Battery,
            bounds = StandByWidgetBounds(x = 6, y = 0, widthCells = 6, heightCells = 3)
        ),
        StandByWidgetInstance(
            id = "live-activities",
            type = StandByWidgetType.LiveActivityCards,
            bounds = StandByWidgetBounds(x = 6, y = 3, widthCells = 6, heightCells = 3)
        )
    )
}
