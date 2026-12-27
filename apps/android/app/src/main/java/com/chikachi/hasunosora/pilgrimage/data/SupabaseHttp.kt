package com.chikachi.hasunosora.pilgrimage.data

import kotlinx.serialization.json.Json
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

internal data class SupabaseHttpResponse(
    val code: Int,
    val body: String
) {
    val isSuccess: Boolean get() = code in 200..299
}

/**
 * Shared low-level HTTP & JSON helper for Supabase REST / Auth / Storage / Edge calls.
 * Centralizes timeouts, apikey/Bearer headers, UTF-8 body I/O, and connection cleanup.
 */
internal object SupabaseHttp {
    val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        coerceInputValues = true
    }

    fun encode(value: String): String = URLEncoder.encode(value, "UTF-8")

    fun request(
        method: String,
        url: String,
        accessToken: String? = null,
        includeApiKey: Boolean = true,
        headers: Map<String, String> = emptyMap(),
        body: ByteArray? = null,
        contentType: String? = if (body != null) "application/json" else null,
        connectTimeoutMs: Int = 10000,
        readTimeoutMs: Int = 10000
    ): SupabaseHttpResponse {
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            if (includeApiKey) {
                setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
            }
            if (!accessToken.isNullOrBlank()) {
                setRequestProperty("Authorization", "Bearer $accessToken")
            }
            if (!contentType.isNullOrBlank()) {
                setRequestProperty("Content-Type", contentType)
            }
            headers.forEach { (k, v) -> setRequestProperty(k, v) }
            connectTimeout = connectTimeoutMs
            readTimeout = readTimeoutMs
            if (body != null) {
                doOutput = true
            }
        }
        return try {
            if (body != null) {
                conn.outputStream.use { it.write(body) }
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            SupabaseHttpResponse(code = code, body = text)
        } finally {
            conn.disconnect()
        }
    }
}
