package com.chikachi.hasunosora.pilgrimage.data

import com.chikachi.hasunosora.pilgrimage.model.Spot
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

object SupabaseConfig {
    const val URL = "https://mfgwzqitwjhbdvpxvrfp.supabase.co"
    const val PUBLISHABLE_KEY = "sb_publishable_HkikTqEEqsCQLqGjMOXmKA_uqijEEE_"
    const val REDIRECT_URI = "hasunosora://auth-callback"
}

@Serializable
data class SupabaseUserMetadata(
    @SerialName("avatar_url") val avatarUrl: String? = null,
    val picture: String? = null,
    @SerialName("full_name") val fullName: String? = null,
    val name: String? = null
)

@Serializable
data class SupabaseUserInfo(
    val id: String,
    val email: String? = null,
    @SerialName("user_metadata") val userMetadata: SupabaseUserMetadata? = null
)

@Serializable
data class CloudPilgrimageState(
    @SerialName("user_id") val userId: String,
    val nickname: String = "莲之空旅人",
    val handle: String = "",
    @SerialName("avatar_url") val avatarUrl: String = "",
    @SerialName("checked_ids") val checkedIds: List<String> = emptyList(),
    @SerialName("favorite_ids") val favoriteIds: List<String> = emptyList(),
    @SerialName("landmark_stamps") val landmarkStamps: Map<String, String> = emptyMap(),
    @SerialName("checkin_dates") val checkinDates: Map<String, String> = emptyMap(),
    @SerialName("checkin_notes") val checkinNotes: Map<String, String> = emptyMap()
)

@Serializable
internal data class OtpRequest(
    val email: String,
    @SerialName("create_user") val createUser: Boolean = true
)

@Serializable
internal data class RefreshTokenRequest(
    @SerialName("refresh_token") val refreshToken: String
)

@Serializable
internal data class PkceTokenRequest(
    @SerialName("auth_code") val authCode: String,
    @SerialName("code_verifier") val codeVerifier: String
)

@Serializable
data class RefreshedSessionTokens(
    @SerialName("access_token") val accessToken: String,
    @SerialName("refresh_token") val refreshToken: String = ""
)

@Serializable
data class SpotGalleryItem(
    val url: String? = null,
    val focus: String? = null,
    val caption: String? = null
)

@Serializable
data class GlobalSpotMediaRow(
    @SerialName("spot_id") val spotId: String,
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("image_focus") val imageFocus: String? = null,
    val gallery: List<SpotGalleryItem>? = null
)

@Serializable
data class GlobalSpotCoordRow(
    @SerialName("spot_id") val spotId: String,
    val lat: Double,
    val lng: Double
)

@Serializable
data class AdminRoleRow(
    val role: String = "editor"
)

@Serializable
data class AdminMemberInfo(
    val email: String = "",
    val role: String = "editor",
    val note: String? = null,
    @SerialName("created_at") val createdAt: String = ""
)

@Serializable
internal data class AdminMemberInsert(
    val email: String,
    val role: String = "editor",
    val note: String = ""
)

@Serializable
internal data class CollabRequestReviewPatch(
    val status: String,
    @SerialName("reviewed_by") val reviewedBy: String
)

@Serializable
data class CollaboratorRequestInfo(
    val id: String = "",
    val email: String = "",
    val nickname: String = "",
    val reason: String = "",
    val status: String = "pending"
)

@Serializable
internal data class CollaboratorRequestInsert(
    @SerialName("user_id") val userId: String,
    val email: String,
    val nickname: String,
    val reason: String,
    val status: String = "pending"
)

@Serializable
data class SpotEditLogItem(
    val id: String = "",
    @SerialName("spot_id") val spotId: String = "",
    @SerialName("spot_name") val spotName: String = "",
    val action: String = "",
    val summary: String = "",
    @SerialName("actor_email") val actorEmail: String = "",
    @SerialName("actor_name") val actorName: String = "",
    @SerialName("created_at") val createdAt: String = ""
)

