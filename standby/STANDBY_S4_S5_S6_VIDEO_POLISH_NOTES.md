# StandBy S4 + S5 + S6 Combined Polish

Scope: `standby/**` only.

## S4 — Video-style polish completion
- Kept the outer StandBy pager as the only surface pager.
- Preserved the M8 rule that ActivityCards remains available when live cards exist.
- Polished widget-board hero layout and fixed the clock widget so large time text no longer clips as easily.
- Kept edit-mode separation: no drag/resize in normal view mode.

## S5 — Clock Faces Gallery
- Expanded the clock surface into a selectable gallery with four built-in faces:
  - Digital
  - Analog
  - World
  - Minimal
- Added right-side preview cards that swap the large hero face.
- Added Night Red-aware styling to all clock faces.

## S6 — Ambient Photo Surface
- Expanded the ambient photo surface into a selectable gallery shell with built-in albums:
  - Nature
  - Cities
  - Favorites
- Added preview cards, hero album card, and themed gradients.
- Kept it local/presentation-only: no photo permission, no media APIs, no storage access.

## Intentionally not touched
- `app/**`
- `dynamic-island/**`
- `shared-runtime/**`
- `liveactivity-core/**`
- `LiveActivityRuntimeHost.manager`
- overlay/accessibility/notification/foreground/background launch flows

## Packaging
This phase should be exported as changed-files-only under `standby/**`.
