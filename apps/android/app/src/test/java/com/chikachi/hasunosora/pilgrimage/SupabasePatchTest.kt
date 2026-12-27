package com.chikachi.hasunosora.pilgrimage

import com.chikachi.hasunosora.pilgrimage.data.CloudPilgrimageState
import com.chikachi.hasunosora.pilgrimage.data.buildCustomSpotMetaPatchJson
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SupabasePatchTest {

    private val lenientJson = Json { ignoreUnknownKeys = true }

    @Test
    fun customSpotPatchOmitsLatLngWhenNullToPrevent23502() {
        val raw = buildCustomSpotMetaPatchJson(
            nameZh = "吉崎なぎさ公園\n测试",
            nameJa = "吉崎なぎさ公園",
            description = "  desc  ",
            hours = "9:00-17:00",
            lat = null,
            lng = null
        )
        val obj = Json.parseToJsonElement(raw).jsonObject
        assertFalse("lat must be omitted when null", obj.containsKey("lat"))
        assertFalse("lng must be omitted when null", obj.containsKey("lng"))
        assertEquals("\"吉崎なぎさ公園 测试\"", obj["name_zh"].toString())
        assertEquals("\"desc\"", obj["description"].toString())
    }

    @Test
    fun customSpotPatchIncludesLatLngPlaceTypeAndStatusWhenProvided() {
        val raw = buildCustomSpotMetaPatchJson(
            nameZh = "测试点位",
            nameJa = null,
            sourceTag = "prep",
            regionId = "kaga",
            placeType = "station",
            description = "ok",
            hours = null,
            lat = 36.578,
            lng = 136.648,
            closedDays = listOf("Tue"),
            status = "closed_permanently"
        )
        val obj = Json.parseToJsonElement(raw).jsonObject
        assertTrue(obj.containsKey("lat"))
        assertTrue(obj.containsKey("lng"))
        assertTrue(obj.containsKey("closed_days"))
        assertEquals("\"station\"", obj["place_type"].toString())
        assertEquals("\"kaga\"", obj["region_id"].toString())
        assertEquals("\"prep\"", obj["source_tag"].toString())
        assertEquals("\"closed_permanently\"", obj["status"].toString())
        assertFalse("blank/null nameJa should be omitted", obj.containsKey("name_ja"))
    }

    @Test
    fun cloudPilgrimageStateDecodesLegacyRowsWithoutStampsOrJournals() {
        val legacyPayload = """
            {
              "user_id": "u-123",
              "nickname": "花帆推",
              "checked_ids": ["kz-omicho"],
              "favorite_ids": ["kz-kenrokuen"]
            }
        """.trimIndent()
        val decoded = lenientJson.decodeFromString<CloudPilgrimageState>(legacyPayload)
        assertEquals("u-123", decoded.userId)
        assertEquals("花帆推", decoded.nickname)
        assertEquals(listOf("kz-omicho"), decoded.checkedIds)
        assertEquals(listOf("kz-kenrokuen"), decoded.favoriteIds)
        assertTrue(decoded.landmarkStamps.isEmpty())
        assertTrue(decoded.checkinDates.isEmpty())
        assertTrue(decoded.checkinNotes.isEmpty())
    }

    @Test
    fun cloudPilgrimageStatePreservesStampsDatesAndJournals() {
        val fullPayload = """
            {
              "user_id": "u-123",
              "checked_ids": ["kz-omicho"],
              "favorite_ids": [],
              "landmark_stamps": {"tsuzumi": "2026.12.27"},
              "checkin_dates": {"kz-omicho": "2026.12.27"},
              "checkin_notes": {"kz-omicho": "海鲜盖饭超赞"}
            }
        """.trimIndent()
        val decoded = lenientJson.decodeFromString<CloudPilgrimageState>(fullPayload)
        assertEquals("2026.12.27", decoded.landmarkStamps["tsuzumi"])
        assertEquals("2026.12.27", decoded.checkinDates["kz-omicho"])
        assertEquals("海鲜盖饭超赞", decoded.checkinNotes["kz-omicho"])
    }
}
