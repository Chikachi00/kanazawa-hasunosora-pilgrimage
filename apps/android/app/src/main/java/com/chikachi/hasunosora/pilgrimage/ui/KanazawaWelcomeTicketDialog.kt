package com.chikachi.hasunosora.pilgrimage.ui

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import com.chikachi.hasunosora.pilgrimage.R
import com.chikachi.hasunosora.pilgrimage.model.Spot
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

@Suppress("DEPRECATION")
private fun resolveVibrator(context: Context): Vibrator? {
    return runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }.getOrNull()
}

@Suppress("DEPRECATION")
private fun vibrateProgressiveTick(vibrator: Vibrator?, progress: Float) {
    if (vibrator == null || !vibrator.hasVibrator()) return
    val p = progress.coerceIn(0f, 1f)
    val durationMs = (10L + (p * 14f).toLong()).coerceIn(10L, 24L)
    val amplitude = (80 + (p * p * 175f)).toInt().coerceIn(80, 255)
    runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(durationMs, amplitude))
        } else {
            vibrator.vibrate(durationMs)
        }
    }
}

@Suppress("DEPRECATION")
private fun vibrateTearSnap(vibrator: Vibrator?) {
    if (vibrator == null || !vibrator.hasVibrator()) return
    runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Crisp two-stage haptic: paper rip + Kanazawa arrival stamp slam
            vibrator.vibrate(
                VibrationEffect.createWaveform(
                    longArrayOf(0L, 30L, 26L, 54L),
                    intArrayOf(0, 235, 0, 255),
                    -1
                )
            )
        } else {
            vibrator.vibrate(longArrayOf(0L, 30L, 26L, 54L), -1)
        }
    }
}

private data class TicketCopy(
    val stamp: String,
    val title: String,
    val subtitle: String,
    val sliderLabel: String,
    val stubHint: String,
    val nearestPrefix: String,
    val closedSummary: (Int) -> String,
    val progressLabel: (Int, Int) -> String,
    val primaryBtn: String,
    val secondaryBtn: String
)

private fun ticketCopyFor(langCode: String): TicketCopy = when (langCode) {
    "ja" -> TicketCopy(
        stamp = "ARRIVED · 金沢",
        title = "金沢へようこそ！",
        subtitle = "「花咲く街・金沢へようこそ。聖地巡礼の旅が始まります。」",
        sliderLabel = "右へスライドして改札を通る →",
        stubHint = "切り取り線に沿ってスライド",
        nearestPrefix = "最寄りの聖地",
        closedSummary = { n -> if (n > 0) "本日、金沢で定休の聖地は $n 件" else "本日、金沢の主要聖地は営業中" },
        progressLabel = { done, total -> "金沢制覇 $done / $total" },
        primaryBtn = "一番近い聖地を見る",
        secondaryBtn = "このまま自由に探索する"
    )
    "en" -> TicketCopy(
        stamp = "ARRIVED · KANAZAWA",
        title = "Welcome to Kanazawa!",
        subtitle = "\"Welcome to the blooming city of Kanazawa. Your pilgrimage begins now.\"",
        sliderLabel = "Slide right to tear ticket →",
        stubHint = "TEAR ALONG PERFORATION",
        nearestPrefix = "Nearest spot",
        closedSummary = { n -> if (n > 0) "$n Kanazawa spots closed today" else "No Kanazawa spots closed today" },
        progressLabel = { done, total -> "Kanazawa progress $done / $total" },
        primaryBtn = "Go to Nearest Spot",
        secondaryBtn = "Start Exploring Freely"
    )
    "ko" -> TicketCopy(
        stamp = "ARRIVED · 가나자와",
        title = "가나자와에 오신 것을 환영합니다!",
        subtitle = "「꽃 피는 거리 가나자와에서 성지순례 여행을 시작해 보세요.」",
        sliderLabel = "오른쪽으로 밀어 티켓 뜯기 →",
        stubHint = "점선을 따라 슬라이드",
        nearestPrefix = "가장 가까운 성지",
        closedSummary = { n -> if (n > 0) "오늘 가나자와 휴무 성지 ${n}곳" else "오늘 가나자와 휴무 성지 없음" },
        progressLabel = { done, total -> "가나자와 진행도 $done / $total" },
        primaryBtn = "가장 가까운 성지 보기",
        secondaryBtn = "자유롭게 둘러보기"
    )
    else -> TicketCopy(
        stamp = "ARRIVED · 金沢",
        title = "欢迎来到金泽！",
        subtitle = "「欢迎来到花咲く街・金泽，巡礼之旅正式开始。」",
        sliderLabel = "向右滑动撕开金泽车票 →",
        stubHint = "沿虚线拉开检票",
        nearestPrefix = "距最近圣地",
        closedSummary = { n -> if (n > 0) "今日金泽有 $n 处圣地定休" else "今日金泽主要圣地均正常开放" },
        progressLabel = { done, total ->
            if (done == 0) "金泽圣地进度 0 / $total · 准备点亮第一站！"
            else "金泽圣地进度 $done / $total（${((done * 100f) / total.coerceAtLeast(1)).toInt()}%）"
        },
        primaryBtn = "去最近的圣地看看",
        secondaryBtn = "收下欢迎，开始自由探索"
    )
}

