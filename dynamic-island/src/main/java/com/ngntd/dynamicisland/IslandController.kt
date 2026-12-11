package com.ngntd.dynamicisland

import android.content.Context
import android.content.SharedPreferences
import android.media.session.MediaController
import android.os.SystemClock
import android.util.Log
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.ngntd.liveactivity.model.LiveActivityId as CoreLiveActivityId
import com.ngntd.sharedruntime.liveactivity.LiveActivityRuntimeHost
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.abs
import kotlinx.coroutines.channels.BufferOverflow // Nhá»› import cÃ¡i nÃ y


data class IslandStyle(
    val bgColor: Int = Color.Black.toArgb(), val borderColor: Int = Color.DarkGray.toArgb(),
    val borderWidth: Float = 0f, val height: Int = 38,
    val idleWidth: Int = 120, val mediaWidth: Int = 220,
    val expandedWidth: Int = 380, val useSystemColor: Boolean = false, val isTranslucent: Boolean = false
)
data class IslandPosition(val x: Int = 0, val y: Int = 0)

object IslandController {
    private const val MEDIA_LIVE_ACTIVITY_ID = "media:active"

    // Trong IslandController.kt -> State Variables
    // FIX 2: Gom State
    private var activeMagSafe: IslandState.MagSafeCharging? = null

    private val _config = MutableStateFlow(IslandConfig())
    val config = _config.asStateFlow()
    private var activeLowBattery: IslandState.LowBattery? = null

    private val _position = MutableStateFlow(IslandPosition())
    val position = _position.asStateFlow()

    private val _style = MutableStateFlow(IslandStyle())
    val style = _style.asStateFlow()

    private val _state = MutableStateFlow<IslandState>(IslandState.Idle)
    val state = _state.asStateFlow()

    var currentMediaController: MediaController? = null

    // Private properties
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private val volumeDismissScheduler = VolumeDismissScheduler(
        scope = scope,
        timeoutMs = IslandAnimationTokens.VolumeHudTimeoutMs,
        isAutoHideEnabled = { config.value.autoHide },
        onTimeout = { generation -> onEvent(IslandEvent.OnVolumeDismiss(generation)) }
    )
    private var eventLoopJob: Job? = null // ThÃªm biáº¿n quáº£n lÃ½ Job nÃ y
    private var prefs: SharedPreferences? = null
    private var dismissJob: Job? = null
    private var mediaTimeoutJob: Job? = null
    private var saveJob: Job? = null
    private var volumeCoalesceJob: Job? = null
    private var mediaCoalesceJob: Job? = null
    private var mediaSeekTimeoutJob: Job? = null
    private var displayUpdateJob: Job? = null
    private val pendingPrefsLock = Any()
    private val pendingPrefsBlocks = mutableListOf<SharedPreferences.Editor.() -> Unit>()

    // FIX 1: Event Queue (Actor Pattern) chá»‘ng Spam / Race condition
    private val eventChannel = Channel<IslandEvent>(
        capacity = 64, // Giá»›i háº¡n hÃ ng Ä‘á»£i 64 sá»± kiá»‡n lÃ  quÃ¡ Ä‘á»§
        onBufferOverflow = BufferOverflow.DROP_OLDEST // Äáº§y thÃ¬ vá»©t cÃ¡i cÅ© nháº¥t Ä‘i
    )
    // FIX 8: State flag thay vÃ¬ hack timing (Fix Zalo)
    private var callEndJob: Job? = null

    // State Variables
    private var activeCall: IslandState.IncomingCall? = null
    private var activeOngoingCall: IslandState.OngoingCall? = null
    private var activeCharging: IslandState.Charging? = null
    private var activeStatus: IslandState.SystemStatus? = null
    private var activeBluetooth: IslandState.Bluetooth? = null
    private var activeNotification: IslandState.Notification? = null
    private var activeVolume: IslandState.VolumeChange? = null
    private val liveActivityStore = LiveActivityStore()
    private val coreLiveActivityManager = LiveActivityRuntimeHost.manager
    private var lastKnownVolumeMax = 15
    private var lastVolumeDispatchAtMs = 0L
    private var pendingCoalescedVolume: IslandEvent.OnVolumeChanged? = null
    private var cachedMedia: IslandState.Media? = null
    private var lastMediaProgressDispatchAtMs = 0L
    private var lastMediaIdentityKey: String? = null
    private var pendingCoalescedMedia: IslandEvent.OnMediaUpdate? = null
    private var lastMediaBridgePublishedAtMs = 0L
    private var lastMediaBridgeIdentityKey: String? = null
    private var mediaDurationMs = 0L
    private var mediaPositionMs = 0L
    private var currentMediaSeekIdentity: String? = null
    private var pendingMediaSeek: PendingMediaSeek? = null
    private var isUserExpanded = false
    private var magSafeJob: Job? = null

    private var activeWifi: IslandState.Wifi? = null // THÃŠM DÃ’NG NÃ€Y Äá»‚ Háº¾T Lá»–I Äá»Ž
    private var isTorchActive: Boolean = false // Biáº¿n lÆ°u tráº¡ng thÃ¡i Ä‘Ã¨n

    private var currentTorchLevel = 1
    private var maxTorchLevel = 1
    private var activeTorchLabel: String = "Flashlight"

    private var activeClipboard: IslandState.Clipboard? = null

    private var ignoreVolumeEventsUntil = 0L // Biáº¿n má»›i Ä‘á»ƒ cháº·n HUD áº£o
    val isServiceRunning = MutableStateFlow(false)


