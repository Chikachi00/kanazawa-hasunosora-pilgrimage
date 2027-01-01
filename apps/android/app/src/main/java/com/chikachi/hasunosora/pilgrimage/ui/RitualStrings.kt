package com.chikachi.hasunosora.pilgrimage.ui

internal data class RitualUiStrings(
    // Route planner
    val routePlanChip: String,
    val routeTitle: String,
    val routeStartHere: String,
    val routeStartStation: String,
    val routeStartFallback: String,
    val routeStartPrefix: String,
    val routeStopsUnit: String,
    val routeWeekdays: List<Pair<String, String>>,
    val routeClosedBanner: (Int) -> String,
    val routeLegPrefix: String,
    val routeWalkMins: (Int) -> String,
    val routeTransitTip: String,
    val routeStatusClosed: String,
    val routeStatusRestDay: String,
    val routeOpenMapsBtn: (Int) -> String,
    val routeAlgoDirect: String,
    val routeAlgoHeldKarp: String,
    val routeAlgoTwoOpt: String,

    // Landmark stamps
    val stampUnlockedHeading: (String) -> String,
    val stampSaveBtn: String,
    val stampWallTitle: String,
    val stampWallSubAdmin: String,
    val stampWallSubUser: String,
    val stampLockedLabel: String,
    val stampNames: Map<String, String>,
    val stampTitles: Map<String, String>,

    // Check-in stamp fallback
    val checkedFallback: String,

    // Poster canvas
    val posterDefaultNick: String,
    val posterSubtitle: String,
    val posterStatChecked: String,
    val posterStatRate: String,
    val posterStatCats: String,
    val posterSectionCats: String,
    val posterSectionFootprints: String,
    val posterEmptyFootprints: String,
    val posterFooterBrand: String
)

internal fun resolveRitualStrings(langCode: String): RitualUiStrings = when (langCode) {
    "ja" -> RITUAL_JA
    "en" -> RITUAL_EN
    "ko" -> RITUAL_KO
    else -> RITUAL_ZH
}

internal fun formatRouteAlgorithmLabel(raw: String, langCode: String): String {
    val rs = resolveRitualStrings(langCode)
    return when {
        raw.contains("Held-Karp") -> rs.routeAlgoHeldKarp
        raw.contains("2-Opt") -> rs.routeAlgoTwoOpt
        else -> rs.routeAlgoDirect
    }
}

private val RITUAL_ZH = RitualUiStrings(
    routePlanChip = "顺路排程",
    routeTitle = "想去顺路排程",
    routeStartHere = "当前位置",
    routeStartStation = "金泽站 鼓门",
    routeStartFallback = "区域中心",
    routeStartPrefix = "起点：",
    routeStopsUnit = "站",
    routeWeekdays = listOf(
        "Mon" to "周一", "Tue" to "周二", "Wed" to "周三",
        "Thu" to "周四", "Fri" to "周五", "Sat" to "周六", "Sun" to "周日"
    ),
    routeClosedBanner = { n -> "⚠️ 该出发日有 $n 处收藏点位定休，已在下方标黄提醒" },
    routeLegPrefix = "↓ 距上一站 ",
    routeWalkMins = { m -> "步行约 $m 分钟" },
    routeTransitTip = "建议巴士/电车",
    routeStatusClosed = "已停业",
    routeStatusRestDay = "今日定休",
    routeOpenMapsBtn = { n -> "一键导入 Google 地图多点导航（前 $n 站）" },
    routeAlgoDirect = "直达",
    routeAlgoHeldKarp = "精确最优 (Held-Karp)",
    routeAlgoTwoOpt = "2-Opt 局部最优",
    stampUnlockedHeading = { t -> "解锁「$t」纪念章！" },
    stampSaveBtn = "收进护照印章墙",
    stampWallTitle = "金泽限定纪念章墙",
    stampWallSubAdmin = "实地 200m 打卡解锁 · 开发者可点击任意章预览",
    stampWallSubUser = "实地抵达 200m 内定位或打卡自动点亮",
    stampLockedLabel = "未解锁",
    stampNames = mapOf(
        "utatsuyama" to "卯辰山见晴台",
        "tsuzumi" to "金泽站·鼓门",
        "kenrokuen" to "兼六园",
        "higashi" to "东茶屋街",
        "omicho" to "近江町市场"
    ),
    stampTitles = mapOf(
        "utatsuyama" to "展望 · 卯辰山",
        "tsuzumi" to "始点 · 鼓門",
        "kenrokuen" to "庭園 · 兼六園",
        "higashi" to "茶屋 · ひがし",
        "omicho" to "市場 · 近江町"
    ),
    checkedFallback = "已打卡",
    posterDefaultNick = "莲之空旅人",
    posterSubtitle = "金泽莲之空圣地巡礼足迹",
    posterStatChecked = "已打卡圣地",
    posterStatRate = "全库制霸率",
    posterStatCats = "点亮分类",
    posterSectionCats = "分类打卡进度",
    posterSectionFootprints = "已打卡圣地足迹",
    posterEmptyFootprints = "金泽圣地巡礼即将启程 ✨",
    posterFooterBrand = "Hasutabi · 莲之空圣地巡礼地图"
)

