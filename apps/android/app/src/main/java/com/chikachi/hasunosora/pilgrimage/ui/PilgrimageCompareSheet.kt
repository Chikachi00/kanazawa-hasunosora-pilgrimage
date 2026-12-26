package com.chikachi.hasunosora.pilgrimage.ui

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.core.content.FileProvider
import com.chikachi.hasunosora.pilgrimage.model.Spot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt

private enum class WatermarkStyle(val label: String) {
    MINIMAL("极简白框"),
    FILM("35mm 胶片"),
    WASHI("和纸印章"),
    FULL_BLEED("满幅浮层"),
    NONE("无水印")
}

private data class CropTransform(
    val scale: Float = 1f,
    val offsetXNorm: Float = 0f,
    val offsetYNorm: Float = 0f
) {
    val isModified: Boolean
        get() = scale > 1.01f || abs(offsetXNorm) > 0.004f || abs(offsetYNorm) > 0.004f
}

private fun clampCropTransform(
    bmp: Bitmap?,
    slotRatio: Float,
    scale: Float,
    offsetXNorm: Float,
    offsetYNorm: Float
): CropTransform {
    val clampedScale = scale.coerceIn(1f, 4f)
    val safeSlotRatio = slotRatio.coerceAtLeast(0.2f)
    val bmpRatio = if (bmp != null && bmp.height > 0) bmp.width.toFloat() / bmp.height.toFloat() else safeSlotRatio
    val fillWRatio = (if (bmpRatio > safeSlotRatio) bmpRatio / safeSlotRatio else 1f) * clampedScale
    val fillHRatio = (if (bmpRatio < safeSlotRatio) safeSlotRatio / bmpRatio else 1f) * clampedScale
    val maxX = ((fillWRatio - 1f).coerceAtLeast(0f)) / 2f
    val maxY = ((fillHRatio - 1f).coerceAtLeast(0f)) / 2f
    return CropTransform(
        scale = clampedScale,
        offsetXNorm = offsetXNorm.coerceIn(-maxX, maxX),
        offsetYNorm = offsetYNorm.coerceIn(-maxY, maxY)
    )
}

private fun spotCategoryLabel(sourceTag: String): String = when (sourceTag) {
    "activity", "activity_record" -> "活动记录"
    "prep", "junbi_hasu" -> "准备莲"
    "card" -> "卡面"
    "art", "comic_illustration" -> "插画漫画"
    "video", "pv_mv" -> "PV / MV"
    "wxm", "with_meets" -> "With×Meets"
    "seiyuu" -> "声优探店"
    "collab", "collab_venue" -> "联动场地"
    "other" -> "其他圣地"
    else -> "莲之空圣地"
}

private fun formatCoords(lat: Double, lng: Double): String {
    val latDir = if (lat >= 0) "N" else "S"
    val lngDir = if (lng >= 0) "E" else "W"
    return String.format(Locale.US, "%.4f°%s · %.4f°%s", abs(lat), latDir, abs(lng), lngDir)
}

private suspend fun loadBitmapFromUrl(urlStr: String, maxDim: Int = 1800): Bitmap? = withContext(Dispatchers.IO) {
    runCatching {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            instanceFollowRedirects = true
            connectTimeout = 10000
            readTimeout = 12000
            setRequestProperty("User-Agent", "Hasutabi/1.1")
        }
        val bytes = try {
            if (conn.responseCode !in 200..299) return@runCatching null
            conn.inputStream.use { it.readBytes() }
        } finally {
            conn.disconnect()
        }
        if (bytes.isEmpty()) return@runCatching null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        var sample = 1
        while (bounds.outWidth / (sample * 2) >= maxDim || bounds.outHeight / (sample * 2) >= maxDim) {
            sample *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
    }.getOrNull()
}

private suspend fun loadBitmapFromUri(context: Context, uri: Uri): Bitmap? = withContext(Dispatchers.IO) {
    runCatching {
        val maxDim = 1800
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, bounds)
        }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@runCatching null
        var sample = 1
        while (bounds.outWidth / (sample * 2) >= maxDim || bounds.outHeight / (sample * 2) >= maxDim) {
            sample *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        val raw = context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, opts)
        } ?: return@runCatching null
        if (raw.width <= maxDim && raw.height <= maxDim) {
            raw
        } else {
            val scale = maxDim.toFloat() / maxOf(raw.width, raw.height)
            val scaled = Bitmap.createScaledBitmap(raw, (raw.width * scale).toInt(), (raw.height * scale).toInt(), true)
            if (scaled !== raw) raw.recycle()
            scaled
        }
    }.getOrNull()
}

private fun drawCenterCropTransformed(
    canvas: Canvas,
    bmp: Bitmap,
    dst: RectF,
    transform: CropTransform,
    paint: Paint
) {
    val dstW = dst.width().coerceAtLeast(1f)
    val dstH = dst.height().coerceAtLeast(1f)
    val clamped = clampCropTransform(bmp, dstW / dstH, transform.scale, transform.offsetXNorm, transform.offsetYNorm)
    val baseScale = maxOf(dstW / bmp.width.coerceAtLeast(1), dstH / bmp.height.coerceAtLeast(1))
    val totalScale = baseScale * clamped.scale
    val drawW = bmp.width * totalScale
    val drawH = bmp.height * totalScale
    val dx = dst.centerX() - drawW / 2f + clamped.offsetXNorm * dstW
    val dy = dst.centerY() - drawH / 2f + clamped.offsetYNorm * dstH

    canvas.save()
    canvas.clipRect(dst)
    val matrix = Matrix().apply {
        postScale(totalScale, totalScale)
        postTranslate(dx, dy)
    }
    canvas.drawBitmap(bmp, matrix, paint)
    canvas.restore()
}