    // FIX 6: SharedPreferences Batch Write (Tá»‘i Æ°u IO)
    private fun savePrefsBatch(block: SharedPreferences.Editor.() -> Unit) {
        synchronized(pendingPrefsLock) {
            pendingPrefsBlocks.add(block)
        }
        saveJob?.cancel()
        saveJob = scope.launch(Dispatchers.IO) {
            delay(500)
            val blocks = synchronized(pendingPrefsLock) {
                pendingPrefsBlocks.toList().also { pendingPrefsBlocks.clear() }
            }
            prefs?.edit()?.apply {
                blocks.forEach { it() }
            }?.apply()
        }
    }
    fun start(context: Context) {
        // 1. Khá»Ÿi táº¡o SharedPreferences (náº¿u chÆ°a cÃ³)
        init(context)

        // 2. Náº¿u "nÃ£o" Ä‘ang cháº¡y thÃ¬ khÃ´ng lÃ m gÃ¬ cáº£
        if (eventLoopJob?.isActive == true) return

        // 3. Khá»Ÿi Ä‘á»™ng láº¡i "nÃ£o" láº¯ng nghe sá»± kiá»‡n
        eventLoopJob = scope.launch {
            // DÃ¹ng vÃ²ng láº·p Ä‘á»ƒ Ä‘á»c sá»± kiá»‡n tá»« Channel
            for (event in eventChannel) {
                handleEventInternal(event)
                if (IslandDisplayImpactPolicy.forEvent(event) == DisplayImpact.StateChanged) {
                    updateDisplayState()
                }
            }
        }
        Log.d("DI_DEBUG", "Island Controller started!")
    }
    fun init(context: Context) {
        if (prefs != null) return
        prefs = context.getSharedPreferences("island_prefs", Context.MODE_PRIVATE)
        prefs?.let { p ->
            // 1. Náº¡p tá»a Ä‘á»™ ngay láº­p tá»©c
            _position.value = IslandPosition(
                p.getInt("x", 0),
                p.getInt("y", 0)
            )

            _style.value = IslandStyle(
                bgColor = p.getInt("di_color", Color.Black.toArgb()),
                borderColor = p.getInt("border_color", Color.DarkGray.toArgb()),
                borderWidth = p.getFloat("border_width", 0f),
                height = p.getInt("height", 38),
                idleWidth = p.getInt("idleW", 120),
                mediaWidth = p.getInt("mediaW", 220),
                expandedWidth = p.getInt("expW", 380),
                useSystemColor = p.getBoolean("use_system_color", false),
                isTranslucent = p.getBoolean("translucent", false)
            )

            val userPreferences = IslandPreferenceStore.read(SharedPreferencesReader(p))
            _config.update { IslandPreferenceStore.applyToConfig(it, userPreferences) }
        }
        Log.d("DI_DEBUG", "Dá»¯ liá»‡u Ä‘Ã£ Ä‘Æ°á»£c náº¡p tá»« bá»™ nhá»›: Y = ${_position.value.y}")
    }

    private fun currentUserPreferences(): IslandUserPreferences {
        val current = _config.value
        return IslandUserPreferences(
            targetFps = current.targetFps,
            isDarkMode = current.isDarkMode,
            showMagSafe = current.showMagSafe,
            showBluetooth = current.showBluetooth,
            showNotifications = current.showNotifications,
            showCalls = current.showCalls,
            showCharging = current.showCharging,
            showWiFi = current.showWiFi,
            filterApps = current.filterApps,
            allowedApps = current.allowedApps,
            showRecording = current.showRecording,
            showLowBattery = current.showLowBattery,
            showSoundMode = current.showSoundMode,
            showFlashlight = current.showFlashlight,
            autoHide = current.autoHide,
            enableDualIsland = current.enableDualIsland,
            enableAdvancedDualCombos = current.enableAdvancedDualCombos,
            enableLiveActivities = current.enableLiveActivities,
            enableMediaLiveActivities = current.enableMediaLiveActivities,
            enableProgressLiveActivities = current.enableProgressLiveActivities,
            enableTimerRecordingLiveActivities = current.enableTimerRecordingLiveActivities,
            alwaysShowPill = current.alwaysShowPill,
            showPerformanceOverlay = current.showPerformanceOverlay
        )
    }

    private fun updateUserPreferences(updater: (IslandUserPreferences) -> IslandUserPreferences) {
        val next = updater(currentUserPreferences())
        _config.update { IslandPreferenceStore.applyToConfig(it, next) }
        savePrefsBatch {
            IslandPreferenceStore.write(SharedPreferencesWriter(this), next)
        }
        updateDisplayState()
    }

    fun setMagSafeEnabled(enabled: Boolean) {
        updateUserPreferences { it.copy(showMagSafe = enabled) }
    }
    fun setAutoHideEnabled(enabled: Boolean) {
        updateUserPreferences { it.copy(autoHide = enabled) }
        if (enabled && activeVolume != null) {
            volumeDismissScheduler.restart()
        } else if (!enabled) {
            volumeDismissScheduler.cancel()
        }
    }

    fun setAlwaysShowPill(enabled: Boolean) {
        updateUserPreferences { it.copy(alwaysShowPill = enabled) }

        // Máº¹o Ã©p há»‡ thá»‘ng váº½ láº¡i cá»­a sá»• ngay láº­p tá»©c
        scope.launch {
            val old = _state.value
            _state.value = IslandState.Expanded
            delay(50)
            _state.value = old
        }
    }

    fun setDualIslandEnabled(enabled: Boolean) {
        updateUserPreferences { preferences ->
            preferences.copy(
                enableDualIsland = enabled,
                enableAdvancedDualCombos = if (enabled) {
                    preferences.enableAdvancedDualCombos
                } else {
                    false
                }
            )
        }
    }

    fun setAdvancedDualCombosEnabled(enabled: Boolean) {
        updateUserPreferences { preferences ->
            preferences.copy(
                enableDualIsland = if (enabled) true else preferences.enableDualIsland,
                enableAdvancedDualCombos = enabled
            )
        }
    }

    fun setLiveActivitiesEnabled(enabled: Boolean) {
        updateUserPreferences { it.copy(enableLiveActivities = enabled) }
    }

    fun setMediaLiveActivitiesEnabled(enabled: Boolean) {
        updateUserPreferences { it.copy(enableMediaLiveActivities = enabled) }
    }

