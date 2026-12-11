package com.ngntd.standbydroid.presentation.standby.widgets

/**
 * S2/S3 foundation model for StandBy's built-in widget board.
 *
 * These are presentation/layout models only. They do not host Android app widgets,
 * do not own LiveActivity runtime state, and do not replace shared-runtime models.
 */
data class StandByWidgetGrid(
    val columns: Int = StandByWidgetGridDefaults.Columns,
    val rows: Int = StandByWidgetGridDefaults.Rows
) {
    init {
        require(columns > 0) { "Widget grid columns must be positive." }
        require(rows > 0) { "Widget grid rows must be positive." }
    }
}

data class StandByWidgetBounds(
    val x: Int,
    val y: Int,
    val widthCells: Int,
    val heightCells: Int
) {
    init {
        require(widthCells > 0) { "Widget width must be positive." }
        require(heightCells > 0) { "Widget height must be positive." }
    }

    val right: Int get() = x + widthCells
    val bottom: Int get() = y + heightCells
}

data class StandByWidgetInstance(
    val id: String,
    val type: StandByWidgetType,
    val bounds: StandByWidgetBounds
)

data class StandByWidgetLayout(
    val grid: StandByWidgetGrid = StandByWidgetGrid(),
    val widgets: List<StandByWidgetInstance> = emptyList()
)

data class StandByWidgetPage(
    val id: String,
    val widgets: List<StandByWidgetInstance> = emptyList()
)

data class StandByWidgetBoardLayout(
    val grid: StandByWidgetGrid = StandByWidgetGrid(),
    val pages: List<StandByWidgetPage> = listOf(StandByWidgetPage(id = StandByWidgetPageDefaults.FirstPageId)),
    val currentPageIndex: Int = 0
) {
    init {
        require(pages.isNotEmpty()) { "Widget board must keep at least one page." }
    }

    val safeCurrentPageIndex: Int = currentPageIndex.coerceIn(0, pages.lastIndex)
    val currentPage: StandByWidgetPage get() = pages[safeCurrentPageIndex]
    val pageCount: Int get() = pages.size
}

object StandByWidgetPageDefaults {
    const val FirstPageId = "page-1"
}

enum class StandByWidgetPageEdge {
    Previous,
    Next
}

enum class StandByWidgetBoardMode {
    View,
    Edit
}

enum class StandByWidgetResizeAnchor {
    Right,
    Bottom,
    BottomEnd
}

enum class StandByWidgetType(
    val minWidthCells: Int,
    val minHeightCells: Int,
    val maxWidthCells: Int,
    val maxHeightCells: Int
) {
    Clock(
        minWidthCells = 3,
        minHeightCells = 2,
        maxWidthCells = 12,
        maxHeightCells = 6
    ),
    Battery(
        minWidthCells = 3,
        minHeightCells = 2,
        maxWidthCells = 6,
        maxHeightCells = 3
    ),
    LiveActivityCards(
        minWidthCells = 4,
        minHeightCells = 2,
        maxWidthCells = 12,
        maxHeightCells = 6
    ),
    Date(
        minWidthCells = 2,
        minHeightCells = 1,
        maxWidthCells = 6,
        maxHeightCells = 3
    ),
    DeviceStatus(
        minWidthCells = 2,
        minHeightCells = 1,
        maxWidthCells = 6,
        maxHeightCells = 3
    )
}

object StandByWidgetGridDefaults {
    const val Columns = 12
    const val Rows = 6
}
