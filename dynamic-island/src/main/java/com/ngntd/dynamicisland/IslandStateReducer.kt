package com.ngntd.dynamicisland

import com.ngntd.liveactivity.surface.island.IslandLiveActivityState
import com.ngntd.liveactivity.model.LiveActivityType as CoreLiveActivityType

object IslandStateReducer {
    data class Input(
        val config: IslandConfig,
        val isUserExpanded: Boolean = false,
        val activeCall: IslandState.IncomingCall? = null,
        val activeOngoingCall: IslandState.OngoingCall? = null,
        val activeCharging: IslandState.Charging? = null,
        val activeStatus: IslandState.SystemStatus? = null,
        val activeBluetooth: IslandState.Bluetooth? = null,
        val activeNotification: IslandState.Notification? = null,
        val activeVolume: IslandState.VolumeChange? = null,
        val activeLiveActivity: LiveActivity? = null,
        val coreLiveActivityState: IslandLiveActivityState? = null,
        val cachedMedia: IslandState.Media? = null,
        val activeLowBattery: IslandState.LowBattery? = null,
        val activeWifi: IslandState.Wifi? = null,
        val activeClipboard: IslandState.Clipboard? = null,
        val isTorchActive: Boolean = false,
        val currentTorchLevel: Int = 1,
        val maxTorchLevel: Int = 1,
        val activeTorchLabel: String = "Flashlight",
        val recordingStartTime: Long = 0L,
        val recordingPauseOffset: Long = 0L,
        val mediaDuration: Long = 0L,
        val mediaPosition: Long = 0L
    )

    fun reduce(input: Input): IslandState {
        val config = input.config
        if (config.isLandscape) return IslandState.Idle

        val isRecordingActive = config.isRecording || config.isMicActive
        val callSlot = input.activeOngoingCall?.let { DualSlot.Call(it.startTime) }
        val musicSlot = input.cachedMedia?.let { DualSlot.Music(it.isPlaying) }
        val recordingSlot = if (isRecordingActive && config.showRecording) {
            DualSlot.Recording(config.isMicPaused)
        } else {
            null
        }
        val notificationSlot = input.activeNotification
            ?.takeIf { config.showNotifications }
            ?.let { DualSlot.Notification(it.appIcon, it.title) }
        val chargingSlot = input.activeCharging
            ?.takeIf { config.showCharging && !it.isUnplugged }
            ?.let { DualSlot.Charging(it.percent) }

        val dualState = DualIslandPolicy.select(
            config = config,
            callSlot = callSlot,
            musicSlot = musicSlot,
            recordingSlot = recordingSlot,
            notificationSlot = notificationSlot,
            chargingSlot = chargingSlot
        )
        val mediaState = input.cachedMedia?.toIslandMediaState(
            isUserExpanded = input.isUserExpanded,
            mediaDuration = input.mediaDuration,
            mediaPosition = input.mediaPosition
        )
        val shouldUseMediaSurfaceForLegacyMedia =
            input.cachedMedia != null && input.activeLiveActivity?.type == LiveActivityType.MEDIA
        val liveActivityState = input.activeLiveActivity
            ?.takeIf { LiveActivityVisibilityPolicy.shouldShow(config, it) }
            ?.let { IslandLiveActivityMapper.toIslandState(it, input.isUserExpanded) }
            ?.takeUnless { shouldUseMediaSurfaceForLegacyMedia }

        val shouldUseMediaSurfaceForCoreMusic =
            input.cachedMedia != null &&
                input.coreLiveActivityState?.primaryActivity?.type == CoreLiveActivityType.Music
        val coreLiveActivityState = input.coreLiveActivityState
            ?.takeIf { LiveActivityVisibilityPolicy.shouldShow(config, it) }
            ?.takeUnless { shouldUseMediaSurfaceForCoreMusic }
            ?.toIslandState(input.isUserExpanded)

        return when {
            input.activeCall != null && config.showCalls -> input.activeCall
            coreLiveActivityState != null -> coreLiveActivityState
            liveActivityState != null -> liveActivityState
            dualState != null -> dualState
            input.activeOngoingCall != null && config.showCalls -> input.activeOngoingCall
            input.isTorchActive && config.showFlashlight -> {
                IslandState.Flashlight(
                    level = input.currentTorchLevel,
                    max = input.maxTorchLevel,
                    label = input.activeTorchLabel
                )
            }
            input.activeLowBattery != null && config.showLowBattery -> input.activeLowBattery
            mediaState != null -> mediaState
            input.activeNotification != null && config.showNotifications -> input.activeNotification
            input.activeClipboard != null -> input.activeClipboard
            isRecordingActive && config.showRecording -> {
                IslandState.Recording(
                    startTime = input.recordingStartTime,
                    isScreen = config.isRecording,
                    isPaused = config.isMicPaused,
                    pauseOffset = input.recordingPauseOffset
                )
            }
            else -> listOfNotNull(
                if (config.showSoundMode) input.activeStatus else null,
                if (config.showWiFi) input.activeWifi else null,
                if (config.showBluetooth) input.activeBluetooth else null,
                if (config.showCharging) input.activeCharging else null,
                input.activeVolume
            ).firstOrNull() ?: if (input.isUserExpanded && input.cachedMedia == null) {
                IslandState.Expanded
            } else {
                IslandState.Idle
            }
        }
    }

    private fun IslandState.Media.toIslandMediaState(
        isUserExpanded: Boolean,
        mediaDuration: Long,
        mediaPosition: Long
    ): IslandState =
        if (isUserExpanded) {
            IslandState.MediaExpanded(
                song = song,
                artist = artist,
                isPlaying = isPlaying,
                artwork = artwork,
                duration = mediaDuration,
                position = mediaPosition
            )
        } else {
            this
        }

    private fun IslandLiveActivityState.toIslandState(isExpanded: Boolean): IslandState? =
        if (isExpanded) {
            expanded?.let { IslandState.LiveActivityExpanded(it) }
                ?: compact?.let { IslandState.LiveActivityCompact(it) }
        } else {
            compact?.let { IslandState.LiveActivityCompact(it) }
        }

}
