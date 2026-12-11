package com.ngntd.dynamicisland

import android.app.PendingIntent
import android.graphics.Bitmap
import com.ngntd.liveactivity.surface.island.IslandCompactState
import com.ngntd.liveactivity.surface.island.IslandExpandedState
enum class ClipType { TEXT, LINK, PHONE }

// FIX 2: Gom toàn bộ UI/App Config vào 1 class duy nhất
data class IslandConfig(
    val isRecording: Boolean = false,
    val isDarkMode: Boolean = true,
    val targetFps: Int = 60,
    val isLandscape: Boolean = false,
    val isCameraActive: Boolean = false,
    val isMicActive: Boolean = false,
    val showNotifications: Boolean = true,
    val showCalls: Boolean = true,
    val showBluetooth: Boolean = true,
    val showCharging: Boolean = true,
    val showWiFi: Boolean = true,
    val filterApps: Boolean = false, // Công tắc Bật/Tắt chế độ lọc
    val allowedApps: Set<String> = emptySet(), // Danh sách package name các app được phép
    val isMicPaused: Boolean = false,
    val showRecording: Boolean = true,
    val showLowBattery: Boolean = true,
    val showSoundMode: Boolean = true,
    val showMagSafe: Boolean = true, // Mặc định bật cho máu
    val showFlashlight: Boolean = true,
    val autoHide: Boolean = true,
    val enableDualIsland: Boolean = true,
    val enableAdvancedDualCombos: Boolean = false,
    val enableLiveActivities: Boolean = true,
    val enableMediaLiveActivities: Boolean = true,
    val enableProgressLiveActivities: Boolean = true,
    val enableTimerRecordingLiveActivities: Boolean = true,
    val alwaysShowPill: Boolean = true,
    val showPerformanceOverlay: Boolean = false
)


sealed class IslandState {
    data class Dual(
        val left: DualSlot,
        val right: DualSlot
    ) : IslandState()
    object Idle : IslandState()
    data class Flashlight(val level: Int, val max: Int, val label: String) : IslandState()

    data class Notification(
        val id: Long,
        val appIcon: android.graphics.drawable.Drawable?, // Cần icon để vẽ cho đẹp
        val title: String,
        val content: String,
        val contentIntent: PendingIntent? // Cần intent để bấm vào mở app
    ) : IslandState()
    data class MagSafeCharging(val percent: Int) : IslandState()
    data class Media(val song: String, val artist: String, val isPlaying: Boolean, val artwork: Bitmap? = null) : IslandState()
    data class MediaExpanded(val song: String, val artist: String, val isPlaying: Boolean, val artwork: Bitmap?, val duration: Long, val position: Long) : IslandState()
    data class LiveActivityCompact(val activity: IslandCompactState) : IslandState()
    data class LiveActivityExpanded(val activity: IslandExpandedState) : IslandState()
    data class OngoingCall(val startTime: Long) : IslandState()
    data class Charging(val percent: Int, val isFull: Boolean, val isUnplugged: Boolean = false) : IslandState()
    data class SystemStatus(val icon: String, val message: String) : IslandState()
    data class IncomingCall(
        val name: String,
        val number: String,
        val answerAction: PendingIntent? = null,
        val declineAction: PendingIntent? = null,
        val contentIntent: PendingIntent? = null
    ) : IslandState()
    data class VolumeChange(val level: Int, val max: Int) : IslandState()
    data class Bluetooth(val name: String, val battery: Int = -1) : IslandState() // Thêm battery mặc định -1
    data class LowBattery(val percent: Int) : IslandState()
    data class Recording(
        val pauseOffset: Long = 0L,
        val startTime: Long,
        val isScreen: Boolean,
        val isPaused: Boolean = false // THÊM DÒNG NÀY
    ) : IslandState()
    object Expanded : IslandState()
    // 1. Thêm State Wifi
    data class Wifi(val name: String) : IslandState()
    data class Clipboard(val text: String, val type: ClipType) : IslandState()

}

sealed class IslandEvent {
    data class OnVolumeSet(val level: Int) : IslandEvent()
    object DismissMedia : IslandEvent() // Thêm dòng này để xử lý vuốt xóa nhạc
    data class OnNotificationPosted(
        val appIcon: android.graphics.drawable.Drawable?, // Gửi kèm icon
        val appName: String,
        val title: String,
        val content: String,
        val contentIntent: PendingIntent? // Gửi kèm intent
    ) : IslandEvent()
    data class OnTorchLevelChanged(val level: Int) : IslandEvent()
    data class OnTorchChanged(val enabled: Boolean, val maxLevel: Int, val cameraId: String) : IslandEvent()
    object ToggleTorch : IslandEvent()
    data class OnLowBattery(val percent: Int) : IslandEvent()
    data class OnMediaUpdate(val song: String, val artist: String, val isPlaying: Boolean, val artwork: Bitmap? = null, val duration: Long = 0L, val position: Long = 0L) : IslandEvent()
    object TogglePlayPause : IslandEvent()
    object SkipNext : IslandEvent()
    object SkipPrev : IslandEvent()
    data class SeekTo(val pos: Long) : IslandEvent()
    data class OnCharging(val percent: Int, val isFull: Boolean) : IslandEvent()
    data class OnUnplugged(val percent: Int) : IslandEvent() // Thêm (val percent: Int) ở đây
    data class OnCallOngoing(val startTime: Long) : IslandEvent()
    data class OnCallIncoming(
        val name: String,
        val number: String,
        val answer: PendingIntent?,
        val decline: PendingIntent?,
        val contentIntent: PendingIntent? = null
    ) : IslandEvent()
    object OnCallEnded : IslandEvent()
    object OnAnswerCall : IslandEvent()
    object OnDeclineCall : IslandEvent()
    data class OnSystemStatus(val icon: String, val message: String) : IslandEvent()
    object OnPanelExpanded : IslandEvent()
    object OnPanelCollapsed : IslandEvent()
    object OnAutoDismiss : IslandEvent()
    data class OnVolumeDismiss(val generation: Long) : IslandEvent()
    data class OnVolumeChanged(val level: Int, val max: Int) : IslandEvent()
    data class OnBluetoothConnected(val name: String) : IslandEvent() // Đổi tên biến truyền vào thành name
    // 2. Thêm Event Wifi
    data class OnWifiConnected(val name: String) : IslandEvent()
    // 3. Cập nhật sealed class IslandEvent
    data class OnClipboardChanged(val text: String, val type: ClipType) : IslandEvent()
    data class OnBluetoothUpdate(val name: String, val battery: Int) : IslandEvent()
    data class OnLiveActivityUpdate(val activity: LiveActivity) : IslandEvent()
    data class OnLiveActivityEnded(val id: String) : IslandEvent()
    data class OnLiveActivityAction(val action: LiveActivityAction, val activityId: String) : IslandEvent()

}

sealed class DualSlot {
    data class Call(val startTime: Long) : DualSlot()
    data class Music(val isPlaying: Boolean) : DualSlot()
    data class Recording(val isPaused: Boolean) : DualSlot()
    data class Charging(val percent: Int) : DualSlot()
    data class Notification(val appIcon: android.graphics.drawable.Drawable?, val title: String) : DualSlot()
}
