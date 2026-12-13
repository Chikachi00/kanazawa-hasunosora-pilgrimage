package com.chikachi.hasunosora.pilgrimage.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.chikachi.hasunosora.pilgrimage.model.CategoryConfig
import com.chikachi.hasunosora.pilgrimage.model.MapViewportBounds
import com.chikachi.hasunosora.pilgrimage.model.Spot
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.style.expressions.Expression
import org.maplibre.android.style.layers.CircleLayer
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.layers.SymbolLayer
import org.maplibre.android.style.sources.GeoJsonOptions
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.Point

data class CameraCommand(
    val lat: Double,
    val lng: Double,
    val zoom: Double,
    val nonce: Long = System.nanoTime()
)

class MapController {
    var map: MapLibreMap? = null

    fun animateTo(lat: Double, lng: Double, zoom: Double) {
        val pos = CameraPosition.Builder()
            .target(LatLng(lat, lng))
            .zoom(zoom)
            .build()
        map?.animateCamera(CameraUpdateFactory.newCameraPosition(pos), 650)
    }

    fun zoomBy(delta: Double) {
        val m = map ?: return
        val current = m.cameraPosition.zoom
        m.animateCamera(CameraUpdateFactory.zoomTo((current + delta).coerceIn(4.5, 18.5)), 250)
    }
}

private const val SOURCE_ID = "hasunosora-spots-source"
private const val CLUSTER_LAYER_ID = "hasunosora-spots-clusters"
private const val CLUSTER_COUNT_LAYER_ID = "hasunosora-spots-cluster-count"
private const val HALO_LAYER_ID = "hasunosora-spots-halo"
private const val CIRCLE_LAYER_ID = "hasunosora-spots-circles"
private const val PICKED_SOURCE_ID = "hasunosora-picked-source"
private const val PICKED_HALO_LAYER_ID = "hasunosora-picked-halo"
private const val PICKED_DOT_LAYER_ID = "hasunosora-picked-dot"

private fun buildFeatureCollection(
    spots: List<Spot>,
    categories: List<CategoryConfig>,
    selectedSpotId: String?,
    checkedIds: Set<String>,
    selectedWeekday: String?
): FeatureCollection {
    val colorMap = categories.associate { it.id to it.color }
    val features = spots.map { spot ->
        val isChecked = checkedIds.contains(spot.id)
        val isSelected = selectedSpotId == spot.id
        val isClosed = selectedWeekday != null && spot.closedDays.contains(selectedWeekday)
        val fillColor = if (isChecked) "#10B981" else (colorMap[spot.sourceTag] ?: "#E11D48")

        Feature.fromGeometry(Point.fromLngLat(spot.lng, spot.lat)).apply {
            addStringProperty("id", spot.id)
            addStringProperty("color", fillColor)
            addNumberProperty("selected", if (isSelected) 1 else 0)
            addNumberProperty("closed", if (isClosed) 1 else 0)
        }
    }
    return FeatureCollection.fromFeatures(features)
}

