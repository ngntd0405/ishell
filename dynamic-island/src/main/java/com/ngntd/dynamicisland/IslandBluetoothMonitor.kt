package com.ngntd.dynamicisland

import android.Manifest
import android.bluetooth.BluetoothA2dp
import android.bluetooth.BluetoothDevice
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import androidx.annotation.RequiresPermission

internal class IslandBluetoothMonitor(
    private val context: Context,
    private val monitorContext: IslandMonitorContext = IslandMonitorContext.android()
) : IslandMonitor {
    private val receiver = object : BroadcastReceiver() {
        @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
        override fun onReceive(context: Context?, intent: Intent?) {
            val action = intent?.action ?: return
            val device = intent.bluetoothDevice() ?: return
            val battery = intent.getIntExtra("android.bluetooth.device.extra.BATTERY_LEVEL", -1)

            if (
                action == BluetoothDevice.ACTION_ACL_CONNECTED ||
                action == BluetoothA2dp.ACTION_CONNECTION_STATE_CHANGED
            ) {
                monitorContext.dispatchEvent(IslandEvent.OnBluetoothUpdate(device.name ?: "Bluetooth Device", battery))
            }
        }
    }

    override fun start() {
        context.registerReceiver(receiver, IntentFilter().apply {
            addAction(BluetoothDevice.ACTION_ACL_CONNECTED)
            addAction(BluetoothA2dp.ACTION_CONNECTION_STATE_CHANGED)
        })
    }

    override fun stop() {
        try {
            context.unregisterReceiver(receiver)
        } catch (e: Exception) {
            monitorContext.logger.error("DI_ERROR", "Bluetooth monitor stop failed: ${e.message}", e)
        }
    }

    private fun Intent.bluetoothDevice(): BluetoothDevice? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
        } else {
            @Suppress("DEPRECATION")
            getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
        }
    }
}
