package com.ngntd.dynamicisland

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import android.util.Log
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import com.ngntd.liveactivity.model.LiveActivityType as CoreLiveActivityType
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

// --- FONT & STYLE ---
// System fonts keep the repository free of proprietary typefaces.
// To use a custom typeface, add it under res/font and replace these families.
val IslandFontBold: FontFamily = FontFamily.SansSerif
val IslandEmojiFont: FontFamily = FontFamily.Default

@SuppressLint("DefaultLocale")
fun formatTime(ms: Long): String {
    if (ms < 0) return "0:00"
    val totalSeconds = ms / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format("%d:%02d", minutes, seconds)
}

@Composable
fun RealWaveform(color: Color) {
    val transition = rememberInfiniteTransition(label = "waveform")

    // 1. Táº O 1 PHASE DUY NHáº¤T (Cháº¡y vÃ²ng trÃ²n tá»« 0 Ä‘áº¿n 2Ï€)
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )
    @Composable
    fun Bar(speed: Float, offset: Float, minH: Float, maxH: Float) {
        Box(
            Modifier
                .padding(horizontal = 1.5.dp)
                .width(3.2.dp)
                .fillMaxHeight() // Chiáº¿m chiá»u cao tá»‘i Ä‘a cá»§a Row
                // 2. Äá»ŒC PHASE BÃŠN TRONG GRAPHICS LAYER Äá»‚ Ã‰P CHáº Y TRÃŠN GPU
                .graphicsLayer {
                    // DÃ¹ng hÃ m SIN Ä‘á»ƒ táº¡o dao Ä‘á»™ng mÆ°á»£t nhÆ° FastOutSlowInEasing
                    val sine = kotlin.math.sin(phase * speed + offset)
                    val progress = (sine + 1f) / 2f // ÄÆ°a vá» tá»· lá»‡ 0 -> 1

                    scaleY = minH + (maxH - minH) * progress // Co dÃ£n theo trá»¥c Y
                    transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 0.5f) // Co dÃ£n tá»« tÃ¢m
                }
                .background(color, RoundedCornerShape(50))
        )
    }

    Row(
        modifier = Modifier.height(18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        // Tham sá»‘: Tá»‘c Ä‘á»™ (Speed), Äá»™ lá»‡ch pha (Offset), Min, Max
        Bar(speed = 5.0f, offset = 0f, minH = 0.3f, maxH = 0.8f)
        Bar(speed = 6.6f, offset = 1f, minH = 0.2f, maxH = 1.0f)
        Bar(speed = 4.4f, offset = 2f, minH = 0.4f, maxH = 0.9f)
        Bar(speed = 5.7f, offset = 3f, minH = 0.2f, maxH = 0.7f)
        Bar(speed = 4.0f, offset = 4f, minH = 0.3f, maxH = 0.85f)
    }
}

@Composable
fun CallTimerView(startTime: Long, isActive: Boolean = true) {
    var elapsed by remember(startTime) {
        mutableLongStateOf((System.currentTimeMillis() - startTime).coerceAtLeast(0L))
    }
    LaunchedEffect(startTime, isActive) {
        if (isActive) {
            while (true) {
                elapsed = (System.currentTimeMillis() - startTime).coerceAtLeast(0L)
                delay(1000)
            }
        }
    }
    Text(text = formatTime(elapsed), color = Color(0xFF32D74B), fontFamily = IslandFontBold, fontSize = 14.sp)
}

@Composable
fun BatteryIcon(percent: Int, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(22.dp).height(11.dp).border(1.dp, color.copy(0.5f), RoundedCornerShape(2.5.dp)).padding(1.5.dp)) {
            val w by animateFloatAsState(percent / 100f, tween(1000), label = "")
            Box(Modifier.fillMaxHeight().fillMaxWidth(w).background(color, RoundedCornerShape(1.dp)))
        }
        Box(Modifier.size(1.5.dp, 4.dp).background(color.copy(0.5f), RoundedCornerShape(topEnd = 1.dp, bottomEnd = 1.dp)))
    }
}

