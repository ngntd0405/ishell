package com.ngntd.dynamicisland

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.Network
import android.net.wifi.WifiManager
import androidx.core.content.ContextCompat

internal class IslandConnectivityMonitor(
    private val context: Context,
    private val monitorContext: IslandMonitorContext = IslandMonitorContext.android()
) : IslandMonitor {
    private var networkCallback: ConnectivityManager.NetworkCallback? = null
    private var isFirstWifiTrigger = true

    override fun start() {
        try {
            val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager

            networkCallback = object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    if (isFirstWifiTrigger) {
                        isFirstWifiTrigger = false
                        return
                    }

                    monitorContext.dispatchEvent(IslandEvent.OnWifiConnected(readSsid(wifiManager)))
                }
            }

            connectivityManager.registerDefaultNetworkCallback(networkCallback!!)
        } catch (e: Exception) {
            monitorContext.logger.error("DI_ERROR", "Loi setup network monitor: ${e.message}", e)
        }
    }

    override fun stop() {
        val callback = networkCallback ?: return
        try {
            val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            connectivityManager.unregisterNetworkCallback(callback)
        } catch (_: Exception) {
        } finally {
            networkCallback = null
        }
    }

    private fun readSsid(wifiManager: WifiManager): String {
        val hasFineLocation = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasFineLocation) return "WiFi"

        return try {
            @Suppress("DEPRECATION")
            val info = wifiManager.connectionInfo
            info?.ssid
                ?.takeIf { it != "<unknown ssid>" }
                ?.replace("\"", "")
                ?: "WiFi"
        } catch (e: Exception) {
            monitorContext.logger.error("DI_DEBUG", "Khong lay duoc SSID: ${e.message}", e)
            "WiFi"
        }
    }
}
