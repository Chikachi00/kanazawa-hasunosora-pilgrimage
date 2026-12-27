package com.chikachi.hasunosora.pilgrimage.ui

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.pm.PackageInfoCompat
import androidx.core.view.WindowCompat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import com.chikachi.hasunosora.pilgrimage.R
import com.chikachi.hasunosora.pilgrimage.data.AppVersionInfo
import com.chikachi.hasunosora.pilgrimage.data.LocalProfile
import com.chikachi.hasunosora.pilgrimage.data.PilgrimageRepository
import com.chikachi.hasunosora.pilgrimage.data.SpotEditLogItem
import com.chikachi.hasunosora.pilgrimage.model.MapViewportBounds
import com.chikachi.hasunosora.pilgrimage.model.RegionConfig
import com.chikachi.hasunosora.pilgrimage.model.Spot
import com.chikachi.hasunosora.pilgrimage.util.ApkUpdateInstaller
import com.chikachi.hasunosora.pilgrimage.util.SpotSearchMatcher
import java.io.File
import kotlinx.coroutines.Job
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import com.chikachi.hasunosora.pilgrimage.util.UserLocationHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.URL

// 3-3-3 unit order: CB (花帆/梢/吟子) -> mcp (瑠璃乃/慈/姬芽) -> dc (沙耶香/缀理/小铃)
private fun categoryAvatarRes(id: String): Int = when (id) {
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

private fun haversineMeters(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
    val r = 6371000.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLng = Math.toRadians(lng2 - lng1)
    val a = sin(dLat / 2).pow(2) +
        cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLng / 2).pow(2)
    return 2 * r * atan2(sqrt(a), sqrt(1 - a))
}

private fun formatDistanceLabel(meters: Double): String =
    if (meters < 1000.0) "${meters.toInt()}m" else String.format("%.1fkm", meters / 1000.0)

