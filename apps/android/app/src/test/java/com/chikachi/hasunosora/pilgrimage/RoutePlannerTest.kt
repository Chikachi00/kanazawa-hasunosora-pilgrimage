package com.chikachi.hasunosora.pilgrimage

import com.chikachi.hasunosora.pilgrimage.model.Spot
import com.chikachi.hasunosora.pilgrimage.util.RoutePlanner
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RoutePlannerTest {

    private fun makeSpot(
        id: String,
        lat: Double,
        lng: Double,
        closedDays: List<String> = emptyList(),
        status: String = "open"
    ) = Spot(
        id = id,
        nameJa = id,
        nameZh = id,
        regionId = "kanazawa",
        sourceTag = "activity",
        placeType = "spot",
        lat = lat,
        lng = lng,
        closedDays = closedDays,
        status = status
    )

    @Test
    fun emptyInputReturnsEmptyResult() {
        val result = RoutePlanner.optimizeRoute(emptyList(), 36.5781, 136.6480, null)
        assertTrue(result.stops.isEmpty())
        assertEquals(0.0, result.totalDistanceMeters, 1e-6)
        assertEquals(0, result.totalWalkMinutes)
    }

    @Test
    fun heldKarpFindsExactOptimalOrderForLinearSpots() {
        // Start at Kanazawa Station (36.578, 136.648), spots placed along increasing longitude
        val far = makeSpot("far", 36.578, 136.678)
        val near = makeSpot("near", 36.578, 136.652)
        val mid = makeSpot("mid", 36.578, 136.662)

        val result = RoutePlanner.optimizeRoute(
            spots = listOf(far, mid, near),
            startLat = 36.578,
            startLng = 136.648,
            weekdayCode = null
        )

        assertEquals(listOf("near", "mid", "far"), result.stops.map { it.spot.id })
        assertTrue(result.algorithmLabel.contains("Held-Karp"))
        assertTrue(result.totalDistanceMeters > 0.0)
        assertTrue(result.totalWalkMinutes >= 3)
    }

    @Test
    fun permanentlyClosedSpotsAreAppendedAtEnd() {
        val open1 = makeSpot("open1", 36.578, 136.655)
        val closed = makeSpot("closed", 36.578, 136.649, status = "closed_permanently")
        val open2 = makeSpot("open2", 36.578, 136.660)

        val result = RoutePlanner.optimizeRoute(
            spots = listOf(closed, open2, open1),
            startLat = 36.578,
            startLng = 136.648,
            weekdayCode = null
        )

        assertEquals(listOf("open1", "open2", "closed"), result.stops.map { it.spot.id })
        assertFalse(result.stops[0].isPermanentlyClosed)
        assertFalse(result.stops[1].isPermanentlyClosed)
        assertTrue(result.stops[2].isPermanentlyClosed)
    }

    @Test
    fun weekdayClosedFlagMatchesSpotClosedDays() {
        val tueClosed = makeSpot("tue", 36.578, 136.655, closedDays = listOf("Tue"))
        val wedClosed = makeSpot("wed", 36.578, 136.660, closedDays = listOf("Wed"))

        val result = RoutePlanner.optimizeRoute(
            spots = listOf(tueClosed, wedClosed),
            startLat = 36.578,
            startLng = 136.648,
            weekdayCode = "Tue"
        )

        val byId = result.stops.associateBy { it.spot.id }
        assertTrue(byId.getValue("tue").isClosedOnDay)
        assertFalse(byId.getValue("wed").isClosedOnDay)
    }

    @Test
    fun twoOptHandlesMoreThan12Spots() {
        val spots = (1..14).map { i ->
            makeSpot("s$i", 36.570 + i * 0.001, 136.648 + (i % 3) * 0.001)
        }.reversed()

        val result = RoutePlanner.optimizeRoute(
            spots = spots,
            startLat = 36.570,
            startLng = 136.648,
            weekdayCode = null
        )

        assertEquals(14, result.stops.size)
        assertEquals((1..14).toList(), result.stops.map { it.order })
        assertTrue(result.algorithmLabel.contains("2-Opt"))
    }
}
