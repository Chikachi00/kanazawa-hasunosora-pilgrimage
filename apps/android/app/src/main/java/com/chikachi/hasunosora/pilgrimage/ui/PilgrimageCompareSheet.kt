package com.chikachi.hasunosora.pilgrimage.ui

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

private suspend fun loadBitmapFromUrl(urlStr: String): Bitmap? = withContext(Dispatchers.IO) {
    runCatching {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            connectTimeout = 10000
            readTimeout = 12000
            setRequestProperty("User-Agent", "Hasutabi/1.1")
        }
        conn.inputStream.use { BitmapFactory.decodeStream(it) }
    }.getOrNull()
}

private suspend fun loadBitmapFromUri(context: Context, uri: Uri): Bitmap? = withContext(Dispatchers.IO) {
    runCatching {
        context.contentResolver.openInputStream(uri)?.use { stream ->
            val raw = BitmapFactory.decodeStream(stream) ?: return@use null
            val maxDim = 1800
            if (raw.width <= maxDim && raw.height <= maxDim) raw
            else {
                val scale = maxDim.toFloat() / maxOf(raw.width, raw.height)
                Bitmap.createScaledBitmap(raw, (raw.width * scale).toInt(), (raw.height * scale).toInt(), true)
            }
        }
    }.getOrNull()
}

private fun drawCenterCrop(canvas: Canvas, bmp: Bitmap, dst: RectF, paint: Paint) {
    val srcRatio = bmp.width.toFloat() / bmp.height.coerceAtLeast(1)
    val dstRatio = dst.width() / dst.height().coerceAtLeast(1f)
    val srcRect = if (srcRatio > dstRatio) {
        val targetW = (bmp.height * dstRatio).toInt()
        val left = (bmp.width - targetW) / 2
        Rect(left, 0, left + targetW, bmp.height)
    } else {
        val targetH = (bmp.width / dstRatio).toInt()
        val top = (bmp.height - targetH) / 2
        Rect(0, top, bmp.width, top + targetH)
    }
    canvas.drawBitmap(bmp, srcRect, dst, paint)
}

