package com.chikachi.hasunosora.pilgrimage.ui

import java.util.Locale

data class AppStrings(
    val code: String,
    val tabMap: String,
    val tabFavorites: String,
    val tabProfile: String,
    val searchPlaceholder: String,
    val clearFilter: String,
    val checkedIn: String,
    val markCheckIn: String,
    val googleMapsNav: String,
    val originalJaName: String,
    val languageTitle: String,
    val languageHint: String,
    val followSystem: String,
    val categoryProgressTitle: String,
    val categoryProgressHint: String,
    val statChecked: String,
    val statFavorites: String,
    val statCategories: String,
    val categoryLabels: Map<String, String>
)

fun detectDeviceLang(): String {
    val lang = Locale.getDefault().language.lowercase(Locale.ROOT)
    return when {
        lang.startsWith("ja") -> "ja"
        lang.startsWith("ko") -> "ko"
        lang.startsWith("zh") -> "zh"
        else -> "en"
    }
}

fun resolveAppStrings(pref: String): AppStrings {
    val code = if (pref == "auto") detectDeviceLang() else pref
    return when (code) {
        "ja" -> AppStrings(
            code = "ja",
            tabMap = "マップ",
            tabFavorites = "お気に入り",
            tabProfile = "マイページ",
            searchPlaceholder = "スポット名・カード名で検索…",
            clearFilter = "✕ 解除",
            checkedIn = "巡礼済み",
            markCheckIn = "チェックイン",
            googleMapsNav = "Google マップで案内",
            originalJaName = "公式表記",
            languageTitle = "表示言語",
            languageHint = "端末の言語を自動検出・即時切替",
            followSystem = "端末に合わせる",
            categoryProgressTitle = "カテゴリ別巡礼進捗",
            categoryProgressHint = "タップでマップを絞り込み",
            statChecked = "巡礼",
            statFavorites = "行きたい",
            statCategories = "分類",
            categoryLabels = mapOf(
                "activity" to "活動記録",
                "prep" to "せーはす",
                "card" to "カード",
                "art" to "イラスト",
                "video" to "PV / MV",
                "wxm" to "With×Meets",
                "seiyuu" to "キャスト",
                "collab" to "コラボ",
                "other" to "その他"
            )
        )
        "en" -> AppStrings(
            code = "en",
            tabMap = "Map",
            tabFavorites = "Saved",
            tabProfile = "Me",
            searchPlaceholder = "Search spots, Japanese name, cards…",
            clearFilter = "✕ Clear",
            checkedIn = "Visited",
            markCheckIn = "Check in",
            googleMapsNav = "Google Maps",
            originalJaName = "Japanese Name",
            languageTitle = "Language",
            languageHint = "Auto-detects device language · Instant switch",
            followSystem = "System",
            categoryProgressTitle = "Progress by Source",
            categoryProgressHint = "Tap any category to filter on map",
            statChecked = "Visited",
            statFavorites = "Saved",
            statCategories = "Tags",
            categoryLabels = mapOf(
                "activity" to "Story",
                "prep" to "Sehasu",
                "card" to "Cards",
                "art" to "Art",
                "video" to "PV / MV",
                "wxm" to "With×Meets",
                "seiyuu" to "Cast",
                "collab" to "Collab",
                "other" to "Other"
            )
        )
        "ko" -> AppStrings(
            code = "ko",
            tabMap = "지도",
            tabFavorites = "찜",
            tabProfile = "내 정보",
            searchPlaceholder = "장소, 일본어명, 카드 검색…",
            clearFilter = "✕ 초기화",
            checkedIn = "방문 완료",
            markCheckIn = "방문 체크",
            googleMapsNav = "Google 지도 길찾기",
            originalJaName = "일본어 원문명",
            languageTitle = "표시 언어",
            languageHint = "기기 언어 자동 감지 · 즉시 전환",
            followSystem = "시스템 언어",
            categoryProgressTitle = "카테고리별 순례 진행도",
            categoryProgressHint = "탭하여 지도에서 필터링",
            statChecked = "방문",
            statFavorites = "찜",
            statCategories = "분류",
            categoryLabels = mapOf(
                "activity" to "활동기록",
                "prep" to "세하스",
                "card" to "카드",
                "art" to "일러스트",
                "video" to "PV / MV",
                "wxm" to "With×Meets",
                "seiyuu" to "성우 방문",
                "collab" to "콜라보",
                "other" to "기타 성지"
            )
        )
        else -> AppStrings(
            code = "zh",
            tabMap = "地图",
            tabFavorites = "收藏",
            tabProfile = "我的",
            searchPlaceholder = "搜索莲之空地标、日语名、卡面…",
            clearFilter = "✕ 清除",
            checkedIn = "已打卡",
            markCheckIn = "标记打卡",
            googleMapsNav = "Google 地图导航",
            originalJaName = "日语原名",
            languageTitle = "显示语言",
            languageHint = "默认跟随系统语言 · 切换即时生效",
            followSystem = "跟随系统",
            categoryProgressTitle = "分类打卡进度",
            categoryProgressHint = "点击任意分类可在地图筛选对应点位",
            statChecked = "打卡",
            statFavorites = "想去",
            statCategories = "分类",
            categoryLabels = mapOf(
                "activity" to "活动记录",
                "prep" to "准备莲",
                "card" to "卡面",
                "art" to "插画漫画",
                "video" to "PV / MV",
                "wxm" to "With×Meets",
                "seiyuu" to "声优探店",
                "collab" to "联动场地",
                "other" to "其他圣地"
            )
        )
    }
}