private fun openGoogleMapsCoords(context: Context, lat: Double, lng: Double) {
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

private enum class BottomTab(val label: String, val icon: ImageVector) {
    MAP("地图", Icons.Default.Map),
    FAVORITES("收藏", Icons.Default.FavoriteBorder),
    PROFILE("我的", Icons.Default.Person)
}

private fun parseHexColor(hex: String, fallback: Color = Color(0xFFE11D48)): Color =
    try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (_: Exception) {
        fallback
    }

private fun openGoogleMaps(context: Context, spot: Spot, ignoreLegacyQuery: Boolean = false) {
    val primaryName = spot.nameJa.ifBlank { spot.nameZh }.trim()
    val query = if (ignoreLegacyQuery) {
        primaryName
    } else {
        spot.googleQuery?.takeIf { it.isNotBlank() } ?: primaryName
    }
    val geoUri = if (query.isBlank()) {
        Uri.parse("geo:${spot.lat},${spot.lng}?q=${spot.lat},${spot.lng}")
    } else {
        // Bias search around the spot's exact coordinates so Google Maps opens the
        // real store/POI detail page instead of dropping a coordinate-only pin.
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

private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("spot_name", text))
    Toast.makeText(context, "已复制：$text", Toast.LENGTH_SHORT).show()
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun PilgrimageScreen(repository: PilgrimageRepository) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val baseSpots = remember { repository.loadSpots() }
    val authSession by repository.authSessionFlow.collectAsState(initial = null)
    var globalMediaOverrides by remember { mutableStateOf<Map<String, List<String>>>(emptyMap()) }
    var globalCoordOverrides by remember { mutableStateOf<Map<String, Pair<Double, Double>>>(emptyMap()) }
    var globalMetaOverrides by remember { mutableStateOf<Map<String, com.chikachi.hasunosora.pilgrimage.data.SpotMetaOverrideRow>>(emptyMap()) }
    var customSpots by remember { mutableStateOf<List<Spot>>(emptyList()) }
    var cloudCacheHydrated by remember { mutableStateOf(false) }
    var cloudRemoteSynced by remember { mutableStateOf(false) }
    var adminRole by remember { mutableStateOf<String?>(null) }
    var collabRequestStatus by remember { mutableStateOf<String?>(null) }
    var uploadingAvatar by remember { mutableStateOf(false) }
    var availableUpdateDialog by remember { mutableStateOf<AppVersionInfo?>(null) }
    var updateDownloadJob by remember { mutableStateOf<Job?>(null) }
    var updateDownloading by remember { mutableStateOf(false) }
    var updateDownloadedBytes by remember { mutableStateOf(0L) }
    var updateTotalBytes by remember { mutableStateOf(-1L) }
    var updateDownloadError by remember { mutableStateOf<String?>(null) }
    var downloadedApkFile by remember { mutableStateOf<File?>(null) }

    val (installedVersionName, installedVersionCode) = remember {
        runCatching {
            val info = context.packageManager.getPackageInfo(context.packageName, 0)
            (info.versionName ?: "1.0.0") to PackageInfoCompat.getLongVersionCode(info).toInt()
        }.getOrDefault("1.0.0" to 1)
    }

    LaunchedEffect(Unit) {
        // 1. Instantly hydrate from local disk cache so newly added spots & edits work 100% offline
        repository.loadCloudSpotsCache()?.let { cached ->
            if (cached.mediaOverrides.isNotEmpty()) globalMediaOverrides = cached.mediaOverrides
            if (cached.coordOverrides.isNotEmpty()) {
                globalCoordOverrides = cached.coordOverrides.mapValues { (_, c) -> c.lat to c.lng }
            }
            if (cached.metaOverrides.isNotEmpty()) globalMetaOverrides = cached.metaOverrides
            if (cached.customSpots.isNotEmpty()) customSpots = cached.customSpots
            if (cached.focusByUrl.isNotEmpty()) SpotFocusStore.merge(cached.focusByUrl)
        }
        cloudCacheHydrated = true

        // 2. Refresh latest cloud spots & overrides in parallel when online
        coroutineScope {
            val mediaDeferred = async { repository.supabase.fetchGlobalSpotMedia() }
            val coordsDeferred = async { repository.supabase.fetchGlobalSpotCoords() }
            val metaDeferred = async { repository.supabase.fetchGlobalSpotMeta() }
            val customDeferred = async { repository.supabase.fetchCustomSpots() }
            val versionDeferred = async { repository.supabase.checkLatestAppVersion() }

            var anyRemoteOk = false
            mediaDeferred.await().onSuccess { overrides ->
                anyRemoteOk = true
                if (overrides.isNotEmpty()) globalMediaOverrides = overrides
            }
            coordsDeferred.await().onSuccess { coords ->
                anyRemoteOk = true
                if (coords.isNotEmpty()) globalCoordOverrides = coords
            }
            metaDeferred.await().onSuccess { metas ->
                anyRemoteOk = true
                if (metas.isNotEmpty()) globalMetaOverrides = metas
            }
            customDeferred.await().onSuccess { added ->
                anyRemoteOk = true
                customSpots = added
            }
            if (anyRemoteOk) cloudRemoteSynced = true
            // Silent non-blocking update check on startup
            versionDeferred.await().onSuccess { remote ->
                val hasNew = if (remote.versionCode > 0) {
                    remote.versionCode > installedVersionCode
                } else {
                    remote.versionName.trim() != installedVersionName.trim()
                }
                if (hasNew) {
                    availableUpdateDialog = remote
                }
            }
        }
    }

    // Automatically persist latest cloud spots & overrides to disk whenever they change
    LaunchedEffect(
        cloudCacheHydrated,
        cloudRemoteSynced,
        customSpots,
        globalMediaOverrides,
        globalCoordOverrides,
        globalMetaOverrides,
        SpotFocusStore.byUrl
    ) {
        if (!cloudCacheHydrated) return@LaunchedEffect
        if (!cloudRemoteSynced && customSpots.isEmpty() && globalMediaOverrides.isEmpty() && globalCoordOverrides.isEmpty() && globalMetaOverrides.isEmpty()) {
            return@LaunchedEffect
        }
        repository.saveCloudSpotsCache(
            customSpots = customSpots,
            mediaOverrides = globalMediaOverrides,
            coordOverrides = globalCoordOverrides,
            metaOverrides = globalMetaOverrides,
            focusByUrl = SpotFocusStore.byUrl
        )
    }
    LaunchedEffect(authSession?.userId, authSession?.email) {
        val session = authSession
        adminRole = if (session != null && session.email.isNotBlank()) {
            repository.fetchAdminRoleWithAutoRefresh()
        } else {
            null
        }
        collabRequestStatus = if (session != null && adminRole == null) {
            repository.fetchMyCollaboratorStatus()
        } else {
            null
        }
    }

    val allSpots = remember(baseSpots, customSpots, globalMediaOverrides, globalCoordOverrides, globalMetaOverrides) {
        val combined = if (customSpots.isEmpty()) baseSpots else customSpots + baseSpots
        if (globalMediaOverrides.isEmpty() && globalCoordOverrides.isEmpty() && globalMetaOverrides.isEmpty()) combined
        else combined.map { s ->
            val mediaUrls = globalMediaOverrides[s.id]
            val coord = globalCoordOverrides[s.id]
            val meta = globalMetaOverrides[s.id]
            if (mediaUrls == null && coord == null && meta == null) s
            else s.copy(
                nameZh = meta?.nameZh?.takeIf { it.isNotBlank() } ?: s.nameZh,
                nameJa = meta?.nameJa?.takeIf { it.isNotBlank() } ?: s.nameJa,
                sourceTag = meta?.sourceTag?.takeIf { it.isNotBlank() } ?: s.sourceTag,
                regionId = meta?.regionId?.takeIf { it.isNotBlank() } ?: s.regionId,
                placeType = meta?.placeType?.takeIf { it.isNotBlank() } ?: s.placeType,
                description = meta?.description ?: s.description,
                hours = if (meta != null && meta.hours != null) meta.hours.takeIf { it.isNotBlank() } else s.hours,
                closedDays = meta?.closedDays ?: s.closedDays,
                status = meta?.status?.takeIf { it.isNotBlank() } ?: s.status,
                lat = coord?.first ?: s.lat,
                lng = coord?.second ?: s.lng,
                image = mediaUrls?.firstOrNull() ?: s.image,
                gallery = mediaUrls ?: s.gallery
            )
        }
    }
    val categories = remember { repository.loadCategories() }
    val regionsFile = remember { repository.loadRegions() }
    val checkedIds by repository.checkedIdsFlow.collectAsState(initial = emptySet())
    val checkedDates by repository.checkedDatesFlow.collectAsState(initial = emptyMap())
    val unlockedStamps by repository.unlockedStampsFlow.collectAsState(initial = emptyMap())
    val favoriteIds by repository.favoriteIdsFlow.collectAsState(initial = emptySet())
    val profile by repository.profileFlow.collectAsState(initial = LocalProfile())
    val localePref by repository.localePrefFlow.collectAsState(initial = "auto")
    val strings = remember(localePref) { resolveAppStrings(localePref) }

    val mapController = remember { MapController() }

    val defaultRegion = remember(regionsFile) {
        regionsFile.regions.find { it.id == regionsFile.defaultRegionId }
            ?: regionsFile.regions.first()
    }
    val kanazawaRegion = remember(regionsFile) {
        regionsFile.regions.find { it.id == "kanazawa" }
    }

    var currentTab by remember { mutableStateOf(BottomTab.MAP) }
    var searchQuery by remember { mutableStateOf("") }
    var activeCategories by remember { mutableStateOf<Set<String>>(emptySet()) }
    var viewportBounds by remember { mutableStateOf<MapViewportBounds?>(null) }
    var selectedSpot by remember { mutableStateOf<Spot?>(null) }
    var pickedPoint by remember { mutableStateOf<Pair<Double, Double>?>(null) }
    var userLocation by remember { mutableStateOf<Pair<Double, Double>?>(null) }
    var locatingUser by remember { mutableStateOf(false) }
    var showKanazawaWelcome by remember { mutableStateOf(false) }
    var kanazawaWelcomeIsTest by remember { mutableStateOf(false) }
    var kanazawaWelcomeCoords by remember { mutableStateOf<Pair<Double, Double>?>(null) }
    var sortByNearest by remember { mutableStateOf(false) }
    var checkinBurstTick by remember { mutableStateOf(0) }
    var checkinBurstColor by remember { mutableStateOf(Color(0xFFE11D48)) }
    var unlockedLandmarkDialog by remember { mutableStateOf<Triple<KanazawaLandmarkStamp, String, Boolean>?>(null) }

    // 5 Kanazawa landmark 200m–250m easter egg stamps (including Utatsuyama Miharashidai)
    suspend fun maybeUnlockLandmarkStamps(lat: Double, lng: Double) {
        val todayStr = java.text.SimpleDateFormat("yyyy.MM.dd", java.util.Locale.US).format(java.util.Date())
        for (lm in KANAZAWA_LANDMARK_STAMPS) {
            if (haversineMeters(lat, lng, lm.lat, lm.lng) <= lm.radiusMeters) {
                if (repository.unlockLandmarkStamp(lm.id)) {
                    vibrateStampFeedback(context, doublePulse = true)
                    unlockedLandmarkDialog = Triple(lm, todayStr, false)
                    break
                }
            }
        }
    }

    // Kanazawa Station geofence (1.5 km around Kanazawa Sta. / Tsuzumi-mon):
    // triggers once per account per 7-day trip when first arriving at Kanazawa Station.
    suspend fun maybeTriggerKanazawaWelcome(lat: Double, lng: Double) {
        val distToKanazawaSta = haversineMeters(lat, lng, 36.578081, 136.648176)
        if (distToKanazawaSta <= 1500.0 && repository.shouldShowKanazawaWelcome(authSession?.userId)) {
            repository.markKanazawaWelcomeShown(authSession?.userId)
            kanazawaWelcomeCoords = lat to lng
            kanazawaWelcomeIsTest = false
            showKanazawaWelcome = true
        }
        maybeUnlockLandmarkStamps(lat, lng)
    }

    // Condition 1: Silent one-shot location check on app launch (no map camera jump!)
    LaunchedEffect(Unit) {
        if (UserLocationHelper.hasLocationPermission(context)) {
            UserLocationHelper.fetchCurrentLocation(context).onSuccess { (lat, lng) ->
                userLocation = lat to lng
                maybeTriggerKanazawaWelcome(lat, lng)
            }
        }
    }
    var currentRegionName by remember { mutableStateOf(defaultRegion.name) }
    var selectedWeekday by remember { mutableStateOf<String?>(null) }
    var basemapType by remember { mutableStateOf(BasemapType.LIBERTY) }
    val sheetOpenAnim = remember { Animatable(0f) }
    var sheetMode by remember { mutableStateOf(0) } // 0 = 探索, 1 = 想去
    var showMapThumbnails by remember { mutableStateOf(true) }

    var showRegionMenu by remember { mutableStateOf(false) }
    var showWeekdayMenu by remember { mutableStateOf(false) }
    var showBasemapMenu by remember { mutableStateOf(false) }
    var lightboxImages by remember { mutableStateOf<List<String>>(emptyList()) }
    var lightboxIndex by remember { mutableStateOf(0) }
    var lightboxTitle by remember { mutableStateOf("") }
    var lightboxSpotId by remember { mutableStateOf<String?>(null) }
    var pendingImageAction by remember { mutableStateOf<Triple<String, String, String>?>(null) }
    var historySpot by remember { mutableStateOf<Spot?>(null) }
    var spotHistoryLogs by remember { mutableStateOf<List<SpotEditLogItem>>(emptyList()) }
    var uploadingSpotMedia by remember { mutableStateOf(false) }
    var showSpotMediaManager by remember { mutableStateOf(false) }
    var spotImageUrlInput by remember { mutableStateOf("") }
    var showAddSpotSheet by remember { mutableStateOf(false) }
    var editingCustomSpot by remember { mutableStateOf<Spot?>(null) }
    var compareSpot by remember { mutableStateOf<Pair<Spot, List<String>>?>(null) }
    var focusEditTarget by remember { mutableStateOf<Triple<Spot, List<String>, Int>?>(null) }
    var feedbackSpot by remember { mutableStateOf<Spot?>(null) }
    var showAdminFeedbackSheet by remember { mutableStateOf(false) }

    LaunchedEffect(selectedSpot?.id) {
        showSpotMediaManager = false
        spotImageUrlInput = ""
    }

    fun applySpotMediaUpdate(spotId: String, updatedUrls: List<String>) {
        globalMediaOverrides = globalMediaOverrides + (spotId to updatedUrls)
        selectedSpot?.let { cur ->
            if (cur.id == spotId) {
                selectedSpot = cur.copy(
                    image = updatedUrls.firstOrNull() ?: cur.image,
                    gallery = updatedUrls
                )
            }
        }
    }

    val spotImagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        val targetSpot = selectedSpot
        if (uris.isEmpty() || targetSpot == null || uploadingSpotMedia) return@rememberLauncherForActivityResult
        uploadingSpotMedia = true
        scope.launch {
            val existing = globalMediaOverrides[targetSpot.id] ?: emptyList()
            val res = repository.uploadSpotImagesFromUris(targetSpot, existing, uris)
            uploadingSpotMedia = false
            res.onSuccess { updated ->
                applySpotMediaUpdate(targetSpot.id, updated)
                Toast.makeText(context, "已上传 ${uris.size} 张图片并全端同步", Toast.LENGTH_SHORT).show()
            }.onFailure { err ->
                Toast.makeText(context, err.message ?: "上传失败", Toast.LENGTH_LONG).show()
            }
        }
    }
    var loadingSpotHistory by remember { mutableStateOf(false) }

    LaunchedEffect(historySpot?.id) {
        val target = historySpot
        if (target == null) {
            spotHistoryLogs = emptyList()
            return@LaunchedEffect
        }
        loadingSpotHistory = true
        spotHistoryLogs = repository.supabase.fetchSpotEditLogs(target.id, 30).getOrDefault(emptyList())
        loadingSpotHistory = false
    }
    val haptic = LocalHapticFeedback.current

    val saveOriginalImage: (String, String) -> Unit = { url, titleHint ->
        Toast.makeText(context, "正在保存高清原图…", Toast.LENGTH_SHORT).show()
        scope.launch {
            val res = RemoteImageCache.saveOriginalToGallery(
                context = context,
                url = url,
                titleHint = titleHint
            )
            val msg = if (res.isSuccess) {
                "已保存高清原图到相册 (Pictures/Hasunosora)"
            } else {
                "保存失败：${res.exceptionOrNull()?.message}"
            }
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
    }

    val categoryMap = remember(categories) { categories.associateBy { it.id } }

    val searchMatchedSpots = remember(allSpots, searchQuery, regionsFile) {
        SpotSearchMatcher.search(allSpots, searchQuery, regionsFile.regions)
    }

    val filteredSpots = remember(searchMatchedSpots, activeCategories) {
        if (activeCategories.isEmpty()) searchMatchedSpots
        else searchMatchedSpots.filter { activeCategories.contains(it.sourceTag) }
    }

    val isSearching = searchQuery.trim().isNotEmpty()
    val visibleSpots = remember(filteredSpots, viewportBounds, isSearching) {
        if (isSearching) filteredSpots
        else {
            val b = viewportBounds
            if (b == null) filteredSpots.filter { it.regionId == defaultRegion.id }
            else filteredSpots.filter { b.contains(it.lat, it.lng) }
        }
    }

    val sheetSpots = remember(visibleSpots, allSpots, favoriteIds, sheetMode, sortByNearest, userLocation) {
        val base = if (sheetMode == 0) visibleSpots else allSpots.filter { favoriteIds.contains(it.id) }
        val uLoc = userLocation
        if (sortByNearest && uLoc != null) {
            base.sortedBy { haversineMeters(uLoc.first, uLoc.second, it.lat, it.lng) }
        } else {
            base
        }
    }

    val viewportCounts = remember(searchMatchedSpots, viewportBounds, isSearching) {
        val pool = if (isSearching) searchMatchedSpots
        else {
            val b = viewportBounds
            if (b == null) searchMatchedSpots.filter { it.regionId == defaultRegion.id }
            else searchMatchedSpots.filter { b.contains(it.lat, it.lng) }
        }
        pool.groupingBy { it.sourceTag }.eachCount()
    }

    val nearbySpots = remember(pickedPoint, filteredSpots, allSpots) {
        val pt = pickedPoint ?: return@remember emptyList()
        val pool = if (filteredSpots.isNotEmpty()) filteredSpots else allSpots
        pool.map { spot ->
            spot to haversineMeters(pt.first, pt.second, spot.lat, spot.lng)
        }.sortedBy { it.second }.take(6)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Keep MapView mounted underneath so switching tabs never reloads map tiles
        MapViewContainer(
            modifier = Modifier.fillMaxSize(),
            controller = mapController,
            spots = filteredSpots,
            categories = categories,
            selectedSpotId = selectedSpot?.id,
            pickedPoint = pickedPoint,
            userLocation = userLocation,
            checkedIds = checkedIds,
            selectedWeekday = selectedWeekday,
            basemapType = basemapType,
            initialLat = defaultRegion.lat,
            initialLng = defaultRegion.lng,
            initialZoom = defaultRegion.zoom,
            onSelectSpot = { spot ->
                selectedSpot = spot
                if (spot != null) {
                    pickedPoint = null
                    mapController.animateTo(spot.lat, spot.lng, 16.2)
                }
            },
            onMapBlankClick = { lat, lng ->
                selectedSpot = null
                pickedPoint = lat to lng
            },
            onBoundsChanged = { viewportBounds = it }
        )

        if (currentTab == BottomTab.MAP) {
            // Isolated Floating Map Thumbnail Overlay (zero parent recomposition on pan/zoom!)
            if (showMapThumbnails && selectedSpot == null && visibleSpots.isNotEmpty()) {
                MapThumbnailOverlay(
                    mapController = mapController,
                    visibleSpots = visibleSpots,
                    categoryMap = categoryMap,
                    selectedSpotId = selectedSpot?.id,
                    onSelectSpot = { spot ->
                        pickedPoint = null
                        selectedSpot = spot
                    }
                )
            }
            // Top Pill Search Bar + 9 Source Category Circular Badges
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Full-width Pill Search Bar (inspired by clean iOS/Anitabi mobile design)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    shape = RoundedCornerShape(999.dp),
                    color = Color.White.copy(alpha = 0.96f),
                    shadowElevation = 6.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // City Quick Jump Trigger on left of pill
                        Box {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable { showRegionMenu = true }
                                    .padding(horizontal = 4.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = "切换城市",
                                    tint = Color(0xFF0F172A),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(2.dp))
                                Text(
                                    text = currentRegionName,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0F172A)
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .padding(horizontal = 8.dp)
                                .width(1.dp)
                                .height(18.dp)
                                .background(Color(0xFFE2E8F0))
                        )

                        Box(modifier = Modifier.weight(1f)) {
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = strings.searchPlaceholder,
                                    fontSize = 13.sp,
                                    color = Color(0xFF94A3B8),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = {
                                    searchQuery = it
                                    if (it.isNotBlank()) {
                                        sheetMode = 0
                                        if (sheetOpenAnim.value < 180f) {
                                            scope.launch {
                                                sheetOpenAnim.animateTo(
                                                    235f,
                                                    spring(dampingRatio = 0.80f, stiffness = 340f)
                                                )
                                            }
                                        }
                                    }
                                },
                                singleLine = true,
                                textStyle = TextStyle(
                                    fontSize = 13.sp,
                                    color = Color(0xFF0F172A)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { searchQuery = "" },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "清空",
                                    tint = Color(0xFF64748B),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        } else {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "搜索",
                                tint = Color(0xFF334155),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // Horizontal Hasunosora Chibi Avatar + Label + Count Pill Bar (Mobile-native style)
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    if (activeCategories.isNotEmpty()) {
                        item(key = "__clear__") {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color(0xFFE11D48),
                                shadowElevation = 3.dp,
                                modifier = Modifier
                                    .height(36.dp)
                                    .clip(RoundedCornerShape(50))
                                    .clickable { activeCategories = emptySet() }
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = strings.clearFilter,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }

                    items(categories, key = { it.id }) { cat ->
                        val isSelected = activeCategories.contains(cat.id)
                        val isDimmed = activeCategories.isNotEmpty() && !isSelected
                        val count = viewportCounts[cat.id] ?: 0
                        val catColor = parseHexColor(cat.color)
                        val catBgColor = parseHexColor(cat.bgColor)

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = if (isDimmed) 0.72f else 0.96f),
                            shadowElevation = if (isSelected) 5.dp else 2.dp,
                            modifier = Modifier
                                .height(36.dp)
                                .clip(RoundedCornerShape(50))
                                .border(
                                    width = if (isSelected) 1.8.dp else 1.dp,
                                    color = if (isSelected) catColor else Color(0xFFE2E8F0),
                                    shape = RoundedCornerShape(50)
                                )
                                .clickable {
                                    activeCategories = if (isSelected) {
                                        activeCategories - cat.id
                                    } else {
                                        activeCategories + cat.id
                                    }
                                }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(start = 4.dp, end = 8.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = categoryAvatarRes(cat.id)),
                                    contentDescription = cat.label,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .border(1.dp, catColor.copy(alpha = 0.45f), CircleShape)
                                )
                                Text(
                                    text = strings.categoryLabels[cat.id] ?: cat.label,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1E293B).copy(alpha = if (isDimmed) 0.65f else 1f),
                                    maxLines = 1
                                )
                                val isLightAccent = cat.id == "activity" || cat.id == "other"
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(if (isSelected) catColor else catBgColor)
                                        .padding(horizontal = 6.dp, vertical = 2.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = count.toString(),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = when {
                                            isSelected && isLightAccent -> Color(0xFF291C07)
                                            isSelected -> Color.White
                                            isLightAccent -> Color(0xFF9A6700)
                                            else -> catColor
                                        },
                                        lineHeight = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Right-side Floating Circular Controls (Compass when rotated, Photos, Layers, Weekday, Reset Kanazawa, Zoom +/-)
            val mapBearing = mapController.bearing.doubleValue
            val normalizedBearing = ((mapBearing % 360.0) + 360.0) % 360.0
            val isOffNorth = normalizedBearing > 1.0 && normalizedBearing < 359.0

            Column(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.End
            ) {
                // Auto-appearing Compass Needle (shows when rotated away from North, tap to reset to 0°)
                AnimatedVisibility(
                    visible = isOffNorth,
                    enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.75f, animationSpec = tween(200)),
                    exit = fadeOut(tween(160)) + scaleOut(targetScale = 0.75f, animationSpec = tween(180))
                ) {
                    Surface(
                        onClick = { mapController.resetNorth() },
                        modifier = Modifier.size(42.dp),
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.96f),
                        shadowElevation = 5.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Canvas(
                                modifier = Modifier
                                    .size(22.dp)
                                    .graphicsLayer {
                                        rotationZ = -mapBearing.toFloat()
                                    }
                            ) {
                                val cx = size.width / 2f
                                val cy = size.height / 2f
                                val halfW = size.width * 0.21f
                                val tipPad = size.height * 0.04f

                                // North needle (Hasunosora rose-red)
                                val northPath = Path().apply {
                                    moveTo(cx, tipPad)
                                    lineTo(cx + halfW, cy)
                                    lineTo(cx - halfW, cy)
                                    close()
                                }
                                drawPath(northPath, color = Color(0xFFE11D48))

                                // South needle (cool slate gray)
                                val southPath = Path().apply {
                                    moveTo(cx, size.height - tipPad)
                                    lineTo(cx + halfW, cy)
                                    lineTo(cx - halfW, cy)
                                    close()
                                }
                                drawPath(southPath, color = Color(0xFFCBD5E1))

                                // Center pivot dot
                                drawCircle(
                                    color = Color.White,
                                    radius = size.width * 0.08f
                                )
                            }
                        }
                    }
                }

                // Map Floating Thumbnail Toggle Button (Pink-tinted when active, matching reference)
                Surface(
                    onClick = { showMapThumbnails = !showMapThumbnails },
                    modifier = Modifier.size(42.dp),
                    shape = CircleShape,
                    color = if (showMapThumbnails) Color(0xFFFFF1F2) else Color.White.copy(alpha = 0.96f),
                    shadowElevation = 5.dp
                ) {
                    Box(
                        modifier = Modifier.border(
                            width = if (showMapThumbnails) 1.5.dp else 0.dp,
                            color = if (showMapThumbnails) Color(0xFFFDA4AF) else Color.Transparent,
                            shape = CircleShape
                        ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhotoLibrary,
                            contentDescription = "切换地图缩略图显示",
                            tint = if (showMapThumbnails) Color(0xFFE11D48) else Color(0xFF475569),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Admin/Collaborator Quick "+ Add Spot" Circle (Matches Hasutabi white/rose floating toolbar)
                if (adminRole != null) {
                    Surface(
                        onClick = { showAddSpotSheet = true },
                        modifier = Modifier.size(42.dp),
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.96f),
                        shadowElevation = 5.dp
                    ) {
                        Box(
                            modifier = Modifier.border(
                                width = 1.dp,
                                color = Color(0xFFFECDD3),
                                shape = CircleShape
                            ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "新增巡礼地点",
                                tint = Color(0xFFE11D48),
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                }

                // Basemap Layers Circle
                Box {
                    Surface(
                        onClick = { showBasemapMenu = true },
                        modifier = Modifier.size(42.dp),
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.96f),
                        shadowElevation = 5.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Layers,
                                contentDescription = "切换底图",
                                tint = Color(0xFF0F172A),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // Weekday Closed-Day Circle (Dark contrast circle like reference)
                Box {
                    Surface(
                        onClick = { showWeekdayMenu = true },
                        modifier = Modifier.size(42.dp),
                        shape = CircleShape,
                        color = if (selectedWeekday != null) Color(0xFFE11D48) else Color(0xFF0F172A),
                        shadowElevation = 5.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (selectedWeekday != null) {
                                Text(
                                    text = WEEKDAY_OPTIONS.find { it.first == selectedWeekday }?.second?.takeLast(1) ?: "休",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.CalendarMonth,
                                    contentDescription = "定休日提醒",
                                    tint = Color.White,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                }

                // On-demand GPS Locate Me button (matching Web HUD circle style; zero background tracking)
                val triggerLocateUser: () -> Unit = {
                    if (!locatingUser) {
                        locatingUser = true
                        scope.launch {
                            val res = UserLocationHelper.fetchCurrentLocation(context)
                            locatingUser = false
                            res.onSuccess { (lat, lng) ->
                                userLocation = lat to lng
                                mapController.animateTo(lat, lng, 15.8)
                                val nearest = allSpots
                                    .map { it to haversineMeters(lat, lng, it.lat, it.lng) }
                                    .minByOrNull { it.second }
                                val msg = if (nearest != null) {
                                    "已定位 · 距最近圣地「${nearest.first.localizedTitle(strings.code)}」${formatDistanceLabel(nearest.second)}"
                                } else {
                                    "已定位到当前位置"
                                }
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                // Condition 2: Trigger Kanazawa Station arrival ticket if within 1.5 km & not in cooldown
                                maybeTriggerKanazawaWelcome(lat, lng)
                            }.onFailure { err ->
                                Toast.makeText(context, err.message ?: "定位失败", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
                val locationPermissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestMultiplePermissions()
                ) { grants ->
                    val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                        grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
                    if (granted) {
                        triggerLocateUser()
                    } else {
                        Toast.makeText(context, "未授予位置权限，无法定位当前位置", Toast.LENGTH_SHORT).show()
                    }
                }

                Surface(
                    onClick = {
                        if (UserLocationHelper.hasLocationPermission(context)) {
                            triggerLocateUser()
                        } else {
                            locationPermissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        }
                    },
                    modifier = Modifier.size(42.dp),
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.96f),
                    shadowElevation = 5.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (locatingUser) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = Color(0xFF0284C7)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.MyLocation,
                                contentDescription = "定位到我的位置",
                                tint = if (userLocation != null) Color(0xFF0284C7) else Color(0xFF0F172A),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // Compact Zoom Controls
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White.copy(alpha = 0.96f),
                    shadowElevation = 5.dp
                ) {
                    Column {
                        IconButton(
                            onClick = { mapController.zoomBy(1.0) },
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "放大", tint = Color(0xFF334155))
                        }
                        IconButton(
                            onClick = { mapController.zoomBy(-1.0) },
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = "缩小", tint = Color(0xFF334155))
                        }
                    }
                }
            }

            // Peekable White Bottom Sheet + Arbitrary Picked-Point Nearby Card (Smooth GPU Cross-Slide, zero flash!)
            val activePicked = pickedPoint
            val showNearbyCard = activePicked != null && nearbySpots.isNotEmpty()
            var lastPickedPoint by remember { mutableStateOf<Pair<Double, Double>?>(null) }
            var lastNearbySpots by remember { mutableStateOf<List<Pair<Spot, Double>>>(emptyList()) }
            if (showNearbyCard && activePicked != null) {
                lastPickedPoint = activePicked
                lastNearbySpots = nearbySpots
            }

            // Pure GPU hide-progress for the bottom drawer while nearby card is visible
            val drawerHideProgress by animateFloatAsState(
                targetValue = if (showNearbyCard) 1f else 0f,
                animationSpec = spring(dampingRatio = 0.82f, stiffness = 340f),
                label = "drawerHideForNearby"
            )

            // 1) Bottom Drawer (kept mounted so it smoothly glides down/up instead of flashing back!)
            run {
                val sheetDensity = LocalDensity.current
                val sheetMaxOpenDp = 410f
                val sheetDetents = remember { listOf(0f, 235f, 410f) }
                val sheetSpringSpec = remember { spring<Float>(dampingRatio = 0.80f, stiffness = 340f) }
                val isSheetOpen by remember { derivedStateOf { sheetOpenAnim.value > 24f } }
                var isDraggingSheet by remember { mutableStateOf(false) }
                val handleWidthDp by animateDpAsState(
                    targetValue = if (isDraggingSheet) 52.dp else 40.dp,
                    animationSpec = spring(dampingRatio = 0.78f, stiffness = 420f),
                    label = "sheetHandleWidth"
                )
                val chevronRotation by animateFloatAsState(
                    targetValue = if (isSheetOpen) 180f else 0f,
                    animationSpec = spring(dampingRatio = 0.80f, stiffness = 380f),
                    label = "sheetChevron"
                )

                fun rubberBandSheet(value: Float, min: Float, max: Float): Float = when {
                    value < min -> min - (1f - exp(-(min - value) / 70f)) * 34f
                    value > max -> max + (1f - exp(-(value - max) / 70f)) * 34f
                    else -> value
                }

                // Subtle map scrim that fades in only when expanding past half-open (pure draw-phase)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            alpha = ((sheetOpenAnim.value - 220f) / (sheetMaxOpenDp - 220f))
                                .coerceIn(0f, 1f) * 0.18f * (1f - drawerHideProgress)
                        }
                        .background(Color(0xFF0F172A))
                )

                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .graphicsLayer {
                            val baseY = with(sheetDensity) { (sheetMaxOpenDp - sheetOpenAnim.value).dp.toPx() }
                            val hideShift = with(sheetDensity) { (sheetOpenAnim.value + 160f).dp.toPx() } * drawerHideProgress
                            translationY = baseY + hideShift
                            alpha = (1f - drawerHideProgress * 1.15f).coerceIn(0f, 1f)
                        },
                    shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
                    color = Color.White.copy(alpha = 0.98f),
                    shadowElevation = 14.dp
                ) {
                    Column(
                        modifier = Modifier
                            .navigationBarsPadding()
                            .padding(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 86.dp)
                    ) {
                        // Continuous drag header with VelocityTracker + rubber-band overscroll
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .pointerInput(Unit) {
                                    val velocityTracker = VelocityTracker()
                                    var rawDragDp = 0f
                                    var cumulativeDragPx = 0f
                                    detectVerticalDragGestures(
                                        onDragStart = {
                                            velocityTracker.resetTracking()
                                            rawDragDp = sheetOpenAnim.value
                                            cumulativeDragPx = 0f
                                            isDraggingSheet = true
                                        },
                                        onDragCancel = {
                                            isDraggingSheet = false
                                            val nearest = sheetDetents.minByOrNull { abs(sheetOpenAnim.value - it) } ?: 0f
                                            scope.launch {
                                                sheetOpenAnim.animateTo(nearest, animationSpec = sheetSpringSpec)
                                            }
                                        },
                                        onDragEnd = {
                                            isDraggingSheet = false
                                            val velocityDpPerSec = (-velocityTracker.calculateVelocity().y / sheetDensity.density)
                                                .coerceIn(-1800f, 1800f)
                                            val projected = sheetOpenAnim.value + velocityDpPerSec * 0.16f
                                            val targetDetent = sheetDetents.minByOrNull { abs(projected - it) } ?: 0f
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            scope.launch {
                                                sheetOpenAnim.animateTo(
                                                    targetValue = targetDetent,
                                                    animationSpec = sheetSpringSpec,
                                                    initialVelocity = velocityDpPerSec
                                                )
                                            }
                                        },
                                        onVerticalDrag = { change, dragAmount ->
                                            cumulativeDragPx += dragAmount
                                            velocityTracker.addPosition(change.uptimeMillis, Offset(0f, cumulativeDragPx))
                                            val deltaDp = dragAmount / sheetDensity.density
                                            rawDragDp -= deltaDp
                                            val damped = rubberBandSheet(rawDragDp, 0f, sheetMaxOpenDp)
                                            scope.launch { sheetOpenAnim.snapTo(damped) }
                                        }
                                    )
                                }
                        ) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterHorizontally)
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        scope.launch {
                                            sheetOpenAnim.animateTo(
                                                if (isSheetOpen) 0f else 235f,
                                                animationSpec = sheetSpringSpec
                                            )
                                        }
                                    }
                                    .padding(horizontal = 24.dp, vertical = 4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(handleWidthDp)
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(if (isDraggingSheet) Color(0xFF94A3B8) else Color(0xFFCBD5E1))
                                )
                            }
                            Spacer(Modifier.height(6.dp))

                            // GPU-Sliding Segmented Pill (探索 | 想去) + expand toggle
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val segTitles = listOf(
                                    "${strings.exploreLabel} (${visibleSpots.size})",
                                    "${strings.wishlistLabel} (${favoriteIds.size})"
                                )
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = Color(0xFFF1F5F9),
                                    modifier = Modifier
                                        .width(176.dp)
                                        .height(32.dp)
                                ) {
                                    BoxWithConstraints(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(3.dp)
                                    ) {
                                        val segSlotWidth = maxWidth / 2
                                        val segOffsetDp by animateDpAsState(
                                            targetValue = segSlotWidth * sheetMode,
                                            animationSpec = spring(dampingRatio = 0.80f, stiffness = 420f),
                                            label = "sheetSegSlider"
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = Color.White,
                                            shadowElevation = 2.dp,
                                            modifier = Modifier
                                                .width(segSlotWidth)
                                                .fillMaxSize()
                                                .graphicsLayer {
                                                    translationX = with(sheetDensity) { segOffsetDp.toPx() }
                                                }
                                        ) {}
                                        Row(modifier = Modifier.fillMaxSize()) {
                                            segTitles.forEachIndexed { i, title ->
                                                val active = sheetMode == i
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .fillMaxSize()
                                                        .clip(RoundedCornerShape(999.dp))
                                                        .clickable(
                                                            interactionSource = remember { MutableInteractionSource() },
                                                            indication = null
                                                        ) {
                                                            sheetMode = i
                                                            if (sheetOpenAnim.value < 120f) {
                                                                scope.launch {
                                                                    sheetOpenAnim.animateTo(
                                                                        235f,
                                                                        animationSpec = sheetSpringSpec
                                                                    )
                                                                }
                                                            }
                                                        },
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = title,
                                                        fontSize = 11.5.sp,
                                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                                        color = if (active) Color(0xFF0F172A) else Color(0xFF64748B),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    // Nearest-distance sort pill (Item 3)
                                    Surface(
                                        onClick = {
                                            if (sortByNearest) {
                                                sortByNearest = false
                                            } else if (userLocation != null) {
                                                sortByNearest = true
                                                if (sheetOpenAnim.value < 120f) {
                                                    scope.launch {
                                                        sheetOpenAnim.animateTo(235f, animationSpec = sheetSpringSpec)
                                                    }
                                                }
                                            } else if (UserLocationHelper.hasLocationPermission(context)) {
                                                sortByNearest = true
                                                scope.launch {
                                                    UserLocationHelper.fetchCurrentLocation(context).onSuccess { (lat, lng) ->
                                                        userLocation = lat to lng
                                                    }.onFailure { err ->
                                                        sortByNearest = false
                                                        Toast.makeText(context, err.message ?: "定位失败", Toast.LENGTH_SHORT).show()
                                                    }
                                                }
                                            } else {
                                                Toast.makeText(context, "请先点击右侧定位按钮授予位置权限", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        shape = RoundedCornerShape(999.dp),
                                        color = if (sortByNearest && userLocation != null) Color(0xFF0F172A) else Color(0xFFF1F5F9)
                                    ) {
                                        Text(
                                            text = if (sortByNearest && userLocation != null) "最近 ✓" else "离我最近",
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (sortByNearest && userLocation != null) Color.White else Color(0xFF475569),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                        )
                                    }

                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(999.dp))
                                            .clickable {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                scope.launch {
                                                    sheetOpenAnim.animateTo(
                                                        if (isSheetOpen) 0f else 235f,
                                                        animationSpec = sheetSpringSpec
                                                    )
                                                }
                                            }
                                            .padding(horizontal = 6.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (isSheetOpen) strings.collapseDownLabel else strings.expandUpLabel,
                                            fontSize = 11.5.sp,
                                            color = Color(0xFF64748B)
                                        )
                                        Icon(
                                            imageVector = Icons.Default.KeyboardArrowUp,
                                            contentDescription = null,
                                            tint = Color(0xFF64748B),
                                            modifier = Modifier
                                                .size(17.dp)
                                                .graphicsLayer { rotationZ = chevronRotation }
                                        )
                                    }
                                }
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(sheetMaxOpenDp.dp)
                                .graphicsLayer {
                                    alpha = (sheetOpenAnim.value / 48f).coerceIn(0f, 1f)
                                }
                        ) {
                            Spacer(Modifier.height(10.dp))
                            if (sheetSpots.isEmpty()) {
                                Text(
                                    text = if (sheetMode == 0) "当前视野没有匹配地标，可缩小地图或切换城市" else "还没有收藏想去的地标",
                                    fontSize = 12.sp,
                                    color = Color(0xFF94A3B8),
                                    modifier = Modifier.padding(vertical = 12.dp)
                                )
                            } else {
                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(3),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    items(sheetSpots, key = { it.id }) { spot ->
                                        val cat = categoryMap[spot.sourceTag]
                                        val placeEmoji = PLACE_TYPE_EMOJIS[spot.placeType]?.second ?: "📍"
                                        val isChecked = checkedIds.contains(spot.id)
                                        val isClosed = selectedWeekday != null && spot.closedDays.contains(selectedWeekday)

                                        Box(
                                            modifier = Modifier
                                                .aspectRatio(4f / 3f)
                                                .clip(RoundedCornerShape(10.dp))
                                                .border(
                                                    width = 1.5.dp,
                                                    color = parseHexColor(cat?.placeholderColor ?: "#8C706B"),
                                                    shape = RoundedCornerShape(10.dp)
                                                )
                                                .clickable {
                                                    pickedPoint = null
                                                    selectedSpot = spot
                                                }
                                        ) {
                                            RemoteThumbnailImage(
                                                url = spot.image,
                                                placeholderColor = parseHexColor(cat?.placeholderColor ?: "#8C706B"),
                                                maxDim = 360,
                                                modifier = Modifier.fillMaxSize()
                                            ) {
                                                Text(
                                                    text = placeEmoji,
                                                    fontSize = 19.sp,
                                                    modifier = Modifier.padding(bottom = 12.dp)
                                                )
                                            }

                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopStart)
                                                    .padding(4.dp)
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(parseHexColor(cat?.color ?: "#E11D48"))
                                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                                            ) {
                                                Text(
                                                    text = cat?.short ?: "",
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White
                                                )
                                            }

                                            // Live distance badge when GPS userLocation is active (Item 3)
                                            val uLoc = userLocation
                                            if (uLoc != null) {
                                                val distMeters = haversineMeters(uLoc.first, uLoc.second, spot.lat, spot.lng)
                                                Box(
                                                    modifier = Modifier
                                                        .align(Alignment.BottomEnd)
                                                        .padding(end = 4.dp, bottom = 21.dp)
                                                        .clip(RoundedCornerShape(999.dp))
                                                        .background(Color(0xB80F172A))
                                                        .padding(horizontal = 5.dp, vertical = 1.dp)
                                                ) {
                                                    Text(
                                                        text = formatDistanceLabel(distMeters),
                                                        fontSize = 8.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.White
                                                    )
                                                }
                                            }

                                            if (spot.status == "closed_permanently") {
                                                Box(
                                                    modifier = Modifier
                                                        .align(Alignment.TopEnd)
                                                        .padding(4.dp)
                                                        .clip(RoundedCornerShape(4.dp))
                                                        .background(Color(0xFFDC2626))
                                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                                ) {
                                                    Text(
                                                        text = spotClosedShortLabel(strings.code),
                                                        fontSize = 8.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.White
                                                    )
                                                }
                                            } else if (isChecked) {
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = "已打卡",
                                                    tint = Color(0xFF34D399),
                                                    modifier = Modifier
                                                        .align(Alignment.TopEnd)
                                                        .padding(4.dp)
                                                        .size(14.dp)
                                                )
                                            } else if (isClosed) {
                                                Box(
                                                    modifier = Modifier
                                                        .align(Alignment.TopEnd)
                                                        .padding(4.dp)
                                                        .clip(RoundedCornerShape(4.dp))
                                                        .background(Color(0xFFF59E0B))
                                                        .padding(horizontal = 3.dp)
                                                ) {
                                                    Text("休", fontSize = 8.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                                }
                                            }

                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.BottomCenter)
                                                    .fillMaxWidth()
                                                    .background(
                                                        Brush.verticalGradient(
                                                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f))
                                                        )
                                                    )
                                                    .padding(horizontal = 5.dp, vertical = 4.dp)
                                            ) {
                                                Text(
                                                    text = spot.nameZh.ifBlank { spot.nameJa },
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    color = Color.White,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Soft white-mist fade mask extending ALL THE WAY to the physical bottom edge (under HyperOS gesture pill!)
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .graphicsLayer {
                            alpha = (sheetOpenAnim.value / 36f).coerceIn(0f, 1f) * (1f - drawerHideProgress)
                        }
                        .background(
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.0f to Color.White.copy(alpha = 0f),
                                    0.32f to Color.White.copy(alpha = 0.90f),
                                    0.64f to Color.White.copy(alpha = 0.99f),
                                    1.0f to Color.White
                                )
                            )
                        )
                        .navigationBarsPadding()
                        .height(104.dp)
                )
            }

            // 2) Arbitrary Picked-Point Nearby Card (Smooth Spring Slide-In / Slide-Out)
            AnimatedVisibility(
                visible = showNearbyCard,
                enter = slideInVertically(
                    animationSpec = spring(dampingRatio = 0.82f, stiffness = 360f),
                    initialOffsetY = { it / 2 }
                ) + fadeIn(tween(180)),
                exit = slideOutVertically(
                    animationSpec = tween(200),
                    targetOffsetY = { it / 2 }
                ) + fadeOut(tween(150)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(bottom = 86.dp, start = 12.dp, end = 12.dp)
            ) {
                val displayPicked = activePicked ?: lastPickedPoint
                val displayNearby = if (showNearbyCard) nearbySpots else lastNearbySpots
                if (displayPicked != null && displayNearby.isNotEmpty()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White.copy(alpha = 0.97f),
                        shadowElevation = 10.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "附近最近巡礼点 · ${String.format("%.5f, %.5f", displayPicked.first, displayPicked.second)}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF475569),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { pickedPoint = null },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "关闭",
                                        tint = Color(0xFF64748B),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(displayNearby, key = { it.first.id }) { (spot, dist) ->
                                    val cat = categoryMap[spot.sourceTag]
                                    val placeEmoji = PLACE_TYPE_EMOJIS[spot.placeType]?.second ?: "📍"

                                    Box(
                                        modifier = Modifier
                                            .width(108.dp)
                                            .height(74.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable {
                                                pickedPoint = null
                                                selectedSpot = spot
                                            }
                                    ) {
                                        RemoteThumbnailImage(
                                            url = spot.image,
                                            placeholderColor = parseHexColor(cat?.placeholderColor ?: "#8C706B"),
                                            maxDim = 360,
                                            modifier = Modifier.fillMaxSize()
                                        ) {
                                            Text(
                                                text = placeEmoji,
                                                fontSize = 19.sp,
                                                modifier = Modifier.padding(bottom = 14.dp)
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopStart)
                                                .padding(4.dp)
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(parseHexColor(cat?.color ?: "#E11D48"))
                                                .padding(horizontal = 4.dp, vertical = 1.dp)
                                        ) {
                                            Text(
                                                text = cat?.short ?: "",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        }
                                        if (spot.status == "closed_permanently") {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .padding(4.dp)
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(Color(0xFFDC2626))
                                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                                            ) {
                                                Text(
                                                    text = spotClosedShortLabel(strings.code),
                                                    fontSize = 8.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White
                                                )
                                            }
                                        }
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.BottomCenter)
                                                .fillMaxWidth()
                                                .background(
                                                    Brush.verticalGradient(
                                                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.84f))
                                                    )
                                                )
                                                .padding(horizontal = 6.dp, vertical = 4.dp)
                                        ) {
                                            Column {
                                                Text(
                                                    text = formatDistanceLabel(dist),
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFFFCD34D),
                                                    lineHeight = 11.sp
                                                )
                                                Text(
                                                    text = spot.nameZh.ifBlank { spot.nameJa },
                                                    fontSize = 10.sp,
                                                    color = Color.White,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    lineHeight = 12.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val nearest = displayNearby.first()
                                OutlinedButton(
                                    onClick = {
                                        pickedPoint = null
                                        selectedSpot = nearest.first
                                        mapController.animateTo(nearest.first.lat, nearest.first.lng, 16.4)
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = "去最近点 (${formatDistanceLabel(nearest.second)})",
                                        fontSize = 12.sp,
                                        maxLines = 1
                                    )
                                }

                                Button(
                                    onClick = { openGoogleMapsCoords(context, displayPicked.first, displayPicked.second) },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE11D48)),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Navigation,
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text("谷歌导航", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Tab 2: Favorites / Wishlist + Visited
        AnimatedVisibility(
            visible = currentTab == BottomTab.FAVORITES,
            enter = fadeIn(animationSpec = tween(220)),
            exit = fadeOut(animationSpec = tween(160))
        ) {
            FavoritesTabScreen(
                profile = profile,
                allSpots = allSpots,
                categories = categories,
                categoryMap = categoryMap,
                regions = regionsFile.regions,
                favoriteIds = favoriteIds,
                checkedIds = checkedIds,
                checkedDates = checkedDates,
                userLocation = userLocation,
                onJumpToSpotOnMap = { spot ->
                    currentTab = BottomTab.MAP
                    selectedSpot = spot
                    mapController.animateTo(spot.lat, spot.lng, 16.4)
                },
                onNavigateSpot = { spot ->
                    openGoogleMaps(
                        context,
                        spot,
                        ignoreLegacyQuery = globalCoordOverrides.containsKey(spot.id) || spot.id.startsWith("custom-")
                    )
                },
                onGoExploreMap = { currentTab = BottomTab.MAP },
                onToggleFavorite = { id -> scope.launch { repository.toggleFavorite(id) } },
                strings = strings
            )
        }

        // Tab 3: Profile / Hasunosora Kanazawa Footprints Passport
        AnimatedVisibility(
            visible = currentTab == BottomTab.PROFILE,
            enter = fadeIn(animationSpec = tween(220)),
            exit = fadeOut(animationSpec = tween(160))
        ) {
            ProfileTabScreen(
                profile = profile,
                authSession = authSession,
                adminRole = adminRole,
                collabRequestStatus = collabRequestStatus,
                localePref = localePref,
                strings = strings,
                allSpots = allSpots,
                globalMediaOverrides = globalMediaOverrides,
                categories = categories,
                checkedIds = checkedIds,
                favoriteIds = favoriteIds,
                onChangeLocale = { next ->
                    scope.launch { repository.setLocalePref(next) }
                },
                onSaveProfile = { name, handle, avatar ->
                    scope.launch { repository.updateProfile(name, handle, avatar) }
                },
                onPickAvatarUri = { uri ->
                    if (!uploadingAvatar) {
                        uploadingAvatar = true
                        Toast.makeText(context, "正在导入头像…", Toast.LENGTH_SHORT).show()
                        scope.launch {
                            val res = repository.importAvatarFromUri(uri)
                            uploadingAvatar = false
                            val msg = if (res.isSuccess) {
                                if (authSession != null) "头像已更新并同步云端！" else "头像已保存到本地！"
                            } else {
                                "头像导入失败：${res.exceptionOrNull()?.message}"
                            }
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                uploadingAvatar = uploadingAvatar,
                onApplyCollaborator = { reason ->
                    scope.launch {
                        val res = repository.applyForCollaborator(reason)
                        if (res.isSuccess) {
                            collabRequestStatus = "pending"
                            Toast.makeText(context, "协作者申请已提交，请等待主开发者审核！", Toast.LENGTH_LONG).show()
                        } else {
                            Toast.makeText(context, "申请失败：${res.exceptionOrNull()?.message}", Toast.LENGTH_LONG).show()
                        }
                    }
                },
                onLoadGlobalEditLogs = {
                    repository.supabase.fetchRecentSpotEditLogs(50).getOrDefault(emptyList())
                },
                onLoadAdminTeam = {
                    repository.listAdminTeamAndRequests()
                },
                onAddCollaborator = { email, note ->
                    repository.addCollaboratorByEmail(email, note)
                },
                onRemoveCollaborator = { email ->
                    repository.removeCollaboratorByEmail(email)
                },
                onApproveCollabReq = { req ->
                    repository.approveCollaboratorReq(req)
                },
                onRejectCollabReq = { reqId ->
                    repository.rejectCollaboratorReq(reqId)
                },
                onQuickUploadSpotImages = { targetSpot, uris ->
                    val existing = globalMediaOverrides[targetSpot.id] ?: emptyList()
                    val res = repository.uploadSpotImagesFromUris(targetSpot, existing, uris)
                    res.map { updated ->
                        applySpotMediaUpdate(targetSpot.id, updated)
                    }
                },
                onCheckUpdate = {
                    repository.supabase.checkLatestAppVersion()
                },
                onShowUpdateDialog = { info ->
                    availableUpdateDialog = info
                },
                onOpenAdminFeedback = {
                    showAdminFeedbackSheet = true
                },
                onPreviewKanazawaWelcome = {
                    kanazawaWelcomeCoords = 36.578081 to 136.648176
                    kanazawaWelcomeIsTest = true
                    showKanazawaWelcome = true
                },
                unlockedStamps = unlockedStamps,
                onClickLandmarkStamp = { stamp, date, isPreview ->
                    val displayDate = date
                        ?: java.text.SimpleDateFormat("yyyy.MM.dd", java.util.Locale.US).format(java.util.Date())
                    vibrateStampFeedback(context, doublePulse = true)
                    unlockedLandmarkDialog = Triple(stamp, displayDate, isPreview)
                },
                onJumpToSpotId = { spotId ->
                    val target = allSpots.find { it.id == spotId }
                    if (target != null) {
                        currentTab = BottomTab.MAP
                        selectedSpot = target
                        mapController.animateTo(target.lat, target.lng, 16.4)
                    }
                },
                onGoogleLogin = {
                    scope.launch {
                        val url = repository.prepareGoogleLoginUrl()
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                    }
                },
                onEmailMagicLink = { email ->
                    scope.launch {
                        val res = repository.supabase.sendEmailMagicLink(email)
                        val msg = if (res.isSuccess) {
                            "登录链接已发至 $email，请在邮件中点击打开"
                        } else {
                            res.exceptionOrNull()?.message ?: "发送失败"
                        }
                        Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                    }
                },
                onSyncNow = {
                    val res = repository.syncWithCloud()
                    repository.supabase.fetchGlobalSpotMedia().onSuccess { overrides ->
                        globalMediaOverrides = overrides
                    }
                    repository.supabase.fetchGlobalSpotCoords().onSuccess { coords ->
                        globalCoordOverrides = coords
                    }
                    repository.supabase.fetchGlobalSpotMeta().onSuccess { metas ->
                        globalMetaOverrides = metas
                    }
                    repository.supabase.fetchCustomSpots().onSuccess { added ->
                        customSpots = added
                    }
                    if (res.isSuccess) {
                        adminRole = repository.fetchAdminRoleWithAutoRefresh()
                    }
                    val msg = if (res.isSuccess) "云端账号与图库同步完成！" else "同步失败：${res.exceptionOrNull()?.message}"
                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                    res
                },
                onSignOut = {
                    scope.launch {
                        repository.signOut()
                        Toast.makeText(context, "已退出云端账号", Toast.LENGTH_SHORT).show()
                    }
                },
                onJumpToCategoryOnMap = { catId ->
                    activeCategories = setOf(catId)
                    currentTab = BottomTab.MAP
                },
                onGoKanazawaMap = {
                    activeCategories = emptySet()
                    currentTab = BottomTab.MAP
                    if (kanazawaRegion != null) {
                        currentRegionName = kanazawaRegion.name
                        mapController.animateTo(kanazawaRegion.lat, kanazawaRegion.lng, kanazawaRegion.zoom)
                    }
                },
                onCheckTodayClosedOnMap = { todayCode ->
                    selectedWeekday = todayCode
                    currentTab = BottomTab.MAP
                    if (kanazawaRegion != null) {
                        currentRegionName = kanazawaRegion.name
                        mapController.animateTo(kanazawaRegion.lat, kanazawaRegion.lng, kanazawaRegion.zoom)
                    }
                }
            )
        }

        // Floating Pill Bottom Navigation Bar with StageLog-style GPU Sliding Pill (地图 · 收藏 · 我的)
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 6.dp)
                .fillMaxWidth()
                .height(62.dp)
                .border(1.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(999.dp)),
            shape = RoundedCornerShape(999.dp),
            color = Color(0xFFF3F2EE).copy(alpha = 0.94f),
            shadowElevation = 12.dp
        ) {
            val tabCount = BottomTab.entries.size
            val selectedTabIdx = BottomTab.entries.indexOf(currentTab).coerceAtLeast(0)
            val navDensity = LocalDensity.current

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(5.dp)
            ) {
                val slotWidth = maxWidth / tabCount
                val indicatorOffsetDp by animateDpAsState(
                    targetValue = slotWidth * selectedTabIdx,
                    animationSpec = spring(
                        dampingRatio = 0.78f,
                        stiffness = Spring.StiffnessMediumLow
                    ),
                    label = "bottomTabSlider"
                )

                // Continuous GPU-translated sliding white capsule
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color.White,
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .width(slotWidth)
                        .fillMaxSize()
                        .graphicsLayer {
                            translationX = with(navDensity) { indicatorOffsetDp.toPx() }
                        }
                ) {}

                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BottomTab.entries.forEach { tab ->
                        val selected = currentTab == tab
                        val itemTint by animateColorAsState(
                            targetValue = if (selected) Color(0xFFE11D48) else Color(0xFF64748B),
                            animationSpec = tween(220),
                            label = "tabTint_${tab.name}"
                        )
                        val iconScale by animateFloatAsState(
                            targetValue = if (selected) 1.08f else 0.94f,
                            animationSpec = spring(
                                dampingRatio = 0.62f,
                                stiffness = Spring.StiffnessMedium
                            ),
                            label = "tabScale_${tab.name}"
                        )
                        val interactionSource = remember { MutableInteractionSource() }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clip(RoundedCornerShape(999.dp))
                                .clickable(
                                    interactionSource = interactionSource,
                                    indication = null
                                ) { currentTab = tab },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = if (tab == BottomTab.FAVORITES && selected) Icons.Default.Favorite else tab.icon,
                                    contentDescription = tab.label,
                                    tint = itemTint,
                                    modifier = Modifier
                                        .size(21.dp)
                                        .graphicsLayer {
                                            scaleX = iconScale
                                            scaleY = iconScale
                                        }
                                )
                                Text(
                                    text = when (tab) {
                                        BottomTab.MAP -> strings.tabMap
                                        BottomTab.FAVORITES -> strings.tabFavorites
                                        BottomTab.PROFILE -> strings.tabProfile
                                    },
                                    fontSize = 10.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = itemTint
                                )
                            }
                        }
                    }
                }
            }
        }

        // Spot Detail ModalBottomSheet (temporarily hidden while full-screen Lightbox is open
        // so the Lightbox renders directly inside MainActivity's true Edge-to-Edge window)
        val detailSpot = selectedSpot?.let { cur -> allSpots.find { it.id == cur.id } ?: cur }
        if (detailSpot != null && lightboxImages.isEmpty()) {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            val cat = categoryMap[detailSpot.sourceTag]
            val placeInfo = PLACE_TYPE_EMOJIS[detailSpot.placeType]
            val isChecked = checkedIds.contains(detailSpot.id)
            val isFavorite = favoriteIds.contains(detailSpot.id)
            val childSpots = remember(allSpots, detailSpot.id) {
                allSpots.filter { it.parentId == detailSpot.id }
            }

            val galleryUrls = remember(detailSpot.id, detailSpot.gallery, detailSpot.image) {
                detailSpot.gallery.ifEmpty { listOfNotNull(detailSpot.image?.takeIf { it.isNotBlank() }) }
            }
            val uploadedUrls = globalMediaOverrides[detailSpot.id] ?: emptyList()
            val catColor = parseHexColor(cat?.color ?: "#E11D48")

            ModalBottomSheet(
                onDismissRequest = { selectedSpot = null },
                sheetState = sheetState,
                containerColor = Color.White,
                shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
                dragHandle = null
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 28.dp)
                ) {
                    // Plan D2: Edge-to-Edge Full-Bleed Hero Photo Header (Apple Maps / Airbnb style)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (galleryUrls.isNotEmpty()) Modifier.aspectRatio(16f / 10.2f)
                                else Modifier.height(132.dp)
                            )
                            .background(parseHexColor(cat?.placeholderColor ?: "#334155"))
                    ) {
                        if (galleryUrls.isNotEmpty()) {
                            val pagerState = rememberPagerState(pageCount = { galleryUrls.size })
                            HorizontalPager(
                                state = pagerState,
                                modifier = Modifier.fillMaxSize()
                            ) { idx ->
                                val imgUrl = galleryUrls[idx]
                                RemoteThumbnailImage(
                                    url = imgUrl,
                                    maxDim = 1080,
                                    placeholderColor = parseHexColor(cat?.placeholderColor ?: "#334155"),
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .combinedClickable(
                                            onClick = {
                                                lightboxImages = galleryUrls
                                                lightboxIndex = idx
                                                lightboxTitle = detailSpot.nameZh.ifBlank { detailSpot.nameJa }
                                                lightboxSpotId = detailSpot.id
                                            },
                                            onLongClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                pendingImageAction = Triple(
                                                    imgUrl,
                                                    detailSpot.nameZh.ifBlank { detailSpot.nameJa },
                                                    detailSpot.id
                                                )
                                            }
                                        )
                                )
                            }

                            // Subtle Top & Bottom Gradient Scrims for crisp floating controls
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(68.dp)
                                    .align(Alignment.TopCenter)
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color(0x470F172A), Color.Transparent)
                                        )
                                    )
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(74.dp)
                                    .align(Alignment.BottomCenter)
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Transparent, Color(0x730F172A))
                                        )
                                    )
                            )

                            // Multi-photo page indicator pill (top-left)
                            if (galleryUrls.size > 1) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(start = 14.dp, top = 16.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(Color(0x880F172A))
                                        .padding(horizontal = 9.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "${pagerState.currentPage + 1} / ${galleryUrls.size}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        // Floating White Sheet Handle
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 9.dp)
                                .width(36.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color.White.copy(alpha = 0.85f))
                        )

                        // Check-in Postmark Stamp on Photo Top-Left (Item 1)
                        val detailStampScale by animateFloatAsState(
                            targetValue = if (isChecked) 1f else 1.9f,
                            animationSpec = spring(dampingRatio = 0.52f, stiffness = 420f),
                            label = "detailCheckinStampScale"
                        )
                        val detailStampAlpha by animateFloatAsState(
                            targetValue = if (isChecked) 1f else 0f,
                            animationSpec = tween(220),
                            label = "detailCheckinStampAlpha"
                        )
                        if (detailStampAlpha > 0.02f) {
                            val stampBg = parseHexColor(cat?.color ?: "#E11D48")
                            val dateStr = checkedDates[detailSpot.id] ?: "已打卡"
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(top = 14.dp, start = 14.dp)
                                    .size(64.dp)
                                    .graphicsLayer {
                                        alpha = detailStampAlpha
                                        scaleX = detailStampScale
                                        scaleY = detailStampScale
                                        rotationZ = -12f
                                    }
                                    .clip(CircleShape)
                                    .background(stampBg.copy(alpha = 0.88f))
                                    .border(2.dp, Color.White.copy(alpha = 0.92f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "打卡済",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White,
                                        lineHeight = 13.sp
                                    )
                                    Text(
                                        text = dateStr,
                                        fontSize = 7.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White.copy(alpha = 0.94f)
                                    )
                                }
                            }
                        }

                        // Category-colored Check-in Petal Burst Overlay (Item 1)
                        CheckinPetalBurstOverlay(
                            triggerKey = checkinBurstTick,
                            accentColor = checkinBurstColor,
                            modifier = Modifier.matchParentSize()
                        )

                        // Floating Top-Right Dark-Glass Circular Actions (History / Share / Favorite)
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 14.dp, end = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                onClick = { historySpot = detailSpot },
                                shape = CircleShape,
                                color = Color(0x880F172A),
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.History,
                                        contentDescription = "点位修改记录",
                                        tint = Color.White,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }
                            Surface(
                                onClick = {
                                    val shareUrl = "https://hasunosora.pages.dev/?spot=${detailSpot.id}"
                                    val shareTitle = detailSpot.nameZh.ifBlank { detailSpot.nameJa }
                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, "$shareTitle - 金泽莲之空圣地巡礼地图\n$shareUrl")
                                    }
                                    context.startActivity(Intent.createChooser(sendIntent, "分享巡礼点位"))
                                },
                                shape = CircleShape,
                                color = Color(0x880F172A),
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Share,
                                        contentDescription = "分享点位链接",
                                        tint = Color.White,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }
                            Surface(
                                onClick = { scope.launch { repository.toggleFavorite(detailSpot.id) } },
                                shape = CircleShape,
                                color = if (isFavorite) Color(0xFFE11D48) else Color(0x880F172A),
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                        contentDescription = "收藏想去",
                                        tint = Color.White,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }
                        }

                        // Floating Bottom-Left Category + Place Pill
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(start = 14.dp, bottom = 12.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(catColor)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            val placeSuffix = placeInfo?.first?.takeIf { it.isNotBlank() }?.let { " · $it" } ?: ""
                            Text(
                                text = "${cat?.label ?: ""}$placeSuffix",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        // Floating Bottom-Right Frosted Glass Admin Photo Pills (Unobtrusive!)
                        if (adminRole != null) {
                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(end = 12.dp, bottom = 11.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    onClick = {
                                        if (!uploadingSpotMedia) spotImagePickerLauncher.launch("image/*")
                                    },
                                    shape = RoundedCornerShape(999.dp),
                                    color = Color(0x9E0F172A)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        if (uploadingSpotMedia) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(11.dp),
                                                strokeWidth = 1.8.dp,
                                                color = Color.White
                                            )
                                            Text("上传中", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                                        } else {
                                            Icon(
                                                imageVector = Icons.Default.AddPhotoAlternate,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Text("加图", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                                        }
                                    }
                                }

                                Surface(
                                    onClick = { showSpotMediaManager = !showSpotMediaManager },
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (showSpotMediaManager) Color(0xFFE11D48) else Color(0x9E0F172A)
                                ) {
                                    Text(
                                        text = if (showSpotMediaManager) "收起" else "管理 ${uploadedUrls.size}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Clean Pure-White Editorial Content Body
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .padding(top = 15.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Collapsible Admin Gallery Management Panel (only shown when tapping "管理")
                        AnimatedVisibility(visible = adminRole != null && showSpotMediaManager) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFFF8FAFC),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (uploadedUrls.isNotEmpty()) {
                                        uploadedUrls.forEachIndexed { idx, imgUrl ->
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = Color.White,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(6.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    RemoteSpotImageCard(
                                                        url = imgUrl,
                                                        badgeText = if (idx == 0) "封面" else "${idx + 1}",
                                                        placeholderColor = parseHexColor(cat?.placeholderColor ?: "#8C706B"),
                                                        onClick = {
                                                            lightboxImages = uploadedUrls
                                                            lightboxIndex = idx
                                                            lightboxTitle = detailSpot.nameZh.ifBlank { detailSpot.nameJa }
                                                            lightboxSpotId = detailSpot.id
                                                        },
                                                        onLongClick = {},
                                                        modifier = Modifier
                                                            .width(68.dp)
                                                            .height(48.dp)
                                                    )

                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = if (idx == 0) "当前封面图" else "图库第 ${idx + 1} 张",
                                                            fontSize = 12.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = Color(0xFF0F172A)
                                                        )
                                                        Text(
                                                            text = if (idx == 0) "地图与列表优先显示" else "可设为封面或删除",
                                                            fontSize = 10.sp,
                                                            color = Color(0xFF64748B)
                                                        )
                                                    }

                                                    IconButton(
                                                        enabled = !uploadingSpotMedia,
                                                        onClick = {
                                                            focusEditTarget = Triple(detailSpot, uploadedUrls, idx)
                                                        }
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.Crop,
                                                            contentDescription = "微调取景",
                                                            tint = Color(0xFFE11D48),
                                                            modifier = Modifier.size(19.dp)
                                                        )
                                                    }

                                                    if (idx > 0) {
                                                        IconButton(
                                                            enabled = !uploadingSpotMedia,
                                                            onClick = {
                                                                uploadingSpotMedia = true
                                                                scope.launch {
                                                                    val reordered = listOf(imgUrl) + uploadedUrls.filterIndexed { i, _ -> i != idx }
                                                                    val res = repository.saveSpotGalleryWithLog(
                                                                        spot = detailSpot,
                                                                        updatedUrls = reordered,
                                                                        action = "set_cover",
                                                                        summary = "手机端将第 ${idx + 1} 张图片设为封面"
                                                                    )
                                                                    uploadingSpotMedia = false
                                                                    res.onSuccess { updated ->
                                                                        applySpotMediaUpdate(detailSpot.id, updated)
                                                                        Toast.makeText(context, "已设为封面", Toast.LENGTH_SHORT).show()
                                                                    }.onFailure { err ->
                                                                        Toast.makeText(context, err.message ?: "操作失败", Toast.LENGTH_SHORT).show()
                                                                    }
                                                                }
                                                            }
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Default.Star,
                                                                contentDescription = "设为封面",
                                                                tint = Color(0xFFF59E0B),
                                                                modifier = Modifier.size(20.dp)
                                                            )
                                                        }
                                                    }

                                                    if (uploadedUrls.size > 1) {
                                                        IconButton(
                                                            enabled = !uploadingSpotMedia,
                                                            onClick = {
                                                                uploadingSpotMedia = true
                                                                scope.launch {
                                                                    val remaining = uploadedUrls.filterIndexed { i, _ -> i != idx }
                                                                    val res = repository.saveSpotGalleryWithLog(
                                                                        spot = detailSpot,
                                                                        updatedUrls = remaining,
                                                                        action = "delete_image",
                                                                        summary = "手机端删除了 1 张图片（剩余 ${remaining.size} 张）"
                                                                    )
                                                                    uploadingSpotMedia = false
                                                                    res.onSuccess { updated ->
                                                                        applySpotMediaUpdate(detailSpot.id, updated)
                                                                        Toast.makeText(context, "已删除该图片", Toast.LENGTH_SHORT).show()
                                                                    }.onFailure { err ->
                                                                        Toast.makeText(context, err.message ?: "删除失败", Toast.LENGTH_SHORT).show()
                                                                    }
                                                                }
                                                            }
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Default.DeleteOutline,
                                                                contentDescription = "删除图片",
                                                                tint = Color(0xFFDC2626),
                                                                modifier = Modifier.size(20.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    } else {
                                        Text(
                                            text = "当前为默认缩略图，点图上「+ 加图」即可上传高清图自动替换。",
                                            fontSize = 11.sp,
                                            color = Color(0xFF64748B)
                                        )
                                    }

                                    // Quick URL paste option
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        OutlinedTextField(
                                            value = spotImageUrlInput,
                                            onValueChange = { spotImageUrlInput = it },
                                            placeholder = { Text("或粘贴图片链接 https://...", fontSize = 11.sp) },
                                            singleLine = true,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Button(
                                            enabled = !uploadingSpotMedia && spotImageUrlInput.trim().startsWith("http"),
                                            onClick = {
                                                val newUrl = spotImageUrlInput.trim()
                                                uploadingSpotMedia = true
                                                scope.launch {
                                                    val merged = (uploadedUrls + newUrl).distinct()
                                                    val res = repository.saveSpotGalleryWithLog(
                                                        spot = detailSpot,
                                                        updatedUrls = merged,
                                                        action = "add_image_url",
                                                        summary = "手机端通过链接添加了 1 张图片（共 ${merged.size} 张）"
                                                    )
                                                    uploadingSpotMedia = false
                                                    res.onSuccess { updated ->
                                                        spotImageUrlInput = ""
                                                        applySpotMediaUpdate(detailSpot.id, updated)
                                                        Toast.makeText(context, "已添加图片链接", Toast.LENGTH_SHORT).show()
                                                    }.onFailure { err ->
                                                        Toast.makeText(context, err.message ?: "添加失败", Toast.LENGTH_SHORT).show()
                                                    }
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color(0xFF0F172A),
                                                contentColor = Color.White
                                            ),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text("添加", fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        }

                        // Editorial Title + Compact Inline Japanese Name & Copy Pill
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = detailSpot.localizedTitle(strings.code),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF0F172A)
                            )
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { copyToClipboard(context, detailSpot.nameJa) }
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Text(
                                    text = detailSpot.nameJa,
                                    fontSize = 12.sp,
                                    color = Color(0xFF64748B),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = Color(0xFFF1F5F9)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ContentCopy,
                                            contentDescription = "复制日语原名",
                                            tint = Color(0xFF64748B),
                                            modifier = Modifier.size(11.dp)
                                        )
                                        Text(
                                            text = "复制日文名",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFF64748B)
                                        )
                                    }
                                }
                            }
                        }

                        // Parent venue breadcrumb (Hasutabi warm neutral card)
                        val parentSpot = remember(detailSpot.parentId, allSpots) {
                            detailSpot.parentId?.let { pid -> allSpots.find { it.id == pid } }
                        }
                        if (parentSpot != null) {
                            Surface(
                                onClick = {
                                    selectedSpot = parentSpot
                                    mapController.animateTo(parentSpot.lat, parentSpot.lng, 16.2)
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFF6F5F2),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.LocationOn,
                                            contentDescription = null,
                                            tint = Color(0xFFE11D48),
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "${spotLocatedInLabel(strings.code)}${parentSpot.localizedTitle(strings.code)}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFF1E293B),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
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

                        // Status & Warning Badges (Closed Permanently / Renovating / Removed / No Photo / Reservation / Closed Today)
                        val statusLabel = spotStatusLabel(detailSpot.status, strings.code)
                        val isClosedSelectedDay = selectedWeekday != null && detailSpot.closedDays.contains(selectedWeekday)
                        if (statusLabel != null || detailSpot.reservationRequired || isClosedSelectedDay) {
                            @OptIn(ExperimentalLayoutApi::class)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (isClosedSelectedDay) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color(0xFFFEE2E2),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFECACA))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.EventBusy,
                                                contentDescription = null,
                                                tint = Color(0xFFB91C1C),
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = spotClosedSelectedDayLabel(strings.code),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color(0xFFB91C1C)
                                            )
                                        }
                                    }
                                }
                                if (detailSpot.reservationRequired) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color(0xFFFFEDD5),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFED7AA))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.WarningAmber,
                                                contentDescription = null,
                                                tint = Color(0xFF9A3412),
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = spotReservationLabel(strings.code),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color(0xFF9A3412)
                                            )
                                        }
                                    }
                                }
                                if (statusLabel != null) {
                                    val (bgHex, fgHex, bdHex) = when (detailSpot.status) {
                                        "closed_permanently" -> Triple(Color(0xFFFEE2E2), Color(0xFFB91C1C), Color(0xFFFECACA))
                                        "no_photo" -> Triple(Color(0xFFFFE4E6), Color(0xFFBE123C), Color(0xFFFECDD3))
                                        else -> Triple(Color(0xFFFEF3C7), Color(0xFF92400E), Color(0xFFFDE68A))
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = bgHex,
                                        border = androidx.compose.foundation.BorderStroke(1.dp, bdHex)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.WarningAmber,
                                                contentDescription = null,
                                                tint = fgHex,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = statusLabel,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = fgHex
                                            )
                                        }
                                    }
                                }
                            }
                        }

                    val descText = detailSpot.localizedDescription(strings.code)
                    if (descText.isNotBlank()) {
                        Text(
                            text = descText,
                            fontSize = 14.sp,
                            lineHeight = 21.sp,
                            color = Color(0xFF334155)
                        )
                    } else if (adminRole != null) {
                        Text(
                            text = "暂无简介，点击下方「编辑资料 / 校准定位」补充巡礼备注",
                            fontSize = 13.sp,
                            color = Color(0xFF94A3B8)
                        )
                    }

                    if (adminRole != null) {
                        Surface(
                            onClick = { editingCustomSpot = detailSpot },
                            shape = RoundedCornerShape(999.dp),
                            color = Color(0xFFFFF1F2),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFECDD3))
                        ) {
                            Text(
                                text = "编辑资料 / 校准定位",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFFE11D48),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    if (!detailSpot.hours.isNullOrBlank() || detailSpot.closedDays.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFF8FAFC)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (!detailSpot.hours.isNullOrBlank()) {
                                    Text(
                                        text = "营业时间：${detailSpot.hours}",
                                        fontSize = 12.sp,
                                        color = Color(0xFF475569)
                                    )
                                }
                                if (detailSpot.closedDays.isNotEmpty()) {
                                    val daysText = detailSpot.closedDays.joinToString("、") { code ->
                                        WEEKDAY_OPTIONS.find { it.first == code }?.second ?: code
                                    }
                                    Text(
                                        text = "定休日：${daysText}定休",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFFE11D48)
                                    )
                                }
                            }
                        }
                    }

                    if (childSpots.isNotEmpty()) {
                        Text(
                            text = "包含子点位（${childSpots.size}）",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF64748B)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            childSpots.forEach { child ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            selectedSpot = child
                                            mapController.animateTo(child.lat, child.lng, 16.8)
                                        },
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(0xFFF1F5F9)
                                ) {
                                    Text(
                                        text = child.nameZh.ifBlank { child.nameJa },
                                        fontSize = 13.sp,
                                        color = Color(0xFF1E293B),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Quick Utility Row: Pilgrimage Compare Collage + Spot Feedback Report
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (galleryUrls.isNotEmpty()) {
                            Surface(
                                onClick = { compareSpot = detailSpot to galleryUrls },
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFFFF1F2),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFECDD3)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PhotoLibrary,
                                        contentDescription = null,
                                        tint = Color(0xFFBE123C),
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = strings.features().compareEntryBtn,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFBE123C)
                                    )
                                }
                            }
                        }

                        Surface(
                            onClick = { feedbackSpot = detailSpot },
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFF8FAFC),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = strings.features().feedbackBtn,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF475569)
                                )
                            }
                        }
                    }

                    val checkedDateText = checkedDates[detailSpot.id]
                    if (isChecked && !checkedDateText.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Color(0xFFECFDF5),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFA7F3D0))
                        ) {
                            Text(
                                text = "✓ $checkedDateText 已留下巡礼足迹",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF047857),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    val nowChecked = repository.toggleChecked(detailSpot.id)
                                    if (nowChecked) {
                                        vibrateStampFeedback(context, doublePulse = false)
                                        checkinBurstColor = parseHexColor(cat?.color ?: "#E11D48")
                                        checkinBurstTick++
                                        maybeUnlockLandmarkStamps(detailSpot.lat, detailSpot.lng)
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = if (isChecked) {
                                ButtonDefaults.outlinedButtonColors(
                                    containerColor = Color(0xFFECFDF5),
                                    contentColor = Color(0xFF047857)
                                )
                            } else {
                                ButtonDefaults.outlinedButtonColors()
                            }
                        ) {
                            Icon(
                                imageVector = if (isChecked) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (isChecked) Color(0xFF10B981) else Color(0xFF64748B),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(if (isChecked) strings.checkedIn else strings.markCheckIn)
                        }

                        Button(
                            onClick = {
                                openGoogleMaps(
                                    context,
                                    detailSpot,
                                    ignoreLegacyQuery = globalCoordOverrides.containsKey(detailSpot.id) || detailSpot.id.startsWith("custom-")
                                )
                            },
                            modifier = Modifier.weight(1.35f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE11D48))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Navigation,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(strings.googleMapsNav)
                        }
                    }
                    }
                }
            }
        }

        if (showAddSpotSheet && adminRole != null) {
            AddSpotSheet(
                repository = repository,
                categories = categories,
                regions = regionsFile.regions,
                onDismiss = { showAddSpotSheet = false },
                onSpotsCreated = { created ->
                    showAddSpotSheet = false
                    customSpots = created + customSpots
                    val first = created.firstOrNull()
                    if (first != null) {
                        selectedSpot = first
                        mapController.animateTo(first.lat, first.lng, 16.2)
                    }
                }
            )
        }

        val activeFocus = focusEditTarget
        if (activeFocus != null) {
            val (fSpot, fUrls, fIdx) = activeFocus
            val fUrl = fUrls.getOrNull(fIdx).orEmpty()
            if (fUrl.isNotBlank()) {
                SpotImageFocusSheet(
                    spotTitle = fSpot.localizedTitle(strings.code),
                    imageUrl = fUrl,
                    initialFocus = SpotFocusStore.byUrl[fUrl],
                    strings = strings,
                    onSaveFocus = { newFocus ->
                        val nextFocusMap = SpotFocusStore.byUrl + (fUrl to newFocus)
                        val res = repository.saveSpotGalleryWithLog(
                            spot = fSpot,
                            updatedUrls = fUrls,
                            action = "update_focus",
                            summary = "手机端微调了第 ${fIdx + 1} 张图片取景位置 ($newFocus)",
                            focusByUrl = nextFocusMap
                        )
                        if (res.isSuccess) {
                            SpotFocusStore.merge(mapOf(fUrl to newFocus))
                            Result.success(Unit)
                        } else {
                            Result.failure(res.exceptionOrNull() ?: IllegalStateException("保存失败"))
                        }
                    },
                    onDismiss = { focusEditTarget = null }
                )
            }
        }

        val activeCompare = compareSpot
        if (activeCompare != null) {
            PilgrimageCompareSheet(
                spot = activeCompare.first,
                referenceUrls = activeCompare.second,
                strings = strings,
                onDismiss = { compareSpot = null }
            )
        }

        val activeFeedbackSpot = feedbackSpot
        if (activeFeedbackSpot != null) {
            SpotFeedbackSubmitDialog(
                spot = activeFeedbackSpot,
                repository = repository,
                strings = strings,
                onDismiss = { feedbackSpot = null }
            )
        }

        if (showAdminFeedbackSheet && adminRole != null) {
            AdminFeedbackReviewSheet(
                repository = repository,
                strings = strings,
                onJumpToSpotId = { spotId ->
                    val found = allSpots.find { it.id == spotId }
                    if (found != null) {
                        currentTab = BottomTab.MAP
                        selectedSpot = found
                        mapController.animateTo(found.lat, found.lng, 16.4)
                    }
                },
                onDismiss = { showAdminFeedbackSheet = false }
            )
        }

        val editTarget = editingCustomSpot
        if (editTarget != null && adminRole != null) {
            EditSpotSheet(
                spot = editTarget,
                repository = repository,
                categories = categories,
                regions = regionsFile.regions,
                onDismiss = { editingCustomSpot = null },
                onSave = { edited ->
                    editingCustomSpot = null
                    scope.launch {
                        val res = repository.updateSpotMetaWithAutoRefresh(
                            spotId = editTarget.id,
                            nameZh = edited.nameZh,
                            nameJa = edited.nameJa,
                            sourceTag = edited.sourceTag,
                            regionId = edited.regionId,
                            lat = edited.lat,
                            lng = edited.lng,
                            description = edited.description,
                            hours = edited.hours,
                            closedDays = edited.closedDays,
                            status = edited.status
                        )
                        res.onSuccess {
                            val updatedSpot = editTarget.copy(
                                nameZh = edited.nameZh.ifBlank { editTarget.nameZh },
                                nameJa = edited.nameJa.ifBlank { editTarget.nameJa },
                                sourceTag = edited.sourceTag.ifBlank { editTarget.sourceTag },
                                regionId = edited.regionId.ifBlank { editTarget.regionId },
                                description = edited.description,
                                hours = edited.hours.ifBlank { null },
                                closedDays = edited.closedDays,
                                status = edited.status.ifBlank { editTarget.status },
                                lat = edited.lat ?: editTarget.lat,
                                lng = edited.lng ?: editTarget.lng
                            )
                            if (editTarget.id.startsWith("custom-")) {
                                customSpots = customSpots.map { if (it.id == editTarget.id) updatedSpot else it }
                            } else {
                                globalMetaOverrides = globalMetaOverrides + (
                                    editTarget.id to com.chikachi.hasunosora.pilgrimage.data.SpotMetaOverrideRow(
                                        spotId = editTarget.id,
                                        nameZh = updatedSpot.nameZh,
                                        nameJa = updatedSpot.nameJa,
                                        sourceTag = updatedSpot.sourceTag,
                                        regionId = updatedSpot.regionId,
                                        placeType = updatedSpot.placeType,
                                        description = updatedSpot.description,
                                        hours = edited.hours,
                                        closedDays = updatedSpot.closedDays,
                                        status = updatedSpot.status
                                    )
                                )
                            }
                            if (edited.lat != null && edited.lng != null) {
                                globalCoordOverrides = globalCoordOverrides + (editTarget.id to (edited.lat to edited.lng))
                                mapController.animateTo(edited.lat, edited.lng, 16.4)
                            }
                            if (selectedSpot?.id == editTarget.id) selectedSpot = updatedSpot
                            Toast.makeText(context, "点位资料与定位已同步云端！", Toast.LENGTH_SHORT).show()
                        }.onFailure { err ->
                            Toast.makeText(context, err.message ?: "更新失败", Toast.LENGTH_LONG).show()
                        }
                    }
                },
                onDeleteCustom = if (editTarget.id.startsWith("custom-")) {
                    {
                        editingCustomSpot = null
                        scope.launch {
                            val res = repository.deleteCustomSpotWithAutoRefresh(
                                spotId = editTarget.id,
                                spotName = editTarget.nameZh.ifBlank { editTarget.nameJa }
                            )
                            res.onSuccess {
                                customSpots = customSpots.filterNot { it.id == editTarget.id }
                                if (selectedSpot?.id == editTarget.id) selectedSpot = null
                                Toast.makeText(context, "已删除自定义点位", Toast.LENGTH_SHORT).show()
                            }.onFailure { err ->
                                Toast.makeText(context, err.message ?: "删除失败", Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                } else null
            )
        }

        // Custom Pure-White Region & Sub-Area Selector Sheet (replaces native lavender DropdownMenu)
        if (showRegionMenu) {
            ModalBottomSheet(
                onDismissRequest = { showRegionMenu = false },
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
                    Text(
                        text = "切换巡礼区域",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )

                    if (kanazawaRegion != null) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFFFFF1F2),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.5.dp, Color(0xFFFDA4AF), RoundedCornerShape(14.dp))
                                .clickable {
                                    currentRegionName = kanazawaRegion.name
                                    mapController.animateTo(kanazawaRegion.lat, kanazawaRegion.lng, kanazawaRegion.zoom)
                                    showRegionMenu = false
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "金泽市全景（默认）",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFBE123C)
                                )
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = Color(0xFFE11D48),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Text(
                            text = "金泽 9 大片区",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF94A3B8)
                        )

                        kanazawaRegion.subAreas.chunked(2).forEach { rowSubs ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowSubs.forEach { sub ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color(0xFFF8FAFC),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                                            .clickable {
                                                currentRegionName = sub.name.take(4)
                                                mapController.animateTo(sub.lat, sub.lng, sub.zoom)
                                                showRegionMenu = false
                                            }
                                    ) {
                                        Text(
                                            text = sub.name,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = Color(0xFF1E293B),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                        )
                                    }
                                }
                                if (rowSubs.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }

                    Text(
                        text = "日本其他巡礼城市",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF94A3B8)
                    )

                    regionsFile.regions
                        .filter { it.id != "kanazawa" }
                        .chunked(2)
                        .forEach { rowRegs ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowRegs.forEach { r: RegionConfig ->
                                    val isCurrent = currentRegionName == r.name
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isCurrent) Color(0xFF0F172A) else Color(0xFFF8FAFC),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .border(
                                                1.dp,
                                                if (isCurrent) Color(0xFF0F172A) else Color(0xFFE2E8F0),
                                                RoundedCornerShape(12.dp)
                                            )
                                            .clickable {
                                                currentRegionName = r.name
                                                mapController.animateTo(r.lat, r.lng, r.zoom)
                                                showRegionMenu = false
                                            }
                                    ) {
                                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)) {
                                            Text(
                                                text = r.name,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (isCurrent) Color.White else Color(0xFF1E293B)
                                            )
                                            Text(
                                                text = r.group,
                                                fontSize = 10.sp,
                                                color = if (isCurrent) Color(0xFFCBD5E1) else Color(0xFF94A3B8)
                                            )
                                        }
                                    }
                                }
                                if (rowRegs.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                }
            }
        }

        // Custom Pure-White Basemap Style Sheet
        if (showBasemapMenu) {
            ModalBottomSheet(
                onDismissRequest = { showBasemapMenu = false },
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
                    Text(
                        text = "地图底图样式",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                    BasemapType.entries.chunked(2).forEach { rowBms ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowBms.forEach { bm ->
                                val active = bm == basemapType
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (active) Color(0xFFFFF1F2) else Color(0xFFF8FAFC),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .border(
                                            width = if (active) 1.5.dp else 1.dp,
                                            color = if (active) Color(0xFFE11D48) else Color(0xFFE2E8F0),
                                            shape = RoundedCornerShape(14.dp)
                                        )
                                        .clickable {
                                            basemapType = bm
                                            showBasemapMenu = false
                                        }
                                ) {
                                    Text(
                                        text = bm.label,
                                        fontSize = 13.sp,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        color = if (active) Color(0xFFBE123C) else Color(0xFF1E293B),
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                                    )
                                }
                            }
                            if (rowBms.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Custom Pure-White Weekday Closed-Day Sheet
        if (showWeekdayMenu) {
            ModalBottomSheet(
                onDismissRequest = { showWeekdayMenu = false },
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
                    Text(
                        text = "营业日定休筛选",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selectedWeekday == null) Color(0xFF0F172A) else Color(0xFFF8FAFC),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                            .clickable {
                                selectedWeekday = null
                                showWeekdayMenu = false
                            }
                    ) {
                        Text(
                            text = "不限（关闭定休日提醒）",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (selectedWeekday == null) Color.White else Color(0xFF334155),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp)
                        )
                    }
                    WEEKDAY_OPTIONS.chunked(4).forEach { rowDays ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowDays.forEach { (code, label) ->
                                val active = selectedWeekday == code
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (active) Color(0xFFE11D48) else Color(0xFFF8FAFC),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .border(
                                            1.dp,
                                            if (active) Color(0xFFE11D48) else Color(0xFFE2E8F0),
                                            RoundedCornerShape(12.dp)
                                        )
                                        .clickable {
                                            selectedWeekday = code
                                            showWeekdayMenu = false
                                        }
                                ) {
                                    Box(
                                        modifier = Modifier.padding(vertical = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = label,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (active) Color.White else Color(0xFF1E293B)
                                        )
                                    }
                                }
                            }
                            repeat(4 - rowDays.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            }
        }
        // Per-Spot Edit History Secondary Sheet
        val logSpot = historySpot
        if (logSpot != null) {
            ModalBottomSheet(
                onDismissRequest = { historySpot = null },
                containerColor = Color.White,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp)
                        .padding(bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = strings.spotEditHistoryTitle,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                    Text(
                        text = logSpot.nameZh.ifBlank { logSpot.nameJa },
                        fontSize = 12.sp,
                        color = Color(0xFF64748B)
                    )
                    if (loadingSpotHistory) {
                        Text(
                            text = strings.loadingLogs,
                            fontSize = 13.sp,
                            color = Color(0xFF94A3B8),
                            modifier = Modifier.padding(vertical = 20.dp)
                        )
                    } else if (spotHistoryLogs.isEmpty()) {
                        Text(
                            text = strings.emptySpotLogs,
                            fontSize = 13.sp,
                            color = Color(0xFF94A3B8),
                            modifier = Modifier.padding(vertical = 20.dp)
                        )
                    } else {
                        spotHistoryLogs.forEach { log ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFFF8FAFC),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(14.dp))
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = log.actorName.ifBlank { log.actorEmail.ifBlank { "协作者" } },
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF0F172A)
                                        )
                                        Text(
                                            text = log.createdAt.take(16).replace("T", " "),
                                            fontSize = 10.sp,
                                            color = Color(0xFF94A3B8)
                                        )
                                    }
                                    Text(
                                        text = log.summary,
                                        fontSize = 12.sp,
                                        color = Color(0xFF475569)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Slide-up Action Sheet triggered by long-pressing a spot detail photo
        val saveTarget = pendingImageAction
        if (saveTarget != null) {
            val (targetUrl, targetTitle, targetSpotId) = saveTarget
            val targetIsFavorite = favoriteIds.contains(targetSpotId)
            ModalBottomSheet(
                onDismissRequest = { pendingImageAction = null },
                containerColor = Color.White,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                dragHandle = {
                    Box(
                        modifier = Modifier
                            .padding(top = 12.dp, bottom = 6.dp)
                            .width(36.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color(0xFFD6D3D1))
                    )
                }
            ) {
                ImageActionSheetContent(
                    isFavorite = targetIsFavorite,
                    favLabel = if (targetIsFavorite) strings.actionUnfavorite else strings.actionFavorite,
                    saveLabel = strings.actionSaveToGallery,
                    onToggleFavorite = {
                        pendingImageAction = null
                        scope.launch { repository.toggleFavorite(targetSpotId) }
                        Toast.makeText(
                            context,
                            if (targetIsFavorite) "已取消收藏" else "已收藏该巡礼点",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    onSaveToGallery = {
                        pendingImageAction = null
                        saveOriginalImage(targetUrl, targetTitle)
                    }
                )
            }
        }

        // Full-Screen Uncropped HD Original Image Lightbox
        // Rendered directly in MainActivity's real Edge-to-Edge window (no Dialog cutout clipping!)
        if (lightboxImages.isNotEmpty()) {
            val initialSafeIdx = lightboxIndex.coerceIn(0, lightboxImages.lastIndex)
            val lightboxPagerState = rememberPagerState(
                initialPage = initialSafeIdx,
                pageCount = { lightboxImages.size }
            )
            val safeIdx = lightboxPagerState.currentPage.coerceIn(0, lightboxImages.lastIndex)
            val currentUrl = lightboxImages[safeIdx]
            val currentSpotId = lightboxSpotId
            val isCurrentFavorite = currentSpotId != null && favoriteIds.contains(currentSpotId)
            var showLightboxActionSheet by remember(safeIdx, lightboxImages) { mutableStateOf(false) }

            LaunchedEffect(lightboxPagerState.currentPage) {
                lightboxIndex = lightboxPagerState.currentPage
            }

            BackHandler(enabled = true) {
                if (showLightboxActionSheet) {
                    showLightboxActionSheet = false
                } else {
                    lightboxImages = emptyList()
                }
            }

            // Force white status-bar icons while on pure black lightbox; restore on exit
            val view = LocalView.current
            DisposableEffect(Unit) {
                val window = (context as? ComponentActivity)?.window
                val controller = window?.let { WindowCompat.getInsetsController(it, view) }
                val prevLightStatus = controller?.isAppearanceLightStatusBars ?: true
                controller?.isAppearanceLightStatusBars = false
                onDispose {
                    controller?.isAppearanceLightStatusBars = prevLightStatus
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                // Swipeable HorizontalPager for all HD original photos in the spot's gallery
                HorizontalPager(
                    state = lightboxPagerState,
                    beyondViewportPageCount = 1,
                    modifier = Modifier.fillMaxSize()
                ) { pageIdx ->
                    val pageUrl = lightboxImages.getOrNull(pageIdx).orEmpty()
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .combinedClickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = {
                                    if (showLightboxActionSheet) {
                                        showLightboxActionSheet = false
                                    } else {
                                        lightboxImages = emptyList()
                                    }
                                },
                                onLongClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    showLightboxActionSheet = true
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        RemoteThumbnailImage(
                            url = pageUrl,
                            placeholderColor = Color.Transparent,
                            maxDim = 2048,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .statusBarsPadding()
                                .navigationBarsPadding()
                                .padding(vertical = 64.dp, horizontal = 4.dp)
                        )
                    }
                }

                // Top bar: Left circular Close (X), optional center counter, Right circular More (...)
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Surface(
                        onClick = { lightboxImages = emptyList() },
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.14f),
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "关闭大图",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    if (lightboxImages.size > 1) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Color.White.copy(alpha = 0.14f),
                            modifier = Modifier.align(Alignment.Center)
                        ) {
                            Text(
                                text = "${safeIdx + 1} / ${lightboxImages.size}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Surface(
                        onClick = { showLightboxActionSheet = true },
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.14f),
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.MoreHoriz,
                                contentDescription = "更多操作",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                // Prev / Next buttons when multiple photos exist
                if (lightboxImages.size > 1) {
                    Surface(
                        onClick = {
                            val prev = (safeIdx - 1 + lightboxImages.size) % lightboxImages.size
                            scope.launch { lightboxPagerState.animateScrollToPage(prev) }
                        },
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.16f),
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(start = 12.dp)
                            .size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.ChevronLeft,
                                contentDescription = "上一张",
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }

                    Surface(
                        onClick = {
                            val next = (safeIdx + 1) % lightboxImages.size
                            scope.launch { lightboxPagerState.animateScrollToPage(next) }
                        },
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.16f),
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 12.dp)
                            .size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = "下一张",
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }

                // Scrim + Slide-up Action Sheet (uses MainActivity's real navigationBarsPadding)
                AnimatedVisibility(
                    visible = showLightboxActionSheet,
                    enter = fadeIn(tween(180)),
                    exit = fadeOut(tween(150)),
                    modifier = Modifier.fillMaxSize()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.45f))
                            .clickable { showLightboxActionSheet = false }
                    )
                }

                AnimatedVisibility(
                    visible = showLightboxActionSheet,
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
                                .padding(top = 12.dp, bottom = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(36.dp)
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(Color(0xFFD6D3D1))
                            )
                            Spacer(Modifier.height(10.dp))
                            ImageActionSheetContent(
                                isFavorite = isCurrentFavorite,
                                favLabel = if (isCurrentFavorite) strings.actionUnfavorite else strings.actionFavorite,
                                saveLabel = strings.actionSaveToGallery,
                                onToggleFavorite = if (currentSpotId != null) {
                                    {
                                        showLightboxActionSheet = false
                                        scope.launch { repository.toggleFavorite(currentSpotId) }
                                        Toast.makeText(
                                            context,
                                            if (isCurrentFavorite) "已取消收藏" else "已收藏该巡礼点",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                } else null,
                                onSaveToGallery = {
                                    showLightboxActionSheet = false
                                    saveOriginalImage(currentUrl, lightboxTitle)
                                }
                            )
                        }
                    }
                }
            }
        }

        // Landmark 200m Stamp Unlock Dialog (Utatsuyama / Tsuzumi-mon / Kenrokuen / Higashi / Omicho)
        val activeLandmark = unlockedLandmarkDialog
        if (activeLandmark != null) {
            LandmarkStampUnlockDialog(
                stamp = activeLandmark.first,
                unlockedDate = activeLandmark.second,
                langCode = strings.code,
                isPreview = activeLandmark.third,
                onDismiss = { unlockedLandmarkDialog = null }
            )
        }

        // Kanazawa Station GPS Arrival Easter Egg Ticket (1:1 Finger-Tracking Tear Animation)
        if (showKanazawaWelcome) {
            val refCoords = kanazawaWelcomeCoords ?: userLocation ?: (36.578081 to 136.648176)
            val kanazawaSpots = remember(allSpots) { allSpots.filter { it.regionId == "kanazawa" } }
            val nearestEntry = remember(allSpots, refCoords) {
                allSpots
                    .map { it to haversineMeters(refCoords.first, refCoords.second, it.lat, it.lng) }
                    .minByOrNull { it.second }
            }
            val todayDayCode = remember {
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
            val todayClosedKzCount = remember(kanazawaSpots, todayDayCode) {
                kanazawaSpots.count {
                    it.status != "closed_permanently" && it.closedDays.contains(todayDayCode)
                }
            }
            val kzCheckedCount = remember(kanazawaSpots, checkedIds) {
                kanazawaSpots.count { checkedIds.contains(it.id) }
            }

            KanazawaWelcomeTicketDialog(
                langCode = strings.code,
                nearestSpot = nearestEntry?.first,
                nearestDistanceLabel = nearestEntry?.second?.let { formatDistanceLabel(it) },
                todayClosedKanazawaCount = todayClosedKzCount,
                kanazawaCheckedCount = kzCheckedCount,
                kanazawaTotalCount = kanazawaSpots.size,
                isTestPreview = kanazawaWelcomeIsTest,
                onGoNearestSpot = { spot ->
                    showKanazawaWelcome = false
                    currentTab = BottomTab.MAP
                    selectedSpot = spot
                    pickedPoint = null
                    mapController.animateTo(spot.lat, spot.lng, 16.4)
                },
                onDismiss = {
                    showKanazawaWelcome = false
                }
            )
        }

        // Non-forced Update Available Dialog with Real-Time In-App Download Progress Bar
        val updateInfo = availableUpdateDialog
        if (updateInfo != null) {
            val dismissUpdateDialog = {
                updateDownloadJob?.cancel()
                updateDownloadJob = null
                updateDownloading = false
                updateDownloadedBytes = 0L
                updateTotalBytes = -1L
                updateDownloadError = null
                downloadedApkFile = null
                availableUpdateDialog = null
            }
            val progressFraction = if (updateTotalBytes > 0L) {
                (updateDownloadedBytes.toFloat() / updateTotalBytes.toFloat()).coerceIn(0f, 1f)
            } else {
                0f
            }
            val pct = (progressFraction * 100).toInt()
            val downloadedMb = String.format("%.1f", updateDownloadedBytes / (1024.0 * 1024.0))
            val totalMb = if (updateTotalBytes > 0L) {
                String.format("%.1f", updateTotalBytes / (1024.0 * 1024.0))
            } else {
                null
            }

            AlertDialog(
                onDismissRequest = {
                    if (!updateDownloading) dismissUpdateDialog()
                },
                containerColor = Color.White,
                shape = RoundedCornerShape(24.dp),
                title = {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (updateDownloading) {
                                "正在下载 v${updateInfo.versionName}"
                            } else if (downloadedApkFile != null) {
                                "下载完成 · 准备安装"
                            } else {
                                "发现新版本 v${updateInfo.versionName}"
                            },
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )
                        Text(
                            text = "当前版本 v$installedVersionName → 最新版本 v${updateInfo.versionName}",
                            fontSize = 11.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = updateInfo.releaseNotes.ifBlank {
                                "检测到新的正式版安装包，建议前往更新以获得最新功能与体验优化。"
                            },
                            fontSize = 13.sp,
                            color = Color(0xFF334155),
                            lineHeight = 20.sp
                        )

                        if (updateDownloading || downloadedApkFile != null) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (updateTotalBytes > 0L || downloadedApkFile != null) {
                                    LinearProgressIndicator(
                                        progress = { if (downloadedApkFile != null) 1f else progressFraction },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(7.dp)
                                            .clip(RoundedCornerShape(999.dp)),
                                        color = Color(0xFFE11D48),
                                        trackColor = Color(0xFFFFE4E6)
                                    )
                                } else {
                                    LinearProgressIndicator(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(7.dp)
                                            .clip(RoundedCornerShape(999.dp)),
                                        color = Color(0xFFE11D48),
                                        trackColor = Color(0xFFFFE4E6)
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = if (downloadedApkFile != null) {
                                            "安装包已就绪"
                                        } else if (totalMb != null) {
                                            "$downloadedMb MB / $totalMb MB"
                                        } else {
                                            "已下载 $downloadedMb MB..."
                                        },
                                        fontSize = 11.sp,
                                        color = Color(0xFF64748B)
                                    )
                                    Text(
                                        text = if (downloadedApkFile != null) "100%" else if (updateTotalBytes > 0L) "$pct%" else "下载中",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFE11D48)
                                    )
                                }
                            }
                        }

                        if (updateDownloadError != null) {
                            Text(
                                text = "应用内下载失败：$updateDownloadError",
                                fontSize = 11.sp,
                                color = Color(0xFFDC2626),
                                lineHeight = 16.sp
                            )
                        }
                    }
                },
                confirmButton = {
                    val readyApk = downloadedApkFile
                    if (readyApk != null) {
                        Button(
                            onClick = {
                                ApkUpdateInstaller.launchSystemInstaller(context, readyApk)
                                    .onFailure { err ->
                                        Toast.makeText(context, "唤起安装失败：${err.message}", Toast.LENGTH_LONG).show()
                                    }
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE11D48))
                        ) {
                            Text("立即安装", color = Color.White, fontWeight = FontWeight.SemiBold)
                        }
                    } else if (updateDownloadError != null) {
                        Button(
                            onClick = {
                                val fallbackUrl = updateInfo.releasePageUrl.ifBlank { updateInfo.downloadUrl }
                                dismissUpdateDialog()
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(fallbackUrl)))
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE11D48))
                        ) {
                            Text("改用浏览器下载", color = Color.White, fontWeight = FontWeight.SemiBold)
                        }
                    } else if (!updateDownloading) {
                        Button(
                            onClick = {
                                val targetUrl = updateInfo.downloadUrl.ifBlank { updateInfo.releasePageUrl }
                                if (!targetUrl.endsWith(".apk", ignoreCase = true)) {
                                    dismissUpdateDialog()
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(targetUrl)))
                                    return@Button
                                }
                                updateDownloading = true
                                updateDownloadError = null
                                updateDownloadedBytes = 0L
                                updateTotalBytes = -1L
                                downloadedApkFile = null
                                updateDownloadJob = scope.launch {
                                    val res = ApkUpdateInstaller.downloadApk(
                                        context = context,
                                        downloadUrl = targetUrl,
                                        onProgress = { dl, total ->
                                            updateDownloadedBytes = dl
                                            updateTotalBytes = total
                                        }
                                    )
                                    updateDownloading = false
                                    res.onSuccess { file ->
                                        downloadedApkFile = file
                                        ApkUpdateInstaller.launchSystemInstaller(context, file)
                                            .onFailure { err ->
                                                Toast.makeText(context, "请允许安装应用：${err.message}", Toast.LENGTH_LONG).show()
                                            }
                                    }.onFailure { err ->
                                        if (err !is kotlinx.coroutines.CancellationException) {
                                            updateDownloadError = err.message ?: "网络连接中断"
                                        }
                                    }
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE11D48))
                        ) {
                            Text("确认更新", color = Color.White, fontWeight = FontWeight.SemiBold)
                        }
                    }
                },
                dismissButton = {
                    TextButton(onClick = dismissUpdateDialog) {
                        Text(
                            text = if (updateDownloading) "取消下载" else "取消",
                            color = Color(0xFF64748B)
                        )
                    }
                }
            )
        }
    }
}

