package com.ngntd.dynamicisland

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.createBitmap
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun DrawableImage(drawable: android.graphics.drawable.Drawable, modifier: Modifier = Modifier) {
    val bitmap = remember(drawable) {
        val intrinsicWidth = drawable.intrinsicWidth.coerceAtLeast(1)
        val intrinsicHeight = drawable.intrinsicHeight.coerceAtLeast(1)
        val bmp = createBitmap(intrinsicWidth, intrinsicHeight)
        val canvas = android.graphics.Canvas(bmp)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        bmp.asImageBitmap()
    }
    Image(
        bitmap = bitmap,
        contentDescription = null,
        modifier = modifier,
        contentScale = ContentScale.Fit
    )
}

@Composable
fun AppleStyleBell(mode: String) {
    val isSilent = mode == "Silent"
    val isVibrate = mode == "Vibrate"
    val tilt = 0.1f // cÃ ng lá»›n cÃ ng dá»‘c


    Box(
        modifier = Modifier
            .padding(start = 4.dp)
            // KÃ­ch thÆ°á»›c khung bao ngoÃ i (Ä‘á»/xÃ¡m)
            .size(
                width = if (isSilent || isVibrate) 55.dp else 45.dp,
                height = 22.dp
            )
            .background(
                color = when {
                    isSilent -> Color(0xFFFF3B30) // MÃ u Ä‘á» chuáº©n Apple
                    isVibrate -> Color(0xFF8E8E93) // MÃ u xÃ¡m rung
                    else -> Color.Transparent
                },
                shape = RoundedCornerShape(50)
            ),
        contentAlignment = Alignment.Center
    ) {
        // 1. CÃ¡i chuÃ´ng SVG (BÃ¡c nhá»› Ä‘á»•i tÃªn R.drawable.ic_bell thÃ nh tÃªn file bÃ¡c táº£i nhÃ©)
        Icon(
            painter = painterResource(id = R.drawable.ic_bell),
            contentDescription = null,
            modifier = Modifier.size(36.dp),
            tint = Color.White
        )

        // 2. ÄÆ°á»ng gáº¡ch chÃ©o tá»± váº½ khi á»Ÿ cháº¿ Ä‘á»™ Silent
        if (isSilent) {
            Canvas(
                modifier = Modifier
                    .matchParentSize() // ðŸ”¥ váº½ full theo icon + padding
            ) {
                drawLine(
                    color = Color(0xFFFF3B30),
                    start = Offset(size.width * (0.3f + tilt), size.height * (0.3f - tilt)),
                    end   = Offset(size.width * (0.7f - tilt), size.height * (0.7f + tilt)),
                    strokeWidth = 3.5.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = Color.White,
                    start = Offset(size.width * (0.3f + tilt), size.height * (0.3f - tilt)),
                    end   = Offset(size.width * (0.7f - tilt), size.height * (0.7f + tilt)),
                    strokeWidth = 1.5.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }
        }
    }
}

@Composable
fun RecordingWaveform(color: Color, isPaused: Boolean, isActive: Boolean = true) {
    if (!isActive || isPaused) {
        Row(
            modifier = Modifier.height(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            repeat(5) {
                Box(
                    Modifier
                        .padding(horizontal = 1.2.dp)
                        .width(2.5.dp)
                        .height(if (isPaused) 3.dp else 8.dp)
                        .background(color.copy(alpha = if (isPaused) 0.45f else 1f), CircleShape)
                )
            }
        }
        return
    }
    val transition = rememberInfiniteTransition(label = "recording_waveform")

    // 1 Phase duy nháº¥t cháº¡y ngáº§m
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )

    // TÃ­nh toÃ¡n tráº¡ng thÃ¡i Pause (0f = Äang cháº¡y, 1f = ÄÃ£ Pause)
    val pauseProgress by animateFloatAsState(
        targetValue = if (isPaused) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 300f),
        label = "pause"
    )

    @Composable
    fun Bar(speed: Float, offset: Float, minH: Float, maxH: Float) {
        Box(
            Modifier
                .padding(horizontal = 1.2.dp)
                .width(2.5.dp)
                .fillMaxHeight()
                .graphicsLayer {
                    // TÃ­nh Ä‘á»™ cao náº£y bÃ¬nh thÆ°á»ng
                    val sine = kotlin.math.sin(phase * speed + offset)
                    val progress = (sine + 1f) / 2f
                    val activeScale = minH + (maxH - minH) * progress

                    // Náº¾U PAUSE: Dáº§n dáº§n thu nhá» activeScale vá» 0.15 (thÃ nh dáº¥u cháº¥m)
                    scaleY = activeScale + (0.15f - activeScale) * pauseProgress
                    transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 0.5f)
                }
                .background(color, RoundedCornerShape(50))
        )
    }

    Row(modifier = Modifier.height(16.dp), verticalAlignment = Alignment.CenterVertically) {
        // 10 cá»™t sÃ³ng siÃªu mÆ°á»£t, khÃ´ng tá»‘n 1% CPU nÃ o Ä‘á»ƒ Relayout
        Bar(5.0f, 0f, 0.3f, 0.7f)
        Bar(6.6f, 1f, 0.2f, 0.9f)
        Bar(4.4f, 2f, 0.4f, 0.6f)
        Bar(5.7f, 3f, 0.3f, 1.0f)
        Bar(4.0f, 4f, 0.5f, 0.8f)
        Bar(6.2f, 5f, 0.2f, 0.9f)
        Bar(4.1f, 6f, 0.4f, 0.7f)
        Bar(5.2f, 7f, 0.3f, 0.6f)
        Bar(4.7f, 8f, 0.2f, 0.8f)
        Bar(5.5f, 9f, 0.4f, 0.9f)
    }
}

