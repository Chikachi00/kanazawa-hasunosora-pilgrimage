package com.chikachi.hasunosora.pilgrimage.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.chikachi.hasunosora.pilgrimage.model.CategoryConfig
import com.chikachi.hasunosora.pilgrimage.model.RegionsFile
import com.chikachi.hasunosora.pilgrimage.model.Spot
import com.chikachi.hasunosora.pilgrimage.ui.SpotFocusStore
import com.chikachi.hasunosora.pilgrimage.util.TokenCipher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.ByteArrayOutputStream
import java.io.File
import kotlin.math.min

private val Context.dataStore by preferencesDataStore(name = "hasunosora_pilgrimage")

@Serializable
data class CachedCoord(
    val lat: Double,
    val lng: Double
)

@Serializable
data class CloudSpotsOfflineCache(
    val customSpots: List<Spot> = emptyList(),
    val mediaOverrides: Map<String, List<String>> = emptyMap(),
    val coordOverrides: Map<String, CachedCoord> = emptyMap(),
    val metaOverrides: Map<String, SpotMetaOverrideRow> = emptyMap(),
    val focusByUrl: Map<String, String> = emptyMap(),
    val savedAtEpochMs: Long = 0L
)

data class AuthSession(
    val userId: String,
    val email: String,
    val accessToken: String,
    val googleAvatarUrl: String = "",
    val refreshToken: String = ""
)

data class LocalProfile(
    val nickname: String = "莲之空旅人",
    val handle: String = "",
    val avatarUrl: String = ""
)

