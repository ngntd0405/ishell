package com.ngntd.standbydroid.presentation.standby.widgets

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class StandByWidgetLayoutEngineTest {
    @Test
    fun defaultDashboardLayoutIsValid() {
        val layout = StandByWidgetLayoutDefaults.dashboard()

        assertEquals(12, layout.grid.columns)
        assertEquals(6, layout.grid.rows)
        assertEquals(
            listOf("clock-xl", "battery", "live-activities"),
            layout.widgets.map { it.id }
        )
        assertEquals(
            listOf(
                StandByWidgetBounds(x = 0, y = 0, widthCells = 6, heightCells = 6),
                StandByWidgetBounds(x = 6, y = 0, widthCells = 6, heightCells = 3),
                StandByWidgetBounds(x = 6, y = 3, widthCells = 6, heightCells = 3)
            ),
            layout.widgets.map { it.bounds }
        )
        assertTrue(StandByWidgetLayoutEngine.validate(layout))
    }

    @Test
    fun moveWidgetClampsInsideGridWhenTargetIsOutOfBounds() {
        val layout = singleClockLayout()

        val moved = StandByWidgetLayoutEngine.moveWidget(
            layout = layout,
            widgetId = "clock",
            x = 99,
            y = 99
        )

        assertEquals(
            StandByWidgetBounds(x = 6, y = 3, widthCells = 6, heightCells = 3),
            moved.widgets.first().bounds
        )
    }

    @Test
    fun moveWidgetRejectsCollision() {
        val layout = StandByWidgetLayout(
            widgets = listOf(
                StandByWidgetInstance(
                    id = "clock",
                    type = StandByWidgetType.Clock,
                    bounds = StandByWidgetBounds(x = 0, y = 0, widthCells = 6, heightCells = 3)
                ),
                StandByWidgetInstance(
                    id = "battery",
                    type = StandByWidgetType.Battery,
                    bounds = StandByWidgetBounds(x = 6, y = 0, widthCells = 6, heightCells = 3)
                )
            )
        )

        val moved = StandByWidgetLayoutEngine.moveWidget(
            layout = layout,
            widgetId = "battery",
            x = 5,
            y = 0
        )

        assertSame(layout, moved)
    }

    @Test
    fun resizeWidgetCoercesToWidgetMinAndMax() {
        val layout = singleBatteryLayout()

        val tooSmall = StandByWidgetLayoutEngine.resizeWidget(
            layout = layout,
            widgetId = "battery",
            widthCells = 1,
            heightCells = 1
        )

        assertEquals(
            StandByWidgetBounds(x = 0, y = 0, widthCells = 3, heightCells = 2),
            tooSmall.widgets.first().bounds
        )

        val tooLarge = StandByWidgetLayoutEngine.resizeWidget(
            layout = layout,
            widgetId = "battery",
            widthCells = 12,
            heightCells = 6
        )

        assertEquals(
            StandByWidgetBounds(x = 0, y = 0, widthCells = 6, heightCells = 3),
            tooLarge.widgets.first().bounds
        )
    }

    @Test
    fun canPlaceReturnsFalseForCollision() {
        val layout = StandByWidgetLayoutDefaults.dashboard()

        assertFalse(
            StandByWidgetLayoutEngine.canPlace(
                layout = layout,
                widgetId = "battery",
                targetBounds = StandByWidgetBounds(x = 5, y = 0, widthCells = 6, heightCells = 3)
            )
        )
    }


    @Test
    fun updateWidgetBoundsAppliesMoveAndResizeTogether() {
        val layout = singleClockLayout()

        val updated = StandByWidgetLayoutEngine.updateWidgetBounds(
            layout = layout,
            widgetId = "clock",
            targetBounds = StandByWidgetBounds(x = 4, y = 2, widthCells = 8, heightCells = 4)
        )

        assertEquals(
            StandByWidgetBounds(x = 4, y = 2, widthCells = 8, heightCells = 4),
            updated.widgets.first().bounds
        )
    }

    @Test
    fun updateWidgetBoundsRejectsCollisionAndReturnsOriginalLayout() {
        val layout = StandByWidgetLayout(
            widgets = listOf(
                StandByWidgetInstance(
                    id = "clock",
                    type = StandByWidgetType.Clock,
                    bounds = StandByWidgetBounds(x = 0, y = 0, widthCells = 6, heightCells = 3)
                ),
                StandByWidgetInstance(
                    id = "battery",
                    type = StandByWidgetType.Battery,
                    bounds = StandByWidgetBounds(x = 6, y = 0, widthCells = 6, heightCells = 3)
                )
            )
        )

        val updated = StandByWidgetLayoutEngine.updateWidgetBounds(
            layout = layout,
            widgetId = "battery",
            targetBounds = StandByWidgetBounds(x = 5, y = 0, widthCells = 6, heightCells = 3)
        )

        assertSame(layout, updated)
    }

    private fun singleClockLayout(): StandByWidgetLayout = StandByWidgetLayout(
        widgets = listOf(
            StandByWidgetInstance(
                id = "clock",
                type = StandByWidgetType.Clock,
                bounds = StandByWidgetBounds(x = 0, y = 0, widthCells = 6, heightCells = 3)
            )
        )
    )

    private fun singleBatteryLayout(): StandByWidgetLayout = StandByWidgetLayout(
        widgets = listOf(
            StandByWidgetInstance(
                id = "battery",
                type = StandByWidgetType.Battery,
                bounds = StandByWidgetBounds(x = 0, y = 0, widthCells = 3, heightCells = 2)
            )
        )
    )
}
