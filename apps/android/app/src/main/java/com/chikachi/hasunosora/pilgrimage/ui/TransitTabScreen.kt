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

private enum class TransitPassFilter(val label: String) {
    ALL("全部交通"),
    JR_HOKURIKU("JR 4日券 · ¥7,000"),
    KANAZAWA_1DAY("金泽 1日券 · ¥800")
}

private enum class TransitCoverage { FREE, WARN, PAID }

private data class TransitRouteItem(
    val id: String,
    val sectionTitle: String?,
    val isRail: Boolean,
    val title: String,
    val subtitle: String,
    val duration: String,
    val frequency: String,
    val platform: String,
    val description: String,
    val warning: String? = null,
    val jrCoverage: TransitCoverage,
    val bus1dCoverage: TransitCoverage,
    val tagAll: String,
    val tagJr: String,
    val tagBus1d: String,
    val defaultOrigin: String,
    val destination: String,
    val preferUserOrigin: Boolean = false,
    val officialUrl: String
)

private data class KanazawaQuickDest(
    val name: String,
    val stopHint: String,
    val jrRec: String,
    val normalRec: String,
    val jrFree: Boolean,
    val mapDestination: String
)

private val TRANSIT_RAIL_ROUTES = listOf(
    TransitRouteItem(
        id = "rail-kaga",
        sectionTitle = "金泽 — 加贺 / 小松 / 福井方向",
        isRail = true,
        title = "金泽 → 加贺温泉 · 芦原温泉",
        subtitle = "北陆新干线（つるぎ / はくたか · 自由席）",
        duration = "约 25 分钟",
        frequency = "每小时 1–2 班",
        platform = "新干线 11–14 站台",
        description = "前往加贺温泉、山代/山中温泉、汤之国之森、月兔之里及吉崎渚公园最快线路。",
        warning = "2024 年后旧在来线已改为 IR 石川铁道，不适用 JR 4日券；请直接刷 Pass 乘新干线自由席。",
        jrCoverage = TransitCoverage.FREE,
        bus1dCoverage = TransitCoverage.PAID,
        tagAll = "JR 4日券 自由席",
        tagJr = "JR 券免费",
        tagBus1d = "1日券不含",
        defaultOrigin = "Kanazawa Station, Ishikawa, Japan",
        destination = "Kagaonsen Station, Ishikawa, Japan",
        officialUrl = "https://www.westjr.co.jp/global/sc/ticket/pass/hokuriku/"
    ),
    TransitRouteItem(
        id = "rail-noto",
        sectionTitle = "金泽 — 能登方向",
        isRail = true,
        title = "金泽 → 羽咋 · 七尾 · 和仓温泉",
        subtitle = "JR 七尾线（特急 能登かがり火 / 普通）",
        duration = "约 60–65 分钟",
        frequency = "每小时 1–2 班",
        platform = "在来线 3–6 号（看屏）",
        description = "前往羽咋、七尾与和仓温泉的铁路干线；去增穗浦海岸可在羽咋站换乘能登巴士。",
        warning = "金泽–津幡段借道 IR 石川铁道：JR 4日券仅限直通过路，中途下车将整段失效。",
        jrCoverage = TransitCoverage.WARN,
        bus1dCoverage = TransitCoverage.PAID,
        tagAll = "JR 券过路可用",
        tagJr = "过路免费",
        tagBus1d = "1日券不含",
        defaultOrigin = "Kanazawa Station, Ishikawa, Japan",
        destination = "Wakuraonsen Station, Ishikawa, Japan",
        officialUrl = "https://www.westjr.co.jp/global/sc/ticket/pass/hokuriku/"
    )
)