private val RITUAL_JA = RitualUiStrings(
    routePlanChip = "ルート作成",
    routeTitle = "巡礼ルート自動作成",
    routeStartHere = "現在地",
    routeStartStation = "金沢駅 鼓門",
    routeStartFallback = "エリア中心",
    routeStartPrefix = "出発：",
    routeStopsUnit = "箇所",
    routeWeekdays = listOf(
        "Mon" to "月", "Tue" to "火", "Wed" to "水",
        "Thu" to "木", "Fri" to "金", "Sat" to "土", "Sun" to "日"
    ),
    routeClosedBanner = { n -> "⚠️ 選択した曜日に定休日が $n 箇所あります（黄色表示）" },
    routeLegPrefix = "↓ 前の地点から ",
    routeWalkMins = { m -> "徒歩約 $m 分" },
    routeTransitTip = "バス・電車推奨",
    routeStatusClosed = "閉店",
    routeStatusRestDay = "本日定休",
    routeOpenMapsBtn = { n -> "Google マップで複数地点ナビを開く（先頭 $n 箇所）" },
    routeAlgoDirect = "直行",
    routeAlgoHeldKarp = "厳密最適 (Held-Karp)",
    routeAlgoTwoOpt = "2-Opt 近似最適",
    stampUnlockedHeading = { t -> "「$t」スタンプを獲得！" },
    stampSaveBtn = "スタンプ帳にしまう",
    stampWallTitle = "金沢限定スタンプ帳",
    stampWallSubAdmin = "現地200m以内で解禁 · 開発者はタップでプレビュー可",
    stampWallSubUser = "現地200m以内で位置情報取得またはチェックインで解禁",
    stampLockedLabel = "未獲得",
    stampNames = mapOf(
        "utatsuyama" to "卯辰山見晴らし台",
        "tsuzumi" to "金沢駅・鼓門",
        "kenrokuen" to "兼六園",
        "higashi" to "ひがし茶屋街",
        "omicho" to "近江町市場"
    ),
    stampTitles = mapOf(
        "utatsuyama" to "展望 · 卯辰山",
        "tsuzumi" to "始点 · 鼓門",
        "kenrokuen" to "庭園 · 兼六園",
        "higashi" to "茶屋 · ひがし",
        "omicho" to "市場 · 近江町"
    ),
    checkedFallback = "訪問済",
    posterDefaultNick = "蓮ノ空の旅人",
    posterSubtitle = "金沢 蓮ノ空 聖地巡礼の足跡",
    posterStatChecked = "訪問済み",
    posterStatRate = "制覇率",
    posterStatCats = "解放カテゴリ",
    posterSectionCats = "カテゴリ別進捗",
    posterSectionFootprints = "訪問した聖地",
    posterEmptyFootprints = "金沢巡礼の旅がもうすぐ始まります ✨",
    posterFooterBrand = "Hasutabi · 蓮ノ空 聖地巡礼マップ"
)

