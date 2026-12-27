package com.chikachi.hasunosora.pilgrimage.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chikachi.hasunosora.pilgrimage.model.CategoryConfig
import com.chikachi.hasunosora.pilgrimage.model.Spot

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ProfileClosedDaysSheet(
    allSpots: List<Spot>,
    categories: List<CategoryConfig>,
    globalMediaOverrides: Map<String, List<String>>,
    strings: AppStrings,
    todayCode: String,
    todayLabel: String,
    selectedDayCode: String,
    onSelectDayCode: (String) -> Unit,
    onCheckTodayClosedOnMap: (String) -> Unit,
    onJumpToSpotId: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val activeDay = selectedDayCode.ifBlank { todayCode }
    val activeDayIdx = WEEKDAY_OPTIONS.indexOfFirst { it.first == activeDay }.coerceAtLeast(0)
    val activeDayLabel = WEEKDAY_OPTIONS.find { it.first == activeDay }?.second ?: todayLabel
    val catMap = remember(categories) { categories.associateBy { it.id } }
    val dayCounts = remember(allSpots) {
        WEEKDAY_OPTIONS.associate { (code, _) ->
            code to allSpots.count { it.regionId == "kanazawa" && it.status != "closed_permanently" && it.closedDays.contains(code) }
        }
    }
    val closedSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val closedDensity = LocalDensity.current
    val closedHaptic = LocalHapticFeedback.current
    val dayShortLabels = remember {
        mapOf("mon" to "一", "tue" to "二", "wed" to "三", "thu" to "四", "fri" to "五", "sat" to "六", "sun" to "日")
    }

    fun formatClosedBadge(days: List<String>): String {
        val order = listOf("mon", "tue", "wed", "thu", "fri", "sat", "sun")
        val indices = days.mapNotNull { code -> order.indexOf(code).takeIf { it >= 0 } }.distinct().sorted()
        if (indices.isEmpty()) return "定休"
        if (indices.size == 1) return "周${dayShortLabels[order[indices[0]]]}休"
        val isContiguous = indices.size >= 3 && (indices.last() - indices.first() + 1 == indices.size)
        return if (isContiguous) {
            "周${dayShortLabels[order[indices.first()]]}~${dayShortLabels[order[indices.last()]]}休"
        } else if (indices.size <= 3) {
            "周" + indices.joinToString("") { dayShortLabels[order[it]] ?: "" } + "休"
        } else {
            "${indices.size}日定休"
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = closedSheetState,
        containerColor = Color(0xFFF6F5F2),
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = strings.closedLookupTitle,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF0F172A)
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val activeCount = dayCounts[activeDay] ?: 0
                        Text(
                            text = "${strings.weekdays[activeDay] ?: activeDayLabel}${if (activeDay == todayCode) "（今日）" else ""} · 共 $activeCount 处不营业",
                            fontSize = 12.sp,
                            color = Color(0xFF64748B),
                            fontWeight = FontWeight.Medium
                        )
                        AnimatedVisibility(
                            visible = activeDay != todayCode,
                            enter = fadeIn(tween(180)) + expandHorizontally(tween(180)),
                            exit = fadeOut(tween(140)) + shrinkHorizontally(tween(140))
                        ) {
                            Surface(
                                onClick = {
                                    closedHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectDayCode(todayCode)
                                },
                                shape = RoundedCornerShape(999.dp),
                                color = Color(0xFFFFF1F2)
                            ) {
                                Text(
                                    text = "回到今日",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFFE11D48),
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }

                Surface(
                    onClick = {
                        onDismiss()
                        onCheckTodayClosedOnMap(activeDay)
                    },
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xFFFFF1F2),
                    border = BorderStroke(1.dp, Color(0xFFFECDD3))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Explore,
                            contentDescription = null,
                            tint = Color(0xFFBE123C),
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "地图高亮",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFBE123C)
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                border = BorderStroke(1.dp, Color(0xFFEAECEF)),
                modifier = Modifier.fillMaxWidth()
            ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp)
                        .height(48.dp)
                ) {
                    val daySlotWidth = maxWidth / WEEKDAY_OPTIONS.size
                    val sliderOffsetDp by animateDpAsState(
                        targetValue = daySlotWidth * activeDayIdx,
                        animationSpec = spring(
                            dampingRatio = 0.76f,
                            stiffness = 380f
                        ),
                        label = "closedDaySliderOffset"
                    )

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFE11D48),
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .width(daySlotWidth)
                            .fillMaxHeight()
                            .graphicsLayer {
                                translationX = with(closedDensity) { sliderOffsetDp.toPx() }
                            }
                    ) {}

                    Row(modifier = Modifier.fillMaxSize()) {
                        WEEKDAY_OPTIONS.forEach { (code, _) ->
                            val selected = code == activeDay
                            val isToday = code == todayCode
                            val cnt = dayCounts[code] ?: 0
                            val labelColor by animateColorAsState(
                                targetValue = if (selected) Color.White else Color(0xFF475569),
                                animationSpec = tween(180),
                                label = "dayLblColor"
                            )
                            val countColor by animateColorAsState(
                                targetValue = if (selected) Color.White.copy(alpha = 0.88f) else Color(0xFF94A3B8),
                                animationSpec = tween(180),
                                label = "dayCntColor"
                            )
                            val dotColor by animateColorAsState(
                                targetValue = if (selected) Color.White else Color(0xFFE11D48),
                                animationSpec = tween(180),
                                label = "dayDotColor"
                            )

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) {
                                        if (code != activeDay) {
                                            closedHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onSelectDayCode(code)
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (isToday) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopCenter)
                                            .padding(top = 3.dp)
                                            .size(4.dp)
                                            .clip(CircleShape)
                                            .background(dotColor)
                                    )
                                }
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = dayShortLabels[code] ?: code,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = labelColor
                                    )
                                    Text(
                                        text = cnt.toString(),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = countColor
                                    )
                                }
                            }
                        }
                    }
                }
            }

            AnimatedContent(
                targetState = activeDay,
                transitionSpec = {
                    val fromIdx = WEEKDAY_OPTIONS.indexOfFirst { it.first == initialState }.coerceAtLeast(0)
                    val toIdx = WEEKDAY_OPTIONS.indexOfFirst { it.first == targetState }.coerceAtLeast(0)
                    val dir = if (toIdx >= fromIdx) 1 else -1
                    (slideInHorizontally(tween(220)) { dir * (it / 10) } + fadeIn(tween(220))) togetherWith
                        (slideOutHorizontally(tween(150)) { -dir * (it / 10) } + fadeOut(tween(150)))
                },
                label = "closedDayListTransition"
            ) { dayCode ->
                val dayLabel = WEEKDAY_OPTIONS.find { it.first == dayCode }?.second ?: todayLabel
                val dayClosedList = remember(allSpots, dayCode) {
                    allSpots.filter { it.regionId == "kanazawa" && it.status != "closed_permanently" && it.closedDays.contains(dayCode) }
                }
                if (dayClosedList.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, Color(0xFFEAECEF)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 36.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${dayLabel}金泽所有收录点位均正常营业",
                                fontSize = 13.sp,
                                color = Color(0xFF10B981),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, Color(0xFFEAECEF)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 460.dp)
                        ) {
                            LazyColumn(modifier = Modifier.fillMaxWidth()) {
                                itemsIndexed(dayClosedList, key = { _, s -> s.id }) { idx, spot ->
                                    val cat = catMap[spot.sourceTag]
                                    val catColor = runCatching {
                                        Color(android.graphics.Color.parseColor(cat?.color ?: "#E11D48"))
                                    }.getOrDefault(Color(0xFFE11D48))
                                    val coverUrl = (globalMediaOverrides[spot.id]?.firstOrNull()
                                        ?: spot.gallery.firstOrNull()
                                        ?: spot.image).orEmpty()
                                    val closedBadge = formatClosedBadge(spot.closedDays)

                                    if (idx > 0) {
                                        HorizontalDivider(
                                            thickness = 0.5.dp,
                                            color = Color(0xFFF1F5F9),
                                            modifier = Modifier.padding(horizontal = 12.dp)
                                        )
                                    }

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                onDismiss()
                                                onJumpToSpotId(spot.id)
                                            }
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(11.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .width(62.dp)
                                                .height(46.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(Color(0xFFF1F5F9))
                                        ) {
                                            if (coverUrl.isNotBlank()) {
                                                RemoteThumbnailImage(
                                                    url = coverUrl,
                                                    placeholderColor = Color(0xFFF1F5F9),
                                                    modifier = Modifier.fillMaxSize(),
                                                    maxDim = 180,
                                                    contentScale = ContentScale.Crop
                                                )
                                            } else {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(10.dp)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.PhotoLibrary,
                                                        contentDescription = null,
                                                        tint = Color(0xFFCBD5E1),
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopStart)
                                                    .padding(3.dp)
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(catColor)
                                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                                            ) {
                                                Text(
                                                    text = cat?.short ?: "休",
                                                    fontSize = 8.sp,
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
                                            verticalArrangement = Arrangement.spacedBy(1.5.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = spot.nameZh.ifBlank { spot.nameJa },
                                                    fontSize = 13.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF0F172A),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f, fill = false)
                                                )
                                                Surface(
                                                    shape = RoundedCornerShape(999.dp),
                                                    color = Color(0xFFFEF3C7)
                                                ) {
                                                    Text(
                                                        text = closedBadge,
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color(0xFFB45309),
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp)
                                                    )
                                                }
                                            }
                                            if (spot.nameJa.isNotBlank() && spot.nameJa != spot.nameZh) {
                                                Text(
                                                    text = spot.nameJa,
                                                    fontSize = 11.sp,
                                                    color = Color(0xFF94A3B8),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            if (!spot.hours.isNullOrBlank()) {
                                                Text(
                                                    text = spot.hours,
                                                    fontSize = 11.sp,
                                                    color = Color(0xFF64748B),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }

                                        Icon(
                                            imageVector = Icons.Default.ChevronRight,
                                            contentDescription = "跳转定位",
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
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 2.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}
