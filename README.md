# 金泽莲之空圣地巡礼地图 · Kanazawa Hasunosora Pilgrimage

[![Web Live](https://img.shields.io/badge/Web%20Live-Cloudflare%20Workers-F38020?logo=cloudflare&logoColor=white)](https://kanazawa-hasunosora-pilgrimage.linyiwei20040710.workers.dev/)
[![Android](https://img.shields.io/badge/Android-Kotlin%20%2B%20Compose-7F52FF?logo=kotlin&logoColor=white)](./apps/android)
[![Map Engine](https://img.shields.io/badge/Map-MapLibre%20GL-396CB2)](https://maplibre.org/)
[![Backend](https://img.shields.io/badge/Auth%20%26%20Sync-Supabase-3ECF8E?logo=supabase&logoColor=white)](https://supabase.com/)

面向《Love Live! 莲之空女学院学园偶像俱乐部》的跨端圣地巡礼地图，提供 **Web 在线版** 与 **Kotlin 原生 Android App** 双端，共用同一份结构化巡礼数据库与 Supabase 云端同步后端。默认视角锁定**金泽市**，覆盖日本全国 **202** 处莲之空巡礼点位。

- **在线体验（Web）**：https://kanazawa-hasunosora-pilgrimage.linyiwei20040710.workers.dev/
- **Android APK**：前往仓库 [Actions](https://github.com/Chikachi00/kanazawa-hasunosora-pilgrimage/actions) 页面下载最新自动构建的 Debug APK

---

## 核心功能

### 1. 清爽纯 2D 地图与多底图切换（免付费 API Key）
- 基于开源 **MapLibre GL JS（Web）** 与 **MapLibre Native Android（Android）** GPU 硬件加速渲染，隐藏 3D 立体建筑层并锁定纯平面 2D 视角。
- 内置 4 套免费底图一键切换：**铁路详图（OpenFreeMap Liberty，默认，清晰显示北陆新干线/北铁线路与金沢駅等车站）**、**极简粉彩底图（Carto）**、**日本国土地理院（GSI）**、**高清卫星图（Esri）**。
- **默认锁定金泽市**，支持一键平滑飞往金泽 9 大片区，以及石川其他（金泽周边 / 能登 / 小松 / 加贺）、福井市、松本市、东京都及周边、名古屋 / 大阪 / 神户 / 福冈。

### 2. 类 Anitabi 交互体验 + 巡礼实战增强
- **9 大出处圆形徽章筛选栏**：按 `活`（活动记录 & Fes×Live）、`准`（准备莲）、`卡`（卡面）、`画`（插画/漫画/封面）、`视`（PV/MV）、`W×M`、`声`（声优探店）、`联`（联动场地）、`他`（Live 场馆/自发圣地/杂志）分类着色，角标实时显示当前地图视野内的点位数。
- **视野联动 3×3 缩略图网格 + 地图锚定 16:9 大图气泡**：202 / 202 处点位全配图（含官方 YouTube 准备莲正片封面与实景地标图），点击大图支持**全屏无裁切原图灯箱**查看。
- **任意点测距与跳转**：点击地图任意空白处落点，自动计算并横向展示距离最近的 6 处巡礼点与直线距离（`m` / `km`），一键飞往最近点或唤起 Google Maps 导航。
- **金泽实地避坑辅助**：支持**按星期几筛选定休日提醒**、预约/禁拍/整修/停业警告标识、父子场馆聚合（金沢フォーラス、近江町市场、石川県立図書館、兼六园、东茶屋街等）、自由划选/一键复制日语原名、一键唤起 **Google Maps 导航**。

### 3. Google / 邮箱一键登录与双端云端同步（Supabase）
- 支持 **Google 账号一键登录** 与 **邮箱免密链接（Magic Link）一键登录**。
- 登录后自动引用 **Google 默认头像**，支持自定义**昵称**、**个人 ID（`@handle`）** 与头像链接。
- 打卡记录、想去清单、个人资料在 **Web 端与 Android 端** 之间自动双向合并与实时云端同步（基于 Supabase Postgres + RLS 行级权限保护）。

### 4. 管理员全站图库管理后台（Supabase Storage）
- 白名单管理员登录后自动解锁右上角 **`图库管理`** 入口与详情卡内上传区。
- 支持桌面**直接拖拽图片到详情卡或列表行松手上传**，以及 **`Ctrl+V` 直接粘贴剪贴板截图**。
- 内置**无损缩略图取景调节器**（上下/左右滑块 + 人像偏上/居中/偏下预设），调整后全站 Web 与 Android 端免发版即时生效，同时保留 100% 完整原图供灯箱查看。

### 5. Kotlin 原生 Android 客户端
- 采用 **Jetpack Compose + Material 3** 与悬浮胶囊三栏底部导航（`地图` / `收藏` / `我的`）。
- 收藏页内置专属**日野下花帆 Q 版等待插画**；「我的」页展示 **9 大出处分类打卡进度条**（点击直达地图筛选）、今日金泽定休日速查与 Google/邮箱云端同步。
- 支持 Android Deep Link（`hasunosora://auth-callback`）自动回跳登录与原生 Intent 唤起 Google Maps App。

---

## 技术栈

| 模块 | 技术选型 |
| :--- | :--- |
| **Web 前端** | React 19, TypeScript, Vite 6, Tailwind CSS 4, MapLibre GL JS, Lucide Icons |
| **Android 原生端** | Kotlin 2.0, Jetpack Compose, Material 3, MapLibre Native Android 11, DataStore, Kotlinx Serialization |
| **认证 / 数据库 / 图床** | Supabase Auth (Google OAuth + Magic Link), Postgres (RLS), Supabase Storage (`spot-images`) |
| **部署与 CI/CD** | Cloudflare Workers Static Assets (Web), GitHub Actions (Web Build Check & Android APK Build) |

---

## 仓库结构

```text
kanazawa-hasunosora-pilgrimage/
├── data/                        # 双端唯一数据源（改一处，Web & Android 构建自动同步）
│   ├── hasunosora.json          # 202 处莲之空结构化巡礼点位（含经纬度、营业时间、定休日、缩略图）
│   ├── categories.json          # 9 大出处分类配置
│   └── regions.json             # 金泽 9 大片区与其他城市跳转视角
├── scripts/                     # 数据维护与自动化脚本
│   ├── sync-assets.mjs          # 同步 data/*.json 至 Web 与 Android assets
│   ├── calibrate-coords.mjs     # 基于 Overpass / GSI / Nominatim 的坐标校准脚本
│   ├── fetch-sehasu-thumbs.mjs  # 拉取官方 YouTube 准备莲（せーはす）对应集数封面
│   ├── fetch-thumbnails.mjs     # 拉取日本维基百科精确地标实景图
│   ├── fetch-missing-thumbs.mjs # 补全其余点位 Wikimedia Commons / 官网封面图
│   └── sync-anitabi.mjs         # 支持本地 JSON 导入 Anitabi 官方截图与坐标
├── apps/
│   ├── web/                     # React + Vite + MapLibre GL JS 前端工程
│   └── android/                 # Kotlin + Jetpack Compose + MapLibre 原生安卓工程
├── .github/workflows/           # Web 构建检查 & Android Debug APK 自动构建
├── wrangler.jsonc               # Cloudflare Workers Static Assets 部署配置
└── package.json                 # Monorepo 快捷脚本
```

> 注：原始参考资料 PDF 存放于本地 `materials/` 目录，已配置在 `.gitignore` 中不会上传至 Git。

---

## 本地开发与构建

### 1. Web 端
```bash
# 安装依赖
npm --prefix apps/web install

# 同步共享数据并启动本地开发服务器 (http://localhost:5173)
npm run dev:web

# 生产构建（输出到 apps/web/dist）
npm run build:web

# 本地直接部署到 Cloudflare Workers
npm run deploy:cf
```

### 2. Kotlin 原生 Android 端
- 根目录 `data/*.json` 已通过 Gradle `syncSharedData` 任务挂载至 `preBuild`，编译时自动同步进 `apps/android/app/src/main/assets/data/`。
- 使用 Android Studio 打开 `apps/android/` 直接运行，或命令行构建 Debug APK（需 JDK 17/21 与 Android SDK 35）：
  ```bash
  cd apps/android
  ./gradlew assembleDebug
  ```
  产物位置：`apps/android/app/build/outputs/apk/debug/app-debug.apk`。

### 3. 数据维护脚本
```bash
npm run sync:assets              # 手动同步 data/*.json 到双端
node scripts/calibrate-coords.mjs # 校准点位 WGS-84 经纬度
node scripts/fetch-sehasu-thumbs.mjs # 刷新准备莲官方 YouTube 剧集封面
```

---

## 说明与致谢

- 本项目为非盈利性质的《Love Live! 莲之空女学院学园偶像俱乐部》粉丝圣地巡礼工具，地图底图数据来自 OpenStreetMap / OpenFreeMap / Carto / 国土地理院 / Esri。
- 巡礼时请遵守当地设施营业时间、预约规则与禁拍提示，文明巡礼。