private fun ensureSpotLayers(
    style: Style,
    featureCollection: FeatureCollection
) {
    val existingSource = style.getSourceAs<GeoJsonSource>(SOURCE_ID)
    if (existingSource != null) {
        existingSource.setGeoJson(featureCollection)
    } else {
        val options = GeoJsonOptions()
            .withCluster(true)
            .withClusterMaxZoom(15)
            .withClusterRadius(36)
        style.addSource(GeoJsonSource(SOURCE_ID, featureCollection, options))
    }

    if (style.getLayer(CLUSTER_LAYER_ID) == null) {
        val clusterLayer = CircleLayer(CLUSTER_LAYER_ID, SOURCE_ID).withProperties(
            PropertyFactory.circleRadius(
                Expression.step(
                    Expression.get("point_count"),
                    Expression.literal(13f),
                    Expression.stop(6, 16f),
                    Expression.stop(15, 19f)
                )
            ),
            PropertyFactory.circleColor(
                Expression.step(
                    Expression.get("point_count"),
                    Expression.literal("#E11D48"),
                    Expression.stop(6, "#EA580C"),
                    Expression.stop(15, "#7C3AED")
                )
            ),
            PropertyFactory.circleOpacity(0.92f),
            PropertyFactory.circleStrokeWidth(2.4f),
            PropertyFactory.circleStrokeColor("#FFFFFF")
        ).withFilter(Expression.has("point_count"))
        style.addLayer(clusterLayer)
    }

    if (style.getLayer(CLUSTER_COUNT_LAYER_ID) == null) {
        val countLayer = SymbolLayer(CLUSTER_COUNT_LAYER_ID, SOURCE_ID).withProperties(
            PropertyFactory.textField(Expression.get("point_count_abbreviated")),
            PropertyFactory.textSize(11f),
            PropertyFactory.textColor("#FFFFFF")
        ).withFilter(Expression.has("point_count"))
        style.addLayer(countLayer)
    }

    if (style.getLayer(HALO_LAYER_ID) == null) {
        val haloLayer = CircleLayer(HALO_LAYER_ID, SOURCE_ID).withProperties(
            PropertyFactory.circleRadius(
                Expression.switchCase(
                    Expression.eq(Expression.get("selected"), Expression.literal(1)),
                    Expression.literal(15f),
                    Expression.literal(0f)
                )
            ),
            PropertyFactory.circleColor(Expression.get("color")),
            PropertyFactory.circleOpacity(0.28f)
        ).withFilter(Expression.not(Expression.has("point_count")))
        style.addLayer(haloLayer)
    }

    if (style.getLayer(CIRCLE_LAYER_ID) == null) {
        val circleLayer = CircleLayer(CIRCLE_LAYER_ID, SOURCE_ID).withProperties(
            PropertyFactory.circleRadius(
                Expression.switchCase(
                    Expression.eq(Expression.get("selected"), Expression.literal(1)),
                    Expression.literal(9.5f),
                    Expression.literal(6.0f)
                )
            ),
            PropertyFactory.circleColor(Expression.get("color")),
            PropertyFactory.circleOpacity(
                Expression.switchCase(
                    Expression.eq(Expression.get("closed"), Expression.literal(1)),
                    Expression.literal(0.42f),
                    Expression.literal(0.95f)
                )
            ),
            PropertyFactory.circleStrokeWidth(1.8f),
            PropertyFactory.circleStrokeColor("#FFFFFF")
        ).withFilter(Expression.not(Expression.has("point_count")))
        style.addLayer(circleLayer)
    }
}

private fun ensurePickedPointLayer(style: Style, pickedPoint: Pair<Double, Double>?) {
    val fc = if (pickedPoint != null) {
        FeatureCollection.fromFeature(
            Feature.fromGeometry(Point.fromLngLat(pickedPoint.second, pickedPoint.first))
        )
    } else {
        FeatureCollection.fromFeatures(emptyList())
    }

    val existing = style.getSourceAs<GeoJsonSource>(PICKED_SOURCE_ID)
    if (existing != null) {
        existing.setGeoJson(fc)
    } else {
        style.addSource(GeoJsonSource(PICKED_SOURCE_ID, fc))
    }

    if (style.getLayer(PICKED_HALO_LAYER_ID) == null) {
        style.addLayer(
            CircleLayer(PICKED_HALO_LAYER_ID, PICKED_SOURCE_ID).withProperties(
                PropertyFactory.circleRadius(14f),
                PropertyFactory.circleColor("#0EA5E9"),
                PropertyFactory.circleOpacity(0.28f)
            )
        )
    }

    if (style.getLayer(PICKED_DOT_LAYER_ID) == null) {
        style.addLayer(
            CircleLayer(PICKED_DOT_LAYER_ID, PICKED_SOURCE_ID).withProperties(
                PropertyFactory.circleRadius(6.5f),
                PropertyFactory.circleColor("#0EA5E9"),
                PropertyFactory.circleStrokeWidth(2.5f),
                PropertyFactory.circleStrokeColor("#FFFFFF")
            )
        )
    }
}

private fun styleBuilderFor(basemapType: BasemapType): Style.Builder = when (basemapType) {
    BasemapType.LIBERTY -> Style.Builder().fromUri(BasemapStyles.LIBERTY_URL)
    BasemapType.PASTEL -> Style.Builder().fromUri(BasemapStyles.PASTEL_URL)
    BasemapType.GSI -> Style.Builder().fromJson(BasemapStyles.GSI_JSON)
    BasemapType.SATELLITE -> Style.Builder().fromJson(BasemapStyles.SATELLITE_JSON)
}

