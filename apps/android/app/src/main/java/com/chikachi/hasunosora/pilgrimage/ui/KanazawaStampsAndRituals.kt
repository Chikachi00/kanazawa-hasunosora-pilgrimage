package com.chikachi.hasunosora.pilgrimage.ui

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Suppress("DEPRECATION")
fun vibrateStampFeedback(context: Context, doublePulse: Boolean = false) {
    val vibrator = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
        } else {
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }.getOrNull() ?: return
    if (!vibrator.hasVibrator()) return
    runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (doublePulse) {
                vibrator.vibrate(
                    VibrationEffect.createWaveform(
                        longArrayOf(0L, 28L, 26L, 50L),
                        intArrayOf(0, 225, 0, 255),
                        -1
                    )
                )
            } else {
                vibrator.vibrate(VibrationEffect.createOneShot(28L, 220))
            }
        } else {
            vibrator.vibrate(if (doublePulse) 60L else 28L)
        }
    }
}

data class KanazawaLandmarkStamp(
    val id: String,
    val nameZh: String,
    val kanji: String,
    val emoji: String,
    val title: String,
    val quoteZh: String,
    val quoteJa: String,
    val quoteEn: String,
    val quoteKo: String,
    val lat: Double,
    val lng: Double,
    val radiusMeters: Double,
    val accentColor: Color,
    val softBgColor: Color
) {
    fun localizedQuote(langCode: String): String = when (langCode) {
        "ja" -> quoteJa
        "en" -> quoteEn
        "ko" -> quoteKo
        else -> quoteZh
    }
}

val KANAZAWA_LANDMARK_STAMPS: List<KanazawaLandmarkStamp> = listOf(
    KanazawaLandmarkStamp(
        id = "utatsuyama",
        nameZh = "卯辰山见晴台",
        kanji = "卯辰山",
        emoji = "🌅",
        title = "展望 · 卯辰山",
        quoteZh = "「从这里俯瞰的金泽全景，正是莲之空大家眺望过的风景。」",
        quoteJa = "「ここから見下ろす金沢の景色は、蓮ノ空のみんなが見ていた風景そのもの。」",
        quoteEn = "\"The panoramic view of Kanazawa from here is the exact skyline Hasunosora gazed upon.\"",
        quoteKo = "「이곳에서 내려다보는 가나자와의 풍경은 하스노소라 멤버들이 바라보던 바로 그 하늘입니다.」",
        lat = 36.5718,
        lng = 136.6801,
        radiusMeters = 250.0,
        accentColor = Color(0xFFEA580C),
        softBgColor = Color(0xFFFFF7ED)
    ),
    KanazawaLandmarkStamp(
        id = "tsuzumi",
        nameZh = "金泽站·鼓门",
        kanji = "鼓門",
        emoji = "⛩️",
        title = "始点 · 鼓門",
        quoteZh = "「穿过红漆鼓门，花咲く街的故事就在眼前展开。」",
        quoteJa = "「朱色の鼓門をくぐれば、花咲く街の物語が目の前に広がります。」",
        quoteEn = "\"Step through Tsuzumi-mon Gate, and the story of the blooming city unfolds before you.\"",
        quoteKo = "「붉은 쓰즈미몬을 지나면 꽃 피는 거리의 이야기가 눈앞에 펼쳐집니다.」",
        lat = 36.578081,
        lng = 136.648176,
        radiusMeters = 220.0,
        accentColor = Color(0xFFE11D48),
        softBgColor = Color(0xFFFFF1F2)
    ),
    KanazawaLandmarkStamp(
        id = "kenrokuen",
        nameZh = "兼六园",
        kanji = "兼六園",
        emoji = "🌿",
        title = "庭園 · 兼六園",
        quoteZh = "「四季流转的回游庭园，每一步都是画中景。」",
        quoteJa = "「四季折々に移ろう回遊式庭園、一歩ごとに絵のような景色。」",
        quoteEn = "\"Through every turning season, each step in Kenroku-en feels like a living painting.\"",
        quoteKo = "「사계절이 흐르는 회유식 정원, 발걸음마다 한 폭의 그림 같은 풍경입니다.」",
        lat = 36.5621,
        lng = 136.6626,
        radiusMeters = 250.0,
        accentColor = Color(0xFF059669),
        softBgColor = Color(0xFFECFDF5)
    ),
    KanazawaLandmarkStamp(
        id = "higashi",
        nameZh = "东茶屋街",
        kanji = "茶屋街",
        emoji = "🏮",
        title = "茶屋 · ひがし",
        quoteZh = "「红壳格子与金箔微光，仿佛能听见悠扬的乐声。」",
        quoteJa = "「紅殻格子と金箔のきらめき、どこかから優しい音色が聞こえてきそう。」",
        quoteEn = "\"Vermilion latticework and shimmering gold leaf — you can almost hear the melody in the air.\"",
        quoteKo = "「붉은 격자창과 금박의 반짝임 사이로 부드러운 선율이 들려오는 듯합니다.」",
        lat = 36.5724,
        lng = 136.6669,
        radiusMeters = 200.0,
        accentColor = Color(0xFFB45309),
        softBgColor = Color(0xFFFEF3C7)
    ),
    KanazawaLandmarkStamp(
        id = "omicho",
        nameZh = "近江町市场",
        kanji = "近江町",
        emoji = "🍣",
        title = "市場 · 近江町",
        quoteZh = "「金泽的厨房热闹开市，记得尝一口海鲜与甜点！」",
        quoteJa = "「金沢の台所が賑わう時間、新鮮な海鮮と甘味もお忘れなく！」",
        quoteEn = "\"Kanazawa's lively kitchen is open — don't miss the fresh seafood and sweets!\"",
        quoteKo = "「활기찬 가나자와의 부엌, 신선한 해산물과 달콤한 디저트도 꼭 맛보세요!」",
        lat = 36.5718,
        lng = 136.6565,
        radiusMeters = 200.0,
        accentColor = Color(0xFF0284C7),
        softBgColor = Color(0xFFF0F9FF)
    )
)

