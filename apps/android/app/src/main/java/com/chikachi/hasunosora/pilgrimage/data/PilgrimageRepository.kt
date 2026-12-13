package com.chikachi.hasunosora.pilgrimage.data

import android.content.Context
import android.net.Uri
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.chikachi.hasunosora.pilgrimage.model.CategoryConfig
import com.chikachi.hasunosora.pilgrimage.model.RegionsFile
import com.chikachi.hasunosora.pilgrimage.model.Spot
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

private val Context.dataStore by preferencesDataStore(name = "hasunosora_pilgrimage")

data class AuthSession(
    val userId: String,
    val email: String,
    val accessToken: String
)

class PilgrimageRepository(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }
    val supabase = SupabaseSyncClient()

    private val checkedIdsKey = stringSetPreferencesKey("checked_spot_ids")
    private val favoriteIdsKey = stringSetPreferencesKey("favorite_spot_ids")
    private val nicknameKey = stringPreferencesKey("traveler_nickname")
    private val accessTokenKey = stringPreferencesKey("sb_access_token")
    private val userIdKey = stringPreferencesKey("sb_user_id")
    private val userEmailKey = stringPreferencesKey("sb_user_email")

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

    val favoriteIdsFlow: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        prefs[favoriteIdsKey] ?: emptySet()
    }

    val nicknameFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[nicknameKey] ?: "莲之空旅人"
    }

    val authSessionFlow: Flow<AuthSession?> = context.dataStore.data.map { prefs ->
        val token = prefs[accessTokenKey]
        val uid = prefs[userIdKey]
        val email = prefs[userEmailKey]
        if (!token.isNullOrBlank() && !uid.isNullOrBlank()) {
            AuthSession(uid, email ?: "", token)
        } else {
            null
        }
    }

    suspend fun toggleChecked(spotId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[checkedIdsKey]?.toMutableSet() ?: mutableSetOf()
            if (current.contains(spotId)) current.remove(spotId) else current.add(spotId)
            prefs[checkedIdsKey] = current
        }
        pushIfSignedIn()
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

    suspend fun handleAuthCallback(uri: Uri?): Result<AuthSession> {
        val token = supabase.extractAccessToken(uri)
            ?: return Result.failure(IllegalArgumentException("未检测到登录凭证"))
        val userResult = supabase.fetchUser(token)
        val user = userResult.getOrElse { return Result.failure(it) }
        val session = AuthSession(user.id, user.email ?: "", token)

        context.dataStore.edit { prefs ->
            prefs[accessTokenKey] = session.accessToken
            prefs[userIdKey] = session.userId
            prefs[userEmailKey] = session.email
        }
        syncWithCloud()
        return Result.success(session)
    }

    suspend fun syncWithCloud(): Result<Unit> {
        val session = authSessionFlow.first() ?: return Result.success(Unit)
        val remote = supabase.pullCloudState(session.accessToken, session.userId)
            .getOrElse { return Result.failure(it) }

        val localChecked = checkedIdsFlow.first()
        val localFavorites = favoriteIdsFlow.first()
        val localNick = nicknameFlow.first()

        val mergedChecked = localChecked + (remote?.checkedIds ?: emptyList())
        val mergedFavorites = localFavorites + (remote?.favoriteIds ?: emptyList())
        val mergedNick = if (localNick == "莲之空旅人" && !remote?.nickname.isNullOrBlank()) {
            remote!!.nickname
        } else {
            localNick
        }

        context.dataStore.edit { prefs ->
            prefs[checkedIdsKey] = mergedChecked
            prefs[favoriteIdsKey] = mergedFavorites
            prefs[nicknameKey] = mergedNick
        }

        return supabase.pushCloudState(
            session.accessToken,
            CloudPilgrimageState(
                userId = session.userId,
                nickname = mergedNick,
                checkedIds = mergedChecked.toList(),
                favoriteIds = mergedFavorites.toList()
            )
        )
    }

    private suspend fun pushIfSignedIn() {
        val session = authSessionFlow.first() ?: return
        val checked = checkedIdsFlow.first()
        val favs = favoriteIdsFlow.first()
        val nick = nicknameFlow.first()
        supabase.pushCloudState(
            session.accessToken,
            CloudPilgrimageState(
                userId = session.userId,
                nickname = nick,
                checkedIds = checked.toList(),
                favoriteIds = favs.toList()
            )
        )
    }

    suspend fun signOut() {
        context.dataStore.edit { prefs ->
            prefs.remove(accessTokenKey)
            prefs.remove(userIdKey)
            prefs.remove(userEmailKey)
        }
    }
}
