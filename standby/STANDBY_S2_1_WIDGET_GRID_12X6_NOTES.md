# StandBy S2.1 — Widget Grid 12x6 Alignment

## Scope

This phase only changes files under `standby/**`.

StandBy remains a UI consumer of the existing shared runtime. This phase does not create or modify any shared LiveActivity manager, store, host, Dynamic Island logic, overlay permission, accessibility service, notification listener, foreground service, or background auto-launch flow.

## What changed

S2.1 aligns the internal StandBy widget-board foundation with the product direction chosen after S2:

- The default landscape grid is now 12 columns x 6 rows.
- The default dashboard prioritizes internal StandBy widgets only:
  - Clock
  - Battery
  - Live Activities
- The default layout is landscape-first:
  - Clock: 7 x 3 cells
  - Battery: 5 x 3 cells
  - Live Activities: 12 x 3 cells
- Widget min/max sizes were adjusted for the 12 x 6 grid.
- Collision behavior remains simple and deterministic: invalid/colliding placement is rejected and the previous layout is preserved.
- Layout engine tests were updated for the 12 x 6 grid.

## What this is not

This is not a drag UI implementation yet.

This is not a multi-page launcher-style board yet.

This is not an Android `AppWidgetHost` implementation and does not host third-party widgets.

This phase intentionally does not add widget picker UI, persisted custom layouts, automatic charging launch, sensors, media integration, weather/network APIs, or new shared runtime APIs.

## Follow-up phases

Suggested next phases:

1. S3 — Multi-page widget board with launcher-style empty-page cleanup.
2. S4 — Drag and resize edit mode with snap handles.
3. S5 — Widget picker and add/remove widgets.
4. S6 — iOS StandBy visual polish for widget surfaces.
5. S7 — Host-level auto StandBy/wake-screen research outside strict StandBy-only scope.
