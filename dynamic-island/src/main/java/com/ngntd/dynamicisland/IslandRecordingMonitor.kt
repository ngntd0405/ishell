package com.ngntd.dynamicisland

import android.content.Context
import android.hardware.display.DisplayManager
import android.media.MediaRouter
import android.view.Display

internal class IslandRecordingMonitor(
    context: Context,
    private val monitorContext: IslandMonitorContext = IslandMonitorContext.android()
) : IslandMonitor {
    private val displayManager = context.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
    private val mediaRouter = context.getSystemService(Context.MEDIA_ROUTER_SERVICE) as MediaRouter

    private val displayListener = object : DisplayManager.DisplayListener {
        override fun onDisplayAdded(displayId: Int) {
            checkRecordingState()
        }

        override fun onDisplayRemoved(displayId: Int) {
            checkRecordingState()
        }

        override fun onDisplayChanged(displayId: Int) {
            checkRecordingState()
        }
    }

    private val mediaRouterCallback = object : MediaRouter.Callback() {
        override fun onRouteSelected(router: MediaRouter?, type: Int, info: MediaRouter.RouteInfo?) {
            checkRecordingState()
        }

        override fun onRouteUnselected(router: MediaRouter?, type: Int, info: MediaRouter.RouteInfo?) {
            checkRecordingState()
        }

        override fun onRoutePresentationDisplayChanged(router: MediaRouter?, info: MediaRouter.RouteInfo?) {
            checkRecordingState()
        }

        override fun onRouteAdded(router: MediaRouter?, info: MediaRouter.RouteInfo?) = Unit
        override fun onRouteRemoved(router: MediaRouter?, info: MediaRouter.RouteInfo?) = Unit
        override fun onRouteChanged(router: MediaRouter?, info: MediaRouter.RouteInfo?) = Unit
        override fun onRouteGrouped(
            router: MediaRouter?,
            info: MediaRouter.RouteInfo?,
            group: MediaRouter.RouteGroup?,
            index: Int
        ) = Unit
        override fun onRouteUngrouped(
            router: MediaRouter?,
            info: MediaRouter.RouteInfo?,
            group: MediaRouter.RouteGroup?
        ) = Unit
        override fun onRouteVolumeChanged(router: MediaRouter?, info: MediaRouter.RouteInfo?) = Unit
    }

    override fun start() {
        displayManager.registerDisplayListener(displayListener, monitorContext.mainHandler)
        mediaRouter.addCallback(MediaRouter.ROUTE_TYPE_LIVE_VIDEO, mediaRouterCallback)
        checkRecordingState()
    }

    override fun stop() {
        displayManager.unregisterDisplayListener(displayListener)
        mediaRouter.removeCallback(mediaRouterCallback)
    }

    private fun checkRecordingState() {
        val displays = displayManager.displays.map {
            IslandDisplaySnapshot(
                displayId = it.displayId,
                flags = it.flags
            )
        }
        val isMirroring = mediaRouter.getSelectedRoute(MediaRouter.ROUTE_TYPE_LIVE_VIDEO) != mediaRouter.defaultRoute
        val isRecording = IslandRecordingStateCalculator.isRecording(displays, isMirroring)
        monitorContext.updateConfig { it.copy(isRecording = isRecording) }
    }
}
