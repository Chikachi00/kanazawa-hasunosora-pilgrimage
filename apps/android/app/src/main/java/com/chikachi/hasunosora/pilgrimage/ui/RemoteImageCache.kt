package com.chikachi.hasunosora.pilgrimage.ui

import android.content.ContentValues
import android.content.Context
import android.graphics.BitmapFactory
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

object SpotFocusStore {
    var byUrl by mutableStateOf<Map<String, String>>(emptyMap())

    fun merge(updates: Map<String, String>) {
        if (updates.isNotEmpty()) {
            byUrl = byUrl + updates
        }
    }
}

private fun parseFocusXY(focus: String): Pair<Float, Float> {
    val parts = focus.replace("%", "").trim().split(Regex("\\s+")).mapNotNull { it.toFloatOrNull() }
    val x = parts.getOrNull(0)?.coerceIn(0f, 100f) ?: 50f
    val y = parts.getOrNull(1)?.coerceIn(0f, 100f) ?: 50f
    return x to y
}

object RemoteImageCache {
    // Byte-budgeted LruCache (in KB) to prevent OOM crashes when browsing HD galleries.
    private val maxHeapKb = (Runtime.getRuntime().maxMemory() / 1024L).toInt().coerceAtLeast(64 * 1024)
    private val thumbCache = object : LruCache<String, ImageBitmap>((maxHeapKb / 12).coerceIn(8 * 1024, 24 * 1024)) {
        override fun sizeOf(key: String, value: ImageBitmap): Int {
            return ((value.width.toLong() * value.height.toLong() * 4L) / 1024L).toInt().coerceAtLeast(1)
        }
    }
    private val hdCache = object : LruCache<String, ImageBitmap>((maxHeapKb / 10).coerceIn(16 * 1024, 48 * 1024)) {
        override fun sizeOf(key: String, value: ImageBitmap): Int {
            return ((value.width.toLong() * value.height.toLong() * 4L) / 1024L).toInt().coerceAtLeast(1)
        }
    }

    fun get(url: String, maxDim: Int): ImageBitmap? {
        return if (maxDim > 600) hdCache.get("$url@$maxDim") else thumbCache.get("$url@$maxDim")
    }

    fun getAnyCached(url: String): ImageBitmap? {
        return hdCache.get("$url@2048")
            ?: hdCache.get("$url@1400")
            ?: thumbCache.get("$url@480")
            ?: thumbCache.get("$url@360")
    }

    suspend fun load(url: String, maxDim: Int = 480): ImageBitmap? {
        get(url, maxDim)?.let { return it }
        return withContext(Dispatchers.IO) {
            runCatching {
                val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                    instanceFollowRedirects = true
                    connectTimeout = 8000
                    readTimeout = 12000
                    setRequestProperty("User-Agent", "HasunosoraPilgrimage/1.0 (Android)")
                }
                val bytes = conn.inputStream.use { it.readBytes() }
                conn.disconnect()
                if (bytes.isEmpty()) return@runCatching null

                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
                var sample = 1
                while (bounds.outWidth / (sample * 2) >= maxDim || bounds.outHeight / (sample * 2) >= maxDim) {
                    sample *= 2
                }
                val opts = BitmapFactory.Options().apply { inSampleSize = sample }
                val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)?.asImageBitmap()
                if (bmp != null) {
                    if (maxDim > 600) hdCache.put("$url@$maxDim", bmp)
                    else thumbCache.put("$url@$maxDim", bmp)
                }
                bmp
            }.getOrNull()
        }
    }

    suspend fun saveOriginalToGallery(
        context: Context,
        url: String,
        titleHint: String
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = true
                connectTimeout = 10000
                readTimeout = 15000
                setRequestProperty("User-Agent", "HasunosoraPilgrimage/1.0 (Android)")
            }
            val contentType = (conn.contentType ?: "").lowercase()
            val bytes = conn.inputStream.use { it.readBytes() }
            conn.disconnect()
            if (bytes.isEmpty()) error("图片内容为空")

            val (ext, mime) = when {
                contentType.contains("png") || url.lowercase().endsWith(".png") -> "png" to "image/png"
                contentType.contains("webp") || url.lowercase().endsWith(".webp") -> "webp" to "image/webp"
                else -> "jpg" to "image/jpeg"
            }
            val safeName = titleHint.replace(Regex("[^\\p{L}\\p{N}_-]"), "_").take(36).ifBlank { "hasunosora" }
            val fileName = "${safeName}_${System.currentTimeMillis()}.$ext"

            val resolver = context.contentResolver
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Images.Media.MIME_TYPE, mime)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/Hasunosora")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
            }
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: error("无法写入系统相册")
            try {
                resolver.openOutputStream(uri)?.use { out ->
                    out.write(bytes)
                } ?: error("无法打开相册输出流")

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    values.clear()
                    values.put(MediaStore.Images.Media.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                }
            } catch (e: Throwable) {
                runCatching { resolver.delete(uri, null, null) }
                throw e
            }
            fileName
        }
    }
}

@Composable
fun RemoteThumbnailImage(
    url: String?,
    placeholderColor: Color,
    modifier: Modifier = Modifier,
    maxDim: Int = 480,
    contentScale: ContentScale = ContentScale.Crop,
    fallback: @Composable () -> Unit = {}
) {
    var bitmap by remember(url, maxDim) {
        mutableStateOf(
            if (!url.isNullOrBlank()) {
                RemoteImageCache.get(url, maxDim) ?: RemoteImageCache.getAnyCached(url)
            } else {
                null
            }
        )
    }

    LaunchedEffect(url, maxDim) {
        if (url.isNullOrBlank()) {
            bitmap = null
            return@LaunchedEffect
        }
        val exact = RemoteImageCache.get(url, maxDim)
        if (exact != null) {
            bitmap = exact
        } else {
            val loaded = RemoteImageCache.load(url, maxDim)
            if (loaded != null) {
                bitmap = loaded
            }
        }
    }

    Box(
        modifier = modifier
            .background(placeholderColor)
            .clipToBounds(),
        contentAlignment = Alignment.Center
    ) {
        val bmp = bitmap
        val focusStr = if (!url.isNullOrBlank() && contentScale == ContentScale.Crop) {
            SpotFocusStore.byUrl[url]
        } else {
            null
        }
        if (bmp != null) {
            if (!focusStr.isNullOrBlank()) {
                val (fx, fy) = remember(focusStr) { parseFocusXY(focusStr) }
                val density = LocalDensity.current
                BoxWithConstraints(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    val slotW = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
                    val slotH = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)
                    val bmpW = bmp.width.coerceAtLeast(1).toFloat()
                    val bmpH = bmp.height.coerceAtLeast(1).toFloat()
                    val baseScale = maxOf(slotW / bmpW, slotH / bmpH)
                    val drawW = bmpW * baseScale
                    val drawH = bmpH * baseScale
                    val extraW = (drawW - slotW).coerceAtLeast(0f)
                    val extraH = (drawH - slotH).coerceAtLeast(0f)
                    Image(
                        bitmap = bmp,
                        contentDescription = null,
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier
                            .requiredSize(
                                with(density) { drawW.toDp() },
                                with(density) { drawH.toDp() }
                            )
                            .graphicsLayer {
                                translationX = (0.5f - fx / 100f) * extraW
                                translationY = (0.5f - fy / 100f) * extraH
                            }
                    )
                }
            } else {
                Image(
                    bitmap = bmp,
                    contentDescription = null,
                    contentScale = contentScale,
                    modifier = Modifier.fillMaxSize()
                )
            }
        } else {
            fallback()
        }
    }
}
