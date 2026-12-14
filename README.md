# 金泽莲之空圣地巡礼地图 · Kanazawa Hasunosora Pilgrimage

[![Web Live](https://img.shields.io/badge/Web%20Live-Cloudflare%20Pages-F38020?logo=cloudflare&logoColor=white)](https://hasunosora.pages.dev/)
[![Android Release](https://img.shields.io/badge/Android%20APK-v1.0.0-3DDC84?logo=android&logoColor=white)](https://github.com/Chikachi00/kanazawa-hasunosora-pilgrimage/releases/tag/v1.0.0)
[![Map Engine](https://img.shields.io/badge/Map-MapLibre%20GL-396CB2)](https://maplibre.org/)
[![Backend](https://img.shields.io/badge/Auth%20%26%20Sync-Supabase-3ECF8E?logo=supabase&logoColor=white)](https://supabase.com/)

面向《Love Live! 莲之空女学院学园偶像俱乐部》的跨端圣地巡礼地图，提供 **Web 在线版** 与 **Kotlin 原生 Android App** 双端，共用同一份结构化巡礼数据库与 Supabase 云端后端。默认视角锁定**金泽市**，覆盖日本全国 **202** 处莲之空巡礼点位（经 Google Places API 批量校准 + 站内坐标微调）。

- **在线体验（Web）**：https://hasunosora.pages.dev/
- **Android 正式版安装包（v1.0.0 签名 Release APK）**：前往 [Releases](https://github.com/Chikachi00/kanazawa-hasunosora-pilgrimage/releases/tag/v1.0.0) 下载安装

---

## 核心功能

### 1. 纯 2D 多底图 + 精准坐标校准（免前端付费 Key）
- 基于开源 **MapLibre GL JS（Web）** 与 **MapLibre Native Android（Android）** GPU 硬件加速渲染，纯平面 2D 视角，清爽无 3D 建筑遮挡。
- 内置 4 套免费底图一键切换：**铁路详图（OpenFreeMap Liberty，默认，清晰显示北陆新干线/北铁线路与金沢駅）**、**极简粉彩底图（Carto）**、**日本国土地理院（GSI）**、**高清卫星图（Esri）**。
- **默认锁定金泽市**，支持一键平滑飞往金泽 9 大片区，以及石川其他（金泽周边 / 能登 / 小松 / 加贺）、福井市、松本市、东京都及周边、名古屋 / 大阪 / 神户 / 福冈。
- 202 处点位已通过 Google Places API 批量校准，并支持管理员/协作者在地图上点选或粘贴坐标/Google Maps 链接进行实时微调（云端即时生效）。

### 2. 莲之空 3-3-3 成员色主题 + 类 Anitabi 交互体验
- **9 大出处分类栏（3-3-3 小队编排）**：按 Cerise Bouquet（花帆·活动记录 / 梢·准备莲 / 吟子·卡面）、Mira-Cra Park!（瑠璃乃·插画 / 慈·PV / 姬芽·W×M）、DOLLCHESTRA（沙耶香·声优 / 缀理·联动 / 小铃·其他）排布高清 Q 版头像与官方成员代表色，实时显示当前视野内点位数。
- **Web 端 Apple Liquid Glass + GSAP 动效编排**：悬浮功能层采用 Liquid Glass 毛玻璃材质（支持 `prefers-reduced-transparency` 回退），详情卡片保持纯白高对比内容层；筛选网格与弹窗采用 `GSAP` + `useGSAP` 全 GPU 交错动效并自动适配系统「减弱动态效果」。
- **全局多语种 / 多写法智能搜索（全库全局跳转）**：打破视野限制，一键检索全国 202+ 处点位并平滑飞往定位；完整支持 **简体 / 繁体 / 日本新旧字体 / 平假名↔片假名互转 / 罗马音 / 金泽常用地标别名** 与模糊容错匹配。
- **全局 4 语言深度本地化**：支持跟随系统自动检测，并可在设置内无刷新切换 **简体中文 / 日本語 / English / 한국어**——不仅覆盖全部 UI 界面与导航菜单，**全部 202 处圣地的点位简介描述**也已完成四语种翻译适配。
- **视野联动 3×3 缩略图网格 + 地图浮层缩略图 + 直达分享链接**：支持 `?spot=<id>` 点位直达分享链接、任意空白处点击测距最近 6 处圣地、自由划选/一键复制日语原名、一键唤起 **Google Maps 导航**。

### 3. 全屏高清灯箱与圣地对比原图保存
- Web 与 Android 双端均支持多图画廊浏览与**全屏无裁切高清原图灯箱**（Android 端采用独立缩略图/高清原图双级缓存，真全屏 Edge-to-Edge 纯黑看图）。
- Android 端支持**长按图片或点击右上角 `···`** 上滑呼出纯白操作菜单，可一键 **收藏** 或 **保存高清原图到系统相册（`Pictures/Hasunosora`）**，方便实地拍摄圣地对比图。

### 4. 云端账号同步 + 本地图片导入头像（Supabase）
- 支持 **Google 账号一键登录（支持多账号切换选号）** 与 **邮箱免密链接（Magic Link）一键登录**；退出或切换账号自动隔离本地缓存；Android 端支持 `refresh_token` 过期自动无感续期，彻底避免登录态失效报错。
- **本地图片导入头像**：Web 端支持点击或拖入本地图片，Android 端支持调用系统相册直接选择图片，自动居中裁剪为 `512×512` 高清正方形并上传至 Supabase Storage `avatars` 桶，双端实时互通（也支持一键恢复 Google 默认头像）。
- 打卡记录、想去清单、昵称与个人 ID（`@handle`）在 Web 与 Android 端双向实时同步。

### 5. 手动新增点位、Google API 自动校准、协作者审批与审计日志
- **开发者 / 协作者分级权限（RBAC）**：主开发者（Owner）与协作者（Editor）拥有专属渐变徽章与头像流光环；支持单点位**多图拖入/粘贴上传、设为封面、删除单图、无损取景构图微调、坐标微调**。
- **手动新增巡礼点位 + 服务端 Google Places 自动校准**：拥有开发/协作者权限的用户可直接在站内新增巡礼点（写入 `custom_spots` 并实时同步至 Web 与 Android 双端）；坐标校准与新增留空时通过 Supabase Edge Function（`calibrate-place`）自动调用服务端 Google Places API 完成精准落点，密钥全程保存在云端不暴露给前端。
- **用户申请协作者闭环**：任意已登录普通用户均可在账号/设置页提交 **「申请成为图库协作者」**；主开发者在 Web 端「协作者管理」中可看到待审核提醒并一键 **通过授权 / 拒绝**。
- **全站修改审计日志**：每一次图片上传/删除/封面调整、新增点位与坐标校准都会自动写入 `spot_edit_logs`（记录修改人、点位、操作内容与时间）。双端既可在**每个点位详情页的二级菜单**查看该地点的修改人记录，也可在**设置 → 全站修改日志**浏览全站最新改动并一键跳转定位。

### 6. 双端原生级移动体验（Kotlin Android + 手机端 Web / iOS PWA）
- **手机端 Web 专属移动壳（`< 640px` + iOS PWA 全屏支持）**：在手机浏览器打开时自动切换为类 Kotlin 原生布局——内置 **「地图 / 收藏 / 我的」悬浮三段滑块底栏**、顶部整合式「城市切换 + 搜索」胶囊、可拖拽/点击展开的底部点位抽屉、右侧悬浮「底图 / 金泽定休速查 / 定位」按钮、独立收藏与个人进度页，以及黑底全屏灯箱长按收藏/保存原图；iPhone Safari 点击「添加到主屏幕」即可获得近似原生 iOS App 的全屏体验。
- **Kotlin 原生 Android 客户端**：采用 **Jetpack Compose + Material 3**，底部导航栏采用 **StageLog 风格连续滑动胶囊**（`spring` + `graphicsLayer` GPU 零掉帧滑行）与 1:1 自由跟手拖拽底栏；极简「我的」页 + 右上角齿轮整合「系统设置」；支持 **金泽定休速查独立列表**，按周一至周日查看不营业圣地并一键 **「定位 >」** 飞往地图。

---

## 技术栈

| 模块 | 技术选型 |
| :--- | :--- |
| **Web 前端** | React 19, TypeScript, Vite 6, Tailwind CSS 4, GSAP 3 (`@gsap/react`), MapLibre GL JS, Lucide Icons |
| **Android 原生端** | Kotlin 2.0, Jetpack Compose, Material 3, MapLibre Native Android 11, DataStore, Kotlinx Serialization |
| **后端 / 认证 / 图床** | Supabase Auth (Google OAuth + Magic Link + Refresh Token), Postgres (RLS), Edge Functions (`calibrate-place`), Supabase Storage (`spot-images`, `avatars`) |
| **部署与 CI/CD** | Cloudflare Pages (`hasunosora.pages.dev`), GitHub Actions (Android APK Build), GitHub Releases (V2+V3 Signed APK) |

---

## 仓库结构

```text
kanazawa-hasunosora-pilgrimage/
├── data/                             # 双端唯一数据源（改一处，Web & Android 构建自动同步）
│   ├── hasunosora.json               # 202 处莲之空结构化巡礼点位（经纬度、营业时间、定休日、缩略图）
│   ├── categories.json               # 9 大出处分类配置（3-3-3 小队排序与官方成员色）
│   └── regions.json                  # 金泽 9 大片区与其他城市跳转视角
├── scripts/                          # 数据维护与自动化脚本
│   ├── sync-assets.mjs               # 同步 data/*.json 至 Web 与 Android assets
│   ├── calibrate-google-places.mjs   # 基于 Google Places API 的高精度坐标批量校准脚本
│   ├── calibrate-coords.mjs          # 基于 Overpass / GSI / Nominatim 的坐标校准脚本
│   ├── fetch-sehasu-thumbs.mjs       # 拉取官方 YouTube 准备莲（せーはす）对应集数封面
│   └── fetch-thumbnails.mjs          # 拉取地标实景缩略图
├── apps/
│   ├── web/                          # React + Vite + GSAP + MapLibre GL JS 前端工程
│   └── android/                      # Kotlin + Jetpack Compose + MapLibre 原生安卓工程
├── .github/workflows/                # GitHub Actions 自动构建工作流
└── package.json                      # Monorepo 快捷脚本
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

# 生产构建（输出到 apps/web/dist，推送 main 后 Cloudflare Pages 自动部署）
npm run build:web
```

### 2. Kotlin 原生 Android 端
- 根目录 `data/*.json` 已通过 Gradle `syncSharedData` 任务挂载至 `preBuild`，编译时自动同步进 `apps/android/app/src/main/assets/data/`。
- 使用 Android Studio 打开 `apps/android/` 直接运行，或命令行构建 Release APK（需 JDK 21 与 Android SDK 35）：
  ```bash
  cd apps/android
  ./gradlew assembleRelease
  ```
- 正式分发包使用 `zipalign -p 4` 与 `apksigner`（V2+V3 签名，精简 `arm64-v8a` / `armeabi-v7a` ABI）打包发布至 GitHub Releases。

---

## 说明与致谢

- 本项目为非盈利性质的《Love Live! 莲之空女学院学园偶像俱乐部》粉丝圣地巡礼工具，地图底图数据来自 OpenStreetMap / OpenFreeMap / Carto / 国土地理院 / Esri。
- 巡礼时请遵守当地设施营业时间、预约规则与禁拍提示，文明巡礼。
