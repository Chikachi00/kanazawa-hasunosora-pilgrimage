<div align="center">

# Hasutabi · Kanazawa Hasunosora Pilgrimage Map

[简体中文](./README.md) | **English** | [日本語](./README.ja.md)

[![Web Live](https://img.shields.io/badge/Web%20Live-Cloudflare%20Pages-F38020?logo=cloudflare&logoColor=white)](https://hasunosora.pages.dev/)
[![Android Release](https://img.shields.io/badge/Android%20APK-v1.3.3-3DDC84?logo=android&logoColor=white)](https://github.com/Chikachi00/kanazawa-hasunosora-pilgrimage/releases/latest)
[![Map Engine](https://img.shields.io/badge/Map-MapLibre%20GL-396CB2)](https://maplibre.org/)
[![Backend](https://img.shields.io/badge/Auth%20%26%20Sync-Supabase-3ECF8E?logo=supabase&logoColor=white)](https://supabase.com/)

A cross-platform anime pilgrimage map for *Love Live! Hasunosora Girls' High School Idol Club*, featuring a **Web App (Desktop + Mobile PWA)** and a **native Kotlin Android App (Hasutabi)** sharing a single structured dataset and Supabase backend. Focused on **Kanazawa**, covering **207+** curated pilgrimage spots across Japan.

[Open Web App](https://hasunosora.pages.dev/) · [Download Android APK (Releases)](https://github.com/Chikachi00/kanazawa-hasunosora-pilgrimage/releases/latest)

</div>

---

## Key Features

### 1. Crisp 2D Multi-Basemap Engine & Auto-Appearing Compass
- Hardware-accelerated 2D rendering via **MapLibre GL JS (Web)** and **MapLibre Native Android** — clean flat views with no 3D building clutter.
- 4 free switchable basemaps with no client-side API key required: **Rail Detail (OpenFreeMap Liberty, default)**, **Minimal Pastel (Carto)**, **GSI Japan**, and **Satellite (Esri)**.
- **Dynamic Compass**: Automatically appears on the right toolbar whenever the map rotates off true north; tap to smoothly snap back.
- Quick region jumps across 9 Kanazawa districts plus Ishikawa, Fukui, Matsumoto, Tokyo, Nagoya, Osaka, Kobe, and Fukuoka.

### 2. 3-3-3 Unit Color Categories, Smart Global Search & 4-Language Support
- **9 Source Categories (3-3-3 Unit Layout)**: Organized by Cerise Bouquet, Mira-Cra Park!, and DOLLCHESTRA with chibi avatars, official member colors, and live viewport spot counts.
- **Smart Global Search**: Searches all 207+ spots nationwide regardless of viewport, supporting **Simplified/Traditional Chinese, Japanese Kyujitai/Shinjitai, Hiragana ↔ Katakana, Romaji, and Kanazawa landmark aliases**.
- **Full 4-Language Localization**: Instant switching between **Simplified Chinese, Japanese, English, and Korean** across all UI elements and all 207 spot descriptions.

### 3. Native-Grade Mobile Motion, Closed-Days Calendar & Footprint Poster
- **120Hz Hardware-Composited Bottom Drawer & Mobile Web App-Parity**: Zero-recomposition GPU spring drawer on Android and Chrome Compositor-thread deceleration on Mobile Web (zero main-thread jank on 120Hz displays). Mobile Web mirrors the Android App's Hasutabi A1/A2 bottom sheets across Kanazawa's 9 sub-areas, spot creation, account settings, and touch-friendly pill actions.
- **Full-Bleed Spot Detail Sheet**: Edge-to-edge `16:10` hero gallery with horizontal swipe, frosted glass toolbar, 1-tap Japanese name copy, 1-tap **Google Maps navigation**, and nearest-spot distance lookup when tapping anywhere on the map.
- **Kanazawa Closed-Days Quick Lookup**: Single-row 7-day GPU sliding calendar strip showing daily closed spot counts, a "Back to Today" shortcut, unified thumbnail rows, and 1-tap map highlighting.
- **Hasutabi Pilgrimage Footprint Poster**: Generate a high-resolution offline souvenir card (`1080×1480`) summarizing your check-ins, completion rate, 9-category progress, and visited spots, ready to save to your gallery and share.
- **Pilgrimage Compare Collage & 5 Watermarks (Android & Web)**: Import gallery photos or snap live shots with independent pinch-zoom & pan alignment, spring-morphed Stack / Split / Blend layouts, and 5 export watermark templates (Minimal, 35mm Film, Washi Seal, Full Bleed, Clean).
- **Kanazawa Offline Vector Map & Cloud Spots Cache (Android)**: 1-tap ~20 MB offline vector tile cache plus atomic local disk caching of cloud spots, media, and overrides so the entire map works 100% offline.
- **On-Demand Native GPS, Nearest Sort & Wishlist Route Planner (Android)**: GMS-free native `LocationManager` (zero background battery drain), "Nearest to Me" drawer sorting with live distance badges, and a local Open-TSP Route Planner (exact **Held-Karp DP** for `N ≤ 12`, **Nearest-Neighbor + 2-Opt** for `N > 12`) with region isolation, closed-day warnings, and 1-tap Google Maps multi-stop walking directions.
- **Pilgrimage Rituals, Kanazawa Arrival Ticket & 5 Landmark Stamps (Android)**:
  - **Kanazawa Arrival Ticket Easter Egg**: Triggers once per 7-day trip within 1.5 km of Kanazawa Station (plus a Developer preview in Settings), featuring 9 chibi avatars, 1:1 finger-tracking ticket tear animation, progressive `VibrationEffect` haptics, and petal confetti.
  - **Check-in Stamps & Passport Wall**: Check-ins slam a dated postmark with category-colored petals and crisp haptics; visiting/checking in near 5 iconic Kanazawa landmarks (Utatsuyama Miharashidai, Tsuzumi-mon, Kenroku-en, Higashi Chaya, Omicho Market) unlocks collectible stamps in your Profile passport.
- **Dedicated Hokuriku Transit Guide Tab (Android 4-Tab: `Map · Transit · Saved · Me`)**:
  - Covers rail & bus travel across **Kanazawa, Kaga, and Noto** (Hokuriku Shinkansen, JR Nanao Line, West JR Bus, Kanazawa Loop Bus, Hokutetsu local/Flat Bus, Kaga CANBUS, Noto Bus) with 1-tap **JR Hokuriku 4-Day Pass (¥7,000)** and **Kanazawa 1-Day Bus Pass (¥800)** filtering, IR Ishikawa / IC card pitfall alerts, and 120Hz zero-recomposition transitions.
  - Includes a **"Where to Go"** Kanazawa 6-district route recommender linking straight to Google Maps live transit & official timetables, plus a 100% offline super-resolved **JR Pass Coverage Map** with pinch-to-zoom and long-press gallery saving.
- **Swipeable HD Lightbox, Touch-Drag Image Framing & Public Spot Feedback**: Swipe smoothly through full-screen spot galleries, drag photos directly to set global focal crops synced across Android & Web, and submit closure/hours corrections for admin review.
- **Edge-to-Edge Gesture Bar, R8 Shrinking & In-App Updater**: Transparent gesture-pill adaptation across Android OEMs, **R8 code & resource shrinking** (~22.7 MB signed APK, -31% size), and non-forced in-app updates with a full offline timeline changelog.

### 4. Full-Screen Lightbox & Supabase Cloud Sync
- Full-screen uncropped image lightbox on both Web and Android with 1-tap favorite and original-image saving for on-site comparison photography.
- **Google OAuth (multi-account selector)** and **Email Magic Link** sign-in with automatic token refresh (`refresh_token`) and safe cold-start role verification.
- Local image avatar upload (`512×512` centered crop to Supabase Storage), with real-time two-way sync of check-ins, wishlist, nickname, and `@handle`.

### 5. Google Maps Place Matching, Batch Import, Collaborators & Audit Logs
- **Single & Batch Spot Import with Google Places Multi-Candidate Matching**: Powered by a server-side Supabase Edge Function (`calibrate-place`) with a **Current Region / All Japan** scope toggle returning up to 5 Google Maps candidates — auto-filling **coordinates, official Japanese name, opening hours, and closed days**. Supports two-line Google Maps paste splitting, drag-and-drop / `Ctrl+V` cover image upload, and a live draggable calibration mini-map on Web.
- **Full Cloud Editing & Re-Calibration for All 207+ Built-In & Custom Spots**: Powered by `spot_meta_overrides` and `custom_spots`, admins/collaborators can edit names, category, region, status, description, opening hours (including clearing), and closed days for **any** spot on both Web and Android, with editable-keyword Google re-search (5 candidates) or direct coordinate / Google Maps URL paste.
- **Community Curation & Audit Trail**: Role-based access control (`owner` / `editor`) for multi-photo uploads, cover selection, crop focus, coordinate calibration, collaborator application/approval, and full per-spot & global edit history (`spot_edit_logs`).

---

## Tech Stack

| Layer | Stack |
| :--- | :--- |
| **Web Frontend** | React 19, TypeScript, Vite 6, Tailwind CSS 4, GSAP 3 (`@gsap/react`), MapLibre GL JS, Lucide Icons |
| **Android Native** | Kotlin 2.0, Jetpack Compose, Material 3, MapLibre Native Android 11, DataStore, Kotlinx Serialization |
| **Backend / Auth / Storage** | Supabase Auth (Google OAuth PKCE + Magic Link + Keystore AES-256-GCM), Postgres (RLS), Edge Functions (`calibrate-place`), Supabase Storage |
| **Quality & Deployment** | Vitest + ESLint + Android JUnit + Data Integrity Check (`validate-data.mjs`), Cloudflare Pages (`hasunosora.pages.dev`), GitHub Releases (JDK 21 R8 Signed APK) |

---

## Local Development

### Web
```bash
npm --prefix apps/web install
npm run validate:data # Validate 207 spots schema & byte-identical data sync
npm --prefix apps/web run test
npm --prefix apps/web run lint
npm run dev:web       # Sync shared data & start Vite dev server (http://localhost:5173)
npm run build:web     # Production build (auto-deployed via Cloudflare Pages on push to main)
```

### Android (Hasutabi)
```bash
# Requires JDK 21 & Android SDK 35; Gradle syncSharedData automatically syncs data/*.json
cd apps/android
./gradlew testDebugUnitTest
./gradlew assembleRelease
```

---

## Disclaimer

- Hasutabi is a non-profit fan-made pilgrimage companion for *Love Live! Hasunosora Girls' High School Idol Club*. Map tiles are provided by OpenStreetMap / OpenFreeMap / Carto / GSI Japan / Esri.
- Please respect local opening hours, reservation rules, and photography guidelines during your pilgrimage.
