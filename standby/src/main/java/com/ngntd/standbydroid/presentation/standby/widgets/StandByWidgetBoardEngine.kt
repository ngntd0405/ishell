package com.ngntd.standbydroid.presentation.standby.widgets

/**
 * Pure multi-page helper for the S3 launcher-style widget board foundation.
 *
 * Pages are kept lightweight and deterministic:
 * - moving into an adjacent missing page creates that page
 * - pages with no widgets are removed
 * - if placement collides, the original board is returned unchanged
 */
object StandByWidgetBoardEngine {
    fun normalize(board: StandByWidgetBoardLayout): StandByWidgetBoardLayout {
        val nonEmptyPages = board.pages.filter { it.widgets.isNotEmpty() }
        val pages = nonEmptyPages.ifEmpty {
            listOf(StandByWidgetPage(id = StandByWidgetPageDefaults.FirstPageId))
        }
        return board.copy(
            pages = pages,
            currentPageIndex = board.currentPageIndex.coerceIn(0, pages.lastIndex)
        )
    }

    fun pageLayout(
        board: StandByWidgetBoardLayout,
        pageIndex: Int
    ): StandByWidgetLayout = StandByWidgetLayout(
        grid = board.grid,
        widgets = board.pages.getOrNull(pageIndex)?.widgets.orEmpty()
    )

    fun selectPage(
        board: StandByWidgetBoardLayout,
        pageIndex: Int
    ): StandByWidgetBoardLayout = board.copy(
        currentPageIndex = pageIndex.coerceIn(0, board.pages.lastIndex)
    )

    fun selectAdjacentPage(
        board: StandByWidgetBoardLayout,
        edge: StandByWidgetPageEdge
    ): StandByWidgetBoardLayout {
        val targetPage = when (edge) {
            StandByWidgetPageEdge.Previous -> board.safeCurrentPageIndex - 1
            StandByWidgetPageEdge.Next -> board.safeCurrentPageIndex + 1
        }
        return selectPage(board, targetPage)
    }

    fun removeWidget(
        board: StandByWidgetBoardLayout,
        widgetId: String
    ): StandByWidgetBoardLayout {
        val sourcePageIndex = board.pages.indexOfFirst { page ->
            page.widgets.any { it.id == widgetId }
        }
        if (sourcePageIndex < 0) return normalize(board)

        val pages = board.pages.mapIndexed { index, page ->
            if (index == sourcePageIndex) {
                page.copy(widgets = page.widgets.filterNot { it.id == widgetId })
            } else {
                page
            }
        }
        return normalize(
            board.copy(
                pages = pages,
                currentPageIndex = board.safeCurrentPageIndex.coerceAtMost(pages.lastIndex)
            )
        )
    }


    fun moveWidgetOnCurrentPage(
        board: StandByWidgetBoardLayout,
        widgetId: String,
        targetBounds: StandByWidgetBounds
    ): StandByWidgetBoardLayout = updateWidgetOnPage(
        board = board,
        pageIndex = board.safeCurrentPageIndex,
        widgetId = widgetId,
        targetBounds = targetBounds
    )

    fun resizeWidgetOnCurrentPage(
        board: StandByWidgetBoardLayout,
        widgetId: String,
        widthCells: Int,
        heightCells: Int
    ): StandByWidgetBoardLayout {
        val page = board.pages.getOrNull(board.safeCurrentPageIndex) ?: return normalize(board)
        val widget = page.widgets.firstOrNull { it.id == widgetId } ?: return normalize(board)
        return updateWidgetOnPage(
            board = board,
            pageIndex = board.safeCurrentPageIndex,
            widgetId = widgetId,
            targetBounds = widget.bounds.copy(
                widthCells = widthCells,
                heightCells = heightCells
            )
        )
    }

    private fun updateWidgetOnPage(
        board: StandByWidgetBoardLayout,
        pageIndex: Int,
        widgetId: String,
        targetBounds: StandByWidgetBounds
    ): StandByWidgetBoardLayout {
        val page = board.pages.getOrNull(pageIndex) ?: return normalize(board)
        val sourceLayout = StandByWidgetLayout(
            grid = board.grid,
            widgets = page.widgets
        )
        val updatedLayout = StandByWidgetLayoutEngine.updateWidgetBounds(
            layout = sourceLayout,
            widgetId = widgetId,
            targetBounds = targetBounds
        )
        if (updatedLayout == sourceLayout) return board

        val updatedPages = board.pages.mapIndexed { index, currentPage ->
            if (index == pageIndex) currentPage.copy(widgets = updatedLayout.widgets) else currentPage
        }
        return board.copy(
            pages = updatedPages,
            currentPageIndex = board.safeCurrentPageIndex.coerceIn(0, updatedPages.lastIndex)
        )
    }

