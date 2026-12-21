package com.chikachi.hasunosora.pilgrimage.ui

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.roundToInt

private fun parseFocusPercent(focus: String?): Pair<Float, Float> {
    val parts = (focus ?: "50% 25%")
        .replace("%", "")
        .trim()
        .split(Regex("\\s+"))
        .mapNotNull { it.toFloatOrNull() }
    val x = parts.getOrNull(0)?.coerceIn(0f, 100f) ?: 50f
    val y = parts.getOrNull(1)?.coerceIn(0f, 100f) ?: 25f
    return x to y
}

private suspend fun fetchFullBitmapForFocus(urlStr: String): Bitmap? = withContext(Dispatchers.IO) {
    runCatching {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            connectTimeout = 10000
            readTimeout = 12000
            setRequestProperty("User-Agent", "Hasutabi/1.1")
        }
        conn.inputStream.use { BitmapFactory.decodeStream(it) }
    }.getOrNull()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpotImageFocusSheet(
    spotTitle: String,
    imageUrl: String,
    initialFocus: String?,
    strings: AppStrings,
    onSaveFocus: suspend (String) -> Result<Unit>,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val (initX, initY) = remember(initialFocus) { parseFocusPercent(initialFocus) }
    var focusX by remember { mutableFloatStateOf(initX) }
    var focusY by remember { mutableFloatStateOf(initY) }
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    var loading by remember { mutableStateOf(true) }
    var saving by remember { mutableStateOf(false) }
    var dragging by remember { mutableStateOf(false) }

    LaunchedEffect(imageUrl) {
        loading = true
        bitmap = fetchFullBitmapForFocus(imageUrl)
        loading = false
    }

    val titleText = when (strings.code) {
        "ja" -> "トリミング位置を調整"
        "en" -> "Adjust Image Framing"
        "ko" -> "이미지 구도 미세 조정"
        else -> "微调图片取景位置"
    }
    val hintText = when (strings.code) {
        "ja" -> "画像を指でドラッグして表示位置を調整（全ユーザーに反映）"
        "en" -> "Drag directly on the photo to set focal crop (global)"
        "ko" -> "사진을 손가락으로 직접 드래그해 구도를 맞추세요"
        else -> "直接用手指在图片上滑动调整展示位置，保存后全站生效"
    }
    val resetText = when (strings.code) {
        "ja" -> "中央に戻す"
        "en" -> "Center"
        "ko" -> "중앙 초기화"
        else -> "居中复位"
    }
    val saveText = when (strings.code) {
        "ja" -> "取景を保存（全端末同期）"
        "en" -> "Save Framing (Global)"
        "ko" -> "구도 저장 (전체 반영)"
        else -> "保存取景（全站生效）"
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFFF6F5F2),
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = titleText,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF0F172A)
                )
                Text(
                    text = "$spotTitle · $hintText",
                    fontSize = 11.5.sp,
                    color = Color(0xFF64748B),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Direct Touch-Drag Framing Frame (16:10 — exact card & map thumbnail aspect ratio)
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFF0F172A),
                border = BorderStroke(1.5.dp, if (dragging) Color(0xFFE11D48) else Color(0xFFEAECEF)),
                modifier = Modifier.fillMaxWidth()
            ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 10f)
                        .clip(RoundedCornerShape(18.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    val slotWPx = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
                    val slotHPx = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)
                    val bmp = bitmap

                    if (loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(26.dp),
                            strokeWidth = 2.5.dp,
                            color = Color(0xFFE11D48)
                        )
                    } else if (bmp != null) {
                        val bmpW = bmp.width.coerceAtLeast(1).toFloat()
                        val bmpH = bmp.height.coerceAtLeast(1).toFloat()
                        val baseScale = maxOf(slotWPx / bmpW, slotHPx / bmpH)
                        val drawWPx = bmpW * baseScale
                        val drawHPx = bmpH * baseScale
                        val extraW = (drawWPx - slotWPx).coerceAtLeast(0f)
                        val extraH = (drawHPx - slotHPx).coerceAtLeast(0f)
                        val drawWDp = with(density) { drawWPx.toDp() }
                        val drawHDp = with(density) { drawHPx.toDp() }

                        // CSS object-position mapping:
                        // focusX = 0% -> image left aligns with slot left (+extraW/2)
                        // focusX = 100% -> image right aligns with slot right (-extraW/2)
                        val transX = (0.5f - focusX / 100f) * extraW
                        val transY = (0.5f - focusY / 100f) * extraH

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .pointerInput(bmp, extraW, extraH) {
                                    awaitEachGesture {
                                        awaitFirstDown(requireUnconsumed = false)
                                        dragging = true
                                        do {
                                            val event = awaitPointerEvent()
                                            val pan = event.calculatePan()
                                            if (pan != Offset.Zero) {
                                                if (extraW > 1f) {
                                                    focusX = (focusX - (pan.x / extraW) * 100f).coerceIn(0f, 100f)
                                                }
                                                if (extraH > 1f) {
                                                    focusY = (focusY - (pan.y / extraH) * 100f).coerceIn(0f, 100f)
                                                }
                                                event.changes.forEach { ch ->
                                                    if (ch.positionChanged()) ch.consume()
                                                }
                                            }
                                        } while (event.changes.any { it.pressed })
                                        dragging = false
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = spotTitle,
                                contentScale = ContentScale.FillBounds,
                                modifier = Modifier
                                    .requiredSize(drawWDp, drawHDp)
                                    .graphicsLayer {
                                        translationX = transX
                                        translationY = transY
                                    }
                            )

                            // Crisp 3x3 Rule-of-Thirds guide overlay
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val lineColor = Color.White.copy(alpha = if (dragging) 0.55f else 0.25f)
                                val sw = 1.dp.toPx()
                                val thirdW = size.width / 3f
                                val thirdH = size.height / 3f
                                drawLine(lineColor, Offset(thirdW, 0f), Offset(thirdW, size.height), sw)
                                drawLine(lineColor, Offset(thirdW * 2f, 0f), Offset(thirdW * 2f, size.height), sw)
                                drawLine(lineColor, Offset(0f, thirdH), Offset(size.width, thirdH), sw)
                                drawLine(lineColor, Offset(0f, thirdH * 2f), Offset(size.width, thirdH * 2f), sw)
                            }

                            // Subtle live coordinate pill at top-right
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color(0xAA0F172A),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(8.dp)
                            ) {
                                Text(
                                    text = "${focusX.roundToInt()}% · ${focusY.roundToInt()}%",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Actions: Center Reset + Save
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        focusX = 50f
                        focusY = 50f
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(0.9f)
                        .height(44.dp)
                ) {
                    Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(resetText, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    enabled = !saving && bitmap != null,
                    onClick = {
                        saving = true
                        val formatted = "${focusX.roundToInt()}% ${focusY.roundToInt()}%"
                        scope.launch {
                            val res = onSaveFocus(formatted)
                            saving = false
                            res.onSuccess {
                                Toast.makeText(context, "取景位置已保存（$formatted）", Toast.LENGTH_SHORT).show()
                                onDismiss()
                            }.onFailure { err ->
                                Toast.makeText(context, err.message ?: "保存失败", Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE11D48)),
                    modifier = Modifier
                        .weight(1.4f)
                        .height(44.dp)
                ) {
                    if (saving) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                    } else {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(saveText, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
