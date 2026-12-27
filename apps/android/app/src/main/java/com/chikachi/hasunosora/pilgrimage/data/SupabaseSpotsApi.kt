package com.chikachi.hasunosora.pilgrimage.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject

/**
 * Pure JSON patch builder for `custom_spots` PATCH requests.
 * Explicitly omits `lat` / `lng` when null so PostgreSQL NOT NULL columns never receive `null` (23502).
 */
internal fun buildCustomSpotMetaPatchJson(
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
): String {
    val cleanZh = nameZh?.replace(Regex("\\s*[\\r\\n]+\\s*"), " ")?.trim()?.takeIf { it.isNotBlank() }
    val cleanJa = nameJa?.replace(Regex("\\s*[\\r\\n]+\\s*"), " ")?.trim()?.takeIf { it.isNotBlank() }
    return buildJsonObject {
        if (cleanZh != null) put("name_zh", JsonPrimitive(cleanZh))
        if (cleanJa != null) put("name_ja", JsonPrimitive(cleanJa))
        sourceTag?.takeIf { it.isNotBlank() }?.let { put("source_tag", JsonPrimitive(it)) }
        regionId?.takeIf { it.isNotBlank() }?.let { put("region_id", JsonPrimitive(it)) }
        placeType?.takeIf { it.isNotBlank() }?.let { put("place_type", JsonPrimitive(it)) }
        if (lat != null && lng != null) {
            put("lat", JsonPrimitive(lat))
            put("lng", JsonPrimitive(lng))
        }
        put("description", JsonPrimitive(description.trim()))
        put("hours", JsonPrimitive(hours?.trim() ?: ""))
        if (closedDays != null) {
            put("closed_days", JsonArray(closedDays.map { JsonPrimitive(it) }))
        }
        status?.takeIf { it.isNotBlank() }?.let { put("status", JsonPrimitive(it)) }
    }.toString()
}

/**
 * Domain API for custom spots, global coordinate/meta overrides, Google Places calibration,
 * and user feedback reports, backed by [SupabaseHttp].
 */
internal object SupabaseSpotsApi {
    private val json get() = SupabaseHttp.json

    suspend fun searchGooglePlaces(
        accessToken: String,
        query: String,
        regionHint: String = "金沢",
        maxResults: Int = 5
    ): Result<List<GooglePlaceCandidate>> = withContext(Dispatchers.IO) {
        runCatching {
            val body = json.encodeToString(
                GoogleCalibrateRequest(
                    query = query.trim(),
                    regionHint = regionHint,
                    maxResults = maxResults
                )
            )
            val resp = SupabaseHttp.request(
                method = "POST",
                url = "${SupabaseConfig.URL}/functions/v1/calibrate-place",
                accessToken = accessToken,
                body = body.toByteArray(),
                connectTimeoutMs = 12000,
                readTimeoutMs = 12000
            )
            if (!resp.isSuccess) {
                val parsedErr = runCatching { json.decodeFromString<GoogleCalibrateResponse>(resp.body).error }.getOrNull()
                error(parsedErr ?: "Google 校准失败 (${resp.code})")
            }
            val parsed = json.decodeFromString<GoogleCalibrateResponse>(resp.body)
            if (!parsed.error.isNullOrBlank()) error(parsed.error)
            if (parsed.candidates.isNotEmpty()) {
                parsed.candidates
            } else if (parsed.lat != null && parsed.lng != null) {
                listOf(
                    GooglePlaceCandidate(
                        lat = parsed.lat,
                        lng = parsed.lng,
                        displayName = parsed.displayName,
                        formattedAddress = parsed.formattedAddress,
                        hours = parsed.hours,
                        closedDays = parsed.closedDays
                    )
                )
            } else {
                emptyList()
            }
        }
    }