    fun setProgressLiveActivitiesEnabled(enabled: Boolean) {
        updateUserPreferences { it.copy(enableProgressLiveActivities = enabled) }
    }

    fun setTimerRecordingLiveActivitiesEnabled(enabled: Boolean) {
        updateUserPreferences { it.copy(enableTimerRecordingLiveActivities = enabled) }
    }

    fun setAppFilterEnabled(enabled: Boolean) {
        updateUserPreferences { it.copy(filterApps = enabled) }
    }

    fun toggleAppPermission(packageName: String, isAllowed: Boolean) {
        val current = _config.value.allowedApps.toMutableSet()
        if (isAllowed) current.add(packageName) else current.remove(packageName)

        updateUserPreferences { it.copy(allowedApps = current) }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        updateUserPreferences { it.copy(showNotifications = enabled) }
    }

    fun setCallsEnabled(enabled: Boolean) {
        updateUserPreferences { it.copy(showCalls = enabled) }
    }

    fun setChargingEnabled(enabled: Boolean) {
        updateUserPreferences { it.copy(showCharging = enabled) }
    }

    fun setWiFiEnabled(enabled: Boolean) {
        updateUserPreferences { it.copy(showWiFi = enabled) }
    }

    fun setBluetoothEnabled(enabled: Boolean) {
        updateUserPreferences { it.copy(showBluetooth = enabled) }
    }

    fun setRecordingEnabled(enabled: Boolean) {
        updateUserPreferences { it.copy(showRecording = enabled) }
    }

    fun setLowBatteryEnabled(enabled: Boolean) {
        updateUserPreferences { it.copy(showLowBattery = enabled) }
    }

    fun setSoundModeEnabled(enabled: Boolean) {
        updateUserPreferences { it.copy(showSoundMode = enabled) }
    }

    fun setFlashlightEnabled(enabled: Boolean) {
        updateUserPreferences { it.copy(showFlashlight = enabled) }
    }

    fun setDarkModeEnabled(enabled: Boolean) {
        updateUserPreferences { it.copy(isDarkMode = enabled) }
    }

    fun setTargetFps(fps: Int) {
        updateUserPreferences { it.copy(targetFps = fps.coerceIn(30, 60)) }
    }

    fun setPerformanceOverlayEnabled(enabled: Boolean) {
        updateUserPreferences { it.copy(showPerformanceOverlay = enabled) }
    }


    // Expose Helper Ä‘á»ƒ update config tá»« bÃªn ngoÃ i dá»… dÃ ng
    fun updateConfig(updater: (IslandConfig) -> IslandConfig) {
        _config.update(updater)
        updateDisplayState()
    }

    fun stopTimer() { dismissJob?.cancel() }

    fun updatePosition(x: Int, y: Int) {
        _position.value = IslandPosition(x, y)
        savePrefsBatch { putInt("x", x); putInt("y", y) }
    }

    fun updateStyle(newStyle: IslandStyle) {
        _style.value = newStyle
        savePrefsBatch {
            putInt("height", newStyle.height); putInt("idleW", newStyle.idleWidth)
            putInt("mediaW", newStyle.mediaWidth); putInt("expW", newStyle.expandedWidth)
            putInt("di_color", newStyle.bgColor); putInt("border_color", newStyle.borderColor)
            putFloat("border_width", newStyle.borderWidth)
            putBoolean("use_system_color", newStyle.useSystemColor)
            putBoolean("translucent", newStyle.isTranslucent)
        }
    }
    fun onEvent(event: IslandEvent) {
        when (event) {
            is IslandEvent.OnVolumeChanged -> {
                onVolumeEvent(event)
                return
            }
            is IslandEvent.OnMediaUpdate -> {
                onMediaEvent(event)
                return
            }
            else -> Unit
        }
        val result = eventChannel.trySend(event)
        // Cá»© Log tháº³ng ra luÃ´n, khá»i cáº§n check Ä‘iá»u kiá»‡n rÆ°á»m rÃ 
        if (result.isFailure) {
            Log.w("DI_DEBUG", "Event bá»‹ rá»›t do spam quÃ¡ nhanh: $event")
        }
    }

    private fun enqueueCoalescedEvent(event: IslandEvent) {
        val result = eventChannel.trySend(event)
        if (result.isFailure) {
            Log.w("DI_DEBUG", "Coalesced event dropped because the island queue is full: $event")
        }
    }

    private fun onVolumeEvent(event: IslandEvent.OnVolumeChanged) {
        val nowMs = System.currentTimeMillis()
        if (IslandEventCoalescer.shouldDispatchVolume(lastVolumeDispatchAtMs, nowMs)) {
            lastVolumeDispatchAtMs = nowMs
            pendingCoalescedVolume = null
            volumeCoalesceJob?.cancel()
            enqueueCoalescedEvent(event)
            return
        }

        pendingCoalescedVolume = event
        volumeCoalesceJob?.cancel()
        volumeCoalesceJob = scope.launch {
            val delayMs = IslandAnimationTokens.VolumeCoalesceWindowMs
                .minus(System.currentTimeMillis() - lastVolumeDispatchAtMs)
                .coerceAtLeast(1L)
            delay(delayMs)
            pendingCoalescedVolume?.let { latest ->
                pendingCoalescedVolume = null
                lastVolumeDispatchAtMs = System.currentTimeMillis()
                enqueueCoalescedEvent(latest)
            }
        }
    }

