package com.chikachi.hasunosora.pilgrimage.ui

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chikachi.hasunosora.pilgrimage.data.AdminMemberInfo
import com.chikachi.hasunosora.pilgrimage.data.AppVersionInfo
import com.chikachi.hasunosora.pilgrimage.data.AuthSession
import com.chikachi.hasunosora.pilgrimage.data.BUILTIN_CHANGELOG
import com.chikachi.hasunosora.pilgrimage.data.CollaboratorRequestInfo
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
    globalMediaOverrides: Map<String, List<String>>,
    categories: List<CategoryConfig>,
    checkedIds: Set<String>,
    favoriteIds: Set<String>,
    onChangeLocale: (String) -> Unit,
    onSaveProfile: (nickname: String, handle: String, avatarUrl: String) -> Unit,
    onPickAvatarUri: (Uri) -> Unit,
    uploadingAvatar: Boolean,
    onApplyCollaborator: (String) -> Unit,
    onLoadGlobalEditLogs: suspend () -> List<SpotEditLogItem>,
    onLoadAdminTeam: suspend () -> Result<Pair<List<AdminMemberInfo>, List<CollaboratorRequestInfo>>>,
    onAddCollaborator: suspend (email: String, note: String) -> Result<Unit>,
    onRemoveCollaborator: suspend (email: String) -> Result<Unit>,
    onApproveCollabReq: suspend (CollaboratorRequestInfo) -> Result<Unit>,
    onRejectCollabReq: suspend (String) -> Result<Unit>,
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
    var showChangelogSheet by remember { mutableStateOf(false) }

    // Admin Gallery Manager & Collaborator Team Manager sheets
    var showAdminGallerySheet by remember { mutableStateOf(false) }
    var gallerySearchQuery by remember { mutableStateOf("") }
    var galleryFilterMode by remember { mutableStateOf(0) } // 0=all, 1=uploaded, 2=missing
    var showCollabManagerSheet by remember { mutableStateOf(false) }
    var adminMembers by remember { mutableStateOf<List<AdminMemberInfo>>(emptyList()) }
    var collabRequests by remember { mutableStateOf<List<CollaboratorRequestInfo>>(emptyList()) }
    var loadingAdminTeam by remember { mutableStateOf(false) }
    var newCollabEmail by remember { mutableStateOf("") }
    var newCollabNote by remember { mutableStateOf("") }
    var adminTeamBusy by remember { mutableStateOf(false) }

    LaunchedEffect(adminRole) {
        if (adminRole == "owner") {
            onLoadAdminTeam().onSuccess { (members, reqs) ->
                adminMembers = members
                collabRequests = reqs
            }
        }
    }

    LaunchedEffect(showCollabManagerSheet) {
        if (showCollabManagerSheet && adminRole == "owner") {
            loadingAdminTeam = true
            onLoadAdminTeam().onSuccess { (members, reqs) ->
                adminMembers = members
                collabRequests = reqs
            }
            loadingAdminTeam = false
        }
    }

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
        // Top-right Admin Shortcuts (Gallery + Collaborators) & Settings Gear
        val pendingCollabCount = remember(collabRequests) {
            collabRequests.count { it.status == "pending" }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (adminRole != null) {
                Surface(
                    onClick = { showAdminGallerySheet = true },
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xFFFFF1F2),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFECDD3))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhotoLibrary,
                            contentDescription = "图库管理",
                            tint = Color(0xFFE11D48),
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "图库管理",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFBE123C)
                        )
                    }
                }
            }
            if (adminRole == "owner") {
                Surface(
                    onClick = { showCollabManagerSheet = true },
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xFFEEF2FF),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFC7D2FE))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Group,
                            contentDescription = "管理协作者",
                            tint = Color(0xFF4F46E5),
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (pendingCollabCount > 0) "协作者 ($pendingCollabCount)" else "管理协作者",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF4338CA)
                        )
                    }
                }
            }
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
                    .clip(CircleShape)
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
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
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
                onClick = { onGoKanazawaMap() },
                modifier = Modifier.weight(1f),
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
                onClick = {
                    closedSheetDayCode = todayCode
                    showClosedSpotsSheet = true
                },
                modifier = Modifier.weight(1f),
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
                        onClick = {
                            showClosedSpotsSheet = false
                            onCheckTodayClosedOnMap(activeDay)
                        },
                        shape = RoundedCornerShape(999.dp),
                        color = Color(0xFFFFF1F2),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFECDD3))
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
                                .clip(RoundedCornerShape(999.dp))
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
                                    .clip(RoundedCornerShape(14.dp))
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
                                            .clip(RoundedCornerShape(999.dp))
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

    // Compact Plan A2 Settings BottomSheet (Single Unified Core Card + Standalone Sign-out + Quiet Footer)
    if (showSettingsSheet) {
        val settingsSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showSettingsSheet = false },
            sheetState = settingsSheetState,
            containerColor = if (settingsSubPage == 1) Color.White else Color(0xFFF5F5F4),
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
                                    .clip(RoundedCornerShape(14.dp))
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
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = strings.systemSettingsTitle,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A),
                        modifier = Modifier.padding(horizontal = 2.dp)
                    )

                    // Single Unified Core Settings Card (Plan A2)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x0D0F172A)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            // 1. Compact Cloud Sync Row
                            if (authSession != null) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(11.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Cloud,
                                        contentDescription = null,
                                        tint = Color(0xFF0F172A),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = authSession.email.ifBlank { authSession.userId },
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF0F172A),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(6.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(0xFF10B981))
                                            )
                                            Text(
                                                text = "云端已同步",
                                                fontSize = 11.sp,
                                                color = Color(0xFF94A3B8)
                                            )
                                        }
                                    }
                                    Surface(
                                        onClick = onSyncNow,
                                        shape = RoundedCornerShape(999.dp),
                                        color = Color(0xFFFFF1F2)
                                    ) {
                                        Text(
                                            text = "同步",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFE11D48),
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            } else {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Cloud,
                                            contentDescription = null,
                                            tint = Color(0xFF64748B),
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Column {
                                            Text(
                                                text = strings.loginCloudTitle,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF0F172A)
                                            )
                                            Text(
                                                text = "登录同步打卡、收藏与自定义头像",
                                                fontSize = 11.sp,
                                                color = Color(0xFF94A3B8)
                                            )
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Surface(
                                            onClick = {
                                                showSettingsSheet = false
                                                onGoogleLogin()
                                            },
                                            shape = RoundedCornerShape(999.dp),
                                            color = Color(0xFFE11D48)
                                        ) {
                                            Text(
                                                text = strings.googleLoginBtn,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                            )
                                        }
                                        Surface(
                                            onClick = {
                                                showSettingsSheet = false
                                                showEmailDialog = true
                                            },
                                            shape = RoundedCornerShape(999.dp),
                                            color = Color(0xFFF1F5F9)
                                        ) {
                                            Text(
                                                text = strings.emailLoginBtn,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color(0xFF0F172A),
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(
                                modifier = Modifier.padding(start = 14.dp),
                                color = Color(0xFFF1F5F9)
                            )

                            // 2. Compact Segmented Language Control (Single Row 5 Chips)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 11.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = strings.languageTitle,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF0F172A)
                                    )
                                    Text(
                                        text = "即时生效",
                                        fontSize = 11.sp,
                                        color = Color(0xFF94A3B8)
                                    )
                                }
                                val langOptions = listOf(
                                    "auto" to "自动",
                                    "zh" to "中文",
                                    "ja" to "日本語",
                                    "en" to "EN",
                                    "ko" to "한국어"
                                )
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(0xFFF1F5F9),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(3.dp),
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        langOptions.forEach { (code, label) ->
                                            val active = localePref == code
                                            Surface(
                                                onClick = { onChangeLocale(code) },
                                                shape = RoundedCornerShape(8.dp),
                                                color = if (active) Color.White else Color.Transparent,
                                                shadowElevation = if (active) 1.dp else 0.dp,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Box(
                                                    modifier = Modifier.padding(vertical = 6.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = label,
                                                        fontSize = 11.sp,
                                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                                        color = if (active) Color(0xFF0F172A) else Color(0xFF64748B),
                                                        maxLines = 1
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(
                                modifier = Modifier.padding(start = 14.dp),
                                color = Color(0xFFF1F5F9)
                            )

                            // 3. Global Edit Logs Row
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { settingsSubPage = 1 }
                                    .padding(horizontal = 14.dp, vertical = 13.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(11.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.History,
                                    contentDescription = null,
                                    tint = Color(0xFF475569),
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = strings.globalEditLogsTitle,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF0F172A),
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = Icons.Default.ChevronRight,
                                    contentDescription = null,
                                    tint = Color(0xFFCBD5E1),
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            // 4. Collaborator Application Row (only for non-admin signed-in users)
                            if (authSession != null && adminRole == null) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(start = 42.dp),
                                    color = Color(0xFFF1F5F9)
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(enabled = collabRequestStatus != "pending") {
                                            showSettingsSheet = false
                                            showApplyCollabDialog = true
                                        }
                                        .padding(horizontal = 14.dp, vertical = 13.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(11.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Group,
                                        contentDescription = null,
                                        tint = Color(0xFF475569),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = strings.applyCollabTitle,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF0F172A),
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = when (collabRequestStatus) {
                                            "pending" -> strings.pendingBadge
                                            "rejected" -> strings.reapplyBtn
                                            else -> strings.applyBtn
                                        },
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (collabRequestStatus == "pending") Color(0xFFD97706) else Color(0xFFE11D48)
                                    )
                                    if (collabRequestStatus != "pending") {
                                        Icon(
                                            imageVector = Icons.Default.ChevronRight,
                                            contentDescription = null,
                                            tint = Color(0xFFCBD5E1),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }

                            HorizontalDivider(
                                modifier = Modifier.padding(start = 42.dp),
                                color = Color(0xFFF1F5F9)
                            )

                            // 5. Check for Updates Row
                            val remoteVer = latestVersionInfo
                            val hasUpdateNow = remoteVer != null && (
                                if (remoteVer.versionCode > 0) remoteVer.versionCode > installedVersionCode
                                else remoteVer.versionName.trim() != installedVersionName.trim()
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = !checkingUpdate) {
                                        if (hasUpdateNow && remoteVer != null) {
                                            showSettingsSheet = false
                                            onShowUpdateDialog(remoteVer)
                                            return@clickable
                                        }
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
                                                    showSettingsSheet = false
                                                    onShowUpdateDialog(info)
                                                }
                                            }.onFailure { err ->
                                                latestVersionInfo = null
                                                updateCheckError = err.message ?: "检查失败"
                                            }
                                        }
                                    }
                                    .padding(horizontal = 14.dp, vertical = 13.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(11.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Download,
                                    contentDescription = null,
                                    tint = Color(0xFF475569),
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "检查更新",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF0F172A),
                                    modifier = Modifier.weight(1f)
                                )
                                if (checkingUpdate) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(14.dp),
                                        strokeWidth = 2.dp,
                                        color = Color(0xFFE11D48)
                                    )
                                } else {
                                    Text(
                                        text = when {
                                            hasUpdateNow && remoteVer != null -> "发现 v${remoteVer.versionName}"
                                            remoteVer != null -> "✓ 已是最新"
                                            updateCheckError != null -> "重试"
                                            else -> "v$installedVersionName"
                                        },
                                        fontSize = 12.sp,
                                        fontWeight = if (hasUpdateNow || remoteVer != null) FontWeight.SemiBold else FontWeight.Normal,
                                        color = when {
                                            hasUpdateNow -> Color(0xFFE11D48)
                                            remoteVer != null -> Color(0xFF059669)
                                            updateCheckError != null -> Color(0xFFDC2626)
                                            else -> Color(0xFF94A3B8)
                                        }
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Default.ChevronRight,
                                    contentDescription = null,
                                    tint = Color(0xFFCBD5E1),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    // Standalone Sign-Out Row (clean iOS / HyperOS placement)
                    if (authSession != null) {
                        Surface(
                            onClick = {
                                showSettingsSheet = false
                                onSignOut()
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White,
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x0D0F172A)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 13.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = strings.signOutBtn,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFFE11D48)
                                )
                            }
                        }
                    }

                    // Quiet Informational Footer (Offline count + Changelog + GitHub Repository)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "已内置 ${allSpots.size} 处离线巡礼点位 · Build $installedVersionCode",
                            fontSize = 11.sp,
                            color = Color(0xFF94A3B8)
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                onClick = { showChangelogSheet = true },
                                shape = RoundedCornerShape(999.dp),
                                color = Color.White.copy(alpha = 0.85f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x140F172A))
                            ) {
                                Text(
                                    text = "查看更新日志",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF64748B),
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                                )
                            }
                            Surface(
                                onClick = {
                                    context.startActivity(
                                        Intent(
                                            Intent.ACTION_VIEW,
                                            Uri.parse("https://github.com/Chikachi00/kanazawa-hasunosora-pilgrimage")
                                        )
                                    )
                                },
                                shape = RoundedCornerShape(999.dp),
                                color = Color.White.copy(alpha = 0.85f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x140F172A))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "GitHub 开源仓库",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF64748B)
                                    )
                                    Icon(
                                        imageVector = Icons.Default.OpenInNew,
                                        contentDescription = null,
                                        tint = Color(0xFF94A3B8),
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Version Changelog History Sheet
    if (showChangelogSheet) {
        val changelogSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val entries = remember(latestVersionInfo) {
            latestVersionInfo?.changelog?.takeIf { it.isNotEmpty() } ?: BUILTIN_CHANGELOG
        }

        ModalBottomSheet(
            onDismissRequest = { showChangelogSheet = false },
            sheetState = changelogSheetState,
            containerColor = Color.White,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column {
                    Text(
                        text = "更新日志",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                    Text(
                        text = "当前已安装 v$installedVersionName (Build $installedVersionCode)",
                        fontSize = 11.sp,
                        color = Color(0xFF64748B)
                    )
                }

                entries.forEachIndexed { idx, entry ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (idx == 0) Color(0xFFFFF1F2) else Color(0xFFF8FAFC),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = 1.dp,
                                color = if (idx == 0) Color(0xFFFECDD3) else Color(0xFFE2E8F0),
                                shape = RoundedCornerShape(16.dp)
                            )
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = entry.version,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (idx == 0) Color(0xFFBE123C) else Color(0xFF0F172A)
                                    )
                                    if (entry.version.removePrefix("v") == installedVersionName) {
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = Color(0xFFE11D48)
                                        ) {
                                            Text(
                                                text = "当前版本",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                if (entry.date.isNotBlank()) {
                                    Text(
                                        text = entry.date,
                                        fontSize = 11.sp,
                                        color = Color(0xFF94A3B8)
                                    )
                                }
                            }
                            entry.items.forEach { line ->
                                Text(
                                    text = "• $line",
                                    fontSize = 12.sp,
                                    color = Color(0xFF334155),
                                    lineHeight = 18.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Admin Spot Gallery Manager Sheet (Browse / Filter / Jump to edit photos)
    if (showAdminGallerySheet && adminRole != null) {
        val gallerySheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val catMap = remember(categories) { categories.associateBy { it.id } }
        val uploadedCount = remember(allSpots, globalMediaOverrides) {
            allSpots.count { (globalMediaOverrides[it.id]?.size ?: 0) > 0 }
        }
        val filteredGallerySpots = remember(allSpots, globalMediaOverrides, gallerySearchQuery, galleryFilterMode) {
            val q = gallerySearchQuery.trim().lowercase()
            allSpots.filter { spot ->
                val count = globalMediaOverrides[spot.id]?.size ?: 0
                val modeOk = when (galleryFilterMode) {
                    1 -> count > 0
                    2 -> count == 0
                    else -> true
                }
                val queryOk = q.isEmpty() ||
                    spot.nameZh.lowercase().contains(q) ||
                    spot.nameJa.lowercase().contains(q) ||
                    spot.id.lowercase().contains(q)
                modeOk && queryOk
            }
        }

        ModalBottomSheet(
            onDismissRequest = { showAdminGallerySheet = false },
            sheetState = gallerySheetState,
            containerColor = Color.White,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "全站图库管理",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )
                        Text(
                            text = "已上传高清图 $uploadedCount / ${allSpots.size} 处 · 点击点位即可加图/改图",
                            fontSize = 11.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                }

                OutlinedTextField(
                    value = gallerySearchQuery,
                    onValueChange = { gallerySearchQuery = it },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    placeholder = { Text("搜索点位名称...", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0 to "全部 (${allSpots.size})", 1 to "已传图 ($uploadedCount)", 2 to "待补图 (${allSpots.size - uploadedCount})").forEach { (mode, label) ->
                        val active = galleryFilterMode == mode
                        Surface(
                            onClick = { galleryFilterMode = mode },
                            shape = RoundedCornerShape(999.dp),
                            color = if (active) Color(0xFFE11D48) else Color(0xFFF1F5F9)
                        ) {
                            Text(
                                text = label,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (active) Color.White else Color(0xFF475569),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(380.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    filteredGallerySpots.take(120).forEach { spot ->
                        val cat = catMap[spot.sourceTag]
                        val photoCount = globalMediaOverrides[spot.id]?.size ?: 0
                        Surface(
                            onClick = {
                                showAdminGallerySheet = false
                                onJumpToSpotId(spot.id)
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFFF8FAFC),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(
                                            try {
                                                Color(android.graphics.Color.parseColor(cat?.color ?: "#E11D48"))
                                            } catch (_: Exception) {
                                                Color(0xFFE11D48)
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = cat?.short ?: "圣",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = spot.nameZh.ifBlank { spot.nameJa },
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF0F172A),
                                        maxLines = 1
                                    )
                                    Text(
                                        text = spot.nameJa,
                                        fontSize = 11.sp,
                                        color = Color(0xFF64748B),
                                        maxLines = 1
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (photoCount > 0) Color(0xFFECFDF5) else Color(0xFFFFF7ED)
                                ) {
                                    Text(
                                        text = if (photoCount > 0) "$photoCount 张" else "待补图",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (photoCount > 0) Color(0xFF047857) else Color(0xFFC2410C),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Default.ChevronRight,
                                    contentDescription = null,
                                    tint = Color(0xFF94A3B8),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Owner Collaborator Team & Requests Manager Sheet
    if (showCollabManagerSheet && adminRole == "owner") {
        val collabSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val pendingReqs = remember(collabRequests) { collabRequests.filter { it.status == "pending" } }

        ModalBottomSheet(
            onDismissRequest = { showCollabManagerSheet = false },
            sheetState = collabSheetState,
            containerColor = Color.White,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column {
                    Text(
                        text = "协作者与申请管理",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                    Text(
                        text = "审核用户的协作者申请，或直接通过邮箱授权/移除图库协作者",
                        fontSize = 11.sp,
                        color = Color(0xFF64748B)
                    )
                }

                if (loadingAdminTeam) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color(0xFFE11D48))
                        Spacer(Modifier.width(8.dp))
                        Text("正在加载协作者名单...", fontSize = 12.sp, color = Color(0xFF64748B))
                    }
                } else {
                    // Pending Collaborator Requests
                    if (pendingReqs.isNotEmpty()) {
                        Text(
                            text = "待审核申请 (${pendingReqs.size})",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFBE123C)
                        )
                        pendingReqs.forEach { req ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFFFFF1F2),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, Color(0xFFFECDD3), RoundedCornerShape(14.dp))
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "${req.nickname.ifBlank { "莲之空旅人" }} · ${req.email}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF0F172A)
                                    )
                                    if (req.reason.isNotBlank()) {
                                        Text(
                                            text = req.reason,
                                            fontSize = 11.sp,
                                            color = Color(0xFF475569)
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            enabled = !adminTeamBusy,
                                            onClick = {
                                                adminTeamBusy = true
                                                coroutineScope.launch {
                                                    val res = onApproveCollabReq(req)
                                                    onLoadAdminTeam().onSuccess { (m, r) ->
                                                        adminMembers = m
                                                        collabRequests = r
                                                    }
                                                    adminTeamBusy = false
                                                    Toast.makeText(
                                                        context,
                                                        if (res.isSuccess) "已通过授权：${req.email}" else "操作失败：${res.exceptionOrNull()?.message}",
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669)),
                                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text("通过授权", fontSize = 12.sp, color = Color.White)
                                        }
                                        OutlinedButton(
                                            enabled = !adminTeamBusy,
                                            onClick = {
                                                adminTeamBusy = true
                                                coroutineScope.launch {
                                                    val res = onRejectCollabReq(req.id)
                                                    onLoadAdminTeam().onSuccess { (m, r) ->
                                                        adminMembers = m
                                                        collabRequests = r
                                                    }
                                                    adminTeamBusy = false
                                                    Toast.makeText(
                                                        context,
                                                        if (res.isSuccess) "已拒绝申请" else "操作失败：${res.exceptionOrNull()?.message}",
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                }
                                            },
                                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text("拒绝", fontSize = 12.sp, color = Color(0xFF64748B))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Manual Add Collaborator Form
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFF8FAFC),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(14.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("直接添加协作者", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                            OutlinedTextField(
                                value = newCollabEmail,
                                onValueChange = { newCollabEmail = it },
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp),
                                placeholder = { Text("对方登录邮箱（例如 xxx@gmail.com）", fontSize = 12.sp) },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = newCollabNote,
                                    onValueChange = { newCollabNote = it },
                                    singleLine = true,
                                    shape = RoundedCornerShape(10.dp),
                                    placeholder = { Text("备注（可选）", fontSize = 12.sp) },
                                    modifier = Modifier.weight(1f)
                                )
                                Button(
                                    enabled = !adminTeamBusy && newCollabEmail.trim().contains("@"),
                                    onClick = {
                                        val emailToAdd = newCollabEmail.trim()
                                        val noteToAdd = newCollabNote.trim()
                                        adminTeamBusy = true
                                        coroutineScope.launch {
                                            val res = onAddCollaborator(emailToAdd, noteToAdd)
                                            if (res.isSuccess) {
                                                newCollabEmail = ""
                                                newCollabNote = ""
                                            }
                                            onLoadAdminTeam().onSuccess { (m, r) ->
                                                adminMembers = m
                                                collabRequests = r
                                            }
                                            adminTeamBusy = false
                                            Toast.makeText(
                                                context,
                                                if (res.isSuccess) "已添加协作者：$emailToAdd" else (res.exceptionOrNull()?.message ?: "添加失败"),
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE11D48)),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("添加", fontSize = 12.sp, color = Color.White)
                                }
                            }
                        }
                    }

                    // Current Admin / Collaborator Members List
                    Text(
                        text = "当前成员 (${adminMembers.size})",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                    adminMembers.forEach { member ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFF8FAFC),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = member.email,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF0F172A)
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = if (member.role == "owner") Color(0xFFE11D48) else Color(0xFF4F46E5)
                                        ) {
                                            Text(
                                                text = if (member.role == "owner") "✦ 开发者" else "✦ 协作者",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    if (!member.note.isNullOrBlank()) {
                                        Text(
                                            text = member.note,
                                            fontSize = 11.sp,
                                            color = Color(0xFF64748B)
                                        )
                                    }
                                }
                                if (member.role != "owner") {
                                    IconButton(
                                        enabled = !adminTeamBusy,
                                        onClick = {
                                            adminTeamBusy = true
                                            coroutineScope.launch {
                                                val res = onRemoveCollaborator(member.email)
                                                onLoadAdminTeam().onSuccess { (m, r) ->
                                                    adminMembers = m
                                                    collabRequests = r
                                                }
                                                adminTeamBusy = false
                                                Toast.makeText(
                                                    context,
                                                    if (res.isSuccess) "已移除协作者" else (res.exceptionOrNull()?.message ?: "移除失败"),
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.DeleteOutline,
                                            contentDescription = "移除协作者",
                                            tint = Color(0xFFDC2626),
                                            modifier = Modifier.size(19.dp)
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