@Serializable
data class SpotFeedbackItem(
    val id: String = "",
    @SerialName("spot_id") val spotId: String = "",
    @SerialName("spot_name") val spotName: String = "",
    val category: String = "other",
    val detail: String = "",
    @SerialName("reporter_email") val reporterEmail: String = "",
    @SerialName("reporter_name") val reporterName: String = "",
    val status: String = "pending",
    @SerialName("created_at") val createdAt: String = ""
)

@Serializable
data class SpotFeedbackInsert(
    @SerialName("spot_id") val spotId: String,
    @SerialName("spot_name") val spotName: String,
    val category: String,
    val detail: String,
    @SerialName("reporter_id") val reporterId: String? = null,
    @SerialName("reporter_email") val reporterEmail: String = "",
    @SerialName("reporter_name") val reporterName: String = "",
    val status: String = "pending"
)

@Serializable
internal data class SpotFeedbackPatch(
    val status: String,
    @SerialName("reviewed_by") val reviewedBy: String
)

@Serializable
internal data class SpotMediaUpsertPayload(
    @SerialName("spot_id") val spotId: String,
    @SerialName("image_url") val imageUrl: String,
    @SerialName("image_focus") val imageFocus: String = "50% 25%",
    val gallery: List<SpotGalleryItem>,
    @SerialName("updated_by") val updatedBy: String
)

@Serializable
internal data class SpotEditLogInsertPayload(
    @SerialName("spot_id") val spotId: String,
    @SerialName("spot_name") val spotName: String,
    val action: String,
    val summary: String,
    @SerialName("actor_id") val actorId: String,
    @SerialName("actor_email") val actorEmail: String,
    @SerialName("actor_name") val actorName: String
)

@Serializable
data class CustomSpotRow(
    val id: String,
    @SerialName("name_zh") val nameZh: String = "",
    @SerialName("name_ja") val nameJa: String = "",
    @SerialName("source_tag") val sourceTag: String = "activity",
    @SerialName("place_type") val placeType: String = "spot",
    @SerialName("region_id") val regionId: String = "kanazawa",
    val lat: Double,
    val lng: Double,
    val description: String = "",
    val hours: String? = null,
    @SerialName("closed_days") val closedDays: List<String> = emptyList(),
    val image: String? = null,
    val status: String? = null
)

@Serializable
data class CustomSpotInsertPayload(
    val id: String,
    @SerialName("name_zh") val nameZh: String,
    @SerialName("name_ja") val nameJa: String,
    @SerialName("source_tag") val sourceTag: String = "activity",
    @SerialName("place_type") val placeType: String = "spot",
    @SerialName("region_id") val regionId: String = "kanazawa",
    val lat: Double,
    val lng: Double,
    val description: String = "",
    val hours: String? = null,
    @SerialName("closed_days") val closedDays: List<String> = emptyList(),
    val image: String? = null,
    @SerialName("created_by") val createdBy: String? = null
)

@Serializable
data class SpotMetaOverrideRow(
    @SerialName("spot_id") val spotId: String = "",
    @SerialName("name_zh") val nameZh: String? = null,
    @SerialName("name_ja") val nameJa: String? = null,
    @SerialName("source_tag") val sourceTag: String? = null,
    @SerialName("region_id") val regionId: String? = null,
    @SerialName("place_type") val placeType: String? = null,
    val description: String? = null,
    val hours: String? = null,
    @SerialName("closed_days") val closedDays: List<String>? = null,
    val status: String? = null
)

@Serializable
internal data class SpotMetaUpsertPayload(
    @SerialName("spot_id") val spotId: String,
    @SerialName("name_zh") val nameZh: String? = null,
    @SerialName("name_ja") val nameJa: String? = null,
    @SerialName("source_tag") val sourceTag: String? = null,
    @SerialName("region_id") val regionId: String? = null,
    @SerialName("place_type") val placeType: String? = null,
    val description: String? = null,
    val hours: String? = null,
    @SerialName("closed_days") val closedDays: List<String>? = null,
    val status: String? = null,
    @SerialName("updated_by") val updatedBy: String? = null
)

