package com.chikachi.hasunosora.pilgrimage.util

import com.chikachi.hasunosora.pilgrimage.model.Spot
import java.net.URLEncoder

object GoogleMapsUrlBuilder {

    private fun encodeUrlPart(value: String): String =
        URLEncoder.encode(value, "UTF-8").replace("+", "%20")

    fun resolveSpotQuery(spot: Spot, ignoreLegacyQuery: Boolean = false): String {
        val primaryName = spot.nameJa.ifBlank { spot.nameZh }.trim()
        return if (ignoreLegacyQuery) {
            primaryName
        } else {
            spot.googleQuery?.takeIf { it.isNotBlank() }?.trim() ?: primaryName
        }
    }

    fun buildSpotGeoUriString(spot: Spot, ignoreLegacyQuery: Boolean = false): String {
        val query = resolveSpotQuery(spot, ignoreLegacyQuery)
        return if (query.isBlank()) {
            "geo:${spot.lat},${spot.lng}?q=${spot.lat},${spot.lng}"
        } else {
            "geo:${spot.lat},${spot.lng}?q=${encodeUrlPart(query)}"
        }
    }

    fun buildSpotWebSearchUrl(spot: Spot, ignoreLegacyQuery: Boolean = false): String {
        val query = resolveSpotQuery(spot, ignoreLegacyQuery)
        return if (query.isBlank()) {
            "https://www.google.com/maps/search/?api=1&query=${spot.lat},${spot.lng}"
        } else {
            val safeQuery = query.replace("/", " ").replace(Regex("\\s+"), " ").trim()
            "https://www.google.com/maps/search/${encodeUrlPart(safeQuery)}/@${spot.lat},${spot.lng},17z"
        }
    }
}
