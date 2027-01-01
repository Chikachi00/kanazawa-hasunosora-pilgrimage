package com.chikachi.hasunosora.pilgrimage.ui

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.DirectionsTransit
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import kotlin.math.roundToInt
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.chikachi.hasunosora.pilgrimage.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

private enum class TransitPassFilter {
    ALL,
    JR_HOKURIKU,
    KANAZAWA_1DAY
}

private fun openGoogleMapsTransit(
    context: Context,
    origin: String,
    destination: String
) {
    val url = "https://www.google.com/maps/dir/?api=1" +
        "&origin=${Uri.encode(origin)}" +
        "&destination=${Uri.encode(destination)}" +
        "&travelmode=transit"
    val mapIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
        setPackage("com.google.android.apps.maps")
    }
    if (mapIntent.resolveActivity(context.packageManager) != null) {
        context.startActivity(mapIntent)
    } else {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }
}

private fun openExternalUrl(context: Context, url: String) {
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }
}

internal suspend fun saveCoverageDrawableToGallery(context: Context): Boolean = withContext(Dispatchers.IO) {
    runCatching {
        val bmp = BitmapFactory.decodeResource(context.resources, R.drawable.hokuriku_pass_coverage_map)
            ?: return@runCatching false
        try {
            val fileName = "Hasutabi_Hokuriku_Pass_Map_${System.currentTimeMillis()}.jpg"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                    put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/Hasutabi")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: return@runCatching false
                try {
                    resolver.openOutputStream(uri)?.use { out ->
                        if (!bmp.compress(Bitmap.CompressFormat.JPEG, 96, out)) {
                            error("Compress failed")
                        }
                    } ?: error("Cannot open output stream")
                    values.clear()
                    values.put(MediaStore.Images.Media.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                } catch (e: Exception) {
                    runCatching { resolver.delete(uri, null, null) }
                    throw e
                }
            } else {
                @Suppress("DEPRECATION")
                val dir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "Hasutabi")
                if (!dir.exists()) dir.mkdirs()
                val file = File(dir, fileName)
                FileOutputStream(file).use { out ->
                    bmp.compress(Bitmap.CompressFormat.JPEG, 96, out)
                }
            }
            true
        } finally {
            bmp.recycle()
        }
    }.getOrDefault(false)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransitTabScreen(
    userLocation: Pair<Double, Double>?,
    onOpenCoverageMap: () -> Unit,
    langCode: String = "zh",
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val ts = remember(langCode) { resolveTransitStrings(langCode) }

    var selectedPass by remember { mutableStateOf(TransitPassFilter.ALL) }
    var lastActivePass by remember { mutableStateOf(TransitPassFilter.JR_HOKURIKU) }
    var onlyCovered by remember { mutableStateOf(false) }
    var activeSegment by remember { mutableIntStateOf(0) } // 0=rail, 1=kanazawa bus, 2=kaga/noto
    var showDestSheet by remember { mutableStateOf(false) }
    var selectedDestIdx by remember { mutableIntStateOf(0) }

    val segmentLabels = ts.segments

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFFDF6F3), Color(0xFFF7F4EF), Color(0xFFF7F4EF))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Top Editorial Header + Quick Action Pills (覆盖图 + 去哪怎么坐)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 10.dp, bottom = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = ts.pageTitle,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF1C1917),
                        letterSpacing = (-0.4).sp,
                        maxLines = 1
                    )
                    Text(
                        text = ts.pageSubtitle,
                        fontSize = 11.5.sp,
                        color = Color(0xFF78716C),
                        maxLines = 1,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = onOpenCoverageMap,
                        shape = RoundedCornerShape(999.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, Color(0xFFEAE4DC)),
                        shadowElevation = 1.dp,
                        modifier = Modifier.pressScale(0.96f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Map,
                                contentDescription = null,
                                tint = Color(0xFFE11D48),
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = ts.coverageMapBtn,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1C1917),
                                maxLines = 1
                            )
                        }
                    }

                    Surface(
                        onClick = { showDestSheet = true },
                        shape = RoundedCornerShape(999.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, Color(0xFFEAE4DC)),
                        shadowElevation = 1.dp,
                        modifier = Modifier.pressScale(0.96f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Explore,
                                contentDescription = null,
                                tint = Color(0xFFE11D48),
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = ts.quickDestBtn,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1C1917),
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Horizontal Scrollable Pass Filter Chips (Soft Sakura Selected State)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TransitPassFilter.entries.forEach { pass ->
                    val selected = selectedPass == pass
                    val chipBg by animateColorAsState(
                        targetValue = if (selected) Color(0xFFFFF1F2) else Color.White,
                        animationSpec = tween(200),
                        label = "passChipBg_${pass.name}"
                    )
                    val chipBorder by animateColorAsState(
                        targetValue = if (selected) Color(0xFFF4A5B2) else Color(0xFFEAE4DC),
                        animationSpec = tween(200),
                        label = "passChipBorder_${pass.name}"
                    )
                    val chipText by animateColorAsState(
                        targetValue = if (selected) Color(0xFF9F1239) else Color(0xFF78716C),
                        animationSpec = tween(200),
                        label = "passChipText_${pass.name}"
                    )
                    Surface(
                        onClick = {
                            if (selectedPass != pass) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            selectedPass = pass
                            if (pass == TransitPassFilter.ALL) {
                                onlyCovered = false
                            } else {
                                lastActivePass = pass
                            }
                        },
                        shape = RoundedCornerShape(999.dp),
                        color = chipBg,
                        border = BorderStroke(
                            width = if (selected) 1.2.dp else 1.dp,
                            color = chipBorder
                        ),
                        shadowElevation = if (selected) 2.dp else 0.dp,
                        modifier = Modifier.pressScale(0.96f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (pass != TransitPassFilter.ALL) {
                                Icon(
                                    imageVector = Icons.Default.ConfirmationNumber,
                                    contentDescription = null,
                                    tint = chipText,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                            Text(
                                text = when (pass) {
                                    TransitPassFilter.ALL -> ts.passAll
                                    TransitPassFilter.JR_HOKURIKU -> ts.passJr
                                    TransitPassFilter.KANAZAWA_1DAY -> ts.passBus1d
                                },
                                fontSize = 11.5.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = chipText
                            )
                        }
                    }
                }
            }

            // 3-Segment GPU Sliding Capsule (城际铁路 · 金泽巴士 · 加贺・能登)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFFECE5DC),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 10.dp)
                    .height(40.dp)
            ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(3.dp)
                ) {
                    val slotWidth = maxWidth / segmentLabels.size
                    val sliderOffsetDp by animateDpAsState(
                        targetValue = slotWidth * activeSegment,
                        animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
                        label = "transitSegOffset"
                    )
                    Surface(
                        shape = RoundedCornerShape(11.dp),
                        color = Color.White,
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .width(slotWidth)
                            .fillMaxHeight()
                            .graphicsLayer {
                                translationX = with(density) { sliderOffsetDp.toPx() }
                            }
                    ) {}

                    Row(modifier = Modifier.fillMaxSize()) {
                        segmentLabels.forEachIndexed { idx, label ->
                            val active = activeSegment == idx
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(11.dp))
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) {
                                        if (activeSegment != idx) {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            activeSegment = idx
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) Color(0xFF1C1917) else Color(0xFF78716C)
                                )
                            }
                        }
                    }
                }
            }

            // Main Scrollable Route Feed with Directional Slide Transition on Segment Switch
            AnimatedContent(
                targetState = activeSegment,
                transitionSpec = {
                    val dir = if (targetState >= initialState) 1 else -1
                    (slideInHorizontally(tween(220, easing = FastOutSlowInEasing)) { dir * (it / 8) } + fadeIn(tween(200))) togetherWith
                        (slideOutHorizontally(tween(170, easing = FastOutSlowInEasing)) { -dir * (it / 8) } + fadeOut(tween(150)))
                },
                label = "transitSegmentTransition",
                modifier = Modifier.fillMaxSize()
            ) { segIdx ->
                val segRoutes = when (segIdx) {
                    0 -> ts.railRoutes
                    1 -> ts.kanazawaBusRoutes
                    else -> ts.kagaNotoRoutes
                }
                val hasVisibleRoute = remember(segRoutes, selectedPass, onlyCovered) {
                    if (selectedPass == TransitPassFilter.ALL || !onlyCovered) {
                        segRoutes.isNotEmpty()
                    } else {
                        segRoutes.any { item ->
                            val cov = if (selectedPass == TransitPassFilter.JR_HOKURIKU) item.jrCoverage else item.bus1dCoverage
                            cov != TransitCoverage.PAID
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 112.dp)
                ) {
                    SmoothCollapsibleBox(
                        visible = selectedPass != TransitPassFilter.ALL,
                        bottomGapDp = 12.dp
                    ) {
                        PassOverviewCard(
                            pass = lastActivePass,
                            onlyCovered = onlyCovered,
                            ts = ts,
                            onToggleOnlyCovered = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onlyCovered = it
                            }
                        )
                    }

                    SmoothCollapsibleBox(
                        visible = !hasVisibleRoute,
                        bottomGapDp = 12.dp
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFFFFFBF7),
                            border = BorderStroke(1.dp, Color(0xFFF1E3D5)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = ts.emptyCoveredTitle,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1C1917)
                                )
                                Text(
                                    text = ts.emptyCoveredDesc,
                                    fontSize = 11.5.sp,
                                    color = Color(0xFF78716C),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    segRoutes.forEach { route ->
                        val isRouteVisible = selectedPass == TransitPassFilter.ALL || !onlyCovered || run {
                            val cov = if (selectedPass == TransitPassFilter.JR_HOKURIKU) route.jrCoverage else route.bus1dCoverage
                            cov != TransitCoverage.PAID
                        }
                        SmoothCollapsibleBox(
                            visible = isRouteVisible,
                            bottomGapDp = 12.dp
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if (!route.sectionTitle.isNullOrBlank()) {
                                    Text(
                                        text = route.sectionTitle,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF8C7A6B),
                                        modifier = Modifier.padding(start = 2.dp)
                                    )
                                }
                                TransitRouteCard(
                                    route = route,
                                    selectedPass = selectedPass,
                                    ts = ts,
                                    onOpenLiveTransit = {
                                        val origin = if (route.preferUserOrigin && userLocation != null) {
                                            "${userLocation.first},${userLocation.second}"
                                        } else {
                                            route.defaultOrigin
                                        }
                                        openGoogleMapsTransit(context, origin, route.destination)
                                    },
                                    onOpenOfficialTimetable = {
                                        openExternalUrl(context, route.officialUrl)
                                    }
                                )
                            }
                        }
                    }

                    if (segIdx == 1) {
                        SmoothCollapsibleBox(
                            visible = selectedPass == TransitPassFilter.ALL,
                            bottomGapDp = 12.dp
                        ) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xFFFFFBF7),
                                border = BorderStroke(1.dp, Color(0xFFF1E3D5)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Info,
                                        contentDescription = null,
                                        tint = Color(0xFFC2410C),
                                        modifier = Modifier
                                            .padding(top = 2.dp)
                                            .size(15.dp)
                                    )
                                    Text(
                                        text = ts.kanazawaBusTip,
                                        fontSize = 11.5.sp,
                                        color = Color(0xFF57534E),
                                        lineHeight = 18.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Kanazawa Quick Destination Recommendation Sheet
        if (showDestSheet) {
            val destSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = { showDestSheet = false },
                sheetState = destSheetState,
                containerColor = Color(0xFFF7F4EF),
                shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
            ) {
                val activeDest = ts.quickDests[selectedDestIdx.coerceIn(0, ts.quickDests.lastIndex)]
                val useJr = selectedPass == TransitPassFilter.JR_HOKURIKU

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = ts.destSheetTitle,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF1C1917)
                        )
                        Text(
                            text = when (selectedPass) {
                                TransitPassFilter.JR_HOKURIKU -> ts.destSheetSubJr
                                TransitPassFilter.KANAZAWA_1DAY -> ts.destSheetSubBus1d
                                TransitPassFilter.ALL -> ts.destSheetSubAll
                            },
                            fontSize = 11.5.sp,
                            color = Color(0xFF78716C)
                        )
                    }

                    // 2-column destination grid
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ts.quickDests.chunked(2).forEachIndexed { rowIdx, pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                pair.forEachIndexed { colIdx, dest ->
                                    val idx = rowIdx * 2 + colIdx
                                    val selected = idx == selectedDestIdx
                                    Surface(
                                        onClick = { selectedDestIdx = idx },
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (selected) Color(0xFFFFF1F2) else Color.White,
                                        border = BorderStroke(
                                            width = if (selected) 1.3.dp else 1.dp,
                                            color = if (selected) Color(0xFFF4A5B2) else Color(0xFFEAE4DC)
                                        ),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 9.dp),
                                            verticalArrangement = Arrangement.spacedBy(1.dp)
                                        ) {
                                            Text(
                                                text = dest.name,
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (selected) Color(0xFF9F1239) else Color(0xFF1C1917),
                                                maxLines = 1
                                            )
                                            Text(
                                                text = dest.stopHint,
                                                fontSize = 10.5.sp,
                                                color = Color(0xFF78716C),
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Recommendation result card
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, Color(0xFFEAE4DC)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = ts.destRecTitle,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF1C1917)
                                )
                                val badgeBg = if (activeDest.jrFree) Color(0xFFECFDF5) else Color(0xFFF5F2EC)
                                val badgeFg = if (activeDest.jrFree) Color(0xFF047857) else Color(0xFF78716C)
                                val badgeText = if (useJr) {
                                    if (activeDest.jrFree) ts.destBadgeJrFree else ts.destBadgeJrPaid
                                } else {
                                    if (activeDest.jrFree) ts.destBadgeNormalJr else ts.destBadgeNormalHokutetsu
                                }
                                Surface(shape = RoundedCornerShape(999.dp), color = badgeBg) {
                                    Text(
                                        text = badgeText,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = badgeFg,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            Text(
                                text = if (useJr) activeDest.jrRec else activeDest.normalRec,
                                fontSize = 12.sp,
                                color = Color(0xFF57534E),
                                lineHeight = 18.5.sp
                            )

                            Surface(
                                onClick = {
                                    showDestSheet = false
                                    val origin = if (userLocation != null) {
                                        "${userLocation.first},${userLocation.second}"
                                    } else {
                                        "Kanazawa Station, Ishikawa, Japan"
                                    }
                                    openGoogleMapsTransit(context, origin, activeDest.mapDestination)
                                },
                                shape = RoundedCornerShape(11.dp),
                                color = Color(0xFFFCF8F2),
                                border = BorderStroke(1.dp, Color(0xFFEAE4DC)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Navigation,
                                        contentDescription = null,
                                        tint = Color(0xFF1C1917),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = ts.openGoogleNextBusBtn,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1C1917)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Zero-recomposition 120Hz collapsible container:
 * Keeps content composed (no first-frame cold composition or last-frame disposal hitch)
 * and reads animated progress strictly in layout + GPU layer phases.
 */
@Composable
private fun SmoothCollapsibleBox(
    visible: Boolean,
    bottomGapDp: androidx.compose.ui.unit.Dp = 0.dp,
    content: @Composable () -> Unit
) {
    val progress by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
        label = "smoothCollapseProgress"
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clipToBounds()
            .layout { measurable, constraints ->
                val p = progress
                val placeable = measurable.measure(constraints)
                val height = (placeable.height * p).roundToInt().coerceAtLeast(0)
                layout(placeable.width, height) {
                    if (height > 0) {
                        placeable.placeWithLayer(0, height - placeable.height) {
                            alpha = p
                        }
                    }
                }
            }
    ) {
        Box(modifier = Modifier.padding(bottom = bottomGapDp)) {
            content()
        }
    }
}

@Composable
private fun PassOverviewCard(
    pass: TransitPassFilter,
    onlyCovered: Boolean,
    ts: TransitUiStrings,
    onToggleOnlyCovered: (Boolean) -> Unit
) {
    val isJr = pass == TransitPassFilter.JR_HOKURIKU
    val title = if (isJr) ts.jrOverviewTitle else ts.bus1dOverviewTitle
    val price = if (isJr) "¥7,000" else "¥800"
    val rules = if (isJr) {
        listOf(
            Color(0xFF047857) to ts.jrRules[0],
            Color(0xFFB45309) to ts.jrRules[1],
            Color(0xFFA8A29E) to ts.jrRules[2]
        )
    } else {
        listOf(
            Color(0xFF047857) to ts.bus1dRules[0],
            Color(0xFF047857) to ts.bus1dRules[1],
            Color(0xFFA8A29E) to ts.bus1dRules[2]
        )
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFE5DCD0)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 15.dp, vertical = 13.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.ConfirmationNumber,
                        contentDescription = null,
                        tint = Color(0xFF1C1917),
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = title,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF1C1917)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xFFFDF3E7),
                    border = BorderStroke(1.dp, Color(0xFFF3DEC5))
                ) {
                    Text(
                        text = price,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF9A3412),
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 2.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                rules.forEach { (dotColor, text) ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 6.dp)
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(dotColor)
                        )
                        Text(
                            text = text,
                            fontSize = 11.5.sp,
                            color = Color(0xFF57534E),
                            lineHeight = 17.sp
                        )
                    }
                }
            }

            HorizontalDivider(thickness = 0.7.dp, color = Color(0xFFF1ECE5))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = ts.onlyCoveredLabel,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1C1917),
                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                )
                Switch(
                    checked = onlyCovered,
                    onCheckedChange = onToggleOnlyCovered,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = Color(0xFFD64560),
                        uncheckedThumbColor = Color.White,
                        uncheckedTrackColor = Color(0xFFD6D3D1),
                        uncheckedBorderColor = Color.Transparent
                    )
                )
            }
        }
    }
}

