package com.ngntd.standbydroid.presentation.standby.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.ngntd.standbydroid.presentation.standby.StandByUiState
import com.ngntd.standbydroid.presentation.standby.widgets.StandByWidgetBoard
import com.ngntd.standbydroid.presentation.standby.widgets.StandByWidgetBoardEngine
import com.ngntd.standbydroid.presentation.standby.widgets.StandByWidgetBoardMode
import com.ngntd.standbydroid.presentation.standby.widgets.StandByWidgetBounds
import com.ngntd.standbydroid.presentation.standby.widgets.StandByWidgetPageEdge
import com.ngntd.standbydroid.presentation.theme.StandByColors
import com.ngntd.standbydroid.presentation.theme.StandBySpacing

@Composable
fun StandByDashboard(
    state: StandByUiState,
    onExit: () -> Unit,
    onOpenSettings: () -> Unit,
    onWidgetSelected: (String) -> Unit,
    onWidgetLongPress: (String) -> Unit,
    onWidgetDelete: (String) -> Unit,
    onWidgetMove: (String, StandByWidgetBounds) -> Unit,
    onWidgetResize: (String, Int, Int) -> Unit,
    onWidgetMoveAcrossEdge: (String, StandByWidgetPageEdge, StandByWidgetBounds) -> Unit,
    onEditDone: () -> Unit
) {
    val dashboard = state.dashboard
    val boardLayout = dashboard.boardLayout
    val safePageCount = boardLayout.pageCount.coerceAtLeast(1)
    val safeCurrentPage = boardLayout.safeCurrentPageIndex.coerceIn(0, safePageCount - 1)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(StandBySpacing.screenPadding)
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxSize()
                .padding(
                    top = StandBySpacing.dashboardTopSafeArea,
                    bottom = StandBySpacing.dashboardBottomSafeArea
                )
        ) {
            StandByWidgetBoard(
                state = state,
                layout = StandByWidgetBoardEngine.pageLayout(
                    board = boardLayout,
                    pageIndex = safeCurrentPage
                ),
                mode = dashboard.boardMode,
                selectedWidgetId = dashboard.selectedWidgetId,
                onWidgetSelected = onWidgetSelected,
                onWidgetLongPress = onWidgetLongPress,
                onWidgetDelete = onWidgetDelete,
                onWidgetMove = onWidgetMove,
                onWidgetResize = onWidgetResize,
                onWidgetMoveAcrossEdge = onWidgetMoveAcrossEdge,
                modifier = Modifier.fillMaxSize()
            )
        }

        Text(
            text = "Exit",
            color = StandByColors.TextMuted,
            modifier = Modifier
                .align(Alignment.TopStart)
                .clickable(onClick = onExit),
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = "Settings",
            color = StandByColors.TextMuted,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .clickable(onClick = onOpenSettings),
            fontWeight = FontWeight.SemiBold
        )

        if (dashboard.boardMode == StandByWidgetBoardMode.Edit) {
            Text(
                text = "Done",
                color = StandByColors.TextPrimary,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = StandBySpacing.widgetEditTopBarPadding)
                    .clickable(onClick = onEditDone),
                fontWeight = FontWeight.Black
            )
        }

    }
}