    fun moveWidgetAcrossEdge(
        board: StandByWidgetBoardLayout,
        widgetId: String,
        edge: StandByWidgetPageEdge
    ): StandByWidgetBoardLayout {
        val sourcePageIndex = board.pages.indexOfFirst { page ->
            page.widgets.any { it.id == widgetId }
        }
        if (sourcePageIndex < 0) return normalize(board)

        val targetPageIndex = when (edge) {
            StandByWidgetPageEdge.Previous -> sourcePageIndex - 1
            StandByWidgetPageEdge.Next -> sourcePageIndex + 1
        }
        return moveWidgetToPage(
            board = board,
            widgetId = widgetId,
            targetPageIndex = targetPageIndex
        )
    }

    fun moveWidgetToPage(
        board: StandByWidgetBoardLayout,
        widgetId: String,
        targetPageIndex: Int,
        targetBounds: StandByWidgetBounds? = null
    ): StandByWidgetBoardLayout {
        val sourcePageIndex = board.pages.indexOfFirst { page ->
            page.widgets.any { it.id == widgetId }
        }
        if (sourcePageIndex < 0) return normalize(board)

        val sourcePage = board.pages[sourcePageIndex]
        val widget = sourcePage.widgets.first { it.id == widgetId }
        val pagesWithoutWidget = board.pages.mapIndexed { index, page ->
            if (index == sourcePageIndex) {
                page.copy(widgets = page.widgets.filterNot { it.id == widgetId })
            } else {
                page
            }
        }.toMutableList()

        val targetIndex = ensureTargetPage(
            pages = pagesWithoutWidget,
            requestedIndex = targetPageIndex
        )
        val targetPage = pagesWithoutWidget[targetIndex]
        val normalizedWidget = widget.copy(
            bounds = StandByWidgetLayoutEngine.normalizeBounds(
                bounds = targetBounds ?: widget.bounds,
                type = widget.type,
                grid = board.grid
            )
        )
        val targetLayout = StandByWidgetLayout(
            grid = board.grid,
            widgets = targetPage.widgets
        )
        val placedLayout = StandByWidgetLayoutEngine.addWidget(
            layout = targetLayout,
            widget = normalizedWidget
        )

        if (placedLayout.widgets.size == targetLayout.widgets.size) {
            return board
        }

        pagesWithoutWidget[targetIndex] = targetPage.copy(widgets = placedLayout.widgets)
        val targetPageId = pagesWithoutWidget[targetIndex].id
        val normalizedPages = pagesWithoutWidget.filter { it.widgets.isNotEmpty() }
        val finalPages = normalizedPages.ifEmpty {
            listOf(StandByWidgetPage(id = StandByWidgetPageDefaults.FirstPageId))
        }
        val finalTargetIndex = finalPages.indexOfFirst { it.id == targetPageId }
            .takeIf { it >= 0 }
            ?: finalPages.lastIndex

        return board.copy(
            pages = finalPages,
            currentPageIndex = finalTargetIndex.coerceIn(0, finalPages.lastIndex)
        )
    }

    private fun ensureTargetPage(
        pages: MutableList<StandByWidgetPage>,
        requestedIndex: Int
    ): Int {
        return when {
            requestedIndex < 0 -> {
                pages.add(0, StandByWidgetPage(id = nextPageId(pages)))
                0
            }
            requestedIndex >= pages.size -> {
                pages.add(StandByWidgetPage(id = nextPageId(pages)))
                pages.lastIndex
            }
            else -> requestedIndex
        }
    }

    private fun nextPageId(pages: List<StandByWidgetPage>): String {
        val usedIds = pages.map { it.id }.toSet()
        var candidate = pages.size + 1
        while ("page-$candidate" in usedIds) {
            candidate += 1
        }
        return "page-$candidate"
    }
}
