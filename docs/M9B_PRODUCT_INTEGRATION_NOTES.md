# M9B Product Integration Notes

## Labels changed

- Main app label remains `iShell`.
- Dynamic Island module app-facing label is now `iShell Dynamic Island`.
- Accessibility service label is now `iShell Dynamic Island Service`.
- Accessibility service description now says it enables the iShell Dynamic Island accessibility overlay.
- Notification listener label is now `iShell Notification Listener`.
- StandBy module app-facing and activity labels are now `iShell StandBy`.
- iShell runtime diagnostics now name the exact Settings rows: `iShell Dynamic Island Service` and `iShell Notification Listener`.
- Overlay status remains `Not required`.

## Why this matters

M7 device validation was initially polluted by an old standalone `com.ngntd.dynamicisland` install. Generic labels such as `Dynamic Island Helper` can make Android Settings show duplicate-looking rows, which makes it easy to enable the wrong Accessibility service or notification listener.

M9B makes Settings-facing labels explicitly belong to iShell while keeping the runtime components stable.

## Stable component names

These component names must stay stable for validation and permission checks:

- Accessibility service: `com.ngntd.ishell/com.ngntd.dynamicisland.IslandService`
- Notification listener: `com.ngntd.ishell/com.ngntd.dynamicisland.IslandNotificationListener`

The implementation still uses the existing Dynamic Island accessibility overlay path. No `SYSTEM_ALERT_WINDOW` permission was added.

## Manual verification

1. Install `com.ngntd.ishell`.
2. Open Android Accessibility Settings.
3. Confirm the iShell row is labeled `iShell Dynamic Island Service`.
4. Enable only `com.ngntd.ishell/com.ngntd.dynamicisland.IslandService`.
5. Open Android Notification Access Settings.
6. Confirm the iShell row is labeled `iShell Notification Listener`.
7. Enable only `com.ngntd.ishell/com.ngntd.dynamicisland.IslandNotificationListener`.
8. Open iShell and confirm runtime status says:
   - `Overlay: Not required`
   - `Accessibility: iShell Dynamic Island Service ...`
   - `Notification access: iShell Notification Listener ...`
9. Open StandBy from iShell and confirm its entry belongs to `iShell StandBy`.

## Runtime confirmation

No LiveActivity manager, store, runtime host, controller, provider, or model was duplicated. Dynamic Island and StandBy continue to read from `LiveActivityRuntimeHost.manager`.
