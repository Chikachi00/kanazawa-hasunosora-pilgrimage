package com.chikachi.hasunosora.pilgrimage.data

import android.net.Uri
import android.util.Base64
import com.chikachi.hasunosora.pilgrimage.model.Spot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest
import java.security.SecureRandom

class SupabaseSyncClient {
    private val json get() = SupabaseHttp.json

    fun generatePkcePair(): Pair<String, String> {
        val randomBytes = ByteArray(32)
        SecureRandom().nextBytes(randomBytes)
        val verifier = Base64.encodeToString(
            randomBytes,
            Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING
        )
        val digest = MessageDigest.getInstance("SHA-256").digest(verifier.toByteArray(Charsets.US_ASCII))
        val challenge = Base64.encodeToString(
            digest,
            Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING
        )
        return verifier to challenge
    }

    fun googleLoginUrl(codeChallenge: String? = null): String {
        val redirect = URLEncoder.encode(SupabaseConfig.REDIRECT_URI, "UTF-8")
        val base = "${SupabaseConfig.URL}/auth/v1/authorize?provider=google&redirect_to=$redirect&prompt=select_account"
        return if (!codeChallenge.isNullOrBlank()) {
            "$base&code_challenge=${URLEncoder.encode(codeChallenge, "UTF-8")}&code_challenge_method=s256"
        } else {
            base
        }
    }