@Composable
fun RecordingTimerView(
    startTime: Long,
    isPaused: Boolean,
    pauseOffset: Long,
    isActive: Boolean = true
) {
    // 1. Táº¡o má»™t biáº¿n State chá»©a thá»i gian hiá»‡n táº¡i cá»§a há»‡ thá»‘ng
    var currentTime by remember { mutableLongStateOf(System.currentTimeMillis()) }

    // 2. Ticker: Cáº­p nháº­t currentTime má»—i giÃ¢y
    LaunchedEffect(startTime, isPaused, isActive) {
        if (!isPaused && isActive) {
            while (true) {
                delay(1000)
                currentTime = System.currentTimeMillis() // Cáº­p nháº­t State nÃ y
            }
        }
    }

    // 3. TÃ­nh toÃ¡n con sá»‘ hiá»ƒn thá»‹
    // Khi currentTime thay Ä‘á»•i á»Ÿ bÆ°á»›c 2, cÃ¡i duration nÃ y sáº½ tÃ­nh láº¡i ngay láº­p tá»©c
    val duration = if (isPaused) {
        pauseOffset
    } else {
        (currentTime - startTime).coerceAtLeast(0L)
    }

    Text(
        text = formatTime(duration),
        color = Color(0xFFFF453A).copy(alpha = if (isPaused) 0.6f else 1f),
        fontFamily = IslandFontBold,
        fontSize = 15.sp,
        fontWeight = FontWeight.Bold
    )
}

@Composable
fun DualSlotCallView(slot: DualSlot.Call, isAnimationActive: Boolean) {
    Row(Modifier.fillMaxSize().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
        Icon(Icons.Filled.Call, null, tint = Color(0xFF32D74B), modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(6.dp))
        CallTimerView(startTime = slot.startTime, isActive = isAnimationActive)
    }
}

@Composable
fun DualSlotMusicView(slot: DualSlot.Music, isAnimationActive: Boolean) {
    Box(Modifier.fillMaxSize().padding(horizontal = 10.dp), contentAlignment = Alignment.Center) {
        if (slot.isPlaying && isAnimationActive) {
            RealWaveform(color = Color(0xFFE53935))
        } else if (slot.isPlaying) {
            Spacer(Modifier.width(31.dp).height(18.dp))
        } else {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                Text("\u266A", color = Color.White.copy(0.5f), fontSize = 14.sp)
                Spacer(Modifier.width(4.dp))
                Icon(Icons.Filled.Pause, null, tint = Color.White.copy(0.5f), modifier = Modifier.size(12.dp))
            }
        }
    }
}

