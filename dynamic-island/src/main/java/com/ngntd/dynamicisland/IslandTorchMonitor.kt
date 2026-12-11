package com.ngntd.dynamicisland

import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.Build

internal class IslandTorchMonitor(
    context: Context,
    private val monitorContext: IslandMonitorContext = IslandMonitorContext.android()
) : IslandMonitor {
    private val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
    private var backCameraId: String? = null
    private var maxTorchLevel = 1

    private val torchCallback = object : CameraManager.TorchCallback() {
        override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
            super.onTorchModeChanged(cameraId, enabled)
            val label = when (cameraId) {
                "0" -> "Back Flash"
                "1" -> "Front Flash"
                else -> "Flashlight"
            }
            val maxStrength = readMaxStrength(cameraId)

            monitorContext.onEvent(IslandEvent.OnTorchChanged(enabled, maxStrength, label))
        }
    }

    private val availabilityCallback = object : CameraManager.AvailabilityCallback() {
        private val openCameras = mutableSetOf<String>()

        override fun onCameraUnavailable(cameraId: String) {
            openCameras.add(cameraId)
            monitorContext.updateConfig { it.copy(isCameraActive = true) }
        }

        override fun onCameraAvailable(cameraId: String) {
            openCameras.remove(cameraId)
            if (openCameras.isEmpty()) monitorContext.updateConfig { it.copy(isCameraActive = false) }
        }
    }

    override fun start() {
        backCameraId = cameraManager.cameraIdList.firstOrNull()
        maxTorchLevel = backCameraId?.let(::readMaxStrength) ?: 1
        cameraManager.registerTorchCallback(torchCallback, monitorContext.mainHandler)
        cameraManager.registerAvailabilityCallback(availabilityCallback, null)
    }

    override fun stop() {
        try {
            cameraManager.unregisterTorchCallback(torchCallback)
            cameraManager.unregisterAvailabilityCallback(availabilityCallback)
        } catch (e: Exception) {
            monitorContext.logger.error("DI_ERROR", "Torch monitor stop failed: ${e.message}", e)
        }
    }

    fun setTorchLevel(level: Int) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return

        try {
            backCameraId?.let {
                val safeLevel = level.coerceIn(1, maxTorchLevel)
                cameraManager.turnOnTorchWithStrengthLevel(it, safeLevel)
            }
        } catch (_: Exception) {
        }
    }

    fun setTorch(enabled: Boolean) {
        try {
            backCameraId?.let { cameraManager.setTorchMode(it, enabled) }
        } catch (e: Exception) {
            monitorContext.logger.error("DI_ERROR", "Torch toggle failed: ${e.message}", e)
        }
    }

    private fun readMaxStrength(cameraId: String): Int {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return 1

        return try {
            cameraManager.getCameraCharacteristics(cameraId)
                .get(CameraCharacteristics.FLASH_INFO_STRENGTH_MAXIMUM_LEVEL) ?: 1
        } catch (_: Exception) {
            1
        }
    }
}
