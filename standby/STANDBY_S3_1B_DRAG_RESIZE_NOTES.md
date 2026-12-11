# StandBy S3.1B — Widget Drag / Resize Gesture Foundation

Scope: `standby/**` only.

## What changed

S3.1B adds the first interactive edit gestures for the internal StandBy widget board:

- In edit mode, dragging the widget body commits a grid-cell move.
- Dragging the body beyond the left/right grid boundary moves the widget to the previous/next page.
- Dragging beyond the last page creates a new page through the existing board engine.
- Empty pages are still normalized away by the board engine.
- Selected widgets show resize handles.
- Right edge handle resizes width.
- Bottom edge handle resizes height.
- Bottom-right corner handle resizes width and height.
- Collision behavior remains mode A: invalid placement is rejected and snaps back.

## Gesture priority

The intended priority is:

1. Delete badge tap.
2. Resize handle drag.
3. Widget body drag.
4. Page swipe in view mode.

Resize gestures do not trigger page transfer. Only body dragging can move a widget across the page edge.

## Not implemented yet

- No widget picker.
- No layout persistence.
- No animated drag preview.
- No auto-reflow/collision push behavior.
- No auto StandBy launch on charging.
- No overlay, accessibility, notification listener, foreground service, or background launch.

## Runtime safety

StandBy remains a consumer of the shared runtime only. This phase does not create or modify any LiveActivity manager, store, or runtime host.
