# StandBy S3.1A — Pager + Edit Mode Shell

## Scope

This patch is StandBy-only. It modifies only `standby/**` and keeps StandBy as a consumer of the shared runtime.

## What changed

- Replaced the nested widget-board `HorizontalPager` with a lightweight symmetric horizontal swipe handler for widget pages.
- Added `StandByWidgetBoardMode` with `View` and `Edit` modes.
- Long-pressing a widget enters edit mode and selects that widget.
- Edit mode shows a circular minus badge in the top-right corner of each widget.
- Tapping the minus badge removes the widget.
- Empty pages are removed after deletion.
- If every widget is removed, the board keeps one empty fallback page so state remains valid.
- Page selection is clamped at board bounds.

## Gesture rules locked for this phase

View mode:
- horizontal swipe changes widget pages when more than one widget page exists.
- swiping from page 2 back to page 1 uses the same threshold as page 1 to page 2.

Edit mode:
- long press on a widget enters edit mode.
- tap a widget to select it.
- tap the minus badge to delete it.
- page swipe is disabled while editing to avoid gesture conflicts.

## Intentionally not implemented yet

- Dragging a widget body within the grid.
- Dragging a widget to the screen edge to move/create pages.
- Resizing by widget edges/corners.
- Widget picker/add flow.
- Persistent custom widget layout storage.
- Auto StandBy launch when charging.

## Safety

This patch does not add or modify:
- `LiveActivityManager`
- `LiveActivityStore`
- `LiveActivityRuntimeHost`
- overlay permissions
- accessibility services
- notification listeners
- foreground services
- background auto-launch behavior
