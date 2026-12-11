package com.ngntd.dynamicisland

import android.annotation.SuppressLint
import android.content.Intent
import android.provider.Settings
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService

class IslandTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        updateTile()
    }

    private fun updateTile() {
        val tile = qsTile ?: return
        val isServiceRunning = IslandService.instance != null

        // Trạng thái nút: Sáng (Active) nếu đang chạy, Tối (Inactive) nếu đang tắt
        tile.state = if (isServiceRunning) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.label = "Dynamic Island"
        tile.updateTile()
    }

    @SuppressLint("StartActivityAndCollapseDeprecated")
    override fun onClick() {
        super.onClick()

        // 1. Kiểm tra xem người dùng đã BẬT quyền Accessibility cho App chưa
        val isPermissionEnabled = isAccessibilityServiceEnabled()

        if (!isPermissionEnabled) {
            // NẾU CHƯA BẬT QUYỀN: Mở thẳng trang cài đặt quyền cho người dùng
            val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            // Đóng thanh thông báo và mở cài đặt
            @Suppress("DEPRECATION")
            startActivityAndCollapse(intent)
            return
        }

        // 2. NẾU ĐÃ CÓ QUYỀN: Xử lý Bật/Tắt
        if (IslandService.instance != null) {
            // Đang chạy -> Tắt đi
            IslandService.stop()
        } else {
            // Nếu bác muốn "Bật" lại service từ đây:
            // Lưu ý: Android không cho phép app tự "Bật" Accessibility Service vì bảo mật.
            // Nhưng bác đã mở trang Accessibility ở trên rồi, nên trường hợp này
            // thường là người dùng bấm để TẮT khi nó đang chạy thôi.
        }

        updateTile()
    }

    // Hàm kiểm tra xem quyền Accessibility đã được bật chưa
    private fun isAccessibilityServiceEnabled(): Boolean {
        val serviceId = "${packageName}/${IslandService::class.java.canonicalName}"
        val enabledServices = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        )
        return enabledServices?.contains(serviceId) == true
    }
}