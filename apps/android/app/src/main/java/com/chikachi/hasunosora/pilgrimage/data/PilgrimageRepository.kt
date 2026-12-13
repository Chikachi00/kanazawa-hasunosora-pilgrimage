package com.chikachi.hasunosora.pilgrimage.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.chikachi.hasunosora.pilgrimage.model.CategoryConfig
import com.chikachi.hasunosora.pilgrimage.model.RegionsFile
import com.chikachi.hasunosora.pilgrimage.model.Spot
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

private val Context.dataStore by preferencesDataStore(name = "hasunosora_pilgrimage")

class PilgrimageRepository(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }
    private val checkedIdsKey = stringSetPreferencesKey("checked_spot_ids")
    private val favoriteIdsKey = stringSetPreferencesKey("favorite_spot_ids")
    private val nicknameKey = stringPreferencesKey("traveler_nickname")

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

    suspend fun toggleChecked(spotId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[checkedIdsKey]?.toMutableSet() ?: mutableSetOf()
            if (current.contains(spotId)) current.remove(spotId) else current.add(spotId)
            prefs[checkedIdsKey] = current
        }
    }

    suspend fun toggleFavorite(spotId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[favoriteIdsKey]?.toMutableSet() ?: mutableSetOf()
            if (current.contains(spotId)) current.remove(spotId) else current.add(spotId)
            prefs[favoriteIdsKey] = current
        }
    }

    suspend fun updateNickname(name: String) {
        context.dataStore.edit { prefs ->
            prefs[nicknameKey] = name.trim().ifEmpty { "莲之空旅人" }
        }
    }
}
