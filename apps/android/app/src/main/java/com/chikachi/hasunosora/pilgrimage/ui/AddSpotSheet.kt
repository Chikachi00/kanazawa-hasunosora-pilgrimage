package com.chikachi.hasunosora.pilgrimage.ui

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chikachi.hasunosora.pilgrimage.data.GooglePlaceCandidate
import com.chikachi.hasunosora.pilgrimage.data.PilgrimageRepository
import com.chikachi.hasunosora.pilgrimage.model.CategoryConfig
import com.chikachi.hasunosora.pilgrimage.model.RegionConfig
import com.chikachi.hasunosora.pilgrimage.model.Spot
import kotlinx.coroutines.launch

private data class AndroidBatchDraft(
    val key: String,
    val rawQuery: String,
    val nameZh: String,
    val nameJa: String = "",
    val description: String = "",
    val hours: String = "",
    val closedDays: List<String> = emptyList(),
    val lat: Double? = null,
    val lng: Double? = null,
    val address: String = "",
    val candidates: List<GooglePlaceCandidate> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null
)

private fun normalizeClosedDaysForAndroid(days: List<String>): List<String> {
    val map = mapOf(
        "Mon" to "Mon", "Tue" to "Tue", "Wed" to "Wed",
        "Thu" to "Thu", "Fri" to "Fri", "Sat" to "Sat", "Sun" to "Sun",
        "mon" to "Mon", "tue" to "Tue", "wed" to "Wed",
        "thu" to "Thu", "fri" to "Fri", "sat" to "Sat", "sun" to "Sun"
    )
    return days.mapNotNull { map[it] }.distinct()
}

private val ANDROID_WEEKDAY_CHIPS = listOf(
    "Mon" to "一",
    "Tue" to "二",
    "Wed" to "三",
    "Thu" to "四",
    "Fri" to "五",
    "Sat" to "六",
    "Sun" to "日"
)

private val ANDROID_STATUS_OPTIONS = listOf(
    "open" to "正常营业",
    "closed_permanently" to "现已停业",
    "renovating" to "整修/部分关闭",
    "removed" to "搬迁/立牌变动",
    "no_photo" to "部分禁止拍照"
)

private fun parseAndroidCoordsInput(raw: String): Pair<Double, Double>? {
    val text = raw.trim()
    if (text.isEmpty()) return null
    val atMatch = Regex("@(-?\\d+\\.\\d+),(-?\\d+\\.\\d+)").find(text)
    if (atMatch != null) {
        val la = atMatch.groupValues[1].toDoubleOrNull()
        val ln = atMatch.groupValues[2].toDoubleOrNull()
        if (la != null && ln != null && la in -90.0..90.0 && ln in -180.0..180.0) return la to ln
    }
    val dMatch = Regex("!3d(-?\\d+\\.\\d+)!4d(-?\\d+\\.\\d+)").find(text)
    if (dMatch != null) {
        val la = dMatch.groupValues[1].toDoubleOrNull()
        val ln = dMatch.groupValues[2].toDoubleOrNull()
        if (la != null && ln != null && la in -90.0..90.0 && ln in -180.0..180.0) return la to ln
    }
    val plain = Regex("(-?\\d+\\.\\d+)\\s*[,，\\s]+\\s*(-?\\d+\\.\\d+)").find(text)
    if (plain != null) {
        val la = plain.groupValues[1].toDoubleOrNull()
        val ln = plain.groupValues[2].toDoubleOrNull()
        if (la != null && ln != null && la in -90.0..90.0 && ln in -180.0..180.0) return la to ln
    }
    return null
}

@Composable
private fun ClosedDaysSelectorRow(
    selectedDays: List<String>,
    onToggleDay: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "定休日（Google 匹配自动勾选，可点选微调）",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF64748B)
            )
            if (selectedDays.isEmpty()) {
                Text(
                    text = "无定休",
                    fontSize = 10.5.sp,
                    color = Color(0xFF94A3B8)
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            ANDROID_WEEKDAY_CHIPS.forEach { (code, shortLabel) ->
                val active = selectedDays.contains(code)
                Surface(
                    onClick = { onToggleDay(code) },
                    shape = RoundedCornerShape(10.dp),
                    color = if (active) Color(0xFFF59E0B) else Color(0xFFF8FAFC),
                    border = BorderStroke(
                        1.dp,
                        if (active) Color(0xFFF59E0B) else Color(0xFFE2E8F0)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = shortLabel,
                            fontSize = 12.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            color = if (active) Color.White else Color(0xFF475569)
                        )
                    }
                }
            }
        }
    }
}