private data class PetalParticle(
    var xNorm: Float,
    var yNorm: Float,
    var vx: Float,
    var vy: Float,
    var rot: Float,
    var vrot: Float,
    var size: Float,
    val color: Color,
    var life: Float
)

@Composable
fun CheckinPetalBurstOverlay(
    triggerKey: Int,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    var active by remember { mutableStateOf(false) }
    var tick by remember { mutableIntStateOf(0) }
    val particles = remember { mutableListOf<PetalParticle>() }

    LaunchedEffect(triggerKey) {
        if (triggerKey <= 0) return@LaunchedEffect
        val palette = listOf(accentColor, Color(0xFFF43F5E), Color(0xFFFCD34D), Color.White)
        particles.clear()
        val rng = Random(System.currentTimeMillis())
        repeat(22) { i ->
            val angle = rng.nextFloat() * (Math.PI * 2.0).toFloat()
            val speed = 2.6f + rng.nextFloat() * 5.2f
            val originX = if (i < 12) 0.28f else 0.80f
            val originY = if (i < 12) 0.80f else 0.26f
            particles.add(
                PetalParticle(
                    xNorm = originX,
                    yNorm = originY,
                    vx = cos(angle) * speed,
                    vy = sin(angle) * speed - 3.0f,
                    rot = rng.nextFloat() * 360f,
                    vrot = (rng.nextFloat() - 0.5f) * 16f,
                    size = 8f + rng.nextFloat() * 8f,
                    color = palette[i % palette.size],
                    life = 1f
                )
            )
        }
        active = true
        val startNs = withFrameNanos { it }
        while (particles.any { it.life > 0.02f }) {
            val nowNs = withFrameNanos { it }
            if ((nowNs - startNs) / 1_000_000L > 950L) break
            for (p in particles) {
                p.vx *= 0.97f
                p.vy += 0.22f
                p.rot += p.vrot
                p.life = (p.life - 0.024f).coerceAtLeast(0f)
            }
            tick++
        }
        particles.clear()
        active = false
    }

    if (active && tick >= 0) {
        Canvas(modifier = modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            for (p in particles) {
                if (p.life <= 0.02f) continue
                val px = p.xNorm * w + p.vx * (1f - p.life) * 44f
                val py = p.yNorm * h + p.vy * (1f - p.life) * 34f
                rotate(p.rot, pivot = Offset(px, py)) {
                    drawOval(
                        color = p.color.copy(alpha = p.life),
                        topLeft = Offset(px - p.size * 0.7f, py - p.size * 0.4f),
                        size = Size(p.size * 1.4f, p.size * 0.8f)
                    )
                }
            }
        }
    }
}