private data class TicketParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var rot: Float,
    var vrot: Float,
    var size: Float,
    val isGold: Boolean,
    val color: Color,
    var life: Float
)

private val NINE_MEMBER_AVATARS = listOf(
    R.drawable.avatar_kozue,
    R.drawable.avatar_ginko,
    R.drawable.avatar_sayaka,
    R.drawable.avatar_tsuzuri,
    R.drawable.avatar_kaho, // Center-highlighted
    R.drawable.avatar_kosuzu,
    R.drawable.avatar_rurino,
    R.drawable.avatar_megumi,
    R.drawable.avatar_hime
)

@Composable
fun KanazawaWelcomeTicketDialog(
    langCode: String,
    nearestSpot: Spot?,
    nearestDistanceLabel: String?,
    todayClosedKanazawaCount: Int,
    kanazawaCheckedCount: Int,
    kanazawaTotalCount: Int,
    isTestPreview: Boolean = false,
    onGoNearestSpot: (Spot) -> Unit,
    onDismiss: () -> Unit
) {
    val copy = remember(langCode) { ticketCopyFor(langCode) }
    val todayDateStr = remember {
        SimpleDateFormat("yyyy.MM.dd", Locale.US).format(Date())
    }
    val context = LocalContext.current
    val vibrator = remember(context) { resolveVibrator(context) }
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    val progressAnim = remember { Animatable(0f) }
    val detachAnim = remember { Animatable(0f) }
    var isTorn by remember { mutableStateOf(false) }
    var showRevealedPanel by remember { mutableStateOf(false) }
    var railWidthPx by remember { mutableFloatStateOf(0f) }
    var lastHapticTick by remember { mutableIntStateOf(0) }

    // Gold-leaf & sakura petal burst state
    var burstActive by remember { mutableStateOf(false) }
    var particleFrameTick by remember { mutableIntStateOf(0) }
    val particles = remember { mutableListOf<TicketParticle>() }

    LaunchedEffect(burstActive) {
        if (!burstActive) return@LaunchedEffect
        val colors = listOf(
            Color(0xFFF43F5E),
            Color(0xFFFB7185),
            Color(0xFFF59E0B),
            Color(0xFFFCD34D),
            Color(0xFFF9A8D4)
        )
        particles.clear()
        val rng = Random(System.currentTimeMillis())
        repeat(34) { idx ->
            val angle = rng.nextFloat() * (Math.PI * 2.0).toFloat()
            val speed = 3.5f + rng.nextFloat() * 7.5f
            particles.add(
                TicketParticle(
                    x = 0.12f + (idx % 6) * 0.15f + (rng.nextFloat() - 0.5f) * 0.06f,
                    y = 0.54f,
                    vx = cos(angle) * speed,
                    vy = sin(angle) * speed - 4.5f,
                    rot = rng.nextFloat() * 360f,
                    vrot = (rng.nextFloat() - 0.5f) * 14f,
                    size = 9f + rng.nextFloat() * 9f,
                    isGold = idx % 2 == 0,
                    color = colors[idx % colors.size],
                    life = 1f
                )
            )
        }
        val startNs = withFrameNanos { it }
        while (particles.any { it.life > 0.02f }) {
            val nowNs = withFrameNanos { it }
            val elapsedMs = (nowNs - startNs) / 1_000_000L
            if (elapsedMs > 1900L) break
            for (p in particles) {
                p.vx *= 0.985f
                p.vy += 0.24f
                p.rot += p.vrot
                p.life = (p.life - 0.016f).coerceAtLeast(0f)
            }
            particleFrameTick++
        }
        particles.clear()
        burstActive = false
    }

    val progress = progressAnim.value
    val detach = detachAnim.value
    val stampScale by animateFloatAsState(
        targetValue = if (showRevealedPanel) 1f else 2.0f,
        animationSpec = spring(dampingRatio = 0.52f, stiffness = 420f),
        label = "kanazawaStampScale"
    )
    val stampAlpha by animateFloatAsState(
        targetValue = if (showRevealedPanel) 1f else 0f,
        animationSpec = tween(220),
        label = "kanazawaStampAlpha"
    )

    fun triggerCompleteTear() {
        if (isTorn) return
        isTorn = true
        vibrateTearSnap(vibrator)
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        burstActive = true
        scope.launch {
            launch { progressAnim.animateTo(1f, tween(120)) }
            detachAnim.animateTo(1f, tween(360))
            delay(40)
            showRevealedPanel = true
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x700F172A))
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            // Ticket Column
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .zIndex(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // ===== TOP TICKET HALF =====
                val topCorners = if (showRevealedPanel) {
                    RoundedCornerShape(26.dp)
                } else {
                    RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp, bottomStart = 0.dp, bottomEnd = 0.dp)
                }

                Surface(
                    shape = topCorners,
                    color = Color.White,
                    shadowElevation = 18.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Hokuriku Shinkansen Rose-to-Gold Top Accent Stripe
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            Color(0xFFE11D48),
                                            Color(0xFFF43F5E),
                                            Color(0xFFD9A032)
                                        )
                                    )
                                )
                        )

                        // Hero Area
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color(0xFFFFF6F7),
                                            Color(0xFFFFFAF6),
                                            Color.White
                                        )
                                    )
                                )
                                .padding(horizontal = 18.dp, vertical = 14.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                // Top bar: Gold Stamp + Date + Close
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = Color(0xFFFDF7E7),
                                        border = BorderStroke(1.dp, Color(0x55C6922D))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(6.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(0xFFD9A032))
                                            )
                                            Text(
                                                text = if (isTestPreview) "${copy.stamp} · TEST" else copy.stamp,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color(0xFF9A6D18),
                                                letterSpacing = 0.5.sp
                                            )
                                        }
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = todayDateStr,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF94A3B8)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        IconButton(
                                            onClick = onDismiss,
                                            modifier = Modifier.size(26.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "关闭",
                                                tint = Color(0xFF94A3B8),
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }

                                Spacer(Modifier.height(6.dp))

                                // Route Line: HASUTABI PASS — KANAZAWA
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "HASUTABI PASS",
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 1.2.sp,
                                        color = Color(0xFF94A3B8)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .width(28.dp)
                                            .height(1.dp)
                                            .background(Color(0xFFCBD5E1))
                                    )
                                    Text(
                                        text = "KANAZAWA",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 1.2.sp,
                                        color = Color(0xFFE11D48)
                                    )
                                }

                                Spacer(Modifier.height(10.dp))

                                // 9-Member Chibi Ribbon (Kaho center-highlighted, lifts gently while tearing!)
                                Row(
                                    modifier = Modifier
                                        .graphicsLayer {
                                            val lift = if (showRevealedPanel) 0f else progress
                                            scaleX = 1f + lift * 0.045f
                                            scaleY = 1f + lift * 0.045f
                                            translationY = -lift * 6f
                                        },
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy((-8).dp)
                                ) {
                                    NINE_MEMBER_AVATARS.forEachIndexed { idx, resId ->
                                        val isCenter = idx == 4
                                        val avatarSize = if (isCenter) 44.dp else 35.dp
                                        Surface(
                                            shape = CircleShape,
                                            color = Color.White,
                                            border = BorderStroke(
                                                if (isCenter) 2.5.dp else 2.dp,
                                                Color.White
                                            ),
                                            shadowElevation = if (isCenter) 6.dp else 2.dp,
                                            modifier = Modifier
                                                .size(avatarSize)
                                                .zIndex(if (isCenter) 5f else (4 - kotlin.math.abs(idx - 4)).toFloat())
                                        ) {
                                            Image(
                                                painter = painterResource(resId),
                                                contentDescription = null,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .clip(CircleShape)
                                            )
                                        }
                                    }
                                }

                                Spacer(Modifier.height(12.dp))

                                Text(
                                    text = copy.title,
                                    fontSize = 21.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF0F172A),
                                    textAlign = TextAlign.Center
                                )

                                Spacer(Modifier.height(5.dp))

                                Text(
                                    text = copy.subtitle,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF64748B),
                                    textAlign = TextAlign.Center,
                                    lineHeight = 18.sp
                                )
                            }

                            // Slamming "済 · KANAZAWA" Arrival Stamp
                            if (stampAlpha > 0.01f) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(top = 34.dp, end = 2.dp)
                                        .size(62.dp)
                                        .graphicsLayer {
                                            alpha = stampAlpha
                                            scaleX = stampScale
                                            scaleY = stampScale
                                            rotationZ = -14f
                                        }
                                        .clip(CircleShape)
                                        .background(Color(0xB8FFF1F2))
                                        .border(2.5.dp, Color(0xCCE11D48), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "済",
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color(0xDDE11D48),
                                            lineHeight = 16.sp
                                        )
                                        Text(
                                            text = "KANAZAWA",
                                            fontSize = 7.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color(0xCCE11D48),
                                            letterSpacing = 0.5.sp
                                        )
                                    }
                                }
                            }
                        }

                        // ===== UNFOLDED ARRIVAL INFO PANEL (after tearing) =====
                        AnimatedVisibility(
                            visible = showRevealedPanel,
                            enter = expandVertically(
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioLowBouncy,
                                    stiffness = Spring.StiffnessMediumLow
                                )
                            ) + fadeIn(tween(260))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 18.dp, end = 18.dp, top = 2.dp, bottom = 18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = Color(0xFFF6F5F2),
                                    border = BorderStroke(1.dp, Color(0x0F0F172A)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 12.dp),
                                        verticalArrangement = Arrangement.spacedBy(9.dp)
                                    ) {
                                        if (nearestSpot != null) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(9.dp)
                                            ) {
                                                InfoEmojiBox("📍")
                                                Text(
                                                    text = "${copy.nearestPrefix}「${nearestSpot.localizedTitle(langCode)}」",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = Color(0xFF0F172A),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                if (!nearestDistanceLabel.isNullOrBlank()) {
                                                    Surface(
                                                        shape = RoundedCornerShape(999.dp),
                                                        color = Color(0xFFFFF1F2)
                                                    ) {
                                                        Text(
                                                            text = nearestDistanceLabel,
                                                            fontSize = 10.5.sp,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            color = Color(0xFFE11D48),
                                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(9.dp)
                                        ) {
                                            InfoEmojiBox("📅")
                                            Text(
                                                text = copy.closedSummary(todayClosedKanazawaCount),
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = Color(0xFF334155)
                                            )
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(9.dp)
                                        ) {
                                            InfoEmojiBox("✨")
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = copy.progressLabel(kanazawaCheckedCount, kanazawaTotalCount),
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = Color(0xFF0F172A)
                                                )
                                                Spacer(Modifier.height(5.dp))
                                                val pct = if (kanazawaTotalCount > 0) {
                                                    (kanazawaCheckedCount.toFloat() / kanazawaTotalCount).coerceIn(0.03f, 1f)
                                                } else 0.03f
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(5.dp)
                                                        .clip(RoundedCornerShape(999.dp))
                                                        .background(Color(0xFFE2E8F0))
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxWidth(pct)
                                                            .height(5.dp)
                                                            .clip(RoundedCornerShape(999.dp))
                                                            .background(
                                                                Brush.horizontalGradient(
                                                                    listOf(Color(0xFFF43F5E), Color(0xFFE11D48))
                                                                )
                                                            )
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                // Action Buttons
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (nearestSpot != null) {
                                        Button(
                                            onClick = { onGoNearestSpot(nearestSpot) },
                                            shape = RoundedCornerShape(999.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color(0xFFE11D48),
                                                contentColor = Color.White
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(44.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Explore,
                                                contentDescription = null,
                                                modifier = Modifier.size(17.dp)
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = copy.primaryBtn,
                                                fontSize = 13.5.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    OutlinedButton(
                                        onClick = onDismiss,
                                        shape = RoundedCornerShape(999.dp),
                                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = Color.White,
                                            contentColor = Color(0xFF475569)
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(40.dp)
                                    ) {
                                        Text(
                                            text = copy.secondaryBtn,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // ===== TEAR-OFF BOTTOM STUB (1:1 Finger Tracking!) =====
                if (!showRevealedPanel) {
                    val droopDp = with(density) { (progress * 14.dp.toPx()) + (detach * 110.dp.toPx()) }
                    val tiltDeg = (-progress * 5.2f) + (-detach * 10f)
                    val stubAlpha = (1f - detach * 1.15f).coerceIn(0f, 1f)

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                transformOrigin = TransformOrigin(1f, 0f)
                                translationY = droopDp
                                translationX = detach * 36f
                                rotationZ = tiltDeg
                                alpha = stubAlpha
                            }
                    ) {
                        // Perforated Tear Track with side semi-circle notches
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(22.dp)
                                .background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val cy = size.height / 2f
                                val startX = 16.dp.toPx()
                                val endX = size.width - 16.dp.toPx()
                                // Dashed base perforation
                                drawLine(
                                    color = Color(0xFFCBD5E1),
                                    start = Offset(startX, cy),
                                    end = Offset(endX, cy),
                                    strokeWidth = 2.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                                )
                                // Live glowing rose-gold cut progress
                                if (progress > 0.01f) {
                                    val cutEndX = startX + (endX - startX) * progress
                                    drawLine(
                                        brush = Brush.horizontalGradient(
                                            listOf(Color(0xFFE11D48), Color(0xFFF59E0B))
                                        ),
                                        start = Offset(startX, cy),
                                        end = Offset(cutEndX, cy),
                                        strokeWidth = 3.5.dp.toPx()
                                    )
                                }
                                // Left & right ticket notches
                                val notchR = 9.dp.toPx()
                                drawCircle(Color(0x700F172A), radius = notchR, center = Offset(0f, cy))
                                drawCircle(Color(0x700F172A), radius = notchR, center = Offset(size.width, cy))
                            }
                        }

                        // Tear-off Stub Card
                        Surface(
                            shape = RoundedCornerShape(
                                topStart = 0.dp,
                                topEnd = 0.dp,
                                bottomStart = 26.dp,
                                bottomEnd = 26.dp
                            ),
                            color = Color(0xFFFAF8F5),
                            shadowElevation = 14.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 16.dp)
                            ) {
                                // 1:1 Finger-tracking Slide-to-Tear Rail
                                val knobSizeDp = 42.dp
                                val railPadDp = 4.dp
                                val knobPx = with(density) { knobSizeDp.toPx() }
                                val padPx = with(density) { railPadDp.toPx() }

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(Color(0xFFF6F5F2))
                                        .border(1.5.dp, Color(0xFFE2E8F0), RoundedCornerShape(999.dp))
                                        .onSizeChanged { sz ->
                                            railWidthPx = (sz.width - knobPx - padPx * 2f).coerceAtLeast(1f)
                                        }
                                        .pointerInput(isTorn) {
                                            if (isTorn) return@pointerInput
                                            detectHorizontalDragGestures(
                                                onDragEnd = {
                                                    if (progressAnim.value >= 0.72f) {
                                                        triggerCompleteTear()
                                                    } else {
                                                        lastHapticTick = 0
                                                        scope.launch {
                                                            progressAnim.animateTo(
                                                                0f,
                                                                spring(
                                                                    dampingRatio = 0.72f,
                                                                    stiffness = 420f
                                                                )
                                                            )
                                                        }
                                                    }
                                                },
                                                onDragCancel = {
                                                    lastHapticTick = 0
                                                    scope.launch {
                                                        progressAnim.animateTo(
                                                            0f,
                                                            spring(dampingRatio = 0.72f, stiffness = 420f)
                                                        )
                                                    }
                                                },
                                                onHorizontalDrag = { change, dragAmount ->
                                                    change.consume()
                                                    if (isTorn || railWidthPx <= 1f) return@detectHorizontalDragGestures
                                                    val next = (progressAnim.value + dragAmount / railWidthPx).coerceIn(0f, 1f)
                                                    scope.launch { progressAnim.snapTo(next) }
                                                    // Nonlinear progressive tick curve: denser & stronger as finger nears the end,
                                                    // and fires cleanly in BOTH directions so sliding back & forth always feels alive!
                                                    val tickIndex = (next.pow(1.65f) * 20f).toInt()
                                                    if (tickIndex != lastHapticTick) {
                                                        lastHapticTick = tickIndex
                                                        if (next > 0.03f) {
                                                            vibrateProgressiveTick(vibrator, next)
                                                        }
                                                    }
                                                    if (next >= 0.96f) {
                                                        triggerCompleteTear()
                                                    }
                                                }
                                            )
                                        },
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    // Progress Tint Fill
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth((progress + 0.1f).coerceIn(0f, 1f))
                                            .height(50.dp)
                                            .background(
                                                Brush.horizontalGradient(
                                                    listOf(Color(0x1EE11D48), Color(0x24F59E0B))
                                                )
                                            )
                                    )

                                    // Center Prompt Label (fades smoothly as knob slides)
                                    Text(
                                        text = copy.sliderLabel,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF475569).copy(alpha = (1f - progress * 1.5f).coerceIn(0f, 1f)),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 34.dp)
                                    )

                                    // Draggable Scissors Pull-Tab Knob
                                    Box(
                                        modifier = Modifier
                                            .padding(start = railPadDp)
                                            .offset {
                                                IntOffset((progress * railWidthPx).roundToInt(), 0)
                                            }
                                            .size(knobSizeDp)
                                            .graphicsLayer { rotationZ = progress * 28f }
                                            .clip(CircleShape)
                                            .background(
                                                Brush.linearGradient(
                                                    listOf(Color(0xFFF43F5E), Color(0xFFE11D48))
                                                )
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ContentCut,
                                            contentDescription = "向右滑动撕开",
                                            tint = Color.White,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }

                                Spacer(Modifier.height(9.dp))

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "NO. 103-105 · HOKURIKU",
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF94A3B8),
                                        letterSpacing = 0.6.sp
                                    )
                                    Text(
                                        text = copy.stubHint,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF94A3B8)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Gold-leaf & Sakura Particle Burst Overlay
            if (burstActive && particleFrameTick >= 0) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .zIndex(10f)
                ) {
                    val w = size.width
                    val h = size.height
                    for (p in particles) {
                        if (p.life <= 0.02f) continue
                        // Update pixel offsets using normalized start + accumulated velocity
                        val px = p.x * w + p.vx * (1f - p.life) * 52f
                        val py = p.y * h + p.vy * (1f - p.life) * 38f
                        rotate(p.rot, pivot = Offset(px, py)) {
                            if (p.isGold) {
                                drawRect(
                                    color = p.color.copy(alpha = p.life),
                                    topLeft = Offset(px - p.size * 0.5f, py - p.size * 0.35f),
                                    size = Size(p.size, p.size * 0.7f)
                                )
                            } else {
                                drawOval(
                                    color = p.color.copy(alpha = p.life),
                                    topLeft = Offset(px - p.size * 0.65f, py - p.size * 0.38f),
                                    size = Size(p.size * 1.3f, p.size * 0.76f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoEmojiBox(emoji: String) {
    Box(
        modifier = Modifier
            .size(26.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color.White)
            .border(1.dp, Color(0x0F0F172A), RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(text = emoji, fontSize = 13.sp)
    }
}
