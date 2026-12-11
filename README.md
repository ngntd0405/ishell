# iShell

An open-source Android app that brings an iOS-inspired **Dynamic Island**, **StandBy** mode and **Live Activities** to Android. Built with Kotlin and Jetpack Compose.

> iShell is an independent project and is not affiliated with Apple Inc. See [NOTICE](NOTICE).

## Modules

| Module | Description |
|---|---|
| `app` | iShell host app: runtime dashboard, permission shortcuts and debug demo tools. |
| `dynamic-island` | Accessibility-overlay Dynamic Island: service, notification listener, monitors (media, battery, Bluetooth, calls, recording, torch, clipboardâ€¦) and Compose UI. |
| `standby` | StandBy mode: clock faces, widget board, ambient photos, battery and Live Activity cards. |
| `liveactivity-core` | Live Activity models, store, manager, priority resolver and surface mappers. |
| `shared-runtime` | `LiveActivityRuntimeHost`: the single `LiveActivityManager` shared by all modules. |

`dynamic-island`, `standby` and the host app all read from `LiveActivityRuntimeHost.manager`.

## Requirements

- Android Studio (recent stable) with JDK 11+
- Android SDK 36
- Device or emulator running Android 8.0 (API 26) or higher

## Build

```bash
git clone <your-repo-url>
cd iShell
# Create local.properties with your SDK path, e.g. sdk.dir=/path/to/Android/Sdk
./gradlew :app:assembleDebug
./gradlew test
```

On Windows use `gradlew.bat`.

## Permissions

iShell needs the user to enable the following manually in Android Settings:

- **Accessibility**: `iShell Dynamic Island Service` (draws the island overlay; no `SYSTEM_ALERT_WINDOW` required).
- **Notification access**: `iShell Notification Listener` (reads notifications and media sessions).

It also declares Bluetooth, phone state, location, network state and notification permissions for the island monitors. The app does not declare the `INTERNET` permission.

## Fonts

The project uses system fonts. Apple's San Francisco and Apple Color Emoji are proprietary and are **not** included. To use a custom typeface, add it under `dynamic-island/src/main/res/font` and update `IslandFontBold`, `IslandEmojiFont` and `IslandFontFamily`.

## Documentation

Milestone notes are in [`docs/`](docs).

## Contributing

Issues and pull requests are welcome. Please run `./gradlew test` before submitting.

## License

Licensed under the [Apache License 2.0](LICENSE).
