# StandBy S1 UI Polish Notes

## Scope

This S1 pass only changes the `:standby` module. It keeps StandBy as a UI consumer of the validated shared LiveActivity runtime from M7/M8/M9B.

## What changed

- Polished `ActivityCards` spacing, card width, card padding, status chips, type chips, progress labels, and empty-state copy.
- Kept the `LazyColumn` card list so multiple live cards do not overflow the screen.
- Preserved LiveActivityCore card order. StandBy does not sort, rank, own, or mutate live activity runtime state.
- Polished the large Clock page with safer horizontal padding, a small iShell StandBy label, clearer top/bottom actions, and single-line date/time handling.
- Polished Settings labels so the MVP boundary is clearer and text has more room next to switches.
- Added a small state test that locks ActivityCards mode availability to the presence of live cards.

## Runtime boundaries not touched

- No new `LiveActivityManager`.
- No new LiveActivity store.
- No new runtime host.
- No changes to `LiveActivityRuntimeHost.manager`.
- No changes to Dynamic Island.
- No changes to iShell host app UI.
- No overlay permission.
- No AccessibilityService.
- No NotificationListener.
- No foreground service.
- No background auto-launch.

## Expected behavior preserved

When shared live cards exist, StandBy still exposes the `ActivityCards` mode and `preferredStandByPage(...)` still opens the ActivityCards page. This preserves the M8 behavior lock.

## Verification commands

Run from the iShell root:

```powershell
.\gradlew.bat :standby:testDebugUnitTest --console=plain
.\gradlew.bat :standby:assembleDebug --console=plain
.\gradlew.bat :standby:testDebugUnitTest --tests "*StandByScreenPageSelectionTest" --console=plain
```

In this execution environment, Gradle attempted to download `gradle-9.4.1-bin.zip` and failed because outbound network access to `services.gradle.org` is unavailable. The commands above should be run in Android Studio or Claude Code with Gradle wrapper distribution access.
