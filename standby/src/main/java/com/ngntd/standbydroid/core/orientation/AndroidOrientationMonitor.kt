package com.ngntd.standbydroid.core.orientation

import android.content.ComponentCallbacks
import android.content.Context
import android.content.res.Configuration
import android.view.Surface
import android.view.WindowManager
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

class AndroidOrientationMonitor(
    private val context: Context
) : OrientationMonitor {

    override fun observeOrientation(): Flow<OrientationState> = callbackFlow {
        fun emitCurrent(configuration: Configuration) {
            trySend(OrientationState(kind = configuration.toOrientationKind()))
        }

        val callbacks = object : ComponentCallbacks {
            override fun onConfigurationChanged(newConfig: Configuration) {
                emitCurrent(newConfig)
            }

            override fun onLowMemory() = Unit
        }

        emitCurrent(context.resources.configuration)
        context.registerComponentCallbacks(callbacks)
        awaitClose { context.unregisterComponentCallbacks(callbacks) }
    }.distinctUntilChanged()

    private fun Configuration.toOrientationKind(): OrientationKind {
        if (orientation != Configuration.ORIENTATION_LANDSCAPE) {
            return OrientationKind.Portrait
        }

        return when (currentRotation()) {
            Surface.ROTATION_270 -> OrientationKind.ReverseLandscape
            else -> OrientationKind.Landscape
        }
    }

    @Suppress("DEPRECATION")
    private fun currentRotation(): Int {
        val windowManager = context.getSystemService(WindowManager::class.java)
        return windowManager?.defaultDisplay?.rotation ?: Surface.ROTATION_0
    }
}
