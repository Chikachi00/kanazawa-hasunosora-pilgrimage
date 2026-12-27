package com.chikachi.hasunosora.pilgrimage.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsTransit
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chikachi.hasunosora.pilgrimage.R
import com.chikachi.hasunosora.pilgrimage.model.CategoryConfig
import com.chikachi.hasunosora.pilgrimage.model.Spot
import com.chikachi.hasunosora.pilgrimage.util.RoutePlanner
import kotlin.math.roundToInt

// Zero-consumption GPU press feedback (emil-design-eng: 0.965f scale, 115ms ease-out)
internal fun Modifier.pressScale(pressedScale: Float = 0.965f): Modifier = composed {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = tween(durationMillis = 115, easing = FastOutSlowInEasing),
        label = "pressScale"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .pointerInput(Unit) {
            awaitEachGesture {
                awaitFirstDown(requireUnconsumed = false)
                pressed = true
                waitForUpOrCancellation()
                pressed = false
            }
        }
}

// 3-3-3 unit order: CB (花帆/梢/吟子) -> mcp (瑠璃乃/慈/姬芽) -> dc (沙耶香/缀理/小铃)
internal fun categoryAvatarRes(id: String): Int = when (id) {
    "activity" -> R.drawable.avatar_kaho
    "prep" -> R.drawable.avatar_kozue
    "card" -> R.drawable.avatar_ginko
    "art" -> R.drawable.avatar_rurino
    "video" -> R.drawable.avatar_megumi
    "wxm" -> R.drawable.avatar_hime
    "seiyuu" -> R.drawable.avatar_sayaka
    "collab" -> R.drawable.avatar_tsuzuri
    else -> R.drawable.avatar_kosuzu
}

internal fun haversineMeters(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double =
    RoutePlanner.distanceMeters(lat1, lng1, lat2, lng2)

internal fun formatDistanceLabel(meters: Double): String =
    if (meters < 1000.0) "${meters.toInt()}m" else String.format("%.1fkm", meters / 1000.0)

internal fun openGoogleMapsCoords(context: Context, lat: Double, lng: Double) {
    val geoUri = Uri.parse("geo:$lat,$lng?q=$lat,$lng")
    val mapIntent = Intent(Intent.ACTION_VIEW, geoUri).apply {
        setPackage("com.google.android.apps.maps")
    }
    if (mapIntent.resolveActivity(context.packageManager) != null) {
        context.startActivity(mapIntent)
    } else {
        val webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=$lat,$lng")
        context.startActivity(Intent(Intent.ACTION_VIEW, webUri))
    }
}

internal enum class BottomTab(val label: String, val icon: ImageVector) {
    MAP("地图", Icons.Default.Map),
    TRANSIT("交通", Icons.Default.DirectionsTransit),
    FAVORITES("收藏", Icons.Default.FavoriteBorder),
    PROFILE("我的", Icons.Default.Person)
}

internal fun parseHexColor(hex: String, fallback: Color = Color(0xFFE11D48)): Color =
    try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (_: Exception) {
        fallback
    }

internal fun openGoogleMaps(context: Context, spot: Spot, ignoreLegacyQuery: Boolean = false) {
    val primaryName = spot.nameJa.ifBlank { spot.nameZh }.trim()
    val query = if (ignoreLegacyQuery) {
        primaryName
    } else {
        spot.googleQuery?.takeIf { it.isNotBlank() } ?: primaryName
    }
    val geoUri = if (query.isBlank()) {
        Uri.parse("geo:${spot.lat},${spot.lng}?q=${spot.lat},${spot.lng}")
    } else {
        Uri.parse("geo:${spot.lat},${spot.lng}?q=${Uri.encode(query)}")
    }
    val mapIntent = Intent(Intent.ACTION_VIEW, geoUri).apply {
        setPackage("com.google.android.apps.maps")
    }
    if (mapIntent.resolveActivity(context.packageManager) != null) {
        context.startActivity(mapIntent)
    } else {
        val webUri = if (query.isBlank()) {
            Uri.parse("https://www.google.com/maps/search/?api=1&query=${spot.lat},${spot.lng}")
        } else {
            val safeQuery = query.replace("/", " ").replace(Regex("\\s+"), " ").trim()
            Uri.parse("https://www.google.com/maps/search/${Uri.encode(safeQuery)}/@${spot.lat},${spot.lng},17z")
        }
        context.startActivity(Intent(Intent.ACTION_VIEW, webUri))
    }
}

internal fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("spot_name", text))
    Toast.makeText(context, "已复制：$text", Toast.LENGTH_SHORT).show()
}

@Composable
internal fun MapThumbnailOverlay(
    mapController: MapController,
    visibleSpots: List<Spot>,
    categoryMap: Map<String, CategoryConfig>,
    selectedSpotId: String?,
    onSelectSpot: (Spot) -> Unit
) {
    val density = LocalDensity.current
    val cardW = 58.dp
    val cardH = 40.dp
    val halfWPx = remember(density) { with(density) { (cardW / 2).toPx() } }
    val cardHPx = remember(density) { with(density) { cardH.toPx() } }
    val gapPx = remember(density) { with(density) { 8.dp.toPx() } }

    val mapThumbs = remember(visibleSpots) {
        visibleSpots.filter { !it.image.isNullOrBlank() }.take(14)
    }

    // Only this isolated composable reads cameraTick -> ZERO recomposition of PilgrimageScreen!
    val tick = mapController.cameraTick.longValue

    Box(modifier = Modifier.fillMaxSize()) {
        mapThumbs.forEach { spot ->
            val screenPos = remember(tick, spot.id, spot.lat, spot.lng) {
                mapController.project(spot.lat, spot.lng)
            }
            if (screenPos != null) {
                val cat = categoryMap[spot.sourceTag]
                val isSelected = selectedSpotId == spot.id
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.White,
                    shadowElevation = if (isSelected) 6.dp else 3.dp,
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = (screenPos.first - halfWPx).roundToInt(),
                                y = (screenPos.second - cardHPx - gapPx).roundToInt()
                            )
                        }
                        .size(width = cardW, height = cardH)
                        .clip(RoundedCornerShape(8.dp))
                        .border(
                            width = if (isSelected) 2.dp else 1.5.dp,
                            color = if (isSelected) Color(0xFFE11D48) else Color.White,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable { onSelectSpot(spot) }
                ) {
                    RemoteThumbnailImage(
                        url = spot.image,
                        placeholderColor = parseHexColor(cat?.placeholderColor ?: "#8C706B"),
                        maxDim = 360,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun RemoteSpotImageCard(
    url: String,
    badgeText: String?,
    placeholderColor: Color,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
    ) {
        RemoteThumbnailImage(
            url = url,
            placeholderColor = placeholderColor,
            maxDim = 1400,
            modifier = Modifier.fillMaxSize()
        )
        if (badgeText != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color.Black.copy(alpha = 0.58f))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = badgeText,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}
