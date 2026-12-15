package com.chikachi.hasunosora.pilgrimage.ui

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.core.content.pm.PackageInfoCompat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chikachi.hasunosora.pilgrimage.data.AppVersionInfo
import com.chikachi.hasunosora.pilgrimage.data.AuthSession
import com.chikachi.hasunosora.pilgrimage.data.LocalProfile
import com.chikachi.hasunosora.pilgrimage.data.SpotEditLogItem
import com.chikachi.hasunosora.pilgrimage.model.CategoryConfig
import com.chikachi.hasunosora.pilgrimage.model.Spot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.net.URL
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileTabScreen(
    profile: LocalProfile,
    authSession: AuthSession?,
    adminRole: String?,
    collabRequestStatus: String?,
    localePref: String,
    strings: AppStrings,
    allSpots: List<Spot>,
    categories: List<CategoryConfig>,
    checkedIds: Set<String>,
    favoriteIds: Set<String>,
    onChangeLocale: (String) -> Unit,
    onSaveProfile: (nickname: String, handle: String, avatarUrl: String) -> Unit,
    onPickAvatarUri: (Uri) -> Unit,
    uploadingAvatar: Boolean,
    onApplyCollaborator: (String) -> Unit,
    onLoadGlobalEditLogs: suspend () -> List<SpotEditLogItem>,
    onCheckUpdate: suspend () -> Result<AppVersionInfo>,
    onShowUpdateDialog: (AppVersionInfo) -> Unit,
    onJumpToSpotId: (String) -> Unit,
    onGoogleLogin: () -> Unit,
    onEmailMagicLink: (String) -> Unit,
    onSyncNow: () -> Unit,
    onSignOut: () -> Unit,
    onJumpToCategoryOnMap: (String) -> Unit,
    onGoKanazawaMap: () -> Unit,
    onCheckTodayClosedOnMap: (String) -> Unit
) {
    var editingProfile by remember { mutableStateOf(false) }
    var draftName by remember(profile.nickname) { mutableStateOf(profile.nickname) }
    var draftHandle by remember(profile.handle) { mutableStateOf(profile.handle) }
    var draftAvatar by remember(profile.avatarUrl) { mutableStateOf(profile.avatarUrl) }
    var showEmailDialog by remember { mutableStateOf(false) }
    var emailDraft by remember { mutableStateOf("") }
    var showApplyCollabDialog by remember { mutableStateOf(false) }
    var collabReasonDraft by remember { mutableStateOf("") }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var settingsSubPage by remember { mutableStateOf(0) } // 0 = main settings, 1 = global edit logs
    var globalLogs by remember { mutableStateOf<List<SpotEditLogItem>>(emptyList()) }
    var loadingGlobalLogs by remember { mutableStateOf(false) }
    var showClosedSpotsSheet by remember { mutableStateOf(false) }
    var closedSheetDayCode by remember { mutableStateOf("") }

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val (installedVersionName, installedVersionCode) = remember {
        runCatching {
            val info = context.packageManager.getPackageInfo(context.packageName, 0)
            (info.versionName ?: "1.0.0") to PackageInfoCompat.getLongVersionCode(info).toInt()
        }.getOrDefault("1.0.0" to 1)
    }
    var checkingUpdate by remember { mutableStateOf(false) }
    var latestVersionInfo by remember { mutableStateOf<AppVersionInfo?>(null) }
    var updateCheckError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(showSettingsSheet, settingsSubPage) {
        if (showSettingsSheet && settingsSubPage == 1) {
            loadingGlobalLogs = true
            globalLogs = runCatching { onLoadGlobalEditLogs() }.getOrDefault(emptyList())
            loadingGlobalLogs = false
        }
    }

    val effectiveAvatarUrl = profile.avatarUrl.ifBlank { authSession?.googleAvatarUrl ?: "" }
    var avatarBitmap by remember { mutableStateOf<ImageBitmap?>(null) }
    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onPickAvatarUri(uri)
        }
    }

    LaunchedEffect(effectiveAvatarUrl) {
        if (effectiveAvatarUrl.isBlank()) {
            avatarBitmap = null
            return@LaunchedEffect
        }
        avatarBitmap = withContext(Dispatchers.IO) {
            runCatching {
                if (effectiveAvatarUrl.startsWith("file://")) {
                    val f = File(effectiveAvatarUrl.removePrefix("file://"))
                    if (f.exists()) BitmapFactory.decodeFile(f.absolutePath)?.asImageBitmap() else null
                } else {
                    URL(effectiveAvatarUrl).openStream().use { stream ->
                        BitmapFactory.decodeStream(stream)?.asImageBitmap()
                    }
                }
            }.getOrNull()
        }
    }

    val unlockedCategoriesCount = remember(allSpots, checkedIds, categories) {
        categories.count { cat ->
            allSpots.any { it.sourceTag == cat.id && checkedIds.contains(it.id) }
        }
    }

    val totalProgress = remember(allSpots, checkedIds) {
        if (allSpots.isEmpty()) 0f else checkedIds.size.toFloat() / allSpots.size
    }

    val todayCode = remember {
        when (Calendar.getInstance().get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> "Mon"
            Calendar.TUESDAY -> "Tue"
            Calendar.WEDNESDAY -> "Wed"
            Calendar.THURSDAY -> "Thu"
            Calendar.FRIDAY -> "Fri"
            Calendar.SATURDAY -> "Sat"
            else -> "Sun"
        }
    }
    val todayLabel = remember(todayCode) {
        WEEKDAY_OPTIONS.find { it.first == todayCode }?.second ?: "今日"
    }
    val closedTodayCount = remember(allSpots, todayCode) {
        allSpots.count { it.regionId == "kanazawa" && it.closedDays.contains(todayCode) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF7F7F5))
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(bottom = 115.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top-right Settings Gear Entrance (matching clean minimalist Profile layout)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    settingsSubPage = 0
                    showSettingsSheet = true
                }
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "设置与修改日志",
                    tint = Color(0xFF0F172A),
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        // Profile Header (Avatar + Nickname + Custom ID)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(68.dp)
                    .clickable(enabled = !uploadingAvatar) {
                        avatarPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
            ) {
                val isAdmin = adminRole != null
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .then(
                            if (isAdmin) {
                                Modifier.border(
                                    width = 2.5.dp,
                                    brush = Brush.sweepGradient(
                                        listOf(
                                            Color(0xFFE11D48),
                                            Color(0xFFF59E0B),
                                            Color(0xFFEC4899),
                                            Color(0xFF8B5CF6),
                                            Color(0xFFE11D48)
                                        )
                                    ),
                                    shape = CircleShape
                                )
                            } else {
                                Modifier.border(2.dp, Color.White, CircleShape)
                            }
                        )
                        .padding(if (isAdmin) 2.5.dp else 0.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFFE11D48), Color(0xFFFB7185))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    val bmp = avatarBitmap
                    if (bmp != null) {
                        Image(
                            bitmap = bmp,
                            contentDescription = "用户头像",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(
                            text = "蓮",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(1.dp, Color(0xFFE2E8F0), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = "修改头像",
                        tint = Color(0xFF475569),
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable {
                        draftName = profile.nickname
                        draftHandle = profile.handle
                        draftAvatar = effectiveAvatarUrl
                        editingProfile = true
                    }
                ) {
                    Text(
                        text = profile.nickname,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                    if (adminRole != null) {
                        Spacer(Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFFBE123C), Color(0xFFE11D48), Color(0xFFD97706))
                                    )
                                )
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (adminRole == "owner") strings.devBadge else strings.editorBadge,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "编辑资料",
                        tint = Color(0xFF94A3B8),
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (profile.handle.isNotBlank()) "ID @${profile.handle}" else "点击设置个人 ID 与头像",
                    fontSize = 12.sp,
                    color = Color(0xFF64748B)
                )
            }
        }

        // Bold Stats Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(26.dp)
        ) {
            StatNumberItem(value = checkedIds.size.toString(), label = strings.statChecked)
            StatNumberItem(value = favoriteIds.size.toString(), label = strings.statFavorites)
            StatNumberItem(value = "$unlockedCategoriesCount/${categories.size}", label = strings.statCategories)
        }

        // Dual Quick-Tool Cards (Clean StageLog-style minimalist Profile)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onGoKanazawaMap() },
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                shadowElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(strings.kanazawaMapCardTitle, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                        Spacer(Modifier.height(2.dp))
                        Text("${allSpots.size}", fontSize = 11.sp, color = Color(0xFF64748B))
                    }
                    Icon(
                        imageVector = Icons.Default.Explore,
                        contentDescription = null,
                        tint = Color(0xFFE11D48),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clickable {
                        closedSheetDayCode = todayCode
                        showClosedSpotsSheet = true
                    },
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                shadowElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(strings.closedLookupTitle, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                        Spacer(Modifier.height(2.dp))
                        Text("${strings.weekdays[todayCode] ?: todayLabel} · $closedTodayCount", fontSize = 11.sp, color = Color(0xFFD97706))
                    }
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = null,
                        tint = Color(0xFFD97706),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        // Main Card: Check-in Progress by Source Category (Replaces Japan Footprint Unlock)
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color.White,
            shadowElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(strings.categoryProgressTitle, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                        Text(strings.categoryProgressHint, fontSize = 11.sp, color = Color(0xFF94A3B8))
                    }
                    Text(
                        text = "${(totalProgress * 100).toInt()}%",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFE11D48)
                    )
                }

                // Overall Progress Bar
                LinearProgressIndicator(
                    progress = { totalProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = Color(0xFFE11D48),
                    trackColor = Color(0xFFFFE4E6)
                )

                // 9 Source Categories Breakdown
                categories.forEach { cat ->
                    val total = allSpots.count { it.sourceTag == cat.id }
                    val done = allSpots.count { it.sourceTag == cat.id && checkedIds.contains(it.id) }
                    val progress = if (total > 0) done.toFloat() / total else 0f
                    val color = try {
                        Color(android.graphics.Color.parseColor(cat.color))
                    } catch (_: Exception) {
                        Color(0xFFE11D48)
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onJumpToCategoryOnMap(cat.id) }
                            .padding(vertical = 5.dp, horizontal = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(color),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = cat.short,
                                fontSize = if (cat.short.length > 1) 8.sp else 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        Spacer(Modifier.width(10.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = cat.label,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF1E293B)
                                )
                                Text(
                                    text = "$done / $total",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF64748B)
                                )
                            }
                            Spacer(Modifier.height(5.dp))
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(999.dp)),
                                color = color,
                                trackColor = Color(0xFFF1F5F9)
                            )
                        }

                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = Color(0xFFCBD5E1),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

    }

    // Closed-Days Quick Lookup Sheet (Lists all non-operating spots with direct right-side Jump button)
    if (showClosedSpotsSheet) {
        val activeDay = closedSheetDayCode.ifBlank { todayCode }
        val activeDayLabel = WEEKDAY_OPTIONS.find { it.first == activeDay }?.second ?: todayLabel
        val catMap = remember(categories) { categories.associateBy { it.id } }
        val closedList = remember(allSpots, activeDay) {
            allSpots.filter { it.regionId == "kanazawa" && it.closedDays.contains(activeDay) }
        }
        val closedSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

        ModalBottomSheet(
            onDismissRequest = { showClosedSpotsSheet = false },
            sheetState = closedSheetState,
            containerColor = Color.White,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = strings.closedLookupTitle,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )
                        Text(
                            text = "${strings.weekdays[activeDay] ?: activeDayLabel} · ${closedList.size}",
                            fontSize = 12.sp,
                            color = Color(0xFFD97706),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color(0xFFFFF1F2),
                        modifier = Modifier
                            .border(1.dp, Color(0xFFFECDD3), RoundedCornerShape(999.dp))
                            .clickable {
                                showClosedSpotsSheet = false
                                onCheckTodayClosedOnMap(activeDay)
                            }
                    ) {
                        Text(
                            text = strings.highlightOnMapBtn,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFBE123C),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                // Weekday filter strip (Mon..Sun, defaults to today)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(WEEKDAY_OPTIONS, key = { it.first }) { (code, label) ->
                        val selected = code == activeDay
                        val isToday = code == todayCode
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (selected) Color(0xFFE11D48) else Color(0xFFF8FAFC),
                            modifier = Modifier
                                .border(
                                    1.dp,
                                    if (selected) Color(0xFFE11D48) else Color(0xFFE2E8F0),
                                    RoundedCornerShape(999.dp)
                                )
                                .clickable { closedSheetDayCode = code }
                        ) {
                            Text(
                                text = if (isToday) "$label·今日" else label,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) Color.White else Color(0xFF334155),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                if (closedList.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${activeDayLabel}金泽所有收录点位均正常营业！",
                            fontSize = 13.sp,
                            color = Color(0xFF10B981),
                            fontWeight = FontWeight.Medium
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        closedList.forEach { spot ->
                            val cat = catMap[spot.sourceTag]
                            val catColor = runCatching {
                                Color(android.graphics.Color.parseColor(cat?.color ?: "#E11D48"))
                            }.getOrDefault(Color(0xFFE11D48))
                            val closedDaysText = spot.closedDays.joinToString("、") { c ->
                                WEEKDAY_OPTIONS.find { it.first == c }?.second ?: c
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFFF8FAFC),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(14.dp))
                                    .clickable {
                                        showClosedSpotsSheet = false
                                        onJumpToSpotId(spot.id)
                                    }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 11.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(CircleShape)
                                            .background(catColor),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = cat?.short ?: "休",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (spot.sourceTag == "activity" || spot.sourceTag == "other") {
                                                Color(0xFF291C07)
                                            } else {
                                                Color.White
                                            }
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = spot.nameZh.ifBlank { spot.nameJa },
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF0F172A)
                                        )
                                        if (spot.nameJa.isNotBlank() && spot.nameJa != spot.nameZh) {
                                            Text(
                                                text = spot.nameJa,
                                                fontSize = 11.sp,
                                                color = Color(0xFF64748B)
                                            )
                                        }
                                        Text(
                                            text = buildString {
                                                append("定休：$closedDaysText")
                                                if (!spot.hours.isNullOrBlank()) {
                                                    append(" · ${spot.hours}")
                                                }
                                            },
                                            fontSize = 11.sp,
                                            color = Color(0xFFD97706)
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = Color.White,
                                        modifier = Modifier
                                            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(999.dp))
                                            .clickable {
                                                showClosedSpotsSheet = false
                                                onJumpToSpotId(spot.id)
                                            }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = strings.jumpLocateBtn,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color(0xFFE11D48)
                                            )
                                            Icon(
                                                imageVector = Icons.Default.ChevronRight,
                                                contentDescription = "跳转定位",
                                                tint = Color(0xFFE11D48),
                                                modifier = Modifier.size(14.dp)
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
    }

    // Unified Pure-White Settings BottomSheet (Top-Right Gear Entrance: Language + Edit Logs + Collaborator + Offline Pack)
    if (showSettingsSheet) {
        val settingsSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showSettingsSheet = false },
            sheetState = settingsSheetState,
            containerColor = Color.White,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            if (settingsSubPage == 1) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp)
                        .padding(bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(
                            onClick = { settingsSubPage = 0 },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = "返回设置",
                                tint = Color(0xFF0F172A)
                            )
                        }
                        Text(
                            text = strings.globalEditLogsTitle,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )
                    }
                    if (loadingGlobalLogs) {
                        Text(
                            text = strings.loadingLogs,
                            fontSize = 13.sp,
                            color = Color(0xFF94A3B8),
                            modifier = Modifier.padding(vertical = 24.dp)
                        )
                    } else if (globalLogs.isEmpty()) {
                        Text(
                            text = strings.emptyGlobalLogs,
                            fontSize = 13.sp,
                            color = Color(0xFF94A3B8),
                            modifier = Modifier.padding(vertical = 24.dp)
                        )
                    } else {
                        globalLogs.forEach { log ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFFF8FAFC),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(14.dp))
                                    .clickable {
                                        showSettingsSheet = false
                                        if (log.spotId.isNotBlank()) onJumpToSpotId(log.spotId)
                                    }
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = log.spotName.ifBlank { log.spotId },
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF0F172A),
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = log.createdAt.take(16).replace("T", " "),
                                            fontSize = 10.sp,
                                            color = Color(0xFF94A3B8)
                                        )
                                    }
                                    Text(
                                        text = "${log.actorName.ifBlank { log.actorEmail.ifBlank { "协作者" } }} · ${log.summary}",
                                        fontSize = 12.sp,
                                        color = Color(0xFF475569)
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp)
                        .padding(bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = strings.systemSettingsTitle,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )

                    // SUPABASE Cloud Sync Card (moved here from Profile for ultra-clean account page)
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color.White,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(18.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = strings.supabaseSyncEyebrow,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE11D48)
                            )
                            if (authSession != null) {
                                Text(
                                    text = "${strings.loggedInPrefix}${authSession.email.ifBlank { authSession.userId }}",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0F172A)
                                )
                                Text(
                                    text = strings.syncDescLoggedIn,
                                    fontSize = 12.sp,
                                    color = Color(0xFF64748B),
                                    lineHeight = 18.sp
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Button(
                                        onClick = onSyncNow,
                                        shape = RoundedCornerShape(999.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE11D48))
                                    ) {
                                        Text(strings.syncNowBtn, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            showSettingsSheet = false
                                            onSignOut()
                                        },
                                        shape = RoundedCornerShape(999.dp)
                                    ) {
                                        Text(strings.signOutBtn, fontSize = 12.sp, color = Color(0xFFE11D48))
                                    }
                                }
                            } else {
                                Text(
                                    text = strings.loginCloudTitle,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0F172A)
                                )
                                Text(
                                    text = strings.syncDescLoggedOut,
                                    fontSize = 12.sp,
                                    color = Color(0xFF64748B),
                                    lineHeight = 18.sp
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Button(
                                        onClick = {
                                            showSettingsSheet = false
                                            onGoogleLogin()
                                        },
                                        shape = RoundedCornerShape(999.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE11D48))
                                    ) {
                                        Text(strings.googleLoginBtn, fontSize = 12.sp, color = Color.White)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            showSettingsSheet = false
                                            showEmailDialog = true
                                        },
                                        shape = RoundedCornerShape(999.dp)
                                    ) {
                                        Text(strings.emailLoginBtn, fontSize = 12.sp, color = Color(0xFF0F172A))
                                    }
                                }
                            }
                        }
                    }

                    // Global Edit Logs Entry
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFF8FAFC),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(16.dp))
                            .clickable { settingsSubPage = 1 }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 13.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = null,
                                tint = Color(0xFFE11D48),
                                modifier = Modifier.size(20.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.globalEditLogsTitle,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0F172A)
                                )
                                Text(
                                    text = strings.globalEditLogsHint,
                                    fontSize = 11.sp,
                                    color = Color(0xFF64748B)
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = null,
                                tint = Color(0xFF94A3B8),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Collaborator Application Entry (for non-admin signed-in users)
                    if (authSession != null && adminRole == null) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFFF8FAFC),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(16.dp))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 13.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = strings.applyCollabTitle,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF0F172A)
                                    )
                                    Text(
                                        text = when (collabRequestStatus) {
                                            "pending" -> strings.applyCollabPending
                                            "rejected" -> strings.applyCollabRejected
                                            else -> strings.applyCollabHint
                                        },
                                        fontSize = 11.sp,
                                        color = Color(0xFF64748B)
                                    )
                                }
                                if (collabRequestStatus == "pending") {
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = Color(0xFFFEF3C7)
                                    ) {
                                        Text(
                                            text = strings.pendingBadge,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFB45309),
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                } else {
                                    Button(
                                        onClick = {
                                            showSettingsSheet = false
                                            showApplyCollabDialog = true
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE11D48))
                                    ) {
                                        Text(
                                            text = if (collabRequestStatus == "rejected") strings.reapplyBtn else strings.applyBtn,
                                            fontSize = 12.sp,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Language Switcher inside Settings
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFF8FAFC),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(16.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column {
                                Text(strings.languageTitle, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                                Text(strings.languageHint, fontSize = 11.sp, color = Color(0xFF94A3B8))
                            }
                            val langOptions = listOf(
                                "auto" to strings.followSystem,
                                "zh" to "中文",
                                "ja" to "日本語",
                                "en" to "English",
                                "ko" to "한국어"
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                langOptions.take(3).forEach { (code, label) ->
                                    val active = localePref == code
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (active) Color(0xFFFFF1F2) else Color.White,
                                        modifier = Modifier
                                            .weight(1f)
                                            .border(
                                                width = if (active) 1.5.dp else 1.dp,
                                                color = if (active) Color(0xFFE11D48) else Color(0xFFE2E8F0),
                                                shape = RoundedCornerShape(10.dp)
                                            )
                                            .clickable { onChangeLocale(code) }
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(vertical = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = label,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (active) Color(0xFFBE123C) else Color(0xFF334155)
                                            )
                                        }
                                    }
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                langOptions.drop(3).forEach { (code, label) ->
                                    val active = localePref == code
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (active) Color(0xFFFFF1F2) else Color.White,
                                        modifier = Modifier
                                            .weight(1f)
                                            .border(
                                                width = if (active) 1.5.dp else 1.dp,
                                                color = if (active) Color(0xFFE11D48) else Color(0xFFE2E8F0),
                                                shape = RoundedCornerShape(10.dp)
                                            )
                                            .clickable { onChangeLocale(code) }
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(vertical = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = label,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (active) Color(0xFFBE123C) else Color(0xFF334155)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Offline Data Info
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFF8FAFC),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(16.dp))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(strings.offlinePackTitle, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "已内置莲之空 20250903 名录全量 ${allSpots.size} 处地标、营业时间与定休日信息，无网环境也可随时查阅与打卡。",
                                fontSize = 12.sp,
                                color = Color(0xFF64748B),
                                lineHeight = 18.sp
                            )
                        }
                    }

                    // App Version & One-Tap Update Checker
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFF8FAFC),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(16.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "应用版本",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF0F172A)
                                    )
                                    Text(
                                        text = "当前版本 v$installedVersionName (Build $installedVersionCode)",
                                        fontSize = 12.sp,
                                        color = Color(0xFF64748B)
                                    )
                                }
                                OutlinedButton(
                                    enabled = !checkingUpdate,
                                    onClick = {
                                        checkingUpdate = true
                                        updateCheckError = null
                                        coroutineScope.launch {
                                            val res = onCheckUpdate()
                                            checkingUpdate = false
                                            res.onSuccess { info ->
                                                latestVersionInfo = info
                                                val hasNew = if (info.versionCode > 0) {
                                                    info.versionCode > installedVersionCode
                                                } else {
                                                    info.versionName.trim() != installedVersionName.trim()
                                                }
                                                if (hasNew) {
                                                    onShowUpdateDialog(info)
                                                }
                                            }.onFailure { err ->
                                                latestVersionInfo = null
                                                updateCheckError = err.message ?: "网络连接失败，请稍后重试"
                                            }
                                        }
                                    },
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    if (checkingUpdate) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(14.dp),
                                            strokeWidth = 2.dp,
                                            color = Color(0xFFE11D48)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text("检查中...", fontSize = 12.sp, color = Color(0xFFE11D48))
                                    } else {
                                        Text("检查更新", fontSize = 12.sp, color = Color(0xFFE11D48), fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }

                            val remote = latestVersionInfo
                            if (remote != null) {
                                val hasUpdate = if (remote.versionCode > 0) {
                                    remote.versionCode > installedVersionCode
                                } else {
                                    remote.versionName.trim() != installedVersionName.trim()
                                }
                                if (hasUpdate) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color(0xFFFFF1F2),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .border(1.dp, Color(0xFFFECDD3), RoundedCornerShape(12.dp))
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = "发现新版本 v${remote.versionName}",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFFBE123C)
                                            )
                                            if (remote.releaseNotes.isNotBlank()) {
                                                Text(
                                                    text = remote.releaseNotes,
                                                    fontSize = 11.sp,
                                                    color = Color(0xFF881337),
                                                    lineHeight = 16.sp
                                                )
                                            }
                                            Button(
                                                onClick = {
                                                    val targetUrl = remote.downloadUrl.ifBlank { remote.releasePageUrl }
                                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(targetUrl)))
                                                },
                                                shape = RoundedCornerShape(10.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE11D48)),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text("前往下载新版本", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
                                            }
                                        }
                                    }
                                } else {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color(0xFFECFDF5),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "✓ 当前已是最新版本（v$installedVersionName）",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFF047857),
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            } else if (updateCheckError != null) {
                                Text(
                                    text = "检查失败：$updateCheckError",
                                    fontSize = 11.sp,
                                    color = Color(0xFFDC2626)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showApplyCollabDialog) {
        AlertDialog(
            onDismissRequest = { showApplyCollabDialog = false },
            containerColor = Color.White,
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(
                    "申请成为图库协作者",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "主开发者审核通过后，你的账号将解锁全站巡礼点位图片上传与修改权限。",
                        fontSize = 12.sp,
                        color = Color(0xFF64748B),
                        lineHeight = 18.sp
                    )
                    OutlinedTextField(
                        value = collabReasonDraft,
                        onValueChange = { collabReasonDraft = it },
                        shape = RoundedCornerShape(12.dp),
                        minLines = 2,
                        maxLines = 4,
                        placeholder = { Text("简短说明（如：去过金泽巡礼 / 想帮忙补全准备莲与卡面截图）") }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onApplyCollaborator(collabReasonDraft.trim())
                        collabReasonDraft = ""
                        showApplyCollabDialog = false
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE11D48))
                ) {
                    Text("提交申请", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showApplyCollabDialog = false }) {
                    Text("取消", color = Color(0xFF64748B))
                }
            }
        )
    }

    if (showEmailDialog) {
        AlertDialog(
            onDismissRequest = { showEmailDialog = false },
            containerColor = Color.White,
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(
                    "邮箱一键登录",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A)
                )
            },
            text = {
                OutlinedTextField(
                    value = emailDraft,
                    onValueChange = { emailDraft = it },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    placeholder = { Text("输入你的邮箱地址") }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val trimmed = emailDraft.trim()
                        if (trimmed.isNotEmpty()) {
                            onEmailMagicLink(trimmed)
                            showEmailDialog = false
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE11D48))
                ) {
                    Text("发送登录链接", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEmailDialog = false }) {
                    Text("取消", color = Color(0xFF64748B))
                }
            }
        )
    }

    if (editingProfile) {
        AlertDialog(
            onDismissRequest = { editingProfile = false },
            containerColor = Color.White,
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(
                    strings.editProfileTitle,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = draftName,
                        onValueChange = { draftName = it },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        label = { Text(strings.nicknameLabel) }
                    )
                    OutlinedTextField(
                        value = draftHandle,
                        onValueChange = { draftHandle = it },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        label = { Text(strings.handleLabel) },
                        prefix = { Text("@") }
                    )
                    // Local photo avatar picker (replaces raw URL input)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFF8FAFC),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(14.dp))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFFEE2E2)),
                                contentAlignment = Alignment.Center
                            ) {
                                val bmp = avatarBitmap
                                if (bmp != null) {
                                    Image(
                                        bitmap = bmp,
                                        contentDescription = "当前头像",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Text("蓮", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE11D48))
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (uploadingAvatar) "…" else strings.customAvatarTitle,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF0F172A)
                                )
                                Text(
                                    text = strings.customAvatarHint,
                                    fontSize = 11.sp,
                                    color = Color(0xFF64748B)
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    avatarPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                enabled = !uploadingAvatar,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(strings.pickImageBtn, fontSize = 12.sp, color = Color(0xFFE11D48))
                            }
                        }
                    }
                    val gUrl = authSession?.googleAvatarUrl ?: ""
                    if (gUrl.isNotBlank() && effectiveAvatarUrl != gUrl) {
                        TextButton(onClick = {
                            draftAvatar = gUrl
                            onSaveProfile(draftName, draftHandle, gUrl)
                        }) {
                            Text(strings.restoreGoogleAvatar, fontSize = 12.sp, color = Color(0xFF64748B))
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveProfile(draftName, draftHandle, effectiveAvatarUrl)
                        editingProfile = false
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE11D48))
                ) {
                    Text(strings.saveBtn, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingProfile = false }) {
                    Text(strings.cancelBtn, color = Color(0xFF64748B))
                }
            }
        )
    }
}

@Composable
private fun StatNumberItem(value: String, label: String) {
    Row(verticalAlignment = Alignment.Bottom) {
        Text(
            text = value,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0F172A)
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            color = Color(0xFF64748B),
            modifier = Modifier.padding(bottom = 2.dp)
        )
    }
}