@Composable
fun LandmarkStampUnlockDialog(
    stamp: KanazawaLandmarkStamp,
    unlockedDate: String,
    langCode: String,
    isPreview: Boolean = false,
    onDismiss: () -> Unit
) {
    val rs = remember(langCode) { resolveRitualStrings(langCode) }
    val localizedStampTitle = rs.stampTitles[stamp.id] ?: stamp.title
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }

    val stampScale by animateFloatAsState(
        targetValue = if (shown) 1f else 2.1f,
        animationSpec = spring(dampingRatio = 0.50f, stiffness = 380f),
        label = "landmarkStampSlam"
    )
    val stampAlpha by animateFloatAsState(
        targetValue = if (shown) 1f else 0f,
        animationSpec = tween(220),
        label = "landmarkStampAlpha"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x700F172A))
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = Color.White,
                shadowElevation = 20.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    CheckinPetalBurstOverlay(
                        triggerKey = if (shown) 1 else 0,
                        accentColor = stamp.accentColor,
                        modifier = Modifier.matchParentSize()
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Color(0xFFFDF7E7),
                            border = BorderStroke(1.dp, Color(0x55C6922D))
                        ) {
                            Text(
                                text = if (isPreview) "LANDMARK STAMP · PREVIEW" else "LANDMARK STAMP UNLOCKED",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF9A6D18),
                                letterSpacing = 0.7.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        Spacer(Modifier.height(16.dp))

                        Box(
                            modifier = Modifier
                                .size(114.dp)
                                .graphicsLayer {
                                    scaleX = stampScale
                                    scaleY = stampScale
                                    alpha = stampAlpha
                                    rotationZ = -8f
                                }
                                .clip(CircleShape)
                                .background(stamp.softBgColor)
                                .border(3.5.dp, stamp.accentColor, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = stamp.emoji, fontSize = 30.sp)
                                Text(
                                    text = stamp.kanji,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black,
                                    color = stamp.accentColor,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = unlockedDate,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = stamp.accentColor.copy(alpha = 0.85f)
                                )
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        Text(
                            text = rs.stampUnlockedHeading(localizedStampTitle),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF0F172A),
                            textAlign = TextAlign.Center
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(
                            text = stamp.localizedQuote(langCode),
                            fontSize = 12.5.sp,
                            color = Color(0xFF475569),
                            textAlign = TextAlign.Center,
                            lineHeight = 19.sp
                        )

                        Spacer(Modifier.height(18.dp))

                        Button(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFE11D48),
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                        ) {
                            Text(
                                text = rs.stampSaveBtn,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun KanazawaStampWallCard(
    unlockedStamps: Map<String, String>,
    isAdmin: Boolean,
    langCode: String = "zh",
    onClickStamp: (KanazawaLandmarkStamp, String?, Boolean) -> Unit
) {
    val rs = remember(langCode) { resolveRitualStrings(langCode) }
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0x0D0F172A)),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = rs.stampWallTitle,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF0F172A)
                    )
                    Text(
                        text = if (isAdmin) rs.stampWallSubAdmin else rs.stampWallSubUser,
                        fontSize = 11.sp,
                        color = Color(0xFF94A3B8)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xFFFFF1F2)
                ) {
                    Text(
                        text = "${unlockedStamps.size} / ${KANAZAWA_LANDMARK_STAMPS.size}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFE11D48),
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                    )
                }
            }

            // 2 rows: 3 stamps on top, 2 stamps centered/aligned below
            val rows = KANAZAWA_LANDMARK_STAMPS.chunked(3)
            rows.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowItems.forEach { stamp ->
                        val date = unlockedStamps[stamp.id]
                        val unlocked = date != null
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFFF6F5F2),
                            border = BorderStroke(1.dp, Color(0x0A0F172A)),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable(enabled = unlocked || isAdmin) {
                                    onClickStamp(stamp, date, !unlocked)
                                }
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(60.dp)
                                        .graphicsLayer {
                                            rotationZ = if (unlocked) -7f else 0f
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (unlocked) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clip(CircleShape)
                                                .background(stamp.softBgColor)
                                                .border(2.2.dp, stamp.accentColor, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(text = stamp.emoji, fontSize = 18.sp)
                                                Text(
                                                    text = stamp.kanji,
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Black,
                                                    color = stamp.accentColor
                                                )
                                            }
                                        }
                                    } else {
                                        Canvas(modifier = Modifier.fillMaxSize()) {
                                            drawCircle(
                                                color = Color(0xFFCBD5E1),
                                                style = Stroke(
                                                    width = 1.8.dp.toPx(),
                                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                                                )
                                            )
                                        }
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier.alpha(0.42f)
                                        ) {
                                            Text(text = stamp.emoji, fontSize = 17.sp)
                                            Text(
                                                text = stamp.kanji,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF64748B)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = rs.stampNames[stamp.id] ?: stamp.nameZh,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (unlocked) Color(0xFF0F172A) else Color(0xFF64748B),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = date ?: rs.stampLockedLabel,
                                    fontSize = 9.sp,
                                    color = if (unlocked) stamp.accentColor else Color(0xFF94A3B8)
                                )
                            }
                        }
                    }
                    repeat(3 - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