    private fun onMediaEvent(event: IslandEvent.OnMediaUpdate) {
        val nowMs = System.currentTimeMillis()
        val identityKey = event.mediaIdentityKey()
        val changedIdentity = identityKey != lastMediaIdentityKey
        if (IslandEventCoalescer.shouldDispatchMediaProgress(lastMediaProgressDispatchAtMs, nowMs, changedIdentity)) {
            lastMediaProgressDispatchAtMs = nowMs
            lastMediaIdentityKey = identityKey
            pendingCoalescedMedia = null
            mediaCoalesceJob?.cancel()
            enqueueCoalescedEvent(event)
            return
        }

        pendingCoalescedMedia = event
        mediaCoalesceJob?.cancel()
        mediaCoalesceJob = scope.launch {
            val delayMs = IslandAnimationTokens.MediaProgressTickMs
                .minus(System.currentTimeMillis() - lastMediaProgressDispatchAtMs)
                .coerceAtLeast(1L)
            delay(delayMs)
            pendingCoalescedMedia?.let { latest ->
                pendingCoalescedMedia = null
                lastMediaProgressDispatchAtMs = System.currentTimeMillis()
                lastMediaIdentityKey = latest.mediaIdentityKey()
                enqueueCoalescedEvent(latest)
            }
        }
    }

    private fun IslandEvent.OnMediaUpdate.mediaIdentityKey(): String =
        listOf(
            song,
            artist,
            isPlaying.toString(),
            duration.toString(),
            artwork?.generationId?.toString().orEmpty()
        ).joinToString(separator = "\u0000")

