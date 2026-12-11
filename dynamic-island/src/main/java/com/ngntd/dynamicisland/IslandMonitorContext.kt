package com.ngntd.dynamicisland

import android.os.Handler
import android.os.Looper
import android.util.Log

internal class IslandMonitorContext(
    val onEvent: (IslandEvent) -> Unit,
    val updateConfig: (((IslandConfig) -> IslandConfig) -> Unit),
    val mainHandler: Handler,
    val logger: IslandMonitorLogger,
    private val eventCoalescer: IslandMonitorEventCoalescer = IslandMonitorEventCoalescer(),
    private val nowMs: () -> Long = System::currentTimeMillis
) {
    fun dispatchEvent(event: IslandEvent) {
        if (eventCoalescer.shouldDispatch(event, nowMs())) {
            onEvent(event)
        }
    }

    companion object {
        fun android(): IslandMonitorContext {
            return IslandMonitorContext(
                onEvent = IslandController::onEvent,
                updateConfig = IslandController::updateConfig,
                mainHandler = Handler(Looper.getMainLooper()),
                logger = AndroidIslandMonitorLogger
            )
        }
    }
}

internal interface IslandMonitorLogger {
    fun error(tag: String, message: String, throwable: Throwable? = null)
    fun debug(tag: String, message: String)
}

private object AndroidIslandMonitorLogger : IslandMonitorLogger {
    override fun error(tag: String, message: String, throwable: Throwable?) {
        if (throwable != null) {
            Log.e(tag, message, throwable)
        } else {
            Log.e(tag, message)
        }
    }

    override fun debug(tag: String, message: String) {
        Log.d(tag, message)
    }
}
