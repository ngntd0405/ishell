package com.ngntd.standbydroid.presentation.standby.widgets

import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class StandByWidgetBoardEngineTest {
    @Test
    fun defaultDashboardBoardStartsWithOneValidPage() {
        val board = StandByWidgetLayoutDefaults.dashboardBoard()

        assertEquals(12, board.grid.columns)
        assertEquals(6, board.grid.rows)
        assertEquals(1, board.pageCount)
        assertEquals(0, board.safeCurrentPageIndex)
        assertEquals(
            listOf("clock-xl", "battery", "live-activities"),
            board.currentPage.widgets.map { it.id }
        )
        assertEquals(
            listOf(
                StandByWidgetBounds(x = 0, y = 0, widthCells = 6, heightCells = 6),
                StandByWidgetBounds(x = 6, y = 0, widthCells = 6, heightCells = 3),
                StandByWidgetBounds(x = 6, y = 3, widthCells = 6, heightCells = 3)
            ),
            board.currentPage.widgets.map { it.bounds }
        )
    }

    @Test
    fun selectAdjacentPageMovesBothDirectionsSymmetrically() {
        val board = twoPageBoard(currentPageIndex = 0)

        val next = StandByWidgetBoardEngine.selectAdjacentPage(
            board = board,
            edge = StandByWidgetPageEdge.Next
        )
        val previous = StandByWidgetBoardEngine.selectAdjacentPage(
            board = next,
            edge = StandByWidgetPageEdge.Previous
        )

        assertEquals(1, next.safeCurrentPageIndex)
        assertEquals(0, previous.safeCurrentPageIndex)
    }

    @Test
    fun selectAdjacentPageClampsAtPageBounds() {
        val firstPage = twoPageBoard(currentPageIndex = 0)
        val lastPage = twoPageBoard(currentPageIndex = 1)

        val beforeFirst = StandByWidgetBoardEngine.selectAdjacentPage(
            board = firstPage,
            edge = StandByWidgetPageEdge.Previous
        )
        val afterLast = StandByWidgetBoardEngine.selectAdjacentPage(
            board = lastPage,
            edge = StandByWidgetPageEdge.Next
        )

        assertEquals(0, beforeFirst.safeCurrentPageIndex)
        assertEquals(1, afterLast.safeCurrentPageIndex)
    }

    @Test
    fun removeWidgetDeletesEmptyPageAndClampsCurrentPage() {
        val board = twoPageBoard(currentPageIndex = 1)

        val removed = StandByWidgetBoardEngine.removeWidget(
            board = board,
            widgetId = "battery"
        )

        assertEquals(1, removed.pageCount)
        assertEquals(0, removed.safeCurrentPageIndex)
        assertEquals(listOf("clock"), removed.currentPage.widgets.map { it.id })
    }

    @Test
    fun removeLastWidgetKeepsOneFallbackPage() {
        val board = StandByWidgetBoardLayout(
            pages = listOf(
                StandByWidgetPage(
                    id = "page-1",
                    widgets = listOf(clockWidget())
                )
            )
        )

        val removed = StandByWidgetBoardEngine.removeWidget(
            board = board,
            widgetId = "clock"
        )

        assertEquals(1, removed.pageCount)
        assertEquals(0, removed.safeCurrentPageIndex)
        assertEquals(emptyList<String>(), removed.currentPage.widgets.map { it.id })
    }

    @Test
    fun moveWidgetAcrossNextEdgeCreatesPageWhenSourceKeepsWidgets() {
        val board = StandByWidgetLayoutDefaults.dashboardBoard()

        val moved = StandByWidgetBoardEngine.moveWidgetAcrossEdge(
            board = board,
            widgetId = "battery",
            edge = StandByWidgetPageEdge.Next
        )

        assertEquals(2, moved.pageCount)
        assertEquals(1, moved.safeCurrentPageIndex)
        assertEquals(listOf("clock-xl", "live-activities"), moved.pages[0].widgets.map { it.id })
        assertEquals(listOf("battery"), moved.pages[1].widgets.map { it.id })
    }

    @Test
    fun moveOnlyWidgetAcrossEdgeRemovesEmptySourcePage() {
        val board = StandByWidgetBoardLayout(
            pages = listOf(
                StandByWidgetPage(
                    id = "page-1",
                    widgets = listOf(clockWidget())
                )
            )
        )

        val moved = StandByWidgetBoardEngine.moveWidgetAcrossEdge(
            board = board,
            widgetId = "clock",
            edge = StandByWidgetPageEdge.Next
        )

        assertEquals(1, moved.pageCount)
        assertEquals(listOf("clock"), moved.currentPage.widgets.map { it.id })
    }

    @Test
    fun moveWidgetToPageRejectsCollisionAndReturnsOriginalBoard() {
        val board = StandByWidgetBoardLayout(
            pages = listOf(
                StandByWidgetPage(
                    id = "page-1",
                    widgets = listOf(clockWidget())
                ),
                StandByWidgetPage(
                    id = "page-2",
                    widgets = listOf(batteryWidget())
                )
            )
        )

        val moved = StandByWidgetBoardEngine.moveWidgetToPage(
            board = board,
            widgetId = "clock",
            targetPageIndex = 1,
            targetBounds = StandByWidgetBounds(x = 0, y = 0, widthCells = 6, heightCells = 3)
        )

        assertSame(board, moved)
    }

    @Test
    fun normalizeRemovesEmptyPagesAndClampsCurrentPage() {
        val board = StandByWidgetBoardLayout(
            pages = listOf(
                StandByWidgetPage(id = "page-1"),
                StandByWidgetPage(id = "page-2", widgets = listOf(clockWidget()))
            ),
            currentPageIndex = 9
        )

        val normalized = StandByWidgetBoardEngine.normalize(board)

        assertEquals(1, normalized.pageCount)
        assertEquals(0, normalized.safeCurrentPageIndex)
        assertEquals("page-2", normalized.currentPage.id)
    }


    @Test
    fun moveWidgetOnCurrentPageAppliesValidCellTarget() {
        val board = StandByWidgetBoardLayout(
            pages = listOf(
                StandByWidgetPage(id = "page-1", widgets = listOf(clockWidget()))
            )
        )

        val moved = StandByWidgetBoardEngine.moveWidgetOnCurrentPage(
            board = board,
            widgetId = "clock",
            targetBounds = StandByWidgetBounds(x = 6, y = 3, widthCells = 6, heightCells = 3)
        )

        assertEquals(
            StandByWidgetBounds(x = 6, y = 3, widthCells = 6, heightCells = 3),
            moved.currentPage.widgets.first().bounds
        )
    }

    @Test
    fun moveWidgetOnCurrentPageRejectsCollisionAndSnapsBack() {
        val board = StandByWidgetBoardLayout(
            pages = listOf(
                StandByWidgetPage(
                    id = "page-1",
                    widgets = listOf(clockWidget(), batteryWidget().copy(bounds = StandByWidgetBounds(6, 0, 6, 3)))
                )
            )
        )

        val moved = StandByWidgetBoardEngine.moveWidgetOnCurrentPage(
            board = board,
            widgetId = "battery",
            targetBounds = StandByWidgetBounds(x = 5, y = 0, widthCells = 6, heightCells = 3)
        )

        assertSame(board, moved)
    }

    @Test
    fun resizeWidgetOnCurrentPageAppliesValidSize() {
        val board = StandByWidgetBoardLayout(
            pages = listOf(
                StandByWidgetPage(id = "page-1", widgets = listOf(clockWidget()))
            )
        )

        val resized = StandByWidgetBoardEngine.resizeWidgetOnCurrentPage(
            board = board,
            widgetId = "clock",
            widthCells = 8,
            heightCells = 4
        )

        assertEquals(
            StandByWidgetBounds(x = 0, y = 0, widthCells = 8, heightCells = 4),
            resized.currentPage.widgets.first().bounds
        )
    }

    @Test
    fun moveWidgetToNextPageCarriesClampedTargetBounds() {
        val board = StandByWidgetLayoutDefaults.dashboardBoard()

        val moved = StandByWidgetBoardEngine.moveWidgetToPage(
            board = board,
            widgetId = "battery",
            targetPageIndex = 1,
            targetBounds = StandByWidgetBounds(x = 99, y = 99, widthCells = 6, heightCells = 3)
        )

        assertEquals(2, moved.pageCount)
        assertEquals(1, moved.safeCurrentPageIndex)
        assertEquals(
            StandByWidgetBounds(x = 6, y = 3, widthCells = 6, heightCells = 3),
            moved.currentPage.widgets.first().bounds
        )
    }

    private fun twoPageBoard(currentPageIndex: Int): StandByWidgetBoardLayout = StandByWidgetBoardLayout(
        pages = listOf(
            StandByWidgetPage(id = "page-1", widgets = listOf(clockWidget())),
            StandByWidgetPage(id = "page-2", widgets = listOf(batteryWidget()))
        ),
        currentPageIndex = currentPageIndex
    )

    private fun clockWidget(): StandByWidgetInstance = StandByWidgetInstance(
        id = "clock",
        type = StandByWidgetType.Clock,
        bounds = StandByWidgetBounds(x = 0, y = 0, widthCells = 6, heightCells = 3)
    )

    private fun batteryWidget(): StandByWidgetInstance = StandByWidgetInstance(
        id = "battery",
        type = StandByWidgetType.Battery,
        bounds = StandByWidgetBounds(x = 0, y = 0, widthCells = 6, heightCells = 3)
    )
}
