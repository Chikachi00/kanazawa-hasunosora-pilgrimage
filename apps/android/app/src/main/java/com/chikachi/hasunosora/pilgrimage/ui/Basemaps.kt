package com.chikachi.hasunosora.pilgrimage.ui

enum class BasemapType(val label: String) {
    LIBERTY("铁路详图（推荐）"),
    PASTEL("极简粉彩底图"),
    GSI("日本国土地理院"),
    SATELLITE("高清卫星图")
}

object BasemapStyles {
    const val LIBERTY_URL = "https://tiles.openfreemap.org/styles/liberty"
    const val PASTEL_URL = "https://basemaps.cartocdn.com/gl/voyager-gl-style/style.json"

    val GSI_JSON = """
        {
          "version": 8,
          "sources": {
            "gsi": {
              "type": "raster",
              "tiles": ["https://cyberjapandata.gsi.go.jp/xyz/std/{z}/{x}/{y}.png"],
              "tileSize": 256,
              "attribution": "© 国土地理院"
            }
          },
          "layers": [
            { "id": "gsi-layer", "type": "raster", "source": "gsi", "minzoom": 2, "maxzoom": 18 }
          ]
        }
    """.trimIndent()

    val SATELLITE_JSON = """
        {
          "version": 8,
          "sources": {
            "esri": {
              "type": "raster",
              "tiles": ["https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/{z}/{y}/{x}"],
              "tileSize": 256,
              "attribution": "© Esri World Imagery"
            }
          },
          "layers": [
            { "id": "esri-layer", "type": "raster", "source": "esri", "minzoom": 2, "maxzoom": 19 }
          ]
        }
    """.trimIndent()
}

val PLACE_TYPE_EMOJIS = mapOf(
    "station" to ("车站/机场" to "🚄"),
    "dessert" to ("甜品" to "🍨"),
    "drink" to ("饮料" to "🧃"),
    "meal" to ("正餐" to "🍽️"),
    "cafe" to ("咖啡厅" to "☕"),
    "snack" to ("小吃" to "🍢"),
    "shop" to ("商店" to "🛍️"),
    "experience" to ("体验" to "🎨"),
    "game" to ("游戏/游乐" to "🎮"),
    "spot" to ("景点" to "📍"),
    "passby" to ("路过/机位" to "👣")
)

val WEEKDAY_OPTIONS = listOf(
    "Mon" to "周一",
    "Tue" to "周二",
    "Wed" to "周三",
    "Thu" to "周四",
    "Fri" to "周五",
    "Sat" to "周六",
    "Sun" to "周日"
)