private val TRANSIT_KANAZAWA_BUS_ROUTES = listOf(
    TransitRouteItem(
        id = "bus-west-jr",
        sectionTitle = "JR 北陆 4 日券可免费搭乘",
        isRail = false,
        title = "西日本 JR 巴士（金泽市内线）",
        subtitle = "JR 巴士普通路线 · 支持 Suica / ICOCA",
        duration = "东茶屋街 10 分",
        frequency = "15–30 分/班",
        platform = "东口 4・5 号（多为5号）",
        description = "经停近江町市场（武藏ヶ辻）、桥场町（东茶屋街/卯辰山脚）、兼六园下·金泽城；下车出示 JR Pass 即可。",
        jrCoverage = TransitCoverage.FREE,
        bus1dCoverage = TransitCoverage.FREE,
        tagAll = "JR / 1日券通用",
        tagJr = "JR 券免费",
        tagBus1d = "1日券免费",
        defaultOrigin = "Kanazawa Station, Ishikawa, Japan",
        destination = "Higashi Chaya District, Kanazawa, Japan",
        preferUserOrigin = true,
        officialUrl = "https://www.nishinihonjrbus.co.jp/route/kanazawa/"
    ),
    TransitRouteItem(
        id = "bus-loop",
        sectionTitle = "北铁巴士系（JR 券不含 · 适用 ¥800 一日券）",
        isRail = false,
        title = "城下町金泽周游巴士（RL / LL）",
        subtitle = "北陆铁道市区观光环线",
        duration = "环线约 45 分",
        frequency = "右 15 / 左 20 分",
        platform = "东口 7 号站台",
        description = "串联近江町市场、东茶屋街、兼六园、21 世纪美术馆与西茶屋街，约 8:30–18:00 运营。支持交通 IC 与信用卡拍卡。",
        jrCoverage = TransitCoverage.PAID,
        bus1dCoverage = TransitCoverage.FREE,
        tagAll = "1日券免费",
        tagJr = "JR 券不含",
        tagBus1d = "1日券免费",
        defaultOrigin = "Kanazawa Station, Ishikawa, Japan",
        destination = "Kenroku-en, Kanazawa, Japan",
        preferUserOrigin = true,
        officialUrl = "http://www.hokutetsu.co.jp/tourism-bus/castle-town"
    ),
    TransitRouteItem(
        id = "bus-hokutetsu-local",
        sectionTitle = null,
        isRail = false,
        title = "北铁普通路线 & 金泽 Flat Bus",
        subtitle = "覆盖石引、卯辰山、大野港等城外机位",
        duration = "15–35 分钟",
        frequency = "按线路实时查",
        platform = "东口 1–11 / 西口",
        description = "前往石引图书馆、卯辰山周边、金泽港邮轮码头等非环线圣地的主力公交。",
        warning = "部分普通北铁巴士不支持 Suica / ICOCA，建议备好信用卡拍卡、¥800 一日券或零钱。",
        jrCoverage = TransitCoverage.PAID,
        bus1dCoverage = TransitCoverage.FREE,
        tagAll = "指定区 1日券免费",
        tagJr = "JR 券不含",
        tagBus1d = "指定区免费",
        defaultOrigin = "Kanazawa Station, Ishikawa, Japan",
        destination = "Ishikawa Prefectural Library, Kanazawa, Japan",
        preferUserOrigin = true,
        officialUrl = "http://www.hokutetsu.co.jp/route-bus"
    )
)

private val TRANSIT_KAGA_NOTO_ROUTES = listOf(
    TransitRouteItem(
        id = "bus-canbus",
        sectionTitle = "加贺温泉区（JR 加贺温泉站发车）",
        isRail = false,
        title = "加贺周游巴士 CANBUS",
        subtitle = "山回线（山代/山中/汤之国）· 海回线（片山津/月兔之里）",
        duration = "单圈 60–90 分",
        frequency = "约 1 小时/班",
        platform = "加贺温泉站前",
        description = "约 8:30–18:00 运行，需另购 CANBUS 1日/2日券，覆盖加贺主要温泉街与圣地。",
        warning = "班次较稀疏，下车逛点前务必先确认好回程发车时刻。",
        jrCoverage = TransitCoverage.PAID,
        bus1dCoverage = TransitCoverage.PAID,
        tagAll = "另购 CANBUS 券",
        tagJr = "JR 券不含",
        tagBus1d = "金泽券不含",
        defaultOrigin = "Kagaonsen Station, Ishikawa, Japan",
        destination = "Yamashiro Onsen, Kaga, Ishikawa, Japan",
        officialUrl = "https://www.kaga-canbus.jp/"
    ),
    TransitRouteItem(
        id = "bus-noto",
        sectionTitle = "能登半岛接驳",
        isRail = false,
        title = "北铁能登巴士（羽咋 / 七尾方向）",
        subtitle = "增穗浦海岸（世界最长长椅）及沿岸路线",
        duration = "羽咋出发 50 分",
        frequency = "每日数班",
        platform = "羽咋 / 七尾站前",
        description = "能登地区农村班次较少，建议出发前直接通过 Google 地图确认当日往返班次。",
        jrCoverage = TransitCoverage.PAID,
        bus1dCoverage = TransitCoverage.PAID,
        tagAll = "单独购票",
        tagJr = "JR 券不含",
        tagBus1d = "金泽券不含",
        defaultOrigin = "Hakui Station, Ishikawa, Japan",
        destination = "World's Longest Bench, Shika, Ishikawa, Japan",
        officialUrl = "http://www.hokutetsu.co.jp/route-bus"
    )
)