private val RITUAL_EN = RitualUiStrings(
    routePlanChip = "Plan Route",
    routeTitle = "Smart Route Planner",
    routeStartHere = "My Location",
    routeStartStation = "Kanazawa Sta.",
    routeStartFallback = "Area Center",
    routeStartPrefix = "Start: ",
    routeStopsUnit = "stops",
    routeWeekdays = listOf(
        "Mon" to "Mon", "Tue" to "Tue", "Wed" to "Wed",
        "Thu" to "Thu", "Fri" to "Fri", "Sat" to "Sat", "Sun" to "Sun"
    ),
    routeClosedBanner = { n -> "⚠️ $n saved spot(s) are closed on this day (highlighted below)" },
    routeLegPrefix = "↓ From prev: ",
    routeWalkMins = { m -> "~$m min walk" },
    routeTransitTip = "Bus / transit advised",
    routeStatusClosed = "Closed",
    routeStatusRestDay = "Closed",
    routeOpenMapsBtn = { n -> "Open Multi-Stop Route in Google Maps (First $n)" },
    routeAlgoDirect = "Direct",
    routeAlgoHeldKarp = "Exact Optimal (Held-Karp)",
    routeAlgoTwoOpt = "2-Opt Optimized",
    stampUnlockedHeading = { t -> "Unlocked \"$t\" Stamp!" },
    stampSaveBtn = "Keep in Passport",
    stampWallTitle = "Kanazawa Landmark Stamps",
    stampWallSubAdmin = "Unlock within 200m · Dev preview enabled",
    stampWallSubUser = "Auto-unlocks within 200m on site or on check-in",
    stampLockedLabel = "Locked",
    stampNames = mapOf(
        "utatsuyama" to "Utatsuyama",
        "tsuzumi" to "Tsuzumi-mon",
        "kenrokuen" to "Kenroku-en",
        "higashi" to "Higashi Chaya",
        "omicho" to "Omicho Market"
    ),
    stampTitles = mapOf(
        "utatsuyama" to "View · Utatsuyama",
        "tsuzumi" to "Gate · Tsuzumi-mon",
        "kenrokuen" to "Garden · Kenroku-en",
        "higashi" to "District · Higashi",
        "omicho" to "Market · Omicho"
    ),
    checkedFallback = "Visited",
    posterDefaultNick = "Hasunosora Traveler",
    posterSubtitle = "Kanazawa Hasunosora Pilgrimage Log",
    posterStatChecked = "Visited",
    posterStatRate = "Completion",
    posterStatCats = "Categories",
    posterSectionCats = "Category Progress",
    posterSectionFootprints = "Visited Spots",
    posterEmptyFootprints = "Your Kanazawa pilgrimage begins soon ✨",
    posterFooterBrand = "Hasutabi · Hasunosora Pilgrimage Map"
)

private val RITUAL_KO = RitualUiStrings(
    routePlanChip = "동선 계획",
    routeTitle = "성지순례 동선 계획",
    routeStartHere = "현재 위치",
    routeStartStation = "가나자와역 쓰즈미몬",
    routeStartFallback = "지역 중심",
    routeStartPrefix = "출발: ",
    routeStopsUnit = "곳",
    routeWeekdays = listOf(
        "Mon" to "월", "Tue" to "화", "Wed" to "수",
        "Thu" to "목", "Fri" to "금", "Sat" to "토", "Sun" to "일"
    ),
    routeClosedBanner = { n -> "⚠️ 선택한 요일에 정기 휴무 스팟이 ${n}곳 있습니다 (노란색 표시)" },
    routeLegPrefix = "↓ 이전 지점에서 ",
    routeWalkMins = { m -> "도보 약 ${m}분" },
    routeTransitTip = "버스/전철 추천",
    routeStatusClosed = "폐업",
    routeStatusRestDay = "휴무",
    routeOpenMapsBtn = { n -> "Google 지도 다중 경로 열기 (상위 ${n}곳)" },
    routeAlgoDirect = "직행",
    routeAlgoHeldKarp = "정확 최적 (Held-Karp)",
    routeAlgoTwoOpt = "2-Opt 최적화",
    stampUnlockedHeading = { t -> "「$t」 스탬프 획득!" },
    stampSaveBtn = "스탬프북에 보관",
    stampWallTitle = "가나자와 한정 스탬프북",
    stampWallSubAdmin = "현지 200m 내 해금 · 개발자 미리보기 가능",
    stampWallSubUser = "현지 200m 이내 위치 확인 또는 체크인 시 자동 해금",
    stampLockedLabel = "미획득",
    stampNames = mapOf(
        "utatsuyama" to "우타쓰야마 전망대",
        "tsuzumi" to "가나자와역 쓰즈미몬",
        "kenrokuen" to "겐로쿠엔",
        "higashi" to "히가시차야 거리",
        "omicho" to "오미초 시장"
    ),
    stampTitles = mapOf(
        "utatsuyama" to "전망 · 우타쓰야마",
        "tsuzumi" to "시작 · 쓰즈미몬",
        "kenrokuen" to "정원 · 겐로쿠엔",
        "higashi" to "찻집 · 히가시",
        "omicho" to "시장 · 오미초"
    ),
    checkedFallback = "방문함",
    posterDefaultNick = "하스노소라 여행자",
    posterSubtitle = "가나자와 하스노소라 성지순례 발자취",
    posterStatChecked = "방문 완료",
    posterStatRate = "달성률",
    posterStatCats = "해금 분류",
    posterSectionCats = "분류별 진행률",
    posterSectionFootprints = "방문한 성지",
    posterEmptyFootprints = "가나자와 성지순례가 곧 시작됩니다 ✨",
    posterFooterBrand = "Hasutabi · 하스노소라 성지순례 지도"
)
