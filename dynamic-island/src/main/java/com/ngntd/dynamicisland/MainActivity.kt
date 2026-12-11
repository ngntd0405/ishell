package com.ngntd.dynamicisland

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.ngntd.dynamicisland.ui.theme.Typography as AppTypography


class MainActivity : ComponentActivity() {
    private val requestNotificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (PermissionFlowPolicy.shouldContinueAfterSinglePermissionResult(PermissionGate.Notification, isGranted)) {
                checkPermissionsAndStart()
            } else {
                Toast.makeText(this, "Notification permission is needed for alerts.", Toast.LENGTH_SHORT).show()
            }
        }

    private val requestPhonePermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (PermissionFlowPolicy.shouldContinueAfterSinglePermissionResult(PermissionGate.Phone, isGranted)) {
                checkPermissionsAndStart()
            } else {
                Toast.makeText(this, "Phone permission is needed for call status.", Toast.LENGTH_SHORT).show()
            }
        }

    private val requestBluetoothPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (PermissionFlowPolicy.shouldContinueAfterSinglePermissionResult(PermissionGate.Bluetooth, isGranted)) {
                checkPermissionsAndStart()
            } else {
                Toast.makeText(
                    this,
                    "Nearby devices permission is needed for Bluetooth status.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

    private val requestLocationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { results ->
            if (PermissionFlowPolicy.shouldContinueAfterLocationPermissionResult(results)) {
                checkPermissionsAndStart()
            } else {
                Toast.makeText(this, "Location permission is needed for WiFi details.", Toast.LENGTH_SHORT).show()
            }
        }

    @OptIn(ExperimentalAnimationApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        IslandController.init(this.applicationContext)

        setContent {
            // FIX: Lấy config tổng (isDarkMode nằm trong này)
            val config by IslandController.config.collectAsState()

            // Định nghĩa màu sắc dựa trên state isDarkMode
            val colorScheme = if (config.isDarkMode) darkColorScheme() else lightColorScheme()

            MaterialTheme(colorScheme = colorScheme, typography = AppTypography) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // SỬA Ở ĐÂY: Dùng delegate 'by' và đảm bảo nó nằm ngay trong Surface
                    @Suppress("UNUSED_VALUE")
                    var currentScreen by remember { mutableStateOf("Main") }

                    // Lắng nghe nút Back để quay về Main
                    BackHandler(enabled = currentScreen != "Main") {
                        currentScreen = "Main"
                    }

                    AnimatedContent(
                        targetState = currentScreen, // Đây chính là lệnh 'READ' giá trị
                        transitionSpec = {
                            if (targetState != "Main") {
                                slideInHorizontally { it } + fadeIn() togetherWith slideOutHorizontally { -it } + fadeOut()
                            } else {
                                slideInHorizontally { -it } + fadeIn() togetherWith slideOutHorizontally { it } + fadeOut()
                            }
                        },
                        label = "ScreenTransition"
                    ) { screen ->
                        when (screen) {
                            "Main" -> ModernMainSettingScreen(onNav = { if (currentScreen != it) currentScreen = it })
                            "Features" -> FeatureScreen { if (currentScreen != "Main") currentScreen = "Main" }
                            "Customize" -> ModernCustomizeUIScreen { if (currentScreen != "Main") currentScreen = "Main" }
                            "Optimize" -> OptimizeScreen { if (currentScreen != "Main") currentScreen = "Main" }
                            "AppFilter" -> AppFilterScreen { if (currentScreen != "Main") currentScreen = "Main" }
                            "Dev" -> DevSettingsScreen { if (currentScreen != "Main") currentScreen = "Main" }
                        }
                    }
                }
            }
        }
    }

    @Composable
    fun ModernMainSettingScreen(onNav: (String) -> Unit) {
        val context = LocalContext.current
        val config by IslandController.config.collectAsState()
        val style by IslandController.style.collectAsState()

        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp)
        ) {
            ModernIslandPreviewCard(style = style, config = config)

            Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                SettingsSection("Control Center", "Fast access to the things you tweak most.") {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ControlTile("Features", "Notifications, calls, battery", Color(0xFF64D2FF), Modifier.weight(1f)) {
                            onNav("Features")
                        }
                        ControlTile("Customize", "Shape, width, color", Color(0xFFBF5AF2), Modifier.weight(1f)) {
                            onNav("Customize")
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ControlTile(
                            "App Filter",
                            if (config.filterApps) "Only allowed apps" else "All apps allowed",
                            Color(0xFFFFD60A),
                            Modifier.weight(1f)
                        ) { onNav("AppFilter") }
                        ControlTile("Optimize", "${config.targetFps} FPS target", Color(0xFF32D74B), Modifier.weight(1f)) {
                            onNav("Optimize")
                        }
                    }
                }

                SettingsSection("Quick Toggles") {
                    FeatureItem("Notifications", config.showNotifications) { IslandController.setNotificationsEnabled(it) }
                    FeatureItem("Incoming calls", config.showCalls) { IslandController.setCallsEnabled(it) }
                    FeatureItem("Live Activities", config.enableLiveActivities) { IslandController.setLiveActivitiesEnabled(it) }
                    FeatureItem("Dual Island", config.enableDualIsland) { IslandController.setDualIslandEnabled(it) }
                    FeatureItem("Advanced dual combos", config.enableAdvancedDualCombos) { IslandController.setAdvancedDualCombosEnabled(it) }
                    FeatureItem("Auto hide", config.autoHide) { IslandController.setAutoHideEnabled(it) }
                    FeatureItem("Always show pill", config.alwaysShowPill) { IslandController.setAlwaysShowPill(it) }
                }

                SettingsSection("System", "Maintenance and testing tools.") {
                    UtilityRow("Clear cache", "Remove temporary artwork and cache files") {
                        clearAppCache(context)
                    }
                    UtilityRow("Reset app data", "Return settings to a fresh install", danger = true) {
                        resetAppData(context)
                    }
                    UtilityRow("Dev test panel", "Simulate media, calls, charging and network states") {
                        onNav("Dev")
                    }
                }

                Button(
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    onClick = { checkPermissionsAndStart() },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Activate iShell Dynamic Island Service", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    @Composable
    fun ModernIslandPreviewCard(style: IslandStyle, config: IslandConfig) {
        val pulse by rememberInfiniteTransition(label = "settingsPreview").animateFloat(
            initialValue = 0.98f,
            targetValue = 1.02f,
            animationSpec = infiniteRepeatable(tween(1800), RepeatMode.Reverse),
            label = "settingsPreviewPulse"
        )
        val islandColor = if (style.useSystemColor) MaterialTheme.colorScheme.primary else Color(style.bgColor)

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .padding(16.dp),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp
        ) {
            Box(Modifier.fillMaxSize().padding(20.dp)) {
                Box(
                    Modifier
                        .align(Alignment.TopCenter)
                        .width(style.mediaWidth.dp)
                        .height(style.height.dp)
                        .graphicsLayer { scaleX = pulse; scaleY = pulse }
                        .background(islandColor, RoundedCornerShape((style.height / 2).dp))
                        .border(style.borderWidth.dp, Color(style.borderColor), RoundedCornerShape((style.height / 2).dp))
                )

                Column(Modifier.align(Alignment.BottomStart)) {
                    Text("Dynamic Island", fontWeight = FontWeight.Bold, fontSize = 24.sp)
                    Text(
                        if (config.alwaysShowPill) "Always visible pill" else "Auto-hide island",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MiniMetric("Mini", style.mediaWidth)
                        MiniMetric("Expanded", style.expandedWidth)
                        MiniMetric("Height", style.height)
                    }
                }
            }
        }
    }

    @Composable
    fun ModernCustomizeUIScreen(onBack: () -> Unit) {
        val pos by IslandController.position.collectAsState()
        val style by IslandController.style.collectAsState()
        val context = LocalContext.current

        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text("Customize", style = MaterialTheme.typography.headlineMedium)
            Text("Choose a preset first, then fine tune the numbers.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)

            SettingsSection("Presets") {
                IslandStylePresets.defaults().chunked(2).forEach { rowPresets ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                        rowPresets.forEach { preset ->
                            StylePresetCard(preset, style, Modifier.weight(1f))
                        }
                        if (rowPresets.size == 1) Spacer(Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }

            SettingsSection("Position") {
                MetricSlider("Vertical Y", pos.y, -70f..500f) { IslandController.updatePosition(pos.x, it) }
                MetricSlider("Horizontal X", pos.x, -300f..300f) { IslandController.updatePosition(it, pos.y) }
            }

            SettingsSection("State Sizes", "Expanded media now follows this width setting.") {
                MetricSlider("Idle width", style.idleWidth, 50f..250f) {
                    IslandController.updateStyle(style.copy(idleWidth = it))
                }
                MetricSlider("Mini media width", style.mediaWidth, 150f..360f) {
                    IslandController.updateStyle(style.copy(mediaWidth = it))
                }
                MetricSlider("Expanded media width", style.expandedWidth, 240f..520f) {
                    IslandController.updateStyle(style.copy(expandedWidth = it))
                }
                MetricSlider("Island height", style.height, 25f..60f) {
                    IslandController.updateStyle(style.copy(height = it))
                }
            }

            SettingsSection("Surface") {
                Text("Background color", fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                ColorPicker(selectedColor = Color(style.bgColor)) {
                    IslandController.updateStyle(style.copy(bgColor = it.toArgb()))
                }
                Spacer(Modifier.height(12.dp))
                FloatMetricSlider("Border width", style.borderWidth, 0f..5f) {
                    IslandController.updateStyle(style.copy(borderWidth = it))
                }
                if (style.borderWidth > 0f) {
                    Spacer(Modifier.height(8.dp))
                    Text("Border color", fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    ColorPicker(selectedColor = Color(style.borderColor)) {
                        IslandController.updateStyle(style.copy(borderColor = it.toArgb()))
                    }
                }
                FeatureItem("Use system color", style.useSystemColor) {
                    IslandController.updateStyle(style.copy(useSystemColor = it))
                }
                FeatureItem("Translucent surface", style.isTranslucent) {
                    IslandController.updateStyle(style.copy(isTranslucent = it))
                }
            }

            Button(onClick = { openDeveloperSettings(context) }, modifier = Modifier.fillMaxWidth()) {
                Text("Open Android animation settings")
            }
            Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                Text("Back")
            }
        }
    }

    @Composable
    fun SettingsSection(title: String, subtitle: String? = null, content: @Composable ColumnScope.() -> Unit) {
        Column {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            if (subtitle != null) {
                Spacer(Modifier.height(3.dp))
                Text(
                    subtitle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            }
            Spacer(Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
        }
    }

    @Composable
    fun ControlTile(title: String, subtitle: String, accent: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
        Card(
            modifier = modifier.heightIn(min = 124.dp).clickable(onClick = onClick),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(
                Modifier.fillMaxSize().padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(Modifier.size(28.dp).background(accent, CircleShape))
                Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text(
                    subtitle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
            }
        }
    }

    @Composable
    fun UtilityRow(title: String, subtitle: String, danger: Boolean = false, onClick: () -> Unit) {
        Surface(
            modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
            shape = RoundedCornerShape(14.dp),
            color = if (danger) Color(0xFFFFDAD6) else MaterialTheme.colorScheme.surfaceVariant
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    title,
                    fontWeight = FontWeight.Bold,
                    color = if (danger) Color(0xFF410002) else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    subtitle,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = if (danger) Color(0xFF6D3130) else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    @Composable
    fun MiniMetric(label: String, value: Int) {
        Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
            Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                Text(label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("${value}dp", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }
    }

    @Composable
    fun StylePresetCard(preset: IslandStylePreset, currentStyle: IslandStyle, modifier: Modifier = Modifier) {
        Card(
            modifier = modifier.heightIn(min = 112.dp).clickable {
                IslandController.updateStyle(preset.style.withSurfaceFrom(currentStyle))
            },
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(preset.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(
                    preset.description,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
            }
        }
    }

    @Composable
    fun MetricSlider(label: String, value: Int, range: ClosedFloatingPointRange<Float>, onChange: (Int) -> Unit) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label, fontWeight = FontWeight.SemiBold)
            Text("$value dp", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
        }
        Slider(value = value.toFloat(), onValueChange = { onChange(it.toInt()) }, valueRange = range)
    }

    @Composable
    fun FloatMetricSlider(label: String, value: Float, range: ClosedFloatingPointRange<Float>, onChange: (Float) -> Unit) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label, fontWeight = FontWeight.SemiBold)
            Text("${"%.1f".format(value)} dp", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
        }
        Slider(value = value, onValueChange = onChange, valueRange = range)
    }

    private fun IslandStyle.withSurfaceFrom(currentStyle: IslandStyle): IslandStyle = copy(
        bgColor = currentStyle.bgColor,
        borderColor = currentStyle.borderColor,
        borderWidth = currentStyle.borderWidth,
        useSystemColor = currentStyle.useSystemColor,
        isTranslucent = currentStyle.isTranslucent
    )

    @Composable
    fun IslandPreviewCard() {
        val pulse by rememberInfiniteTransition(label = "").animateFloat(
            initialValue = 0.95f, targetValue = 1.05f,
            animationSpec = infiniteRepeatable(tween(2000), RepeatMode.Reverse), label = ""
        )

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .padding(16.dp),
            shape = RoundedCornerShape(32.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            tonalElevation = 4.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                Box(
                    Modifier
                        .width(150.dp)
                        .height(40.dp)
                        .graphicsLayer { scaleX = pulse; scaleY = pulse }
                        .background(Color.Black, CircleShape)
                )

                Text(
                    "Dynamic Island\nPreview",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 100.dp)
                )
            }
        }
    }

    @Composable
    fun MainSettingScreen(onNav: (String) -> Unit) {
        val context = LocalContext.current
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            IslandPreviewCard()
            Spacer(Modifier.height(10.dp))
            Column(Modifier.padding(horizontal = 20.dp)) {
                NavButton("Quản lý tính năng (Features)") { onNav("Features") }
                Spacer(Modifier.height(10.dp))
                NavButton("Tùy chỉnh giao diện (Customize)") { onNav("Customize") }
                Spacer(Modifier.height(10.dp))
                NavButton("Optimize & Battery") { onNav("Optimize") }
                NavButton("Lọc App thông báo (App Filter)") { onNav("AppFilter") } // DÒNG MỚI THÊM
                NavButton("Cài đặt nhà phát triển (Dev Settings)") { onNav("Dev") } // THÊM DÒNG NÀY
                Spacer(Modifier.height(16.dp))
                Text("Quản trị hệ thống", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(8.dp))

                // Card Dọn Cache
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { clearAppCache(context) },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("🧹", fontSize = 20.sp)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Dọn bộ nhớ đệm", fontWeight = FontWeight.Bold)
                            Text("Xóa file rác, ảnh bìa nhạc tạm thời", fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Card Reset App
                Card(
                    modifier = Modifier.fillMaxWidth().clickable {
                        // Show dialog xác nhận cho chắc
                        resetAppData(context)
                    },
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFDAD6)) // Màu đỏ nhạt cảnh báo
                ) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("⚠️", fontSize = 20.sp)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Xóa toàn bộ dữ liệu", fontWeight = FontWeight.Bold, color = Color(0xFF410002))
                            Text("Đưa app về trạng thái mới cài đặt", fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                }
                Spacer(Modifier.height(40.dp))

                Button(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { checkPermissionsAndStart() },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Kích hoạt Service", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    @Composable
    fun DevGuideDialog(onDismiss: () -> Unit) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Hướng dẫn chỉnh FPS") },
            text = {
                Text(
                    "Sau khi vào Cài đặt nhà phát triển, bạn hãy tìm và chỉnh 3 dòng này về '0.5x' hoặc 'Tắt' để Island mượt nhất:\n\n" +
                            "1. Tỉ lệ hình động của cửa sổ\n" +
                            "2. Tỉ lệ hình động chuyển đổi\n" +
                            "3. Tỉ lệ thời lượng hoạt họa"
                )
            },
            confirmButton = { TextButton(onClick = onDismiss) { Text("Đã hiểu") } }
        )
    }

    @Composable
    fun CustomizeUIScreen(onBack: () -> Unit) {
        val pos by IslandController.position.collectAsState()
        val style by IslandController.style.collectAsState()
        val context = LocalContext.current

        Column(Modifier.padding(20.dp).fillMaxSize().verticalScroll(rememberScrollState())) {
            Text("Customize UI", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(20.dp))

            Text("Vị trí dọc (Y): ${pos.y}")
            Slider(
                value = pos.y.toFloat(),
                onValueChange = { IslandController.updatePosition(pos.x, it.toInt()) },
                valueRange = -70f..500f
            )

            Text("Vị trí ngang (X): ${pos.x}")
            Slider(
                value = pos.x.toFloat(),
                onValueChange = { IslandController.updatePosition(it.toInt(), pos.y) },
                valueRange = -300f..300f
            )

            HorizontalDivider(Modifier.padding(vertical = 10.dp))

            Text("Độ rộng nghỉ: ${style.idleWidth}")
            Slider(
                value = style.idleWidth.toFloat(),
                onValueChange = { IslandController.updateStyle(style.copy(idleWidth = it.toInt())) },
                valueRange = 50f..250f
            )

            Text("Độ rộng nhạc: ${style.mediaWidth}")
            Slider(
                value = style.mediaWidth.toFloat(),
                onValueChange = { IslandController.updateStyle(style.copy(mediaWidth = it.toInt())) },
                valueRange = 150f..350f
            )

            Text("Độ rộng mở rộng: ${style.expandedWidth}")
            Slider(
                value = style.expandedWidth.toFloat(),
                onValueChange = { IslandController.updateStyle(style.copy(expandedWidth = it.toInt())) },
                valueRange = 200f..450f
            )

            Text("Độ dày (Height): ${style.height}")
            Slider(
                value = style.height.toFloat(),
                onValueChange = { IslandController.updateStyle(style.copy(height = it.toInt())) },
                valueRange = 25f..60f
            )

            HorizontalDivider(Modifier.padding(vertical = 10.dp))

            Text("Màu nền Dynamic Island")
            ColorPicker(selectedColor = Color(style.bgColor)) {
                IslandController.updateStyle(
                    style.copy(
                        bgColor = it.toArgb()
                    )
                )
            }

            Spacer(Modifier.height(10.dp))
            Text("Độ dày viền: ${"%.1f".format(style.borderWidth)} dp")
            Slider(
                value = style.borderWidth,
                onValueChange = { IslandController.updateStyle(style.copy(borderWidth = it)) },
                valueRange = 0f..5f
            )

            if (style.borderWidth > 0) {
                Text("Màu viền")
                ColorPicker(selectedColor = Color(style.borderColor)) {
                    IslandController.updateStyle(
                        style.copy(borderColor = it.toArgb())
                    )
                }
            }

            Text("Chế độ màu sắc:", fontWeight = FontWeight.Bold)
            FeatureItem("Dùng màu hệ thống (Material You)", style.useSystemColor) {
                IslandController.updateStyle(style.copy(useSystemColor = it))
            }
            FeatureItem("Trong suốt (Translucent)", style.isTranslucent) {
                IslandController.updateStyle(style.copy(isTranslucent = it))
            }

            Spacer(Modifier.height(20.dp))
            Button(
                onClick = { openDeveloperSettings(context) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Chỉnh Tỉ lệ hình động (Dev Settings)")
            }
            Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Quay lại") }
        }
    }

    fun openDeveloperSettings(context: Context) {
        try {
            val intent = Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "Không tìm thấy Cài đặt nhà phát triển", Toast.LENGTH_SHORT)
                .show()
        }
    }

    @Composable
    fun FeatureScreen(onBack: () -> Unit) {
        val config by IslandController.config.collectAsState()

        Column(Modifier.fillMaxSize().padding(20.dp)) {
            // 1. HEADER (Cố định ở trên)
            Text("Quản lý tính năng", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(16.dp))

            // 2. DANH SÁCH TÍNH NĂNG (Có thể lướt được)
            Column(
                modifier = Modifier
                    .weight(1f) // Chiếm toàn bộ khoảng trống ở giữa
                    .verticalScroll(rememberScrollState()) // THÊM CÁI NÀY ĐỂ LƯỚT
            ) {
                FeatureItem("Thông báo tin nhắn", config.showNotifications) {
                    IslandController.setNotificationsEnabled(it)
                }
                FeatureItem("Cuộc gọi đến", config.showCalls) {
                    IslandController.setCallsEnabled(it)
                }
                FeatureItem("Sạc pin", config.showCharging) {
                    IslandController.setChargingEnabled(it)
                }
                FeatureItem("Kết nối WiFi/Âm thanh", config.showWiFi) {
                    IslandController.setWiFiEnabled(it)
                }
                FeatureItem("Kết nối Bluetooth", config.showBluetooth) {
                    IslandController.setBluetoothEnabled(it)
                }
                FeatureItem("Ghi âm & Quay màn hình", config.showRecording) {
                    IslandController.setRecordingEnabled(it)
                }
                FeatureItem("Cảnh báo pin yếu", config.showLowBattery) {
                    IslandController.setLowBatteryEnabled(it)
                }
                FeatureItem("Chế độ Chuông/Im lặng", config.showSoundMode) {
                    IslandController.setSoundModeEnabled(it)
                }
                FeatureItem("Trạng thái đèn pin (On/Off)", config.showFlashlight) {
                    IslandController.setFlashlightEnabled(it)
                }

                HorizontalDivider(Modifier.padding(vertical = 12.dp))
                Text("Live Activities", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))

                FeatureItem("Live Activities", config.enableLiveActivities) {
                    IslandController.setLiveActivitiesEnabled(it)
                }
                FeatureItem("Media Live Activities", config.enableMediaLiveActivities) {
                    IslandController.setMediaLiveActivitiesEnabled(it)
                }
                FeatureItem("Progress Live Activities", config.enableProgressLiveActivities) {
                    IslandController.setProgressLiveActivitiesEnabled(it)
                }
                FeatureItem("Timer & Recording Live Activities", config.enableTimerRecordingLiveActivities) {
                    IslandController.setTimerRecordingLiveActivitiesEnabled(it)
                }

                HorizontalDivider(Modifier.padding(vertical = 12.dp))
                Text("Tùy chỉnh hệ thống", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))

                FeatureItem("Tự động ẩn sau vài giây", config.autoHide) {
                    IslandController.setAutoHideEnabled(it)
                }
                FeatureItem("Luôn hiện viên thuốc rỗng", config.alwaysShowPill) {
                    IslandController.setAlwaysShowPill(it)
                }
                FeatureItem("Dual Island", config.enableDualIsland) {
                    IslandController.setDualIslandEnabled(it)
                }
                FeatureItem("Advanced dual combos", config.enableAdvancedDualCombos) {
                    IslandController.setAdvancedDualCombosEnabled(it)
                }
            }

            // 3. NÚT QUAY LẠI (Luôn dính chặt ở dưới đáy)
            Spacer(Modifier.height(16.dp))
            Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                Text("Quay lại")
            }
        }
    }

    @Composable
    fun ColorPicker(selectedColor: Color, onColorSelected: (Color) -> Unit) {
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            presetColors.forEach { color ->
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(color, CircleShape)
                        .border(
                            2.dp,
                            if (color == selectedColor) Color.Yellow else Color.Gray,
                            CircleShape
                        )
                        .clickable { onColorSelected(color) }
                )
            }
        }
    }

    @Composable
    fun NavButton(text: String, onClick: () -> Unit) {
        Button(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
            )
        ) {
            // Sửa lỗi cảnh báo Icons.Default.ArrowForward bị deprecated
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = text,
                    modifier = Modifier.weight(1f),
                    fontWeight = FontWeight.SemiBold
                )
                Icon(Icons.AutoMirrored.Filled.ArrowForward, null)
            }
        }
    }

    @Composable
    fun FeatureItem(label: String, state: Boolean, onToggle: (Boolean) -> Unit) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 64.dp)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = label,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 21.sp
                )
                Switch(checked = state, onCheckedChange = onToggle)
            }
        }
    }

    @Composable
    fun AppFilterScreen(onBack: () -> Unit) {
        val config by IslandController.config.collectAsState()
        val context = LocalContext.current

        // Load app ngầm để không bị giật UI
        var installedApps by remember { mutableStateOf<List<AppInfo>>(emptyList()) }
        LaunchedEffect(Unit) {
            // Dùng withContext để chuyển sang luồng IO, load app xong nó tự về Main Thread
            installedApps = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                getInstalledApps(context)
            }
        }

        Column(Modifier.fillMaxSize()) {
            Row(
                Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Back",
                    modifier = Modifier.graphicsLayer { rotationZ = 180f }.clickable { onBack() }
                        .size(44.dp)
                        .padding(10.dp)
                )
                Text(
                    "Quản lý thông báo",
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.weight(1f)
                )
            }

            Column(Modifier.padding(horizontal = 20.dp)) {
                Text(
                    "Bật tính năng này để chỉ hiện thông báo trên Island từ những App bạn cho phép.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
                Spacer(Modifier.height(10.dp))

                // Nút Switch tổng
                FeatureItem("Chỉ nhận App chỉ định", config.filterApps) { isEnabled ->
                    IslandController.setAppFilterEnabled(isEnabled)
                }
            }

            HorizontalDivider(Modifier.padding(vertical = 10.dp))

            if (config.filterApps) {
                if (installedApps.isEmpty()) {
                    Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
                } else {
                    // Danh sách App hiển thị mượt mà
                    androidx.compose.foundation.lazy.LazyColumn(
                        Modifier.fillMaxSize().padding(horizontal = 20.dp)
                    ) {
                        items(installedApps.size) { index ->
                            val app = installedApps[index]
                            val isAllowed = config.allowedApps.contains(app.packageName)

                            Row(
                                Modifier.fillMaxWidth().padding(vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                DrawableImage(app.icon, Modifier.size(40.dp))
                                Spacer(Modifier.width(16.dp))
                                Text(
                                    app.name,
                                    Modifier.weight(1f),
                                    fontWeight = FontWeight.SemiBold
                                )
                                Switch(checked = isAllowed, onCheckedChange = { checked ->
                                    IslandController.toggleAppPermission(app.packageName, checked)
                                })
                            }
                        }
                    }
                }
            } else {
                Box(Modifier.fillMaxSize(), Alignment.Center) {
                    Text("Đang hiển thị thông báo cho TẤT CẢ ứng dụng", color = Color.Gray)
                }
            }
        }
    }

    @Composable
    fun DevSettingsScreen(onBack: () -> Unit) {
        val context = LocalContext.current
        val config by IslandController.config.collectAsState()

        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Back",
                    modifier = Modifier
                        .graphicsLayer { rotationZ = 180f }
                        .clickable { onBack() }
                        .padding(end = 16.dp)
                )
                Text("Dev Settings", style = MaterialTheme.typography.headlineMedium)
            }

            DevTestPanel(
                onNotificationTest = {
                    IslandController.onEvent(DevTestEventFactory.notificationEvent())
                    Toast.makeText(context, "Notification test sent", Toast.LENGTH_SHORT).show()
                },
                onScenarioTest = { scenario ->
                    IslandController.onEvent(DevTestEventFactory.eventFor(scenario))
                    Toast.makeText(context, "${scenario.label} test sent", Toast.LENGTH_SHORT).show()
                },
                onResetIsland = {
                    IslandController.onEvent(IslandEvent.OnAutoDismiss)
                    Toast.makeText(context, "Island reset", Toast.LENGTH_SHORT).show()
                },
                showPerformanceOverlay = config.showPerformanceOverlay,
                onPerformanceOverlayChange = { enabled ->
                    IslandController.setPerformanceOverlayEnabled(enabled)
                },
                modifier = Modifier.padding(horizontal = 20.dp)
            )

            Spacer(Modifier.height(20.dp))
            Button(
                onClick = onBack,
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .fillMaxWidth()
            ) {
                Text("Back")
            }
        }
    }

    @Composable
    fun OptimizeScreen(onBack: () -> Unit) {
        // FIX: Lấy config tổng
        val config by IslandController.config.collectAsState()
        var showDialog by remember { mutableStateOf(false) }
        val context = LocalContext.current

        Column(
            Modifier
                .padding(20.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Optimize & Battery", style = MaterialTheme.typography.headlineMedium)

            // FIX: Truy cập thông qua biến config
            FeatureItem("Dark Mode", config.isDarkMode) {
                IslandController.setDarkModeEnabled(it)
            }

            Text("Target FPS", fontWeight = FontWeight.SemiBold)
            Text("${config.targetFps} frames per second", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
            Slider(
                value = config.targetFps.toFloat(),
                onValueChange = { fps -> IslandController.setTargetFps(fps.toInt()) },
                valueRange = 30f..60f,
                steps = 2
            )
            Text("Thấp hơn = tiết kiệm pin hơn", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

            Button(
                onClick = { (context as? MainActivity)?.openDeveloperSettings(context) },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Chỉnh Tỉ lệ hình động (Dev Settings)") }

            if (showDialog) DevGuideDialog(onDismiss = { showDialog = false })

            Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Quay lại") }
        }
    }

    private fun checkPermissionsAndStart() {
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.READ_PHONE_STATE
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPhonePermissionLauncher.launch(Manifest.permission.READ_PHONE_STATE)
            return
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                return
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.BLUETOOTH_CONNECT
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestBluetoothPermissionLauncher.launch(Manifest.permission.BLUETOOTH_CONNECT)
                return
            }
        }
        if (IslandController.config.value.showWiFi && !hasAnyLocationPermission()) {
            requestLocationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.ACCESS_FINE_LOCATION
                )
            )
            return
        }
        if (!isAccessibilityServiceEnabled()) {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            Toast.makeText(this, "Enable iShell Dynamic Island Service.", Toast.LENGTH_LONG).show()
            return
        }
        val listeners = Settings.Secure.getString(contentResolver, "enabled_notification_listeners")
        if (listeners == null || !listeners.contains(packageName)) {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
            return
        }
        Toast.makeText(this, "Tất cả quyền đã được cấp! DI đang chạy ngầm.", Toast.LENGTH_SHORT)
            .show()
    }

    private fun hasAnyLocationPermission(): Boolean {
        val fineGranted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fineGranted || coarseGranted
    }

    private fun isAccessibilityServiceEnabled(): Boolean {
        val serviceId = "$packageName/${IslandService::class.java.canonicalName}"
        val enabledServices = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        )
        return enabledServices?.contains(serviceId) == true
    }
}

