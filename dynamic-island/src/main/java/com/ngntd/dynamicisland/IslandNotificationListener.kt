package com.ngntd.dynamicisland

import android.app.Notification
import android.app.PendingIntent
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log

class IslandNotificationListener : NotificationListenerService() {
    private val TAG = "DI_DEBUG"
    private val recorderKeywords = listOf("recording", "ghi màn hình", "screen record", "quay màn hình", "screen capture")
    private val callPackages = listOf("dialer", "telephony", "incallui", "phone", "com.sh.smart", "com.transsion", "zalo", "messenger")

    @Volatile private var lastNotifTime = 0L

    override fun onListenerConnected() {
        super.onListenerConnected()
        Log.d("DI_DEBUG", "🔥🔥🔥 LISTENER ĐÃ CHÍNH THỨC KẾT NỐI VỚI HỆ THỐNG!!! 🔥🔥🔥")
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        Log.d("DI_DEBUG", "HỆ THỐNG VỪA BÁO CÓ THÔNG BÁO MỚI!!!")
        sbn?.let {
            val pkg = it.packageName.lowercase()
            val isSelf = pkg == packageName // KIỂM TRA THÔNG BÁO TỪ CHÍNH APP MÌNH
            val isCallPkg = callPackages.any { p -> pkg.contains(p) }

            val currentTime = System.currentTimeMillis()
            // Bỏ qua lọc spam nếu là chính mình (isSelf) hoặc cuộc gọi
            if (!isSelf && !isCallPkg && currentTime - lastNotifTime < 300) return
            lastNotifTime = currentTime

            val notif = it.notification
            val extras = notif.extras
            val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.lowercase() ?: ""
            val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.lowercase() ?: ""

            // 1. XỬ LÝ GHI ÂM (Thêm !isSelf để thông báo Test không bị nhận nhầm là Ghi âm)
            val isRecorderApp = !isSelf && (pkg.contains("recorder") || pkg.contains("record") ||
                    pkg.contains("ghi am") || recorderKeywords.any { k -> pkg.contains(k) })

            if (isRecorderApp) {
                var isActuallyPaused = false
                if (notif.flags and Notification.FLAG_ONGOING_EVENT == 0) {
                    IslandController.updateConfig { it.copy(isRecording = false, isMicPaused = false) }
                    return
                }

                val actions = notif.actions
                if (actions != null) {
                    for (action in actions) {
                        val btnText = action.title.toString().lowercase()
                        if (btnText == "ghi âm" || btnText.contains("tiếp tục") || btnText.contains("resume")) isActuallyPaused = true
                        if (btnText.contains("tạm dừng") || btnText.contains("pause")) isActuallyPaused = false
                    }
                }

                IslandController.updateConfig { c ->
                    if (c.isRecording && c.isMicPaused == isActuallyPaused) return@updateConfig c
                    c.copy(isRecording = true, isMicPaused = isActuallyPaused)
                }
                return
            }

            // 2. PHÁT HIỆN CUỘC GỌI (GIỮ NGUYÊN BẢN GỐC CỦA BÁC)
            val isCallCategory = notif.category == Notification.CATEGORY_CALL
            val isCallTitle = title.contains("cuộc gọi") || title.contains("incoming") || title.contains("đang gọi") || title.contains("ongoing")
            val hasChronometer = extras.getBoolean(Notification.EXTRA_SHOW_CHRONOMETER, false)

            val isCallEndText = title.contains("kết thúc") || text.contains("kết thúc") ||
                    title.contains("bỏ lỡ") || text.contains("bỏ lỡ") ||
                    title.contains("missed") || title.contains("ended")

            if (isCallPkg && isCallEndText) {
                IslandController.onEvent(IslandEvent.OnCallEnded)
                return
            }

            if (isCallPkg || isCallCategory || isCallTitle) {
                val actions = notif.actions
                var ans: PendingIntent? = null
                var dec: PendingIntent? = null

                actions?.forEach { action ->
                    val actionTitle = action.title.toString().lowercase()
                    if (actionTitle.contains("nghe") || actionTitle.contains("answer") || actionTitle.contains("accept") || actionTitle.contains("trả lời")) ans = action.actionIntent
                    if (actionTitle.contains("từ chối") || actionTitle.contains("decline") || actionTitle.contains("reject") || actionTitle.contains("hang") || actionTitle.contains("kết thúc")) dec = action.actionIntent
                }

                if (ans != null && dec != null) {
                    IslandController.onEvent(IslandEvent.OnCallIncoming(
                        name = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString() ?: "Unknown",
                        number = "",
                        answer = ans,
                        decline = dec,
                        contentIntent = notif.contentIntent
                    ))
                    return
                }

                if ((dec != null) || hasChronometer || text.contains("đang đàm thoại") || text.contains("ongoing")) {
                    val exactStartTime = if (notif.`when` > 0) notif.`when` else System.currentTimeMillis()
                    IslandController.onEvent(IslandEvent.OnCallOngoing(exactStartTime))
                    return
                }
            }

            // 3. THÔNG BÁO THƯỜNG (ZALO MESSAGE, NOTI KHÁC, VÀ BANNER TEST)
            // Nếu là isSelf thì không bị return bởi it.isOngoing
            val progress = extras.getInt(Notification.EXTRA_PROGRESS, 0)
            val progressMax = extras.getInt(Notification.EXTRA_PROGRESS_MAX, 0)
            val progressIndeterminate = extras.getBoolean(Notification.EXTRA_PROGRESS_INDETERMINATE, false)
            if (progressMax > 0 || progressIndeterminate) {
                val liveConfig = IslandController.config.value
                if (liveConfig.filterApps && !isSelf && !liveConfig.allowedApps.contains(pkg)) return

                val appInfo = try {
                    packageManager.getApplicationInfo(pkg, 0)
                } catch (_: Exception) {
                    null
                }
                val liveActivity = LiveActivityNotificationMapper.from(
                    LiveActivityNotificationData(
                        packageName = pkg,
                        notificationId = it.id,
                        appName = appInfo?.let { info -> packageManager.getApplicationLabel(info).toString() } ?: pkg,
                        title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString() ?: "",
                        text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: "",
                        progress = progress,
                        progressMax = progressMax,
                        progressIndeterminate = progressIndeterminate,
                        isOngoing = it.isOngoing,
                        postedAtMs = notif.`when`,
                        icon = appInfo?.let { info -> packageManager.getApplicationIcon(info) },
                        contentIntent = notif.contentIntent
                    )
                )
                if (liveActivity != null) {
                    IslandController.onEvent(IslandEvent.OnLiveActivityUpdate(liveActivity))
                    return
                }
            }

            if (!isSelf && it.isOngoing) return

            if (pkg.contains("zalo") && (title.contains("cuộc gọi") || text.contains("đang đàm thoại"))) return
            if (title.isEmpty() || (title + text).contains("bong bóng chat")) return

            // BỘ LỌC APP (Duyệt cho isSelf)
            val config = IslandController.config.value
            if (config.filterApps && !isSelf) {
                if (!config.allowedApps.contains(pkg)) return
            }

            // LẤY ICON VÀ GỬI LÊN ISLAND
            val appIcon = try {
                val appInfo = packageManager.getApplicationInfo(pkg, 0)
                packageManager.getApplicationIcon(appInfo)
            } catch (e: Exception) { null }

            val contentIntent = notif.contentIntent

            Log.d("DI_DEBUG", "=> Island nhận thông báo: $title từ $pkg")
            IslandController.onEvent(IslandEvent.OnNotificationPosted(appIcon, pkg, title, text, contentIntent))
        }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        val pkg = sbn?.packageName?.lowercase() ?: ""
        sbn?.let {
            IslandController.onEvent(IslandEvent.OnLiveActivityEnded("notification:$pkg:${it.id}"))
        }

        // Kiểm tra xem có phải app Ghi âm/Quay màn hình vừa bị tắt thông báo không
        val isRecorderApp = pkg.contains("recorder") || pkg.contains("record") ||
                pkg.contains("ghi am") || recorderKeywords.any { k -> pkg.contains(k) }

        if (isRecorderApp) {
            // Lệnh dập tắt ngay lập tức: Gỡ hết cờ recording và mic
            IslandController.updateConfig { it.copy(isRecording = false, isMicActive = false, isMicPaused = false) }
        }

        // Logic tắt cuộc gọi cũ của bác
        if (callPackages.any { p -> pkg.contains(p) }) {
            IslandController.onEvent(IslandEvent.OnCallEnded)
        }
    }

}