@Composable
fun MapViewContainer(
    modifier: Modifier = Modifier,
    controller: MapController,
    spots: List<Spot>,
    categories: List<CategoryConfig>,
    selectedSpotId: String?,
    pickedPoint: Pair<Double, Double>?,
    checkedIds: Set<String>,
    selectedWeekday: String?,
    basemapType: BasemapType,
    initialLat: Double,
    initialLng: Double,
    initialZoom: Double,
    onSelectSpot: (Spot?) -> Unit,
    onMapBlankClick: (Double, Double) -> Unit,
    onBoundsChanged: (MapViewportBounds) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val mapView = remember { MapView(context).apply { onCreate(null) } }

    val latestSpotsState = remember { arrayOf<List<Spot>>(spots) }
    latestSpotsState[0] = spots

    DisposableEffect(lifecycleOwner, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                Lifecycle.Event.ON_DESTROY -> mapView.onDestroy()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            controller.map = null
            mapView.onDestroy()
        }
    }

    // Update basemap when changed
    LaunchedEffect(basemapType) {
        val map = controller.map ?: return@LaunchedEffect
        val fc = buildFeatureCollection(spots, categories, selectedSpotId, checkedIds, selectedWeekday)
        map.setStyle(styleBuilderFor(basemapType)) { style ->
            ensureSpotLayers(style, fc)
            ensurePickedPointLayer(style, pickedPoint)
        }
    }

    // Update GeoJSON data when filters / selection / checkins / weekday / picked point change
    LaunchedEffect(spots, categories, selectedSpotId, pickedPoint, checkedIds, selectedWeekday) {
        val map = controller.map ?: return@LaunchedEffect
        map.getStyle { style ->
            val fc = buildFeatureCollection(spots, categories, selectedSpotId, checkedIds, selectedWeekday)
            ensureSpotLayers(style, fc)
            ensurePickedPointLayer(style, pickedPoint)
        }
    }

    AndroidView(
        modifier = modifier,
        factory = {
            mapView.getMapAsync { map ->
                controller.map = map
                map.uiSettings.isCompassEnabled = false
                map.uiSettings.isLogoEnabled = false

                map.cameraPosition = CameraPosition.Builder()
                    .target(LatLng(initialLat, initialLng))
                    .zoom(initialZoom)
                    .build()

                val fc = buildFeatureCollection(
                    latestSpotsState[0],
                    categories,
                    selectedSpotId,
                    checkedIds,
                    selectedWeekday
                )

                map.setStyle(styleBuilderFor(basemapType)) { style ->
                    ensureSpotLayers(style, fc)
                    ensurePickedPointLayer(style, pickedPoint)
                    val region = map.projection.visibleRegion.latLngBounds
                    onBoundsChanged(
                        MapViewportBounds(
                            north = region.latitudeNorth,
                            south = region.latitudeSouth,
                            east = region.longitudeEast,
                            west = region.longitudeWest
                        )
                    )
                }

                map.addOnCameraIdleListener {
                    val region = map.projection.visibleRegion.latLngBounds
                    onBoundsChanged(
                        MapViewportBounds(
                            north = region.latitudeNorth,
                            south = region.latitudeSouth,
                            east = region.longitudeEast,
                            west = region.longitudeWest
                        )
                    )
                }

                map.addOnMapClickListener { latLng ->
                    val screenPt = map.projection.toScreenLocation(latLng)
                    val clusterHit = map.queryRenderedFeatures(screenPt, CLUSTER_LAYER_ID)
                    if (clusterHit.isNotEmpty()) {
                        val nextZoom = (map.cameraPosition.zoom + 1.8).coerceAtMost(17.0)
                        controller.animateTo(latLng.latitude, latLng.longitude, nextZoom)
                        return@addOnMapClickListener true
                    }
                    val hit = map.queryRenderedFeatures(screenPt, CIRCLE_LAYER_ID)
                    if (hit.isNotEmpty()) {
                        val id = hit.first().getStringProperty("id")
                        val found = latestSpotsState[0].find { it.id == id }
                        onSelectSpot(found)
                        true
                    } else {
                        onSelectSpot(null)
                        onMapBlankClick(latLng.latitude, latLng.longitude)
                        true
                    }
                }
            }
            mapView
        }
    )
}
