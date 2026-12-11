package com.ngntd.standbydroid.presentation.standby.widgets

/**
 * Pure grid placement helper for the S2 widget board foundation.
 *
 * The engine deliberately rejects collisions instead of auto-moving other widgets.
 * This keeps S2 deterministic and leaves drag/resize polish for a later phase.
 */
object StandByWidgetLayoutEngine {
    fun canPlace(
        layout: StandByWidgetLayout,
        widgetId: String,
        targetBounds: StandByWidgetBounds
    ): Boolean {
        val currentWidget = layout.widgets.firstOrNull { it.id == widgetId }
        val widgetType = currentWidget?.type ?: return false
        val normalizedBounds = targetBounds.constrainToTypeAndGrid(
            type = widgetType,
            grid = layout.grid
        )

        return normalizedBounds == targetBounds &&
            targetBounds.fitsInside(layout.grid) &&
            layout.widgets.none { other ->
                other.id != widgetId && other.bounds.overlaps(targetBounds)
            }
    }


    fun updateWidgetBounds(
        layout: StandByWidgetLayout,
        widgetId: String,
        targetBounds: StandByWidgetBounds
    ): StandByWidgetLayout {
        val widget = layout.widgets.firstOrNull { it.id == widgetId } ?: return layout
        val normalizedBounds = targetBounds
            .constrainToTypeAndGrid(type = widget.type, grid = layout.grid)
            .clampToGrid(layout.grid)

        return if (canPlace(layout, widgetId, normalizedBounds)) {
            layout.replaceWidget(widget.copy(bounds = normalizedBounds))
        } else {
            layout
        }
    }

    fun moveWidget(
        layout: StandByWidgetLayout,
        widgetId: String,
        x: Int,
        y: Int
    ): StandByWidgetLayout {
        val widget = layout.widgets.firstOrNull { it.id == widgetId } ?: return layout
        return updateWidgetBounds(
            layout = layout,
            widgetId = widgetId,
            targetBounds = widget.bounds.copy(x = x, y = y)
        )
    }

    fun resizeWidget(
        layout: StandByWidgetLayout,
        widgetId: String,
        widthCells: Int,
        heightCells: Int
    ): StandByWidgetLayout {
        val widget = layout.widgets.firstOrNull { it.id == widgetId } ?: return layout
        return updateWidgetBounds(
            layout = layout,
            widgetId = widgetId,
            targetBounds = widget.bounds.copy(
                widthCells = widthCells,
                heightCells = heightCells
            )
        )
    }

    fun addWidget(
        layout: StandByWidgetLayout,
        widget: StandByWidgetInstance
    ): StandByWidgetLayout {
        val normalizedBounds = widget.bounds
            .constrainToTypeAndGrid(type = widget.type, grid = layout.grid)
            .clampToGrid(layout.grid)
        val normalizedWidget = widget.copy(bounds = normalizedBounds)

        return if (canPlaceWidget(layout, normalizedWidget)) {
            layout.copy(widgets = layout.widgets + normalizedWidget)
        } else {
            layout
        }
    }

    fun removeWidget(
        layout: StandByWidgetLayout,
        widgetId: String
    ): StandByWidgetLayout = layout.copy(
        widgets = layout.widgets.filterNot { it.id == widgetId }
    )

    fun canPlaceWidget(
        layout: StandByWidgetLayout,
        widget: StandByWidgetInstance
    ): Boolean {
        val normalizedBounds = widget.bounds.constrainToTypeAndGrid(
            type = widget.type,
            grid = layout.grid
        )
        return normalizedBounds == widget.bounds &&
            widget.bounds.fitsInside(layout.grid) &&
            layout.widgets.none { other -> other.bounds.overlaps(widget.bounds) }
    }

    fun normalizeBounds(
        bounds: StandByWidgetBounds,
        type: StandByWidgetType,
        grid: StandByWidgetGrid
    ): StandByWidgetBounds = bounds
        .constrainToTypeAndGrid(type = type, grid = grid)
        .clampToGrid(grid)

    fun validate(layout: StandByWidgetLayout): Boolean = layout.widgets.all { widget ->
        widget.bounds.fitsInside(layout.grid) &&
            widget.bounds == widget.bounds.constrainToTypeAndGrid(widget.type, layout.grid) &&
            layout.widgets.none { other ->
                other.id != widget.id && other.bounds.overlaps(widget.bounds)
            }
    }

    private fun StandByWidgetLayout.replaceWidget(
        replacement: StandByWidgetInstance
    ): StandByWidgetLayout = copy(
        widgets = widgets.map { widget ->
            if (widget.id == replacement.id) replacement else widget
        }
    )

    private fun StandByWidgetBounds.constrainToTypeAndGrid(
        type: StandByWidgetType,
        grid: StandByWidgetGrid
    ): StandByWidgetBounds {
        val width = widthCells.coerceIn(
            minimumValue = type.minWidthCells,
            maximumValue = type.maxWidthCells.coerceAtMost(grid.columns)
        )
        val height = heightCells.coerceIn(
            minimumValue = type.minHeightCells,
            maximumValue = type.maxHeightCells.coerceAtMost(grid.rows)
        )
        return copy(widthCells = width, heightCells = height)
    }

    private fun StandByWidgetBounds.clampToGrid(
        grid: StandByWidgetGrid
    ): StandByWidgetBounds {
        val width = widthCells.coerceAtMost(grid.columns)
        val height = heightCells.coerceAtMost(grid.rows)
        val clampedX = x.coerceIn(0, grid.columns - width)
        val clampedY = y.coerceIn(0, grid.rows - height)
        return copy(
            x = clampedX,
            y = clampedY,
            widthCells = width,
            heightCells = height
        )
    }

    private fun StandByWidgetBounds.fitsInside(grid: StandByWidgetGrid): Boolean =
        x >= 0 && y >= 0 && right <= grid.columns && bottom <= grid.rows

    private fun StandByWidgetBounds.overlaps(other: StandByWidgetBounds): Boolean =
        x < other.right && right > other.x && y < other.bottom && bottom > other.y
}
