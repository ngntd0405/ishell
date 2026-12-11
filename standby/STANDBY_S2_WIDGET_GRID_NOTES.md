# StandBy S2 — Widget Grid Foundation

## Scope

This phase only changes files under `standby/**`.

StandBy remains a UI consumer of the existing shared runtime. This phase does not create or modify any shared LiveActivity manager, store, host, Dynamic Island logic, overlay permission, accessibility service, notification listener, foreground service, or background auto-launch flow.

## What changed

S2 adds a native Compose widget-board foundation for the StandBy dashboard:

- A widget grid foundation, later aligned to a 12 x 6 landscape-first grid in S2.1.
- Presentation-only widget instances with cell bounds.
- A pure layout engine for clamp, move, resize, collision rejection, and validation.
- A default dashboard layout foundation, later narrowed in S2.1 to Clock, Battery, and Live Activities first.
- A Compose `StandByWidgetBoard` renderer used by the existing dashboard page.
- Unit tests for default layout validity, clamping, resizing, and collision rejection.

## What this is not

This is not an Android `AppWidgetHost` implementation. It does not host third-party launcher widgets.

This phase intentionally does not add drag handles, persisted layout editing, widget picker UI, automatic charging launch, sensors, media integration, weather/network APIs, or new shared runtime APIs.

## Follow-up phases

Suggested next phases:

1. S2.1 — Align the default landscape grid to 12 x 6.
2. S3 — Multi-page widget board with launcher-style empty-page cleanup.
3. S4 — Drag and resize edit mode with handles.
4. S5 — Persist custom layouts in StandBy-owned DataStore.
5. S6 — Activation-condition UI only.
6. S7 — Host-level auto StandBy/wake-screen research outside strict StandBy-only scope.
