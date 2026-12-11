# StandBy S4 — Video-Style Surface Polish

Scope: `standby/**` only.

This phase shifts StandBy's default presentation closer to the provided StandBy reference video while keeping the module safe for iShell merge.

## What changed

- Top-level StandBy surfaces now model the video more closely:
  - Widgets
  - Photos
  - Clocks
  - Activity Cards when live runtime cards exist
- Widget surface keeps the 12x6 grid, but defaults to a large two-stack composition:
  - Left: Clock, 6x6
  - Right top: Battery, 6x3
  - Right bottom: Live Activity, 6x3
- Added a photo-style ambient surface shell with AMOLED/Night Red visual treatment.
- Added a clock-faces surface shell with a large digital clock and two secondary face previews.
- Added Night Red tokens for the video-inspired red StandBy look.
- Widget board cards use Night Red colors when the existing `nightModeVisual` setting is enabled.

## Gesture rule preserved

View mode remains clean. Widget drag, resize, delete, and edge page transfer are edit-mode only.

This phase does not reintroduce nested widget pagers. The outer StandBy pager remains responsible for switching top-level surfaces.

## What this does not do

- Does not clone Apple branding.
- Does not access real Photos APIs.
- Does not add a media/weather/calendar integration.
- Does not add auto charging launch.
- Does not touch app, Dynamic Island, shared-runtime, or liveactivity-core.
- Does not create a LiveActivityManager, LiveActivityStore, or runtime host.
- Does not add overlay, accessibility, notification listener, foreground service, or background auto-launch behavior.

## Follow-up

Next phase should be either:

1. S4.1 visual tuning after device recording review, or
2. S5 clock face selection / widget stack picker.