    private fun handleEventInternal(event: IslandEvent) {
        if (event is IslandEvent.OnVolumeSet) {
            val max = (activeVolume?.max ?: lastKnownVolumeMax).coerceAtLeast(1)
            val level = event.level.coerceIn(0, max)
            activeVolume = IslandState.VolumeChange(level, max)
            IslandService.instance?.setVolume(level)
            volumeDismissScheduler.restart()
            return
        }
        when (event) {
            is IslandEvent.OnClipboardChanged -> {
                activeClipboard = IslandState.Clipboard(event.text, event.type)
                startTimer(5000) // Hiá»‡n trong 5 giÃ¢y
                updateDisplayState()
            }
            is IslandEvent.OnBluetoothUpdate -> {
                if (config.value.showBluetooth) {
                    activeBluetooth = IslandState.Bluetooth(event.name, event.battery)
                    startTimer(4000)
                    updateDisplayState()
                }
            }
            is IslandEvent.OnLiveActivityUpdate -> {
                liveActivityStore.upsert(event.activity)
                upsertCoreLiveActivity(event.activity)
                if (event.activity.type == LiveActivityType.MEDIA) {
                    mediaTimeoutJob?.cancel()
                }
            }
            is IslandEvent.OnLiveActivityEnded -> {
                liveActivityStore.remove(event.id)
                cancelCoreLiveActivity(event.id)
            }
            is IslandEvent.OnLiveActivityAction -> {
                handleLiveActivityAction(event)
            }
            is IslandEvent.OnTorchChanged -> {
                isTorchActive = event.enabled
                activeTorchLabel = event.cameraId // LÃºc nÃ y cameraId chÃ­nh lÃ  cÃ¡i "Back Flash" hoáº·c "Front Flash" mÃ¬nh gá»­i qua
                maxTorchLevel = event.maxLevel // BÃ¢y giá» sáº½ háº¿t lá»—i Unresolved
                if (isTorchActive) currentTorchLevel = maxTorchLevel // Máº·c Ä‘á»‹nh báº­t lÃ  max
                updateDisplayState()
            }
            is IslandEvent.OnTorchLevelChanged -> {
                currentTorchLevel = event.level
                IslandService.instance?.setTorchLevel(currentTorchLevel)
                updateDisplayState()
            }
            is IslandEvent.ToggleTorch -> {
                // Gá»­i lá»‡nh xuá»‘ng Service Ä‘á»ƒ táº¯t Ä‘Ã¨n pin tháº­t
                IslandService.instance?.setTorch(false)
            }
            is IslandEvent.OnWifiConnected -> if (config.value.showWiFi) {
                activeWifi = IslandState.Wifi(event.name)
                startTimer(4000) // Hiá»‡n 4 giÃ¢y
                updateDisplayState()
            }
            is IslandEvent.OnLowBattery -> {
                activeLowBattery = IslandState.LowBattery(event.percent)
                startTimer(5000) // Hiá»‡n cáº£nh bÃ¡o trong 5 giÃ¢y
            }

            is IslandEvent.OnBluetoothConnected -> if (config.value.showBluetooth) {
                activeBluetooth = IslandState.Bluetooth(event.name); startTimer(3500)
            }
            is IslandEvent.OnVolumeChanged -> {
                // FIX Tá»I THÆ¯á»¢NG: Cáº¥m tuyá»‡t Ä‘á»‘i hiá»‡n HUD Volume khi Ä‘ang Ä‘á»• chuÃ´ng hoáº·c Ä‘ang Ä‘Ã m thoáº¡i!
                if (activeCall != null || activeOngoingCall != null) {
                    return // KhÃ´ng lÃ m gÃ¬ cáº£, báº£o vá»‡ giao diá»‡n cuá»™c gá»i
                }

                // FIX HUD áº¢O: Náº¿u Ä‘ang trong "thá»i gian miá»…n nhiá»…m", bá» qua event nÃ y
                if (System.currentTimeMillis() < ignoreVolumeEventsUntil) return
                lastKnownVolumeMax = event.max.coerceAtLeast(1)
                activeVolume = IslandState.VolumeChange(
                    level = event.level.coerceIn(0, lastKnownVolumeMax),
                    max = lastKnownVolumeMax
                )
                volumeDismissScheduler.restart()
            }

            is IslandEvent.OnCallIncoming -> {
                callEndJob?.cancel() // Há»§y bá» lá»‡nh káº¿t thÃºc náº¿u Ä‘ang cÃ³
                if (config.value.showCalls && activeOngoingCall == null) {
                    activeCall = IslandState.IncomingCall(
                        name = event.name,
                        number = event.number,
                        answerAction = event.answer,
                        declineAction = event.decline,
                        contentIntent = event.contentIntent
                    )
                }
            }

            is IslandEvent.OnAnswerCall -> {
                callEndJob?.cancel()
                IslandService.instance?.answerCallPowerfully()
                try { activeCall?.answerAction?.send() } catch (_: Exception) {}
                activeCall = null
                activeOngoingCall = IslandState.OngoingCall(System.currentTimeMillis())
            }
            is IslandEvent.OnCallEnded -> {
                // FIX Tá»I THÆ¯á»¢NG: Ká»¹ thuáº­t Debounce 400ms chá»‘ng "káº¿t thÃºc áº£o" cá»§a Zalo
                callEndJob?.cancel()
                callEndJob = scope.launch {
                    delay(1500) // Äá»£i 400ms xem app cÃ³ gá»­i thÃ´ng bÃ¡o Äang gá»i tá»›i khÃ´ng
                    activeCall = null
                    activeOngoingCall = null
                    ignoreVolumeEventsUntil = System.currentTimeMillis() + 1000L
                    updateDisplayState() // Update UI sau khi Ä‘Ã£ xÃ³a state
                }
                return // Return luÃ´n Ä‘á»ƒ KHÃ”NG updateDisplayState ngay láº­p tá»©c
            }
            is IslandEvent.OnCallOngoing -> {
                callEndJob?.cancel() // Äang gá»i tháº­t rá»“i -> Cáº¤M Táº®T
                activeCall = null

                if (activeOngoingCall == null) {
                    activeOngoingCall = IslandState.OngoingCall(event.startTime)
                } else {
                    if (event.startTime > 0 && abs(activeOngoingCall!!.startTime - event.startTime) > 1000) {
                        activeOngoingCall = IslandState.OngoingCall(event.startTime)
                    }
                }
            }

            is IslandEvent.OnDeclineCall -> {
                callEndJob?.cancel()
                try { activeCall?.declineAction?.send() } catch (_: Exception) {}
                activeCall = null
            }

            is IslandEvent.OnCharging -> {
                if (config.value.showCharging) {
                    magSafeJob?.cancel()
                    stopTimer()

                    if (config.value.showMagSafe
                        && activeCall == null          // â† THÃŠM CHECK NÃ€Y
                        && activeOngoingCall == null   // â† VÃ€ CÃI NÃ€Y
                    ) {
                        // FIX HIGH 1: GÃ¡n vÃ o biáº¿n trung gian thay vÃ¬ gÃ¡n tháº³ng _state.value
                        activeMagSafe = IslandState.MagSafeCharging(event.percent)
                        updateDisplayState() // Ra lá»‡nh cho nÃ£o bá»™ tÃ­nh toÃ¡n

                        magSafeJob = scope.launch {
                            delay(2500)
                            activeMagSafe = null // Há»§y MagSafe
                            activeCharging = IslandState.Charging(event.percent, event.isFull)
                            updateDisplayState()
                            startTimer(3000)
                        }
                    } else {
                        activeCharging = IslandState.Charging(event.percent, event.isFull)
                        updateDisplayState()
                        startTimer(3000)
                    }
                }
            }

            is IslandEvent.OnUnplugged -> {
                magSafeJob?.cancel() // RÃºt sáº¡c thÃ¬ há»§y MagSafe náº¿u Ä‘ang hiá»‡n
                // Táº¡o má»›i hoÃ n toÃ n, khÃ´ng quan tÃ¢m cÃ¡i cÅ© cÃ³ null hay khÃ´ng
                activeCharging = IslandState.Charging(
                    percent = event.percent,
                    isFull = false,
                    isUnplugged = true
                )
                startTimer(1500)
                updateDisplayState()
            }
            is IslandEvent.OnNotificationPosted -> {
                // Chá»‰ hiá»‡n náº¿u báº­t cÃ i Ä‘áº·t vÃ  tiÃªu Ä‘á» khÃ¡c vá»›i cÃ¡i Ä‘ang hiá»‡n (trÃ¡nh láº·p)
                if (
                    NotificationDisplayPolicy.shouldShow(
                        showNotifications = config.value.showNotifications,
                        currentTitle = activeNotification?.title,
                        event = event
                    )
                ) {

                    // Sá»¬A DÃ’NG NÃ€Y: Pháº£i truyá»n thÃªm appIcon vÃ  contentIntent vÃ o Ä‘Ã¢y
                    activeNotification = IslandState.Notification(
                        id = System.nanoTime(),
                        appIcon = event.appIcon,     // <--- THÃŠM DÃ’NG NÃ€Y
                        title = event.title,
                        content = event.content,
                        contentIntent = event.contentIntent // <--- THÃŠM DÃ’NG NÃ€Y
                    )

                    startTimer(4500)
                    updateDisplayState()
                }
            }
            is IslandEvent.OnSystemStatus -> if (config.value.showWiFi) {
                activeStatus = IslandState.SystemStatus(event.icon, event.message); startTimer(3000)
            }
            is IslandEvent.OnAutoDismiss -> {
                volumeDismissScheduler.cancel()
                isUserExpanded = false; activeNotification = null; activeStatus = null; activeCharging = null; activeVolume = null; activeBluetooth = null;activeLowBattery = null;activeWifi = null;activeClipboard = null;activeClipboard = null;    IslandService.instance?.resetLastClip()
            }
            is IslandEvent.OnVolumeDismiss -> {
                if (volumeDismissScheduler.isCurrent(event.generation)) {
                    activeVolume = null
                }
            }
            is IslandEvent.OnMediaUpdate -> handleMedia(event)
            is IslandEvent.OnPanelExpanded -> isUserExpanded = true
            is IslandEvent.OnPanelCollapsed -> isUserExpanded = false
            IslandEvent.TogglePlayPause -> {
                val isPlaying = (state.value as? IslandState.MediaExpanded)?.isPlaying ?: (state.value as? IslandState.Media)?.isPlaying ?: false
                if (isPlaying) currentMediaController?.transportControls?.pause() else currentMediaController?.transportControls?.play()
            }
            is IslandEvent.DismissMedia -> {
                // 1. Gá»­i lá»‡nh STOP tá»›i app nháº¡c Ä‘á»ƒ nÃ³ dá»«ng cháº¡y ná»n vÃ  máº¥t Notification
                currentMediaController?.transportControls?.stop()

                // 2. XÃ³a dá»¯ liá»‡u nháº¡c Ä‘ang lÆ°u trong bá»™ nhá»› Ä‘á»‡m cá»§a Island
                cachedMedia = null
                clearMediaProgress()
                currentMediaController = null
                liveActivityStore.remove(MEDIA_LIVE_ACTIVITY_ID)
                cancelCoreLiveActivity(MEDIA_LIVE_ACTIVITY_ID)

                // 3. Cáº­p nháº­t láº¡i giao diá»‡n (sáº½ quay vá» Idle)
                updateDisplayState()
            }

            IslandEvent.SkipNext -> {
                clearPendingMediaSeek()
                currentMediaController?.transportControls?.skipToNext()
            }
            IslandEvent.SkipPrev -> {
                clearPendingMediaSeek()
                currentMediaController?.transportControls?.skipToPrevious()
            }
            is IslandEvent.SeekTo -> {
                val requestedPosition = if (mediaDurationMs > 0L) {
                    event.pos.coerceIn(0L, mediaDurationMs)
                } else {
                    event.pos.coerceAtLeast(0L)
                }
                currentMediaSeekIdentity?.let { identity ->
                    val pendingSeek = MediaSeekReconciler.begin(
                        positionMs = requestedPosition,
                        durationMs = mediaDurationMs,
                        nowElapsedRealtimeMs = SystemClock.elapsedRealtime(),
                        mediaIdentity = identity
                    )
                    pendingMediaSeek = pendingSeek
                    mediaPositionMs = requestedPosition
                    scheduleMediaSeekTimeout(pendingSeek)
                }
                cachedMedia?.let { media ->
                    publishMediaLiveActivity(
                        event = IslandEvent.OnMediaUpdate(
                            song = media.song,
                            artist = media.artist,
                            isPlaying = media.isPlaying,
                            artwork = media.artwork,
                            duration = mediaDurationMs,
                            position = requestedPosition
                        ),
                        media = media,
                        force = true
                    )
                }
                currentMediaController?.transportControls?.seekTo(requestedPosition)
            }
            // else Ä‘á»ƒ trÃ¡nh warning
            else -> {}
        }
    }

