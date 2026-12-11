# StandBy S3 Hotfix — Missing Widget Board File

## Scope

This hotfix is strictly StandBy-only and contains only files under `standby/**`.

## Fix

The S3 changed-files-only package updated `StandByDashboard.kt` to render the multi-page widget board, but the existing project where the patch was applied did not contain `StandByWidgetBoard.kt`. That caused:

```text
tandby/src/main/java/com/ngntd/standbydroid/presentation/standby/components/StandByDashboard.kt:18:60 Unresolved reference 'StandByWidgetBoard'
standby/src/main/java/com/ngntd/standbydroid/presentation/standby/components/StandByDashboard.kt:61:13 Unresolved reference 'StandByWidgetBoard'
```

This hotfix adds the missing `StandByWidgetBoard.kt` file and includes the supporting theme token files used by the board so the patch remains safe if S2 token changes were not already applied.

## Not changed

- No `app/**` changes.
- No `dynamic-island/**` changes.
- No `shared-runtime/**` changes.
- No `liveactivity-core/**` changes.
- No runtime manager, store, host, overlay, accessibility, notification listener, foreground service, or background auto-launch was added.
