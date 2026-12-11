# M10A Runtime Dashboard Polish Notes

## UI files changed

- `app/src/main/java/com/ngntd/ishell/MainActivity.kt`
- `app/src/main/java/com/ngntd/ishell/DynamicIslandHostRuntimeUiState.kt`
- `dynamic-island/src/main/java/com/ngntd/dynamicisland/MainActivity.kt`

## iShell host dashboard polish

- Reworked the host screen into clearer sections:
  - Runtime status
  - Runtime actions
  - Debug demo tools
- Runtime status now shows:
  - iShell Dynamic Island Service status
  - iShell Notification Listener status
  - Overlay status as `Not required`
  - Runtime status
  - Active live activity count
  - First live activity id
  - Dynamic Island surface state
  - StandBy card state
- Action cards now support wrapping subtitles and flexible height so labels do not clip on small screens.
- Demo seed/clear actions are visually separated from real permission/runtime actions.

## Dynamic Island settings polish

- Switch rows now use a larger, card-like touch target with wrapping labels.
- Section descriptions have more line height and spacing.
- Preset cards and control tiles can grow instead of forcing short labels into cramped fixed-height boxes.
- Color swatches can scroll horizontally on narrow screens.
- Slider labels now show label and value on separate lines for better wrapping.
- App Filter and Optimize headers/body copy have better spacing and wrapping.

## Guardrails

- `standby/**` was not modified in M10A.
- `shared-runtime/**` was not modified in M10A.
- `liveactivity-core/**` was not modified in M10A.
- No `LiveActivityManager`, store, runtime host, controller, or provider was added.
- No overlay, accessibility, notification listener, foreground service, or background auto-launch permission was added.
- Dynamic Island service lifecycle and notification listener logic were not changed.
- `IslandController.destroy()` shared-manager behavior remains covered by the M8 regression test.

## Manual QA checklist

1. Open iShell on a small phone screen.
2. Confirm runtime dashboard text wraps cleanly without cut-off labels.
3. Confirm Overlay says `Not required`.
4. Tap Open Accessibility Settings and confirm it opens Android Settings by user action.
5. Tap Open Notification Access and confirm it opens Android Settings by user action.
6. Tap Start Dynamic Island Runtime and confirm it follows the existing M7 permission/runtime path.
7. Seed `ishell-demo-timer` and confirm active count and first id update in iShell.
8. Open iShell StandBy and confirm it still reads the shared state.
9. Open Dynamic Island settings and check switch rows, slider labels, color swatches, and App Filter on small width.
10. Rotate to landscape and confirm settings remain scrollable and readable.