    private fun handleLiveActivityAction(event: IslandEvent.OnLiveActivityAction) {
        val activity = liveActivityStore.get(event.activityId)
        when (event.action) {
            LiveActivityAction.OPEN -> {
                try {
                    activity?.contentIntent?.send() ?: currentMediaController?.sessionActivity?.send()
                } catch (_: Exception) {
                }
            }
            LiveActivityAction.DISMISS -> {
                if (event.activityId == MEDIA_LIVE_ACTIVITY_ID) {
                    currentMediaController?.transportControls?.stop()
                    cachedMedia = null
                    clearMediaProgress()
                    currentMediaController = null
                }
                liveActivityStore.remove(event.activityId)
                cancelCoreLiveActivity(event.activityId)
            }
            LiveActivityAction.PLAY_PAUSE -> {
                val isPlaying = cachedMedia?.isPlaying ?: false
                if (isPlaying) {
                    currentMediaController?.transportControls?.pause()
                } else {
                    currentMediaController?.transportControls?.play()
                }
            }
            LiveActivityAction.SKIP_NEXT -> {
                clearPendingMediaSeek()
                currentMediaController?.transportControls?.skipToNext()
            }
            LiveActivityAction.SKIP_PREVIOUS -> {
                clearPendingMediaSeek()
                currentMediaController?.transportControls?.skipToPrevious()
            }
            LiveActivityAction.PAUSE -> currentMediaController?.transportControls?.pause()
            LiveActivityAction.RESUME -> currentMediaController?.transportControls?.play()
            LiveActivityAction.STOP -> {
                currentMediaController?.transportControls?.stop()
                cachedMedia = null
                clearMediaProgress()
                liveActivityStore.remove(event.activityId)
                cancelCoreLiveActivity(event.activityId)
            }
        }
    }

    private fun upsertCoreLiveActivity(activity: LiveActivity) {
        coreLiveActivityManager.start(IslandLiveActivityMapper.toCoreLiveActivity(activity))
        if (!activity.isActive) {
            coreLiveActivityManager.pause(CoreLiveActivityId(activity.id))
        }
    }

    private fun cancelCoreLiveActivity(id: String) {
        coreLiveActivityManager.cancel(CoreLiveActivityId(id))
    }

    private fun clearCoreLiveActivities() {
        coreLiveActivityManager.observeAll().value
            .map { it.id }
            .forEach(coreLiveActivityManager::cancel)
    }

    private fun upsertMediaLiveActivity(event: IslandEvent.OnMediaUpdate, media: IslandState.Media) {
        val nowMs = System.currentTimeMillis()
        val durationMs = event.duration.takeIf { it > 0L }
            ?: currentMediaController?.metadata?.getLong(android.media.MediaMetadata.METADATA_KEY_DURATION)
            ?: 0L
        val positionMs = event.position.coerceAtLeast(0L)
        val progress = durationMs
            .takeIf { it > 0L }
            ?.let { LiveActivityProgress.Determinate(positionMs.coerceIn(0L, it), it) }

        val liveActivity = LiveActivity(
            id = MEDIA_LIVE_ACTIVITY_ID,
            type = LiveActivityType.MEDIA,
            appName = "Media",
            packageName = currentMediaController?.packageName,
            title = media.song,
            subtitle = media.artist,
            artwork = media.artwork,
            progress = progress,
            isActive = media.isPlaying,
            startedAtMs = nowMs,
            updatedAtMs = nowMs,
            expiresAtMs = if (media.isPlaying || !config.value.autoHide) null else nowMs + 10_000L,
            actions = setOf(
                LiveActivityAction.OPEN,
                LiveActivityAction.DISMISS,
                LiveActivityAction.PLAY_PAUSE,
                LiveActivityAction.SKIP_NEXT,
                LiveActivityAction.SKIP_PREVIOUS
            ),
            contentIntent = currentMediaController?.sessionActivity
        )
        liveActivityStore.upsert(liveActivity)
        upsertCoreLiveActivity(liveActivity)
    }