private fun renderComparisonBitmap(
    spot: Spot,
    refBitmap: Bitmap,
    userBitmap: Bitmap,
    layoutMode: Int, // 0 = 上下对比, 1 = 左右对比, 2 = 叠图融合
    overlayAlpha: Float,
    refTransform: CropTransform,
    userTransform: CropTransform,
    watermarkStyle: WatermarkStyle
): Bitmap {
    val isFullBleed = watermarkStyle == WatermarkStyle.FULL_BLEED
    val isFilm = watermarkStyle == WatermarkStyle.FILM
    val isWashi = watermarkStyle == WatermarkStyle.WASHI
    val isNone = watermarkStyle == WatermarkStyle.NONE

    val pad = when {
        isFullBleed -> 0f
        isNone -> 24f
        else -> 36f
    }
    val topExtra = if (isFilm) 46f else 0f
    val footerH = when (watermarkStyle) {
        WatermarkStyle.MINIMAL -> 114f
        WatermarkStyle.FILM -> 132f
        WatermarkStyle.WASHI -> 136f
        WatermarkStyle.FULL_BLEED -> 0f
        WatermarkStyle.NONE -> 0f
    }
    val gap = when {
        isFullBleed -> 4f
        isFilm -> 14f
        else -> 18f
    }

    val outW: Int
    val outH: Int
    when (layoutMode) {
        1 -> { // Side-by-side
            outW = 1600
            outH = (810 + topExtra + footerH).toInt()
        }
        2 -> { // Overlay
            outW = 1440
            outH = (960 + topExtra + footerH).toInt()
        }
        else -> { // Top-Bottom vertical collage
            outW = 1280
            outH = (1520 + topExtra + footerH).toInt()
        }
    }

    val bgColor = when (watermarkStyle) {
        WatermarkStyle.FILM -> android.graphics.Color.parseColor("#141519")
        WatermarkStyle.WASHI -> android.graphics.Color.parseColor("#FAF7F2")
        WatermarkStyle.FULL_BLEED -> android.graphics.Color.parseColor("#0F172A")
        else -> android.graphics.Color.parseColor("#FFFFFF")
    }

    val out = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(out)
    canvas.drawColor(bgColor)

    // 35mm film top sprocket strip
    if (isFilm) {
        val holePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.parseColor("#2B2E38")
        }
        val holeCount = if (layoutMode == 1) 14 else 11
        val holeW = 42f
        val holeH = 24f
        val availW = outW - pad * 2
        val step = (availW - holeW) / (holeCount - 1).coerceAtLeast(1)
        for (i in 0 until holeCount) {
            val x = pad + i * step
            canvas.drawRoundRect(RectF(x, 22f, x + holeW, 22f + holeH), 6f, 6f, holePaint)
        }
    }

    val imgPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    val contentTop = pad + topExtra
    val contentBottom = outH - pad - footerH

    when (layoutMode) {
        0 -> { // Top-Bottom
            val panelW = outW - pad * 2
            val panelH = (contentBottom - contentTop - gap) / 2f
            drawCenterCropTransformed(
                canvas, refBitmap,
                RectF(pad, contentTop, pad + panelW, contentTop + panelH),
                refTransform, imgPaint
            )
            drawCenterCropTransformed(
                canvas, userBitmap,
                RectF(pad, contentTop + panelH + gap, pad + panelW, contentTop + panelH * 2 + gap),
                userTransform, imgPaint
            )
        }
        1 -> { // Left-Right
            val panelW = (outW - pad * 2 - gap) / 2f
            val panelH = contentBottom - contentTop
            drawCenterCropTransformed(
                canvas, refBitmap,
                RectF(pad, contentTop, pad + panelW, contentTop + panelH),
                refTransform, imgPaint
            )
            drawCenterCropTransformed(
                canvas, userBitmap,
                RectF(pad + panelW + gap, contentTop, pad + panelW * 2 + gap, contentTop + panelH),
                userTransform, imgPaint
            )
        }
        else -> { // Overlay blend
            val panelW = outW - pad * 2
            val panelH = contentBottom - contentTop
            val dst = RectF(pad, contentTop, pad + panelW, contentTop + panelH)
            drawCenterCropTransformed(canvas, userBitmap, dst, userTransform, imgPaint)
            val blendPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                alpha = (overlayAlpha.coerceIn(0f, 1f) * 255).toInt()
            }
            drawCenterCropTransformed(canvas, refBitmap, dst, refTransform, blendPaint)
        }
    }

    val title = spot.nameZh.ifBlank { spot.nameJa }.take(24)
    val jaSub = if (spot.nameJa.isNotBlank() && spot.nameJa != title) spot.nameJa.take(28) else "Kanazawa Pilgrimage"
    val dateStr = SimpleDateFormat("yyyy.MM.dd", Locale.US).format(Date())
    val filmDateStr = SimpleDateFormat("''yy MM dd", Locale.US).format(Date())
    val coordsStr = formatCoords(spot.lat, spot.lng)

    when (watermarkStyle) {
        WatermarkStyle.MINIMAL -> {
            val footerTop = outH - footerH
            val titleP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.parseColor("#0F172A")
                textSize = 34f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val subP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.parseColor("#64748B")
                textSize = 23f
            }
            val brandP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.parseColor("#E11D48")
                textSize = 24f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.RIGHT
            }
            val dateP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.parseColor("#94A3B8")
                textSize = 21f
                textAlign = Paint.Align.RIGHT
            }
            canvas.drawText(title, pad, footerTop + 44f, titleP)
            canvas.drawText(jaSub, pad, footerTop + 80f, subP)
            canvas.drawText("HASUTABI · 圣地巡礼对比", outW - pad, footerTop + 44f, brandP)
            canvas.drawText(dateStr, outW - pad, footerTop + 80f, dateP)
        }

        WatermarkStyle.FILM -> {
            val footerTop = outH - footerH
            val titleP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.parseColor("#F8FAFC")
                textSize = 32f
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            }
            val coordP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.parseColor("#F59E0B")
                textSize = 22f
                typeface = Typeface.MONOSPACE
            }
            val codeP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.parseColor("#94A3B8")
                textSize = 21f
                typeface = Typeface.MONOSPACE
                textAlign = Paint.Align.RIGHT
            }
            val dateP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.parseColor("#FB923C")
                textSize = 28f
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                textAlign = Paint.Align.RIGHT
            }
            canvas.drawText(title, pad, footerTop + 44f, titleP)
            canvas.drawText(coordsStr, pad, footerTop + 82f, coordP)
            canvas.drawText("HASUTABI 400 · KANAZAWA", outW - pad, footerTop + 42f, codeP)
            canvas.drawText(filmDateStr, outW - pad, footerTop + 82f, dateP)
        }

        WatermarkStyle.WASHI -> {
            val footerTop = outH - footerH
            // Dashed tear line
            val dashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.parseColor("#D6CAB8")
                strokeWidth = 3f
                style = Paint.Style.STROKE
                pathEffect = DashPathEffect(floatArrayOf(14f, 10f), 0f)
            }
            canvas.drawLine(pad, footerTop + 6f, outW - pad, footerTop + 6f, dashPaint)

            // Category pill
            val catText = spotCategoryLabel(spot.sourceTag)
            val catTextP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.parseColor("#9A3412")
                textSize = 20f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val catW = catTextP.measureText(catText) + 26f
            val catBgP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.parseColor("#FFEDD5")
            }
            canvas.drawRoundRect(RectF(pad, footerTop + 20f, pad + catW, footerTop + 50f), 8f, 8f, catBgP)
            canvas.drawText(catText, pad + 13f, footerTop + 42f, catTextP)

            val titleP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.parseColor("#292524")
                textSize = 33f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val subP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.parseColor("#78716C")
                textSize = 21f
            }
            canvas.drawText(title, pad, footerTop + 88f, titleP)
            canvas.drawText("$jaSub · Kanazawa", pad, footerTop + 118f, subP)

            // Crimson square seal stamp on right
            val stampSize = 86f
            val stampRight = outW - pad
            val stampLeft = stampRight - stampSize
            val stampTop = footerTop + 24f
            val stampCx = stampLeft + stampSize / 2f
            val stampCy = stampTop + stampSize / 2f

            val dateP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.parseColor("#78716C")
                textSize = 21f
                textAlign = Paint.Align.RIGHT
            }
            canvas.drawText(dateStr, stampLeft - 22f, footerTop + 60f, dateP)
            canvas.drawText("HASUTABI", stampLeft - 22f, footerTop + 92f, dateP)

            canvas.save()
            canvas.rotate(-4f, stampCx, stampCy)
            val stampFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.parseColor("#0FDC2626")
            }
            val stampStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.parseColor("#DC2626")
                style = Paint.Style.STROKE
                strokeWidth = 4.5f
            }
            val stampTextP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.parseColor("#DC2626")
                textSize = 26f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            val stampRect = RectF(stampLeft, stampTop, stampRight, stampTop + stampSize)
            canvas.drawRoundRect(stampRect, 12f, 12f, stampFill)
            canvas.drawRoundRect(stampRect, 12f, 12f, stampStroke)
            canvas.drawText("金沢", stampCx, stampTop + 38f, stampTextP)
            canvas.drawText("巡礼", stampCx, stampTop + 70f, stampTextP)
            canvas.restore()
        }

        WatermarkStyle.FULL_BLEED -> {
            val scrimH = 190f
            val scrimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, outH - scrimH, 0f, outH.toFloat(),
                    intArrayOf(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.parseColor("#660F172A"),
                        android.graphics.Color.parseColor("#DB0F172A")
                    ),
                    floatArrayOf(0f, 0.45f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, outH - scrimH, outW.toFloat(), outH.toFloat(), scrimPaint)

            val mPad = 40f
            val titleP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.WHITE
                textSize = 38f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val subP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.parseColor("#CCFFFFFF")
                textSize = 23f
            }
            val brandP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.parseColor("#FDA4AF")
                textSize = 25f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.RIGHT
            }
            val coordP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.parseColor("#B8FFFFFF")
                textSize = 21f
                typeface = Typeface.MONOSPACE
                textAlign = Paint.Align.RIGHT
            }
            canvas.drawText(title, mPad, outH - 72f, titleP)
            canvas.drawText("$jaSub · $dateStr", mPad, outH - 34f, subP)
            canvas.drawText("HASUTABI", outW - mPad, outH - 72f, brandP)
            canvas.drawText(coordsStr, outW - mPad, outH - 34f, coordP)
        }

        WatermarkStyle.NONE -> Unit
    }

    return out
}

