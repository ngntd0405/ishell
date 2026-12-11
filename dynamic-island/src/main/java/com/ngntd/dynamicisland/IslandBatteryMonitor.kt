package com.ngntd.dynamicisland

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager

internal data class IslandBatterySnapshot(
    val percent: Int,
    val isPlugged: Boolean,
    val isFull: Boolean
)

internal data class IslandBatteryMonitorState(
    val lastSentPlugged: Boolean = false,
    val lastLowBatteryAlertPercent: Int = -1
)

internal object IslandBatteryEventReducer {
    fun reduce(
        snapshot: IslandBatterySnapshot,
        state: IslandBatteryMonitorState
    ): Pair<IslandBatteryMonitorState, List<IslandEvent>> {
        var nextState = state
        val events = mutableListOf<IslandEvent>()

        if (snapshot.isPlugged != state.lastSentPlugged) {
            nextState = nextState.copy(lastSentPlugged = snapshot.isPlugged)
            events += if (snapshot.isPlugged) {
                IslandEvent.OnCharging(snapshot.percent, snapshot.isFull)
            } else {
                IslandEvent.OnUnplugged(snapshot.percent)
            }
        }

        if (!snapshot.isPlugged) {
            if (
                (snapshot.percent == 20 || snapshot.percent == 10) &&
                snapshot.percent != nextState.lastLowBatteryAlertPercent
            ) {
                nextState = nextState.copy(lastLowBatteryAlertPercent = snapshot.percent)
                events += IslandEvent.OnLowBattery(snapshot.percent)
            }
        } else {
            nextState = nextState.copy(lastLowBatteryAlertPercent = -1)
        }

        return nextState to events
    }
}

internal class IslandBatteryMonitor(
    private val context: Context,
    private val monitorContext: IslandMonitorContext = IslandMonitorContext.android()
) : IslandMonitor {
    private var state = IslandBatteryMonitorState()

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action != Intent.ACTION_BATTERY_CHANGED) return

            val snapshot = intent.toBatterySnapshot()
            val (nextState, events) = IslandBatteryEventReducer.reduce(snapshot, state)
            state = nextState
            events.forEach(monitorContext::dispatchEvent)
        }
    }

    override fun start() {
        context.registerReceiver(receiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    }

    override fun stop() {
        try {
            context.unregisterReceiver(receiver)
        } catch (e: Exception) {
            monitorContext.logger.error("DI_ERROR", "Battery monitor stop failed: ${e.message}", e)
        }
    }

    private fun Intent.toBatterySnapshot(): IslandBatterySnapshot {
        val level = getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        val percent = if (scale > 0) (level * 100) / scale else 0
        val plugged = getIntExtra(BatteryManager.EXTRA_PLUGGED, -1)
        val isPlugged = plugged == BatteryManager.BATTERY_PLUGGED_AC ||
            plugged == BatteryManager.BATTERY_PLUGGED_USB ||
            plugged == BatteryManager.BATTERY_PLUGGED_WIRELESS
        val status = getIntExtra(BatteryManager.EXTRA_STATUS, -1)

        return IslandBatterySnapshot(
            percent = percent,
            isPlugged = isPlugged,
            isFull = status == BatteryManager.BATTERY_STATUS_FULL
        )
    }
}
