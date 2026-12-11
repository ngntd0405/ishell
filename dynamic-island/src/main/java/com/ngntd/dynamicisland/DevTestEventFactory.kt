package com.ngntd.dynamicisland

enum class DevTestScenario(
    val label: String,
    val description: String
) {
    Media("Media", "Show a playing track"),
    Call("Call", "Show an incoming call"),
    Charging("Charging", "Show battery charging"),
    Bluetooth("Bluetooth", "Show connected headphones"),
    Wifi("WiFi", "Show connected network"),
    LiveProgress("Live Progress", "Show a progress live activity"),
    LiveTimer("Live Timer", "Show an important timer activity")
}

object DevTestEventFactory {
    fun notificationEvent(id: Long = System.currentTimeMillis()): IslandEvent = IslandEvent.OnNotificationPosted(
        appIcon = null,
        appName = NotificationDisplayPolicy.DEV_TEST_APP_NAME,
        title = "Dev Notification #$id",
        content = "Dynamic Island notification preview",
        contentIntent = null
    )

    fun eventFor(scenario: DevTestScenario): IslandEvent = when (scenario) {
        DevTestScenario.Media -> IslandEvent.OnMediaUpdate(
            song = "Dev Track",
            artist = "Dynamic Island Lab",
            isPlaying = true,
            duration = 180_000L,
            position = 42_000L
        )

        DevTestScenario.Call -> IslandEvent.OnCallIncoming(
            name = "Dev Caller",
            number = "0900000000",
            answer = null,
            decline = null
        )

        DevTestScenario.Charging -> IslandEvent.OnCharging(percent = 72, isFull = false)
        DevTestScenario.Bluetooth -> IslandEvent.OnBluetoothUpdate(name = "Dev Headphones", battery = 86)
        DevTestScenario.Wifi -> IslandEvent.OnWifiConnected(name = "Dev WiFi")
        DevTestScenario.LiveProgress -> {
            val nowMs = System.currentTimeMillis()
            IslandEvent.OnLiveActivityUpdate(
                LiveActivity(
                    id = "dev:progress",
                    type = LiveActivityType.PROGRESS,
                    appName = "Dev",
                    title = "Exporting video",
                    subtitle = "64% complete",
                    progress = LiveActivityProgress.Determinate(64, 100),
                    startedAtMs = nowMs - 20_000L,
                    updatedAtMs = nowMs,
                    actions = setOf(LiveActivityAction.DISMISS)
                )
            )
        }
        DevTestScenario.LiveTimer -> {
            val nowMs = System.currentTimeMillis()
            IslandEvent.OnLiveActivityUpdate(
                LiveActivity(
                    id = "dev:timer",
                    type = LiveActivityType.TIMER,
                    appName = "Dev",
                    title = "Focus timer",
                    subtitle = "Running",
                    progress = LiveActivityProgress.Indeterminate,
                    startedAtMs = nowMs,
                    updatedAtMs = nowMs,
                    isImportant = true,
                    actions = setOf(LiveActivityAction.DISMISS)
                )
            )
        }
    }
}
