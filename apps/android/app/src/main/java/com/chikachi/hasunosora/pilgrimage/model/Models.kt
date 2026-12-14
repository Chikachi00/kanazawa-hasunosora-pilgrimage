package com.chikachi.hasunosora.pilgrimage.model

import kotlinx.serialization.Serializable

@Serializable
data class Spot(
    val id: String,
    val nameJa: String,
    val nameZh: String = "",
    val googleQuery: String? = null,
    val regionId: String,
    val subAreaId: String? = null,
    val parentId: String? = null,
    val sourceTag: String,
    val placeType: String,
    val lat: Double,
    val lng: Double,
    val description: String = "",
    val descriptionJa: String? = null,
    val descriptionEn: String? = null,
    val descriptionKo: String? = null,
    val hours: String? = null,
    val closedDays: List<String> = emptyList(),
    val reservationRequired: Boolean = false,
    val status: String = "open",
    val image: String? = null,
    val gallery: List<String> = emptyList()
) {
    fun localizedTitle(langCode: String): String =
        if (langCode == "zh") nameZh.ifBlank { nameJa } else nameJa.ifBlank { nameZh }

    fun localizedDescription(langCode: String): String = when (langCode) {
        "ja" -> descriptionJa?.takeIf { it.isNotBlank() } ?: description
        "en" -> descriptionEn?.takeIf { it.isNotBlank() } ?: description
        "ko" -> descriptionKo?.takeIf { it.isNotBlank() } ?: description
        else -> description
    }
}

@Serializable
data class CategoryConfig(
    val id: String,
    val short: String,
    val label: String,
    val fullLabel: String,
    val color: String,
    val bgColor: String,
    val placeholderColor: String,
    val order: Int
)

@Serializable
data class SubAreaConfig(
    val id: String,
    val name: String,
    val lat: Double,
    val lng: Double,
    val zoom: Double
)

@Serializable
data class RegionConfig(
    val id: String,
    val name: String,
    val nameJa: String,
    val group: String,
    val lat: Double,
    val lng: Double,
    val zoom: Double,
    val subAreas: List<SubAreaConfig> = emptyList()
)

@Serializable
data class RegionsFile(
    val defaultRegionId: String,
    val regions: List<RegionConfig>
)

data class MapViewportBounds(
    val north: Double,
    val south: Double,
    val east: Double,
    val west: Double
) {
    fun contains(lat: Double, lng: Double): Boolean =
        lat in south..north && lng in west..east
}
