package com.ngntd.standbydroid.core.battery

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

class AndroidBatteryMonitor(
    private val context: Context
) : BatteryMonitor {

    override fun observeBatteryState(): Flow<BatteryState> = callbackFlow {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                intent?.let { trySend(parseBatteryState(it)) }
            }
        }

        val stickyIntent = context.registerReceiver(receiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        stickyIntent?.let { trySend(parseBatteryState(it)) }

        awaitClose { context.unregisterReceiver(receiver) }
    }.distinctUntilChanged()

    private fun parseBatteryState(intent: Intent): BatteryState {
        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, BatteryManager.BATTERY_STATUS_UNKNOWN)
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        val rawLevel = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, 100)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
        val percentage = ((rawLevel / scale.toFloat()) * 100).toInt().coerceIn(0, 100)

        return BatteryState(
            percentage = percentage,
            isCharging = isCharging
        )
    }
}
