package com.chikachi.hasunosora.pilgrimage.ui

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chikachi.hasunosora.pilgrimage.R
import com.chikachi.hasunosora.pilgrimage.data.LocalProfile
import com.chikachi.hasunosora.pilgrimage.model.CategoryConfig
import com.chikachi.hasunosora.pilgrimage.model.RegionConfig
import com.chikachi.hasunosora.pilgrimage.model.Spot
import com.chikachi.hasunosora.pilgrimage.util.PilgrimagePosterGenerator
import com.chikachi.hasunosora.pilgrimage.util.RoutePlanner
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesTabScreen(
    profile: LocalProfile,
    allSpots: List<Spot>,
    categories: List<CategoryConfig>,
    categoryMap: Map<String, CategoryConfig>,
    regions: List<RegionConfig> = emptyList(),
    favoriteIds: Set<String>,
    checkedIds: Set<String>,
    checkedDates: Map<String, String> = emptyMap(),
    userLocation: Pair<Double, Double>? = null,
    onJumpToSpotOnMap: (Spot) -> Unit,
    onNavigateSpot: (Spot) -> Unit,
    onGoExploreMap: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    strings: AppStrings = resolveAppStrings("auto")
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var mode by remember { mutableIntStateOf(0) } // 0 = 想去, 1 = 已打卡
    var posterBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var savingPoster by remember { mutableStateOf(false) }
    var showRoutePlanner by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF7F7F5))
            .statusBarsPadding()
    ) {
        // Single-Row Top Bar: Bold Large Title-Tabs (24sp) + Red Underline strictly BOTTOM-ALIGNED with "足迹海报" Pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                val tabs = listOf(
                    "想去" to favoriteIds.size,
                    "已打卡" to checkedIds.size
                )
                tabs.forEachIndexed { idx, (label, count) ->
                    val selected = mode == idx
                    val titleColor by animateColorAsState(
                        targetValue = if (selected) Color(0xFF0F172A) else Color(0xFF94A3B8),
                        animationSpec = tween(180),
                        label = "favTabTitleColor"
                    )
                    val titleSize by animateFloatAsState(
                        targetValue = if (selected) 24f else 17f,
                        animationSpec = spring(dampingRatio = 0.80f, stiffness = 400f),
                        label = "favTabTitleSize"
                    )
                    Column(
                        modifier = Modifier
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                if (mode != idx) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    mode = idx
                                }
                            },
                        horizontalAlignment = Alignment.Start
                    ) {
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = label,
                                fontSize = titleSize.sp,
                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Bold,
                                color = titleColor
                            )
                            if (count > 0) {
                                Text(
                                    text = count.toString(),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) Color(0xFFE11D48) else Color(0xFF94A3B8),
                                    modifier = Modifier.padding(bottom = 3.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(5.dp))
                        Box(
                            modifier = Modifier
                                .width(if (selected) 28.dp else 0.dp)
                                .height(3.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (selected) Color(0xFFE11D48) else Color.Transparent)
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (mode == 0 && favoriteIds.isNotEmpty()) {
                    Surface(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            showRoutePlanner = true
                        },
                        shape = RoundedCornerShape(999.dp),
                        color = Color(0xFFFFF1F2),
                        border = BorderStroke(1.dp, Color(0xFFFECDD3))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Navigation,
                                contentDescription = null,
                                tint = Color(0xFFE11D48),
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = remember(strings.code) { resolveRitualStrings(strings.code) }.routePlanChip,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFBE123C)
                            )
                        }
                    }
                }

                Surface(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        posterBitmap = PilgrimagePosterGenerator.renderPosterBitmap(
                            profile = profile,
                            allSpots = allSpots,
                            categories = categories,
                            checkedIds = checkedIds,
                            langCode = strings.code
                        )
                },
                shape = RoundedCornerShape(999.dp),
                color = Color.White,
                border = BorderStroke(1.dp, Color(0xFFEAECEF)),
                shadowElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = Color(0xFFE11D48),
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = strings.features().footprintPosterBtn,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF334155)
                    )
                }
            }
            }
        }

        // Smooth directional AnimatedContent between Wishlist and Checked-In
        AnimatedContent(
            targetState = mode,
            transitionSpec = {
                val dir = if (targetState > initialState) 1 else -1
                (slideInHorizontally(tween(220)) { dir * (it / 8) } + fadeIn(tween(200))) togetherWith
                    (slideOutHorizontally(tween(150)) { -dir * (it / 8) } + fadeOut(tween(140)))
            },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            label = "favoritesModeContent"
        ) { currentMode ->
            val displayedSpots = remember(allSpots, favoriteIds, checkedIds, currentMode) {
                if (currentMode == 0) {
                    allSpots.filter { favoriteIds.contains(it.id) }
                } else {
                    allSpots.filter { checkedIds.contains(it.id) }
                }
            }

            if (displayedSpots.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 96.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Image(
                            painter = painterResource(id = R.drawable.empty_hasunosora_chibi),
                            contentDescription = "莲之空 Q 版等待插画",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(190.dp)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (currentMode == 0) "还没有收藏想去的地标" else "还没有打卡记录",
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = onGoExploreMap,
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE11D48)),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Explore,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "去金泽探索",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(top = 4.dp, bottom = 112.dp)
                ) {
                    item(key = "unified_fav_card") {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, Color(0xFFEAECEF)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                displayedSpots.forEachIndexed { idx, spot ->
                                    val cat = categoryMap[spot.sourceTag]
                                    val placeEmoji = PLACE_TYPE_EMOJIS[spot.placeType]?.second ?: "📍"
                                    val isChecked = checkedIds.contains(spot.id)
                                    val catColor = parseColorSafe(cat?.color ?: "#E11D48")

                                    if (idx > 0) {
                                        HorizontalDivider(
                                            thickness = 0.5.dp,
                                            color = Color(0xFFF1F5F9),
                                            modifier = Modifier.padding(horizontal = 12.dp)
                                        )
                                    }

                                    // Spacious & uniform 90dp row height + larger 76x56 thumbnail + bold 15sp title
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(90.dp)
                                            .clickable { onJumpToSpotOnMap(spot) }
                                            .padding(horizontal = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(13.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .width(76.dp)
                                                .height(56.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(Color(0xFFF1F5F9))
                                        ) {
                                            RemoteThumbnailImage(
                                                url = spot.image,
                                                placeholderColor = parseColorSafe(cat?.placeholderColor ?: "#9F5D6E"),
                                                maxDim = 240,
                                                modifier = Modifier.fillMaxSize()
                                            ) {
                                                Text(text = placeEmoji, fontSize = 20.sp)
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopStart)
                                                    .padding(4.dp)
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(catColor)
                                                    .padding(horizontal = 4.5.dp, vertical = 1.dp)
                                            ) {
                                                Text(
                                                    text = cat?.short ?: "",
                                                    fontSize = 8.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (spot.sourceTag == "activity" || spot.sourceTag == "other") {
                                                        Color(0xFF291C07)
                                                    } else {
                                                        Color.White
                                                    }
                                                )
                                            }
                                        }

                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            val displayTitle = spot.localizedTitle(strings.code)
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = displayTitle,
                                                    fontSize = 15.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF0F172A),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f, fill = false)
                                                )
                                                if (spot.status == "closed_permanently") {
                                                    Surface(
                                                        shape = RoundedCornerShape(999.dp),
                                                        color = Color(0xFFFEE2E2)
                                                    ) {
                                                        Text(
                                                            text = spotClosedShortLabel(strings.code),
                                                            fontSize = 9.5.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = Color(0xFFB91C1C),
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp)
                                                        )
                                                    }
                                                }
                                            }
                                            if (spot.nameJa.isNotBlank() && spot.nameJa != displayTitle) {
                                                Text(
                                                    text = spot.nameJa,
                                                    fontSize = 12.sp,
                                                    color = Color(0xFF94A3B8),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                if (isChecked && currentMode == 0) {
                                                    Surface(
                                                        shape = RoundedCornerShape(999.dp),
                                                        color = Color(0xFFECFDF5)
                                                    ) {
                                                        val checkedDate = checkedDates[spot.id]
                                                        Text(
                                                            text = if (!checkedDate.isNullOrBlank()) "$checkedDate 打卡" else "已打卡",
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = Color(0xFF059669),
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp)
                                                        )
                                                    }
                                                }
                                                if (!spot.hours.isNullOrBlank()) {
                                                    Text(
                                                        text = spot.hours,
                                                        fontSize = 11.5.sp,
                                                        color = Color(0xFF64748B),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        }

                                        // A1+ minimal subtle chevron (same as Kanazawa Closed-Days sheet)
                                        Icon(
                                            imageVector = Icons.Default.ChevronRight,
                                            contentDescription = "在地图查看",
                                            tint = Color(0xFFCBD5E1),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Text(
                            text = "点击任意地点卡片即可直接飞向地图定位",
                            fontSize = 11.sp,
                            color = Color(0xFF94A3B8),
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp)
                        )
                    }
                }
            }
        }
    }

    // Wishlist Route Planner Sheet (Held-Karp exact for N<=12, Nearest-Neighbor + 2-Opt for N>12)
    if (showRoutePlanner) {
        val wishlistSpots = remember(allSpots, favoriteIds) {
            allSpots.filter { favoriteIds.contains(it.id) }
        }
        val availableRegionIds = remember(wishlistSpots) {
            wishlistSpots.map { it.regionId }.distinct().sortedBy { if (it == "kanazawa") 0 else 1 }
        }
        var selectedRegionId by remember(availableRegionIds) {
            mutableStateOf(
                if (availableRegionIds.contains("kanazawa")) "kanazawa"
                else availableRegionIds.firstOrNull() ?: "kanazawa"
            )
        }
        val todayCode = remember {
            when (java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_WEEK)) {
                java.util.Calendar.MONDAY -> "Mon"
                java.util.Calendar.TUESDAY -> "Tue"
                java.util.Calendar.WEDNESDAY -> "Wed"
                java.util.Calendar.THURSDAY -> "Thu"
                java.util.Calendar.FRIDAY -> "Fri"
                java.util.Calendar.SATURDAY -> "Sat"
                else -> "Sun"
            }
        }
        var planWeekday by remember { mutableStateOf(todayCode) }

        val regionSpots = remember(wishlistSpots, selectedRegionId) {
            wishlistSpots.filter { it.regionId == selectedRegionId }
        }
        val regionCenter = remember(regions, selectedRegionId) {
            val r = regions.find { it.id == selectedRegionId }
            if (selectedRegionId == "kanazawa") (36.578081 to 136.648176)
            else if (r != null) (r.lat to r.lng)
            else (36.578081 to 136.648176)
        }
        val useUserStart = remember(userLocation, regionCenter) {
            userLocation != null &&
                RoutePlanner.distanceMeters(userLocation.first, userLocation.second, regionCenter.first, regionCenter.second) <= 25_000.0
        }
        val rs = remember(strings.code) { resolveRitualStrings(strings.code) }
        val startLat = if (useUserStart) userLocation!!.first else regionCenter.first
        val startLng = if (useUserStart) userLocation!!.second else regionCenter.second
        val startLabel = if (useUserStart) {
            rs.routeStartHere
        } else if (selectedRegionId == "kanazawa") {
            rs.routeStartStation
        } else {
            regions.find { it.id == selectedRegionId }?.let { if (strings.code == "zh") it.name else it.nameJa } ?: rs.routeStartFallback
        }

        val planned = remember(regionSpots, startLat, startLng, planWeekday) {
            RoutePlanner.optimizeRoute(regionSpots, startLat, startLng, planWeekday)
        }
        val closedConflicts = planned.stops.count { it.isClosedOnDay }
        val plannerSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

        ModalBottomSheet(
            onDismissRequest = { showRoutePlanner = false },
            sheetState = plannerSheetState,
            containerColor = Color(0xFFF6F5F2),
            shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .navigationBarsPadding()
                    .padding(bottom = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            text = rs.routeTitle,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF0F172A),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${rs.routeStartPrefix}$startLabel · ${formatRouteAlgorithmLabel(planned.algorithmLabel, strings.code)}",
                            fontSize = 11.5.sp,
                            color = Color(0xFF64748B),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, Color(0x140F172A))
                    ) {
                        val km = String.format(java.util.Locale.US, "%.1f km", planned.totalDistanceMeters / 1000.0)
                        Text(
                            text = "${planned.stops.size} ${rs.routeStopsUnit} · $km",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFE11D48),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                if (availableRegionIds.size > 1) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        availableRegionIds.forEach { rid ->
                            val rName = regions.find { it.id == rid }?.let { if (strings.code == "zh") it.name else it.nameJa } ?: rid
                            val selected = rid == selectedRegionId
                            Surface(
                                onClick = { selectedRegionId = rid },
                                shape = RoundedCornerShape(999.dp),
                                color = if (selected) Color(0xFF0F172A) else Color.White,
                                border = BorderStroke(1.dp, Color(0x140F172A))
                            ) {
                                Text(
                                    text = rName,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) Color.White else Color(0xFF475569),
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    rs.routeWeekdays.forEach { (code, shortLabel) ->
                        val active = planWeekday == code
                        Surface(
                            onClick = { planWeekday = code },
                            shape = RoundedCornerShape(999.dp),
                            color = if (active) Color(0xFFE11D48) else Color.White,
                            border = BorderStroke(1.dp, if (active) Color(0xFFE11D48) else Color(0x140F172A)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = shortLabel,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) Color.White else Color(0xFF475569),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                if (closedConflicts > 0) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFFFFBEB),
                        border = BorderStroke(1.dp, Color(0xFFFDE68A)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = rs.routeClosedBanner(closedConflicts),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFB45309),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(planned.stops.size) { idx ->
                        val item = planned.stops[idx]
                        val legLabel = if (item.legDistanceMeters < 1000.0) {
                            "${item.legDistanceMeters.toInt()}m · ${rs.routeWalkMins(item.estimatedWalkMinutes)}"
                        } else if (item.legDistanceMeters <= 1500.0) {
                            "${String.format(java.util.Locale.US, "%.1fkm", item.legDistanceMeters / 1000.0)} · ${rs.routeWalkMins(item.estimatedWalkMinutes)}"
                        } else {
                            "${String.format(java.util.Locale.US, "%.1fkm", item.legDistanceMeters / 1000.0)} · ${rs.routeTransitTip}"
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "${rs.routeLegPrefix}$legLabel",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF94A3B8),
                                modifier = Modifier.padding(start = 12.dp)
                            )
                            Surface(
                                onClick = {
                                    showRoutePlanner = false
                                    onJumpToSpotOnMap(item.spot)
                                },
                                shape = RoundedCornerShape(16.dp),
                                color = Color.White,
                                border = BorderStroke(1.dp, if (item.isClosedOnDay) Color(0xFFF59E0B) else Color(0x0D0F172A)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (item.isPermanentlyClosed) Color(0xFF94A3B8)
                                                else Color(0xFF0F172A)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = item.order.toString(),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White
                                        )
                                    }

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.spot.localizedTitle(strings.code),
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (item.isPermanentlyClosed) Color(0xFF94A3B8) else Color(0xFF0F172A),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (!item.spot.hours.isNullOrBlank()) {
                                            Text(
                                                text = item.spot.hours,
                                                fontSize = 11.sp,
                                                color = Color(0xFF64748B),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    if (item.isPermanentlyClosed) {
                                        Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFFEF2F2)) {
                                            Text(
                                                text = rs.routeStatusClosed,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFFDC2626),
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    } else if (item.isClosedOnDay) {
                                        Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFFFFBEB)) {
                                            Text(
                                                text = rs.routeStatusRestDay,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFFD97706),
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                val gmapsMultiUrl = remember(planned, startLat, startLng) {
                    RoutePlanner.buildGoogleMapsMultiStopUrl(
                        startLat,
                        startLng,
                        planned.stops.map { it.spot }
                    )
                }
                if (gmapsMultiUrl != null) {
                    Button(
                        onClick = {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(gmapsMultiUrl)))
                        },
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFE11D48),
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Navigation,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = rs.routeOpenMapsBtn(minOf(9, planned.stops.count { !it.isPermanentlyClosed })),
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }

    // Pilgrimage Footprint Poster Preview Sheet
    val activePoster = posterBitmap
    if (activePoster != null) {
        val posterSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { posterBitmap = null },
            sheetState = posterSheetState,
            containerColor = Color(0xFF18181B),
            shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .padding(bottom = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Hasutabi 金泽巡礼足迹海报",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Image(
                    bitmap = activePoster.asImageBitmap(),
                    contentDescription = "巡礼足迹海报",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth(0.84f)
                        .aspectRatio(1080f / 1480f)
                        .clip(RoundedCornerShape(20.dp))
                )

                Button(
                    onClick = {
                        if (savingPoster) return@Button
                        savingPoster = true
                        scope.launch {
                            val res = PilgrimagePosterGenerator.savePosterToGallery(context, activePoster)
                            savingPoster = false
                            res.onSuccess {
                                Toast.makeText(context, "已保存至系统相册 Pictures/Hasutabi！", Toast.LENGTH_LONG).show()
                                posterBitmap = null
                            }.onFailure { err ->
                                Toast.makeText(context, "保存失败：${err.message}", Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                    enabled = !savingPoster,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE11D48)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (savingPoster) "保存中…" else "保存到系统相册 · 分享足迹",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

private fun parseColorSafe(hex: String): Color =
    try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (_: Exception) {
        Color(0xFFE11D48)
    }
