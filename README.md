# 金泽莲之空圣地巡礼地图 (Kanazawa Hasunosora Pilgrimage)

> 在线体验（Cloudflare Workers）：https://kanazawa-hasunosora-pilgrimage.linyiwei20040710.workers.dev/

面向《Love Live! 莲之空女学院学园偶像俱乐部》的圣地巡礼地图，提供 **Web 在线版（React + MapLibre GL JS）** 与 **Kotlin 原生 Android App（Jetpack Compose + MapLibre Native Android）** 双端，默认锁定**金泽市**，支持一键跳转日本全国其他巡礼城市。

## 核心特性

- **类 Anitabi 清爽地图体验**：基于开源 **MapLibre** 矢量渲染，内置 **粉彩街道（默认）/ 日本国土地理院（GSI）/ 高清卫星图** 三套免 Key 底图一键切换。
- **9 大出处圆形徽章筛选栏**：按 `活`、`准`、`卡`、`画`、`视`、`W×M`、`声`、`联`、`他` 分类着色，角标实时显示当前地图视野内的点位数。
- **视野联动 3 列卡片网格**：拖动/缩放地图实时刷新当前可见点位，点击平滑飞往目标。
- **默认锁定金泽 + 城市快捷跳转**：覆盖金泽市 9 大片区，以及石川其他（金泽周边/能登/小松/加贺）、福井市、松本市、东京都及周边、名古屋/大阪/神户/福冈，共 **202** 处结构化巡礼点。
- **巡礼实战功能**：日语原名一键复制、营业时间与**按星期几定休日提醒**、父子场馆聚合（如金沢フォーラス、近江町市场、石川県立図書館、兼六园、东茶屋街）、本地打卡进度持久化、**一键唤起 Google Maps 导航**。

## 仓库结构

```text
kanazawa-hasunosora-pilgrimage/
├── data/                    # 双端共享数据（hasunosora.json / categories.json / regions.json）
├── scripts/                 # 数据同步与坐标/Anitabi 辅助脚本
├── apps/
│   ├── web/                 # React 19 + TypeScript + Vite + Tailwind + MapLibre GL JS
│   └── android/             # Kotlin + Jetpack Compose + Material 3 + MapLibre Native Android
└── .github/workflows/       # GitHub Pages 自动部署 & Android Debug APK 自动构建
```

## 本地运行

### 1. Web 端
```bash
npm --prefix apps/web install
npm run sync:assets
npm run dev:web
```
生产构建：
```bash
npm run build:web
```

### Cloudflare Workers 在线部署（推荐）
1. 登录 [Cloudflare Dashboard](https://dash.cloudflare.com/) → **Workers & Pages** → **Create** → **Import a repository**，选择 `Chikachi00/kanazawa-hasunosora-pilgrimage`。
2. 构建命令填：`npm --prefix apps/web ci && npm run build:web`（仓库根目录的 `wrangler.jsonc` 会自动指定 `./apps/web/dist` 为静态资源目录）。
3. 之后每次推送到 `main` 分支都会自动部署上线；也可在本地执行 `npm run deploy:cf` 直接发布。

### 2. Kotlin 原生 Android 端
1. 先同步最新数据到 Android `assets/`：
   ```bash
   npm run sync:assets
   ```
2. 使用 Android Studio 打开 `apps/android/`，直接运行到真机/模拟器，或构建 APK：
   ```bash
   cd apps/android
   gradle assembleDebug
   ```