class PilgrimageRepository(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }
    val supabase = SupabaseSyncClient()

    private val checkedIdsKey = stringSetPreferencesKey("checked_spot_ids")
    private val checkedDatesKey = stringPreferencesKey("checked_spot_dates_json")
    private val checkinNotesKey = stringPreferencesKey("checked_spot_notes_json")
    private val unlockedStampsKey = stringPreferencesKey("kanazawa_landmark_stamps_json")
    private val favoriteIdsKey = stringSetPreferencesKey("favorite_spot_ids")
    private val nicknameKey = stringPreferencesKey("traveler_nickname")
    private val handleKey = stringPreferencesKey("traveler_handle")
    private val avatarUrlKey = stringPreferencesKey("traveler_avatar_url")
    private val googleAvatarKey = stringPreferencesKey("sb_google_avatar")
    private val accessTokenKey = stringPreferencesKey("sb_access_token")
    private val refreshTokenKey = stringPreferencesKey("sb_refresh_token")
    private val pkceVerifierKey = stringPreferencesKey("sb_pkce_verifier")
    private val userIdKey = stringPreferencesKey("sb_user_id")
    private val userEmailKey = stringPreferencesKey("sb_user_email")
    private val localePrefKey = stringPreferencesKey("app_locale_pref")
    private val cachedAdminRoleKey = stringPreferencesKey("cached_admin_role")
    private val cachedAdminRoleUidKey = stringPreferencesKey("cached_admin_role_uid")
    private val cloudSpotsCacheFile: File
        get() = File(context.filesDir, "cloud_spots_cache_v1.json")

    suspend fun loadCloudSpotsCache(): CloudSpotsOfflineCache? = withContext(Dispatchers.IO) {
        runCatching {
            val file = cloudSpotsCacheFile
            if (!file.exists() || file.length() == 0L) return@runCatching null
            json.decodeFromString<CloudSpotsOfflineCache>(file.readText(Charsets.UTF_8))
        }.getOrNull()
    }

    suspend fun saveCloudSpotsCache(
        customSpots: List<Spot>,
        mediaOverrides: Map<String, List<String>>,
        coordOverrides: Map<String, Pair<Double, Double>>,
        metaOverrides: Map<String, SpotMetaOverrideRow>,
        focusByUrl: Map<String, String>
    ) = withContext(Dispatchers.IO) {
        runCatching {
            val snapshot = CloudSpotsOfflineCache(
                customSpots = customSpots,
                mediaOverrides = mediaOverrides,
                coordOverrides = coordOverrides.mapValues { (_, pair) -> CachedCoord(pair.first, pair.second) },
                metaOverrides = metaOverrides,
                focusByUrl = focusByUrl,
                savedAtEpochMs = System.currentTimeMillis()
            )
            val encoded = json.encodeToString(snapshot)
            val target = cloudSpotsCacheFile
            val tmp = File(context.filesDir, "cloud_spots_cache_v1.json.tmp")
            tmp.writeText(encoded, Charsets.UTF_8)
            if (!tmp.renameTo(target)) {
                target.writeText(encoded, Charsets.UTF_8)
                tmp.delete()
            }
        }
    }

    fun loadSpots(): List<Spot> {
        val raw = context.assets.open("data/hasunosora.json").bufferedReader().use { it.readText() }
        return json.decodeFromString(raw)
    }

    fun loadCategories(): List<CategoryConfig> {
        val raw = context.assets.open("data/categories.json").bufferedReader().use { it.readText() }
        return json.decodeFromString<List<CategoryConfig>>(raw).sortedBy { it.order }
    }

    fun loadRegions(): RegionsFile {
        val raw = context.assets.open("data/regions.json").bufferedReader().use { it.readText() }
        return json.decodeFromString(raw)
    }

    val checkedIdsFlow: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        prefs[checkedIdsKey] ?: emptySet()
    }

    val checkedDatesFlow: Flow<Map<String, String>> = context.dataStore.data.map { prefs ->
        val raw = prefs[checkedDatesKey] ?: return@map emptyMap()
        runCatching { json.decodeFromString<Map<String, String>>(raw) }.getOrDefault(emptyMap())
    }

    val checkinNotesFlow: Flow<Map<String, String>> = context.dataStore.data.map { prefs ->
        val raw = prefs[checkinNotesKey] ?: return@map emptyMap()
        runCatching { json.decodeFromString<Map<String, String>>(raw) }.getOrDefault(emptyMap())
    }

    val unlockedStampsFlow: Flow<Map<String, String>> = context.dataStore.data.map { prefs ->
        val raw = prefs[unlockedStampsKey] ?: return@map emptyMap()
        runCatching { json.decodeFromString<Map<String, String>>(raw) }.getOrDefault(emptyMap())
    }

    suspend fun unlockLandmarkStamp(landmarkId: String): Boolean {
        var newlyUnlocked = false
        val today = java.text.SimpleDateFormat("yyyy.MM.dd", java.util.Locale.US).format(java.util.Date())
        context.dataStore.edit { prefs ->
            val current = prefs[unlockedStampsKey]
                ?.let { runCatching { json.decodeFromString<Map<String, String>>(it) }.getOrNull() }
                ?.toMutableMap()
                ?: mutableMapOf()
            if (!current.containsKey(landmarkId)) {
                current[landmarkId] = today
                prefs[unlockedStampsKey] = json.encodeToString(current)
                newlyUnlocked = true
            }
        }
        if (newlyUnlocked) {
            pushIfSignedIn()
        }
        return newlyUnlocked
    }

    suspend fun saveCheckinNote(spotId: String, note: String) {
        val trimmed = note.trim()
        context.dataStore.edit { prefs ->
            val current = prefs[checkinNotesKey]
                ?.let { runCatching { json.decodeFromString<Map<String, String>>(it) }.getOrNull() }
                ?.toMutableMap()
                ?: mutableMapOf()
            if (trimmed.isEmpty()) current.remove(spotId) else current[spotId] = trimmed
            prefs[checkinNotesKey] = json.encodeToString(current)
        }
        pushIfSignedIn()
    }

    val favoriteIdsFlow: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        prefs[favoriteIdsKey] ?: emptySet()
    }

    val nicknameFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[nicknameKey] ?: "莲之空旅人"
    }

    val profileFlow: Flow<LocalProfile> = context.dataStore.data.map { prefs ->
        LocalProfile(
            nickname = prefs[nicknameKey] ?: "莲之空旅人",
            handle = prefs[handleKey] ?: "",
            avatarUrl = prefs[avatarUrlKey] ?: prefs[googleAvatarKey] ?: ""
        )
    }

    val localePrefFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[localePrefKey] ?: "auto"
    }

    suspend fun setLocalePref(pref: String) {
        context.dataStore.edit { prefs ->
            prefs[localePrefKey] = pref
        }
    }

    val authSessionFlow: Flow<AuthSession?> = context.dataStore.data.map { prefs ->
        val token = TokenCipher.decrypt(prefs[accessTokenKey] ?: "")
        val refresh = TokenCipher.decrypt(prefs[refreshTokenKey] ?: "")
        val uid = prefs[userIdKey]
        val email = prefs[userEmailKey]
        val gAvatar = prefs[googleAvatarKey] ?: ""
        if (token.isNotBlank() && !uid.isNullOrBlank()) {
            AuthSession(uid, email ?: "", token, gAvatar, refresh)
        } else {
            null
        }
    }

    private fun decodeSampledBitmapFromUri(uri: Uri, maxDim: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, bounds)
        }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        var sample = 1
        while (bounds.outWidth / (sample * 2) >= maxDim || bounds.outHeight / (sample * 2) >= maxDim) {
            sample *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        return context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, opts)
        }
    }

    suspend fun prepareGoogleLoginUrl(): String {
        val (verifier, challenge) = supabase.generatePkcePair()
        context.dataStore.edit { prefs ->
            prefs[pkceVerifierKey] = TokenCipher.encrypt(verifier)
        }
        return supabase.googleLoginUrl(codeChallenge = challenge)
    }

    suspend fun toggleChecked(spotId: String): Boolean {
        var nowChecked = false
        val today = java.text.SimpleDateFormat("yyyy.MM.dd", java.util.Locale.US).format(java.util.Date())
        context.dataStore.edit { prefs ->
            val current = prefs[checkedIdsKey]?.toMutableSet() ?: mutableSetOf()
            val dates = prefs[checkedDatesKey]
                ?.let { runCatching { json.decodeFromString<Map<String, String>>(it) }.getOrNull() }
                ?.toMutableMap()
                ?: mutableMapOf()
            if (current.contains(spotId)) {
                current.remove(spotId)
                dates.remove(spotId)
                nowChecked = false
            } else {
                current.add(spotId)
                dates[spotId] = today
                nowChecked = true
            }
            prefs[checkedIdsKey] = current
            prefs[checkedDatesKey] = json.encodeToString(dates)
        }
        pushIfSignedIn()
        return nowChecked
    }

    suspend fun toggleFavorite(spotId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[favoriteIdsKey]?.toMutableSet() ?: mutableSetOf()
            if (current.contains(spotId)) current.remove(spotId) else current.add(spotId)
            prefs[favoriteIdsKey] = current
        }
        pushIfSignedIn()
    }

    suspend fun updateNickname(name: String) {
        context.dataStore.edit { prefs ->
            prefs[nicknameKey] = name.trim().ifEmpty { "莲之空旅人" }
        }
        pushIfSignedIn()
    }

    suspend fun updateProfile(nickname: String, handle: String, avatarUrl: String) {
        context.dataStore.edit { prefs ->
            prefs[nicknameKey] = nickname.trim().ifEmpty { "莲之空旅人" }
            prefs[handleKey] = handle.trim().removePrefix("@")
            prefs[avatarUrlKey] = avatarUrl.trim()
        }
        pushIfSignedIn()
    }

    suspend fun importAvatarFromUri(uri: Uri): Result<String> {
        val jpegBytes = withContext(Dispatchers.IO) {
            runCatching {
                val raw = decodeSampledBitmapFromUri(uri, 1024) ?: error("无法读取所选图片")
                val side = min(raw.width, raw.height).coerceAtLeast(1)
                val x = (raw.width - side) / 2
                val y = (raw.height - side) / 2
                val cropped = Bitmap.createBitmap(raw, x, y, side, side)
                val targetSize = min(side, 512)
                val scaled = if (side > targetSize) {
                    Bitmap.createScaledBitmap(cropped, targetSize, targetSize, true)
                } else {
                    cropped
                }
                val out = ByteArrayOutputStream()
                scaled.compress(Bitmap.CompressFormat.JPEG, 88, out)
                if (scaled !== cropped) scaled.recycle()
                if (cropped !== raw) cropped.recycle()
                raw.recycle()
                out.toByteArray()
            }
        }.getOrElse { return Result.failure(it) }

        val sessionRes = ensureValidSession()
        val session = sessionRes.getOrNull()
        val finalAvatarUrl = if (session != null) {
            var uploadRes = supabase.uploadUserAvatar(session.accessToken, session.userId, jpegBytes)
            if (uploadRes.isFailure && uploadRes.exceptionOrNull()?.message?.contains("(401)") == true) {
                val fresh = ensureValidSession(forceRefresh = true).getOrElse { return Result.failure(it) }
                if (fresh != null) {
                    uploadRes = supabase.uploadUserAvatar(fresh.accessToken, fresh.userId, jpegBytes)
                }
            }
            uploadRes.getOrElse { return Result.failure(it) }
        } else {
            withContext(Dispatchers.IO) {
                context.filesDir.listFiles { f -> f.name.startsWith("local_avatar_") && f.name.endsWith(".jpg") }
                    ?.forEach { it.delete() }
                val outFile = File(context.filesDir, "local_avatar_${System.currentTimeMillis()}.jpg")
                outFile.writeBytes(jpegBytes)
                "file://${outFile.absolutePath}"
            }
        }

        context.dataStore.edit { prefs ->
            prefs[avatarUrlKey] = finalAvatarUrl
        }
        if (session != null) {
            pushIfSignedIn()
        }
        return Result.success(finalAvatarUrl)
    }

    suspend fun handleAuthCallback(uri: Uri?): Result<AuthSession> {
        if (uri == null || uri.scheme != "hasunosora") {
            return Result.failure(IllegalArgumentException("未检测到登录凭证"))
        }
        val errDesc = uri.getQueryParameter("error_description") ?: uri.getQueryParameter("error")
        if (!errDesc.isNullOrBlank()) {
            return Result.failure(IllegalStateException(errDesc))
        }

        val authCode = uri.getQueryParameter("code")?.takeIf { it.isNotBlank() }
        val (token, refreshToken) = if (authCode != null) {
            val prefs = context.dataStore.data.first()
            val verifier = TokenCipher.decrypt(prefs[pkceVerifierKey] ?: "")
            context.dataStore.edit { it.remove(pkceVerifierKey) }
            if (verifier.isBlank()) {
                return Result.failure(IllegalStateException("PKCE 校验状态已失效，请重新发起登录"))
            }
            val exchanged = supabase.exchangePkceCode(authCode, verifier)
                .getOrElse { return Result.failure(it) }
            exchanged.accessToken to exchanged.refreshToken
        } else {
            supabase.extractAuthTokens(uri)
                ?: return Result.failure(IllegalArgumentException("未检测到登录凭证"))
        }

        val userResult = supabase.fetchUser(token)
        val user = userResult.getOrElse { return Result.failure(it) }
        val googleAvatar = user.userMetadata?.avatarUrl ?: user.userMetadata?.picture ?: ""
        val googleName = user.userMetadata?.fullName ?: user.userMetadata?.name ?: ""
        val defaultHandle = user.email?.substringBefore("@") ?: ""
        val session = AuthSession(user.id, user.email ?: "", token, googleAvatar, refreshToken)

        context.dataStore.edit { prefs ->
            prefs[accessTokenKey] = TokenCipher.encrypt(session.accessToken)
            prefs[refreshTokenKey] = TokenCipher.encrypt(session.refreshToken)
            prefs[userIdKey] = session.userId
            prefs[userEmailKey] = session.email
            prefs[googleAvatarKey] = googleAvatar
            if ((prefs[nicknameKey] ?: "莲之空旅人") == "莲之空旅人" && googleName.isNotBlank()) {
                prefs[nicknameKey] = googleName
            }
            if ((prefs[handleKey] ?: "").isBlank() && defaultHandle.isNotBlank()) {
                prefs[handleKey] = defaultHandle
            }
            if ((prefs[avatarUrlKey] ?: "").isBlank() && googleAvatar.isNotBlank()) {
                prefs[avatarUrlKey] = googleAvatar
            }
        }
        syncWithCloud()
        return Result.success(session)
    }

    suspend fun ensureValidSession(forceRefresh: Boolean = false): Result<AuthSession?> {
        val session = authSessionFlow.first() ?: return Result.success(null)
        if (!forceRefresh && !supabase.isTokenExpiredOrExpiringSoon(session.accessToken)) {
            return Result.success(session)
        }
        if (session.refreshToken.isBlank()) {
            return Result.failure(
                IllegalStateException("登录凭证已过期，请点击「退出登录」后重新用 Google 登录（后续将自动无感续期）")
            )
        }
        val refreshed = supabase.refreshSession(session.refreshToken).getOrElse {
            return Result.failure(
                IllegalStateException("登录态已过期，请退出后重新登录")
            )
        }
        val updated = session.copy(
            accessToken = refreshed.accessToken,
            refreshToken = refreshed.refreshToken.ifBlank { session.refreshToken }
        )
        context.dataStore.edit { prefs ->
            prefs[accessTokenKey] = TokenCipher.encrypt(updated.accessToken)
            prefs[refreshTokenKey] = TokenCipher.encrypt(updated.refreshToken)
        }
        return Result.success(updated)
    }

    suspend fun fetchAdminRoleWithAutoRefresh(): String? {
        var session = ensureValidSession().getOrNull() ?: return null
        if (session.email.isBlank()) return null

        var res = supabase.fetchAdminRole(session.accessToken, session.email)
        if (res.isFailure && res.exceptionOrNull()?.message?.contains("401") == true) {
            val fresh = ensureValidSession(forceRefresh = true).getOrNull()
            if (fresh != null) {
                session = fresh
                res = supabase.fetchAdminRole(session.accessToken, session.email)
            }
        }
        return if (res.isSuccess) {
            val confirmedRole = res.getOrNull()
            context.dataStore.edit { prefs ->
                if (confirmedRole != null) {
                    prefs[cachedAdminRoleKey] = confirmedRole
                    prefs[cachedAdminRoleUidKey] = session.userId
                } else {
                    prefs.remove(cachedAdminRoleKey)
                    prefs.remove(cachedAdminRoleUidKey)
                }
            }
            confirmedRole
        } else {
            val prefs = context.dataStore.data.first()
            if (prefs[cachedAdminRoleUidKey] == session.userId) prefs[cachedAdminRoleKey] else null
        }
    }

    suspend fun fetchMyCollaboratorStatus(): String? {
        val session = ensureValidSession().getOrNull() ?: return null
        if (session.email.isBlank()) return null
        return supabase.fetchMyCollaboratorRequest(session.accessToken, session.email).getOrNull()?.status
    }

    suspend fun applyForCollaborator(reason: String): Result<Unit> {
        val session = ensureValidSession().getOrElse { return Result.failure(it) }
            ?: return Result.failure(IllegalStateException("请先登录云端账号后再申请协作者"))
        if (session.email.isBlank()) {
            return Result.failure(IllegalStateException("当前账号未绑定邮箱，无法提交申请"))
        }
        val prof = profileFlow.first()
        var res = supabase.submitCollaboratorRequest(
            accessToken = session.accessToken,
            userId = session.userId,
            email = session.email,
            nickname = prof.nickname,
            reason = reason
        )
        if (res.isFailure && res.exceptionOrNull()?.message?.contains("(401)") == true) {
            val fresh = ensureValidSession(forceRefresh = true).getOrElse { return Result.failure(it) }
                ?: return Result.failure(IllegalStateException("登录已过期，请重新登录"))
            res = supabase.submitCollaboratorRequest(
                accessToken = fresh.accessToken,
                userId = fresh.userId,
                email = fresh.email,
                nickname = prof.nickname,
                reason = reason
            )
        }
        return res
    }

    suspend fun syncWithCloud(): Result<Unit> {
        var session = ensureValidSession().getOrElse { return Result.failure(it) }
            ?: return Result.success(Unit)
        var pullRes = supabase.pullCloudState(session.accessToken, session.userId)
        if (pullRes.isFailure && pullRes.exceptionOrNull()?.message?.contains("(401)") == true) {
            session = ensureValidSession(forceRefresh = true).getOrElse { return Result.failure(it) }
                ?: return Result.success(Unit)
            pullRes = supabase.pullCloudState(session.accessToken, session.userId)
        }
        val remote = pullRes.getOrElse { return Result.failure(it) }

        val localChecked = checkedIdsFlow.first()
        val localFavorites = favoriteIdsFlow.first()
        val localProf = profileFlow.first()
        val localStamps = unlockedStampsFlow.first()
        val localDates = checkedDatesFlow.first()
        val localNotes = checkinNotesFlow.first()

        val mergedChecked = localChecked + (remote?.checkedIds ?: emptyList())
        val mergedFavorites = localFavorites + (remote?.favoriteIds ?: emptyList())
        val mergedStamps = (remote?.landmarkStamps ?: emptyMap()) + localStamps
        val mergedDates = (remote?.checkinDates ?: emptyMap()) + localDates
        val mergedNotes = (remote?.checkinNotes ?: emptyMap()) + localNotes
        val mergedNick = if (localProf.nickname == "莲之空旅人" && !remote?.nickname.isNullOrBlank()) {
            remote!!.nickname
        } else {
            localProf.nickname
        }
        val mergedHandle = remote?.handle?.takeIf { it.isNotBlank() } ?: localProf.handle
        val safeLocalAvatar = localProf.avatarUrl.takeIf { it.isNotBlank() && !it.startsWith("file://") }
        val mergedAvatar = remote?.avatarUrl?.takeIf { it.isNotBlank() && !it.startsWith("file://") }
            ?: safeLocalAvatar
            ?: session.googleAvatarUrl

        context.dataStore.edit { prefs ->
            prefs[checkedIdsKey] = mergedChecked
            prefs[favoriteIdsKey] = mergedFavorites
            prefs[unlockedStampsKey] = json.encodeToString(mergedStamps)
            prefs[checkedDatesKey] = json.encodeToString(mergedDates)
            prefs[checkinNotesKey] = json.encodeToString(mergedNotes)
            prefs[nicknameKey] = mergedNick
            prefs[handleKey] = mergedHandle
            prefs[avatarUrlKey] = mergedAvatar.ifBlank { localProf.avatarUrl }
        }

        return supabase.pushCloudState(
            session.accessToken,
            CloudPilgrimageState(
                userId = session.userId,
                nickname = mergedNick,
                handle = mergedHandle,
                avatarUrl = mergedAvatar,
                checkedIds = mergedChecked.toList(),
                favoriteIds = mergedFavorites.toList(),
                landmarkStamps = mergedStamps,
                checkinDates = mergedDates,
                checkinNotes = mergedNotes
            )
        )
    }

    private suspend fun pushIfSignedIn() {
        val session = ensureValidSession().getOrNull() ?: return
        val checked = checkedIdsFlow.first()
        val favs = favoriteIdsFlow.first()
        val prof = profileFlow.first()
        val stamps = unlockedStampsFlow.first()
        val dates = checkedDatesFlow.first()
        val notes = checkinNotesFlow.first()
        val safeAvatar = prof.avatarUrl.takeIf { it.isNotBlank() && !it.startsWith("file://") }
            ?: session.googleAvatarUrl
        val state = CloudPilgrimageState(
            userId = session.userId,
            nickname = prof.nickname,
            handle = prof.handle,
            avatarUrl = safeAvatar,
            checkedIds = checked.toList(),
            favoriteIds = favs.toList(),
            landmarkStamps = stamps,
            checkinDates = dates,
            checkinNotes = notes
        )
        val res = supabase.pushCloudState(session.accessToken, state)
        if (res.isFailure && res.exceptionOrNull()?.message?.contains("(401)") == true) {
            val fresh = ensureValidSession(forceRefresh = true).getOrNull() ?: return
            supabase.pushCloudState(fresh.accessToken, state)
        }
    }

    suspend fun uploadSpotImagesFromUris(
        spot: Spot,
        existingUrls: List<String>,
        uris: List<Uri>
    ): Result<List<String>> {
        if (uris.isEmpty()) return Result.failure(IllegalArgumentException("未选择任何图片"))
        var session = ensureValidSession().getOrElse { return Result.failure(it) }
            ?: return Result.failure(IllegalStateException("请先登录管理员/协作者账号"))

        val uploadedUrls = mutableListOf<String>()
        for (uri in uris) {
            val jpegBytes = withContext(Dispatchers.IO) {
                runCatching {
                    val raw = decodeSampledBitmapFromUri(uri, 1920) ?: error("无法读取所选图片")
                    val maxSide = 1920
                    val longest = maxOf(raw.width, raw.height).coerceAtLeast(1)
                    val scaled = if (longest > maxSide) {
                        val ratio = maxSide.toFloat() / longest.toFloat()
                        val w = (raw.width * ratio).toInt().coerceAtLeast(1)
                        val h = (raw.height * ratio).toInt().coerceAtLeast(1)
                        Bitmap.createScaledBitmap(raw, w, h, true)
                    } else {
                        raw
                    }
                    val out = ByteArrayOutputStream()
                    scaled.compress(Bitmap.CompressFormat.JPEG, 88, out)
                    if (scaled !== raw) scaled.recycle()
                    raw.recycle()
                    out.toByteArray()
                }
            }.getOrElse { return Result.failure(it) }

            var uploadRes = supabase.uploadSpotImage(session.accessToken, spot.id, jpegBytes)
            if (uploadRes.isFailure && uploadRes.exceptionOrNull()?.message?.contains("(401)") == true) {
                val fresh = ensureValidSession(forceRefresh = true).getOrElse { return Result.failure(it) }
                    ?: return Result.failure(IllegalStateException("登录已过期，请重新登录"))
                session = fresh
                uploadRes = supabase.uploadSpotImage(session.accessToken, spot.id, jpegBytes)
            }
            val url = uploadRes.getOrElse { return Result.failure(it) }
            uploadedUrls.add(url)
        }

        // Put newly uploaded photos at the front if spot only had default image or append cleanly
        val merged = (existingUrls + uploadedUrls).distinct()
        return saveSpotGalleryWithLog(
            spot = spot,
            updatedUrls = merged,
            action = "upload_image",
            summary = "手机端上传了 ${uploadedUrls.size} 张实景图（共 ${merged.size} 张）"
        )
    }

    suspend fun saveSpotGalleryWithLog(
        spot: Spot,
        updatedUrls: List<String>,
        action: String,
        summary: String,
        focusByUrl: Map<String, String> = emptyMap()
    ): Result<List<String>> {
        val clean = updatedUrls.map { it.trim() }.filter { it.isNotBlank() }.distinct()
        if (clean.isEmpty()) return Result.failure(IllegalArgumentException("至少需要保留 1 张图片"))

        var session = ensureValidSession().getOrElse { return Result.failure(it) }
            ?: return Result.failure(IllegalStateException("请先登录管理员/协作者账号"))

        val mergedFocus = SpotFocusStore.byUrl + focusByUrl
        var saveRes = supabase.saveGlobalSpotGallery(session.accessToken, spot.id, clean, session.userId, mergedFocus)
        if (saveRes.isFailure && saveRes.exceptionOrNull()?.message?.contains("(401)") == true) {
            val fresh = ensureValidSession(forceRefresh = true).getOrElse { return Result.failure(it) }
                ?: return Result.failure(IllegalStateException("登录已过期，请重新登录"))
            session = fresh
            saveRes = supabase.saveGlobalSpotGallery(session.accessToken, spot.id, clean, session.userId, mergedFocus)
        }
        saveRes.getOrElse { return Result.failure(it) }

        val prof = profileFlow.first()
        val spotTitle = spot.nameZh.ifBlank { spot.nameJa }
        supabase.insertSpotEditLog(
            accessToken = session.accessToken,
            spotId = spot.id,
            spotName = spotTitle,
            action = action,
            summary = summary,
            actorId = session.userId,
            actorEmail = session.email,
            actorName = prof.nickname.ifBlank { session.email.substringBefore("@") }
        )
        return Result.success(clean)
    }

    suspend fun listAdminTeamAndRequests(): Result<Pair<List<AdminMemberInfo>, List<CollaboratorRequestInfo>>> {
        var session = ensureValidSession().getOrElse { return Result.failure(it) }
            ?: return Result.failure(IllegalStateException("请先登录主开发者账号"))
        var membersRes = supabase.listAdminMembers(session.accessToken)
        if (membersRes.isFailure && membersRes.exceptionOrNull()?.message?.contains("(401)") == true) {
            session = ensureValidSession(forceRefresh = true).getOrElse { return Result.failure(it) }
                ?: return Result.failure(IllegalStateException("登录已过期，请重新登录"))
            membersRes = supabase.listAdminMembers(session.accessToken)
        }
        val members = membersRes.getOrElse { return Result.failure(it) }
        val reqs = supabase.listCollaboratorRequests(session.accessToken).getOrDefault(emptyList())
        return Result.success(members to reqs)
    }

    suspend fun addCollaboratorByEmail(email: String, note: String = ""): Result<Unit> {
        var session = ensureValidSession().getOrElse { return Result.failure(it) }
            ?: return Result.failure(IllegalStateException("请先登录主开发者账号"))
        var res = supabase.addAdminCollaborator(session.accessToken, email, note)
        if (res.isFailure && res.exceptionOrNull()?.message?.contains("(401)") == true) {
            session = ensureValidSession(forceRefresh = true).getOrElse { return Result.failure(it) }
                ?: return Result.failure(IllegalStateException("登录已过期"))
            res = supabase.addAdminCollaborator(session.accessToken, email, note)
        }
        return res
    }

    suspend fun removeCollaboratorByEmail(email: String): Result<Unit> {
        var session = ensureValidSession().getOrElse { return Result.failure(it) }
            ?: return Result.failure(IllegalStateException("请先登录主开发者账号"))
        var res = supabase.removeAdminCollaborator(session.accessToken, email)
        if (res.isFailure && res.exceptionOrNull()?.message?.contains("(401)") == true) {
            session = ensureValidSession(forceRefresh = true).getOrElse { return Result.failure(it) }
                ?: return Result.failure(IllegalStateException("登录已过期"))
            res = supabase.removeAdminCollaborator(session.accessToken, email)
        }
        return res
    }

    suspend fun approveCollaboratorReq(req: CollaboratorRequestInfo): Result<Unit> {
        var session = ensureValidSession().getOrElse { return Result.failure(it) }
            ?: return Result.failure(IllegalStateException("请先登录主开发者账号"))
        val note = buildString {
            if (req.nickname.isNotBlank()) append(req.nickname)
            if (req.reason.isNotBlank()) {
                if (isNotEmpty()) append(" · ")
                append(req.reason.take(24))
            }
        }
        val addRes = addCollaboratorByEmail(req.email, note)
        if (addRes.isFailure && addRes.exceptionOrNull()?.message?.contains("已在协作者") != true) {
            return addRes
        }
        session = ensureValidSession().getOrNull() ?: session
        return supabase.reviewCollaboratorRequest(session.accessToken, req.id, "approved", session.email)
    }

    suspend fun rejectCollaboratorReq(reqId: String): Result<Unit> {
        val session = ensureValidSession().getOrElse { return Result.failure(it) }
            ?: return Result.failure(IllegalStateException("请先登录主开发者账号"))
        return supabase.reviewCollaboratorRequest(session.accessToken, reqId, "rejected", session.email)
    }

    suspend fun searchGooglePlacesWithAutoRefresh(
        query: String,
        regionHint: String = "金沢",
        maxResults: Int = 5
    ): Result<List<GooglePlaceCandidate>> {
        var session = ensureValidSession().getOrElse { return Result.failure(it) }
            ?: return Result.failure(IllegalStateException("请先登录开发者/协作者账号"))
        var res = supabase.searchGooglePlaces(session.accessToken, query, regionHint, maxResults)
        if (res.isFailure && res.exceptionOrNull()?.message?.contains("(401)") == true) {
            session = ensureValidSession(forceRefresh = true).getOrElse { return Result.failure(it) }
                ?: return Result.failure(IllegalStateException("登录已过期"))
            res = supabase.searchGooglePlaces(session.accessToken, query, regionHint, maxResults)
        }
        return res
    }

    suspend fun createCustomSpotWithAutoRefresh(
        nameZh: String,
        nameJa: String,
        sourceTag: String,
        regionId: String,
        lat: Double,
        lng: Double,
        description: String,
        hours: String?,
        closedDays: List<String>
    ): Result<Spot> {
        var session = ensureValidSession().getOrElse { return Result.failure(it) }
            ?: return Result.failure(IllegalStateException("请先登录开发者/协作者账号"))
        val newId = "custom-${System.currentTimeMillis()}-${(1000..9999).random()}"
        val payload = CustomSpotInsertPayload(
            id = newId,
            nameZh = nameZh.trim().ifBlank { nameJa.trim() },
            nameJa = nameJa.trim().ifBlank { nameZh.trim() },
            sourceTag = sourceTag,
            placeType = "spot",
            regionId = regionId,
            lat = lat,
            lng = lng,
            description = description.trim(),
            hours = hours?.trim()?.takeIf { it.isNotBlank() },
            closedDays = closedDays,
            image = null,
            createdBy = session.userId
        )
        var res = supabase.createCustomSpot(session.accessToken, payload)
        if (res.isFailure && res.exceptionOrNull()?.message?.contains("(401)") == true) {
            session = ensureValidSession(forceRefresh = true).getOrElse { return Result.failure(it) }
                ?: return Result.failure(IllegalStateException("登录已过期"))
            res = supabase.createCustomSpot(session.accessToken, payload)
        }
        if (res.isFailure) return Result.failure(res.exceptionOrNull()!!)
        val spot = Spot(
            id = newId,
            nameJa = payload.nameJa,
            nameZh = payload.nameZh,
            sourceTag = payload.sourceTag,
            placeType = payload.placeType,
            regionId = payload.regionId,
            lat = payload.lat,
            lng = payload.lng,
            description = payload.description,
            hours = payload.hours,
            closedDays = payload.closedDays,
            image = null,
            status = "open"
        )
        return Result.success(spot)
    }

    suspend fun updateSpotMetaWithAutoRefresh(
        spotId: String,
        nameZh: String?,
        nameJa: String?,
        sourceTag: String?,
        regionId: String?,
        placeType: String?,
        lat: Double?,
        lng: Double?,
        description: String,
        hours: String?,
        closedDays: List<String>?,
        status: String?
    ): Result<Unit> {
        var session = ensureValidSession().getOrElse { return Result.failure(it) }
            ?: return Result.failure(IllegalStateException("请先登录开发者/协作者账号"))
        val isCustom = spotId.startsWith("custom-")
        var res = if (isCustom) {
            supabase.updateCustomSpotMeta(
                accessToken = session.accessToken,
                spotId = spotId,
                nameZh = nameZh,
                nameJa = nameJa,
                sourceTag = sourceTag,
                regionId = regionId,
                placeType = placeType,
                lat = lat,
                lng = lng,
                description = description,
                hours = hours,
                closedDays = closedDays,
                status = status
            )
        } else {
            supabase.saveGlobalSpotMeta(
                accessToken = session.accessToken,
                spotId = spotId,
                nameZh = nameZh,
                nameJa = nameJa,
                sourceTag = sourceTag,
                regionId = regionId,
                placeType = placeType,
                description = description,
                hours = hours,
                closedDays = closedDays,
                status = status,
                userId = session.userId
            )
        }
        if (res.isFailure && res.exceptionOrNull()?.message?.contains("(401)") == true) {
            session = ensureValidSession(forceRefresh = true).getOrElse { return Result.failure(it) }
                ?: return Result.failure(IllegalStateException("登录已过期"))
            res = if (isCustom) {
                supabase.updateCustomSpotMeta(
                    accessToken = session.accessToken,
                    spotId = spotId,
                    nameZh = nameZh,
                    nameJa = nameJa,
                    sourceTag = sourceTag,
                    regionId = regionId,
                    placeType = placeType,
                    lat = lat,
                    lng = lng,
                    description = description,
                    hours = hours,
                    closedDays = closedDays,
                    status = status
                )
            } else {
                supabase.saveGlobalSpotMeta(
                    accessToken = session.accessToken,
                    spotId = spotId,
                    nameZh = nameZh,
                    nameJa = nameJa,
                    sourceTag = sourceTag,
                    regionId = regionId,
                    placeType = placeType,
                    description = description,
                    hours = hours,
                    closedDays = closedDays,
                    status = status,
                    userId = session.userId
                )
            }
        }
        if (res.isFailure) return res
        if (lat != null && lng != null) {
            var coordRes = supabase.saveGlobalSpotCoord(session.accessToken, spotId, lat, lng, session.userId)
            if (coordRes.isFailure && coordRes.exceptionOrNull()?.message?.contains("(401)") == true) {
                val fresh = ensureValidSession(forceRefresh = true).getOrElse { return Result.failure(it) }
                    ?: return Result.failure(IllegalStateException("登录已过期，请重新登录"))
                session = fresh
                coordRes = supabase.saveGlobalSpotCoord(session.accessToken, spotId, lat, lng, session.userId)
            }
            if (coordRes.isFailure) return coordRes
        }
        val prof = profileFlow.first()
        val displayName = nameZh?.takeIf { it.isNotBlank() } ?: nameJa?.takeIf { it.isNotBlank() } ?: spotId
        runCatching {
            supabase.insertSpotEditLog(
                accessToken = session.accessToken,
                spotId = spotId,
                spotName = displayName,
                action = if (isCustom) "update_spot" else "update_spot_meta",
                summary = "更新了「$displayName」的点位资料${if (lat != null && lng != null) "与坐标" else ""}",
                actorId = session.userId,
                actorEmail = session.email,
                actorName = prof.nickname.ifBlank { session.email.substringBefore("@") }
            )
        }
        return Result.success(Unit)
    }

    suspend fun deleteCustomSpotWithAutoRefresh(
        spotId: String,
        spotName: String
    ): Result<Unit> {
        var session = ensureValidSession().getOrElse { return Result.failure(it) }
            ?: return Result.failure(IllegalStateException("请先登录开发者/协作者账号"))
        var res = supabase.deleteCustomSpot(session.accessToken, spotId)
        if (res.isFailure && res.exceptionOrNull()?.message?.contains("(401)") == true) {
            session = ensureValidSession(forceRefresh = true).getOrElse { return Result.failure(it) }
                ?: return Result.failure(IllegalStateException("登录已过期"))
            res = supabase.deleteCustomSpot(session.accessToken, spotId)
        }
        if (res.isSuccess) {
            val prof = profileFlow.first()
            runCatching {
                supabase.insertSpotEditLog(
                    accessToken = session.accessToken,
                    spotId = spotId,
                    spotName = spotName,
                    action = "delete_spot",
                    summary = "删除了自定义点位「$spotName」",
                    actorId = session.userId,
                    actorEmail = session.email,
                    actorName = prof.nickname.ifBlank { session.email.substringBefore("@") }
                )
            }
        }
        return res
    }

    suspend fun submitSpotFeedback(
        spot: Spot,
        category: String,
        detail: String
    ): Result<Unit> {
        val session = ensureValidSession().getOrNull()
        val prof = profileFlow.first()
        val payload = SpotFeedbackInsert(
            spotId = spot.id,
            spotName = spot.nameZh.ifBlank { spot.nameJa },
            category = category,
            detail = detail.trim(),
            reporterId = session?.userId,
            reporterEmail = session?.email.orEmpty(),
            reporterName = prof.nickname.ifBlank { "巡礼旅人" }
        )
        return supabase.submitSpotFeedback(session?.accessToken, payload)
    }

    suspend fun listSpotFeedbackWithAutoRefresh(): Result<List<SpotFeedbackItem>> {
        var session = ensureValidSession().getOrElse { return Result.failure(it) }
            ?: return Result.failure(IllegalStateException("请先登录管理员账号"))
        var res = supabase.fetchSpotFeedbackReports(session.accessToken)
        if (res.isFailure && res.exceptionOrNull()?.message?.contains("401") == true) {
            session = ensureValidSession(forceRefresh = true).getOrElse { return Result.failure(it) }
                ?: return Result.failure(IllegalStateException("登录已过期"))
            res = supabase.fetchSpotFeedbackReports(session.accessToken)
        }
        return res
    }

    suspend fun resolveSpotFeedbackWithAutoRefresh(reportId: String, status: String): Result<Unit> {
        var session = ensureValidSession().getOrElse { return Result.failure(it) }
            ?: return Result.failure(IllegalStateException("请先登录管理员账号"))
        var res = supabase.updateSpotFeedbackStatus(session.accessToken, reportId, status, session.email)
        if (res.isFailure && res.exceptionOrNull()?.message?.contains("401") == true) {
            session = ensureValidSession(forceRefresh = true).getOrElse { return Result.failure(it) }
                ?: return Result.failure(IllegalStateException("登录已过期"))
            res = supabase.updateSpotFeedbackStatus(session.accessToken, reportId, status, session.email)
        }
        return res
    }

    suspend fun shouldShowKanazawaWelcome(
        accountId: String?,
        cooldownMs: Long = 7L * 24 * 60 * 60 * 1000L
    ): Boolean {
        val safeKey = accountId?.takeIf { it.isNotBlank() }?.replace(Regex("[^a-zA-Z0-9_-]"), "_") ?: "guest"
        val prefKey = longPreferencesKey("kanazawa_welcome_shown_$safeKey")
        val lastShown = context.dataStore.data.first()[prefKey] ?: 0L
        return (System.currentTimeMillis() - lastShown) >= cooldownMs
    }

    suspend fun markKanazawaWelcomeShown(accountId: String?) {
        val safeKey = accountId?.takeIf { it.isNotBlank() }?.replace(Regex("[^a-zA-Z0-9_-]"), "_") ?: "guest"
        val prefKey = longPreferencesKey("kanazawa_welcome_shown_$safeKey")
        context.dataStore.edit { prefs ->
            prefs[prefKey] = System.currentTimeMillis()
        }
    }

    suspend fun signOut() {
        context.dataStore.edit { prefs ->
            prefs.remove(accessTokenKey)
            prefs.remove(refreshTokenKey)
            prefs.remove(pkceVerifierKey)
            prefs.remove(userIdKey)
            prefs.remove(userEmailKey)
            prefs.remove(googleAvatarKey)
            prefs.remove(nicknameKey)
            prefs.remove(handleKey)
            prefs.remove(avatarUrlKey)
            prefs.remove(checkedIdsKey)
            prefs.remove(checkedDatesKey)
            prefs.remove(checkinNotesKey)
            prefs.remove(unlockedStampsKey)
            prefs.remove(favoriteIdsKey)
            prefs.remove(cachedAdminRoleKey)
            prefs.remove(cachedAdminRoleUidKey)
        }
    }
}
