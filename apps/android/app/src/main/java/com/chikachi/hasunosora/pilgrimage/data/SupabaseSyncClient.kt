package com.chikachi.hasunosora.pilgrimage.data

import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

object SupabaseConfig {
    const val URL = "https://mfgwzqitwjhbdvpxvrfp.supabase.co"
    const val PUBLISHABLE_KEY = "sb_publishable_HkikTqEEqsCQLqGjMOXmKA_uqijEEE_"
    const val REDIRECT_URI = "hasunosora://auth-callback"
}

@Serializable
data class SupabaseUserMetadata(
    @SerialName("avatar_url") val avatarUrl: String? = null,
    val picture: String? = null,
    @SerialName("full_name") val fullName: String? = null,
    val name: String? = null
)

@Serializable
data class SupabaseUserInfo(
    val id: String,
    val email: String? = null,
    @SerialName("user_metadata") val userMetadata: SupabaseUserMetadata? = null
)

@Serializable
data class CloudPilgrimageState(
    @SerialName("user_id") val userId: String,
    val nickname: String = "莲之空旅人",
    val handle: String = "",
    @SerialName("avatar_url") val avatarUrl: String = "",
    @SerialName("checked_ids") val checkedIds: List<String> = emptyList(),
    @SerialName("favorite_ids") val favoriteIds: List<String> = emptyList()
)

@Serializable
private data class OtpRequest(
    val email: String,
    @SerialName("create_user") val createUser: Boolean = true
)

@Serializable
data class SpotGalleryItem(
    val url: String? = null,
    val focus: String? = null
)

@Serializable
data class GlobalSpotMediaRow(
    @SerialName("spot_id") val spotId: String,
    @SerialName("image_url") val imageUrl: String? = null,
    val gallery: List<SpotGalleryItem>? = null
)

@Serializable
data class GlobalSpotCoordRow(
    @SerialName("spot_id") val spotId: String,
    val lat: Double,
    val lng: Double
)

@Serializable
data class AdminRoleRow(
    val role: String = "editor"
)

class SupabaseSyncClient {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        coerceInputValues = true
    }

    fun googleLoginUrl(): String {
        val redirect = URLEncoder.encode(SupabaseConfig.REDIRECT_URI, "UTF-8")
        return "${SupabaseConfig.URL}/auth/v1/authorize?provider=google&redirect_to=$redirect"
    }

    fun extractAccessToken(uri: Uri?): String? {
        if (uri == null || uri.scheme != "hasunosora") return null
        val fragment = uri.fragment ?: return null
        return fragment.split("&")
            .mapNotNull { part ->
                val idx = part.indexOf('=')
                if (idx > 0) part.substring(0, idx) to Uri.decode(part.substring(idx + 1)) else null
            }
            .toMap()["access_token"]
    }

    suspend fun sendEmailMagicLink(email: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val redirect = URLEncoder.encode(SupabaseConfig.REDIRECT_URI, "UTF-8")
            val conn = (URL("${SupabaseConfig.URL}/auth/v1/otp?redirect_to=$redirect").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                setRequestProperty("Content-Type", "application/json")
                connectTimeout = 8000
                readTimeout = 8000
            }
            val body = json.encodeToString(OtpRequest(email = email.trim()))
            conn.outputStream.use { it.write(body.toByteArray()) }
            val code = conn.responseCode
            if (code !in 200..299) {
                val err = conn.errorStream?.bufferedReader()?.readText() ?: "HTTP $code"
                error("发送失败: $err")
            }
        }
    }

    suspend fun fetchUser(accessToken: String): Result<SupabaseUserInfo> = withContext(Dispatchers.IO) {
        runCatching {
            val conn = (URL("${SupabaseConfig.URL}/auth/v1/user").openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                setRequestProperty("Authorization", "Bearer $accessToken")
                connectTimeout = 8000
                readTimeout = 8000
            }
            if (conn.responseCode !in 200..299) error("登录态校验失败 (${conn.responseCode})")
            val text = conn.inputStream.bufferedReader().readText()
            json.decodeFromString<SupabaseUserInfo>(text)
        }
    }

    suspend fun pullCloudState(accessToken: String, userId: String): Result<CloudPilgrimageState?> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = "${SupabaseConfig.URL}/rest/v1/pilgrimage_user_state?user_id=eq.$userId&select=user_id,nickname,handle,avatar_url,checked_ids,favorite_ids"
                val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                    setRequestProperty("Authorization", "Bearer $accessToken")
                    connectTimeout = 8000
                    readTimeout = 8000
                }
                if (conn.responseCode !in 200..299) error("拉取云端数据失败 (${conn.responseCode})")
                val text = conn.inputStream.bufferedReader().readText()
                json.decodeFromString<List<CloudPilgrimageState>>(text).firstOrNull()
            }
        }

    suspend fun fetchGlobalSpotMedia(): Result<Map<String, List<String>>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = "${SupabaseConfig.URL}/rest/v1/spot_media_overrides?select=spot_id,image_url,gallery"
                val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                    connectTimeout = 8000
                    readTimeout = 8000
                }
                if (conn.responseCode !in 200..299) return@runCatching emptyMap()
                val text = conn.inputStream.bufferedReader().readText()
                json.decodeFromString<List<GlobalSpotMediaRow>>(text).mapNotNull { row ->
                    val urls = (row.gallery ?: emptyList())
                        .mapNotNull { it.url?.takeIf { u -> u.isNotBlank() } }
                        .ifEmpty { listOfNotNull(row.imageUrl?.takeIf { u -> u.isNotBlank() }) }
                    if (urls.isNotEmpty()) row.spotId to urls else null
                }.toMap()
            }
        }

    suspend fun fetchGlobalSpotCoords(): Result<Map<String, Pair<Double, Double>>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = "${SupabaseConfig.URL}/rest/v1/spot_coord_overrides?select=spot_id,lat,lng"
                val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                    connectTimeout = 8000
                    readTimeout = 8000
                }
                if (conn.responseCode !in 200..299) return@runCatching emptyMap()
                val text = conn.inputStream.bufferedReader().readText()
                json.decodeFromString<List<GlobalSpotCoordRow>>(text).associate { it.spotId to (it.lat to it.lng) }
            }
        }

    suspend fun fetchAdminRole(accessToken: String, email: String): Result<String?> =
        withContext(Dispatchers.IO) {
            runCatching {
                if (email.isBlank()) return@runCatching null
                val encoded = URLEncoder.encode(email.trim(), "UTF-8")
                val url = "${SupabaseConfig.URL}/rest/v1/app_admins?email=ilike.$encoded&select=role"
                val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                    setRequestProperty("Authorization", "Bearer $accessToken")
                    connectTimeout = 8000
                    readTimeout = 8000
                }
                if (conn.responseCode !in 200..299) return@runCatching null
                val text = conn.inputStream.bufferedReader().readText()
                json.decodeFromString<List<AdminRoleRow>>(text).firstOrNull()?.role
            }
        }

    suspend fun pushCloudState(accessToken: String, state: CloudPilgrimageState): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = "${SupabaseConfig.URL}/rest/v1/pilgrimage_user_state"
                val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    doOutput = true
                    setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                    setRequestProperty("Authorization", "Bearer $accessToken")
                    setRequestProperty("Content-Type", "application/json")
                    setRequestProperty("Prefer", "resolution=merge-duplicates")
                    connectTimeout = 8000
                    readTimeout = 8000
                }
                val body = json.encodeToString(state)
                conn.outputStream.use { it.write(body.toByteArray()) }
                if (conn.responseCode !in 200..299) error("推送云端数据失败 (${conn.responseCode})")
            }
        }
}