fun String.toDomain(): String {
    return try {
        val uri = this.toUri()
        uri.host ?: this // Láº¥y tÃªn miá»n, náº¿u khÃ´ng pháº£i URL thÃ¬ giá»¯ nguyÃªn
    } catch (_: Exception) { this }
}
@OptIn(ExperimentalAnimationApi::class)
@Composable
fun DynamicIslandUI(
    stateFlow: StateFlow<IslandState>,
    overlayVisibility: StateFlow<Boolean>,
    onEvent: (IslandEvent) -> Unit
) {
    val state by stateFlow.collectAsState()
    val isOverlayVisible by overlayVisibility.collectAsState()
    val style by IslandController.style.collectAsState()

    // FIX: Láº¥y toÃ n bá»™ tráº¡ng thÃ¡i há»‡ thá»‘ng tá»« `config` gá»™p 1 láº§n duy nháº¥t (Giáº£m Recomposition)
    val config by IslandController.config.collectAsState()

    if (config.isLandscape) return

    var previousState by remember { mutableStateOf<IslandState?>(null) }
    val previousForTransition = previousState
    LaunchedEffect(state) {
        previousState = state
    }


    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val expandedWidthValue = IslandLayoutMetrics.expandedMediaWidthDp(
        configuredWidth = style.expandedWidth,
        screenWidth = configuration.screenWidthDp
    )
    val expandedWidth = expandedWidthValue.dp
    val expandedHeight = IslandLayoutMetrics.expandedMediaHeightDp(expandedWidthValue).dp
    val incomingCallWidth = IslandLayoutMetrics.incomingCallWidthDp(configuration.screenWidthDp).dp
    val hiddenIdleTarget = state is IslandState.Idle && !config.alwaysShowPill
    val idleWidth = IslandLayoutMetrics.idleWidthDp(style.idleWidth, config.alwaysShowPill).dp
    val idleHeight = IslandLayoutMetrics.idleHeightDp(style.height, config.alwaysShowPill).dp
    val maxW = style.expandedWidth.dp

    remember {
        spring<Dp>(
            dampingRatio = IslandAnimationTokens.PositionSpringDamping,
            stiffness = IslandAnimationTokens.PositionSpringStiffness
        )
    }
    // 1. LÃ² xo cho kÃ­ch thÆ°á»›c (Width/Height) -> Äá»™ náº£y cao (0.55), hÆ¡i má»m (250f) Ä‘á»ƒ táº¡o cáº£m giÃ¡c káº¹o dáº»o
    val sizeSpringSpec = remember {
        spring<Dp>(
            dampingRatio = IslandAnimationTokens.SizeSpringDamping,
            stiffness = IslandAnimationTokens.SizeSpringStiffness
        )
    }

    // 2. LÃ² xo cho bo gÃ³c -> Náº£y Ã­t hÆ¡n má»™t chÃºt Ä‘á»ƒ gÃ³c khÃ´ng bá»‹ mÃ©o
    val cornerSpring = remember {
        spring<Float>(
            dampingRatio = IslandAnimationTokens.CornerSpringDamping,
            stiffness = IslandAnimationTokens.CornerSpringStiffness
        )
    }

    val scaleAnim = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current


    val width by animateDpAsState(targetValue = when(val s = state) {
        is IslandState.Dual -> 220.dp // DÃ¹ng táº¡m 220dp cho box cha
        is IslandState.Flashlight -> 180.dp // Nhá» gá»n tinh táº¿
        is IslandState.MagSafeCharging -> 260.dp
        is IslandState.Recording -> 220.dp // Nhá» gá»n vá»«a Ä‘á»§ hiá»‡n cháº¥m vÃ  giá»
        is IslandState.Idle -> idleWidth
        is IslandState.Media -> style.mediaWidth.dp
        is IslandState.Notification,
        is IslandState.Wifi,
        is IslandState.Clipboard,
        is IslandState.Bluetooth -> 360.dp // Äá»’NG Bá»˜ CHIá»€U Rá»˜NG
        is IslandState.SystemStatus -> {
            when {
                s.message.contains("Silent", ignoreCase = true) -> 210.dp
                s.message.contains("Vibrate", ignoreCase = true) -> 210.dp // ðŸ‘ˆ thÃªm dÃ²ng nÃ y
                else -> 170.dp
            }
        }
        is IslandState.MediaExpanded -> expandedWidth
        is IslandState.LiveActivityCompact -> when (s.activity.type) {
            CoreLiveActivityType.Music -> style.mediaWidth.dp
            CoreLiveActivityType.Download,
            CoreLiveActivityType.Timer -> 260.dp
            CoreLiveActivityType.Charging -> 240.dp
        }
        is IslandState.LiveActivityExpanded -> expandedWidth
        is IslandState.IncomingCall -> incomingCallWidth
        is IslandState.Charging, is IslandState.VolumeChange, is IslandState.Bluetooth -> 220.dp
        else -> maxW
    }, sizeSpringSpec, label = "w") // DÃ¹ng sizeSpringSpec á»Ÿ Ä‘Ã¢y

    val height by animateDpAsState(targetValue = when(state) {
        is IslandState.Dual -> style.height.dp
        is IslandState.MagSafeCharging -> 260.dp // Biáº¿n thÃ nh hÃ¬nh vuÃ´ng (sau Ä‘Ã³ bo gÃ³c thÃ nh trÃ²n)
        is IslandState.MediaExpanded -> expandedHeight
        is IslandState.LiveActivityExpanded -> expandedHeight
        is IslandState.Expanded -> 120.dp
        is IslandState.IncomingCall -> IslandLayoutMetrics.INCOMING_CALL_HEIGHT_DP.dp
        is IslandState.Notification,
        is IslandState.Wifi,
        is IslandState.Clipboard,
        is IslandState.Bluetooth -> 85.dp // Äá»’NG Bá»˜ CHIá»€U CAO
        else -> if (state is IslandState.Idle) idleHeight else style.height.dp
    }, sizeSpringSpec, label = "h") // DÃ¹ng sizeSpringSpec á»Ÿ Ä‘Ã¢y

    val cornerProgress by animateFloatAsState(
        // THÃŠM ÄIá»€U KIá»†N CHO NOTIFICATION
        targetValue = if (
            state is IslandState.Expanded ||
            state is IslandState.MediaExpanded ||
            state is IslandState.LiveActivityExpanded ||
            state is IslandState.IncomingCall ||
            state is IslandState.Notification ||
            state is IslandState.Wifi ||
            state is IslandState.Bluetooth ||
            state is IslandState.Clipboard
        ) 36f else if (hiddenIdleTarget) {
            IslandLayoutMetrics.HIDDEN_CAMERA_DIAMETER_DP / 2f
        } else {
            style.height.toFloat() / 2f
        },
        animationSpec = cornerSpring,
        label = "corner"
    )
    var dragAccumulator by remember { mutableFloatStateOf(0f) }

    val shouldPulse = isOverlayVisible && (
        state is IslandState.IncomingCall ||
            (state as? IslandState.Charging)?.isUnplugged == false
        )
    val pulseAlpha = if (shouldPulse) {
        val transition = rememberInfiniteTransition(label = "visible_pulse")
        val alpha by transition.animateFloat(
            0.6f,
            1f,
            infiniteRepeatable(tween(1000), RepeatMode.Reverse),
            label = "visible_pulse_alpha"
        )
        alpha
    } else {
        1f
    }
    val shouldPulseRecording =
        isOverlayVisible && state is IslandState.Idle && !hiddenIdleTarget && config.isRecording
    val recordingAlpha = if (shouldPulseRecording) {
        val transition = rememberInfiniteTransition(label = "visible_recording")
        val alpha by transition.animateFloat(
            0.4f,
            1f,
            infiniteRepeatable(tween(800), RepeatMode.Reverse),
            label = "visible_recording_alpha"
        )
        alpha
    } else {
        1f
    }

    val systemColor = MaterialTheme.colorScheme.primary
    val isInDualMode = state is IslandState.Dual
    val finalColor = when {
        isInDualMode -> Color.Transparent // Trá»Ÿ nÃªn trong suá»‘t khi á»Ÿ cháº¿ Ä‘á»™ Dual
        hiddenIdleTarget -> Color.Black
        style.useSystemColor -> systemColor
        style.isTranslucent -> Color.Black.copy(alpha = 0.6f)
        else -> Color(style.bgColor)
    }

    Box(
        modifier = Modifier
            .width(if (isInDualMode) Dp.Unspecified else width) // Náº¿u Dual thÃ¬ tá»± co dÃ£n, nhÆ°á»ng cho 2 viÃªn con
            .height(height)
            .graphicsLayer {
                shape = RoundedCornerShape(cornerProgress.dp); clip = true
                scaleX = scaleAnim.value; scaleY = scaleAnim.value
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && style.isTranslucent && !isInDualMode && !hiddenIdleTarget) {
                    renderEffect = RenderEffect.createBlurEffect(20f, 20f, Shader.TileMode.DECAL).asComposeRenderEffect()
                }
            }
            .then(if (!isInDualMode && !hiddenIdleTarget) Modifier.shadow(12.dp, RoundedCornerShape(cornerProgress.dp), spotColor = Color.Black.copy(0.4f), ambientColor = Color.Black.copy(0.1f)) else Modifier)
            .background(finalColor)
            // KhÃ´ng váº½ viá»n tá»•ng khi á»Ÿ cháº¿ Ä‘á»™ Dual
            .then(if (!isInDualMode && !hiddenIdleTarget) Modifier.border(style.borderWidth.dp, Color(style.borderColor), RoundedCornerShape(cornerProgress.dp)) else Modifier)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = {
                        // Reset khi báº¯t Ä‘áº§u vuá»‘t
                        IslandController.stopTimer()
                        scope.launch { scaleAnim.animateTo(0.95f) }
                    },
                    onDragEnd = { scope.launch { scaleAnim.animateTo(1f) } },
                    onDragCancel = { scope.launch { scaleAnim.animateTo(1f) } },
                    onDrag = { change, dragAmount ->
                        change.consume()

                        // Äá»ŒC TRá»°C TIáº¾P Tá»ª CONTROLLER Äá»‚ KHÃ”NG BAO GIá»œ Bá»Š Lá»–I STALE STATE
                        val currentState = IslandController.state.value

                        if (currentState is IslandState.Flashlight && currentState.max > 1) {
                            // VUá»T Äá»‚ CHá»ˆNH Äá»˜ SÃNG (MÆ°á»£t mÃ )
                            val sensitivity = 15f
                            dragAccumulator += dragAmount.x

                            if (kotlin.math.abs(dragAccumulator) >= sensitivity) {
                                val delta = (dragAccumulator / sensitivity).toInt()
                                val newLevel = (currentState.level + delta).coerceIn(1, currentState.max)
                                if (newLevel != currentState.level) {
                                    onEvent(IslandEvent.OnTorchLevelChanged(newLevel))
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                dragAccumulator = 0f // Reset sau 1 náº¥c
                            }
                        } else {
                            // KHÃ”I PHá»¤C Láº I TÃNH NÄ‚NG VUá»T Táº®T NHáº C
                            if (kotlin.math.abs(dragAmount.x) > 50) {
                                when (currentState) {
                                    is IslandState.Media,
                                    is IslandState.MediaExpanded -> onEvent(IslandEvent.DismissMedia)
                                    is IslandState.LiveActivityCompact -> onEvent(
                                        IslandEvent.OnLiveActivityAction(LiveActivityAction.DISMISS, currentState.activity.id.value)
                                    )
                                    is IslandState.LiveActivityExpanded -> onEvent(
                                        IslandEvent.OnLiveActivityAction(LiveActivityAction.DISMISS, currentState.activity.id.value)
                                    )
                                    else -> onEvent(IslandEvent.OnAutoDismiss)
                                }
                            }
                        }
                    }
                )
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        scope.launch {
                            scaleAnim.animateTo(
                                0.95f,
                                spring(
                                    dampingRatio = IslandAnimationTokens.PressDownDamping,
                                    stiffness = IslandAnimationTokens.PressDownStiffness
                                )
                            )
                        }
                        tryAwaitRelease()
                        scope.launch {
                            scaleAnim.animateTo(
                                1f,
                                spring(
                                    dampingRatio = IslandAnimationTokens.PressUpDamping,
                                    stiffness = IslandAnimationTokens.PressUpStiffness
                                )
                            )
                        }
                    },
                    onTap = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)

                        // Äá»ŒC TRá»°C TIáº¾P Tá»ª CONTROLLER
                        when (val currentState = IslandController.state.value) {
                            is IslandState.Notification -> {
                                try { currentState.contentIntent?.send() } catch (_: Exception) {}
                                onEvent(IslandEvent.OnAutoDismiss)
                            }
                            is IslandState.MediaExpanded,
                            is IslandState.LiveActivityExpanded,
                            is IslandState.Expanded -> onEvent(IslandEvent.OnPanelCollapsed)
                            else -> onEvent(IslandEvent.OnPanelExpanded)
                        }
                    },
                    onDoubleTap = {
                        val currentState = IslandController.state.value
                        if (currentState is IslandState.Media || currentState is IslandState.MediaExpanded) {
                            IslandController.openMusicApp()
                        } else if (currentState is IslandState.LiveActivityCompact) {
                            onEvent(IslandEvent.OnLiveActivityAction(LiveActivityAction.OPEN, currentState.activity.id.value))
                        } else if (currentState is IslandState.LiveActivityExpanded) {
                            onEvent(IslandEvent.OnLiveActivityAction(LiveActivityAction.OPEN, currentState.activity.id.value))
                        }
                    },
                    onLongPress = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        val currentState = IslandController.state.value

                        when (currentState) {
                            is IslandState.Flashlight -> onEvent(IslandEvent.ToggleTorch)
                            is IslandState.Recording -> IslandService.instance?.performGlobalAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_NOTIFICATIONS)
                            is IslandState.Media, is IslandState.MediaExpanded -> IslandController.openMusicApp()
                            is IslandState.LiveActivityCompact -> onEvent(
                                IslandEvent.OnLiveActivityAction(LiveActivityAction.OPEN, currentState.activity.id.value)
                            )
                            is IslandState.LiveActivityExpanded -> onEvent(
                                IslandEvent.OnLiveActivityAction(LiveActivityAction.OPEN, currentState.activity.id.value)
                            )
                            is IslandState.IncomingCall -> {
                                try {
                                    currentState.contentIntent?.send()
                                } catch (_: Exception) {}
                            }
                            else -> {
                                try {
                                    context.startActivity(Intent(context, MainActivity::class.java).apply {
                                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                                    })
                                } catch (_: Exception) {}
                            }
                        }
                        onEvent(IslandEvent.OnPanelCollapsed)
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        // --- CHáº¤M CAM/MIC VÃ€ GHI MÃ€N HÃŒNH CHá»ˆ HIá»‚N THá»Š KHI á»ž IDLE ---
        if (state is IslandState.Idle && !hiddenIdleTarget) {
            Row(Modifier.fillMaxSize().padding(end = 12.dp), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                if (config.isMicActive) Box(Modifier.size(6.dp).background(Color(0xFFFF9800), CircleShape))
                if (config.isMicActive && config.isCameraActive) Spacer(Modifier.width(4.dp))
                if (config.isCameraActive) Box(Modifier.size(6.dp).background(Color(0xFF4CAF50), CircleShape))
            }
            Row(Modifier.fillMaxSize().padding(start = 10.dp), horizontalArrangement = Arrangement.Start, verticalAlignment = Alignment.CenterVertically) {
                if (config.isRecording) {
                    Box(Modifier.size(15.dp).border(1.2.dp, Color.Red.copy(0.5f), CircleShape), Alignment.Center) {
                        Box(Modifier.size(7.dp).graphicsLayer { alpha = recordingAlpha }.background(Color.Red, CircleShape))
                    }
                }
            }
        }

        AnimatedContent(
            targetState = state,
            contentKey = { it::class },
            transitionSpec = {
                when {
                    targetState is IslandState.Dual &&
                            (initialState is IslandState.Media || initialState is IslandState.MediaExpanded) -> {
                        fadeIn(tween(0)) togetherWith fadeOut(tween(70))
                    }

                    // â”€â”€ VÃ o Dual: state cÅ© thu nhá» biáº¿n máº¥t, DualIslandView tá»± lo animation tÃ¡ch
                    targetState is IslandState.Dual && initialState !is IslandState.Dual -> {
                        fadeIn(tween(30)) togetherWith
                                (scaleOut(targetScale = 0.80f, animationSpec = tween(110, easing = FastOutSlowInEasing))
                                        + fadeOut(tween(90)))
                    }

                    // â”€â”€ ThoÃ¡t Dual: hai pill gá»™p láº¡i â†’ thu nhá» â†’ state má»›i xuáº¥t hiá»‡n
                    initialState is IslandState.Dual && targetState !is IslandState.Dual -> {
                        (fadeIn(tween(210, delayMillis = 90))
                                + scaleIn(
                            initialScale = 0.86f,
                            animationSpec = spring(dampingRatio = 0.62f, stiffness = 380f)
                        )) togetherWith
                                (scaleOut(targetScale = 0.70f, animationSpec = tween(150, easing = FastOutSlowInEasing))
                                        + fadeOut(tween(130)))
                    }

                    // â”€â”€ Transition thÃ´ng thÆ°á»ng giá»¯a cÃ¡c state Ä‘Æ¡n
                    else -> {
                        val enter = fadeIn(tween(IslandAnimationTokens.ContentFadeInMs, delayMillis = 40)) +
                                scaleIn(
                                    initialScale = 0.92f,
                                    animationSpec = spring(dampingRatio = 0.60f, stiffness = 300f)
                                )
                        val exit = fadeOut(tween(IslandAnimationTokens.ContentFadeOutMs)) + scaleOut(targetScale = 0.85f)
                        (enter togetherWith exit).using(
                            SizeTransform(clip = false) { _, _ ->
                                spring(
                                    dampingRatio = IslandAnimationTokens.SizeSpringDamping,
                                    stiffness = IslandAnimationTokens.SizeSpringStiffness
                                )
                            }
                        )
                    }
                }
            },
            label = "content"
        ) { target: IslandState ->
            val contentAnimationsActive = isOverlayVisible && target == state
            when(target) {
                is IslandState.Dual -> {
                    val styleVal by IslandController.style.collectAsState()
                    val dualBgColor = when {
                        styleVal.useSystemColor -> MaterialTheme.colorScheme.primary
                        styleVal.isTranslucent -> Color.Black.copy(alpha = 0.6f)
                        else -> Color(styleVal.bgColor)
                    }
                    DualIslandView(
                        target = target,
                        bgColor = dualBgColor,
                        borderColor = Color(styleVal.borderColor),
                        borderWidth = styleVal.borderWidth,
                        pillHeight = styleVal.height.dp,
                        sourceMediaWidth = styleVal.mediaWidth.dp,
                        animationMode = DualIslandTransitionPlanner.mode(previousForTransition, target),
                        isAnimationActive = contentAnimationsActive,
                        onEvent = onEvent
                    )
                }
                is IslandState.LiveActivityCompact -> {
                    LiveActivityCompactView(target.activity, contentAnimationsActive)
                }
                is IslandState.LiveActivityExpanded -> {
                    LiveActivityExpandedView(target.activity, contentAnimationsActive, onEvent)
                }
                is IslandState.Clipboard -> Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // XÃ¡c Ä‘á»‹nh icon vÃ  chá»¯ dá»±a trÃªn type
                    val icon = when(target.type) {
                        ClipType.LINK -> "ðŸ”—"
                        ClipType.PHONE -> "ðŸ“ž"
                        else -> "ðŸ“‹"
                    }
                    val actionText = when(target.type) {
                        ClipType.LINK -> "Open"
                        ClipType.PHONE -> "Call"
                        else -> "Copy"
                    }

                    Box(Modifier.size(44.dp).background(Color.DarkGray, RoundedCornerShape(12.dp)), Alignment.Center) {
                        Text(icon, fontSize = 20.sp)
                    }

                    Spacer(Modifier.width(12.dp))

                    Column(Modifier.weight(1f)) {
                        Text("Clipboard", color = Color.Gray, fontSize = 11.sp)
                        // Lá»—i 'text' sáº½ háº¿t sau khi bÃ¡c sá»­a BÆ°á»›c 1
                        Text(
                            text = if (target.type == ClipType.LINK) target.text.toDomain() else target.text,
                            color = Color.White,
                            fontSize = 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // NÃºt báº¥m Action
                    Button(
                        onClick = {
                            try {
                                val intent = when(target.type) {
                                    // Sá»¬ Dá»¤NG .toUri() NGAY ÄUÃ”I CHUá»–I
                                    ClipType.LINK -> Intent(Intent.ACTION_VIEW, target.text.toUri())
                                    ClipType.PHONE -> Intent(Intent.ACTION_DIAL, "tel:${target.text.replace(" ", "")}".toUri())
                                    else -> null
                                }
                                intent?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                intent?.let { context.startActivity(it) }

                                onEvent(IslandEvent.OnAutoDismiss)
                            } catch (e: Exception) {
                                Log.e("DI_DEBUG", "Clipboard intent failed: ${e.message}")
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.2f)),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Text(actionText, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    IconButton(
                        onClick = { onEvent(IslandEvent.OnAutoDismiss) },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Text("\u2715", color = Color.White.copy(alpha = 0.5f), fontSize = 12.sp)
                    }
                }
                is IslandState.Flashlight -> {
                    val glowAlpha = if (contentAnimationsActive) {
                        val transition = rememberInfiniteTransition(label = "flashlight_glow")
                        val alpha by transition.animateFloat(
                            initialValue = 0.6f,
                            targetValue = 1f,
                            animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
                            label = "flashlight_glow_alpha"
                        )
                        alpha
                    } else {
                        1f
                    }

                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (target.label.contains("Front")) "\uD83D\uDCF7" else "\uD83D\uDD26",
                            fontSize = 18.sp,
                            modifier = Modifier.graphicsLayer { alpha = glowAlpha }
                        )

                        Spacer(Modifier.width(10.dp))

                        // CHá»ˆ HIá»†N THANH Äá»˜ SÃNG Náº¾U MÃY Há»– TRá»¢ (MAX > 1)
                        if (target.max > 1) {
                            Box(Modifier.weight(1f).height(5.dp).background(Color.White.copy(0.2f), CircleShape)) {
                                val progress = target.level.toFloat() / target.max.toFloat()
                                Box(Modifier.fillMaxHeight().fillMaxWidth(progress).background(Color(0xFFFFD60A), CircleShape))
                            }
                            Spacer(Modifier.width(10.dp))
                            Text(text = "Lvl ${target.level}", color = Color(0xFFFFD60A), fontFamily = IslandFontBold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        } else {
                            // Náº¾U CHá»ˆ CÃ“ 1 Náº¤C (MÃY BÃC): Hiá»‡n tÃªn vá»‹ trÃ­ Ä‘Ã¨n cho xá»‹n
                            Text(
                                text = target.label,
                                color = Color(0xFFFFD60A),
                                fontFamily = IslandFontBold,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                modifier = Modifier.weight(1f)
                            )
                            Text(text = "On", color = Color.White.copy(alpha = 0.5f), fontSize = 12.sp)
                        }
                    }
                }

                is IslandState.MagSafeCharging -> {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        // 1. VÃ²ng trÃ²n xanh MagSafe (Váº½ báº±ng Canvas)
                        val sweepAngle by animateFloatAsState(
                            targetValue = (target.percent * 3.6f), // 100% = 360 Ä‘á»™
                            animationSpec = tween(1500, easing = FastOutSlowInEasing), label = ""
                        )

                        Canvas(modifier = Modifier.size(200.dp)) {
                            // Váº½ vÃ²ng má» phÃ­a dÆ°á»›i
                            drawArc(
                                color = Color.White.copy(alpha = 0.1f),
                                startAngle = -90f, sweepAngle = 360f, useCenter = false,
                                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                            )
                            // Váº½ vÃ²ng xanh lÃ¡ "bung tá»a"
                            drawArc(
                                color = Color(0xFF32D74B),
                                startAngle = -90f, sweepAngle = sweepAngle, useCenter = false,
                                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }

                        // 2. Ná»™i dung bÃªn trong: Tia sÃ©t + % Pin
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("\u26A1", fontSize = 40.sp)
                            Text(
                                text = "${target.percent}%",
                                color = Color.White,
                                fontFamily = IslandFontBold,
                                fontSize = 48.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text("Charging", color = Color.White.copy(alpha = 0.7f), fontSize = 16.sp)
                        }
                    }
                }

                is IslandState.Recording -> Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 1. SÃ³ng nháº¡c náº±m bÃªn trÃ¡i
                    RecordingWaveform(
                        color = Color(0xFFFF453A),
                        isPaused = target.isPaused,
                        isActive = contentAnimationsActive
                    )

                    // 2. Khoáº£ng trá»‘ng á»Ÿ giá»¯a
                    Spacer(Modifier.weight(1f))

                    // 3. Äá»“ng há»“ Ä‘áº¿m giá» náº±m bÃªn pháº£i
                    // Náº¿u pause thÃ¬ Ä‘á»©ng im thá»i gian (hoáº·c lÃ m má» Ä‘i cho Ä‘áº¹p)
                    RecordingTimerView(
                        startTime = target.startTime,
                        isPaused = target.isPaused,
                        pauseOffset = target.pauseOffset,
                        isActive = contentAnimationsActive
                    )
                }

                is IslandState.LowBattery -> Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Icon Pin Ä‘á» rá»±c
                    Box(Modifier.width(22.dp).height(11.dp).border(1.dp, Color(0xFFFF453A), RoundedCornerShape(2.5.dp)).padding(1.5.dp)) {
                        Box(Modifier.fillMaxHeight().fillMaxWidth(target.percent / 100f).background(Color(0xFFFF453A), RoundedCornerShape(1.dp)))
                    }

                    Spacer(Modifier.width(12.dp))

                    Text(
                        text = "Low Battery",
                        color = Color.White,
                        fontFamily = IslandFontBold,
                        fontSize = 14.sp,
                        modifier = Modifier.weight(1f)
                    )

                    Text(
                        text = "${target.percent}%",
                        color = Color(0xFFFF453A),
                        fontFamily = IslandFontBold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
                is IslandState.OngoingCall -> Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Call, contentDescription = "Ongoing Call", tint = Color(0xFF32D74B), modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    CallTimerView(startTime = target.startTime, isActive = contentAnimationsActive)
                    Spacer(Modifier.weight(1f))
                    if (contentAnimationsActive) RealWaveform(Color(0xFF32D74B))
                }

                is IslandState.MediaExpanded -> MediaExpandedView(
                    target = target,
                    isAnimationActive = contentAnimationsActive,
                    onEvent = onEvent
                )

                is IslandState.Media -> MediaCompactView(
                    target = target,
                    badgeSize = (style.height * 0.75).dp,
                    isAnimationActive = contentAnimationsActive
                )

                is IslandState.IncomingCall -> Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier
                            .size(44.dp)
                            .background(Color.White.copy(alpha = 0.08f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.Call,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.42f),
                            modifier = Modifier.size(22.dp).alpha(pulseAlpha)
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(target.name, color = Color.White, fontFamily = IslandFontBold, fontWeight = FontWeight.Bold, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("Incoming Call", color = Color.White.copy(alpha = 0.58f), fontSize = 12.sp)
                    }
                    Box(Modifier.size(48.dp).background(Color(0xFFFF453A), CircleShape).clickable {
                        try { target.declineAction?.send() } catch (_: Exception) {}
                        onEvent(IslandEvent.OnDeclineCall)
                    }, Alignment.Center) { Icon(Icons.Filled.CallEnd, contentDescription = "Decline call", tint = Color.White, modifier = Modifier.size(24.dp)) }
                    Spacer(Modifier.width(14.dp))
                    Box(Modifier.size(48.dp).background(Color(0xFF32D74B), CircleShape).clickable {
                        try { target.answerAction?.send() } catch (_: Exception) {}
                        onEvent(IslandEvent.OnAnswerCall)
                    }, Alignment.Center) { Icon(Icons.Filled.Call, contentDescription = "Answer call", tint = Color.White, modifier = Modifier.size(24.dp)) }
                }

                is IslandState.Charging -> Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val c = if (target.isUnplugged) Color.White else Color(0xFF32D74B)
                    Text(text = if (target.isUnplugged) "Unplugged" else "Charging", color = Color.White.copy(alpha = 0.9f), fontFamily = IslandFontBold, fontSize = 13.sp)
                    Spacer(Modifier.width(8.dp))
                    Text(text = if (target.isUnplugged) "\uD83D\uDD0C" else "\u26A1", color = c, fontSize = 14.sp, fontFamily = IslandEmojiFont, modifier = Modifier.alpha(if (target.isUnplugged) 1f else pulseAlpha))
                    Spacer(Modifier.weight(1f))
                    Text(text = "${target.percent}%", color = Color.White, fontFamily = IslandFontBold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(Modifier.width(8.dp))
                    BatteryIcon(target.percent, c)
                }

                is IslandState.Notification -> Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Icon App
                    if (target.appIcon != null) {
                        DrawableImage(
                            drawable = target.appIcon,
                            modifier = Modifier.size(48.dp).clip(RoundedCornerShape(14.dp))
                        )
                    } else {
                        // Hiá»‡n icon dá»± phÃ²ng náº¿u icon app bá»‹ lá»—i
                        Box(Modifier.size(48.dp).background(Color.DarkGray, RoundedCornerShape(14.dp)), Alignment.Center) {
                            Text("\uD83D\uDCAC", fontSize = 20.sp)
                        }
                    }


                    Spacer(Modifier.width(12.dp))

                    // Title & Content
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = target.title,
                            color = Color.White,
                            fontFamily = IslandFontBold,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = target.content,
                            color = Color.White.copy(alpha = 0.8f),
                            fontFamily = IslandFontBold,
                            fontSize = 14.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                is IslandState.VolumeChange -> {
                    val maxVolume = target.max.coerceAtLeast(1)
                    var sliderLevel by remember(maxVolume) {
                        mutableFloatStateOf(target.level.coerceIn(0, maxVolume).toFloat())
                    }
                    var sentLevel by remember(maxVolume) {
                        mutableFloatStateOf(target.level.coerceIn(0, maxVolume).toFloat())
                    }

                    LaunchedEffect(target.level, maxVolume) {
                        val level = target.level.coerceIn(0, maxVolume).toFloat()
                        sliderLevel = level
                        sentLevel = level
                    }

                    Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("\uD83D\uDD0A", fontSize = 16.sp, fontFamily = IslandEmojiFont)
                    Spacer(Modifier.width(8.dp))

                    // THAY THáº¾ BOX Báº°NG SLIDER NÃ€Y
                    AppleMediaScrubber(
                        positionMs = sliderLevel,
                        durationMs = maxVolume.toFloat(),
                        onScrub = { value, _ ->
                            val level = value.roundToInt().coerceIn(0, maxVolume)
                            sliderLevel = level.toFloat()
                            if (level != sentLevel.roundToInt()) {
                                sentLevel = level.toFloat()
                                onEvent(IslandEvent.OnVolumeSet(level))
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                    }
                }

                // 1. CASE RIÃŠNG CHO WIFI
                is IslandState.Wifi -> {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier.size(48.dp).background(Color(0xFF007AFF), RoundedCornerShape(14.dp)),
                            Alignment.Center
                        ) {
                            Icon(Icons.Filled.NetworkCheck, null, tint = Color.White, modifier = Modifier.size(24.dp))
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text("WiFi Connected", color = Color.Gray, fontFamily = IslandFontBold, fontSize = 11.sp)
                            Text(target.name, color = Color.White, fontFamily = IslandFontBold, fontWeight = FontWeight.Bold, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }

// 2. CASE RIÃŠNG CHO BLUETOOTH (CÃ“ HIá»†N PIN)
                is IslandState.Bluetooth -> {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier.size(48.dp).background(Color(0xFF5856D6), RoundedCornerShape(14.dp)),
                            Alignment.Center
                        ) {
                            Icon(Icons.Filled.Bluetooth, null, tint = Color.White, modifier = Modifier.size(24.dp))
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Bluetooth Connected", color = Color.Gray, fontFamily = IslandFontBold, fontSize = 11.sp)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(target.name, color = Color.White, fontFamily = IslandFontBold, fontWeight = FontWeight.Bold, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, false))

                                // HIá»†N PIN Náº¾U CÃ“
                                if (target.battery != -1) {
                                    Spacer(Modifier.width(8.dp))
                                    Surface(color = Color(0xFF32D74B).copy(alpha = 0.2f), shape = RoundedCornerShape(4.dp)) {
                                        Text("\uD83C\uDFA7 ${target.battery}%", color = Color(0xFF32D74B), fontFamily = IslandFontBold, fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                is IslandState.SystemStatus -> {
                    // PHÃ‚N LOáº I: Náº¿u message lÃ  chuÃ´ng thÃ¬ hiá»‡n AppleStyleBell, náº¿u lÃ  máº¡ng thÃ¬ hiá»‡n quáº£ cáº§u
                    val isSoundEvent = listOf("Silent", "Ring", "Vibrate").contains(target.message)

                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isSoundEvent) {
                            // HIá»†N CHUÃ”NG
                            AppleStyleBell(mode = target.message)
                            Spacer(Modifier.weight(1f))
                            val textColor = if (target.message == "Silent") Color(0xFFFF453A) else Color.White
                            Text(target.message, color = textColor, fontFamily = IslandFontBold, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        } else {
                            // HIá»†N Máº NG (ðŸŒ) - Háº¿t bá»‹ hiá»‡n nháº§m chuÃ´ng rá»“i nhÃ©! =)))
                            Text("\uD83C\uDF10", fontSize = 18.sp)
                            Spacer(Modifier.width(12.dp))
                            Text(target.message, color = Color.White, fontFamily = IslandFontBold, fontSize = 15.sp)
                        }
                    }
                }


                is IslandState.Idle -> Box(Modifier.fillMaxSize())
                is IslandState.Expanded -> Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Text("Dynamic Island Panel", color = Color.White, fontFamily = IslandFontBold, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("Apple Design Language", color = Color.Gray, fontFamily = IslandFontBold, fontSize = 12.sp)
                }

            }
        }
        IslandPerformanceOverlay(
            enabled = config.showPerformanceOverlay && isOverlayVisible,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}
