# StandBy S3.1C — Gesture Stability Hotfix

Scope: `standby/**` only.

## Why this hotfix exists

S3.1B introduced drag/resize foundation, but the resize edge was still too easy to
interpret as a body drag. When the resize drag crossed the grid boundary, the body
move path could transfer the widget to another widget page. This felt like resize
was unexpectedly creating or switching pages.

The dashboard also still exposed widget-board page swipe/indicator inside the
outer StandBy pager. That made the UI feel like “pages inside page 2”, which is
not the intended interaction model for this phase.

## Changes

- Removed widget-board horizontal swipe from normal View mode.
  - The outer StandBy pager owns normal page swipes.
  - Widget page transfer is now only driven by edit-mode body drag across edges.
- Removed the widget-board page indicator from Dashboard to avoid nested page UI.
- Added a resize gesture exclusion zone for widget body drag.
  - Starting a drag near the right/bottom/corner resize zones will not trigger
    body move or page transfer.
- Enlarged invisible resize touch targets while keeping the visible handles small.
- Added resize preview state inside `StandByWidgetBoard`.
  - Resize previews snap by cells while dragging.
  - The actual board layout is committed once on drag end.
  - Cancel clears preview without mutating layout.

## Still intentionally not included

- No new app/shared-runtime integration.
- No auto StandBy launch.
- No overlay/accessibility/notification listener/foreground service.
- No new LiveActivity manager/store/runtime host.
- No broad UI rewrite.

## Expected behavior

- View-mode horizontal swipe should go to the outer StandBy pages only.
- Resize edge/corner drag should resize only, never create/switch pages.
- Body drag in edit mode can still move widgets and can transfer widgets across
  edges in a later user-driven edit gesture.
- Collision behavior remains A: invalid/colliding placement rejects/snap-backs.
