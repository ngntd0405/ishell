package com.ngntd.standbydroid.presentation.standby

import com.ngntd.standbydroid.presentation.standby.widgets.StandByWidgetBoardMode
import com.ngntd.standbydroid.presentation.standby.widgets.StandByWidgetBounds
import com.ngntd.standbydroid.presentation.standby.widgets.StandByWidgetInstance
import com.ngntd.standbydroid.presentation.standby.widgets.StandByWidgetBoardLayout
import com.ngntd.standbydroid.presentation.standby.widgets.StandByWidgetLayoutDefaults
import com.ngntd.standbydroid.presentation.standby.widgets.StandByWidgetPage
import com.ngntd.standbydroid.presentation.standby.widgets.StandByWidgetPageEdge
import com.ngntd.standbydroid.presentation.standby.widgets.StandByWidgetType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class StandByDashboardStateReducerTest {
    @Test
    fun longPressSelectsWidgetAndEntersEditMode() {
        val state = StandByDashboardStateReducer.onWidgetLongPress(
            state = StandByDashboardUiState(),
            widgetId = "battery"
        )

        assertEquals(StandByWidgetBoardMode.Edit, state.boardMode)
        assertEquals("battery", state.selectedWidgetId)
    }

    @Test
    fun moveWidgetUpdatesBoardWithoutRecreatingDefaultLayout() {
        val moved = StandByDashboardStateReducer.onWidgetMove(
            state = StandByDashboardUiState(
                boardLayout = StandByWidgetBoardLayout(
                    pages = listOf(
                        StandByWidgetPage(
                            id = "page-1",
                            widgets = listOf(
                                StandByWidgetInstance(
                                    id = "battery",
                                    type = StandByWidgetType.Battery,
                                    bounds = StandByWidgetBounds(x = 6, y = 0, widthCells = 6, heightCells = 3)
                                )
                            )
                        )
                    )
                )
            ),
            widgetId = "battery",
            targetBounds = StandByWidgetBounds(x = 0, y = 0, widthCells = 6, heightCells = 3)
        )

        assertEquals(
            StandByWidgetBounds(x = 0, y = 0, widthCells = 6, heightCells = 3),
            moved.boardLayout.currentPage.widgets.first { it.id == "battery" }.bounds
        )
    }

    @Test
    fun doneClearsSelectionAndKeepsEditedBoard() {
        val edited = StandByDashboardStateReducer.onWidgetMoveAcrossEdge(
            state = StandByDashboardUiState(
                boardMode = StandByWidgetBoardMode.Edit,
                selectedWidgetId = "battery",
                boardLayout = StandByWidgetLayoutDefaults.dashboardBoard()
            ),
            widgetId = "battery",
            edge = StandByWidgetPageEdge.Next,
            targetBounds = StandByWidgetBounds(x = 0, y = 0, widthCells = 6, heightCells = 3)
        )

        val done = StandByDashboardStateReducer.onEditDone(edited)

        assertEquals(2, done.boardLayout.pageCount)
        assertEquals(StandByWidgetBoardMode.View, done.boardMode)
        assertNull(done.selectedWidgetId)
    }
}