    private fun publishMediaLiveActivity(
        event: IslandEvent.OnMediaUpdate,
        media: IslandState.Media,
        force: Boolean = false
    ) {
        val nowMs = SystemClock.elapsedRealtime()
        val identityKey = listOf(
            media.song,
            media.artist,
            media.isPlaying.toString(),
            event.duration.toString(),
            media.artwork?.generationId?.toString().orEmpty()
        ).joinToString(separator = "\u0000")
        val identityChanged = identityKey != lastMediaBridgeIdentityKey
        if (!MediaBridgePublishPolicy.shouldPublish(
                lastPublishedAtMs = lastMediaBridgePublishedAtMs,
                nowMs = nowMs,
                identityChanged = identityChanged,
                force = force
            )
        ) return

        lastMediaBridgePublishedAtMs = nowMs
        lastMediaBridgeIdentityKey = identityKey
        upsertMediaLiveActivity(event, media)
    }

    private fun handleMedia(e: IslandEvent.OnMediaUpdate) {
        val mediaIdentity = e.mediaSeekIdentity()
        val reconciledEvent = if (e.song.isNotBlank()) {
            val resolution = MediaSeekReconciler.reconcile(
                incomingPositionMs = e.position,
                durationMs = e.duration,
                nowElapsedRealtimeMs = SystemClock.elapsedRealtime(),
                mediaIdentity = mediaIdentity,
                pendingSeek = pendingMediaSeek
            )
            mediaDurationMs = e.duration.coerceAtLeast(0L)
            mediaPositionMs = resolution.positionMs
            currentMediaSeekIdentity = mediaIdentity
            pendingMediaSeek = resolution.pendingSeek
            if (resolution.pendingSeek == null) {
                mediaSeekTimeoutJob?.cancel()
                mediaSeekTimeoutJob = null
            }
            e.copy(duration = mediaDurationMs, position = mediaPositionMs)
        } else {
            clearMediaProgress()
            e
        }
        val newMedia = if (reconciledEvent.song.isNotBlank()) {
            IslandState.Media(
                reconciledEvent.song,
                reconciledEvent.artist,
                reconciledEvent.isPlaying,
                reconciledEvent.artwork
            )
        } else {
            null
        }

        if (newMedia != null) {
            publishMediaLiveActivity(reconciledEvent, newMedia)
        } else {
            lastMediaBridgePublishedAtMs = 0L
            lastMediaBridgeIdentityKey = null
            liveActivityStore.remove(MEDIA_LIVE_ACTIVITY_ID)
            cancelCoreLiveActivity(MEDIA_LIVE_ACTIVITY_ID)
        }

        // Váº«n dÃ¹ng equality (==) á»Ÿ Ä‘Ã¢y Ä‘á»ƒ trÃ¡nh update UI náº¿u thÃ´ng tin bÃ i hÃ¡t/tráº¡ng thÃ¡i khÃ´ng há» thay Ä‘á»•i
        if (cachedMedia == newMedia) return

        cachedMedia = newMedia
        mediaTimeoutJob?.cancel()

        if (newMedia != null && !newMedia.isPlaying && config.value.autoHide) {
            mediaTimeoutJob = scope.launch {
                // 1. FIX THá»œI GIAN: Äá»•i tá»« 60000 (60s) xuá»‘ng 10000 (10s) chuáº©n Apple
                delay(10000)

                // 2. FIX LOGIC: DÃ¹ng Identity Check (===)
                // Chá»‰ xÃ³a cachedMedia náº¿u nÃ³ CHÃNH XÃC lÃ  cÃ¡i object `newMedia` mÃ  chÃºng ta vá»«a Pause.
                // Náº¿u ngÆ°á»i dÃ¹ng Ä‘Ã£ Ä‘á»•i bÃ i khÃ¡c, vÃ¹ng nhá»› thay Ä‘á»•i (identity khÃ¡c nhau), lá»‡nh nÃ y sáº½ bá» qua.
                if (cachedMedia === newMedia) {
                    cachedMedia = null
                    liveActivityStore.remove(MEDIA_LIVE_ACTIVITY_ID)
                    cancelCoreLiveActivity(MEDIA_LIVE_ACTIVITY_ID)
                    updateDisplayState() // Ã‰p UI cáº­p nháº­t Ä‘á»ƒ giáº¥u Island Ä‘i
                }
            }
        }
    }

    private fun IslandEvent.OnMediaUpdate.mediaSeekIdentity(): String =
        "$song\u0000$artist"

    private fun clearMediaProgress() {
        mediaDurationMs = 0L
        mediaPositionMs = 0L
        currentMediaSeekIdentity = null
        clearPendingMediaSeek()
    }

    private fun clearPendingMediaSeek() {
        pendingMediaSeek = null
        mediaSeekTimeoutJob?.cancel()
        mediaSeekTimeoutJob = null
    }

    private fun scheduleMediaSeekTimeout(pendingSeek: PendingMediaSeek) {
        mediaSeekTimeoutJob?.cancel()
        mediaSeekTimeoutJob = scope.launch {
            delay(MediaSeekReconciler.ConfirmationTimeoutMs)
            if (pendingMediaSeek !== pendingSeek) return@launch

            pendingMediaSeek = null
            mediaSeekTimeoutJob = null
            currentMediaController?.playbackState?.position?.let { reportedPosition ->
                mediaPositionMs = if (mediaDurationMs > 0L) {
                    reportedPosition.coerceIn(0L, mediaDurationMs)
                } else {
                    reportedPosition.coerceAtLeast(0L)
                }
            }
            updateDisplayState()
        }
    }

