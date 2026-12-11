package com.ngntd.standbydroid.presentation.standby

import com.ngntd.standbydroid.presentation.standby.widgets.StandByWidgetBoardEngine
import com.ngntd.standbydroid.presentation.standby.widgets.StandByWidgetBoardLayout
import com.ngntd.standbydroid.presentation.standby.widgets.StandByWidgetBoardMode
import com.ngntd.standbydroid.presentation.standby.widgets.StandByWidgetBounds
import com.ngntd.standbydroid.presentation.standby.widgets.StandByWidgetLayoutDefaults
import com.ngntd.standbydroid.presentation.standby.widgets.StandByWidgetPageEdge

data class StandByDashboardUiState(
    val boardLayout: StandByWidgetBoardLayout =
        StandByWidgetBoardEngine.normalize(StandByWidgetLayoutDefaults.dashboardBoard()),
    val boardMode: StandByWidgetBoardMode = StandByWidgetBoardMode.View,
    val selectedWidgetId: String? = null
)

object StandByDashboardStateReducer {
    fun onWidgetSelected(
        state: StandByDashboardUiState,
        widgetId: String
    ): StandByDashboardUiState = state.copy(selectedWidgetId = widgetId)

    fun onWidgetLongPress(
        state: StandByDashboardUiState,
        widgetId: String
    ): StandByDashboardUiState = state.copy(
        boardMode = StandByWidgetBoardMode.Edit,
        selectedWidgetId = widgetId
    )

    fun onWidgetDelete(
        state: StandByDashboardUiState,
        widgetId: String
    ): StandByDashboardUiState = state.copy(
        boardLayout = StandByWidgetBoardEngine.removeWidget(
            board = state.boardLayout,
            widgetId = widgetId
        ),
        selectedWidgetId = null
    )

    fun onWidgetMove(
        state: StandByDashboardUiState,
        widgetId: String,
        targetBounds: StandByWidgetBounds
    ): StandByDashboardUiState = state.copy(
        boardLayout = StandByWidgetBoardEngine.moveWidgetOnCurrentPage(
            board = state.boardLayout,
            widgetId = widgetId,
            targetBounds = targetBounds
        )
    )

    fun onWidgetResize(
        state: StandByDashboardUiState,
        widgetId: String,
        widthCells: Int,
        heightCells: Int
    ): StandByDashboardUiState = state.copy(
        boardLayout = StandByWidgetBoardEngine.resizeWidgetOnCurrentPage(
            board = state.boardLayout,
            widgetId = widgetId,
            widthCells = widthCells,
            heightCells = heightCells
        )
    )

    fun onWidgetMoveAcrossEdge(
        state: StandByDashboardUiState,
        widgetId: String,
        edge: StandByWidgetPageEdge,
        targetBounds: StandByWidgetBounds
    ): StandByDashboardUiState {
        val targetPageIndex = when (edge) {
            StandByWidgetPageEdge.Previous -> state.boardLayout.safeCurrentPageIndex - 1
            StandByWidgetPageEdge.Next -> state.boardLayout.safeCurrentPageIndex + 1
        }
        return state.copy(
            boardLayout = StandByWidgetBoardEngine.moveWidgetToPage(
                board = state.boardLayout,
                widgetId = widgetId,
                targetPageIndex = targetPageIndex,
                targetBounds = targetBounds
            ),
            selectedWidgetId = widgetId
        )
    }

    fun onEditDone(state: StandByDashboardUiState): StandByDashboardUiState = state.copy(
        boardMode = StandByWidgetBoardMode.View,
        selectedWidgetId = null
    )
}