@Composable
private fun MapThumbnailOverlay(
    mapController: MapController,
    visibleSpots: List<Spot>,
    categoryMap: Map<String, com.chikachi.hasunosora.pilgrimage.model.CategoryConfig>,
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
private fun RemoteSpotImageCard(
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

@Composable
private fun ImageActionSheetContent(
    isFavorite: Boolean,
    favLabel: String,
    saveLabel: String,
    onToggleFavorite: (() -> Unit)?,
    onSaveToGallery: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(top = 4.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (onToggleFavorite != null) {
            ImageActionSheetRow(
                icon = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                iconTint = if (isFavorite) Color(0xFFE11D48) else Color(0xFF57534E),
                iconBg = if (isFavorite) Color(0xFFFFF1F2) else Color(0xFFF3F2EE),
                label = favLabel,
                onClick = onToggleFavorite
            )
        }

        ImageActionSheetRow(
            icon = Icons.Default.Download,
            iconTint = Color(0xFF57534E),
            iconBg = Color(0xFFF3F2EE),
            label = saveLabel,
            onClick = onSaveToGallery
        )
    }
}

@Composable
private fun ImageActionSheetRow(
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = iconBg,
            modifier = Modifier.size(44.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconTint,
                    modifier = Modifier.size(21.dp)
                )
            }
        }
        Text(
            text = label,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF0F172A),
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = Color(0xFF94A3B8),
            modifier = Modifier.size(18.dp)
        )
    }
}
