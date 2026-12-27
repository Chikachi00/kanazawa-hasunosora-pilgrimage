package com.chikachi.hasunosora.pilgrimage

import com.chikachi.hasunosora.pilgrimage.model.Spot
import com.chikachi.hasunosora.pilgrimage.util.GoogleMapsUrlBuilder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GoogleMapsUrlBuilderTest {

    private val sampleSpot = Spot(
        id = "shinjuku-buffet",
        nameJa = "グラスコート 京王プラザホテル",
        nameZh = "京王广场大酒店 Glass Court 自助餐厅",
        regionId = "tokyo",
        sourceTag = "activity",
        placeType = "meal",
        lat = 35.6897,
        lng = 139.6946,
        description = "新宿自助餐厅",
        googleQuery = "スーパーブッフェ グラスコート"
    )

    @Test
    fun prefersGoogleQueryForPlacePageLookupInsteadOfRawCoordinates() {
        val geo = GoogleMapsUrlBuilder.buildSpotGeoUriString(sampleSpot)
        val web = GoogleMapsUrlBuilder.buildSpotWebSearchUrl(sampleSpot)

        assertTrue(geo.startsWith("geo:35.6897,139.6946?q="))
        assertFalse("must search by place name, not bare lat,lng", geo.endsWith("?q=35.6897,139.6946"))
        assertTrue(web.contains("/@35.6897,139.6946,17z"))
        assertFalse(web.contains("?api=1&query=35.6897"))
    }

    @Test
    fun ignoreLegacyQueryFallsBackToPrimaryNameJa() {
        val resolved = GoogleMapsUrlBuilder.resolveSpotQuery(sampleSpot, ignoreLegacyQuery = true)
        assertEquals("グラスコート 京王プラザホテル", resolved)
    }

    @Test
    fun stripsSlashesFromWebSearchPathAndFallsBackToCoordsWhenNamesBlank() {
        val slashSpot = sampleSpot.copy(googleQuery = "Cafe / Bar  Kanazawa")
        val web = GoogleMapsUrlBuilder.buildSpotWebSearchUrl(slashSpot)
        assertTrue(web.contains("/maps/search/Cafe%20Bar%20Kanazawa/@35.6897,139.6946,17z"))

        val blankSpot = sampleSpot.copy(nameJa = "", nameZh = "", googleQuery = null)
        assertEquals(
            "geo:35.6897,139.6946?q=35.6897,139.6946",
            GoogleMapsUrlBuilder.buildSpotGeoUriString(blankSpot)
        )
        assertEquals(
            "https://www.google.com/maps/search/?api=1&query=35.6897,139.6946",
            GoogleMapsUrlBuilder.buildSpotWebSearchUrl(blankSpot)
        )
    }
}