    suspend fun exchangePkceCode(authCode: String, codeVerifier: String): Result<RefreshedSessionTokens> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = "${SupabaseConfig.URL}/auth/v1/token?grant_type=pkce"
                val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    doOutput = true
                    setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                    setRequestProperty("Content-Type", "application/json")
                    connectTimeout = 10000
                    readTimeout = 10000
                }
                try {
                    val body = json.encodeToString(PkceTokenRequest(authCode = authCode, codeVerifier = codeVerifier))
                    conn.outputStream.use { it.write(body.toByteArray()) }
                    val code = conn.responseCode
                    val text = (if (code in 200..299) conn.inputStream else conn.errorStream)
                        ?.bufferedReader()?.use { it.readText() }.orEmpty()
                    if (code !in 200..299) {
                        error("PKCE 登录校验失败 ($code): ${text.take(160)}")
                    }
                    json.decodeFromString<RefreshedSessionTokens>(text)
                } finally {
                    conn.disconnect()
                }
            }
        }

    fun extractAuthTokens(uri: Uri?): Pair<String, String>? {
        if (uri == null || uri.scheme != "hasunosora") return null
        val fragment = uri.fragment ?: return null
        val params = fragment.split("&")
            .mapNotNull { part ->
                val idx = part.indexOf('=')
                if (idx > 0) part.substring(0, idx) to Uri.decode(part.substring(idx + 1)) else null
            }
            .toMap()
        val access = params["access_token"]?.takeIf { it.isNotBlank() } ?: return null
        val refresh = params["refresh_token"] ?: ""
        return access to refresh
    }

    fun isTokenExpiredOrExpiringSoon(jwt: String, leewaySeconds: Long = 120L): Boolean {
        return runCatching {
            val parts = jwt.split(".")
            if (parts.size < 2) return true
            val payloadBytes = Base64.decode(parts[1], Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
            val payloadJson = json.parseToJsonElement(String(payloadBytes, Charsets.UTF_8)).jsonObject
            val exp = payloadJson["exp"]?.jsonPrimitive?.longOrNull ?: return true
            val nowSec = System.currentTimeMillis() / 1000L
            nowSec + leewaySeconds >= exp
        }.getOrDefault(true)
    }

    suspend fun refreshSession(refreshToken: String): Result<RefreshedSessionTokens> =
        withContext(Dispatchers.IO) {
            runCatching {
                if (refreshToken.isBlank()) error("缺少刷新凭证")
                val url = "${SupabaseConfig.URL}/auth/v1/token?grant_type=refresh_token"
                val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    doOutput = true
                    setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                    setRequestProperty("Content-Type", "application/json")
                    connectTimeout = 8000
                    readTimeout = 8000
                }
                try {
                    val body = json.encodeToString(RefreshTokenRequest(refreshToken = refreshToken))
                    conn.outputStream.use { it.write(body.toByteArray()) }
                    val code = conn.responseCode
                    if (code !in 200..299) {
                        error("刷新登录凭证失败 ($code)")
                    }
                    val text = conn.inputStream.bufferedReader().use { it.readText() }
                    json.decodeFromString<RefreshedSessionTokens>(text)
                } finally {
                    conn.disconnect()
                }
            }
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
                val url = "${SupabaseConfig.URL}/rest/v1/pilgrimage_user_state?user_id=eq.$userId&select=user_id,nickname,handle,avatar_url,checked_ids,favorite_ids,landmark_stamps,checkin_dates,checkin_notes"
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
                val url = "${SupabaseConfig.URL}/rest/v1/spot_media_overrides?select=spot_id,image_url,image_focus,gallery"
                val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                    connectTimeout = 8000
                    readTimeout = 8000
                }
                if (conn.responseCode !in 200..299) return@runCatching emptyMap()
                val text = conn.inputStream.bufferedReader().readText()
                val rows = json.decodeFromString<List<GlobalSpotMediaRow>>(text)
                val focusMap = mutableMapOf<String, String>()
                val mediaMap = rows.mapNotNull { row ->
                    val galleryItems = row.gallery ?: emptyList()
                    galleryItems.forEach { gi ->
                        val u = gi.url?.takeIf { it.isNotBlank() }
                        val f = gi.focus?.takeIf { it.isNotBlank() }
                        if (u != null && f != null) focusMap[u] = f
                    }
                    val coverUrl = row.imageUrl?.takeIf { it.isNotBlank() }
                    val coverFocus = row.imageFocus?.takeIf { it.isNotBlank() }
                    if (coverUrl != null && coverFocus != null && !focusMap.containsKey(coverUrl)) {
                        focusMap[coverUrl] = coverFocus
                    }
                    val urls = galleryItems
                        .mapNotNull { it.url?.takeIf { u -> u.isNotBlank() } }
                        .ifEmpty { listOfNotNull(coverUrl) }
                    if (urls.isNotEmpty()) row.spotId to urls else null
                }.toMap()
                if (focusMap.isNotEmpty()) {
                    withContext(Dispatchers.Main) {
                        com.chikachi.hasunosora.pilgrimage.ui.SpotFocusStore.merge(focusMap)
                    }
                }
                mediaMap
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
                val code = conn.responseCode
                if (code == 401) error("HTTP 401")
                if (code !in 200..299) error("HTTP $code")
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

    suspend fun uploadUserAvatar(
        accessToken: String,
        userId: String,
        jpegBytes: ByteArray
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val fileName = "avatar-${System.currentTimeMillis()}.jpg"
            val objectPath = "$userId/$fileName"
            val uploadUrl = "${SupabaseConfig.URL}/storage/v1/object/avatars/$objectPath"
            val conn = (URL(uploadUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                setRequestProperty("Authorization", "Bearer $accessToken")
                setRequestProperty("Content-Type", "image/jpeg")
                setRequestProperty("x-upsert", "true")
                connectTimeout = 12000
                readTimeout = 15000
            }
            conn.outputStream.use { it.write(jpegBytes) }
            val code = conn.responseCode
            if (code !in 200..299) {
                val err = conn.errorStream?.bufferedReader()?.readText()?.take(160) ?: "HTTP $code"
                error("上传头像失败 ($code): $err")
            }
            "${SupabaseConfig.URL}/storage/v1/object/public/avatars/$objectPath"
        }
    }

    suspend fun uploadSpotImage(
        accessToken: String,
        spotId: String,
        jpegBytes: ByteArray
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val safeSpot = spotId.replace(Regex("[^a-zA-Z0-9_-]"), "_")
            val fileName = "${System.currentTimeMillis()}-${(1000..9999).random()}.jpg"
            val objectPath = "$safeSpot/$fileName"
            val uploadUrl = "${SupabaseConfig.URL}/storage/v1/object/spot-images/$objectPath"
            val conn = (URL(uploadUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                setRequestProperty("Authorization", "Bearer $accessToken")
                setRequestProperty("Content-Type", "image/jpeg")
                setRequestProperty("x-upsert", "true")
                connectTimeout = 15000
                readTimeout = 20000
            }
            conn.outputStream.use { it.write(jpegBytes) }
            val code = conn.responseCode
            if (code !in 200..299) {
                val err = conn.errorStream?.bufferedReader()?.readText()?.take(180) ?: "HTTP $code"
                error("上传点位图片失败 ($code): $err")
            }
            "${SupabaseConfig.URL}/storage/v1/object/public/spot-images/$objectPath"
        }
    }

    suspend fun saveGlobalSpotGallery(
        accessToken: String,
        spotId: String,
        urls: List<String>,
        userId: String,
        focusByUrl: Map<String, String> = emptyMap(),
        captionByUrl: Map<String, String?> = emptyMap()
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val clean = urls.map { it.trim() }.filter { it.isNotBlank() }.distinct()
            if (clean.isEmpty()) error("至少需要保留 1 张图片")
            val url = "${SupabaseConfig.URL}/rest/v1/spot_media_overrides?on_conflict=spot_id"
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                setRequestProperty("Authorization", "Bearer $accessToken")
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Prefer", "resolution=merge-duplicates")
                connectTimeout = 10000
                readTimeout = 12000
            }
            try {
                val coverFocus = focusByUrl[clean.first()]?.takeIf { it.isNotBlank() } ?: "50% 25%"
                val payload = SpotMediaUpsertPayload(
                    spotId = spotId,
                    imageUrl = clean.first(),
                    imageFocus = coverFocus,
                    gallery = clean.map { u ->
                        SpotGalleryItem(
                            url = u,
                            focus = focusByUrl[u]?.takeIf { it.isNotBlank() } ?: "50% 25%",
                            caption = captionByUrl[u]?.takeIf { it.isNotBlank() }
                        )
                    },
                    updatedBy = userId
                )
                val body = json.encodeToString(payload)
                conn.outputStream.use { it.write(body.toByteArray()) }
                val code = conn.responseCode
                if (code !in 200..299) {
                    val err = conn.errorStream?.bufferedReader()?.use { it.readText() }?.take(180) ?: "HTTP $code"
                    error("保存点位图库失败 ($code): $err")
                }
            } finally {
                conn.disconnect()
            }
        }
    }

    suspend fun insertSpotEditLog(
        accessToken: String,
        spotId: String,
        spotName: String,
        action: String,
        summary: String,
        actorId: String,
        actorEmail: String,
        actorName: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val url = "${SupabaseConfig.URL}/rest/v1/spot_edit_logs"
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                setRequestProperty("Authorization", "Bearer $accessToken")
                setRequestProperty("Content-Type", "application/json")
                connectTimeout = 8000
                readTimeout = 8000
            }
            val body = json.encodeToString(
                SpotEditLogInsertPayload(
                    spotId = spotId,
                    spotName = spotName,
                    action = action,
                    summary = summary,
                    actorId = actorId,
                    actorEmail = actorEmail,
                    actorName = actorName
                )
            )
            conn.outputStream.use { it.write(body.toByteArray()) }
            val code = conn.responseCode
            if (code !in 200..299) {
                val err = conn.errorStream?.bufferedReader()?.readText()?.take(140) ?: "HTTP $code"
                error("写入审计日志失败 ($code): $err")
            }
        }
    }

    suspend fun fetchMyCollaboratorRequest(
        accessToken: String,
        email: String
    ): Result<CollaboratorRequestInfo?> = withContext(Dispatchers.IO) {
        runCatching {
            if (email.isBlank()) return@runCatching null
            val encoded = URLEncoder.encode(email.trim(), "UTF-8")
            val url = "${SupabaseConfig.URL}/rest/v1/collaborator_requests?email=ilike.$encoded&select=id,email,nickname,reason,status"
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                setRequestProperty("Authorization", "Bearer $accessToken")
                connectTimeout = 8000
                readTimeout = 8000
            }
            if (conn.responseCode !in 200..299) return@runCatching null
            val text = conn.inputStream.bufferedReader().readText()
            json.decodeFromString<List<CollaboratorRequestInfo>>(text).firstOrNull()
        }
    }

    suspend fun submitCollaboratorRequest(
        accessToken: String,
        userId: String,
        email: String,
        nickname: String,
        reason: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanEmail = email.trim().lowercase()
            val url = "${SupabaseConfig.URL}/rest/v1/collaborator_requests?on_conflict=email"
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
            val body = json.encodeToString(
                CollaboratorRequestInsert(
                    userId = userId,
                    email = cleanEmail,
                    nickname = nickname.trim().ifBlank { "莲之空旅人" },
                    reason = reason.trim().ifBlank { "申请协助维护金泽莲之空巡礼图库" },
                    status = "pending"
                )
            )
            conn.outputStream.use { it.write(body.toByteArray()) }
            val code = conn.responseCode
            if (code !in 200..299) {
                val err = conn.errorStream?.bufferedReader()?.readText()?.take(160) ?: "HTTP $code"
                error("提交申请失败 ($code): $err")
            }
        }
    }

    suspend fun listAdminMembers(accessToken: String): Result<List<AdminMemberInfo>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = "${SupabaseConfig.URL}/rest/v1/app_admins?select=email,role,note,created_at&order=role.desc,created_at.asc"
                val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                    setRequestProperty("Authorization", "Bearer $accessToken")
                    connectTimeout = 8000
                    readTimeout = 8000
                }
                if (conn.responseCode !in 200..299) error("拉取成员列表失败 (${conn.responseCode})")
                val text = conn.inputStream.bufferedReader().readText()
                json.decodeFromString<List<AdminMemberInfo>>(text)
            }
        }

    suspend fun addAdminCollaborator(
        accessToken: String,
        email: String,
        note: String = ""
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val clean = email.trim().lowercase()
            if (!clean.contains("@")) error("请输入有效的邮箱地址")
            val url = "${SupabaseConfig.URL}/rest/v1/app_admins"
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                setRequestProperty("Authorization", "Bearer $accessToken")
                setRequestProperty("Content-Type", "application/json")
                connectTimeout = 8000
                readTimeout = 8000
            }
            val body = json.encodeToString(AdminMemberInsert(email = clean, role = "editor", note = note.trim()))
            conn.outputStream.use { it.write(body.toByteArray()) }
            val code = conn.responseCode
            if (code !in 200..299) {
                val err = conn.errorStream?.bufferedReader()?.readText()?.take(160) ?: "HTTP $code"
                if (code == 409) error("该邮箱已在协作者名单中")
                error("添加协作者失败 ($code): $err")
            }
        }
    }

    suspend fun removeAdminCollaborator(
        accessToken: String,
        email: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val encoded = URLEncoder.encode(email.trim(), "UTF-8")
            val url = "${SupabaseConfig.URL}/rest/v1/app_admins?email=eq.$encoded&role=eq.editor"
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "DELETE"
                setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                setRequestProperty("Authorization", "Bearer $accessToken")
                connectTimeout = 8000
                readTimeout = 8000
            }
            val code = conn.responseCode
            if (code !in 200..299) error("移除协作者失败 ($code)")
        }
    }

    suspend fun listCollaboratorRequests(accessToken: String): Result<List<CollaboratorRequestInfo>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = "${SupabaseConfig.URL}/rest/v1/collaborator_requests?select=id,email,nickname,reason,status&order=created_at.desc"
                val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                    setRequestProperty("Authorization", "Bearer $accessToken")
                    connectTimeout = 8000
                    readTimeout = 8000
                }
                if (conn.responseCode !in 200..299) error("拉取申请列表失败 (${conn.responseCode})")
                val text = conn.inputStream.bufferedReader().readText()
                json.decodeFromString<List<CollaboratorRequestInfo>>(text)
            }
        }

    suspend fun reviewCollaboratorRequest(
        accessToken: String,
        requestId: String,
        status: String,
        reviewerEmail: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val encoded = URLEncoder.encode(requestId, "UTF-8")
            val url = "${SupabaseConfig.URL}/rest/v1/collaborator_requests?id=eq.$encoded"
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "PATCH"
                doOutput = true
                setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                setRequestProperty("Authorization", "Bearer $accessToken")
                setRequestProperty("Content-Type", "application/json")
                connectTimeout = 8000
                readTimeout = 8000
            }
            val body = json.encodeToString(CollabRequestReviewPatch(status = status, reviewedBy = reviewerEmail))
            conn.outputStream.use { it.write(body.toByteArray()) }
            val code = conn.responseCode
            if (code !in 200..299) error("更新申请状态失败 ($code)")
        }
    }

    suspend fun fetchSpotEditLogs(spotId: String, limit: Int = 30): Result<List<SpotEditLogItem>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val encoded = URLEncoder.encode(spotId, "UTF-8")
                val url = "${SupabaseConfig.URL}/rest/v1/spot_edit_logs?spot_id=eq.$encoded&select=id,spot_id,spot_name,action,summary,actor_email,actor_name,created_at&order=created_at.desc&limit=$limit"
                val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                    connectTimeout = 8000
                    readTimeout = 8000
                }
                if (conn.responseCode !in 200..299) return@runCatching emptyList()
                val text = conn.inputStream.bufferedReader().readText()
                json.decodeFromString<List<SpotEditLogItem>>(text)
            }
        }

    suspend fun fetchRecentSpotEditLogs(limit: Int = 50): Result<List<SpotEditLogItem>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = "${SupabaseConfig.URL}/rest/v1/spot_edit_logs?select=id,spot_id,spot_name,action,summary,actor_email,actor_name,created_at&order=created_at.desc&limit=$limit"
                val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                    connectTimeout = 8000
                    readTimeout = 8000
                }
                if (conn.responseCode !in 200..299) return@runCatching emptyList()
                val text = conn.inputStream.bufferedReader().readText()
                json.decodeFromString<List<SpotEditLogItem>>(text)
            }
        }

    suspend fun fetchCustomSpots(): Result<List<Spot>> = withContext(Dispatchers.IO) {
        runCatching {
            val url = "${SupabaseConfig.URL}/rest/v1/custom_spots?select=id,name_zh,name_ja,source_tag,place_type,region_id,lat,lng,description,hours,closed_days,image,status&order=created_at.desc"
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                connectTimeout = 8000
                readTimeout = 8000
            }
            if (conn.responseCode !in 200..299) return@runCatching emptyList()
            val text = conn.inputStream.bufferedReader().readText()
            json.decodeFromString<List<CustomSpotRow>>(text).map { r ->
                Spot(
                    id = r.id,
                    nameJa = r.nameJa,
                    nameZh = r.nameZh,
                    sourceTag = r.sourceTag,
                    placeType = r.placeType,
                    regionId = r.regionId,
                    lat = r.lat,
                    lng = r.lng,
                    description = r.description,
                    hours = r.hours,
                    closedDays = r.closedDays,
                    image = r.image,
                    status = r.status ?: "open"
                )
            }
        }
    }

    suspend fun searchGooglePlaces(
        accessToken: String,
        query: String,
        regionHint: String = "金沢",
        maxResults: Int = 5
    ): Result<List<GooglePlaceCandidate>> =
        SupabaseSpotsApi.searchGooglePlaces(accessToken, query, regionHint, maxResults)

    suspend fun createCustomSpot(
        accessToken: String,
        payload: CustomSpotInsertPayload
    ): Result<Unit> =
        SupabaseSpotsApi.createCustomSpot(accessToken, payload)

    suspend fun updateCustomSpotMeta(
        accessToken: String,
        spotId: String,
        nameZh: String?,
        nameJa: String?,
        sourceTag: String? = null,
        regionId: String? = null,
        placeType: String? = null,
        lat: Double? = null,
        lng: Double? = null,
        description: String,
        hours: String?,
        closedDays: List<String>? = null,
        status: String? = null
    ): Result<Unit> =
        SupabaseSpotsApi.updateCustomSpotMeta(
            accessToken, spotId, nameZh, nameJa, sourceTag, regionId, placeType, lat, lng, description, hours, closedDays, status
        )

    suspend fun deleteCustomSpot(
        accessToken: String,
        spotId: String
    ): Result<Unit> =
        SupabaseSpotsApi.deleteCustomSpot(accessToken, spotId)

    suspend fun fetchGlobalSpotMeta(): Result<Map<String, SpotMetaOverrideRow>> =
        SupabaseSpotsApi.fetchGlobalSpotMeta()

    suspend fun saveGlobalSpotMeta(
        accessToken: String,
        spotId: String,
        nameZh: String?,
        nameJa: String?,
        sourceTag: String?,
        regionId: String?,
        placeType: String?,
        description: String,
        hours: String?,
        closedDays: List<String>?,
        status: String?,
        userId: String
    ): Result<Unit> =
        SupabaseSpotsApi.saveGlobalSpotMeta(
            accessToken, spotId, nameZh, nameJa, sourceTag, regionId, placeType, description, hours, closedDays, status, userId
        )

    suspend fun saveGlobalSpotCoord(
        accessToken: String,
        spotId: String,
        lat: Double,
        lng: Double,
        userId: String
    ): Result<Unit> =
        SupabaseSpotsApi.saveGlobalSpotCoord(accessToken, spotId, lat, lng, userId)

    suspend fun submitSpotFeedback(
        accessToken: String?,
        payload: SpotFeedbackInsert
    ): Result<Unit> =
        SupabaseSpotsApi.submitSpotFeedback(accessToken, payload)

    suspend fun fetchSpotFeedbackReports(accessToken: String): Result<List<SpotFeedbackItem>> =
        SupabaseSpotsApi.fetchSpotFeedbackReports(accessToken)

    suspend fun updateSpotFeedbackStatus(
        accessToken: String,
        reportId: String,
        status: String,
        reviewerEmail: String
    ): Result<Unit> =
        SupabaseSpotsApi.updateSpotFeedbackStatus(accessToken, reportId, status, reviewerEmail)

    suspend fun checkLatestAppVersion(): Result<AppVersionInfo> = withContext(Dispatchers.IO) {
        runCatching {
            // Primary: Cloudflare Pages static version.json (fast, zero rate limit)
            val primary = runCatching {
                val url = "https://hasunosora.pages.dev/version.json?t=${System.currentTimeMillis()}"
                val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    setRequestProperty("Cache-Control", "no-cache")
                    connectTimeout = 6000
                    readTimeout = 6000
                }
                if (conn.responseCode !in 200..299) error("HTTP ${conn.responseCode}")
                val text = conn.inputStream.bufferedReader().readText()
                json.decodeFromString<AppVersionInfo>(text)
            }
            if (primary.isSuccess) return@runCatching primary.getOrThrow()

            // Fallback: GitHub Releases latest API
            val ghUrl = "https://api.github.com/repos/Chikachi00/kanazawa-hasunosora-pilgrimage/releases/latest"
            val conn = (URL(ghUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                setRequestProperty("Accept", "application/vnd.github+json")
                connectTimeout = 7000
                readTimeout = 7000
            }
            if (conn.responseCode !in 200..299) error("检查更新失败 (HTTP ${conn.responseCode})")
            val obj = json.parseToJsonElement(conn.inputStream.bufferedReader().readText()).jsonObject
            val tag = obj["tag_name"]?.jsonPrimitive?.content?.removePrefix("v") ?: "1.0.0"
            val body = obj["body"]?.jsonPrimitive?.content ?: ""
            val htmlUrl = obj["html_url"]?.jsonPrimitive?.content
                ?: "https://github.com/Chikachi00/kanazawa-hasunosora-pilgrimage/releases/latest"
            val apkAssetUrl = obj["assets"]?.jsonArray
                ?.firstOrNull { it.jsonObject["name"]?.jsonPrimitive?.content?.endsWith(".apk") == true }
                ?.jsonObject?.get("browser_download_url")?.jsonPrimitive?.content
                ?: htmlUrl
            AppVersionInfo(
                versionName = tag,
                versionCode = 0,
                releaseNotes = body.take(180),
                downloadUrl = apkAssetUrl,
                releasePageUrl = htmlUrl,
                changelog = BUILTIN_CHANGELOG
            )
        }
    }
}
