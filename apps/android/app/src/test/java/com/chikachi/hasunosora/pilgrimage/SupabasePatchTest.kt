package com.chikachi.hasunosora.pilgrimage

import com.chikachi.hasunosora.pilgrimage.data.buildCustomSpotMetaPatchJson
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SupabasePatchTest {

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
    fun customSpotPatchIncludesLatLngWhenBothProvided() {
        val raw = buildCustomSpotMetaPatchJson(
            nameZh = "测试点位",
            nameJa = null,
            description = "ok",
            hours = null,
            lat = 36.578,
            lng = 136.648,
            closedDays = listOf("Tue")
        )
        val obj = Json.parseToJsonElement(raw).jsonObject
        assertTrue(obj.containsKey("lat"))
        assertTrue(obj.containsKey("lng"))
        assertTrue(obj.containsKey("closed_days"))
        assertFalse("blank/null nameJa should be omitted", obj.containsKey("name_ja"))
    }
}
