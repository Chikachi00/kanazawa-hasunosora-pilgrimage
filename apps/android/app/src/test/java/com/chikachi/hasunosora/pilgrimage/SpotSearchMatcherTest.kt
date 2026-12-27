package com.chikachi.hasunosora.pilgrimage

import com.chikachi.hasunosora.pilgrimage.model.RegionConfig
import com.chikachi.hasunosora.pilgrimage.model.Spot
import com.chikachi.hasunosora.pilgrimage.util.SpotSearchMatcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SpotSearchMatcherTest {

    private val regions = listOf(
        RegionConfig(id = "kanazawa", name = "金泽市内", nameJa = "金沢市内", group = "石川县", lat = 36.5613, lng = 136.6562, zoom = 13.0)
    )

    private val spots = listOf(
        Spot(
            id = "kz-station",
            nameJa = "金沢駅 鼓門",
            nameZh = "金泽站 鼓门",
            regionId = "kanazawa",
            sourceTag = "activity",
            placeType = "station",
            lat = 36.578081,
            lng = 136.648176,
            description = "北陆新干线玄关"
        ),
        Spot(
            id = "kz-omicho",
            nameJa = "近江町市場",
            nameZh = "近江町市场",
            regionId = "kanazawa",
            sourceTag = "prep",
            placeType = "meal",
            lat = 36.5718,
            lng = 136.6565,
            description = "花帆与沙耶香海鲜午餐"
        ),
        Spot(
            id = "kz-kenrokuen",
            nameJa = "兼六園",
            nameZh = "兼六园",
            regionId = "kanazawa",
            sourceTag = "card",
            placeType = "spot",
            lat = 36.5621,
            lng = 136.6626,
            description = "日本三大名园"
        )
    )

    @Test
    fun normalizesShinjitaiTraditionalAndKatakana() {
        assertEquals("金泽站", SpotSearchMatcher.normalize("金沢駅"))
        assertEquals(SpotSearchMatcher.normalize("カフェ"), SpotSearchMatcher.normalize("かふぇ"))
    }

    @Test
    fun searchesAcrossShinjitaiRomajiAliasesAndDescriptions() {
        assertEquals("kz-station", SpotSearchMatcher.search(spots, "金沢駅", regions).first().id)
        assertEquals("kz-station", SpotSearchMatcher.search(spots, "tsuzumimon", regions).first().id)
        assertEquals("kz-omicho", SpotSearchMatcher.search(spots, "omicho", regions).first().id)
        assertEquals("kz-kenrokuen", SpotSearchMatcher.search(spots, "kenrokuen", regions).first().id)
        assertTrue(SpotSearchMatcher.search(spots, "花帆", regions).any { it.id == "kz-omicho" })
        assertEquals(3, SpotSearchMatcher.search(spots, "   ", regions).size)
    }
}
