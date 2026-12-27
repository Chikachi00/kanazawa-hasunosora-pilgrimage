package com.chikachi.hasunosora.pilgrimage

import com.chikachi.hasunosora.pilgrimage.ui.KANAZAWA_LANDMARK_STAMPS
import com.chikachi.hasunosora.pilgrimage.util.RoutePlanner
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class KanazawaStampsTest {

    @Test
    fun landmarkStampsHaveFiveUniqueEntriesWithValidCoordinates() {
        assertEquals(5, KANAZAWA_LANDMARK_STAMPS.size)
        val ids = KANAZAWA_LANDMARK_STAMPS.map { it.id }.toSet()
        assertEquals(5, ids.size)
        assertTrue(ids.containsAll(listOf("utatsuyama", "tsuzumi", "kenrokuen", "higashi", "omicho")))

        for (stamp in KANAZAWA_LANDMARK_STAMPS) {
            assertTrue("lat out of Kanazawa range: ${stamp.id}", stamp.lat in 36.5..36.7)
            assertTrue("lng out of Kanazawa range: ${stamp.id}", stamp.lng in 136.5..136.8)
            assertTrue("radius must be positive: ${stamp.id}", stamp.radiusMeters in 150.0..500.0)
            assertTrue(stamp.localizedQuote("zh").isNotBlank())
            assertTrue(stamp.localizedQuote("ja").isNotBlank())
            assertTrue(stamp.localizedQuote("en").isNotBlank())
            assertTrue(stamp.localizedQuote("ko").isNotBlank())
        }
    }

    @Test
    fun exactLandmarkCoordinatesAreWithinGeofenceRadius() {
        for (stamp in KANAZAWA_LANDMARK_STAMPS) {
            val d = RoutePlanner.distanceMeters(stamp.lat, stamp.lng, stamp.lat, stamp.lng)
            assertTrue(d <= stamp.radiusMeters)
        }
    }
}