@Serializable
internal data class SpotCoordUpsertPayload(
    @SerialName("spot_id") val spotId: String,
    val lat: Double,
    val lng: Double,
    @SerialName("updated_by") val updatedBy: String? = null
)

@Serializable
data class GooglePlaceCandidate(
    val lat: Double = 0.0,
    val lng: Double = 0.0,
    val displayName: String = "",
    val formattedAddress: String = "",
    val hours: String = "",
    val closedDays: List<String> = emptyList()
)

@Serializable
internal data class GoogleCalibrateRequest(
    val query: String,
    val regionHint: String = "金沢",
    val maxResults: Int = 5
)

@Serializable
internal data class GoogleCalibrateResponse(
    val lat: Double? = null,
    val lng: Double? = null,
    val displayName: String = "",
    val formattedAddress: String = "",
    val hours: String = "",
    val closedDays: List<String> = emptyList(),
    val candidates: List<GooglePlaceCandidate> = emptyList(),
    val error: String? = null
)

@Serializable
data class ChangelogEntry(
    val version: String = "",
    val date: String = "",
    val items: List<String> = emptyList()
)

@Serializable
data class AppVersionInfo(
    val versionName: String = "1.0.0",
    val versionCode: Int = 1,
    val releaseNotes: String = "",
    val downloadUrl: String = "https://github.com/Chikachi00/kanazawa-hasunosora-pilgrimage/releases/latest",
    val releasePageUrl: String = "https://github.com/Chikachi00/kanazawa-hasunosora-pilgrimage/releases/latest",
    val changelog: List<ChangelogEntry> = emptyList()
)

