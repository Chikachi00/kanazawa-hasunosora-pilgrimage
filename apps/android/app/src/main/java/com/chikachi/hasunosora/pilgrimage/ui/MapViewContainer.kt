package com.chikachi.hasunosora.pilgrimage.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableLongStateOf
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
import org.maplibre.android.style.layers.FillExtrusionLayer
import org.maplibre.android.style.layers.Property
import org.maplibre.android.style.layers.PropertyFactory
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
    val cameraTick = mutableLongStateOf(0L)
    val bearing = mutableDoubleStateOf(0.0)

    fun animateTo(lat: Double, lng: Double, zoom: Double) {
        val pos = CameraPosition.Builder()
            .target(LatLng(lat, lng))
            .zoom(zoom)
            .build()
        map?.animateCamera(CameraUpdateFactory.newCameraPosition(pos), 380)
    }

    fun zoomBy(delta: Double) {
        val m = map ?: return
        val current = m.cameraPosition.zoom
        m.animateCamera(CameraUpdateFactory.zoomTo((current + delta).coerceIn(4.5, 18.5)), 220)
    }

    fun resetNorth() {
        val m = map ?: return
        val pos = CameraPosition.Builder(m.cameraPosition)
            .bearing(0.0)
            .tilt(0.0)
            .build()
        m.animateCamera(CameraUpdateFactory.newCameraPosition(pos), 320)
    }

    fun project(lat: Double, lng: Double): Pair<Float, Float>? {
        val pt = map?.projection?.toScreenLocation(LatLng(lat, lng)) ?: return null
        return pt.x to pt.y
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
private const val USER_LOC_SOURCE_ID = "hasunosora-user-loc-source"
private const val USER_LOC_HALO_LAYER_ID = "hasunosora-user-loc-halo"
private const val USER_LOC_DOT_LAYER_ID = "hasunosora-user-loc-dot"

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
    // Hide 3D building extrusions to keep a crisp flat 2D map like Anitabi
    style.layers.forEach { layer ->
        if (layer is FillExtrusionLayer) {
            layer.setProperties(PropertyFactory.visibility(Property.NONE))
        }
    }

    val existingSource = style.getSourceAs<GeoJsonSource>(SOURCE_ID)
    if (existingSource != null) {
        existingSource.setGeoJson(featureCollection)
    } else {
        style.addSource(GeoJsonSource(SOURCE_ID, featureCollection))
    }

    if (style.getLayer(HALO_LAYER_ID) == null) {
        val haloLayer = CircleLayer(HALO_LAYER_ID, SOURCE_ID).withProperties(
            PropertyFactory.circleRadius(
                Expression.switchCase(
                    Expression.eq(Expression.get("selected"), Expression.literal(1)),
                    Expression.literal(12f),
                    Expression.literal(0f)
                )
            ),
            PropertyFactory.circleColor(Expression.get("color")),
            PropertyFactory.circleOpacity(0.24f)
        )
        style.addLayer(haloLayer)
    }

    if (style.getLayer(CIRCLE_LAYER_ID) == null) {
        val circleLayer = CircleLayer(CIRCLE_LAYER_ID, SOURCE_ID).withProperties(
            PropertyFactory.circleRadius(
                Expression.switchCase(
                    Expression.eq(Expression.get("selected"), Expression.literal(1)),
                    Expression.literal(7.5f),
                    Expression.literal(4.4f)
                )
            ),
            PropertyFactory.circleColor(Expression.get("color")),
            PropertyFactory.circleOpacity(
                Expression.switchCase(
                    Expression.eq(Expression.get("closed"), Expression.literal(1)),
                    Expression.literal(0.38f),
                    Expression.literal(0.94f)
                )
            ),
            PropertyFactory.circleStrokeWidth(1.3f),
            PropertyFactory.circleStrokeColor("#FFFFFF")
        )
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

private fun ensureUserLocationLayer(style: Style, userLocation: Pair<Double, Double>?) {
    val fc = if (userLocation != null) {
        FeatureCollection.fromFeature(
            Feature.fromGeometry(Point.fromLngLat(userLocation.second, userLocation.first))
        )
    } else {
        FeatureCollection.fromFeatures(emptyList())
    }

    val existing = style.getSourceAs<GeoJsonSource>(USER_LOC_SOURCE_ID)
    if (existing != null) {
        existing.setGeoJson(fc)
    } else {
        style.addSource(GeoJsonSource(USER_LOC_SOURCE_ID, fc))
    }

    if (style.getLayer(USER_LOC_HALO_LAYER_ID) == null) {
        style.addLayer(
            CircleLayer(USER_LOC_HALO_LAYER_ID, USER_LOC_SOURCE_ID).withProperties(
                PropertyFactory.circleRadius(16f),
                PropertyFactory.circleColor("#0284C7"),
                PropertyFactory.circleOpacity(0.22f)
            )
        )
    }

    if (style.getLayer(USER_LOC_DOT_LAYER_ID) == null) {
        style.addLayer(
            CircleLayer(USER_LOC_DOT_LAYER_ID, USER_LOC_SOURCE_ID).withProperties(
                PropertyFactory.circleRadius(6.5f),
                PropertyFactory.circleColor("#0284C7"),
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
    userLocation: Pair<Double, Double>? = null,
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
        var destroyed = false
        val safeDestroy = {
            if (!destroyed) {
                destroyed = true
                controller.map = null
                mapView.onDestroy()
            }
        }
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                Lifecycle.Event.ON_DESTROY -> safeDestroy()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            safeDestroy()
        }
    }

    // Update basemap when changed
    LaunchedEffect(basemapType) {
        val map = controller.map ?: return@LaunchedEffect
        val fc = buildFeatureCollection(spots, categories, selectedSpotId, checkedIds, selectedWeekday)
        map.setStyle(styleBuilderFor(basemapType)) { style ->
            ensureSpotLayers(style, fc)
            ensurePickedPointLayer(style, pickedPoint)
            ensureUserLocationLayer(style, userLocation)
        }
    }

    // Update GeoJSON data when filters / selection / checkins / weekday / picked point / user location change
    LaunchedEffect(spots, categories, selectedSpotId, pickedPoint, userLocation, checkedIds, selectedWeekday) {
        val map = controller.map ?: return@LaunchedEffect
        map.getStyle { style ->
            val fc = buildFeatureCollection(spots, categories, selectedSpotId, checkedIds, selectedWeekday)
            ensureSpotLayers(style, fc)
            ensurePickedPointLayer(style, pickedPoint)
            ensureUserLocationLayer(style, userLocation)
        }
    }

    AndroidView(
        modifier = modifier,
        factory = {
            mapView.getMapAsync { map ->
                controller.map = map
                map.uiSettings.isCompassEnabled = false
                map.uiSettings.isLogoEnabled = false
                map.uiSettings.isTiltGesturesEnabled = false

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
                    ensureUserLocationLayer(style, userLocation)
                    val region = map.projection.visibleRegion.latLngBounds
                    onBoundsChanged(
                        MapViewportBounds(
                            north = region.latitudeNorth,
                            south = region.latitudeSouth,
                            east = region.longitudeEast,
                            west = region.longitudeWest
                        )
                    )
                    controller.cameraTick.longValue++
                }

                map.addOnCameraMoveListener {
                    controller.bearing.doubleValue = map.cameraPosition.bearing
                    controller.cameraTick.longValue++
                }

                map.addOnCameraIdleListener {
                    controller.bearing.doubleValue = map.cameraPosition.bearing
                    val region = map.projection.visibleRegion.latLngBounds
                    onBoundsChanged(
                        MapViewportBounds(
                            north = region.latitudeNorth,
                            south = region.latitudeSouth,
                            east = region.longitudeEast,
                            west = region.longitudeWest
                        )
                    )
                    controller.cameraTick.longValue++
                }

                map.addOnMapClickListener { latLng ->
                    val screenPt = map.projection.toScreenLocation(latLng)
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