private fun renderComparisonBitmap(
    spot: Spot,
    refBitmap: Bitmap,
    userBitmap: Bitmap,
    layoutMode: Int, // 0 = 上下对比, 1 = 左右对比, 2 = 叠图融合
    overlayAlpha: Float
): Bitmap {
    val pad = 36f
    val footerH = 112f
    val gap = 18f

    val outW: Int
    val outH: Int
    when (layoutMode) {
        1 -> { // Side-by-side 16:9ish
            outW = 1600
            outH = 920
        }
        2 -> { // Single overlay frame
            outW = 1440
            outH = 1040
        }
        else -> { // Top-bottom vertical collage (best for X / WeChat / Xiaohongshu)
            outW = 1280
            outH = 1640
        }
    }

    val out = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(out)
    canvas.drawColor(android.graphics.Color.parseColor("#FFFFFF"))

    val imgPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

    when (layoutMode) {
        0 -> { // Top-Bottom
            val panelW = outW - pad * 2
            val panelH = (outH - pad * 2 - footerH - gap) / 2f
            drawCenterCrop(canvas, refBitmap, RectF(pad, pad, pad + panelW, pad + panelH), imgPaint)
            drawCenterCrop(canvas, userBitmap, RectF(pad, pad + panelH + gap, pad + panelW, pad + panelH * 2 + gap), imgPaint)
        }
        1 -> { // Left-Right
            val panelW = (outW - pad * 2 - gap) / 2f
            val panelH = outH - pad * 2 - footerH
            drawCenterCrop(canvas, refBitmap, RectF(pad, pad, pad + panelW, pad + panelH), imgPaint)
            drawCenterCrop(canvas, userBitmap, RectF(pad + panelW + gap, pad, pad + panelW * 2 + gap, pad + panelH), imgPaint)
        }
        else -> { // Overlay blend
            val panelW = outW - pad * 2
            val panelH = outH - pad * 2 - footerH
            val dst = RectF(pad, pad, pad + panelW, pad + panelH)
            drawCenterCrop(canvas, userBitmap, dst, imgPaint)
            val blendPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                alpha = (overlayAlpha.coerceIn(0f, 1f) * 255).toInt()
            }
            drawCenterCrop(canvas, refBitmap, dst, blendPaint)
        }
    }

    // Watermark Footer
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

    val title = spot.nameZh.ifBlank { spot.nameJa }.take(24)
    val jaSub = if (spot.nameJa.isNotBlank() && spot.nameJa != title) spot.nameJa.take(28) else "Kanazawa Pilgrimage"
    val dateStr = SimpleDateFormat("yyyy.MM.dd", Locale.US).format(Date())

    canvas.drawText(title, pad, footerTop + 44f, titleP)
    canvas.drawText(jaSub, pad, footerTop + 80f, subP)
    canvas.drawText("HASUTABI · 圣地巡礼对比", outW - pad, footerTop + 44f, brandP)
    canvas.drawText(dateStr, outW - pad, footerTop + 80f, dateP)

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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PilgrimageCompareSheet(
    spot: Spot,
    referenceUrls: List<String>,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedRefIdx by remember { mutableIntStateOf(0) }
    var layoutMode by remember { mutableIntStateOf(0) } // 0 = 上下拼图, 1 = 左右拼图, 2 = 叠图对比
    var overlayAlpha by remember { mutableFloatStateOf(0.45f) }

    var refBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var loadingRef by remember { mutableStateOf(false) }
    var userBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var exporting by remember { mutableStateOf(false) }

    val activeRefUrl = referenceUrls.getOrNull(selectedRefIdx).orEmpty()

    LaunchedEffect(activeRefUrl) {
        if (activeRefUrl.isBlank()) {
            refBitmap = null
            return@LaunchedEffect
        }
        loadingRef = true
        refBitmap = loadBitmapFromUrl(activeRefUrl)
        loadingRef = false
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                userBitmap = loadBitmapFromUri(context, uri)
            }
        }
    }

    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) {
            scope.launch {
                userBitmap = loadBitmapFromUri(context, uri)
            }
        }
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
            // Header + Layout Mode Switcher
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "圣地实景对比拼图",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF0F172A)
                    )
                    Text(
                        text = spot.nameZh.ifBlank { spot.nameJa },
                        fontSize = 11.5.sp,
                        color = Color(0xFF64748B),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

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
                            listOf("上下", "左右", "叠图").forEachIndexed { idx, lbl ->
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

            // Live Preview Canvas Card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color.White,
                border = BorderStroke(1.dp, Color(0xFFEAECEF)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val rBmp = refBitmap
                    val uBmp = userBitmap

                    when (layoutMode) {
                        0 -> { // Top-Bottom preview
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(16f / 9f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFFF1F5F9)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (loadingRef) {
                                        CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp, color = Color(0xFFE11D48))
                                    } else if (rBmp != null) {
                                        Image(
                                            bitmap = rBmp.asImageBitmap(),
                                            contentDescription = "圣地原图",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(16f / 9f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFFF8FAFC))
                                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(10.dp))
                                        .clickable {
                                            photoPickerLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (uBmp != null) {
                                        Image(
                                            bitmap = uBmp.asImageBitmap(),
                                            contentDescription = "我的实景照",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Text("点击导入你的实景照片", fontSize = 12.5.sp, color = Color(0xFF94A3B8), fontWeight = FontWeight.Medium)
                                    }
                                }
                            }
                        }
                        1 -> { // Side-by-side preview
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(4f / 3f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFFF1F5F9)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (rBmp != null) {
                                        Image(
                                            bitmap = rBmp.asImageBitmap(),
                                            contentDescription = "圣地原图",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(4f / 3f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFFF8FAFC))
                                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(10.dp))
                                        .clickable {
                                            photoPickerLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (uBmp != null) {
                                        Image(
                                            bitmap = uBmp.asImageBitmap(),
                                            contentDescription = "我的实景照",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Text("导入实景照", fontSize = 12.sp, color = Color(0xFF94A3B8))
                                    }
                                }
                            }
                        }
                        else -> { // Overlay transparency compare
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(4f / 3f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFFF8FAFC))
                                        .clickable {
                                            photoPickerLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (uBmp != null) {
                                        Image(
                                            bitmap = uBmp.asImageBitmap(),
                                            contentDescription = "我的实景照",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Text("先导入你的实景照以叠加原图", fontSize = 12.sp, color = Color(0xFF94A3B8))
                                    }
                                    if (rBmp != null) {
                                        Image(
                                            bitmap = rBmp.asImageBitmap(),
                                            contentDescription = "半透明圣地原图",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .graphicsLayer { alpha = overlayAlpha }
                                        )
                                    }
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "原图叠层 ${(overlayAlpha * 100).toInt()}%",
                                        fontSize = 11.sp,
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
                        }
                    }

                    // Preview watermark strip
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = spot.nameZh.ifBlank { spot.nameJa },
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "HASUTABI · 圣地巡礼对比",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFE11D48)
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
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, Color(0xFFEAECEF)),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 11.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = Color(0xFF334155), modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("相册导入照片", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                    }
                }

                Surface(
                    onClick = {
                        runCatching {
                            val dir = File(context.cacheDir, "compare_camera").apply { mkdirs() }
                            val file = File(dir, "shot_${System.currentTimeMillis()}.jpg")
                            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                            pendingCameraUri = uri
                            cameraLauncher.launch(uri)
                        }.onFailure {
                            Toast.makeText(context, "唤起相机失败：${it.message}", Toast.LENGTH_SHORT).show()
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, Color(0xFFEAECEF)),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 11.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null, tint = Color(0xFF334155), modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("现场拍一张", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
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
                            renderComparisonBitmap(spot, r, u, layoutMode, overlayAlpha)
                        }
                        val res = saveCompareBitmapToGallery(context, rendered)
                        exporting = false
                        res.onSuccess {
                            Toast.makeText(context, "对比拼图已保存至 Pictures/Hasutabi！", Toast.LENGTH_LONG).show()
                            onDismiss()
                        }.onFailure { err ->
                            Toast.makeText(context, "保存失败：${err.message}", Toast.LENGTH_LONG).show()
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
                    Text("保存高清对比拼图到相册", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
