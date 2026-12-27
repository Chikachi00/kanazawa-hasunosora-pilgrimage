<div align="center">

# Hasutabi · 金泽莲之空圣地巡礼地图

**简体中文** | [English](./README.en.md) | [日本語](./README.ja.md)

[![Web Live](https://img.shields.io/badge/Web%20Live-Cloudflare%20Pages-F38020?logo=cloudflare&logoColor=white)](https://hasunosora.pages.dev/)
[![Android Release](https://img.shields.io/badge/Android%20APK-v1.3.3-3DDC84?logo=android&logoColor=white)](https://github.com/Chikachi00/kanazawa-hasunosora-pilgrimage/releases/latest)
[![Map Engine](https://img.shields.io/badge/Map-MapLibre%20GL-396CB2)](https://maplibre.org/)
[![Backend](https://img.shields.io/badge/Auth%20%26%20Sync-Supabase-3ECF8E?logo=supabase&logoColor=white)](https://supabase.com/)

面向《Love Live! 莲之空女学院学园偶像俱乐部》的跨端圣地巡礼应用，提供 **Web 在线版（桌面端 + 移动端 PWA）** 与 **Kotlin 原生 Android App（Hasutabi）** 双端，共用同一份结构化巡礼数据库与 Supabase 云端后端。默认视角锁定**金泽市**，覆盖日本全国 **207+** 处莲之空巡礼圣地。

[在线体验（Web）](https://hasunosora.pages.dev/) · [下载 Android 正式版 APK（Releases）](https://github.com/Chikachi00/kanazawa-hasunosora-pilgrimage/releases/latest)

</div>

---

## 核心功能

### 1. 纯 2D 多底图 + 精准坐标 + 动态指北针
- 基于开源 **MapLibre GL JS（Web）** 与 **MapLibre Native Android（Android）** GPU 硬件加速渲染，纯平面 2D 视角，清爽无 3D 建筑遮挡。
- 内置 4 套免费底图一键切换：**铁路详图（OpenFreeMap Liberty，默认，清晰显示北陆新干线 / 北铁线路与金沢駅）**、**极简粉彩底图（Carto）**、**日本国土地理院（GSI）**、**高清卫星图（Esri）**。
- **动态指北针**：旋转地图偏离正北时右边栏自动浮现红灰双色指北针，点击一键平滑回正。
- 默认锁定金泽市，支持一键飞往金泽 9 大片区，以及石川其他、福井、松本、东京、名古屋 / 大阪 / 神户 / 福冈。

### 2. 莲之空 3-3-3 成员色分类 + 全局多写法智能搜索 + 四语种本地化
- **9 大出处分类栏（3-3-3 小队编排）**：按 Cerise Bouquet（花帆·活动记录 / 梢·准备莲 / 吟子·卡面）、Mira-Cra Park!（瑠璃乃·插画 / 慈·PV / 姬芽·W×M）、DOLLCHESTRA（沙耶香·声优 / 缀理·联动 / 小铃·其他）排布高清 Q 版头像与官方成员代表色，实时统计视野内点位数。
- **全局多语种 / 多写法智能搜索**：支持全国 207+ 处点位全局检索与平滑飞往定位，完整兼容 **简体 / 繁体 / 日本新旧字体 / 平假名↔片假名互转 / 罗马音 / 金泽常用地标别名**。
- **全局 4 语言本地化**：支持跟随系统或设置内无刷新切换 **简体中文 / 日本語 / English / 한국어**，涵盖全部界面与全部 207 处圣地简介描述。

### 3. 原生级移动交互、定休速查与巡礼足迹海报
- **120Hz 原生级物理弹簧抽屉 & 手机端 Web 深度对齐 App**：Android 端采用 0 重组 GPU 弹簧引擎，手机端 Web 采用 Chrome 硬件合成线程（Compositor Thread）零主线程掉帧动画；手机端 Web 全面看齐 App 的 Hasutabi A1/A2 贴底抽屉规范（金泽 9 大子区域快捷抽屉、新增地点、账号资料与触控友好胶囊操作条）。
- **全出血沉浸地点详情卡片**：顶图 `16:10` 全出血展示、多图横向滑动、悬浮毛玻璃操作栏、一键复制日语原名、一键唤起 **Google Maps 导航**，以及点击地图空白处平滑测距最近 6 处圣地。
- **金泽定休速查（7 日一屏弹簧滑块日历）**：`一 ~ 日` 一屏排齐不截断，直接展示每日闭店数与今日红点，支持「回到今日」、统一白卡缩略图与一键地图高亮。
- **Hasutabi 金泽巡礼足迹海报**：在「收藏」页点击右上角 **「足迹海报」**，纯本地离线高清渲染个人打卡统计、9 大成员色分类进度与已打卡圣地足迹，一键保存到系统相册分享。
- **圣地实景对比拼图 & 5 款巡礼水印（Android & Web）**：点位详情页支持导入实拍或现场拍照，双图独立双指捏合缩放与单指拖动对齐（完整无裁切原图零留白），支持 **上下 / 左右 / 叠图** 弹簧变形切换与 **极简白框 / 35mm 胶片 / 和纸印章 / 满幅浮层 / 无水印** 5 套高清导出水印。
- **金泽离线矢量底图包 & 云端点位离线缓存（Android）**：系统设置内一键缓存约 20 MB 金泽核心区矢量底图，并自动将新增点位、坐标校准与云端图库持久化到本地，彻底断网也能完整浏览。
- **按需原生 GPS 定位、离我最近排序与「想去」顺路排程（Android）**：采用 GMS-free 原生 `LocationManager` 按需定位（零后台耗电、国产 ROM 通用），支持探索抽屉「离我最近」排序与实时距离角标；「想去」清单内置 Open-TSP 路线规划（`N ≤ 12` 精确最优 **Held-Karp DP**、`N > 12` **最近邻 + 2-Opt**），自动按地区隔离、联动星期定休避坑提醒，并支持一键导入 Google 地图多点步行导航。
- **巡礼仪式感彩蛋与护照纪念章墙（Android）**：
  - **金泽抵达纪念车票彩蛋**：首次抵达金泽站 1.5 km 内自动弹出（单账号 7 天冷却，开发者账号可在设置页手动预览），9 位莲之空 Q 版头像 + 北陆新干线车票风，支持 1:1 实时跟手向右撕票、原生 `VibrationEffect` 渐进马达震动与樱花金箔爆发。
  - **打卡戳印与 5 大地标纪念章**：打卡时触发成员代表色花瓣、「打卡済 · 日期」邮戳砸落与清脆震动；实地接近或打卡 **卯辰山见晴台、金泽站·鼓门、兼六园、东茶屋街、近江町市场**（200m–250m 围栏）自动解锁专属纪念章并收进「我的」护照印章墙。
- **「北陆交通」独立页面与离线覆盖图（Android 4-Tab：`地图 · 交通 · 收藏 · 我的`）**：
  - 覆盖 **金泽 / 加贺 / 能登** 城际铁路（北陆新干线、JR 七尾线）、金泽市内巴士（西日本 JR 巴士、城下町金泽周游巴士、北铁普通线 & Flat Bus）与加贺 CANBUS / 北铁能登巴士，默认展示全部交通并支持一键按 **JR 北陆 4 日券（¥7,000）** / **金泽巴士 1 日券（¥800）** 筛选，内置 IR 石川铁道过路与北铁 IC 卡避坑提示。
  - 顶部内置 **「去哪怎么坐」** 金泽 6 大片区选车抽屉（联动当前周游券推荐最优站台并一键直唤 Google Maps 公共交通实时班次与官方时刻表），以及 100% 离线可用的超分 **JR 周游券适用区域覆盖图**（双指缩放拖动 + 长按存相册），并采用 120Hz 零重组收展动效。
- **全屏可滑屏高清灯箱 & 触屏微调取景 & 点位勘误反馈**：全屏原图灯箱支持左右丝滑滑屏翻看图集；管理员可在 App 端直接手指拖动原图微调全站展示焦点；普通用户亦可免登录提交闭店/营业时间/坐标勘误反馈由管理员审核。
- **全面屏沉浸、R8 瘦身与在线更新**：深度适配小米澎湃 OS 及全品牌安卓全面屏透明小白条（Edge-to-Edge）；Android Release 开启 **R8 代码压缩与资源裁剪**（APK 体积压缩 31%+ 至约 **22.7 MB**），内置非强制检查更新、实时进度条下载覆盖安装与离线时间轴更新日志。

### 4. 全屏高清灯箱与云端账号同步（Supabase）
- 双端均支持多图画廊与**全屏无裁切高清原图灯箱**，移动端支持长按或点击右上角菜单一键**收藏**或**保存高清原图到系统相册**。
- 支持 **Google 账号一键登录（支持多账号选号切换）** 与 **邮箱免密链接（Magic Link）**；Android 端支持 `refresh_token` 自动无感续期与冷启动 401 自动强刷。
- 支持**本地相册裁剪导入头像**（`512×512` 上传至 Supabase Storage），打卡记录、想去清单、昵称与 `@handle` 双端实时双向同步。

### 5. Google 地图自动匹配加点、批量导入、协作者审批与审计日志
- **单条 & 批量新增巡礼地点 + Google 地图多候选匹配**：通过 Supabase Edge Function（`calibrate-place`）调用服务端 Google Places API，支持切换 **「限定当前地区 / 全日本不限区」** 并返回最多 5 个 Google 地图候选结果，自动填充 **精准经纬度、日语官方名、营业时间与定休日**；支持双行中日店名自动拆分、封面图拖拽/`Ctrl+V` 粘贴导入、Web 右侧实时可拖拽红标小地图与卫星图切换。
- **全量 207+ 内置与自定义点位云端编辑 & 重新纠偏**：基于 `spot_meta_overrides` 与 `custom_spots`，开发者 / 协作者在双端均可随时编辑**任意内置或新增点位**的名称、分类、地区、营业状态、简介、营业时间（支持清空）与定休日，并支持自由改词重搜 Google 5 候选或直贴经纬度 / Google 地图链接一站式纠偏。
- **图库管理与协作者共创闭环**：开发者 / 协作者可从相册多图上传、星标设封面、调整取景焦距与校准坐标；普通用户可在设置内申请成为协作者，主开发者在站内一键审批或移除；所有改动均写入 `spot_edit_logs` 全站与单点修改审计日志。

---

## 技术栈

| 模块 | 技术选型 |
| :--- | :--- |
| **Web 前端** | React 19, TypeScript, Vite 6, Tailwind CSS 4, GSAP 3 (`@gsap/react`), MapLibre GL JS, Lucide Icons |
| **Android 原生端** | Kotlin 2.0, Jetpack Compose, Material 3, MapLibre Native Android 11, DataStore, Kotlinx Serialization |
| **后端 / 认证 / 图床** | Supabase Auth (Google OAuth PKCE + Magic Link + Keystore AES-256-GCM 令牌加密), Postgres (RLS), Edge Functions (`calibrate-place`), Supabase Storage (`spot-images`, `avatars`) |
| **工程质量与分发** | Vitest + ESLint + Android JUnit + 共享数据一致性校验 (`validate-data.mjs`), Cloudflare Pages (`hasunosora.pages.dev`), GitHub Releases (JDK 21 R8 Signed APK + In-App Updater) |

---

## 仓库结构

```text
kanazawa-hasunosora-pilgrimage/
├── data/                             # 双端唯一数据源（Web & Android 构建自动同步）
│   ├── hasunosora.json               # 207 处莲之空结构化巡礼点位
│   ├── categories.json               # 9 大出处分类配置（3-3-3 小队排序与官方成员色）
│   └── regions.json                  # 金泽 9 大片区与其他城市视角
├── scripts/                          # 数据校验 (validate-data.mjs)、资产同步、批量坐标校准脚本
├── supabase/                         # Postgres 基线建表 DDL / RLS 快照与 Edge Function 源码
├── apps/
│   ├── web/                          # React + Vite + GSAP + MapLibre GL JS（含手机端 PWA）
│   └── android/                      # Kotlin + Jetpack Compose + MapLibre 原生安卓 App (Hasutabi)
└── package.json                      # Monorepo 快捷脚本
```

---

## 本地开发与构建

### 1. Web 端
```bash
npm --prefix apps/web install
npm run validate:data # 校验 207 处点位结构与 3 份共享 JSON 字节一致
npm --prefix apps/web run test
npm --prefix apps/web run lint
npm run dev:web       # 同步共享数据并启动开发服务器 (http://localhost:5173)
npm run build:web     # 生产构建（推送 main 后 Cloudflare Pages 自动部署）
```

### 2. Kotlin 原生 Android 端（Hasutabi）
```bash
# 需 JDK 21 与 Android SDK 35；编译时 Gradle syncSharedData 自动同步根目录 data/*.json
cd apps/android
./gradlew testDebugUnitTest
./gradlew assembleRelease
```

---

## 说明与致谢

- 本项目为非盈利性质的《Love Live! 莲之空女学院学园偶像俱乐部》粉丝圣地巡礼工具，地图底图数据来自 OpenStreetMap / OpenFreeMap / Carto / 国土地理院 / Esri。
- 实地巡礼时请遵守当地设施营业时间、预约规则与禁拍提示，文明巡礼。
