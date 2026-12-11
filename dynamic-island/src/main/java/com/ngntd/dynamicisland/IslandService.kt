package com.ngntd.dynamicisland

import android.accessibilityservice.AccessibilityService
import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.util.Log
import android.view.WindowManager
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

@SuppressLint("UnusedAccessibilityService", "AccessibilityPolicy")
class IslandService : AccessibilityService() {
    private lateinit var windowManager: WindowManager
    private lateinit var overlayHost: IslandOverlayHost
    private lateinit var monitorContext: IslandMonitorContext
    private lateinit var monitorRegistry: IslandMonitorRegistry
    private lateinit var audioMonitor: IslandAudioMonitor
    private lateinit var torchMonitor: IslandTorchMonitor
    private lateinit var clipboardMonitor: IslandClipboardMonitor

    private val serviceScope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    companion object {
        var instance: IslandService? = null

        fun stop() {
            instance?.disableSelf()
        }
    }

    @SuppressLint("ForegroundServiceType")
    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        IslandController.start(applicationContext)
        IslandController.isServiceRunning.value = true

        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(101, createNotification(), ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(101, createNotification())
        }

        startMonitors()

        try {
            setupOverlay()
        } catch (e: Exception) {
            Log.e("DI_ERROR", "Overlay setup failed: ${e.message}")
        }
        observeData()
    }

    fun setTorchLevel(level: Int) {
        if (::torchMonitor.isInitialized) torchMonitor.setTorchLevel(level)
    }

    fun setTorch(enabled: Boolean) {
        if (::torchMonitor.isInitialized) torchMonitor.setTorch(enabled)
    }

    fun setVolume(level: Int) {
        if (::audioMonitor.isInitialized) audioMonitor.setVolume(level)
    }

    fun answerCallPowerfully() {
        if (::audioMonitor.isInitialized) audioMonitor.answerCall()
    }

    fun resetLastClip() {
        if (::clipboardMonitor.isInitialized) clipboardMonitor.resetLastClip()
    }

    private fun startMonitors() {
        monitorContext = IslandMonitorContext.android()
        monitorRegistry = IslandMonitorRegistry(monitorContext.logger)
        val activation = IslandMonitorActivation.from(IslandController.config.value)

        monitorRegistry.register("media", IslandMediaMonitor(this))
        monitorRegistry.register("connectivity", IslandConnectivityMonitor(this, monitorContext), activation.connectivity)
        monitorRegistry.register("battery", IslandBatteryMonitor(this, monitorContext), activation.battery)
        audioMonitor = monitorRegistry.register("audio", IslandAudioMonitor(this, monitorContext))
        monitorRegistry.register("bluetooth", IslandBluetoothMonitor(this, monitorContext), activation.bluetooth)
        monitorRegistry.register("phone", IslandPhoneMonitor(this, monitorContext), activation.phone)
        torchMonitor = monitorRegistry.register("torch", IslandTorchMonitor(this, monitorContext), activation.torch)
        monitorRegistry.register("recording", IslandRecordingMonitor(this, monitorContext), activation.recording)
        clipboardMonitor = monitorRegistry.register("clipboard", IslandClipboardMonitor(this, monitorContext))

        monitorRegistry.startAll()
        serviceScope.launch {
            IslandController.config
                .map(IslandMonitorActivation::from)
                .distinctUntilChanged()
                .collect(::applyMonitorActivation)
        }
    }

    private fun applyMonitorActivation(activation: IslandMonitorActivation) {
        monitorRegistry.setEnabled("connectivity", activation.connectivity)
        monitorRegistry.setEnabled("battery", activation.battery)
        monitorRegistry.setEnabled("bluetooth", activation.bluetooth)
        monitorRegistry.setEnabled("phone", activation.phone)
        monitorRegistry.setEnabled("torch", activation.torch)
        monitorRegistry.setEnabled("recording", activation.recording)
    }

    private fun setupOverlay() {
        overlayHost = IslandOverlayHost(this, windowManager)
        overlayHost.show()
        Log.d("DI_DEBUG", "Overlay host started")
    }

    private fun observeData() {
        overlayHost.observe(serviceScope)
    }

    private fun createNotification(): Notification {
        val channelId = "island_channel"
        getSystemService(NotificationManager::class.java).createNotificationChannel(
            NotificationChannel(channelId, "Island", NotificationManager.IMPORTANCE_LOW)
        )
        return NotificationCompat.Builder(this, channelId)
            .setContentTitle("Island Active")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    override fun onDestroy() {
        super.onDestroy()
        instance = null
        IslandController.isServiceRunning.value = false

        stopMonitors()

        if (::overlayHost.isInitialized) overlayHost.remove()
        serviceScope.cancel()
        IslandController.destroy()
    }

    private fun stopMonitors() {
        if (::monitorRegistry.isInitialized) monitorRegistry.stopAll()
    }

    override fun onAccessibilityEvent(event: android.view.accessibility.AccessibilityEvent?) = Unit

    override fun onInterrupt() = Unit
}
