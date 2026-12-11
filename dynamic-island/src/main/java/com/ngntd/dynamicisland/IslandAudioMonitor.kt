package com.ngntd.dynamicisland

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.database.ContentObserver
import android.media.AudioManager
import android.media.AudioRecordingConfiguration
import android.provider.Settings
import android.view.KeyEvent

private const val ISLAND_ACTION_VOLUME_CHANGED = "android.media.VOLUME_CHANGED_ACTION"
private const val ISLAND_EXTRA_VOLUME_STREAM_TYPE = "android.media.EXTRA_VOLUME_STREAM_TYPE"

internal data class IslandAudioMonitorState(
    val lastVolume: Int = -1
)

internal object IslandAudioEventReducer {
    fun reduceMusicVolume(
        current: Int,
        max: Int,
        state: IslandAudioMonitorState
    ): Pair<IslandAudioMonitorState, IslandEvent.OnVolumeChanged?> {
        if (current == state.lastVolume) return state to null

        return state.copy(lastVolume = current) to IslandEvent.OnVolumeChanged(current, max)
    }
}

internal class IslandAudioMonitor(
    private val context: Context,
    private val monitorContext: IslandMonitorContext = IslandMonitorContext.android()
) : IslandMonitor {
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private var state = IslandAudioMonitorState()

    private val ringerReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val message = when (audioManager.ringerMode) {
                AudioManager.RINGER_MODE_SILENT -> "Silent"
                else -> "Ring"
            }
            monitorContext.onEvent(IslandEvent.OnSystemStatus("", message))
        }
    }

    private val volumeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action != ISLAND_ACTION_VOLUME_CHANGED) return
            val streamType = intent.getIntExtra(ISLAND_EXTRA_VOLUME_STREAM_TYPE, -1)
            if (streamType != -1 && streamType != AudioManager.STREAM_MUSIC) return
            dispatchMusicVolumeChanged()
        }
    }

    private val volumeObserver = object : ContentObserver(monitorContext.mainHandler) {
        override fun onChange(selfChange: Boolean) {
            dispatchMusicVolumeChanged()
        }
    }

    private val audioRecordingCallback = object : AudioManager.AudioRecordingCallback() {
        override fun onRecordingConfigChanged(configs: List<AudioRecordingConfiguration>?) {
            monitorContext.updateConfig { it.copy(isMicActive = !configs.isNullOrEmpty()) }
        }
    }

    override fun start() {
        context.registerReceiver(ringerReceiver, IntentFilter(AudioManager.RINGER_MODE_CHANGED_ACTION))
        context.registerReceiver(volumeReceiver, IntentFilter(ISLAND_ACTION_VOLUME_CHANGED))
        audioManager.registerAudioRecordingCallback(audioRecordingCallback, null)
        state = state.copy(lastVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC))
        context.contentResolver.registerContentObserver(Settings.System.CONTENT_URI, true, volumeObserver)
    }

    override fun stop() {
        try {
            context.unregisterReceiver(ringerReceiver)
            context.unregisterReceiver(volumeReceiver)
            context.contentResolver.unregisterContentObserver(volumeObserver)
            audioManager.unregisterAudioRecordingCallback(audioRecordingCallback)
        } catch (e: Exception) {
            monitorContext.logger.error("DI_ERROR", "Audio monitor stop failed: ${e.message}", e)
        }
    }

    fun setVolume(level: Int) {
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        val safeLevel = level.coerceIn(0, max)
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, safeLevel, 0)
        state = state.copy(lastVolume = safeLevel)
    }

    fun answerCall() {
        audioManager.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_HEADSETHOOK))
        audioManager.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_HEADSETHOOK))
    }

    private fun dispatchMusicVolumeChanged() {
        val current = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        val (nextState, event) = IslandAudioEventReducer.reduceMusicVolume(current, max, state)
        state = nextState
        if (event != null) monitorContext.dispatchEvent(event)
    }
}
