package com.chikachi.hasunosora.pilgrimage.util

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import kotlin.coroutines.coroutineContext

object ApkUpdateInstaller {

    suspend fun downloadApk(
        context: Context,
        downloadUrl: String,
        onProgress: (downloadedBytes: Long, totalBytes: Long) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
            val tempFile = File(updatesDir, "hasunosora-update.apk.tmp")
            val finalFile = File(updatesDir, "hasunosora-update.apk")
            if (tempFile.exists()) tempFile.delete()

            var currentUrl = downloadUrl
            var conn: HttpURLConnection? = null
            try {
                // Follow up to 6 redirects (GitHub Releases -> objects.githubusercontent.com)
                var hops = 0
                while (hops < 6) {
                    coroutineContext.ensureActive()
                    val c = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                        requestMethod = "GET"
                        instanceFollowRedirects = false
                        setRequestProperty("User-Agent", "HasunosoraPilgrimage-Android")
                        connectTimeout = 12000
                        readTimeout = 20000
                    }
                    val code = c.responseCode
                    if (code in listOf(301, 302, 303, 307, 308)) {
                        val loc = c.getHeaderField("Location")
                            ?: error("重定向缺少地址 ($code)")
                        c.disconnect()
                        currentUrl = URL(URL(currentUrl), loc).toString()
                        hops++
                        continue
                    }
                    if (code !in 200..299) {
                        c.disconnect()
                        error("下载失败 (HTTP $code)")
                    }
                    conn = c
                    break
                }

                val activeConn = conn ?: error("重定向次数过多")
                val totalBytes = activeConn.contentLengthLong
                var downloaded = 0L
                var lastEmit = 0L

                activeConn.inputStream.use { input ->
                    FileOutputStream(tempFile).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        while (true) {
                            coroutineContext.ensureActive()
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            downloaded += read
                            val now = System.currentTimeMillis()
                            if (now - lastEmit >= 80L || (totalBytes > 0 && downloaded >= totalBytes)) {
                                lastEmit = now
                                onProgress(downloaded, totalBytes)
                            }
                        }
                        output.flush()
                    }
                }
                activeConn.disconnect()

                if (downloaded < 100_000L) {
                    tempFile.delete()
                    error("下载文件不完整，请尝试浏览器下载")
                }
                if (finalFile.exists()) finalFile.delete()
                if (!tempFile.renameTo(finalFile)) {
                    tempFile.copyTo(finalFile, overwrite = true)
                    tempFile.delete()
                }
                onProgress(downloaded, if (totalBytes > 0) totalBytes else downloaded)
                finalFile
            } catch (e: Throwable) {
                conn?.disconnect()
                if (tempFile.exists()) tempFile.delete()
                throw e
            }
        }
    }

    fun launchSystemInstaller(context: Context, apkFile: File): Result<Unit> = runCatching {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}