val BUILTIN_CHANGELOG: List<ChangelogEntry> = listOf(
    ChangelogEntry(
        version = "v1.3.9",
        date = "2027-01-01",
        items = listOf(
            "补齐四语最后两处细节：足迹海报 3×3 分类进度格子名称与路线规划算法标签（Held-Karp / 2-Opt / 直达）现随四语自动切换"
        )
    ),
    ChangelogEntry(
        version = "v1.3.8",
        date = "2027-01-01",
        items = listOf(
            "双端全量补齐四语（简体中文 / 日本語 / English / 한국어）适配：覆盖「北陆交通」指南与去哪怎么坐弹窗、智能顺路路线规划、金泽 5 大地标纪念章墙与解锁弹窗、打卡日期/日记手账条及足迹海报画布"
        )
    ),
    ChangelogEntry(
        version = "v1.3.7",
        date = "2026-12-28",
        items = listOf(
            "修复双端「编辑点位资料」无法修改「场所类型」（车站/机场、景点、餐饮、路过/机位等 11 类）的问题，现内置点位与自定义点位均可随时编辑并云端全站同步"
        )
    ),
    ChangelogEntry(
        version = "v1.3.6",
        date = "2026-12-28",
        items = listOf(
            "恢复底栏主 Tab 切换为更舒缓自然的 220ms 淡入 / 160ms 淡出过渡（保留核心按钮按压微缩与轻触马达滴答）"
        )
    ),
    ChangelogEntry(
        version = "v1.3.5",
        date = "2026-12-28",
        items = listOf(
            "交互手感精修：新增零重组 GPU 按压微缩反馈（pressScale）并覆盖核心按钮、周游券胶囊与底部导航，补齐轻触级线性马达滴答触感（切换 Tab / 交通分段 / 筛选开关），形成三档触感梯度",
            "动效节奏优化：主 Tab 切换收紧至 150ms/110ms 非对称淡入淡出，覆盖图灯箱退场加速至 150ms；手机端 Web 同步去除禁用缩放、补齐 16px 输入框防 iOS 放大与控件防误选"
        )
    ),
    ChangelogEntry(
        version = "v1.3.4",
        date = "2026-12-28",
        items = listOf(
            "金泽 5 枚地标纪念章、打卡日期手账与巡礼日记全面接入 Supabase 云端同步，Android 与 Web 双端自动互通合并，换机或清理缓存不再丢失"
        )
    ),
    ChangelogEntry(
        version = "v1.3.3",
        date = "2026-12-27",
        items = listOf(
            "「北陆交通」页升级零重组 120Hz 展开收起引擎（SmoothCollapsibleBox）：彻底消除「全部交通 ↔ 周游券」展开与收起起止瞬间的掉帧顿挫，并让筛选切换丝滑满帧"
        )
    ),
    ChangelogEntry(
        version = "v1.3.2",
        date = "2026-12-27",
        items = listOf(
            "修复「全部交通」切换至周游券时规则卡从左上角撑开的异样动效，改为满宽利落纵向展开（170ms）",
            "开启/关闭「仅显示当前周游券可用线路」时，列表路线卡与空态提示新增平滑淡入淡出与位移动画"
        )
    ),
    ChangelogEntry(
        version = "v1.3.1",
        date = "2026-12-27",
        items = listOf(
            "「北陆交通」页动效打磨：城际铁路 / 金泽巴士 / 加贺・能登 切换新增方向感知滑动淡入转场",
            "顶部周游券胶囊切换、规则卡展开收起与路线卡高亮均升级为平滑过渡动画，离线「覆盖图」灯箱新增弹性缩放淡入/淡出过渡",
            "补齐 App 内置离线更新日志至最新全版本"
        )
    ),
    ChangelogEntry(
        version = "v1.3.0",
        date = "2026-12-27",
        items = listOf(
            "Android 新增独立「北陆交通」页面（底栏升级为 地图 · 交通 · 收藏 · 我的 4-Tab 悬浮胶囊），覆盖金泽、加贺、能登之间的北陆新干线、JR 七尾线、西日本 JR 巴士、城下町金泽周游巴士、北铁普通线、加贺 CANBUS 与能登巴士",
            "支持默认展示全部交通并按周游券一键筛选（JR 北陆 4 日券 ¥7,000 / 金泽巴士 1 日券 ¥800），自动高亮免费线路并展示规则与 IR 石川铁道/IC 卡避坑提示",
            "顶部新增「去哪怎么坐」金泽 6 大片区选车抽屉与离线高清「覆盖图」灯箱（支持双指放大、双击重置与长按保存至系统相册）"
        )
    ),
    ChangelogEntry(
        version = "v1.2.1",
        date = "2026-12-27",
        items = listOf(
            "Android 正式开启 R8 代码压缩与资源裁剪，Release APK 体积直降 31.3%（32.15 MB → 22.10 MB）",
            "完成双端超大核心文件模块化拆分，补齐 JUnit / Vitest 核心单测、数据一致性校验、ESLint 与 Supabase 基线架构入库"
        )
    ),
    ChangelogEntry(
        version = "v1.2.0",
        date = "2026-12-27",
        items = listOf(
            "打卡盖章仪式感与日期手账：点击「标记打卡」触发线性马达震动、对应成员代表色花瓣绽放与「打卡済」邮戳砸落，自动记录打卡日期",
            "金泽 5 大名场面 200m 地标彩蛋与护照纪念章墙：涵盖卯辰山见晴台、金泽站·鼓门、兼六园、东茶屋街、近江町市场，实地定位或打卡自动解锁",
            "地图探索抽屉新增「离我最近」排序与实时距离角标；「想去」收藏夹新增 Held-Karp / 2-Opt 顺路排程、定休避坑与一键导入 Google 地图多点导航"
        )
    ),
    ChangelogEntry(
        version = "v1.1.20",
        date = "2026-12-27",
        items = listOf(
            "升级金泽抵达车票彩蛋的线性马达触感为渐进振幅（80→255）与非线性递增刻度，支持双向滑动反复触发与两段式撕票盖章震感"
        )
    ),
    ChangelogEntry(
        version = "v1.1.19",
        date = "2026-12-27",
        items = listOf(
            "Android 新增「金泽抵达纪念车票」彩蛋弹窗：9 位莲之空 Q 版头像 + 北陆新干线车票风，支持 1:1 实时跟手撕票动画与金泽站 1.5km 双条件围栏触发"
        )
    ),
    ChangelogEntry(
        version = "v1.1.18",
        date = "2026-12-27",
        items = listOf(
            "Android 地图右侧新增按需 GPS 实时定位（原生 LocationManager，不依赖 Google 服务、不后台耗电），定位后自动提示最近巡礼圣地距离"
        )
    ),
    ChangelogEntry(
        version = "v1.1.16",
        date = "2026-12-26",
        items = listOf(
            "Android 新增云端点位本地离线缓存，彻底断网重开也能完整查看新增点位与编辑资料；启动 5 路云端拉取改为并发加载"
        )
    ),
    ChangelogEntry(
        version = "v1.1.14",
        date = "2026-12-26",
        items = listOf(
            "安全与稳定性加固：Android 升级 Google OAuth PKCE、Keystore AES-256-GCM 加密存储 Token、字节上限图片缓存防 OOM；修复 Google 地图直达店铺主页与自定义点位编辑 23502 问题"
        )
    ),
    ChangelogEntry(
        version = "v1.1.12",
        date = "2026-12-26",
        items = listOf(
            "双端「金泽定休速查」自动过滤已永久停业点位；已校准坐标点位导航优先直达精准经纬度",
            "Android 收藏页补齐四语标题切换，双端「附近最近巡礼点」卡片新增「已停业」角标"
        )
    ),
    ChangelogEntry(
        version = "v1.1.11",
        date = "2026-12-26",
        items = listOf(
            "Android 详情卡全面补齐「现已停业 / 整修 / 立牌变动 / 部分禁拍 / 需提前预约 / 所选星期定休」四语警示徽章与父级场馆面包屑一键跳转",
            "Web 与 Android 双端探索网格及收藏列表新增「已停业」醒目角标，无需点开即可一眼避坑"
        )
    ),
    ChangelogEntry(
        version = "v1.1.10",
        date = "2026-12-26",
        items = listOf(
            "手机端 Web 深度对齐 Android App：新增地点、账号资料与地区选择（含金泽 9 大子区域）全面升级为 App 同款贴底圆角抽屉，详情页操作条升级为触控友好的横向圆角胶囊并支持展开自动滚入视野",
            "Web 端对比拼图、图库管理、设置与账号弹窗统一加入防拖动误关保护；「我的」页彻底清理残留靛蓝杂色",
            "双端支持彻底清空内置点位营业时间，Android 详情卡改为实时响应式同步云端覆盖资料"
        )
    ),
    ChangelogEntry(
        version = "v1.1.9",
        date = "2026-12-25",
        items = listOf(
            "Android 端「新增巡礼地点」（单条 & 批量）新增所属地区选择条与「限定当前地区 / 全日本不限区」切换，不再默认写死金泽",
            "Web 端「编辑资料」新增直贴经纬度 / Google 地图链接纠偏，修复输入法选字回车误触发搜索及 Esc 误关详情卡",
            "双端修复改搜新地点时旧中文名残留，并完成批量导入面板的 Hasutabi A1/A2 视觉统一"
        )
    ),
    ChangelogEntry(
        version = "v1.1.8",
        date = "2026-12-25",
        items = listOf(
            "解锁全部 207+ 处内置巡礼点位云端编辑：开发者与协作者可随时修改任意点位的名称、分类、地区、营业状态、简介、营业时间与定休日",
            "升级双端 Google 地图重新检索纠偏：支持修改搜索关键词、切换「限定本区 / 全日本不限区」、展示最多 5 个候选地址与外链核对，并支持勾选同步日文名/营业时间/定休日",
            "Android 端新增手动粘贴经纬度/Google 地图链接纠偏、修复定休日大小写同步并支持自定义点位删除，双端编辑界面统一 Hasutabi A1/A2 视觉"
        )
    ),
    ChangelogEntry(
        version = "v1.1.7",
        date = "2026-12-22",
        items = listOf(
            "Android 端云端取景焦点（focus）读写与全站渲染彻底闭环：启动自动读取云端裁切焦点，详情顶图、探索抽屉、收藏与定休列表全自动按所设焦点展示，且互不覆盖",
            "同步更新中/英/日三语 README 至 207+ 处圣地与 v1.1 全套新特性"
        )
    ),
    ChangelogEntry(
        version = "v1.1.6",
        date = "2026-12-22",
        items = listOf(
            "全屏原图灯箱升级为原生 HorizontalPager：点击打开原图后可直接左右丝滑滑动翻看该地点的全部图集，并预加载相邻高清图"
        )
    ),
    ChangelogEntry(
        version = "v1.1.5",
        date = "2026-12-22",
        items = listOf(
            "全库巡礼点位扩充至 207 处：新增香林寺、金泽市町民文化馆、青少年综合研修中心前、石川综合体育中心（标内部禁拍）与世界最长长椅（能登增穗浦海岸）",
            "补齐手取鱼乐园高清图，并将玉泉院丸庭园、金泽 FORUS、小坂神社、尾山神社等 11 处点位封面升级为高清 WebP 原图（保留原有图集）"
        )
    ),
    ChangelogEntry(
        version = "v1.1.4",
        date = "2026-12-22",
        items = listOf(
            "Android 端新增「直接触屏滑动微调图片取景位置」：点位图库每张图均可拖动原图设定全站展示焦点，九宫格辅助线实时预览并双端同步",
            "彻底修复圣地对比拼图（Android & Web）缩放或拖动引用原图时出现大片留白的问题，改为加载完整无裁切原图撑满容器后再变换",
            "Web 端通过视觉与对比度实测体检：修复桌面端比例尺与按钮栈重叠、提升左侧点位卡片标题对比度至 WCAG AAA（9.5:1+）并清理 CSS 规范告警"
        )
    ),
    ChangelogEntry(
        version = "v1.1.3",
        date = "2026-12-21",
        items = listOf(
            "Android 与 Web 双端完成全量四语适配（简体中文 / 日本語 / English / 한국어），覆盖圣地对比拼图、5 款水印、离线底图、勘误反馈与管理后台",
            "手机端 Web 极限帧率优化：限制 WebGL 像素比、移除地图毛玻璃回读并启用列表原生虚拟化"
        )
    ),
    ChangelogEntry(
        version = "v1.1.2",
        date = "2026-12-21",
        items = listOf(
            "修复圣地对比拼图点击「满幅浮层」水印时因弹簧动画过冲负值导致闪退的问题",
            "手机端 Web 全面对齐 Android App 最新视觉（D2 全出血地点详情页、精简「我的」页、无红线「收藏」顶栏及独立纯净抽屉）"
        )
    ),
    ChangelogEntry(
        version = "v1.1.1",
        date = "2026-12-21",
        items = listOf(
            "圣地对比拼图升级纯触控双指捏合缩放与单指拖动对齐，双击画面或点击右上角重置一键回正，导出高清图 1:1 精准复现构图",
            "上下 / 左右 / 叠图三种布局切换升级为统一共享画布弹簧变形过渡，告别硬切",
            "新增 5 款巡礼专属水印模板：极简白框 / 35mm 胶片 / 和纸印章 / 满幅浮层 / 无水印，实时切换所见即所得",
            "手机端 Web 同步上线圣地对比拼图，并按 App 最新视觉全面重构图库管理、管理协作者与系统设置"
        )
    ),
    ChangelogEntry(
        version = "v1.1.0",
        date = "2026-12-21",
        items = listOf(
            "新增「金泽离线矢量底图」：系统设置内一键缓存约 20MB 铁路详图离线包，进山或地下弱网环境下秒开地图",
            "新增「圣地对比拼图」：点位详情页支持导入自己的相册照片或现场拍照，提供上下拼图 / 左右拼图 / 半透明叠图对比，带 Hasutabi 巡礼水印高清存相册",
            "新增「点位勘误 / 闭店反馈」：普通用户无需协作者权限即可一键反馈停业、营业时间或位置变动，管理员可在设置内审核采纳并一键跳转修改"
        )
    ),
    ChangelogEntry(
        version = "v1.0.13",
        date = "2026-12-21",
        items = listOf(
            "「收藏」页恢复大号醒目标题（24sp）与玫瑰红指示线，并与右侧「足迹海报」底边严格水平对齐",
            "每行地点卡片拉高至统一宽敞 90dp，同步放大缩略图（76×56）与店名字号（15sp）"
        )
    ),
    ChangelogEntry(
        version = "v1.0.12",
        date = "2026-12-21",
        items = listOf(
            "精修「收藏」页视觉对齐：底色统一为与「我的」页一致的 #F7F7F5，固定 74dp 统一行高，顶栏严格水平居中并去掉错位红线",
            "「收藏」页右侧改为与「金泽定休速查」一致的极简淡灰箭头 ›，点击整行直接飞向地图定位"
        )
    ),
    ChangelogEntry(
        version = "v1.0.11",
        date = "2026-12-21",
        items = listOf(
            "全新重构「收藏」页为 Hasutabi A1+ 统一视觉（方案 2 标题即 Tab + 暖白底 + 单张统一白卡缩略图，整行定位地图、右侧单一导航标直达谷歌地图）",
            "新增「Hasutabi 金泽巡礼足迹海报」彩蛋：纯本地高清渲染个人打卡统计、9 分类进度与足迹，一键保存到相册分享",
            "优化冷启动开发者/协作者身份校验：遇到 401 自动强刷 Token 重试，且按账号 ID 安全兜底并在退出/换号时彻底清空"
        )
    ),
    ChangelogEntry(
        version = "v1.0.10",
        date = "2026-12-21",
        items = listOf(
            "Android 端「新增巡礼地点」与「编辑新地点信息」弹窗新增周一~周日定休日可视化选择条",
            "搜索匹配 Google 地图后自动高亮识别出的定休日，并支持手动点选微调后云端同步"
        )
    ),
    ChangelogEntry(
        version = "v1.0.9",
        date = "2026-12-21",
        items = listOf(
            "从 Google 地图直接复制双行「中文名 + 日语名」粘贴到搜索框或名称框时，自动拆分为中文名称与日语原名，不再吞掉第二行",
            "新导入地点详情页的编辑弹窗支持同时修改中文名称、日语原名、简介与营业时间并云端同步"
        )
    ),
    ChangelogEntry(
        version = "v1.0.8",
        date = "2026-12-21",
        items = listOf(
            "应用正式更名为 Hasutabi（保留底层包名，老用户可无损覆盖更新）",
            "Android 端新增「+ 新增巡礼地点」：支持单条搜索自动匹配 Google 地图候选列表，以及多行清单一键批量匹配导入",
            "新导入的自定义地点支持在详情页随时编辑简介与营业时间，云端全端实时同步"
        )
    ),
    ChangelogEntry(
        version = "v1.0.7",
        date = "2026-12-21",
        items = listOf(
            "深度适配小米澎湃 OS 全面屏小白条：关闭系统强制导航栏对比度蒙层，全面屏手势条纯透明悬浮",
            "修复底部白雾渐隐遮罩未延伸至小白条下方导致卡片底部露出的问题，同时微调悬浮导航栏贴底间距"
        )
    ),
    ChangelogEntry(
        version = "v1.0.6",
        date = "2026-12-15",
        items = listOf(
            "全新重构「金泽定休速查」（方案 A1+）：7 日一屏日历条升级为 GPU 弹簧滑块，直接展示每日闭店数量",
            "切换星期新增方向感知滑动淡入转场，查看非今日时副标题旁提供「回到今日」快捷回归",
            "列表改为单张统一白卡 + 62×46 真实地点封面缩略图，拆分紧凑琥珀定休胶囊与单行营业时间，右侧精简为极简箭头",
            "修复地图点击空白处「附近最近巡礼点」弹出与关闭时，底部抽屉机械闪回的问题，改为双向弹簧平滑滑入/滑出"
        )
    ),
    ChangelogEntry(
        version = "v1.0.5",
        date = "2026-12-15",
        items = listOf(
            "首页底部抽屉彻底重构为 0 重组 GPU 物理弹簧引擎，彻底消除拖动卡顿",
            "新增三档物理磁吸（收起 / 半展 / 全展）、VelocityTracker 惯性轻甩与 iOS 橡皮筋越界阻尼",
            "「探索 / 想去」切换升级为连续滑动白胶囊，全展时新增地图微暗景深蒙层",
            "悬浮底部导航栏后方新增白雾渐隐遮罩，解决卡片从底栏下方穿出的视觉问题"
        )
    ),
    ChangelogEntry(
        version = "v1.0.4",
        date = "2026-12-15",
        items = listOf(
            "全新重构「地点详情卡片」为顶图全出血沉浸风，支持多图横向滑动与悬浮毛玻璃操作栏",
            "全新重构「全站图库管理」与「协作者管理」：真实封面缩略图、分类快筛与列表一键直传",
            "首页底部抽屉升级 GPU 弹簧平移，拉取与展开顺滑无卡顿",
            "全站修改日志新增左右滑动转场与等高流光骨架屏，消除弹窗高度突变",
            "重构「更新日志」为竖向时间轴卡片，系统设置同步按钮新增旋转同步中与成功反馈动效",
            "修复「我的」页头像右下角相机徽标被圆形裁切的问题"
        )
    ),
    ChangelogEntry(
        version = "v1.0.3",
        date = "2026-12-15",
        items = listOf(
            "全新重设计「系统设置」为极致紧凑单一主卡布局（方案 A2），新增 GitHub 开源仓库入口",
            "全面修复全站圆角胶囊、圆形悬浮按钮与卡片点击时出现矩形阴影水波纹的问题"
        )
    ),
    ChangelogEntry(
        version = "v1.0.2",
        date = "2026-12-15",
        items = listOf(
            "「我的」页顶部新增图库管理与协作者审批/管理快捷入口",
            "更新弹窗支持应用内实时进度条下载并自动唤起系统安装",
            "系统设置版本号旁新增「更新日志」查看全部历史版本改动"
        )
    ),
    ChangelogEntry(
        version = "v1.0.1",
        date = "2026-12-15",
        items = listOf(
            "Android 端支持点位详情页从相册加图、星标设封面与图库管理",
            "双端地图右边栏新增偏离正北自动浮现的动态指北针一键回正",
            "系统设置新增当前版本号显示与非强制在线检查更新"
        )
    ),
    ChangelogEntry(
        version = "v1.0.0",
        date = "2026-12-14",
        items = listOf(
            "覆盖金泽及日本全国 202 处莲之空巡礼点位与 9 角色分类",
            "支持 4 语言切换、全库多写法搜索、云端同步与定休速查",
            "支持高清无裁切全屏灯箱长按收藏与保存原图至系统相册"
        )
    )
)

