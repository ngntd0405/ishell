package com.ngntd.dynamicisland

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import androidx.compose.ui.graphics.Color
import androidx.core.app.NotificationCompat
import androidx.core.net.toUri

val presetColors = listOf(
    Color.Black,
    Color.DarkGray,
    Color.Red,
    Color.Blue,
    Color(0xFF006400),
    Color.Magenta,
    Color(0xFF6200EE)
)

data class AppInfo(
    val name: String,
    val packageName: String,
    val icon: android.graphics.drawable.Drawable
)

fun getInstalledApps(context: Context): List<AppInfo> {
    val packageManager = context.packageManager
    val launcherIntent = Intent(Intent.ACTION_MAIN, null).apply {
        addCategory(Intent.CATEGORY_LAUNCHER)
    }

    val resolveInfoList = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        packageManager.queryIntentActivities(launcherIntent, PackageManager.ResolveInfoFlags.of(0L))
    } else {
        @Suppress("DEPRECATION")
        packageManager.queryIntentActivities(launcherIntent, 0)
    }

    return resolveInfoList.mapNotNull { resolveInfo ->
        try {
            AppInfo(
                name = resolveInfo.loadLabel(packageManager).toString(),
                packageName = resolveInfo.activityInfo.packageName,
                icon = resolveInfo.loadIcon(packageManager)
            )
        } catch (_: Exception) {
            null
        }
    }.distinctBy { it.packageName }.sortedBy { it.name }
}

fun sendTestNotification(context: Context) {
    Log.d("DI_DEBUG", "sendTestNotification called")
    val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    val channelId = "dev_test_channel_v3"

    val channel = NotificationChannel(channelId, "Dev Test", NotificationManager.IMPORTANCE_HIGH).apply {
        description = "Used to test Dynamic Island"
    }
    notificationManager.createNotificationChannel(channel)

    val randomId = (System.currentTimeMillis() % 100000).toInt()
    val notification = NotificationCompat.Builder(context, channelId)
        .setSmallIcon(R.drawable.ic_launcher_foreground)
        .setContentTitle("Test $randomId")
        .setContentText("Check UI Island - $randomId")
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setAutoCancel(true)
        .build()

    notificationManager.notify(randomId, notification)
}

fun clearAppCache(context: Context) {
    try {
        context.cacheDir.deleteRecursively()
        Toast.makeText(context, "Cache cleared.", Toast.LENGTH_SHORT).show()
    } catch (_: Exception) {
        Toast.makeText(context, "Could not clear cache.", Toast.LENGTH_SHORT).show()
    }
}

fun resetAppData(context: Context) {
    try {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = "package:${context.packageName}".toUri()
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        Toast.makeText(context, "Open Storage, then clear app data.", Toast.LENGTH_LONG).show()
    } catch (_: Exception) {
        Toast.makeText(context, "Could not open app settings.", Toast.LENGTH_SHORT).show()
    }
}
