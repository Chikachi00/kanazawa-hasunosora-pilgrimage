package com.chikachi.hasunosora.pilgrimage.ui

import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

object RemoteImageCache {
    private val thumbCache = object : LruCache<String, ImageBitmap>(120) {}
    private val hdCache = object : LruCache<String, ImageBitmap>(24) {}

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
        modifier = modifier.background(placeholderColor),
        contentAlignment = Alignment.Center
    ) {
        val bmp = bitmap
        if (bmp != null) {
            Image(
                bitmap = bmp,
                contentDescription = null,
                contentScale = contentScale,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            fallback()
        }
    }
}