@Composable
private fun TransitRouteCard(
    route: TransitRouteItem,
    selectedPass: TransitPassFilter,
    ts: TransitUiStrings,
    onOpenLiveTransit: () -> Unit,
    onOpenOfficialTimetable: () -> Unit
) {
    val activeCoverage = when (selectedPass) {
        TransitPassFilter.ALL -> route.jrCoverage
        TransitPassFilter.JR_HOKURIKU -> route.jrCoverage
        TransitPassFilter.KANAZAWA_1DAY -> route.bus1dCoverage
    }
    val isCoveredForSelected = selectedPass == TransitPassFilter.ALL || activeCoverage != TransitCoverage.PAID
    val cardAlpha by animateFloatAsState(
        targetValue = if (isCoveredForSelected) 1f else 0.46f,
        animationSpec = tween(220),
        label = "transitCardAlpha"
    )
    val cardBorder by animateColorAsState(
        targetValue = if (selectedPass != TransitPassFilter.ALL && isCoveredForSelected) {
            Color(0xFFA7F3D0)
        } else {
            Color(0xFFEAE4DC)
        },
        animationSpec = tween(220),
        label = "transitCardBorder"
    )

    val pillBg by animateColorAsState(
        targetValue = when (activeCoverage) {
            TransitCoverage.FREE -> Color(0xFFECFDF5)
            TransitCoverage.WARN -> Color(0xFFFEF3C7)
            TransitCoverage.PAID -> Color(0xFFF5F2EC)
        },
        animationSpec = tween(220),
        label = "transitPillBg"
    )
    val pillFg by animateColorAsState(
        targetValue = when (activeCoverage) {
            TransitCoverage.FREE -> Color(0xFF047857)
            TransitCoverage.WARN -> Color(0xFFB45309)
            TransitCoverage.PAID -> Color(0xFF78716C)
        },
        animationSpec = tween(220),
        label = "transitPillFg"
    )
    val tileBg by animateColorAsState(
        targetValue = when (activeCoverage) {
            TransitCoverage.FREE -> Color(0xFFECFDF5)
            TransitCoverage.WARN -> Color(0xFFFEF3C7)
            TransitCoverage.PAID -> Color(0xFFF5F0E8)
        },
        animationSpec = tween(220),
        label = "transitTileBg"
    )
    val tileFg by animateColorAsState(
        targetValue = when (activeCoverage) {
            TransitCoverage.FREE -> Color(0xFF047857)
            TransitCoverage.WARN -> Color(0xFFB45309)
            TransitCoverage.PAID -> Color(0xFF44403C)
        },
        animationSpec = tween(220),
        label = "transitTileFg"
    )
    val badgeText = when (selectedPass) {
        TransitPassFilter.ALL -> route.tagAll
        TransitPassFilter.JR_HOKURIKU -> route.tagJr
        TransitPassFilter.KANAZAWA_1DAY -> route.tagBus1d
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        border = BorderStroke(1.dp, cardBorder),
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .alpha(cardAlpha)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 15.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header row with mode tile + title + coverage pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = tileBg,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (route.isRail) Icons.Default.DirectionsTransit else Icons.Default.DirectionsBus,
                                contentDescription = null,
                                tint = tileFg,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = route.title,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF1C1917),
                                lineHeight = 19.sp,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 6.dp)
                            )
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = pillBg
                            ) {
                                Text(
                                    text = badgeText,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = pillFg,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Text(
                            text = route.subtitle,
                            fontSize = 11.5.sp,
                            color = Color(0xFF78716C),
                            lineHeight = 16.sp
                        )
                    }
                }

                // Warm Washi 3-Column Spec Strip (耗时 / 频次 / 站台)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFFCF8F2),
                    border = BorderStroke(1.dp, Color(0xFFF1E7DA)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                    ) {
                        TransitSpecCell(
                            icon = Icons.Default.AccessTime,
                            label = ts.specDuration,
                            value = route.duration,
                            modifier = Modifier.weight(1f)
                        )
                        VerticalDivider(thickness = 1.dp, color = Color(0xFFF1E7DA))
                        TransitSpecCell(
                            icon = Icons.Default.Autorenew,
                            label = ts.specFrequency,
                            value = route.frequency,
                            modifier = Modifier.weight(1f)
                        )
                        VerticalDivider(thickness = 1.dp, color = Color(0xFFF1E7DA))
                        TransitSpecCell(
                            icon = Icons.Default.Place,
                            label = ts.specPlatform,
                            value = route.platform,
                            modifier = Modifier.weight(1.1f)
                        )
                    }
                }

                Text(
                    text = route.description,
                    fontSize = 12.sp,
                    color = Color(0xFF57534E),
                    lineHeight = 18.5.sp
                )

                if (!route.warning.isNullOrBlank()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(topEnd = 8.dp, bottomEnd = 8.dp))
                            .background(Color(0xFFFFFBF2))
                            .height(IntrinsicSize.Min)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(2.5.dp)
                                .fillMaxHeight()
                                .background(Color(0xFFD97706))
                        )
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = Color(0xFFD97706),
                                modifier = Modifier
                                    .padding(top = 1.5.dp)
                                    .size(13.dp)
                            )
                            Text(
                                text = route.warning,
                                fontSize = 11.sp,
                                color = Color(0xFF92400E),
                                lineHeight = 16.5.sp
                            )
                        }
                    }
                }
            }

            // Crisp Hairline Action Footer (Both labels high-contrast pure charcoal #1C1917)
            HorizontalDivider(thickness = 0.8.dp, color = Color(0xFFF1ECE5))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFFDFCFA))
                    .height(IntrinsicSize.Min)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = onOpenLiveTransit)
                        .padding(vertical = 11.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Navigation,
                        contentDescription = null,
                        tint = Color(0xFF57534E),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = ts.liveScheduleBtn,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1C1917),
                        maxLines = 1
                    )
                }

                VerticalDivider(thickness = 0.8.dp, color = Color(0xFFF1ECE5))

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = onOpenOfficialTimetable)
                        .padding(vertical = 11.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = null,
                        tint = Color(0xFF1C1917),
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = ts.officialTimetableBtn,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1C1917),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun TransitSpecCell(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 8.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color(0xFF9A7B64),
                modifier = Modifier.size(11.dp)
            )
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF9A7B64)
            )
        }
        Text(
            text = value,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1C1917),
            lineHeight = 15.sp
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun CoverageMapLightboxOverlay(
    onSaveToGallery: () -> Unit,
    onDismiss: () -> Unit,
    langCode: String = "zh"
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val view = LocalView.current
    val ts = remember(langCode) { resolveTransitStrings(langCode) }

    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var showSaveSheet by remember { mutableStateOf(false) }

    BackHandler(enabled = true) {
        if (showSaveSheet) showSaveSheet = false else onDismiss()
    }

    DisposableEffect(Unit) {
        val window = (context as? ComponentActivity)?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        val prevLight = controller?.isAppearanceLightStatusBars ?: true
        controller?.isAppearanceLightStatusBars = false
        onDispose {
            controller?.isAppearanceLightStatusBars = prevLight
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        val nextScale = (scale * zoom).coerceIn(1f, 4f)
                        scale = nextScale
                        offset = if (nextScale > 1.02f) {
                            Offset(
                                x = (offset.x + pan.x).coerceIn(-600f * nextScale, 600f * nextScale),
                                y = (offset.y + pan.y).coerceIn(-600f * nextScale, 600f * nextScale)
                            )
                        } else {
                            Offset.Zero
                        }
                    }
                }
                .combinedClickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {
                        if (showSaveSheet) showSaveSheet = false
                    },
                    onDoubleClick = {
                        if (scale > 1.05f) {
                            scale = 1f
                            offset = Offset.Zero
                        } else {
                            scale = 2.2f
                        }
                    },
                    onLongClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        showSaveSheet = true
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.hokuriku_pass_coverage_map),
                contentDescription = ts.lightboxAlt,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        translationX = offset.x
                        translationY = offset.y
                    }
            )
        }

        // Top Bar (Close · Title · More/Save)
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Surface(
                onClick = onDismiss,
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.14f),
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = ts.lightboxClose,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Text(
                text = ts.lightboxTitle,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                modifier = Modifier.align(Alignment.Center)
            )

            Surface(
                onClick = { showSaveSheet = true },
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.14f),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.MoreHoriz,
                        contentDescription = ts.lightboxSave,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        Text(
            text = ts.lightboxHint,
            fontSize = 11.sp,
            color = Color.White.copy(alpha = 0.7f),
            textAlign = TextAlign.Center,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 26.dp, start = 16.dp, end = 16.dp)
        )

        // Slide-up Save Action Sheet
        AnimatedVisibility(
            visible = showSaveSheet,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(150)),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
                    .clickable { showSaveSheet = false }
            )
        }

        AnimatedVisibility(
            visible = showSaveSheet,
            enter = slideInVertically(
                initialOffsetY = { it },
                animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow)
            ) + fadeIn(tween(160)),
            exit = slideOutVertically(
                targetOffsetY = { it },
                animationSpec = tween(180)
            ) + fadeOut(tween(140)),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Surface(
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                color = Color.White,
                shadowElevation = 16.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = false) {}
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(top = 12.dp, bottom = 18.dp, start = 16.dp, end = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .width(36.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color(0xFFD6D3D1))
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                showSaveSheet = false
                                onSaveToGallery()
                            }
                            .padding(horizontal = 8.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFF3F2EE),
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Download,
                                    contentDescription = null,
                                    tint = Color(0xFF1C1917),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Text(
                            text = ts.lightboxSaveSheetBtn,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF1C1917)
                        )
                    }
                }
            }
        }
    }
}