    suspend fun createCustomSpot(
        accessToken: String,
        payload: CustomSpotInsertPayload
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val resp = SupabaseHttp.request(
                method = "POST",
                url = "${SupabaseConfig.URL}/rest/v1/custom_spots",
                accessToken = accessToken,
                headers = mapOf("Prefer" to "return=minimal"),
                body = json.encodeToString(payload).toByteArray()
            )
            if (!resp.isSuccess) {
                error("保存新地点失败 (${resp.code}): ${resp.body.take(140).ifBlank { "HTTP ${resp.code}" }}")
            }
        }
    }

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
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val body = buildCustomSpotMetaPatchJson(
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
            val resp = SupabaseHttp.request(
                method = "PATCH",
                url = "${SupabaseConfig.URL}/rest/v1/custom_spots?id=eq.${SupabaseHttp.encode(spotId)}",
                accessToken = accessToken,
                headers = mapOf("Prefer" to "return=minimal"),
                body = body.toByteArray()
            )
            if (!resp.isSuccess) {
                error("更新点位资料失败 (${resp.code}): ${resp.body.take(140).ifBlank { "HTTP ${resp.code}" }}")
            }
        }
    }

    suspend fun deleteCustomSpot(
        accessToken: String,
        spotId: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val resp = SupabaseHttp.request(
                method = "DELETE",
                url = "${SupabaseConfig.URL}/rest/v1/custom_spots?id=eq.${SupabaseHttp.encode(spotId)}",
                accessToken = accessToken,
                headers = mapOf("Prefer" to "return=minimal")
            )
            if (!resp.isSuccess) {
                error("删除点位失败 (${resp.code}): ${resp.body.take(140).ifBlank { "HTTP ${resp.code}" }}")
            }
        }
    }

    suspend fun fetchGlobalSpotMeta(): Result<Map<String, SpotMetaOverrideRow>> = withContext(Dispatchers.IO) {
        runCatching {
            val resp = SupabaseHttp.request(
                method = "GET",
                url = "${SupabaseConfig.URL}/rest/v1/spot_meta_overrides?select=spot_id,name_zh,name_ja,source_tag,region_id,place_type,description,hours,closed_days,status",
                connectTimeoutMs = 8000,
                readTimeoutMs = 8000
            )
            if (!resp.isSuccess) return@runCatching emptyMap()
            val rows = json.decodeFromString<List<SpotMetaOverrideRow>>(resp.body)
            rows.filter { it.spotId.isNotBlank() }.associateBy { it.spotId }
        }
    }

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
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanZh = nameZh?.replace(Regex("\\s*[\\r\\n]+\\s*"), " ")?.trim()?.takeIf { it.isNotBlank() }
            val cleanJa = nameJa?.replace(Regex("\\s*[\\r\\n]+\\s*"), " ")?.trim()?.takeIf { it.isNotBlank() }
            val body = json.encodeToString(
                SpotMetaUpsertPayload(
                    spotId = spotId,
                    nameZh = cleanZh,
                    nameJa = cleanJa,
                    sourceTag = sourceTag?.takeIf { it.isNotBlank() },
                    regionId = regionId?.takeIf { it.isNotBlank() },
                    placeType = placeType?.takeIf { it.isNotBlank() },
                    description = description.trim(),
                    hours = hours?.trim() ?: "",
                    closedDays = closedDays,
                    status = status?.takeIf { it.isNotBlank() },
                    updatedBy = userId
                )
            )
            val resp = SupabaseHttp.request(
                method = "POST",
                url = "${SupabaseConfig.URL}/rest/v1/spot_meta_overrides",
                accessToken = accessToken,
                headers = mapOf("Prefer" to "resolution=merge-duplicates,return=minimal"),
                body = body.toByteArray()
            )
            if (!resp.isSuccess) {
                val err = resp.body.take(160).ifBlank { "HTTP ${resp.code}" }
                if (err.contains("spot_meta_overrides")) {
                    error("请先在 Supabase SQL Editor 执行一次建表脚本（spot_meta_overrides）")
                }
                error("保存点位资料失败 (${resp.code}): $err")
            }
        }
    }

    suspend fun saveGlobalSpotCoord(
        accessToken: String,
        spotId: String,
        lat: Double,
        lng: Double,
        userId: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val body = json.encodeToString(
                SpotCoordUpsertPayload(spotId = spotId, lat = lat, lng = lng, updatedBy = userId)
            )
            val resp = SupabaseHttp.request(
                method = "POST",
                url = "${SupabaseConfig.URL}/rest/v1/spot_coord_overrides",
                accessToken = accessToken,
                headers = mapOf("Prefer" to "resolution=merge-duplicates,return=minimal"),
                body = body.toByteArray()
            )
            if (!resp.isSuccess) {
                error("保存点位坐标失败 (${resp.code}): ${resp.body.take(140).ifBlank { "HTTP ${resp.code}" }}")
            }
        }
    }

    suspend fun submitSpotFeedback(
        accessToken: String?,
        payload: SpotFeedbackInsert
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val resp = SupabaseHttp.request(
                method = "POST",
                url = "${SupabaseConfig.URL}/rest/v1/spot_feedback_reports",
                accessToken = accessToken,
                headers = mapOf("Prefer" to "return=minimal"),
                body = json.encodeToString(payload).toByteArray()
            )
            if (!resp.isSuccess) {
                error("提交勘误失败 (${resp.code}): ${resp.body.take(140).ifBlank { "HTTP ${resp.code}" }}")
            }
        }
    }

    suspend fun fetchSpotFeedbackReports(accessToken: String): Result<List<SpotFeedbackItem>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val resp = SupabaseHttp.request(
                    method = "GET",
                    url = "${SupabaseConfig.URL}/rest/v1/spot_feedback_reports?select=id,spot_id,spot_name,category,detail,reporter_email,reporter_name,status,created_at&order=created_at.desc&limit=80",
                    accessToken = accessToken,
                    connectTimeoutMs = 8000,
                    readTimeoutMs = 8000
                )
                if (resp.code == 401) error("HTTP 401")
                if (!resp.isSuccess) error("拉取反馈失败 (${resp.code})")
                json.decodeFromString<List<SpotFeedbackItem>>(resp.body)
            }
        }

    suspend fun updateSpotFeedbackStatus(
        accessToken: String,
        reportId: String,
        status: String,
        reviewerEmail: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val resp = SupabaseHttp.request(
                method = "PATCH",
                url = "${SupabaseConfig.URL}/rest/v1/spot_feedback_reports?id=eq.${SupabaseHttp.encode(reportId)}",
                accessToken = accessToken,
                headers = mapOf("Prefer" to "return=minimal"),
                body = json.encodeToString(SpotFeedbackPatch(status = status, reviewedBy = reviewerEmail)).toByteArray(),
                connectTimeoutMs = 8000,
                readTimeoutMs = 8000
            )
            if (resp.code == 401) error("HTTP 401")
            if (!resp.isSuccess) error("更新反馈状态失败 (${resp.code})")
        }
    }
}