    private fun startTimer(t: Long) {
        dismissJob?.cancel()

        // ÄÃ‚Y LÃ€ DÃ’NG QUYáº¾T Äá»ŠNH: Náº¿u táº¯t Auto Hide -> Dá»«ng ngay táº¡i Ä‘Ã¢y, khÃ´ng Ä‘áº¿m giá» ná»¯a!
        if (!config.value.autoHide) return

        dismissJob = scope.launch {
            delay(t)
            onEvent(IslandEvent.OnAutoDismiss)
        }
    }

    private var virtualStartTime = 0L // Thá»i Ä‘iá»ƒm báº¯t Ä‘áº§u (Ä‘Ã£ trá»« bÃ¹ cÃ¡c khoáº£ng pause)
    private var elapsedAtPause = 0L   // Thá»i gian Ä‘Ã£ cháº¡y Ä‘Æ°á»£c tÃ­nh Ä‘áº¿n lÃºc báº¥m Pause

    // FIX 3: COMPUTATION Báº°NG PRIORITY TABLE (Scale dá»…, dá»… nhÃ¬n, giáº£m bug logic)
    private fun updateDisplayState() {
        if (displayUpdateJob?.isActive == true) return
        displayUpdateJob = scope.launch {
            delay(IslandAnimationTokens.FrameClockMs)
            displayUpdateJob = null
            updateDisplayStateNow()
        }
    }

    private fun updateDisplayStateNow() {
        if (config.value.isLandscape) {
            _state.value = IslandState.Idle
            return
        }

        val configVal = config.value
        val isRecordingActive = configVal.isRecording || configVal.isMicActive

        // Quáº£n lÃ½ Timer
        if (isRecordingActive) {
            val now = System.currentTimeMillis()
            if (virtualStartTime == 0L) {
                virtualStartTime = now
                elapsedAtPause = 0L
            }
            if (configVal.isMicPaused) {
                if (elapsedAtPause == 0L) elapsedAtPause = now - virtualStartTime
            } else {
                if (elapsedAtPause != 0L) {
                    virtualStartTime = now - elapsedAtPause
                    elapsedAtPause = 0L
                }
            }
        } else {
            virtualStartTime = 0L
            elapsedAtPause = 0L
            _config.update { it.copy(isMicPaused = false) }
        }

        // --- PHáº¦N PHÃT HIá»†N DUAL STATE ---
        val computedState = IslandStateReducer.reduce(
            IslandStateReducer.Input(
                config = configVal,
                isUserExpanded = isUserExpanded,
                activeCall = activeCall,
                activeOngoingCall = activeOngoingCall,
                activeCharging = activeCharging,
                activeStatus = activeStatus,
                activeBluetooth = activeBluetooth,
                activeNotification = activeNotification,
                activeVolume = activeVolume,
                coreLiveActivityState = coreLiveActivityManager.observeForIsland().value,
                cachedMedia = cachedMedia,
                activeLowBattery = activeLowBattery,
                activeWifi = activeWifi,
                activeClipboard = activeClipboard,
                isTorchActive = isTorchActive,
                currentTorchLevel = currentTorchLevel,
                maxTorchLevel = maxTorchLevel,
                activeTorchLabel = activeTorchLabel,
                recordingStartTime = virtualStartTime,
                recordingPauseOffset = elapsedAtPause,
                mediaDuration = mediaDurationMs,
                mediaPosition = mediaPositionMs
            )
        )

        if (IslandStateDiffPolicy.shouldEmit(_state.value, computedState)) {
            _state.value = computedState
        }
    }

    // FIX 7: Dá»n dáº¹p MEMORY LEAK cá»±c máº¡nh
    fun destroy() {
        eventLoopJob?.cancel()
        eventLoopJob = null
        scope.coroutineContext.cancelChildren()

        dismissJob?.cancel()
        dismissJob = null
        mediaTimeoutJob?.cancel()
        mediaTimeoutJob = null
        saveJob?.cancel()
        saveJob = null
        callEndJob?.cancel()
        callEndJob = null
        volumeCoalesceJob?.cancel()
        volumeCoalesceJob = null
        mediaCoalesceJob?.cancel()
        mediaCoalesceJob = null
        mediaSeekTimeoutJob?.cancel()
        mediaSeekTimeoutJob = null
        displayUpdateJob?.cancel()
        displayUpdateJob = null
        volumeDismissScheduler.cancel()

        _state.value = IslandState.Idle

        activeCall = null
        activeOngoingCall = null
        activeCharging = null
        activeStatus = null
        activeBluetooth = null
        activeNotification = null
        activeVolume = null
        liveActivityStore.clear()

        // ÄÃ£ xÃ³a 4 dÃ²ng láº·p thá»«a á»Ÿ Ä‘Ã¢y

        // FIX BUG-03: ThÃªm Ä‘áº§y Ä‘á»§ reset state
        activeLowBattery = null
        activeWifi = null
        activeClipboard = null
        isTorchActive = false
        virtualStartTime = 0L
        elapsedAtPause = 0L

        currentMediaController = null
        cachedMedia = null
        clearMediaProgress()
        pendingCoalescedVolume = null
        pendingCoalescedMedia = null
        lastVolumeDispatchAtMs = 0L
        lastMediaProgressDispatchAtMs = 0L
        lastMediaIdentityKey = null
        lastMediaBridgePublishedAtMs = 0L
        lastMediaBridgeIdentityKey = null
        IslandArtworkCache.clear()
        isUserExpanded = false
        ignoreVolumeEventsUntil = 0L

        Log.d("DI_DEBUG", "IslandController: ToÃ n bá»™ tÃ i nguyÃªn Ä‘Ã£ Ä‘Æ°á»£c giáº£i phÃ³ng sáº¡ch sáº½!")
    }
    fun openMusicApp() {
        try {
            currentMediaController?.sessionActivity?.send()
        } catch (_: Exception) {}
    }
}
