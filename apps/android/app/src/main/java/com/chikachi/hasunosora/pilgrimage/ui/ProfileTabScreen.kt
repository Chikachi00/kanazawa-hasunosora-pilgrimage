package com.chikachi.hasunosora.pilgrimage.ui

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.core.content.pm.PackageInfoCompat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.foundation.Image
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Sync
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
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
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
import com.chikachi.hasunosora.pilgrimage.util.OfflineMapManager
import com.chikachi.hasunosora.pilgrimage.util.OfflineMapState
import com.chikachi.hasunosora.pilgrimage.util.SpotSearchMatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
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
    onQuickUploadSpotImages: suspend (Spot, List<Uri>) -> Result<Unit>,
    onCheckUpdate: suspend () -> Result<AppVersionInfo>,
    onShowUpdateDialog: (AppVersionInfo) -> Unit,
    onOpenAdminFeedback: () -> Unit = {},
    onPreviewKanazawaWelcome: () -> Unit = {},
    unlockedStamps: Map<String, String> = emptyMap(),
    onClickLandmarkStamp: (KanazawaLandmarkStamp, String?, Boolean) -> Unit = { _, _, _ -> },
    onJumpToSpotId: (String) -> Unit,
    onGoogleLogin: () -> Unit,
    onEmailMagicLink: (String) -> Unit,
    onSyncNow: suspend () -> Result<Unit>,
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
    var syncingNow by remember { mutableStateOf(false) }
    var syncJustDone by remember { mutableStateOf(false) }

    // Admin Gallery Manager & Collaborator Team Manager sheets
    var showAdminGallerySheet by remember { mutableStateOf(false) }
    var gallerySearchQuery by remember { mutableStateOf("") }
    var galleryFilterMode by remember { mutableStateOf(0) } // 0=all, 1=uploaded, 2=missing
    var galleryCategoryFilter by remember { mutableStateOf<String?>(null) }
    var quickUploadTargetSpot by remember { mutableStateOf<Spot?>(null) }
    var quickUploadingSpotId by remember { mutableStateOf<String?>(null) }
    var showCollabManagerSheet by remember { mutableStateOf(false) }
    var showCollabAddForm by remember { mutableStateOf(false) }
    var adminMembers by remember { mutableStateOf<List<AdminMemberInfo>>(emptyList()) }
    var collabRequests by remember { mutableStateOf<List<CollaboratorRequestInfo>>(emptyList()) }
    var loadingAdminTeam by remember { mutableStateOf(false) }
    var newCollabEmail by remember { mutableStateOf("") }
    var newCollabNote by remember { mutableStateOf("") }
    var adminTeamBusy by remember { mutableStateOf(false) }

    val quickGalleryPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        val target = quickUploadTargetSpot
        if (uris.isEmpty() || target == null || quickUploadingSpotId != null) return@rememberLauncherForActivityResult
        quickUploadingSpotId = target.id
        coroutineScope.launch {
            val res = onQuickUploadSpotImages(target, uris)
            quickUploadingSpotId = null
            quickUploadTargetSpot = null
            Toast.makeText(
                context,
                if (res.isSuccess) "已为「${target.nameZh.ifBlank { target.nameJa }}」上传 ${uris.size} 张图"
                else (res.exceptionOrNull()?.message ?: "上传失败"),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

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
                    val conn = (URL(effectiveAvatarUrl).openConnection() as java.net.HttpURLConnection).apply {
                        instanceFollowRedirects = true
                        connectTimeout = 8000
                        readTimeout = 10000
                    }
                    try {
                        if (conn.responseCode !in 200..299) null
                        else conn.inputStream.use { stream ->
                            BitmapFactory.decodeStream(stream)?.asImageBitmap()
                        }
                    } finally {
                        conn.disconnect()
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
        if (allSpots.isEmpty()) 0f
        else (allSpots.count { checkedIds.contains(it.id) }.toFloat() / allSpots.size).coerceIn(0f, 1f)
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
        allSpots.count { it.regionId == "kanazawa" && it.status != "closed_permanently" && it.closedDays.contains(todayCode) }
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
            val avatarInteraction = remember { MutableInteractionSource() }
            Box(
                modifier = Modifier
                    .size(68.dp)
                    .clickable(
                        enabled = !uploadingAvatar,
                        interactionSource = avatarInteraction,
                        indication = null
                    ) {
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

        // Kanazawa 5 Landmark Stamps Wall (Utatsuyama / Tsuzumi-mon / Kenrokuen / Higashi / Omicho)
        KanazawaStampWallCard(
            unlockedStamps = unlockedStamps,
            isAdmin = adminRole != null,
            onClickStamp = onClickLandmarkStamp
        )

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

    // Closed-Days Quick Lookup Sheet — Plan A1+ (7-Day Sliding Spring Calendar + Unified White Thumbnail Card)
    if (showClosedSpotsSheet) {
        val activeDay = closedSheetDayCode.ifBlank { todayCode }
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
            onDismissRequest = { showClosedSpotsSheet = false },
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
                // Header: Title + dynamic count + "回到今日" + clean refined "地图高亮" pill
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
                                        closedSheetDayCode = todayCode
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

                    // Clean borderless-feel vector icon pill (no emoji!)
                    Surface(
                        onClick = {
                            showClosedSpotsSheet = false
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

                // 7-Day Single-Row GPU Spring Sliding Calendar Strip (fits Mon..Sun with 0 horizontal overflow!)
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

                        // Sliding rose capsule indicator (pure GPU translationX)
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
                                                closedSheetDayCode = code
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

                // Directional animated list transition when switching days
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
                                                    showClosedSpotsSheet = false
                                                    onJumpToSpotId(spot.id)
                                                }
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(11.dp)
                                        ) {
                                            // Real 62x46 cover thumbnail with subtle top-left category micro-tag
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

                                            // A1 minimal subtle chevron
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
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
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
            AnimatedContent(
                targetState = settingsSubPage,
                transitionSpec = {
                    if (targetState > initialState) {
                        (slideInHorizontally(tween(260)) { it / 4 } + fadeIn(tween(220))) togetherWith
                            (slideOutHorizontally(tween(240)) { -it / 5 } + fadeOut(tween(180)))
                    } else {
                        (slideInHorizontally(tween(260)) { -it / 4 } + fadeIn(tween(220))) togetherWith
                            (slideOutHorizontally(tween(240)) { it / 5 } + fadeOut(tween(180)))
                    }
                },
                label = "settingsSubPageTransition"
            ) { page ->
                if (page == 1) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .padding(bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                onClick = { settingsSubPage = 0 },
                                shape = CircleShape,
                                color = Color.White,
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.ArrowBack,
                                        contentDescription = "返回设置",
                                        tint = Color(0xFF0F172A),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Text(
                                text = strings.globalEditLogsTitle,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F172A)
                            )
                        }

                        // Fixed-height card with Shimmer Skeleton -> Smooth Crossfade into Real Logs (Zero Height Explosion!)
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, Color(0x0D0F172A)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(390.dp)
                        ) {
                            Crossfade(
                                targetState = loadingGlobalLogs,
                                animationSpec = tween(240),
                                label = "logsSkeletonCrossfade"
                            ) { isLoading ->
                                if (isLoading) {
                                    val pulse = rememberInfiniteTransition(label = "skelPulse")
                                    val skelAlpha by pulse.animateFloat(
                                        initialValue = 0.45f,
                                        targetValue = 0.92f,
                                        animationSpec = infiniteRepeatable(
                                            animation = tween(700, easing = LinearEasing),
                                            repeatMode = RepeatMode.Reverse
                                        ),
                                        label = "skelAlpha"
                                    )
                                    Column(modifier = Modifier.fillMaxSize()) {
                                        repeat(5) { idx ->
                                            if (idx > 0) {
                                                HorizontalDivider(
                                                    modifier = Modifier.padding(start = 14.dp),
                                                    color = Color(0xFFF1F5F9)
                                                )
                                            }
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 14.dp, vertical = 14.dp),
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .width(128.dp)
                                                            .height(13.dp)
                                                            .clip(RoundedCornerShape(6.dp))
                                                            .background(Color(0xFFE2E8F0).copy(alpha = skelAlpha))
                                                    )
                                                    Box(
                                                        modifier = Modifier
                                                            .width(68.dp)
                                                            .height(11.dp)
                                                            .clip(RoundedCornerShape(6.dp))
                                                            .background(Color(0xFFF1F5F9).copy(alpha = skelAlpha))
                                                    )
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth(0.78f)
                                                        .height(11.dp)
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .background(Color(0xFFF1F5F9).copy(alpha = skelAlpha))
                                                )
                                            }
                                        }
                                    }
                                } else if (globalLogs.isEmpty()) {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = strings.emptyGlobalLogs,
                                            fontSize = 13.sp,
                                            color = Color(0xFF94A3B8)
                                        )
                                    }
                                } else {
                                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                                        itemsIndexed(
                                            items = globalLogs,
                                            key = { idx, item -> item.id.ifBlank { "$idx-${item.spotId}-${item.createdAt}" } }
                                        ) { idx, log ->
                                            if (idx > 0) {
                                                HorizontalDivider(
                                                    modifier = Modifier.padding(start = 14.dp),
                                                    color = Color(0xFFF1F5F9)
                                                )
                                            }
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable {
                                                        showSettingsSheet = false
                                                        if (log.spotId.isNotBlank()) onJumpToSpotId(log.spotId)
                                                    }
                                                    .padding(horizontal = 14.dp, vertical = 12.dp),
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
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    Spacer(Modifier.width(8.dp))
                                                    Text(
                                                        text = log.createdAt.take(16).replace("T", " "),
                                                        fontSize = 10.sp,
                                                        color = Color(0xFF94A3B8)
                                                    )
                                                }
                                                Text(
                                                    text = "${log.actorName.ifBlank { log.actorEmail.ifBlank { "协作者" } }} · ${log.summary}",
                                                    fontSize = 11.5.sp,
                                                    color = Color(0xFF64748B),
                                                    lineHeight = 17.sp
                                                )
                                            }
                                        }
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
                                                text = when {
                                                    syncingNow -> "正在同步云端数据..."
                                                    syncJustDone -> "刚刚已与云端完成同步"
                                                    else -> "云端已同步"
                                                },
                                                fontSize = 11.sp,
                                                color = if (syncJustDone) Color(0xFF059669) else Color(0xFF94A3B8)
                                            )
                                        }
                                    }
                                    val syncSpin = rememberInfiniteTransition(label = "syncSpin")
                                    val syncAngle by syncSpin.animateFloat(
                                        initialValue = 0f,
                                        targetValue = 360f,
                                        animationSpec = infiniteRepeatable(
                                            animation = tween(850, easing = LinearEasing)
                                        ),
                                        label = "syncAngle"
                                    )
                                    val syncBg by animateColorAsState(
                                        targetValue = when {
                                            syncingNow -> Color(0xFFF1F5F9)
                                            syncJustDone -> Color(0xFFECFDF5)
                                            else -> Color(0xFFFFF1F2)
                                        },
                                        animationSpec = tween(220),
                                        label = "syncBg"
                                    )
                                    val syncFg by animateColorAsState(
                                        targetValue = when {
                                            syncingNow -> Color(0xFF475569)
                                            syncJustDone -> Color(0xFF059669)
                                            else -> Color(0xFFE11D48)
                                        },
                                        animationSpec = tween(220),
                                        label = "syncFg"
                                    )
                                    Surface(
                                        onClick = {
                                            if (syncingNow) return@Surface
                                            syncingNow = true
                                            syncJustDone = false
                                            coroutineScope.launch {
                                                val res = onSyncNow()
                                                syncingNow = false
                                                if (res.isSuccess) {
                                                    syncJustDone = true
                                                    delay(2200L)
                                                    syncJustDone = false
                                                }
                                            }
                                        },
                                        shape = RoundedCornerShape(999.dp),
                                        color = syncBg
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .animateContentSize(tween(200))
                                                .padding(horizontal = 11.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            if (!syncJustDone) {
                                                Icon(
                                                    imageVector = Icons.Default.Sync,
                                                    contentDescription = null,
                                                    tint = syncFg,
                                                    modifier = Modifier
                                                        .size(13.dp)
                                                        .graphicsLayer {
                                                            rotationZ = if (syncingNow) syncAngle else 0f
                                                        }
                                                )
                                            }
                                            Text(
                                                text = when {
                                                    syncingNow -> "同步中..."
                                                    syncJustDone -> "✓ 已同步"
                                                    else -> "同步"
                                                },
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = syncFg
                                            )
                                        }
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

                            // 4b. Admin Spot Feedback Review Row (for developers & collaborators)
                            if (adminRole != null) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(start = 42.dp),
                                    color = Color(0xFFF1F5F9)
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            showSettingsSheet = false
                                            onOpenAdminFeedback()
                                        }
                                        .padding(horizontal = 14.dp, vertical = 13.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(11.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = null,
                                        tint = Color(0xFF475569),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = strings.features().feedbackReviewTitle,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF0F172A),
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "查看",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFF64748B)
                                    )
                                    Icon(
                                        imageVector = Icons.Default.ChevronRight,
                                        contentDescription = null,
                                        tint = Color(0xFFCBD5E1),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            HorizontalDivider(
                                modifier = Modifier.padding(start = 42.dp),
                                color = Color(0xFFF1F5F9)
                            )

                            // 4c. Kanazawa Offline Vector Map Pack Row (~15-30 MB via MapLibre OfflineManager)
                            val offlineMapState by OfflineMapManager.state.collectAsState()
                            LaunchedEffect(showSettingsSheet) {
                                if (showSettingsSheet) OfflineMapManager.refreshStatus(context)
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(11.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Download,
                                        contentDescription = null,
                                        tint = Color(0xFF475569),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        val fsOffline = strings.features()
                                        Text(
                                            text = fsOffline.offlineMapTitle,
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFF0F172A)
                                        )
                                        Text(
                                            text = when (val st = offlineMapState) {
                                                is OfflineMapState.NotDownloaded -> fsOffline.offlineMapHint
                                                is OfflineMapState.Downloading -> "${st.progressPct}% (${"%.1f".format(st.sizeMb)} MB)"
                                                is OfflineMapState.Downloaded -> "${fsOffline.offlineMapReady} · ${"%.1f".format(st.sizeMb)} MB"
                                                is OfflineMapState.Error -> st.message
                                            },
                                            fontSize = 11.sp,
                                            color = when (offlineMapState) {
                                                is OfflineMapState.Downloaded -> Color(0xFF059669)
                                                is OfflineMapState.Error -> Color(0xFFDC2626)
                                                else -> Color(0xFF64748B)
                                            },
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    when (offlineMapState) {
                                        is OfflineMapState.Downloading -> {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(18.dp),
                                                strokeWidth = 2.dp,
                                                color = Color(0xFFE11D48)
                                            )
                                        }
                                        is OfflineMapState.Downloaded -> {
                                            Surface(
                                                onClick = { OfflineMapManager.deleteKanazawaPack(context) },
                                                shape = RoundedCornerShape(999.dp),
                                                color = Color(0xFFF1F5F9)
                                            ) {
                                                Text(
                                                    text = strings.features().offlineMapClearBtn,
                                                    fontSize = 11.5.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = Color(0xFF64748B),
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                        else -> {
                                            Surface(
                                                onClick = { OfflineMapManager.downloadKanazawaPack(context) },
                                                shape = RoundedCornerShape(999.dp),
                                                color = Color(0xFFFFF1F2)
                                            ) {
                                                Text(
                                                    text = strings.features().offlineMapDownloadBtn,
                                                    fontSize = 11.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFFE11D48),
                                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                                val dlState = offlineMapState as? OfflineMapState.Downloading
                                if (dlState != null) {
                                    LinearProgressIndicator(
                                        progress = { (dlState.progressPct / 100f).coerceIn(0f, 1f) },
                                        color = Color(0xFFE11D48),
                                        trackColor = Color(0xFFF1F5F9),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 29.dp)
                                            .height(4.dp)
                                            .clip(RoundedCornerShape(999.dp))
                                    )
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

                    // Developer / Admin Easter Egg Preview Row (no GPS spoofing needed!)
                    if (adminRole != null) {
                        Surface(
                            onClick = {
                                showSettingsSheet = false
                                onPreviewKanazawaWelcome()
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White,
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x0D0F172A)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 13.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(11.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color(0xFFE11D48),
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "测试金泽抵达车票彩蛋",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF0F172A),
                                    modifier = Modifier.weight(1f)
                                )
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = Color(0xFFFFF1F2)
                                ) {
                                    Text(
                                        text = "DEV",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFFE11D48),
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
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
    }

    // Redesigned Minimalist Vertical Timeline Changelog Sheet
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
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = "更新日志",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF0F172A)
                    )
                    Text(
                        text = "当前 v$installedVersionName (Build $installedVersionCode)",
                        fontSize = 11.sp,
                        color = Color(0xFF94A3B8)
                    )
                }

                entries.forEachIndexed { idx, entry ->
                    val isCurrent = entry.version.removePrefix("v") == installedVersionName || idx == 0
                    val isLast = idx == entries.lastIndex

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Left Timeline Track (dot + vertical hairline)
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.width(16.dp)
                        ) {
                            Spacer(Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .size(if (isCurrent) 12.dp else 10.dp)
                                    .clip(CircleShape)
                                    .background(if (isCurrent) Color(0xFFFFE4E6) else Color.White)
                                    .border(
                                        width = 2.5.dp,
                                        color = if (isCurrent) Color(0xFFE11D48) else Color(0xFFCBD5E1),
                                        shape = CircleShape
                                    )
                            )
                            if (!isLast) {
                                Box(
                                    modifier = Modifier
                                        .width(1.5.dp)
                                        .height((entry.items.size * 24 + 26).dp)
                                        .background(Color(0xFFE2E8F0))
                                )
                            }
                        }

                        // Right Timeline Content
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(bottom = if (isLast) 4.dp else 18.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                                ) {
                                    Text(
                                        text = entry.version,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFF0F172A)
                                    )
                                    if (entry.version.removePrefix("v") == installedVersionName) {
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = Color(0xFFFFF1F2)
                                        ) {
                                            Text(
                                                text = "当前版本",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFFBE123C),
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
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
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .padding(top = 7.dp)
                                            .size(4.dp)
                                            .clip(CircleShape)
                                            .background(if (isCurrent) Color(0xFFE11D48) else Color(0xFFCBD5E1))
                                    )
                                    Text(
                                        text = line,
                                        fontSize = 12.5.sp,
                                        color = Color(0xFF475569),
                                        lineHeight = 19.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Admin Spot Gallery Manager Sheet (Plan A1: Real 64x46 thumbnails + Category Pills + Direct Quick Upload)
    if (showAdminGallerySheet && adminRole != null) {
        val gallerySheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val catMap = remember(categories) { categories.associateBy { it.id } }
        val uploadedCount = remember(allSpots, globalMediaOverrides) {
            allSpots.count { (globalMediaOverrides[it.id]?.size ?: 0) > 0 }
        }
        val uploadProgress = remember(allSpots.size, uploadedCount) {
            if (allSpots.isEmpty()) 0f else uploadedCount.toFloat() / allSpots.size.toFloat()
        }
        val filteredGallerySpots = remember(
            allSpots,
            globalMediaOverrides,
            gallerySearchQuery,
            galleryFilterMode,
            galleryCategoryFilter
        ) {
            val base = allSpots.filter { spot ->
                val count = globalMediaOverrides[spot.id]?.size ?: 0
                val modeOk = when (galleryFilterMode) {
                    1 -> count > 0
                    2 -> count == 0
                    else -> true
                }
                val catOk = galleryCategoryFilter == null || spot.sourceTag == galleryCategoryFilter
                modeOk && catOk
            }
            if (gallerySearchQuery.isBlank()) base
            else SpotSearchMatcher.search(base, gallerySearchQuery, emptyList())
        }

        ModalBottomSheet(
            onDismissRequest = { showAdminGallerySheet = false },
            sheetState = gallerySheetState,
            containerColor = Color(0xFFF5F5F4),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 22.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                // Compact Title + Numeric Progress + 3dp Progress Bar
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            text = "全站图库管理",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "$uploadedCount",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE11D48)
                            )
                            Text(
                                text = " / ${allSpots.size} 已传图",
                                fontSize = 11.sp,
                                color = Color(0xFF94A3B8)
                            )
                        }
                    }
                    LinearProgressIndicator(
                        progress = { uploadProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.5.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = Color(0xFFE11D48),
                        trackColor = Color(0xFFE2E8F0)
                    )
                }

                // Slim Unified Search Pill (38dp height)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, Color(0x120F172A)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(38.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = Color(0xFF94A3B8),
                            modifier = Modifier.size(16.dp)
                        )
                        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                            if (gallerySearchQuery.isEmpty()) {
                                Text(
                                    text = "搜索点位（支持简繁 / 日文 / 别名）",
                                    fontSize = 12.sp,
                                    color = Color(0xFF94A3B8),
                                    maxLines = 1
                                )
                            }
                            BasicTextField(
                                value = gallerySearchQuery,
                                onValueChange = { gallerySearchQuery = it },
                                singleLine = true,
                                textStyle = androidx.compose.ui.text.TextStyle(
                                    fontSize = 12.5.sp,
                                    color = Color(0xFF0F172A)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (gallerySearchQuery.isNotEmpty()) {
                            Surface(
                                onClick = { gallerySearchQuery = "" },
                                shape = CircleShape,
                                color = Color(0xFFF1F5F9),
                                modifier = Modifier.size(22.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "清除",
                                        tint = Color(0xFF64748B),
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // 3-Segment Status Filter Bar
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFE9EBEE),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        listOf(
                            0 to "全部 ${allSpots.size}",
                            1 to "已传图 $uploadedCount",
                            2 to "待补图 ${allSpots.size - uploadedCount}"
                        ).forEach { (mode, label) ->
                            val active = galleryFilterMode == mode
                            Surface(
                                onClick = { galleryFilterMode = mode },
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
                                        fontSize = 11.5.sp,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        color = if (active) Color(0xFF0F172A) else Color(0xFF64748B)
                                    )
                                }
                            }
                        }
                    }
                }

                // Horizontal Category Quick-Filter Pills
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item {
                        val active = galleryCategoryFilter == null
                        Surface(
                            onClick = { galleryCategoryFilter = null },
                            shape = RoundedCornerShape(999.dp),
                            color = if (active) Color(0xFF0F172A) else Color.White,
                            border = if (active) null else BorderStroke(1.dp, Color(0xFFE2E8F0))
                        ) {
                            Text(
                                text = "全部分类",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (active) Color.White else Color(0xFF475569),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                    items(categories, key = { it.id }) { cat ->
                        val active = galleryCategoryFilter == cat.id
                        val dotColor = try {
                            Color(android.graphics.Color.parseColor(cat.color))
                        } catch (_: Exception) {
                            Color(0xFFE11D48)
                        }
                        Surface(
                            onClick = {
                                galleryCategoryFilter = if (active) null else cat.id
                            },
                            shape = RoundedCornerShape(999.dp),
                            color = if (active) Color(0xFF0F172A) else Color.White,
                            border = if (active) null else BorderStroke(1.dp, Color(0xFFE2E8F0))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(dotColor)
                                )
                                Text(
                                    text = cat.label,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (active) Color.White else Color(0xFF475569)
                                )
                            }
                        }
                    }
                }

                // Unified White Grouped List with Real 64x46 Cover Thumbnails + Direct Quick Upload
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, Color(0x0D0F172A)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(410.dp)
                ) {
                    if (filteredGallerySpots.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "暂无符合条件的点位",
                                fontSize = 12.sp,
                                color = Color(0xFF94A3B8)
                            )
                        }
                    } else {
                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            itemsIndexed(
                                items = filteredGallerySpots,
                                key = { _, spot -> spot.id }
                            ) { idx, spot ->
                                val cat = catMap[spot.sourceTag]
                                val uploadedUrls = globalMediaOverrides[spot.id] ?: emptyList()
                                val photoCount = uploadedUrls.size
                                val coverUrl = uploadedUrls.firstOrNull()
                                val isUploadingThis = quickUploadingSpotId == spot.id
                                val catColor = try {
                                    Color(android.graphics.Color.parseColor(cat?.color ?: "#E11D48"))
                                } catch (_: Exception) {
                                    Color(0xFFE11D48)
                                }

                                if (idx > 0) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(start = 86.dp),
                                        color = Color(0xFFF1F5F9)
                                    )
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            showAdminGallerySheet = false
                                            onJumpToSpotId(spot.id)
                                        }
                                        .padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    // 64x46 Real Cover Thumbnail OR Clean Empty Camera Frame
                                    if (coverUrl != null) {
                                        Box(
                                            modifier = Modifier
                                                .width(64.dp)
                                                .height(46.dp)
                                                .clip(RoundedCornerShape(9.dp))
                                                .background(Color(0xFF0F172A))
                                        ) {
                                            RemoteThumbnailImage(
                                                url = coverUrl,
                                                maxDim = 240,
                                                placeholderColor = Color(0xFFE2E8F0),
                                                modifier = Modifier.fillMaxSize()
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.BottomEnd)
                                                    .padding(3.dp)
                                                    .clip(RoundedCornerShape(5.dp))
                                                    .background(Color(0xBC0F172A))
                                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                                            ) {
                                                Text(
                                                    text = "${photoCount}张",
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White
                                                )
                                            }
                                        }
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .width(64.dp)
                                                .height(46.dp)
                                                .clip(RoundedCornerShape(9.dp))
                                                .background(Color(0xFFF8FAFC))
                                                .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(9.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.CameraAlt,
                                                contentDescription = "待补图",
                                                tint = Color(0xFF94A3B8),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }

                                    // Spot Title + Japanese Name + Subtle 6dp Category Dot
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = spot.nameZh.ifBlank { spot.nameJa },
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF0F172A),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (spot.nameJa.isNotBlank() && spot.nameJa != spot.nameZh) {
                                            Text(
                                                text = spot.nameJa,
                                                fontSize = 10.5.sp,
                                                color = Color(0xFF64748B),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Row(
                                            modifier = Modifier.padding(top = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(6.dp)
                                                    .clip(CircleShape)
                                                    .background(catColor)
                                            )
                                            Text(
                                                text = cat?.label ?: "",
                                                fontSize = 10.sp,
                                                color = Color(0xFF94A3B8),
                                                maxLines = 1
                                            )
                                        }
                                    }

                                    // Right-Side Direct Quick Upload Pill
                                    Surface(
                                        onClick = {
                                            if (quickUploadingSpotId == null) {
                                                quickUploadTargetSpot = spot
                                                quickGalleryPicker.launch("image/*")
                                            }
                                        },
                                        shape = RoundedCornerShape(999.dp),
                                        color = if (photoCount == 0) Color(0xFFFFF1F2) else Color(0xFFF1F5F9)
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (isUploadingThis) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(12.dp),
                                                    strokeWidth = 1.8.dp,
                                                    color = Color(0xFFE11D48)
                                                )
                                            } else {
                                                Text(
                                                    text = "+ 传图",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (photoCount == 0) Color(0xFFE11D48) else Color(0xFF475569)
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
    }

    // Owner Collaborator Team & Requests Manager Sheet (Compact Apple Grouped Redesign)
    if (showCollabManagerSheet && adminRole == "owner") {
        val collabSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val pendingReqs = remember(collabRequests) { collabRequests.filter { it.status == "pending" } }

        ModalBottomSheet(
            onDismissRequest = {
                showCollabManagerSheet = false
                showCollabAddForm = false
            },
            sheetState = collabSheetState,
            containerColor = Color(0xFFF5F5F4),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header Row with Collapsible "+ 添加" Pill
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "协作者管理",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                    Surface(
                        onClick = { showCollabAddForm = !showCollabAddForm },
                        shape = RoundedCornerShape(999.dp),
                        color = if (showCollabAddForm) Color(0xFFE2E8F0) else Color(0xFFE11D48)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (!showCollabAddForm) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Text(
                                text = if (showCollabAddForm) "收起" else "添加",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (showCollabAddForm) Color(0xFF475569) else Color.White
                            )
                        }
                    }
                }

                // Collapsible Compact Add Form (Hidden by default!)
                AnimatedVisibility(visible = showCollabAddForm) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, Color(0x0D0F172A)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = newCollabEmail,
                                onValueChange = { newCollabEmail = it },
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp),
                                placeholder = { Text("对方登录邮箱（如 xxx@gmail.com）", fontSize = 12.sp) },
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
                                                showCollabAddForm = false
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
                                    Text("确认", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                if (loadingAdminTeam) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color(0xFFE11D48))
                        Spacer(Modifier.width(8.dp))
                        Text("正在加载团队名单...", fontSize = 12.sp, color = Color(0xFF64748B))
                    }
                } else {
                    // Pending Collaborator Requests (only visible when pending > 0)
                    if (pendingReqs.isNotEmpty()) {
                        Text(
                            text = "待审核申请 · ${pendingReqs.size}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFBE123C),
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, Color(0xFFFECDD3)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                pendingReqs.forEachIndexed { idx, req ->
                                    if (idx > 0) {
                                        HorizontalDivider(color = Color(0xFFFFF1F2))
                                    }
                                    Column(
                                        modifier = Modifier.padding(13.dp),
                                        verticalArrangement = Arrangement.spacedBy(7.dp)
                                    ) {
                                        Text(
                                            text = "${req.nickname.ifBlank { "莲之空旅人" }} · ${req.email}",
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF0F172A)
                                        )
                                        if (req.reason.isNotBlank()) {
                                            Text(
                                                text = req.reason,
                                                fontSize = 11.5.sp,
                                                color = Color(0xFF64748B)
                                            )
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Surface(
                                                onClick = {
                                                    if (adminTeamBusy) return@Surface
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
                                                shape = RoundedCornerShape(999.dp),
                                                color = Color(0xFF059669)
                                            ) {
                                                Text(
                                                    text = "通过授权",
                                                    fontSize = 11.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White,
                                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 6.dp)
                                                )
                                            }
                                            Surface(
                                                onClick = {
                                                    if (adminTeamBusy) return@Surface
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
                                                shape = RoundedCornerShape(999.dp),
                                                color = Color(0xFFF1F5F9)
                                            ) {
                                                Text(
                                                    text = "拒绝",
                                                    fontSize = 11.5.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = Color(0xFF64748B),
                                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 6.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Unified White Grouped Team Members Card (Soft Role Pills + Initial Avatars)
                    Text(
                        text = "团队成员 · ${adminMembers.size} 人",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF94A3B8),
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, Color(0x0D0F172A)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            adminMembers.forEachIndexed { idx, member ->
                                val isOwner = member.role == "owner"
                                val initial = member.email.firstOrNull()?.uppercase() ?: "U"
                                if (idx > 0) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(start = 56.dp),
                                        color = Color(0xFFF1F5F9)
                                    )
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 13.dp, vertical = 11.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(if (isOwner) Color(0xFFFFF1F2) else Color(0xFFEEF2FF)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = initial,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (isOwner) Color(0xFFBE123C) else Color(0xFF4338CA)
                                        )
                                    }

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = member.email,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF0F172A),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = member.note?.takeIf { it.isNotBlank() }
                                                ?: if (isOwner) "主开发者 · 全站管理权限" else "图库协作者",
                                            fontSize = 11.sp,
                                            color = Color(0xFF94A3B8),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = if (isOwner) Color(0xFFFFF1F2) else Color(0xFFEEF2FF)
                                    ) {
                                        Text(
                                            text = if (isOwner) "开发者" else "协作者",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isOwner) Color(0xFFBE123C) else Color(0xFF4338CA),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }

                                    if (!isOwner) {
                                        IconButton(
                                            enabled = !adminTeamBusy,
                                            modifier = Modifier.size(30.dp),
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
                                                tint = Color(0xFF94A3B8),
                                                modifier = Modifier.size(18.dp)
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