private val KANAZAWA_QUICK_DESTS = listOf(
    KanazawaQuickDest(
        name = "东茶屋街 · 卯辰山",
        stopHint = "桥场町下车",
        jrRec = "优先东口 4・5 号站台「西日本 JR 巴士」→ 桥场町（JR 4日券免费，约 10 分钟）。去卯辰山见晴台可下车步行上山，或按实时导航换乘上山巴士。",
        normalRec = "东口 7 号站台「城下町周游巴士（右回 RL）」→ 桥场町（约 10 分钟，每 15 分一班，支持 Suica / 1日券）。",
        jrFree = true,
        mapDestination = "Higashi Chaya District, Kanazawa, Japan"
    ),
    KanazawaQuickDest(
        name = "兼六园 · 21世纪美术馆",
        stopHint = "兼六园下 / 广坂",
        jrRec = "东口 5 号站台「西日本 JR 巴士」→ 兼六园下·金泽城（JR 4日券免费，约 12 分钟）。",
        normalRec = "东口 7 号站台「城下町周游巴士（右/左回均可）」或东口 6 号站台往兼六园方向巴士（约 12–15 分钟）。",
        jrFree = true,
        mapDestination = "Kenroku-en, Kanazawa, Japan"
    ),
    KanazawaQuickDest(
        name = "近江町市场",
        stopHint = "武藏ヶ辻下车",
        jrRec = "东口 4・5 号站台「西日本 JR 巴士」→ 武藏ヶ辻（JR 4日券免费，约 5 分钟；步行也仅需 15 分钟）。",
        normalRec = "东口任意往香林坊/桥场町方向巴士几乎全停武藏ヶ辻（仅 2 站，约 5 分钟）。",
        jrFree = true,
        mapDestination = "Omicho Market, Kanazawa, Japan"
    ),
    KanazawaQuickDest(
        name = "西茶屋街 · 寺町",
        stopHint = "广小路下车",
        jrRec = "JR 巴士不直达西茶屋街，建议改走东口 7 号站台「城下町周游巴士（左回 LL）」→ 广小路（约 15 分钟，支持 Suica / 1日券）。",
        normalRec = "东口 7 号站台「城下町周游巴士（左回 LL）」直达广小路（约 15 分钟，每 20 分一班）。",
        jrFree = false,
        mapDestination = "Nishi Chaya District, Kanazawa, Japan"
    ),
    KanazawaQuickDest(
        name = "石引 · 金泽图书馆",
        stopHint = "小立野方向",
        jrRec = "JR 巴士不覆盖，请从东口 6 号站台乘北铁往小立野・石引方向巴士（注意部分普通北铁仅支持信用卡拍卡 / 1日券 / 现金）。",
        normalRec = "东口 6 号站台乘北铁往小立野・石引方向巴士（约 20 分钟），备好 ¥800 一日券或信用卡拍卡。",
        jrFree = false,
        mapDestination = "Ishikawa Prefectural Library, Kanazawa, Japan"
    ),
    KanazawaQuickDest(
        name = "大野港 · 邮轮码头",
        stopHint = "金泽港海边机位",
        jrRec = "JR 巴士不覆盖，需从金泽站西口 3 号站台乘北铁往金泽港・大野方向巴士（约 25–30 分钟）。",
        normalRec = "金泽站西口 3 号站台乘北铁往金泽港・大野方向巴士（约 25–30 分钟，建议出发前看回程末班车）。",
        jrFree = false,
        mapDestination = "Kanazawa Port Cruise Terminal, Ishikawa, Japan"
    )
)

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
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current

    var selectedPass by remember { mutableStateOf(TransitPassFilter.ALL) }
    var lastActivePass by remember { mutableStateOf(TransitPassFilter.JR_HOKURIKU) }
    var onlyCovered by remember { mutableStateOf(false) }
    var activeSegment by remember { mutableIntStateOf(0) } // 0=城际铁路, 1=金泽巴士, 2=加贺・能登
    var showDestSheet by remember { mutableStateOf(false) }
    var selectedDestIdx by remember { mutableIntStateOf(0) }

    val segmentLabels = remember { listOf("城际铁路", "金泽巴士", "加贺・能登") }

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
                Column {
                    Text(
                        text = "北陆交通",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF1C1917),
                        letterSpacing = (-0.4).sp
                    )
                    Text(
                        text = "金泽 · 加贺 · 能登 巡礼速查",
                        fontSize = 11.5.sp,
                        color = Color(0xFF78716C),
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
                                text = "覆盖图",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1C1917)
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
                                text = "去哪怎么坐",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1C1917)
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
                                text = pass.label,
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
                    0 -> TRANSIT_RAIL_ROUTES
                    1 -> TRANSIT_KANAZAWA_BUS_ROUTES
                    else -> TRANSIT_KAGA_NOTO_ROUTES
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
                                    text = "当前分类下没有该周游券覆盖线路",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1C1917)
                                )
                                Text(
                                    text = "可关闭上方「仅显示可用线路」查看自费接驳方式",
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
                                        text = "选车建议：持有 JR 北陆 4 日券时，金泽市内优先走东口 4・5 号站台（西日本 JR 巴士）免费乘车；若当天需高频跑茶屋街、石引或大野港，再补一张 ¥800 一日券。",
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

        // 「去哪怎么坐」Kanazawa Quick Destination Recommendation Sheet
        if (showDestSheet) {
            val destSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = { showDestSheet = false },
                sheetState = destSheetState,
                containerColor = Color(0xFFF7F4EF),
                shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
            ) {
                val activeDest = KANAZAWA_QUICK_DESTS[selectedDestIdx.coerceIn(0, KANAZAWA_QUICK_DESTS.lastIndex)]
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
                            text = "从金泽站出发 · 去哪怎么坐",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF1C1917)
                        )
                        Text(
                            text = when (selectedPass) {
                                TransitPassFilter.JR_HOKURIKU -> "当前已选 JR 北陆 4 日券：优先推荐免费站台"
                                TransitPassFilter.KANAZAWA_1DAY -> "当前已选金泽巴士 1 日券：全市内巴士直乘"
                                TransitPassFilter.ALL -> "点选金泽核心片区，立刻看站台与省钱建议"
                            },
                            fontSize = 11.5.sp,
                            color = Color(0xFF78716C)
                        )
                    }

                    // 2-column destination grid
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        KANAZAWA_QUICK_DESTS.chunked(2).forEachIndexed { rowIdx, pair ->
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
                                    text = "推荐乘车方案",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF1C1917)
                                )
                                val badgeBg = if (activeDest.jrFree) Color(0xFFECFDF5) else Color(0xFFF5F2EC)
                                val badgeFg = if (activeDest.jrFree) Color(0xFF047857) else Color(0xFF78716C)
                                val badgeText = if (useJr) {
                                    if (activeDest.jrFree) "JR 券可免费坐" else "JR 券不含 · 需坐北铁"
                                } else {
                                    if (activeDest.jrFree) "支持 JR 券 / 1日券" else "北铁线路"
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
                                        text = "打开 Google 地图查下一班",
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
    onToggleOnlyCovered: (Boolean) -> Unit
) {
    val isJr = pass == TransitPassFilter.JR_HOKURIKU
    val title = if (isJr) "JR-WEST 北陆地区铁路周游券（4日）" else "金泽市内巴士 1 日自由乘车券"
    val price = if (isJr) "¥7,000" else "¥800"
    val rules = if (isJr) {
        listOf(
            Color(0xFF047857) to "覆盖：北陆新干线（敦贺–黑部宇奈月温泉）自由席、JR 七尾线、西日本 JR 巴士金泽市内线。",
            Color(0xFFB45309) to "注意：七尾线经 IR 石川铁道（金泽–津幡）仅限直通过路，中途不可下车。",
            Color(0xFFA8A29E) to "不含：北铁巴士（城下町周游/普通线）、加贺 CANBUS、能登巴士及新干线指定席。"
        )
    } else {
        listOf(
            Color(0xFF047857) to "覆盖：城下町周游巴士（右/左回）、Flat Bus、市内指定区北铁普通线及西日本 JR 巴士。",
            Color(0xFF047857) to "附带：出示当日券享 21 世纪美术馆等 27 处文化设施门票折扣，坐 4 趟即回本。",
            Color(0xFFA8A29E) to "不含：JR 城际铁路、加贺 CANBUS 及能登长途巴士。"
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
                    text = "仅显示当前周游券可用线路",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1C1917)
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
                            label = "耗时",
                            value = route.duration,
                            modifier = Modifier.weight(1f)
                        )
                        VerticalDivider(thickness = 1.dp, color = Color(0xFFF1E7DA))
                        TransitSpecCell(
                            icon = Icons.Default.Autorenew,
                            label = "频次",
                            value = route.frequency,
                            modifier = Modifier.weight(1f)
                        )
                        VerticalDivider(thickness = 1.dp, color = Color(0xFFF1E7DA))
                        TransitSpecCell(
                            icon = Icons.Default.Place,
                            label = "站台",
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
                        text = "实时班次",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1C1917)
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
                        text = "官方时刻表",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1C1917)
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
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val view = LocalView.current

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
                contentDescription = "JR 北陆 4 日券适用区域覆盖图",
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
                        contentDescription = "关闭",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Text(
                text = "JR 北陆 4 日券适用区域图",
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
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
                        contentDescription = "保存图片",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        Text(
            text = "双指放大 / 双击重置 · 长按或点右上角可保存至相册",
            fontSize = 11.sp,
            color = Color.White.copy(alpha = 0.7f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 26.dp)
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
                            text = "保存覆盖图至系统相册",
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