private suspend fun saveCompareBitmapToGallery(context: Context, bmp: Bitmap): Result<Uri> =
    withContext(Dispatchers.IO) {
        runCatching {
            val filename = "Hasutabi_Compare_${System.currentTimeMillis()}.png"
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/Hasutabi")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: error("无法创建相册图片")
            resolver.openOutputStream(uri)?.use { out ->
                if (!bmp.compress(Bitmap.CompressFormat.PNG, 96, out)) error("图片写入失败")
            } ?: error("无法写入相册")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
            }
            uri
        }
    }

private fun WatermarkStyle.localizedLabel(fs: FeatureStrings): String = when (this) {
    WatermarkStyle.MINIMAL -> fs.wmMinimal
    WatermarkStyle.FILM -> fs.wmFilm
    WatermarkStyle.WASHI -> fs.wmWashi
    WatermarkStyle.FULL_BLEED -> fs.wmFullBleed
    WatermarkStyle.NONE -> fs.wmNone
}

@Composable
private fun InteractiveComparePhotoSlot(
    bitmap: Bitmap?,
    loading: Boolean,
    placeholderText: String,
    resetLabel: String = "重置",
    cornerRadiusDp: androidx.compose.ui.unit.Dp,
    slotWidthPx: Float,
    slotHeightPx: Float,
    transform: CropTransform,
    onTransformChange: (CropTransform) -> Unit,
    onEmptyClick: (() -> Unit)?,
    backgroundColor: Color,
    borderColor: Color?,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val currentTransform by rememberUpdatedState(transform)
    val currentBmp by rememberUpdatedState(bitmap)
    val currentW by rememberUpdatedState(slotWidthPx.coerceAtLeast(1f))
    val currentH by rememberUpdatedState(slotHeightPx.coerceAtLeast(1f))
    val currentOnChange by rememberUpdatedState(onTransformChange)
    val currentOnEmptyClick by rememberUpdatedState(onEmptyClick)

    val animScale by animateFloatAsState(
        targetValue = transform.scale,
        animationSpec = spring(dampingRatio = 0.88f, stiffness = 700f),
        label = "slotScale"
    )
    val animOffsetX by animateFloatAsState(
        targetValue = transform.offsetXNorm,
        animationSpec = spring(dampingRatio = 0.88f, stiffness = 700f),
        label = "slotOffsetX"
    )
    val animOffsetY by animateFloatAsState(
        targetValue = transform.offsetYNorm,
        animationSpec = spring(dampingRatio = 0.88f, stiffness = 700f),
        label = "slotOffsetY"
    )

    val shape = RoundedCornerShape(cornerRadiusDp)
    val borderMod = if (borderColor != null) Modifier.border(1.dp, borderColor, shape) else Modifier

    Box(
        modifier = modifier
            .clip(shape)
            .background(backgroundColor)
            .then(borderMod)
            .pointerInput(Unit) {
                var lastTapTime = 0L
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val downTime = System.currentTimeMillis()
                    var totalMoved = 0f
                    var multiTouchUsed = false

                    do {
                        val event = awaitPointerEvent()
                        val bmp = currentBmp
                        if (bmp != null) {
                            val zoomChange = event.calculateZoom()
                            val panChange = event.calculatePan()
                            if (event.changes.size > 1) multiTouchUsed = true
                            totalMoved += hypot(panChange.x, panChange.y)

                            val hasTransformDelta = abs(zoomChange - 1f) > 0.001f || panChange != Offset.Zero
                            if (hasTransformDelta) {
                                val st = currentTransform
                                val nextScale = (st.scale * zoomChange).coerceIn(1f, 4f)
                                val nextX = st.offsetXNorm + panChange.x / currentW
                                val nextY = st.offsetYNorm + panChange.y / currentH
                                currentOnChange(
                                    clampCropTransform(
                                        bmp = bmp,
                                        slotRatio = currentW / currentH,
                                        scale = nextScale,
                                        offsetXNorm = nextX,
                                        offsetYNorm = nextY
                                    )
                                )
                                event.changes.forEach { change ->
                                    if (change.positionChanged()) change.consume()
                                }
                            }
                        }
                    } while (event.changes.any { it.pressed })

                    val upTime = System.currentTimeMillis()
                    val isTap = !multiTouchUsed && totalMoved < 18f && (upTime - downTime) < 280L
                    if (isTap) {
                        if (currentBmp == null) {
                            currentOnEmptyClick?.invoke()
                        } else if (upTime - lastTapTime < 300L) {
                            // Double-tap resets zoom & pan
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            currentOnChange(CropTransform())
                            lastTapTime = 0L
                        } else {
                            lastTapTime = upTime
                        }
                    }
                    down.consume()
                }
            },
        contentAlignment = Alignment.Center
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                strokeWidth = 2.dp,
                color = Color(0xFFE11D48)
            )
        } else if (bitmap != null) {
            val density = LocalDensity.current
            val bmpW = bitmap.width.coerceAtLeast(1).toFloat()
            val bmpH = bitmap.height.coerceAtLeast(1).toFloat()
            val safeSlotW = slotWidthPx.coerceAtLeast(1f)
            val safeSlotH = slotHeightPx.coerceAtLeast(1f)
            val baseScale = maxOf(safeSlotW / bmpW, safeSlotH / bmpH)
            val drawWDp = with(density) { (bmpW * baseScale).toDp() }
            val drawHDp = with(density) { (bmpH * baseScale).toDp() }

            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = placeholderText,
                contentScale = ContentScale.FillBounds,
                modifier = Modifier
                    .requiredSize(drawWDp, drawHDp)
                    .graphicsLayer {
                        scaleX = animScale
                        scaleY = animScale
                        translationX = animOffsetX * safeSlotW
                        translationY = animOffsetY * safeSlotH
                    }
            )
        } else {
            Text(
                text = placeholderText,
                fontSize = 12.sp,
                color = Color(0xFF94A3B8),
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
        }

        // Subtle Reset Pill when zoomed or panned
        AnimatedVisibility(
            visible = bitmap != null && transform.isModified,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(160)),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(6.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color(0xAA0F172A),
                modifier = Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onTransformChange(CropTransform())
                }
            ) {
                Text(
                    text = resetLabel,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PilgrimageCompareSheet(
    spot: Spot,
    referenceUrls: List<String>,
    strings: AppStrings = resolveAppStrings("auto"),
    onDismiss: () -> Unit
) {
    val fs = remember(strings.code) { strings.features() }
    val context = LocalContext.current
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedRefIdx by remember { mutableIntStateOf(0) }
    var layoutMode by remember { mutableIntStateOf(0) } // 0 = 上下拼图, 1 = 左右拼图, 2 = 叠图对比
    var watermarkStyle by remember { mutableStateOf(WatermarkStyle.MINIMAL) }
    var overlayAlpha by remember { mutableFloatStateOf(0.45f) }

    var refBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var loadingRef by remember { mutableStateOf(false) }
    var userBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var exporting by remember { mutableStateOf(false) }

    var refTransform by remember { mutableStateOf(CropTransform()) }
    var userTransform by remember { mutableStateOf(CropTransform()) }

    val activeRefUrl = referenceUrls.getOrNull(selectedRefIdx).orEmpty()

    LaunchedEffect(activeRefUrl) {
        if (activeRefUrl.isBlank()) {
            refBitmap = null
            return@LaunchedEffect
        }
        loadingRef = true
        refBitmap = loadBitmapFromUrl(activeRefUrl)
        refTransform = CropTransform()
        loadingRef = false
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                userBitmap = loadBitmapFromUri(context, uri)
                userTransform = CropTransform()
            }
        }
    }

    var pendingCameraUri by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf<Uri?>(null) }
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) {
            scope.launch {
                userBitmap = loadBitmapFromUri(context, uri)
                userTransform = CropTransform()
            }
        }
    }

    val dateStr = remember { SimpleDateFormat("yyyy.MM.dd", Locale.US).format(Date()) }
    val filmDateStr = remember { SimpleDateFormat("''yy MM dd", Locale.US).format(Date()) }
    val coordsStr = remember(spot.lat, spot.lng) { formatCoords(spot.lat, spot.lng) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFFF6F5F2),
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header + GPU Spring 3-Way Layout Switcher
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = fs.compareTitle,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF0F172A)
                    )
                    Text(
                        text = "${spot.localizedTitle(strings.code)} · ${fs.compareHint}",
                        fontSize = 11.sp,
                        color = Color(0xFF64748B),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xFFEAECEF),
                    modifier = Modifier
                        .width(144.dp)
                        .height(32.dp)
                ) {
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(3.dp)
                    ) {
                        val slotW = maxWidth / 3
                        val sliderOffset by animateDpAsState(
                            targetValue = slotW * layoutMode,
                            animationSpec = spring(dampingRatio = 0.78f, stiffness = 400f),
                            label = "compareModeSlider"
                        )
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Color.White,
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .width(slotW)
                                .fillMaxHeight()
                                .graphicsLayer {
                                    translationX = with(density) { sliderOffset.toPx() }
                                }
                        ) {}
                        Row(modifier = Modifier.fillMaxSize()) {
                            listOf(fs.compareModeVertical, fs.compareModeHorizontal, fs.compareModeOverlay).forEachIndexed { idx, lbl ->
                                val active = layoutMode == idx
                                val txtColor by animateColorAsState(
                                    targetValue = if (active) Color(0xFF0F172A) else Color(0xFF64748B),
                                    animationSpec = tween(160),
                                    label = "compareModeTxt"
                                )
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(999.dp))
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null
                                        ) {
                                            if (layoutMode != idx) {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                layoutMode = idx
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = lbl,
                                        fontSize = 11.5.sp,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        color = txtColor
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Reference selector if multiple photos exist
            if (referenceUrls.size > 1) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    itemsIndexed(referenceUrls) { idx, url ->
                        val picked = idx == selectedRefIdx
                        Box(
                            modifier = Modifier
                                .width(64.dp)
                                .height(42.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .border(
                                    width = if (picked) 2.dp else 1.dp,
                                    color = if (picked) Color(0xFFE11D48) else Color(0xFFE2E8F0),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable { selectedRefIdx = idx }
                        ) {
                            RemoteThumbnailImage(
                                url = url,
                                placeholderColor = Color(0xFFE2E8F0),
                                maxDim = 160,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }

            // Live Interactive Preview Canvas Card (morphs smoothly across layouts & watermarks)
            val cardBg by animateColorAsState(
                targetValue = when (watermarkStyle) {
                    WatermarkStyle.FILM -> Color(0xFF141519)
                    WatermarkStyle.WASHI -> Color(0xFFFAF7F2)
                    WatermarkStyle.FULL_BLEED -> Color(0xFF0F172A)
                    else -> Color.White
                },
                animationSpec = tween(240),
                label = "cardBg"
            )
            val cardBorder by animateColorAsState(
                targetValue = when (watermarkStyle) {
                    WatermarkStyle.FILM -> Color(0xFF272932)
                    WatermarkStyle.WASHI -> Color(0xFFE7DFD3)
                    WatermarkStyle.FULL_BLEED -> Color(0xFF1E293B)
                    else -> Color(0xFFEAECEF)
                },
                animationSpec = tween(240),
                label = "cardBorder"
            )
            val innerPad by animateDpAsState(
                targetValue = if (watermarkStyle == WatermarkStyle.FULL_BLEED) 0.dp else 10.dp,
                animationSpec = tween(220),
                label = "innerPad"
            )
            val slotCorner by animateDpAsState(
                targetValue = when (watermarkStyle) {
                    WatermarkStyle.FULL_BLEED -> 0.dp
                    WatermarkStyle.FILM -> 4.dp
                    else -> 10.dp
                },
                animationSpec = tween(220),
                label = "slotCorner"
            )

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = cardBg,
                border = BorderStroke(1.dp, cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(innerPad.coerceAtLeast(0.dp))
                    ) {
                        // 35mm Film Sprocket Strip
                        AnimatedVisibility(
                            visible = watermarkStyle == WatermarkStyle.FILM,
                            enter = expandVertically(spring(dampingRatio = 0.85f, stiffness = 380f)) + fadeIn(tween(200)),
                            exit = shrinkVertically(spring(dampingRatio = 0.85f, stiffness = 380f)) + fadeOut(tween(150))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp)
                                    .padding(bottom = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                repeat(9) {
                                    Box(
                                        modifier = Modifier
                                            .width(15.dp)
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(2.dp))
                                            .background(Color(0xFF2B2E38))
                                    )
                                }
                            }
                        }

                        // Shared-Bounds Morphing Photo Stage (smooth spring transition between 上下 / 左右 / 叠图)
                        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                            val stageW = maxWidth
                            val gap = if (watermarkStyle == WatermarkStyle.FULL_BLEED) 2.dp else 6.dp
                            val morphSpring = spring<androidx.compose.ui.unit.Dp>(
                                dampingRatio = 0.84f,
                                stiffness = 340f
                            )

                            val topBottomSlotH = stageW * (9f / 16f)
                            val sideSlotW = (stageW - gap) / 2f
                            val sideSlotH = sideSlotW * (3f / 4f)
                            val overlaySlotH = stageW * (3f / 4f)

                            val targetStageH = when (layoutMode) {
                                0 -> topBottomSlotH * 2 + gap
                                1 -> sideSlotH
                                else -> overlaySlotH
                            }
                            val targetRefX = 0.dp
                            val targetRefY = 0.dp
                            val targetRefW = if (layoutMode == 1) sideSlotW else stageW
                            val targetRefH = when (layoutMode) {
                                0 -> topBottomSlotH
                                1 -> sideSlotH
                                else -> overlaySlotH
                            }

                            val targetUserX = if (layoutMode == 1) sideSlotW + gap else 0.dp
                            val targetUserY = if (layoutMode == 0) topBottomSlotH + gap else 0.dp
                            val targetUserW = if (layoutMode == 1) sideSlotW else stageW
                            val targetUserH = when (layoutMode) {
                                0 -> topBottomSlotH
                                1 -> sideSlotH
                                else -> overlaySlotH
                            }

                            val animStageH by animateDpAsState(targetStageH, morphSpring, label = "stageH")
                            val animRefX by animateDpAsState(targetRefX, morphSpring, label = "refX")
                            val animRefY by animateDpAsState(targetRefY, morphSpring, label = "refY")
                            val animRefW by animateDpAsState(targetRefW, morphSpring, label = "refW")
                            val animRefH by animateDpAsState(targetRefH, morphSpring, label = "refH")

                            val animUserX by animateDpAsState(targetUserX, morphSpring, label = "userX")
                            val animUserY by animateDpAsState(targetUserY, morphSpring, label = "userY")
                            val animUserW by animateDpAsState(targetUserW, morphSpring, label = "userW")
                            val animUserH by animateDpAsState(targetUserH, morphSpring, label = "userH")

                            val animRefAlpha by animateFloatAsState(
                                targetValue = if (layoutMode == 2) overlayAlpha else 1f,
                                animationSpec = spring(dampingRatio = 0.86f, stiffness = 360f),
                                label = "refAlpha"
                            )

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(animStageH)
                            ) {
                                // User Real-World Photo Slot (underneath in Overlay mode)
                                val safeCorner = slotCorner.coerceAtLeast(0.dp)
                                InteractiveComparePhotoSlot(
                                    bitmap = userBitmap,
                                    loading = false,
                                    placeholderText = if (layoutMode == 2) fs.compareTapToOverlay else fs.compareTapToImport,
                                    resetLabel = fs.compareReset,
                                    cornerRadiusDp = safeCorner,
                                    slotWidthPx = with(density) { animUserW.coerceAtLeast(1.dp).toPx() },
                                    slotHeightPx = with(density) { animUserH.coerceAtLeast(1.dp).toPx() },
                                    transform = userTransform,
                                    onTransformChange = { userTransform = it },
                                    onEmptyClick = {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    backgroundColor = if (watermarkStyle == WatermarkStyle.FILM) Color(0xFF1F222B) else Color(0xFFF8FAFC),
                                    borderColor = if (userBitmap == null && watermarkStyle != WatermarkStyle.FULL_BLEED) Color(0xFFE2E8F0) else null,
                                    modifier = Modifier
                                        .zIndex(1f)
                                        .offset {
                                            IntOffset(
                                                with(density) { animUserX.toPx() }.roundToInt(),
                                                with(density) { animUserY.toPx() }.roundToInt()
                                            )
                                        }
                                        .width(animUserW.coerceAtLeast(1.dp))
                                        .height(animUserH.coerceAtLeast(1.dp))
                                )

                                // Reference Anime/Card Photo Slot (glides over user photo in Overlay mode)
                                InteractiveComparePhotoSlot(
                                    bitmap = refBitmap,
                                    loading = loadingRef,
                                    placeholderText = "Ref",
                                    resetLabel = fs.compareReset,
                                    cornerRadiusDp = safeCorner,
                                    slotWidthPx = with(density) { animRefW.coerceAtLeast(1.dp).toPx() },
                                    slotHeightPx = with(density) { animRefH.coerceAtLeast(1.dp).toPx() },
                                    transform = refTransform,
                                    onTransformChange = { refTransform = it },
                                    onEmptyClick = null,
                                    backgroundColor = if (layoutMode == 2) Color.Transparent else if (watermarkStyle == WatermarkStyle.FILM) Color(0xFF1F222B) else Color(0xFFF1F5F9),
                                    borderColor = null,
                                    modifier = Modifier
                                        .zIndex(2f)
                                        .offset {
                                            IntOffset(
                                                with(density) { animRefX.toPx() }.roundToInt(),
                                                with(density) { animRefY.toPx() }.roundToInt()
                                            )
                                        }
                                        .width(animRefW.coerceAtLeast(1.dp))
                                        .height(animRefH.coerceAtLeast(1.dp))
                                        .graphicsLayer { alpha = animRefAlpha.coerceIn(0f, 1f) }
                                )
                            }
                        }

                        // Footer Watermark (Animated across styles; FULL_BLEED renders as overlay below)
                        AnimatedContent(
                            targetState = watermarkStyle,
                            transitionSpec = {
                                fadeIn(tween(200)) togetherWith fadeOut(tween(150))
                            },
                            label = "watermarkFooter"
                        ) { style ->
                            when (style) {
                                WatermarkStyle.MINIMAL -> {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 8.dp, start = 4.dp, end = 4.dp, bottom = 2.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = spot.nameZh.ifBlank { spot.nameJa },
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color(0xFF0F172A),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = spot.nameJa.ifBlank { "Kanazawa Pilgrimage" },
                                                fontSize = 9.5.sp,
                                                color = Color(0xFF64748B),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = "HASUTABI · 圣地巡礼对比",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFFE11D48)
                                            )
                                            Text(
                                                text = dateStr,
                                                fontSize = 9.5.sp,
                                                color = Color(0xFF94A3B8)
                                            )
                                        }
                                    }
                                }

                                WatermarkStyle.FILM -> {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 10.dp, start = 4.dp, end = 4.dp, bottom = 2.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Bottom
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = spot.nameZh.ifBlank { spot.nameJa },
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                fontFamily = FontFamily.Monospace,
                                                color = Color(0xFFF8FAFC),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = coordsStr,
                                                fontSize = 9.sp,
                                                fontFamily = FontFamily.Monospace,
                                                color = Color(0xFFF59E0B)
                                            )
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = "HASUTABI 400 · KANAZAWA",
                                                fontSize = 8.5.sp,
                                                fontFamily = FontFamily.Monospace,
                                                color = Color(0xFF94A3B8)
                                            )
                                            Text(
                                                text = filmDateStr,
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                fontFamily = FontFamily.Monospace,
                                                color = Color(0xFFFB923C)
                                            )
                                        }
                                    }
                                }

                                WatermarkStyle.WASHI -> {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 8.dp)
                                            .drawBehind {
                                                drawLine(
                                                    color = Color(0xFFD6CAB8),
                                                    start = Offset(0f, 0f),
                                                    end = Offset(size.width, 0f),
                                                    strokeWidth = 2f,
                                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                                                )
                                            }
                                            .padding(top = 8.dp, start = 4.dp, end = 4.dp, bottom = 2.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Surface(
                                                    shape = RoundedCornerShape(4.dp),
                                                    color = Color(0xFFFFEDD5)
                                                ) {
                                                    Text(
                                                        text = spotCategoryLabel(spot.sourceTag),
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color(0xFF9A3412),
                                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                    )
                                                }
                                                Spacer(Modifier.height(3.dp))
                                                Text(
                                                    text = spot.nameZh.ifBlank { spot.nameJa },
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = Color(0xFF292524),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "${spot.nameJa.ifBlank { "Kanazawa" }} · Kanazawa",
                                                    fontSize = 9.sp,
                                                    color = Color(0xFF78716C),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Spacer(Modifier.width(8.dp))
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Column(horizontalAlignment = Alignment.End) {
                                                    Text(dateStr, fontSize = 9.sp, color = Color(0xFF78716C))
                                                    Text("HASUTABI", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF78716C))
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .size(34.dp)
                                                        .graphicsLayer { rotationZ = -4f }
                                                        .clip(RoundedCornerShape(5.dp))
                                                        .background(Color(0x0ADC2626))
                                                        .border(1.5.dp, Color(0xFFDC2626), RoundedCornerShape(5.dp)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = "金沢\n巡礼",
                                                        fontSize = 9.5.sp,
                                                        lineHeight = 11.sp,
                                                        fontWeight = FontWeight.Black,
                                                        color = Color(0xFFDC2626),
                                                        textAlign = TextAlign.Center
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                WatermarkStyle.FULL_BLEED, WatermarkStyle.NONE -> {
                                    Spacer(Modifier.height(0.dp))
                                }
                            }
                        }
                    }

                    // Full-Bleed Gradient Watermark Overlay
                    androidx.compose.animation.AnimatedVisibility(
                        visible = watermarkStyle == WatermarkStyle.FULL_BLEED,
                        enter = fadeIn(tween(220)),
                        exit = fadeOut(tween(150)),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color(0x660F172A),
                                            Color(0xDB0F172A)
                                        )
                                    )
                                )
                                .padding(start = 12.dp, end = 12.dp, top = 26.dp, bottom = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = spot.nameZh.ifBlank { spot.nameJa },
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${spot.nameJa.ifBlank { "Kanazawa" }} · $dateStr",
                                    fontSize = 9.5.sp,
                                    color = Color(0xCCFFFFFF),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "HASUTABI",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFFFDA4AF),
                                    letterSpacing = 0.8.sp
                                )
                                Text(
                                    text = coordsStr,
                                    fontSize = 8.5.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = Color(0xB8FFFFFF)
                                )
                            }
                        }
                    }
                }
            }

            // Smoothly expandable Overlay Opacity Slider (only in 叠图 mode)
            AnimatedVisibility(
                visible = layoutMode == 2,
                enter = expandVertically(spring(dampingRatio = 0.85f, stiffness = 360f)) + fadeIn(tween(180)),
                exit = shrinkVertically(spring(dampingRatio = 0.85f, stiffness = 360f)) + fadeOut(tween(140))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp)
                ) {
                    Text(
                        text = "${fs.compareOverlayAlpha} ${(overlayAlpha * 100).toInt()}%",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF64748B)
                    )
                    Slider(
                        value = overlayAlpha,
                        onValueChange = { overlayAlpha = it },
                        valueRange = 0f..1f,
                        colors = SliderDefaults.colors(
                            thumbColor = Color(0xFFE11D48),
                            activeTrackColor = Color(0xFFE11D48)
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 5 Watermark Style Pills
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(WatermarkStyle.entries) { style ->
                    val active = watermarkStyle == style
                    val pillBg by animateColorAsState(
                        targetValue = if (active) Color(0xFF0F172A) else Color.White,
                        animationSpec = tween(160),
                        label = "wmPillBg"
                    )
                    val pillText by animateColorAsState(
                        targetValue = if (active) Color.White else Color(0xFF475569),
                        animationSpec = tween(160),
                        label = "wmPillText"
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = pillBg,
                        border = BorderStroke(1.dp, if (active) Color(0xFF0F172A) else Color(0xFFEAECEF)),
                        modifier = Modifier.clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            if (watermarkStyle != style) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                watermarkStyle = style
                            }
                        }
                    ) {
                        Text(
                            text = style.localizedLabel(fs),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = pillText,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Import from Gallery / Take Photo row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, Color(0xFFEAECEF)),
                    modifier = Modifier
                        .weight(1f)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 11.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = Color(0xFF334155), modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(fs.comparePickPhoto, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, Color(0xFFEAECEF)),
                    modifier = Modifier
                        .weight(1f)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            runCatching {
                                val dir = File(context.cacheDir, "compare_camera").apply { mkdirs() }
                                val file = File(dir, "shot_${System.currentTimeMillis()}.jpg")
                                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                                pendingCameraUri = uri
                                cameraLauncher.launch(uri)
                            }.onFailure {
                                Toast.makeText(context, "唤起相机失败：${it.message}", Toast.LENGTH_SHORT).show()
                            }
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 11.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null, tint = Color(0xFF334155), modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(fs.compareTakePhoto, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                    }
                }
            }

            // Export High-Res Collage Button
            Button(
                onClick = {
                    val r = refBitmap
                    val u = userBitmap
                    if (r == null || u == null || exporting) return@Button
                    exporting = true
                    scope.launch {
                        val rendered = withContext(Dispatchers.Default) {
                            renderComparisonBitmap(
                                spot = spot,
                                refBitmap = r,
                                userBitmap = u,
                                layoutMode = layoutMode,
                                overlayAlpha = overlayAlpha,
                                refTransform = refTransform,
                                userTransform = userTransform,
                                watermarkStyle = watermarkStyle
                            )
                        }
                        val res = saveCompareBitmapToGallery(context, rendered)
                        exporting = false
                        res.onSuccess {
                            Toast.makeText(context, fs.compareSavedToast, Toast.LENGTH_LONG).show()
                            onDismiss()
                        }.onFailure { err ->
                            Toast.makeText(context, "${fs.compareSaveFailPrefix}${err.message}", Toast.LENGTH_LONG).show()
                        }
                    }
                },
                enabled = !exporting && refBitmap != null && userBitmap != null,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE11D48)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
            ) {
                if (exporting) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                } else {
                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(fs.compareSaveBtn, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