/** Sleek Hasutabi soft-filled input matching Gallery A1 & Settings A2 (no bulky Material3 outlines). */
@Composable
private fun HasutabiSoftField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    label: String? = null,
    singleLine: Boolean = true,
    minHeightDp: Int = 40,
    backgroundColor: Color = Color(0xFFF8FAFC),
    borderColor: Color = Color(0xFFE2E8F0)
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        if (!label.isNullOrBlank()) {
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF64748B)
            )
        }
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = backgroundColor,
            border = BorderStroke(1.dp, borderColor),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = minHeightDp.dp)
                    .padding(horizontal = 12.dp, vertical = if (singleLine) 10.dp else 9.dp),
                contentAlignment = if (singleLine) Alignment.CenterStart else Alignment.TopStart
            ) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        fontSize = 12.5.sp,
                        color = Color(0xFF94A3B8),
                        maxLines = if (singleLine) 1 else 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = { raw ->
                        onValueChange(if (singleLine) raw.replace("\r", "") else raw)
                    },
                    singleLine = singleLine,
                    textStyle = TextStyle(
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = Color(0xFF0F172A),
                        fontWeight = FontWeight.Normal
                    ),
                    cursorBrush = SolidColor(Color(0xFFE11D48)),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddSpotSheet(
    repository: PilgrimageRepository,
    categories: List<CategoryConfig>,
    regions: List<RegionConfig> = emptyList(),
    onDismiss: () -> Unit,
    onSpotsCreated: (List<Spot>) -> Unit
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var mode by remember { mutableIntStateOf(0) } // 0 = 单条, 1 = 批量
    var selectedCategory by remember { mutableStateOf(categories.firstOrNull()?.id ?: "activity") }
    var selectedRegionId by remember { mutableStateOf(regions.firstOrNull()?.id ?: "kanazawa") }
    var noRegionLimit by remember { mutableStateOf(false) }

    // Single mode state
    var searchText by remember { mutableStateOf("") }
    var searching by remember { mutableStateOf(false) }
    var candidates by remember { mutableStateOf<List<GooglePlaceCandidate>>(emptyList()) }
    var searchError by remember { mutableStateOf<String?>(null) }

    var nameZh by remember { mutableStateOf("") }
    var nameZhManuallyEdited by remember { mutableStateOf(false) }
    var nameJa by remember { mutableStateOf("") }
    var lat by remember { mutableStateOf<Double?>(null) }
    var lng by remember { mutableStateOf<Double?>(null) }
    var hours by remember { mutableStateOf("") }
    var closedDays by remember { mutableStateOf<List<String>>(emptyList()) }
    var description by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }

    // Batch mode state
    var batchRaw by remember { mutableStateOf("") }
    var batchItems by remember { mutableStateOf<List<AndroidBatchDraft>>(emptyList()) }
    var batchMatching by remember { mutableStateOf(false) }
    var batchSaving by remember { mutableStateOf(false) }

    fun currentRegionHint(): String =
        if (noRegionLimit) ""
        else if (selectedRegionId == "kanazawa") "金沢"
        else regions.find { it.id == selectedRegionId }?.name ?: ""

    fun applyCandidate(c: GooglePlaceCandidate) {
        lat = c.lat
        lng = c.lng
        nameJa = c.displayName.ifBlank { nameJa }
        if (nameZh.isBlank() || !nameZhManuallyEdited) {
            nameZh = searchText.trim().ifBlank { c.displayName }
            nameZhManuallyEdited = false
        }
        if (c.hours.isNotBlank()) hours = c.hours
        val mappedClosed = normalizeClosedDaysForAndroid(c.closedDays)
        if (mappedClosed.isNotEmpty()) closedDays = mappedClosed
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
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
            // Header + GPU-Sliding Capsule Mode Switcher (单条 | 批量)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "新增巡礼地点",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF0F172A)
                    )
                    Text(
                        text = "搜索自动匹配 Google 地图坐标与营业信息",
                        fontSize = 11.5.sp,
                        color = Color(0xFF64748B)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xFFEAECEF),
                    modifier = Modifier
                        .width(108.dp)
                        .height(32.dp)
                ) {
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(3.dp)
                    ) {
                        val slotW = maxWidth / 2
                        val sliderOffset by animateDpAsState(
                            targetValue = slotW * mode,
                            animationSpec = spring(dampingRatio = 0.78f, stiffness = 400f),
                            label = "addSpotModeSlider"
                        )
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Color.White,
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .width(slotW)
                                .fillMaxHeight()
                                .graphicsLayer {
                                    translationX = with(density) { sliderOffset.toPx() }
                                }
                        ) {}
                        Row(modifier = Modifier.fillMaxSize()) {
                            listOf("单条", "批量").forEachIndexed { idx, lbl ->
                                val active = mode == idx
                                val txtColor by animateColorAsState(
                                    targetValue = if (active) Color(0xFF0F172A) else Color(0xFF64748B),
                                    animationSpec = tween(160),
                                    label = "addModeTxt"
                                )
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(999.dp))
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null
                                        ) {
                                            if (mode != idx) {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                mode = idx
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = lbl,
                                        fontSize = 12.sp,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        color = txtColor
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Category quick-select strip
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(categories, key = { it.id }) { cat ->
                    val active = selectedCategory == cat.id
                    Surface(
                        onClick = { selectedCategory = cat.id },
                        shape = RoundedCornerShape(999.dp),
                        color = if (active) Color(0xFFE11D48) else Color.White,
                        border = BorderStroke(1.dp, if (active) Color(0xFFE11D48) else Color(0xFFEAECEF))
                    ) {
                        Text(
                            text = cat.label,
                            fontSize = 11.5.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            color = if (active) Color.White else Color(0xFF475569),
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            // Region quick-select strip (Hasutabi A1/A2 slate-900 active pill)
            if (regions.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(regions, key = { it.id }) { reg ->
                        val active = selectedRegionId == reg.id
                        Surface(
                            onClick = {
                                selectedRegionId = reg.id
                                noRegionLimit = reg.id != "kanazawa"
                            },
                            shape = RoundedCornerShape(999.dp),
                            color = if (active) Color(0xFF0F172A) else Color.White,
                            border = BorderStroke(1.dp, if (active) Color(0xFF0F172A) else Color(0xFFEAECEF))
                        ) {
                            Text(
                                text = reg.name,
                                fontSize = 11.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = if (active) Color.White else Color(0xFF475569),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Smooth directional AnimatedContent between Single & Batch modes
            AnimatedContent(
                targetState = mode,
                transitionSpec = {
                    val dir = if (targetState > initialState) 1 else -1
                    (slideInHorizontally(tween(220)) { dir * (it / 8) } + fadeIn(tween(200))) togetherWith
                        (slideOutHorizontally(tween(150)) { -dir * (it / 8) } + fadeOut(tween(140)))
                },
                label = "addSpotModeBody"
            ) { curMode ->
                if (curMode == 0) {
                    // SINGLE SPOT IMPORT WITH GOOGLE MAPS SEARCH
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 520.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Unified Google Search Card
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, Color(0xFFEAECEF))
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(9.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Google 地图自动检索匹配",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF0F172A)
                                    )
                                    Surface(
                                        onClick = { noRegionLimit = !noRegionLimit },
                                        shape = RoundedCornerShape(999.dp),
                                        color = if (noRegionLimit) Color(0xFFFFFBEB) else Color(0xFFF8FAFC),
                                        border = BorderStroke(
                                            1.dp,
                                            if (noRegionLimit) Color(0xFFFDE68A) else Color(0xFFE2E8F0)
                                        )
                                    ) {
                                        Text(
                                            text = if (noRegionLimit) "全日本不限区" else "限定当前地区",
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (noRegionLimit) Color(0xFFB45309) else Color(0xFF475569),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    HasutabiSoftField(
                                        value = searchText,
                                        onValueChange = { raw ->
                                            val lines = raw.lines().map { it.trim() }.filter { it.isNotBlank() }
                                            if (lines.size >= 2) {
                                                // Google Maps two-line copy: line 1 = zh, line 2 = ja
                                                searchText = lines[1]
                                                if (nameZh.isBlank()) nameZh = lines[0]
                                                if (nameJa.isBlank()) nameJa = lines[1]
                                            } else {
                                                searchText = raw.replace("\n", "")
                                            }
                                        },
                                        placeholder = "输入或粘贴 Google 地图店名",
                                        modifier = Modifier.weight(1f),
                                        minHeightDp = 40
                                    )
                                    Surface(
                                        onClick = {
                                            if (searching) return@Surface
                                            val q = searchText.trim().ifBlank { nameJa.trim().ifBlank { nameZh.trim() } }
                                            if (q.isBlank()) {
                                                searchError = "请先输入地点名称"
                                                return@Surface
                                            }
                                            searching = true
                                            searchError = null
                                            scope.launch {
                                                val res = repository.searchGooglePlacesWithAutoRefresh(q, currentRegionHint(), 5)
                                                searching = false
                                                res.onSuccess { list ->
                                                    candidates = list
                                                    if (list.isNotEmpty()) {
                                                        applyCandidate(list.first())
                                                    } else {
                                                        searchError = "未找到匹配地点，请补充更完整名称"
                                                    }
                                                }.onFailure { err ->
                                                    searchError = err.message ?: "匹配失败"
                                                }
                                            }
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color(0xFFE11D48),
                                        modifier = Modifier.height(40.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 13.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            if (searching) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(15.dp),
                                                    strokeWidth = 2.dp,
                                                    color = Color.White
                                                )
                                            } else {
                                                Icon(
                                                    Icons.Default.Search,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                                Text("匹配", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                            }
                                        }
                                    }
                                }

                                if (!searchError.isNullOrBlank()) {
                                    Text(searchError!!, fontSize = 11.sp, color = Color(0xFFDC2626))
                                }

                                if (candidates.isNotEmpty()) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = Color(0xFFF8FAFC),
                                        border = BorderStroke(1.dp, Color(0xFFEAECEF))
                                    ) {
                                        Column {
                                            candidates.forEachIndexed { idx, c ->
                                                val picked = lat == c.lat && lng == c.lng
                                                if (idx > 0) {
                                                    HorizontalDivider(
                                                        thickness = 0.5.dp,
                                                        color = Color(0xFFEAECEF),
                                                        modifier = Modifier.padding(horizontal = 10.dp)
                                                    )
                                                }
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .background(if (picked) Color(0xFFFFF1F2).copy(alpha = 0.65f) else Color.Transparent)
                                                        .clickable { applyCandidate(c) }
                                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = c.displayName.ifBlank { "未命名地点" },
                                                            fontSize = 12.5.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = Color(0xFF0F172A),
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        if (c.formattedAddress.isNotBlank()) {
                                                            Text(
                                                                text = c.formattedAddress,
                                                                fontSize = 10.5.sp,
                                                                color = Color(0xFF64748B),
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                        }
                                                    }
                                                    if (picked) {
                                                        Icon(
                                                            imageVector = Icons.Default.CheckCircle,
                                                            contentDescription = null,
                                                            tint = Color(0xFFE11D48),
                                                            modifier = Modifier.size(17.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                if (lat != null && lng != null) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "已定位 · ${"%.5f".format(lat)}, ${"%.5f".format(lng)}",
                                            fontSize = 11.sp,
                                            color = Color(0xFF059669),
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Surface(
                                            onClick = {
                                                val uri = Uri.parse("https://www.google.com/maps/search/?api=1&query=$lat,$lng")
                                                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, uri)) }
                                            },
                                            shape = RoundedCornerShape(999.dp),
                                            color = Color(0xFFF1F5F9)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                Text("Google 核对", fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF334155))
                                                Icon(Icons.Default.OpenInNew, contentDescription = null, tint = Color(0xFF64748B), modifier = Modifier.size(11.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Unified White Info Card
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, Color(0xFFEAECEF))
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                HasutabiSoftField(
                                    value = nameZh,
                                    onValueChange = { raw ->
                                        val lines = raw.lines().map { it.trim() }.filter { it.isNotBlank() }
                                        if (lines.size >= 2) {
                                            nameZh = lines[0]
                                            if (nameJa.isBlank()) nameJa = lines[1]
                                            nameZhManuallyEdited = true
                                        } else {
                                            val cleaned = raw.replace("\n", "")
                                            nameZh = cleaned
                                            nameZhManuallyEdited = cleaned.isNotBlank()
                                        }
                                    },
                                    label = "中文名称（粘贴双行中日名自动拆分）",
                                    placeholder = "例如：近江町市场"
                                )
                                HasutabiSoftField(
                                    value = nameJa,
                                    onValueChange = { raw ->
                                        val lines = raw.lines().map { it.trim() }.filter { it.isNotBlank() }
                                        if (lines.size >= 2) {
                                            if (nameZh.isBlank()) nameZh = lines[0]
                                            nameJa = lines[1]
                                        } else {
                                            nameJa = raw.replace("\n", "")
                                        }
                                    },
                                    label = "日语原名（Google 自动填充）",
                                    placeholder = "例如：近江町市場"
                                )
                                HasutabiSoftField(
                                    value = hours,
                                    onValueChange = { hours = it },
                                    label = "营业时间（Google 自动填充）",
                                    placeholder = "例如：9:00-17:00"
                                )
                                ClosedDaysSelectorRow(
                                    selectedDays = closedDays,
                                    onToggleDay = { code ->
                                        closedDays = if (closedDays.contains(code)) {
                                            closedDays - code
                                        } else {
                                            closedDays + code
                                        }
                                    }
                                )
                                HasutabiSoftField(
                                    value = description,
                                    onValueChange = { description = it },
                                    label = "出处简介 / 巡礼备注（导入后也可随时修改）",
                                    placeholder = "例如：活动记录第 X 话、成员同款机位与点单推荐…",
                                    singleLine = false,
                                    minHeightDp = 70
                                )
                            }
                        }

                        Button(
                            onClick = {
                                val la = lat
                                val ln = lng
                                if (nameZh.isBlank() && nameJa.isBlank()) {
                                    Toast.makeText(context, "请先搜索匹配或输入地点名称", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }
                                if (la == null || ln == null) {
                                    Toast.makeText(context, "请先点击「匹配」获取 Google 地图坐标", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }
                                saving = true
                                scope.launch {
                                    val res = repository.createCustomSpotWithAutoRefresh(
                                        nameZh = nameZh,
                                        nameJa = nameJa,
                                        sourceTag = selectedCategory,
                                        regionId = selectedRegionId,
                                        lat = la,
                                        lng = ln,
                                        description = description,
                                        hours = hours,
                                        closedDays = closedDays
                                    )
                                    saving = false
                                    res.onSuccess { spot ->
                                        Toast.makeText(context, "已新增地点并同步全端！", Toast.LENGTH_SHORT).show()
                                        onSpotsCreated(listOf(spot))
                                    }.onFailure { err ->
                                        Toast.makeText(context, err.message ?: "保存失败", Toast.LENGTH_LONG).show()
                                    }
                                }
                            },
                            enabled = !saving && lat != null && lng != null,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE11D48)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                        ) {
                            if (saving) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                            } else {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("保存到云端地图", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                } else {
                    // BATCH IMPORT MODE
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, Color(0xFFEAECEF))
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(9.dp)
                            ) {
                                HasutabiSoftField(
                                    value = batchRaw,
                                    onValueChange = { batchRaw = it },
                                    label = "每行一个地点（支持 店名 | 简介）",
                                    placeholder = "金沢おでん 赤玉 本店 | 成员探店同款\nひがし茶屋街 箔一 | 金箔冰淇淋",
                                    singleLine = false,
                                    minHeightDp = 88
                                )
                                Button(
                                    onClick = {
                                        val lines = batchRaw.lines().map { it.trim() }.filter { it.isNotBlank() }
                                        if (lines.isEmpty()) {
                                            Toast.makeText(context, "请先粘贴至少一行地点名称", Toast.LENGTH_SHORT).show()
                                            return@Button
                                        }
                                        val initial = lines.mapIndexed { idx, line ->
                                            val parts = line.split("|", "｜", "\t").map { it.trim() }
                                            AndroidBatchDraft(
                                                key = "ab-${System.currentTimeMillis()}-$idx",
                                                rawQuery = parts.firstOrNull().orEmpty(),
                                                nameZh = parts.firstOrNull().orEmpty(),
                                                description = if (parts.size >= 2) parts.drop(1).joinToString(" · ") else "",
                                                loading = true
                                            )
                                        }
                                        batchItems = initial
                                        batchMatching = true
                                        scope.launch {
                                            val hint = currentRegionHint()
                                            for (item in initial) {
                                                val res = repository.searchGooglePlacesWithAutoRefresh(item.rawQuery, hint, 3)
                                                batchItems = batchItems.map { cur ->
                                                    if (cur.key != item.key) cur
                                                    else res.fold(
                                                        onSuccess = { list ->
                                                            val top = list.firstOrNull()
                                                            if (top != null) {
                                                                cur.copy(
                                                                    nameJa = top.displayName.ifBlank { cur.rawQuery },
                                                                    lat = top.lat,
                                                                    lng = top.lng,
                                                                    address = top.formattedAddress,
                                                                    hours = top.hours,
                                                                    closedDays = normalizeClosedDaysForAndroid(top.closedDays),
                                                                    candidates = list,
                                                                    loading = false,
                                                                    error = null
                                                                )
                                                            } else {
                                                                cur.copy(loading = false, error = "未找到匹配")
                                                            }
                                                        },
                                                        onFailure = { e ->
                                                            cur.copy(loading = false, error = e.message ?: "匹配失败")
                                                        }
                                                    )
                                                }
                                            }
                                            batchMatching = false
                                        }
                                    },
                                    enabled = !batchMatching,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F172A)),
                                    contentPadding = PaddingValues(vertical = 11.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    if (batchMatching) {
                                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
                                        Spacer(Modifier.width(6.dp))
                                        Text("正在逐条匹配 Google 地图…", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                                    } else {
                                        Text("一键批量匹配 Google 地图", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        if (batchItems.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = Color.White,
                                border = BorderStroke(1.dp, Color(0xFFEAECEF)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 260.dp)
                            ) {
                                LazyColumn(modifier = Modifier.fillMaxWidth()) {
                                    items(batchItems, key = { it.key }) { item ->
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = item.nameZh,
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color(0xFF0F172A)
                                                    )
                                                    Text(
                                                        text = when {
                                                            item.loading -> "正在匹配…"
                                                            item.error != null -> item.error
                                                            else -> "${item.nameJa} · ${item.address}"
                                                        },
                                                        fontSize = 10.5.sp,
                                                        color = if (item.error != null) Color(0xFFDC2626) else Color(0xFF64748B),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                IconButton(
                                                    onClick = { batchItems = batchItems.filterNot { it.key == item.key } },
                                                    modifier = Modifier.size(28.dp)
                                                ) {
                                                    Icon(
                                                        Icons.Default.DeleteOutline,
                                                        contentDescription = "移除",
                                                        tint = Color(0xFF94A3B8),
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                            HasutabiSoftField(
                                                value = item.description,
                                                onValueChange = { v ->
                                                    batchItems = batchItems.map {
                                                        if (it.key == item.key) it.copy(description = v) else it
                                                    }
                                                },
                                                placeholder = "编辑此地点简介…",
                                                minHeightDp = 36
                                            )
                                        }
                                        HorizontalDivider(
                                            thickness = 0.5.dp,
                                            color = Color(0xFFF1F5F9),
                                            modifier = Modifier.padding(horizontal = 12.dp)
                                        )
                                    }
                                }
                            }

                            val readyCount = batchItems.count { it.lat != null && it.lng != null }
                            Button(
                                onClick = {
                                    val ready = batchItems.filter { it.lat != null && it.lng != null }
                                    if (ready.isEmpty()) return@Button
                                    batchSaving = true
                                    scope.launch {
                                        val created = mutableListOf<Spot>()
                                        for (it in ready) {
                                            repository.createCustomSpotWithAutoRefresh(
                                                nameZh = it.nameZh,
                                                nameJa = it.nameJa.ifBlank { it.nameZh },
                                                sourceTag = selectedCategory,
                                                regionId = selectedRegionId,
                                                lat = it.lat!!,
                                                lng = it.lng!!,
                                                description = it.description,
                                                hours = it.hours,
                                                closedDays = it.closedDays
                                            ).onSuccess { spot -> created.add(spot) }
                                        }
                                        batchSaving = false
                                        if (created.isNotEmpty()) {
                                            Toast.makeText(context, "已批量导入 ${created.size} 处地点！", Toast.LENGTH_SHORT).show()
                                            onSpotsCreated(created)
                                        } else {
                                            Toast.makeText(context, "批量保存失败", Toast.LENGTH_LONG).show()
                                        }
                                    }
                                },
                                enabled = !batchSaving && !batchMatching && readyCount > 0,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE11D48)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(46.dp)
                            ) {
                                if (batchSaving) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                                } else {
                                    Text("批量入库 ($readyCount 处)", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private val ANDROID_PLACE_TYPE_OPTIONS: List<Pair<String, String>> = listOf(
    "spot" to "📍 景点/地标",
    "station" to "🚉 车站/机场",
    "meal" to "🍜 餐饮",
    "cafe" to "☕ 咖啡/茶屋",
    "dessert" to "🍰 甜点",
    "drink" to "🧋 饮品",
    "snack" to "🍢 小吃",
    "shop" to "🛍️ 商店",
    "experience" to "🎨 体验",
    "game" to "🎮 游戏",
    "passby" to "📸 路过/机位"
)

data class EditedSpotPayload(
    val nameZh: String,
    val nameJa: String,
    val sourceTag: String,
    val regionId: String,
    val placeType: String,
    val description: String,
    val hours: String,
    val closedDays: List<String>,
    val status: String,
    val lat: Double?,
    val lng: Double?
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditSpotSheet(
    spot: Spot,
    repository: PilgrimageRepository,
    categories: List<CategoryConfig>,
    regions: List<RegionConfig>,
    onDismiss: () -> Unit,
    onSave: (EditedSpotPayload) -> Unit,
    onDeleteCustom: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val cleanInitZh = remember(spot.id) { spot.nameZh.replace(Regex("\\s*[\\r\\n]+\\s*"), " ").trim() }
    val cleanInitJa = remember(spot.id) { spot.nameJa.replace(Regex("\\s*[\\r\\n]+\\s*"), " ").trim() }

    var nameZhDraft by remember(spot.id) { mutableStateOf(cleanInitZh) }
    var nameJaDraft by remember(spot.id) { mutableStateOf(cleanInitJa) }
    var sourceTagDraft by remember(spot.id) { mutableStateOf(spot.sourceTag) }
    var regionIdDraft by remember(spot.id) { mutableStateOf(spot.regionId.ifBlank { "kanazawa" }) }
    var placeTypeDraft by remember(spot.id) { mutableStateOf(spot.placeType.ifBlank { "spot" }) }
    var descDraft by remember(spot.id) { mutableStateOf(spot.description) }
    var hoursDraft by remember(spot.id) { mutableStateOf(spot.hours.orEmpty()) }
    var closedDaysDraft by remember(spot.id) { mutableStateOf(normalizeClosedDaysForAndroid(spot.closedDays)) }
    var statusDraft by remember(spot.id) { mutableStateOf(spot.status.ifBlank { "open" }) }

    var newLat by remember(spot.id) { mutableStateOf<Double?>(null) }
    var newLng by remember(spot.id) { mutableStateOf<Double?>(null) }
    var coordPaste by remember(spot.id) { mutableStateOf("") }

    var googleQuery by remember(spot.id) { mutableStateOf(cleanInitJa.ifBlank { cleanInitZh }) }
    var noRegionLimit by remember(spot.id) { mutableStateOf(spot.regionId != "kanazawa") }
    var syncPlaceFields by remember(spot.id) { mutableStateOf(true) }
    var searching by remember(spot.id) { mutableStateOf(false) }
    var searchError by remember(spot.id) { mutableStateOf<String?>(null) }
    var candidates by remember(spot.id) { mutableStateOf<List<GooglePlaceCandidate>>(emptyList()) }
    var confirmDelete by remember(spot.id) { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFFF6F5F2),
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "编辑点位资料与定位",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF0F172A)
                    )
                    Text(
                        text = if (spot.id.startsWith("custom-")) "自定义点位 · 全字段云端同步" else "内置巡礼点 · 云端覆盖全站同步",
                        fontSize = 11.5.sp,
                        color = Color(0xFF64748B)
                    )
                }
                if (spot.id.startsWith("custom-") && onDeleteCustom != null) {
                    if (confirmDelete) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                onClick = { onDeleteCustom() },
                                shape = RoundedCornerShape(999.dp),
                                color = Color(0xFFDC2626)
                            ) {
                                Text(
                                    text = "确认删除",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                            Surface(
                                onClick = { confirmDelete = false },
                                shape = RoundedCornerShape(999.dp),
                                color = Color.White,
                                border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                            ) {
                                Text(
                                    text = "取消",
                                    fontSize = 11.sp,
                                    color = Color(0xFF64748B),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                )
                            }
                        }
                    } else {
                        Surface(
                            onClick = { confirmDelete = true },
                            shape = RoundedCornerShape(999.dp),
                            color = Color(0xFFFEF2F2),
                            border = BorderStroke(1.dp, Color(0xFFFECACA))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                            ) {
                                Icon(
                                    Icons.Default.DeleteOutline,
                                    contentDescription = "删除",
                                    tint = Color(0xFFDC2626),
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "删除",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFFDC2626)
                                )
                            }
                        }
                    }
                }
            }

            // Card 1: Google Maps Re-Search & Coordinate Calibration
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color.White,
                border = BorderStroke(1.dp, Color(0xFFEAECEF)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Google 地图重新检索纠偏",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )
                        Surface(
                            onClick = { noRegionLimit = !noRegionLimit },
                            shape = RoundedCornerShape(999.dp),
                            color = if (noRegionLimit) Color(0xFFFFFBEB) else Color(0xFFF8FAFC),
                            border = BorderStroke(
                                1.dp,
                                if (noRegionLimit) Color(0xFFFDE68A) else Color(0xFFE2E8F0)
                            )
                        ) {
                            Text(
                                text = if (noRegionLimit) "全日本不限区" else "限定当前地区",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (noRegionLimit) Color(0xFFB45309) else Color(0xFF475569),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HasutabiSoftField(
                            value = googleQuery,
                            onValueChange = { googleQuery = it.replace("\n", "") },
                            placeholder = "修改店名 / 日语名 / 地址重搜…",
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                val q = googleQuery.trim().ifBlank { nameJaDraft.trim().ifBlank { nameZhDraft.trim() } }
                                if (q.isBlank()) return@Button
                                searching = true
                                searchError = null
                                scope.launch {
                                    val hint = if (noRegionLimit) "" else {
                                        if (regionIdDraft == "kanazawa") "金沢"
                                        else regions.find { it.id == regionIdDraft }?.name ?: ""
                                    }
                                    val res = repository.searchGooglePlacesWithAutoRefresh(q, hint, 5)
                                    searching = false
                                    res.onSuccess { list ->
                                        candidates = list
                                        if (list.isEmpty()) searchError = "未找到匹配候选，可切换「全日本不限区」或换关键词"
                                    }.onFailure { err ->
                                        candidates = emptyList()
                                        searchError = err.message ?: "Google 检索失败"
                                    }
                                }
                            },
                            enabled = !searching,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE11D48)),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                            modifier = Modifier.height(40.dp)
                        ) {
                            if (searching) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = Color.White
                                )
                            } else {
                                Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("检索", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { syncPlaceFields = !syncPlaceFields },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = if (syncPlaceFields) Color(0xFFE11D48) else Color(0xFFCBD5E1),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "点选候选时同时覆盖日语原名、营业时间与定休日",
                            fontSize = 11.sp,
                            color = Color(0xFF475569)
                        )
                    }

                    if (!searchError.isNullOrBlank()) {
                        Text(text = searchError!!, fontSize = 11.sp, color = Color(0xFFDC2626))
                    }

                    if (candidates.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            candidates.forEachIndexed { idx, c ->
                                val picked = newLat != null && newLng != null &&
                                    kotlin.math.abs(newLat!! - c.lat) < 1e-5 &&
                                    kotlin.math.abs(newLng!! - c.lng) < 1e-5
                                Surface(
                                    onClick = {
                                        newLat = c.lat
                                        newLng = c.lng
                                        if (syncPlaceFields) {
                                            if (c.displayName.isNotBlank()) nameJaDraft = c.displayName
                                            if (c.hours.isNotBlank()) hoursDraft = c.hours
                                            val mapped = normalizeClosedDaysForAndroid(c.closedDays)
                                            if (mapped.isNotEmpty()) closedDaysDraft = mapped
                                        }
                                        Toast.makeText(context, "已选中候选 ${idx + 1}：${c.displayName}", Toast.LENGTH_SHORT).show()
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (picked) Color(0xFFFFF1F2) else Color(0xFFF8FAFC),
                                    border = BorderStroke(
                                        1.dp,
                                        if (picked) Color(0xFFE11D48) else Color(0xFFE2E8F0)
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${idx + 1}. ${c.displayName.ifBlank { "未命名地点" }}",
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF0F172A),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = c.formattedAddress.ifBlank {
                                                    String.format("%.5f, %.5f", c.lat, c.lng)
                                                },
                                                fontSize = 10.5.sp,
                                                color = Color(0xFF64748B),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (c.hours.isNotBlank()) {
                                                Text(
                                                    text = c.hours,
                                                    fontSize = 10.sp,
                                                    color = Color(0xFF059669),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                        IconButton(
                                            onClick = {
                                                val safeName = c.displayName.replace("/", " ").replace(Regex("\\s+"), " ").trim()
                                                val geoIntent = Intent(
                                                    Intent.ACTION_VIEW,
                                                    Uri.parse("geo:${c.lat},${c.lng}?q=${Uri.encode(c.displayName)}")
                                                ).apply { setPackage("com.google.android.apps.maps") }
                                                if (geoIntent.resolveActivity(context.packageManager) != null) {
                                                    context.startActivity(geoIntent)
                                                } else {
                                                    val uri = Uri.parse(
                                                        "https://www.google.com/maps/search/${Uri.encode(safeName)}/@${c.lat},${c.lng},17z"
                                                    )
                                                    context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                                                }
                                            },
                                            modifier = Modifier.size(30.dp)
                                        ) {
                                            Icon(
                                                Icons.Default.OpenInNew,
                                                contentDescription = "Google 核对",
                                                tint = Color(0xFF64748B),
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Manual coordinate / Google Maps URL paste
                    HasutabiSoftField(
                        value = coordPaste,
                        onValueChange = { raw ->
                            coordPaste = raw.replace("\n", "")
                            val parsed = parseAndroidCoordsInput(raw)
                            if (parsed != null) {
                                newLat = parsed.first
                                newLng = parsed.second
                            }
                        },
                        label = "手动粘贴经纬度或 Google 地图链接（可选）",
                        placeholder = "当前：${String.format("%.5f, %.5f", newLat ?: spot.lat, newLng ?: spot.lng)}"
                    )
                    if (newLat != null && newLng != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "待保存新坐标：${String.format("%.6f, %.6f", newLat, newLng)}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF059669)
                            )
                            Text(
                                text = "撤销改坐标",
                                fontSize = 11.sp,
                                color = Color(0xFF64748B),
                                modifier = Modifier.clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    newLat = null
                                    newLng = null
                                    coordPaste = ""
                                }
                            )
                        }
                    }
                }
            }

            // Card 2: Full Metadata Fields
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color.White,
                border = BorderStroke(1.dp, Color(0xFFEAECEF)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HasutabiSoftField(
                        value = nameZhDraft,
                        onValueChange = { raw ->
                            val lines = raw.lines().map { it.trim() }.filter { it.isNotBlank() }
                            if (lines.size >= 2) {
                                nameZhDraft = lines[0]
                                nameJaDraft = lines[1]
                            } else {
                                nameZhDraft = raw.replace("\n", "")
                            }
                        },
                        label = "中文名称（支持粘贴双行自动拆分）",
                        placeholder = "输入中文名称"
                    )
                    HasutabiSoftField(
                        value = nameJaDraft,
                        onValueChange = { nameJaDraft = it.replace("\n", "") },
                        label = "日语原名",
                        placeholder = "输入日语原名"
                    )

                    // Category chips
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(
                            text = "所属分类",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF64748B)
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(categories, key = { it.id }) { cat ->
                                val active = sourceTagDraft == cat.id
                                Surface(
                                    onClick = { sourceTagDraft = cat.id },
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (active) Color(0xFF0F172A) else Color(0xFFF8FAFC),
                                    border = BorderStroke(
                                        1.dp,
                                        if (active) Color(0xFF0F172A) else Color(0xFFE2E8F0)
                                    )
                                ) {
                                    Text(
                                        text = cat.label,
                                        fontSize = 11.5.sp,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        color = if (active) Color.White else Color(0xFF475569),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Region chips
                    if (regions.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text(
                                text = "所属地区",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF64748B)
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(regions, key = { it.id }) { reg ->
                                    val active = regionIdDraft == reg.id
                                    Surface(
                                        onClick = { regionIdDraft = reg.id },
                                        shape = RoundedCornerShape(999.dp),
                                        color = if (active) Color(0xFF0F172A) else Color(0xFFF8FAFC),
                                        border = BorderStroke(
                                            1.dp,
                                            if (active) Color(0xFF0F172A) else Color(0xFFE2E8F0)
                                        )
                                    ) {
                                        Text(
                                            text = reg.name,
                                            fontSize = 11.5.sp,
                                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                            color = if (active) Color.White else Color(0xFF475569),
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Place type chips (车站/机场、景点、餐饮等 11 类)
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(
                            text = "场所类型",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF64748B)
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(ANDROID_PLACE_TYPE_OPTIONS, key = { it.first }) { (code, label) ->
                                val active = placeTypeDraft == code
                                Surface(
                                    onClick = { placeTypeDraft = code },
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (active) Color(0xFF0F172A) else Color(0xFFF8FAFC),
                                    border = BorderStroke(
                                        1.dp,
                                        if (active) Color(0xFF0F172A) else Color(0xFFE2E8F0)
                                    )
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 11.5.sp,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        color = if (active) Color.White else Color(0xFF475569),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Status chips
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(
                            text = "营业 / 巡礼状态",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF64748B)
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(ANDROID_STATUS_OPTIONS, key = { it.first }) { (code, label) ->
                                val active = statusDraft == code
                                Surface(
                                    onClick = { statusDraft = code },
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (active) Color(0xFFE11D48) else Color(0xFFF8FAFC),
                                    border = BorderStroke(
                                        1.dp,
                                        if (active) Color(0xFFE11D48) else Color(0xFFE2E8F0)
                                    )
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 11.5.sp,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        color = if (active) Color.White else Color(0xFF475569),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }

                    HasutabiSoftField(
                        value = descDraft,
                        onValueChange = { descDraft = it },
                        label = "出处简介 / 巡礼备注",
                        placeholder = "填写活动记录、卡面出处、机位或备注…",
                        singleLine = false,
                        minHeightDp = 82
                    )
                    HasutabiSoftField(
                        value = hoursDraft,
                        onValueChange = { hoursDraft = it.replace("\n", "") },
                        label = "营业时间（可选）",
                        placeholder = "例如：10:00-18:00"
                    )
                    ClosedDaysSelectorRow(
                        selectedDays = closedDaysDraft,
                        onToggleDay = { code ->
                            closedDaysDraft = if (closedDaysDraft.contains(code)) {
                                closedDaysDraft - code
                            } else {
                                closedDaysDraft + code
                            }
                        }
                    )
                }
            }

            Button(
                onClick = {
                    onSave(
                        EditedSpotPayload(
                            nameZh = nameZhDraft.trim(),
                            nameJa = nameJaDraft.trim(),
                            sourceTag = sourceTagDraft,
                            regionId = regionIdDraft,
                            placeType = placeTypeDraft,
                            description = descDraft.trim(),
                            hours = hoursDraft.trim(),
                            closedDays = closedDaysDraft,
                            status = statusDraft,
                            lat = newLat,
                            lng = newLng
                        )
                    )
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE11D48)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
            ) {
                Text("保存并全站云端同步", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