@Composable
fun DualSlotRecordingView(slot: DualSlot.Recording, isAnimationActive: Boolean) {
    val alpha = if (isAnimationActive && !slot.isPaused) {
        val transition = rememberInfiniteTransition(label = "dual_recording")
        val animatedAlpha by transition.animateFloat(
            initialValue = 0.4f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
            label = "dual_recording_alpha"
        )
        animatedAlpha
    } else if (slot.isPaused) {
        0.4f
    } else {
        1f
    }
    Row(Modifier.fillMaxSize().padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
        Box(Modifier.size(8.dp).graphicsLayer { this.alpha = alpha }.background(if (slot.isPaused) Color.White.copy(0.4f) else Color(0xFFFF453A), CircleShape))
        Spacer(Modifier.width(6.dp))
        Text(if (slot.isPaused) "REC" else "\u25CFREC", color = if (slot.isPaused) Color.White.copy(0.5f) else Color(0xFFFF453A), fontFamily = IslandFontBold, fontWeight = FontWeight.Bold, fontSize = 11.sp)
    }
}

@Composable
fun DualSlotChargingView(slot: DualSlot.Charging) {
    Row(Modifier.fillMaxSize().padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
        Text("\u26A1", fontSize = 12.sp)
        Spacer(Modifier.width(4.dp))
        Text("${slot.percent}%", color = Color(0xFF32D74B), fontFamily = IslandFontBold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}

@Composable
fun DualSlotNotificationView(slot: DualSlot.Notification) {
    Row(Modifier.fillMaxSize().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        if (slot.appIcon != null) DrawableImage(slot.appIcon, Modifier.size(20.dp).clip(RoundedCornerShape(5.dp)))
        Spacer(Modifier.width(6.dp))
        Text(slot.title, color = Color.White, fontFamily = IslandFontBold, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun DualSlotView(
    slot: DualSlot,
    isAnimationActive: Boolean,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        when (slot) {
            is DualSlot.Call -> DualSlotCallView(slot, isAnimationActive)
            is DualSlot.Music -> DualSlotMusicView(slot, isAnimationActive)
            is DualSlot.Recording -> DualSlotRecordingView(slot, isAnimationActive)
            is DualSlot.Charging -> DualSlotChargingView(slot)
            is DualSlot.Notification -> DualSlotNotificationView(slot)
        }
    }
}


@Composable
fun DualIslandView(
    target: IslandState.Dual,
    bgColor: Color,
    borderColor: Color,
    borderWidth: Float,
    pillHeight: Dp,
    sourceMediaWidth: Dp = 220.dp,
    animationMode: DualIslandAnimationMode = DualIslandAnimationMode.ClassicSplit,
    isAnimationActive: Boolean,
    onEvent: (IslandEvent) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val cornerRadius = pillHeight / 2

    // â”€â”€â”€ KÃ­ch thÆ°á»›c cuá»‘i cá»§a tá»«ng pill â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    val leftFinalWidth = DualIslandMetrics.widthDp(target.left).dp
    val rightFinalWidth = DualIslandMetrics.widthDp(target.right).dp
    val finalGap = DualIslandMetrics.SLOT_GAP_DP.dp
    val containerWidth = DualIslandMetrics.containerWidthDp(target.left, target.right).dp

    // â”€â”€â”€ 3 DRIVER ANIMATION â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    //
    //  splitProgress : Float 0â†’1  (Ä‘iá»u khiá»ƒn width + offset, trÃ¡i tim cá»§a animation)
    //  squishY       : Float 1â†’0.74â†’1  (nÃ©n Y trÆ°á»›c khi tÃ¡ch â€” nhÆ° dÃ¢y thun cÄƒng)
    //  popScale      : Float 0.6â†’1  (bubble pop khi pill láº§n Ä‘áº§u xuáº¥t hiá»‡n)
    //
    val splitProgress = remember { Animatable(0f) }
    val dotProgress = remember { Animatable(0f) }
    val revealProgress = remember { Animatable(0f) }
    val squishY       = remember { Animatable(1f) }
    val popScale      = remember { Animatable(0.62f) }

    LaunchedEffect(animationMode, target, isAnimationActive) {
        if (!isAnimationActive) {
            splitProgress.snapTo(1f)
            dotProgress.snapTo(1f)
            revealProgress.snapTo(1f)
            squishY.snapTo(1f)
            popScale.snapTo(1f)
            return@LaunchedEffect
        }
        splitProgress.snapTo(0f)
        dotProgress.snapTo(0f)
        revealProgress.snapTo(0f)

        if (animationMode == DualIslandAnimationMode.MediaToDualDetach) {
            popScale.snapTo(1f)
            squishY.snapTo(1f)

            launch {
                splitProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(150, easing = FastOutSlowInEasing)
                )
            }
            launch {
                delay(78L)
                dotProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(dampingRatio = 0.78f, stiffness = 520f)
                )
            }
            launch {
                delay(175L)
                revealProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(dampingRatio = 0.72f, stiffness = 430f)
                )
            }
            return@LaunchedEffect
        }

        popScale.snapTo(0.62f)
        squishY.snapTo(1f)
        // Cháº¡y song song 3 phase:

        // Phase A â€” Bubble pop: pill ná»•i lÃªn tá»« nhá» (0.62x â†’ 1x, spring náº£y nháº¹)
        launch {
            popScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.44f, stiffness = 560f)
            )
        }

        // Phase B â€” Squish Y: nÃ©n trÆ°á»›c â†’ bung (nhÆ° lÃ² xo nÃ©n rá»“i nháº£)
        launch {
            delay(18L)                    // Chá» 18ms Ä‘á»ƒ bubble pop cháº¡y trÆ°á»›c má»™t nhá»‹p
            squishY.animateTo(            // NÃ©n xuá»‘ng 74%
                targetValue = 0.74f,
                animationSpec = tween(78, easing = FastOutSlowInEasing)
            )
            squishY.animateTo(            // Bung láº¡i vá»›i spring bounce
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.34f, stiffness = 460f)
            )
        }

        // Phase C â€” Split: báº¯t Ä‘áº§u sau khi squish Ä‘Ã£ "nÃ©n" Ä‘Æ°á»£c 55ms
        // DÃ¹ng spring cÃ³ stiffness vá»«a + dampingRatio hÆ¡i tháº¥p â†’ bounce rÃµ rÃ ng
        delay(55L)
        splitProgress.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio   = 0.63f,   // 0.63 â†’ bounce vá»«a Ä‘á»§, khÃ´ng quÃ¡ náº£y
                stiffness      = 330f,    // 330 â†’ khÃ´ng quÃ¡ nhanh, tháº¥y Ä‘Æ°á»£c chuyá»ƒn Ä‘á»™ng
                visibilityThreshold = 0.001f
            )
        )
    }

    // â”€â”€â”€ TÃNH GIÃ TRá»Š Tá»ª splitProgress (0â†’1) â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    //
    //  DÃ¹ng lerp() thay vÃ¬ animateDpAsState â†’ 1 driver duy nháº¥t Ä‘iá»u khiá»ƒn táº¥t cáº£
    //  â†’ Äáº£m báº£o width + offset luÃ´n Ä‘á»“ng bá»™ hoÃ n toÃ n, khÃ´ng bá»‹ lá»‡ch pha
    //
    val p = splitProgress.value   // Ä‘á»c 1 láº§n duy nháº¥t má»—i frame
    val dotP = if (animationMode == DualIslandAnimationMode.MediaToDualDetach) dotProgress.value else p
    val revealP = if (animationMode == DualIslandAnimationMode.MediaToDualDetach) revealProgress.value else p

    // Width: báº¯t Ä‘áº§u = pillHeight (hÃ¬nh trÃ²n), káº¿t thÃºc = final width
    val leftWidth = if (animationMode == DualIslandAnimationMode.MediaToDualDetach) {
        lerp(sourceMediaWidth, leftFinalWidth, p)
    } else {
        lerp(pillHeight, leftFinalWidth, p)
    }
    val rightWidth = lerp(pillHeight, rightFinalWidth, revealP)

    // Offset: báº¯t Ä‘áº§u = 0 (chá»“ng nhau á»Ÿ tÃ¢m), káº¿t thÃºc = bay ra hai phÃ­a
    val leftTargetOffset  = -((leftFinalWidth  + finalGap) / 2)
    val rightTargetOffset =  ((rightFinalWidth + finalGap) / 2)
    val leftOffsetX  = lerp(0.dp, leftTargetOffset,  p)
    val detachedDotStartOffset = leftTargetOffset + ((leftFinalWidth + finalGap + pillHeight) / 2)
    val rightOffsetX = if (animationMode == DualIslandAnimationMode.MediaToDualDetach) {
        lerp(detachedDotStartOffset, rightTargetOffset, dotP)
    } else {
        lerp(0.dp, rightTargetOffset, dotP)
    }

    // Content alpha: chá»‰ xuáº¥t hiá»‡n sau khi pill Ä‘Ã£ tÃ¡ch Ä‘Æ°á»£c 55%
    // â†’ TrÃ¡nh text bá»‹ squish/vá»¡ khi pill cÃ²n quÃ¡ nhá»
    val leftContentAlpha = if (animationMode == DualIslandAnimationMode.MediaToDualDetach) {
        1f
    } else {
        ((p - 0.55f) / 0.45f).coerceIn(0f, 1f)
    }
    val rightShapeAlpha = if (animationMode == DualIslandAnimationMode.MediaToDualDetach) {
        ((dotP - 0.08f) / 0.18f).coerceIn(0f, 1f)
    } else {
        1f
    }
    val rightContentAlpha = ((revealP - 0.55f) / 0.45f).coerceIn(0f, 1f)

    // â”€â”€â”€ CONTAINER â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    Box(
        modifier = Modifier
            .width(containerWidth)
            .height(pillHeight),
        contentAlignment = Alignment.Center
    ) {

        // â”€â”€ VIÃŠN TRÃI â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
        Box(
            modifier = Modifier
                .offset(x = leftOffsetX)
                .width(leftWidth)
                .height(pillHeight)
                .graphicsLayer {
                    // popScale: uniform scale (bubble appear)
                    // squishY: chá»‰ nÃ©n trá»¥c Y (rubber-band trÆ°á»›c khi tÃ¡ch)
                    scaleX = popScale.value
                    scaleY = popScale.value * squishY.value
                }
                .shadow(
                    elevation    = 10.dp,
                    shape        = RoundedCornerShape(cornerRadius),
                    spotColor    = Color.Black.copy(alpha = 0.45f),
                    ambientColor = Color.Black.copy(alpha = 0.12f)
                )
                .background(bgColor, RoundedCornerShape(cornerRadius))
                .then(
                    if (borderWidth > 0f)
                        Modifier.border(borderWidth.dp, borderColor, RoundedCornerShape(cornerRadius))
                    else Modifier
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    when (target.left) {
                        is DualSlot.Recording -> IslandService.instance?.performGlobalAction(
                            android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_NOTIFICATIONS
                        )
                        else -> onEvent(IslandEvent.OnPanelExpanded)
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            // Content fade-in tÃ¡ch biá»‡t vá»›i shape animation
            if (leftContentAlpha > 0f) {
                Box(Modifier.graphicsLayer { alpha = leftContentAlpha }) {
                    DualSlotView(target.left, isAnimationActive)
                }
            }
        }

        // â”€â”€ VIÃŠN PHáº¢I â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
        Box(
            modifier = Modifier
                .offset(x = rightOffsetX)
                .width(rightWidth)
                .height(pillHeight)
                .graphicsLayer {
                    scaleX = popScale.value
                    scaleY = popScale.value * squishY.value
                    alpha = rightShapeAlpha
                }
                .shadow(
                    elevation    = 10.dp,
                    shape        = RoundedCornerShape(cornerRadius),
                    spotColor    = Color.Black.copy(alpha = 0.45f),
                    ambientColor = Color.Black.copy(alpha = 0.12f)
                )
                .background(bgColor, RoundedCornerShape(cornerRadius))
                .then(
                    if (borderWidth > 0f)
                        Modifier.border(borderWidth.dp, borderColor, RoundedCornerShape(cornerRadius))
                    else Modifier
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    when (target.right) {
                        is DualSlot.Music        -> onEvent(IslandEvent.TogglePlayPause)
                        is DualSlot.Notification -> onEvent(IslandEvent.OnAutoDismiss)
                        else                     -> onEvent(IslandEvent.OnPanelExpanded)
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            if (rightContentAlpha > 0f) {
                Box(Modifier.graphicsLayer { alpha = rightContentAlpha }) {
                    DualSlotView(target.right, isAnimationActive)
                }
            }
        }
    }
}

