# StandBy S3 — Multi-page Widget Board Foundation

Scope: `:standby` only.

S3 adds the launcher-style page model for the internal StandBy widget board. It does not add drag UI yet. It prepares the state/engine needed for a later edit mode where dragging a widget to the left or right edge can move it to an adjacent page or create a new page.

## Implemented

- Added `StandByWidgetPage` and `StandByWidgetBoardLayout`.
- Added `StandByWidgetPageEdge` for future edge-drag behavior.
- Added `StandByWidgetBoardEngine` pure Kotlin helper.
- Added multi-page normalization:
  - pages with widgets are preserved
  - empty pages are removed
  - if every page becomes empty, one empty fallback page remains so the board state is valid
- Added move helpers:
  - `moveWidgetAcrossEdge(...)`
  - `moveWidgetToPage(...)`
- Edge behavior follows the product rule:
  - moving past the last page creates a new page
  - moving before the first page creates a new page at the front
  - empty source pages are removed after the move
- Collision behavior remains S2/S2.1 behavior A:
  - invalid/colliding placement returns the original board unchanged
  - no auto-push/reflow behavior yet
- Dashboard now renders board pages with an internal pager.
- Widget board still uses internal StandBy widgets only.

## Intentionally not implemented in S3

- No drag gesture UI.
- No resize handles.
- No widget picker.
- No persisted custom page layout.
- No external Android AppWidget hosting.
- No auto StandBy launch when charging.
- No overlay, accessibility, notification listener, foreground service, or background auto-launch behavior.

## Runtime safety

StandBy remains a consumer of shared runtime state only. S3 does not create or modify any shared runtime host, manager, store, or controller.

## Next recommended phase

S4 should implement edit-mode gestures on top of this foundation:

1. long press to enter edit mode
2. drag widgets inside the 12x6 grid
3. drag near left/right edge to call `moveWidgetAcrossEdge(...)`
4. show edge-page affordance while dragging
5. keep collision reject/snap-back behavior
