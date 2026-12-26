package com.chikachi.hasunosora.pilgrimage.data

import android.net.Uri
import android.util.Base64
import com.chikachi.hasunosora.pilgrimage.model.Spot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest
import java.security.SecureRandom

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
    @SerialName("favorite_ids") val favoriteIds: List<String> = emptyList()
)

@Serializable
private data class OtpRequest(
    val email: String,
    @SerialName("create_user") val createUser: Boolean = true
)

@Serializable
private data class RefreshTokenRequest(
    @SerialName("refresh_token") val refreshToken: String
)

@Serializable
private data class PkceTokenRequest(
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
private data class AdminMemberInsert(
    val email: String,
    val role: String = "editor",
    val note: String = ""
)

@Serializable
private data class CollabRequestReviewPatch(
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
private data class CollaboratorRequestInsert(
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
private data class SpotFeedbackPatch(
    val status: String,
    @SerialName("reviewed_by") val reviewedBy: String
)

@Serializable
private data class SpotMediaUpsertPayload(
    @SerialName("spot_id") val spotId: String,
    @SerialName("image_url") val imageUrl: String,
    @SerialName("image_focus") val imageFocus: String = "50% 25%",
    val gallery: List<SpotGalleryItem>,
    @SerialName("updated_by") val updatedBy: String
)

@Serializable
private data class SpotEditLogInsertPayload(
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
    @SerialName("place_type") val placeType: String = "landmark",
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
    @SerialName("place_type") val placeType: String = "landmark",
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
private data class CustomSpotMetaPatch(
    @SerialName("name_zh") val nameZh: String? = null,
    @SerialName("name_ja") val nameJa: String? = null,
    @SerialName("source_tag") val sourceTag: String? = null,
    @SerialName("region_id") val regionId: String? = null,
    val lat: Double? = null,
    val lng: Double? = null,
    val description: String,
    val hours: String? = null,
    @SerialName("closed_days") val closedDays: List<String>? = null,
    val status: String? = null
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
private data class SpotMetaUpsertPayload(
    @SerialName("spot_id") val spotId: String,
    @SerialName("name_zh") val nameZh: String? = null,
    @SerialName("name_ja") val nameJa: String? = null,
    @SerialName("source_tag") val sourceTag: String? = null,
    @SerialName("region_id") val regionId: String? = null,
    val description: String? = null,
    val hours: String? = null,
    @SerialName("closed_days") val closedDays: List<String>? = null,
    val status: String? = null,
    @SerialName("updated_by") val updatedBy: String? = null
)

@Serializable
private data class SpotCoordUpsertPayload(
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
private data class GoogleCalibrateRequest(
    val query: String,
    val regionHint: String = "金沢",
    val maxResults: Int = 5
)

@Serializable
private data class GoogleCalibrateResponse(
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

class SupabaseSyncClient {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        coerceInputValues = true
    }

    fun generatePkcePair(): Pair<String, String> {
        val randomBytes = ByteArray(32)
        SecureRandom().nextBytes(randomBytes)
        val verifier = Base64.encodeToString(
            randomBytes,
            Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING
        )
        val digest = MessageDigest.getInstance("SHA-256").digest(verifier.toByteArray(Charsets.US_ASCII))
        val challenge = Base64.encodeToString(
            digest,
            Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING
        )
        return verifier to challenge
    }

    fun googleLoginUrl(codeChallenge: String? = null): String {
        val redirect = URLEncoder.encode(SupabaseConfig.REDIRECT_URI, "UTF-8")
        val base = "${SupabaseConfig.URL}/auth/v1/authorize?provider=google&redirect_to=$redirect&prompt=select_account"
        return if (!codeChallenge.isNullOrBlank()) {
            "$base&code_challenge=${URLEncoder.encode(codeChallenge, "UTF-8")}&code_challenge_method=s256"
        } else {
            base
        }
    }

    suspend fun exchangePkceCode(authCode: String, codeVerifier: String): Result<RefreshedSessionTokens> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = "${SupabaseConfig.URL}/auth/v1/token?grant_type=pkce"
                val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    doOutput = true
                    setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                    setRequestProperty("Content-Type", "application/json")
                    connectTimeout = 10000
                    readTimeout = 10000
                }
                try {
                    val body = json.encodeToString(PkceTokenRequest(authCode = authCode, codeVerifier = codeVerifier))
                    conn.outputStream.use { it.write(body.toByteArray()) }
                    val code = conn.responseCode
                    val text = (if (code in 200..299) conn.inputStream else conn.errorStream)
                        ?.bufferedReader()?.use { it.readText() }.orEmpty()
                    if (code !in 200..299) {
                        error("PKCE 登录校验失败 ($code): ${text.take(160)}")
                    }
                    json.decodeFromString<RefreshedSessionTokens>(text)
                } finally {
                    conn.disconnect()
                }
            }
        }

    fun extractAuthTokens(uri: Uri?): Pair<String, String>? {
        if (uri == null || uri.scheme != "hasunosora") return null
        val fragment = uri.fragment ?: return null
        val params = fragment.split("&")
            .mapNotNull { part ->
                val idx = part.indexOf('=')
                if (idx > 0) part.substring(0, idx) to Uri.decode(part.substring(idx + 1)) else null
            }
            .toMap()
        val access = params["access_token"]?.takeIf { it.isNotBlank() } ?: return null
        val refresh = params["refresh_token"] ?: ""
        return access to refresh
    }

    fun isTokenExpiredOrExpiringSoon(jwt: String, leewaySeconds: Long = 120L): Boolean {
        return runCatching {
            val parts = jwt.split(".")
            if (parts.size < 2) return true
            val payloadBytes = Base64.decode(parts[1], Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
            val payloadJson = json.parseToJsonElement(String(payloadBytes, Charsets.UTF_8)).jsonObject
            val exp = payloadJson["exp"]?.jsonPrimitive?.longOrNull ?: return true
            val nowSec = System.currentTimeMillis() / 1000L
            nowSec + leewaySeconds >= exp
        }.getOrDefault(true)
    }

    suspend fun refreshSession(refreshToken: String): Result<RefreshedSessionTokens> =
        withContext(Dispatchers.IO) {
            runCatching {
                if (refreshToken.isBlank()) error("缺少刷新凭证")
                val url = "${SupabaseConfig.URL}/auth/v1/token?grant_type=refresh_token"
                val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    doOutput = true
                    setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                    setRequestProperty("Content-Type", "application/json")
                    connectTimeout = 8000
                    readTimeout = 8000
                }
                try {
                    val body = json.encodeToString(RefreshTokenRequest(refreshToken = refreshToken))
                    conn.outputStream.use { it.write(body.toByteArray()) }
                    val code = conn.responseCode
                    if (code !in 200..299) {
                        error("刷新登录凭证失败 ($code)")
                    }
                    val text = conn.inputStream.bufferedReader().use { it.readText() }
                    json.decodeFromString<RefreshedSessionTokens>(text)
                } finally {
                    conn.disconnect()
                }
            }
        }

    suspend fun sendEmailMagicLink(email: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val redirect = URLEncoder.encode(SupabaseConfig.REDIRECT_URI, "UTF-8")
            val conn = (URL("${SupabaseConfig.URL}/auth/v1/otp?redirect_to=$redirect").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                setRequestProperty("Content-Type", "application/json")
                connectTimeout = 8000
                readTimeout = 8000
            }
            val body = json.encodeToString(OtpRequest(email = email.trim()))
            conn.outputStream.use { it.write(body.toByteArray()) }
            val code = conn.responseCode
            if (code !in 200..299) {
                val err = conn.errorStream?.bufferedReader()?.readText() ?: "HTTP $code"
                error("发送失败: $err")
            }
        }
    }

    suspend fun fetchUser(accessToken: String): Result<SupabaseUserInfo> = withContext(Dispatchers.IO) {
        runCatching {
            val conn = (URL("${SupabaseConfig.URL}/auth/v1/user").openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                setRequestProperty("Authorization", "Bearer $accessToken")
                connectTimeout = 8000
                readTimeout = 8000
            }
            if (conn.responseCode !in 200..299) error("登录态校验失败 (${conn.responseCode})")
            val text = conn.inputStream.bufferedReader().readText()
            json.decodeFromString<SupabaseUserInfo>(text)
        }
    }

    suspend fun pullCloudState(accessToken: String, userId: String): Result<CloudPilgrimageState?> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = "${SupabaseConfig.URL}/rest/v1/pilgrimage_user_state?user_id=eq.$userId&select=user_id,nickname,handle,avatar_url,checked_ids,favorite_ids"
                val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                    setRequestProperty("Authorization", "Bearer $accessToken")
                    connectTimeout = 8000
                    readTimeout = 8000
                }
                if (conn.responseCode !in 200..299) error("拉取云端数据失败 (${conn.responseCode})")
                val text = conn.inputStream.bufferedReader().readText()
                json.decodeFromString<List<CloudPilgrimageState>>(text).firstOrNull()
            }
        }

    suspend fun fetchGlobalSpotMedia(): Result<Map<String, List<String>>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = "${SupabaseConfig.URL}/rest/v1/spot_media_overrides?select=spot_id,image_url,image_focus,gallery"
                val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                    connectTimeout = 8000
                    readTimeout = 8000
                }
                if (conn.responseCode !in 200..299) return@runCatching emptyMap()
                val text = conn.inputStream.bufferedReader().readText()
                val rows = json.decodeFromString<List<GlobalSpotMediaRow>>(text)
                val focusMap = mutableMapOf<String, String>()
                val mediaMap = rows.mapNotNull { row ->
                    val galleryItems = row.gallery ?: emptyList()
                    galleryItems.forEach { gi ->
                        val u = gi.url?.takeIf { it.isNotBlank() }
                        val f = gi.focus?.takeIf { it.isNotBlank() }
                        if (u != null && f != null) focusMap[u] = f
                    }
                    val coverUrl = row.imageUrl?.takeIf { it.isNotBlank() }
                    val coverFocus = row.imageFocus?.takeIf { it.isNotBlank() }
                    if (coverUrl != null && coverFocus != null && !focusMap.containsKey(coverUrl)) {
                        focusMap[coverUrl] = coverFocus
                    }
                    val urls = galleryItems
                        .mapNotNull { it.url?.takeIf { u -> u.isNotBlank() } }
                        .ifEmpty { listOfNotNull(coverUrl) }
                    if (urls.isNotEmpty()) row.spotId to urls else null
                }.toMap()
                if (focusMap.isNotEmpty()) {
                    withContext(Dispatchers.Main) {
                        com.chikachi.hasunosora.pilgrimage.ui.SpotFocusStore.merge(focusMap)
                    }
                }
                mediaMap
            }
        }

    suspend fun fetchGlobalSpotCoords(): Result<Map<String, Pair<Double, Double>>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = "${SupabaseConfig.URL}/rest/v1/spot_coord_overrides?select=spot_id,lat,lng"
                val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                    connectTimeout = 8000
                    readTimeout = 8000
                }
                if (conn.responseCode !in 200..299) return@runCatching emptyMap()
                val text = conn.inputStream.bufferedReader().readText()
                json.decodeFromString<List<GlobalSpotCoordRow>>(text).associate { it.spotId to (it.lat to it.lng) }
            }
        }

    suspend fun fetchAdminRole(accessToken: String, email: String): Result<String?> =
        withContext(Dispatchers.IO) {
            runCatching {
                if (email.isBlank()) return@runCatching null
                val encoded = URLEncoder.encode(email.trim(), "UTF-8")
                val url = "${SupabaseConfig.URL}/rest/v1/app_admins?email=ilike.$encoded&select=role"
                val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                    setRequestProperty("Authorization", "Bearer $accessToken")
                    connectTimeout = 8000
                    readTimeout = 8000
                }
                val code = conn.responseCode
                if (code == 401) error("HTTP 401")
                if (code !in 200..299) error("HTTP $code")
                val text = conn.inputStream.bufferedReader().readText()
                json.decodeFromString<List<AdminRoleRow>>(text).firstOrNull()?.role
            }
        }

    suspend fun pushCloudState(accessToken: String, state: CloudPilgrimageState): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = "${SupabaseConfig.URL}/rest/v1/pilgrimage_user_state"
                val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    doOutput = true
                    setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                    setRequestProperty("Authorization", "Bearer $accessToken")
                    setRequestProperty("Content-Type", "application/json")
                    setRequestProperty("Prefer", "resolution=merge-duplicates")
                    connectTimeout = 8000
                    readTimeout = 8000
                }
                val body = json.encodeToString(state)
                conn.outputStream.use { it.write(body.toByteArray()) }
                if (conn.responseCode !in 200..299) error("推送云端数据失败 (${conn.responseCode})")
            }
        }

    suspend fun uploadUserAvatar(
        accessToken: String,
        userId: String,
        jpegBytes: ByteArray
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val fileName = "avatar-${System.currentTimeMillis()}.jpg"
            val objectPath = "$userId/$fileName"
            val uploadUrl = "${SupabaseConfig.URL}/storage/v1/object/avatars/$objectPath"
            val conn = (URL(uploadUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                setRequestProperty("Authorization", "Bearer $accessToken")
                setRequestProperty("Content-Type", "image/jpeg")
                setRequestProperty("x-upsert", "true")
                connectTimeout = 12000
                readTimeout = 15000
            }
            conn.outputStream.use { it.write(jpegBytes) }
            val code = conn.responseCode
            if (code !in 200..299) {
                val err = conn.errorStream?.bufferedReader()?.readText()?.take(160) ?: "HTTP $code"
                error("上传头像失败 ($code): $err")
            }
            "${SupabaseConfig.URL}/storage/v1/object/public/avatars/$objectPath"
        }
    }

    suspend fun uploadSpotImage(
        accessToken: String,
        spotId: String,
        jpegBytes: ByteArray
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val safeSpot = spotId.replace(Regex("[^a-zA-Z0-9_-]"), "_")
            val fileName = "${System.currentTimeMillis()}-${(1000..9999).random()}.jpg"
            val objectPath = "$safeSpot/$fileName"
            val uploadUrl = "${SupabaseConfig.URL}/storage/v1/object/spot-images/$objectPath"
            val conn = (URL(uploadUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                setRequestProperty("Authorization", "Bearer $accessToken")
                setRequestProperty("Content-Type", "image/jpeg")
                setRequestProperty("x-upsert", "true")
                connectTimeout = 15000
                readTimeout = 20000
            }
            conn.outputStream.use { it.write(jpegBytes) }
            val code = conn.responseCode
            if (code !in 200..299) {
                val err = conn.errorStream?.bufferedReader()?.readText()?.take(180) ?: "HTTP $code"
                error("上传点位图片失败 ($code): $err")
            }
            "${SupabaseConfig.URL}/storage/v1/object/public/spot-images/$objectPath"
        }
    }

    suspend fun saveGlobalSpotGallery(
        accessToken: String,
        spotId: String,
        urls: List<String>,
        userId: String,
        focusByUrl: Map<String, String> = emptyMap(),
        captionByUrl: Map<String, String?> = emptyMap()
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val clean = urls.map { it.trim() }.filter { it.isNotBlank() }.distinct()
            if (clean.isEmpty()) error("至少需要保留 1 张图片")
            val url = "${SupabaseConfig.URL}/rest/v1/spot_media_overrides?on_conflict=spot_id"
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                setRequestProperty("Authorization", "Bearer $accessToken")
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Prefer", "resolution=merge-duplicates")
                connectTimeout = 10000
                readTimeout = 12000
            }
            try {
                val coverFocus = focusByUrl[clean.first()]?.takeIf { it.isNotBlank() } ?: "50% 25%"
                val payload = SpotMediaUpsertPayload(
                    spotId = spotId,
                    imageUrl = clean.first(),
                    imageFocus = coverFocus,
                    gallery = clean.map { u ->
                        SpotGalleryItem(
                            url = u,
                            focus = focusByUrl[u]?.takeIf { it.isNotBlank() } ?: "50% 25%",
                            caption = captionByUrl[u]?.takeIf { it.isNotBlank() }
                        )
                    },
                    updatedBy = userId
                )
                val body = json.encodeToString(payload)
                conn.outputStream.use { it.write(body.toByteArray()) }
                val code = conn.responseCode
                if (code !in 200..299) {
                    val err = conn.errorStream?.bufferedReader()?.use { it.readText() }?.take(180) ?: "HTTP $code"
                    error("保存点位图库失败 ($code): $err")
                }
            } finally {
                conn.disconnect()
            }
        }
    }

    suspend fun insertSpotEditLog(
        accessToken: String,
        spotId: String,
        spotName: String,
        action: String,
        summary: String,
        actorId: String,
        actorEmail: String,
        actorName: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val url = "${SupabaseConfig.URL}/rest/v1/spot_edit_logs"
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                setRequestProperty("Authorization", "Bearer $accessToken")
                setRequestProperty("Content-Type", "application/json")
                connectTimeout = 8000
                readTimeout = 8000
            }
            val body = json.encodeToString(
                SpotEditLogInsertPayload(
                    spotId = spotId,
                    spotName = spotName,
                    action = action,
                    summary = summary,
                    actorId = actorId,
                    actorEmail = actorEmail,
                    actorName = actorName
                )
            )
            conn.outputStream.use { it.write(body.toByteArray()) }
            val code = conn.responseCode
            if (code !in 200..299) {
                val err = conn.errorStream?.bufferedReader()?.readText()?.take(140) ?: "HTTP $code"
                error("写入审计日志失败 ($code): $err")
            }
        }
    }

    suspend fun fetchMyCollaboratorRequest(
        accessToken: String,
        email: String
    ): Result<CollaboratorRequestInfo?> = withContext(Dispatchers.IO) {
        runCatching {
            if (email.isBlank()) return@runCatching null
            val encoded = URLEncoder.encode(email.trim(), "UTF-8")
            val url = "${SupabaseConfig.URL}/rest/v1/collaborator_requests?email=ilike.$encoded&select=id,email,nickname,reason,status"
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                setRequestProperty("Authorization", "Bearer $accessToken")
                connectTimeout = 8000
                readTimeout = 8000
            }
            if (conn.responseCode !in 200..299) return@runCatching null
            val text = conn.inputStream.bufferedReader().readText()
            json.decodeFromString<List<CollaboratorRequestInfo>>(text).firstOrNull()
        }
    }

    suspend fun submitCollaboratorRequest(
        accessToken: String,
        userId: String,
        email: String,
        nickname: String,
        reason: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanEmail = email.trim().lowercase()
            val url = "${SupabaseConfig.URL}/rest/v1/collaborator_requests?on_conflict=email"
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                setRequestProperty("Authorization", "Bearer $accessToken")
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Prefer", "resolution=merge-duplicates")
                connectTimeout = 8000
                readTimeout = 8000
            }
            val body = json.encodeToString(
                CollaboratorRequestInsert(
                    userId = userId,
                    email = cleanEmail,
                    nickname = nickname.trim().ifBlank { "莲之空旅人" },
                    reason = reason.trim().ifBlank { "申请协助维护金泽莲之空巡礼图库" },
                    status = "pending"
                )
            )
            conn.outputStream.use { it.write(body.toByteArray()) }
            val code = conn.responseCode
            if (code !in 200..299) {
                val err = conn.errorStream?.bufferedReader()?.readText()?.take(160) ?: "HTTP $code"
                error("提交申请失败 ($code): $err")
            }
        }
    }

    suspend fun listAdminMembers(accessToken: String): Result<List<AdminMemberInfo>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = "${SupabaseConfig.URL}/rest/v1/app_admins?select=email,role,note,created_at&order=role.desc,created_at.asc"
                val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                    setRequestProperty("Authorization", "Bearer $accessToken")
                    connectTimeout = 8000
                    readTimeout = 8000
                }
                if (conn.responseCode !in 200..299) error("拉取成员列表失败 (${conn.responseCode})")
                val text = conn.inputStream.bufferedReader().readText()
                json.decodeFromString<List<AdminMemberInfo>>(text)
            }
        }

    suspend fun addAdminCollaborator(
        accessToken: String,
        email: String,
        note: String = ""
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val clean = email.trim().lowercase()
            if (!clean.contains("@")) error("请输入有效的邮箱地址")
            val url = "${SupabaseConfig.URL}/rest/v1/app_admins"
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                setRequestProperty("Authorization", "Bearer $accessToken")
                setRequestProperty("Content-Type", "application/json")
                connectTimeout = 8000
                readTimeout = 8000
            }
            val body = json.encodeToString(AdminMemberInsert(email = clean, role = "editor", note = note.trim()))
            conn.outputStream.use { it.write(body.toByteArray()) }
            val code = conn.responseCode
            if (code !in 200..299) {
                val err = conn.errorStream?.bufferedReader()?.readText()?.take(160) ?: "HTTP $code"
                if (code == 409) error("该邮箱已在协作者名单中")
                error("添加协作者失败 ($code): $err")
            }
        }
    }

    suspend fun removeAdminCollaborator(
        accessToken: String,
        email: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val encoded = URLEncoder.encode(email.trim(), "UTF-8")
            val url = "${SupabaseConfig.URL}/rest/v1/app_admins?email=eq.$encoded&role=eq.editor"
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "DELETE"
                setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                setRequestProperty("Authorization", "Bearer $accessToken")
                connectTimeout = 8000
                readTimeout = 8000
            }
            val code = conn.responseCode
            if (code !in 200..299) error("移除协作者失败 ($code)")
        }
    }

    suspend fun listCollaboratorRequests(accessToken: String): Result<List<CollaboratorRequestInfo>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = "${SupabaseConfig.URL}/rest/v1/collaborator_requests?select=id,email,nickname,reason,status&order=created_at.desc"
                val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                    setRequestProperty("Authorization", "Bearer $accessToken")
                    connectTimeout = 8000
                    readTimeout = 8000
                }
                if (conn.responseCode !in 200..299) error("拉取申请列表失败 (${conn.responseCode})")
                val text = conn.inputStream.bufferedReader().readText()
                json.decodeFromString<List<CollaboratorRequestInfo>>(text)
            }
        }

    suspend fun reviewCollaboratorRequest(
        accessToken: String,
        requestId: String,
        status: String,
        reviewerEmail: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val encoded = URLEncoder.encode(requestId, "UTF-8")
            val url = "${SupabaseConfig.URL}/rest/v1/collaborator_requests?id=eq.$encoded"
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "PATCH"
                doOutput = true
                setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                setRequestProperty("Authorization", "Bearer $accessToken")
                setRequestProperty("Content-Type", "application/json")
                connectTimeout = 8000
                readTimeout = 8000
            }
            val body = json.encodeToString(CollabRequestReviewPatch(status = status, reviewedBy = reviewerEmail))
            conn.outputStream.use { it.write(body.toByteArray()) }
            val code = conn.responseCode
            if (code !in 200..299) error("更新申请状态失败 ($code)")
        }
    }

    suspend fun fetchSpotEditLogs(spotId: String, limit: Int = 30): Result<List<SpotEditLogItem>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val encoded = URLEncoder.encode(spotId, "UTF-8")
                val url = "${SupabaseConfig.URL}/rest/v1/spot_edit_logs?spot_id=eq.$encoded&select=id,spot_id,spot_name,action,summary,actor_email,actor_name,created_at&order=created_at.desc&limit=$limit"
                val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                    connectTimeout = 8000
                    readTimeout = 8000
                }
                if (conn.responseCode !in 200..299) return@runCatching emptyList()
                val text = conn.inputStream.bufferedReader().readText()
                json.decodeFromString<List<SpotEditLogItem>>(text)
            }
        }

    suspend fun fetchRecentSpotEditLogs(limit: Int = 50): Result<List<SpotEditLogItem>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = "${SupabaseConfig.URL}/rest/v1/spot_edit_logs?select=id,spot_id,spot_name,action,summary,actor_email,actor_name,created_at&order=created_at.desc&limit=$limit"
                val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                    connectTimeout = 8000
                    readTimeout = 8000
                }
                if (conn.responseCode !in 200..299) return@runCatching emptyList()
                val text = conn.inputStream.bufferedReader().readText()
                json.decodeFromString<List<SpotEditLogItem>>(text)
            }
        }

    suspend fun fetchCustomSpots(): Result<List<Spot>> = withContext(Dispatchers.IO) {
        runCatching {
            val url = "${SupabaseConfig.URL}/rest/v1/custom_spots?select=id,name_zh,name_ja,source_tag,place_type,region_id,lat,lng,description,hours,closed_days,image,status&order=created_at.desc"
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                connectTimeout = 8000
                readTimeout = 8000
            }
            if (conn.responseCode !in 200..299) return@runCatching emptyList()
            val text = conn.inputStream.bufferedReader().readText()
            json.decodeFromString<List<CustomSpotRow>>(text).map { r ->
                Spot(
                    id = r.id,
                    nameJa = r.nameJa,
                    nameZh = r.nameZh,
                    sourceTag = r.sourceTag,
                    placeType = r.placeType,
                    regionId = r.regionId,
                    lat = r.lat,
                    lng = r.lng,
                    description = r.description,
                    hours = r.hours,
                    closedDays = r.closedDays,
                    image = r.image,
                    status = r.status ?: "open"
                )
            }
        }
    }

    suspend fun searchGooglePlaces(
        accessToken: String,
        query: String,
        regionHint: String = "金沢",
        maxResults: Int = 5
    ): Result<List<GooglePlaceCandidate>> = withContext(Dispatchers.IO) {
        runCatching {
            val url = "${SupabaseConfig.URL}/functions/v1/calibrate-place"
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                setRequestProperty("Authorization", "Bearer $accessToken")
                setRequestProperty("Content-Type", "application/json")
                connectTimeout = 12000
                readTimeout = 12000
            }
            val body = json.encodeToString(
                GoogleCalibrateRequest(
                    query = query.trim(),
                    regionHint = regionHint,
                    maxResults = maxResults
                )
            )
            conn.outputStream.use { it.write(body.toByteArray()) }
            val code = conn.responseCode
            val rawText = (if (code in 200..299) conn.inputStream else conn.errorStream)
                ?.bufferedReader()?.readText().orEmpty()
            if (code !in 200..299) {
                val parsedErr = runCatching { json.decodeFromString<GoogleCalibrateResponse>(rawText).error }.getOrNull()
                error(parsedErr ?: "Google 校准失败 ($code)")
            }
            val parsed = json.decodeFromString<GoogleCalibrateResponse>(rawText)
            if (!parsed.error.isNullOrBlank()) error(parsed.error)
            if (parsed.candidates.isNotEmpty()) {
                parsed.candidates
            } else if (parsed.lat != null && parsed.lng != null) {
                listOf(
                    GooglePlaceCandidate(
                        lat = parsed.lat,
                        lng = parsed.lng,
                        displayName = parsed.displayName,
                        formattedAddress = parsed.formattedAddress,
                        hours = parsed.hours,
                        closedDays = parsed.closedDays
                    )
                )
            } else {
                emptyList()
            }
        }
    }

    suspend fun createCustomSpot(
        accessToken: String,
        payload: CustomSpotInsertPayload
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val url = "${SupabaseConfig.URL}/rest/v1/custom_spots"
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                setRequestProperty("Authorization", "Bearer $accessToken")
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Prefer", "return=minimal")
                connectTimeout = 10000
                readTimeout = 10000
            }
            val body = json.encodeToString(payload)
            conn.outputStream.use { it.write(body.toByteArray()) }
            val code = conn.responseCode
            if (code !in 200..299) {
                val err = conn.errorStream?.bufferedReader()?.readText()?.take(140) ?: "HTTP $code"
                error("保存新地点失败 ($code): $err")
            }
        }
    }

    suspend fun updateCustomSpotMeta(
        accessToken: String,
        spotId: String,
        nameZh: String?,
        nameJa: String?,
        sourceTag: String? = null,
        regionId: String? = null,
        lat: Double? = null,
        lng: Double? = null,
        description: String,
        hours: String?,
        closedDays: List<String>? = null,
        status: String? = null
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val encoded = URLEncoder.encode(spotId, "UTF-8")
            val url = "${SupabaseConfig.URL}/rest/v1/custom_spots?id=eq.$encoded"
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "PATCH"
                doOutput = true
                setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                setRequestProperty("Authorization", "Bearer $accessToken")
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Prefer", "return=minimal")
                connectTimeout = 10000
                readTimeout = 10000
            }
            try {
                val cleanZh = nameZh?.replace(Regex("\\s*[\\r\\n]+\\s*"), " ")?.trim()?.takeIf { it.isNotBlank() }
                val cleanJa = nameJa?.replace(Regex("\\s*[\\r\\n]+\\s*"), " ")?.trim()?.takeIf { it.isNotBlank() }
                val patchObj = buildJsonObject {
                    if (cleanZh != null) put("name_zh", JsonPrimitive(cleanZh))
                    if (cleanJa != null) put("name_ja", JsonPrimitive(cleanJa))
                    sourceTag?.takeIf { it.isNotBlank() }?.let { put("source_tag", JsonPrimitive(it)) }
                    regionId?.takeIf { it.isNotBlank() }?.let { put("region_id", JsonPrimitive(it)) }
                    if (lat != null && lng != null) {
                        put("lat", JsonPrimitive(lat))
                        put("lng", JsonPrimitive(lng))
                    }
                    put("description", JsonPrimitive(description.trim()))
                    put("hours", JsonPrimitive(hours?.trim() ?: ""))
                    if (closedDays != null) {
                        put("closed_days", JsonArray(closedDays.map { JsonPrimitive(it) }))
                    }
                    status?.takeIf { it.isNotBlank() }?.let { put("status", JsonPrimitive(it)) }
                }
                val body = patchObj.toString()
                conn.outputStream.use { it.write(body.toByteArray()) }
                val code = conn.responseCode
                if (code !in 200..299) {
                    val err = conn.errorStream?.bufferedReader()?.use { it.readText() }?.take(140) ?: "HTTP $code"
                    error("更新点位资料失败 ($code): $err")
                }
            } finally {
                conn.disconnect()
            }
        }
    }

    suspend fun deleteCustomSpot(
        accessToken: String,
        spotId: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val encoded = URLEncoder.encode(spotId, "UTF-8")
            val url = "${SupabaseConfig.URL}/rest/v1/custom_spots?id=eq.$encoded"
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "DELETE"
                setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                setRequestProperty("Authorization", "Bearer $accessToken")
                setRequestProperty("Prefer", "return=minimal")
                connectTimeout = 10000
                readTimeout = 10000
            }
            val code = conn.responseCode
            if (code !in 200..299) {
                val err = conn.errorStream?.bufferedReader()?.readText()?.take(140) ?: "HTTP $code"
                error("删除点位失败 ($code): $err")
            }
        }
    }

    suspend fun fetchGlobalSpotMeta(): Result<Map<String, SpotMetaOverrideRow>> = withContext(Dispatchers.IO) {
        runCatching {
            val url = "${SupabaseConfig.URL}/rest/v1/spot_meta_overrides?select=spot_id,name_zh,name_ja,source_tag,region_id,place_type,description,hours,closed_days,status"
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                connectTimeout = 8000
                readTimeout = 8000
            }
            if (conn.responseCode !in 200..299) return@runCatching emptyMap()
            val body = conn.inputStream.bufferedReader().readText()
            val rows = json.decodeFromString<List<SpotMetaOverrideRow>>(body)
            rows.filter { it.spotId.isNotBlank() }.associateBy { it.spotId }
        }
    }

    suspend fun saveGlobalSpotMeta(
        accessToken: String,
        spotId: String,
        nameZh: String?,
        nameJa: String?,
        sourceTag: String?,
        regionId: String?,
        description: String,
        hours: String?,
        closedDays: List<String>?,
        status: String?,
        userId: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val url = "${SupabaseConfig.URL}/rest/v1/spot_meta_overrides"
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                setRequestProperty("Authorization", "Bearer $accessToken")
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Prefer", "resolution=merge-duplicates,return=minimal")
                connectTimeout = 10000
                readTimeout = 10000
            }
            val cleanZh = nameZh?.replace(Regex("\\s*[\\r\\n]+\\s*"), " ")?.trim()?.takeIf { it.isNotBlank() }
            val cleanJa = nameJa?.replace(Regex("\\s*[\\r\\n]+\\s*"), " ")?.trim()?.takeIf { it.isNotBlank() }
            val body = json.encodeToString(
                SpotMetaUpsertPayload(
                    spotId = spotId,
                    nameZh = cleanZh,
                    nameJa = cleanJa,
                    sourceTag = sourceTag?.takeIf { it.isNotBlank() },
                    regionId = regionId?.takeIf { it.isNotBlank() },
                    description = description.trim(),
                    hours = hours?.trim() ?: "",
                    closedDays = closedDays,
                    status = status?.takeIf { it.isNotBlank() },
                    updatedBy = userId
                )
            )
            conn.outputStream.use { it.write(body.toByteArray()) }
            val code = conn.responseCode
            if (code !in 200..299) {
                val err = conn.errorStream?.bufferedReader()?.readText()?.take(160) ?: "HTTP $code"
                if (err.contains("spot_meta_overrides")) {
                    error("请先在 Supabase SQL Editor 执行一次建表脚本（spot_meta_overrides）")
                }
                error("保存点位资料失败 ($code): $err")
            }
        }
    }

    suspend fun saveGlobalSpotCoord(
        accessToken: String,
        spotId: String,
        lat: Double,
        lng: Double,
        userId: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val url = "${SupabaseConfig.URL}/rest/v1/spot_coord_overrides"
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                setRequestProperty("Authorization", "Bearer $accessToken")
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Prefer", "resolution=merge-duplicates,return=minimal")
                connectTimeout = 10000
                readTimeout = 10000
            }
            val body = json.encodeToString(
                SpotCoordUpsertPayload(
                    spotId = spotId,
                    lat = lat,
                    lng = lng,
                    updatedBy = userId
                )
            )
            conn.outputStream.use { it.write(body.toByteArray()) }
            val code = conn.responseCode
            if (code !in 200..299) {
                val err = conn.errorStream?.bufferedReader()?.readText()?.take(140) ?: "HTTP $code"
                error("保存点位坐标失败 ($code): $err")
            }
        }
    }

    suspend fun submitSpotFeedback(
        accessToken: String?,
        payload: SpotFeedbackInsert
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val url = "${SupabaseConfig.URL}/rest/v1/spot_feedback_reports"
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                if (!accessToken.isNullOrBlank()) {
                    setRequestProperty("Authorization", "Bearer $accessToken")
                }
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Prefer", "return=minimal")
                connectTimeout = 10000
                readTimeout = 10000
            }
            val body = json.encodeToString(payload)
            conn.outputStream.use { it.write(body.toByteArray()) }
            val code = conn.responseCode
            if (code !in 200..299) {
                val err = conn.errorStream?.bufferedReader()?.readText()?.take(140) ?: "HTTP $code"
                error("提交勘误失败 ($code): $err")
            }
        }
    }

    suspend fun fetchSpotFeedbackReports(accessToken: String): Result<List<SpotFeedbackItem>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = "${SupabaseConfig.URL}/rest/v1/spot_feedback_reports?select=id,spot_id,spot_name,category,detail,reporter_email,reporter_name,status,created_at&order=created_at.desc&limit=80"
                val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                    setRequestProperty("Authorization", "Bearer $accessToken")
                    connectTimeout = 8000
                    readTimeout = 8000
                }
                val code = conn.responseCode
                if (code == 401) error("HTTP 401")
                if (code !in 200..299) error("拉取反馈失败 ($code)")
                val text = conn.inputStream.bufferedReader().readText()
                json.decodeFromString<List<SpotFeedbackItem>>(text)
            }
        }

    suspend fun updateSpotFeedbackStatus(
        accessToken: String,
        reportId: String,
        status: String,
        reviewerEmail: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val encoded = URLEncoder.encode(reportId, "UTF-8")
            val url = "${SupabaseConfig.URL}/rest/v1/spot_feedback_reports?id=eq.$encoded"
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "PATCH"
                doOutput = true
                setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                setRequestProperty("Authorization", "Bearer $accessToken")
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Prefer", "return=minimal")
                connectTimeout = 8000
                readTimeout = 8000
            }
            val body = json.encodeToString(SpotFeedbackPatch(status = status, reviewedBy = reviewerEmail))
            conn.outputStream.use { it.write(body.toByteArray()) }
            val code = conn.responseCode
            if (code == 401) error("HTTP 401")
            if (code !in 200..299) error("更新反馈状态失败 ($code)")
        }
    }

    suspend fun checkLatestAppVersion(): Result<AppVersionInfo> = withContext(Dispatchers.IO) {
        runCatching {
            // Primary: Cloudflare Pages static version.json (fast, zero rate limit)
            val primary = runCatching {
                val url = "https://hasunosora.pages.dev/version.json?t=${System.currentTimeMillis()}"
                val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    setRequestProperty("Cache-Control", "no-cache")
                    connectTimeout = 6000
                    readTimeout = 6000
                }
                if (conn.responseCode !in 200..299) error("HTTP ${conn.responseCode}")
                val text = conn.inputStream.bufferedReader().readText()
                json.decodeFromString<AppVersionInfo>(text)
            }
            if (primary.isSuccess) return@runCatching primary.getOrThrow()

            // Fallback: GitHub Releases latest API
            val ghUrl = "https://api.github.com/repos/Chikachi00/kanazawa-hasunosora-pilgrimage/releases/latest"
            val conn = (URL(ghUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                setRequestProperty("Accept", "application/vnd.github+json")
                connectTimeout = 7000
                readTimeout = 7000
            }
            if (conn.responseCode !in 200..299) error("检查更新失败 (HTTP ${conn.responseCode})")
            val obj = json.parseToJsonElement(conn.inputStream.bufferedReader().readText()).jsonObject
            val tag = obj["tag_name"]?.jsonPrimitive?.content?.removePrefix("v") ?: "1.0.0"
            val body = obj["body"]?.jsonPrimitive?.content ?: ""
            val htmlUrl = obj["html_url"]?.jsonPrimitive?.content
                ?: "https://github.com/Chikachi00/kanazawa-hasunosora-pilgrimage/releases/latest"
            val apkAssetUrl = obj["assets"]?.jsonArray
                ?.firstOrNull { it.jsonObject["name"]?.jsonPrimitive?.content?.endsWith(".apk") == true }
                ?.jsonObject?.get("browser_download_url")?.jsonPrimitive?.content
                ?: htmlUrl
            AppVersionInfo(
                versionName = tag,
                versionCode = 0,
                releaseNotes = body.take(180),
                downloadUrl = apkAssetUrl,
                releasePageUrl = htmlUrl,
                changelog = BUILTIN_CHANGELOG
            )
        }
    }
}
