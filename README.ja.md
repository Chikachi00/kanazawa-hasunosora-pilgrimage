<div align="center">

# Hasutabi · 金沢 蓮ノ空 聖地巡礼マップ

[简体中文](./README.md) | [English](./README.en.md) | **日本語**

[![Web Live](https://img.shields.io/badge/Web%20Live-Cloudflare%20Pages-F38020?logo=cloudflare&logoColor=white)](https://hasunosora.pages.dev/)
[![Android Release](https://img.shields.io/badge/Android%20APK-v1.3.3-3DDC84?logo=android&logoColor=white)](https://github.com/Chikachi00/kanazawa-hasunosora-pilgrimage/releases/latest)
[![Map Engine](https://img.shields.io/badge/Map-MapLibre%20GL-396CB2)](https://maplibre.org/)
[![Backend](https://img.shields.io/badge/Auth%20%26%20Sync-Supabase-3ECF8E?logo=supabase&logoColor=white)](https://supabase.com/)

『ラブライブ！蓮ノ空女学院スクールアイドルクラブ』のクロスプラットフォーム聖地巡礼マップアプリです。**Web 版（PC・スマホ PWA 対応）** と **Kotlin ネイティブ Android アプリ（Hasutabi）** の両端で同一のスポットデータと Supabase クラウドを共有。**金沢市**を中心に、日本全国 **207+** ヶ所の聖地を収録しています。

[Web 版を開く](https://hasunosora.pages.dev/) · [Android 正式版 APK をダウンロード（Releases）](https://github.com/Chikachi00/kanazawa-hasunosora-pilgrimage/releases/latest)

</div>

---

## 主な機能

### 1. 見やすい 2D マルチ背景地図・自動コンパス
- **MapLibre GL JS（Web）** / **MapLibre Native Android** による GPU 高速描画。3D 建物で視界を遮らないすっきりした 2D マップです。
- 無料の 4 種類の地図をワンタップ切替：**鉄道詳細図（OpenFreeMap Liberty・デフォルト）**、**パステル地図（Carto）**、**国土地理院地図（GSI）**、**航空写真（Esri）**。
- **動的コンパス**：地図を回転させると右ツールバーに自動表示され、タップでスムーズに正北へ戻せます。
- 金沢 9 エリアをはじめ、石川周辺・福井・松本・東京・名古屋・大阪・神戸・福岡へスムーズにジャンプ可能。

### 2. 蓮ノ空 3-3-3 ユニット色分類・表記ゆれ対応検索・4 言語対応
- **9 カテゴリ分類（3-3-3 編成）**：スリーズブーケ（活動記録・せーはす・カード）、みらくらぱーく！（イラスト・PV・With×MEETS）、DOLLCHESTRA（キャスト巡礼・コラボ・その他）を公式メンバーカラーとミニキャラアイコンで整理。
- **スマート全文検索**：表示範囲に関係なく全国 207+ ヶ所を横断検索。**簡体字・繁体字・旧字体・ひらがな⇄カタカナ・ローマ字・金沢の通称**の表記ゆれに対応。
- **4 言語ローカライズ**：**簡体中文 / 日本語 / English / 한국어** をリロードなしで即時切替（全 UI および全 207 ヶ所のスポット紹介文に対応）。

### 3. ネイティブ品質の操作感・金沢定休日早見表・巡礼足跡ポスター
- **120Hz ハードウェア合成ドロワー & スマホ Web のネイティブ品質統一**：Android 版のゼロ再描画 GPU スプリングに加え、スマホ Web 版も Chrome ハードウェアコンポジタ駆動で 120Hz 端末でも引っかかりのない滑らかな減速を実現。金沢 9 エリア切替・スポット追加・アカウント設定・詳細操作バーまですべて Android アプリ準拠のボトムシート UI に統一。
- **フルブリード詳細カード**：`16:10` の没入ヘッダー画像（複数枚スワイプ対応）、ワンタップ日本語名コピー、**Google マップ経路案内**、地図の空白タップで最寄り 6 スポットを距離表示。
- **金沢 定休日クイック確認（7 曜日スライドカレンダー）**：月〜日を 1 画面に収め、曜日ごとの休業件数と「今日」バッジを一目で確認可能。そのまま地図上でハイライト表示できます。
- **Hasutabi 巡礼足跡ポスター**：お気に入りタブの「足跡ポスター」から、訪問数・制覇率・9 カテゴリ進捗・訪問済みスポットをまとめた高解像度カード（`1080×1480`）をオフライン生成して端末に保存・SNS 共有できます。
- **聖地巡礼 比較コラージュ & 5 種透かしテンプレート（Android & Web）**：アルバム読み込み・現地撮影に対応し、ピンチ拡大・ドラッグ位置合わせ、上下／左右／重ねのスムーズな変形切替、5 種類の透かし（ミニマル白枠 / 35mm フィルム / 和紙スタンプ / フルブリード / 透かしなし）で高画質保存が可能。
- **金沢オフライン地図パック & クラウドスポットのローカルキャッシュ（Android）**：約 20 MB の金沢エリア地図と最新の追加スポット・補正データを端末に保存し、圏外でも快適に閲覧可能。
- **オンデマンド GPS 測位・近い順ソート・行きたいリスト最適ルート計画（Android）**：Google サービス非依存のネイティブ測位（バックグラウンド消費ゼロ）、現在地からの距離表示・近い順ソートに加え、お気に入りリストでは **Held-Karp DP（N≤12 厳密最適）/ 2-Opt（N>12）** による巡礼ルート自動最適化、定休日アラート、Google マップ複数経由地徒歩ナビ出力に対応。
- **金沢到着記念切符イースターエッグ・チェックイン消印・5 大名所スタンプ帳（Android）**：
  - 金沢駅 1.5km 圏内到着で 9 人ちびキャラ付きの北陸新幹線風記念切符が出現（指追従 1:1 もぎり演出＋段階的バイブレーション）。
  - チェックイン時のメンバーカラー花びら＋日付入り消印演出に加え、**卯辰山見晴らし台・金沢駅鼓門・兼六園・ひがし茶屋街・近江町市場** の 5 ヶ所で 200m 圏内スタンプを収集可能。
- **独立「北陸交通」ガイドタブ & オフラインエリア図（Android 4 タブ：`マップ・交通・お気に入り・マイページ`）**：
  - **金沢・加賀・能登** 間の北陸新幹線、JR 七尾線、西日本 JR バス、城下まち金沢周遊バス、北鉄路線バス、加賀キャンバス、能登バスを網羅。**北陸エリアパス（4 日間 ¥7,000）** / **金沢市内 1 日フリー乗車券（¥800）** でのワンタップ絞り込み、IR いしかわ鉄道の通過ルールや IC カード注意点、6 エリア別の「行き先別おすすめ乗車案内」、Google マップ乗換案内直結、およびピンチ拡大・長押し保存対応のオフライン高解像度エリア図を搭載。
- **スワイプ対応ライトボックス・タッチ位置調整・スポット情報報告**：全画面原画ライトボックスの左右スワイプ切替、指ドラッグによる全体トリミング位置調整、ユーザーからの閉店・営業時間修正報告＆審査フローを搭載。
- **全面表示・R8 軽量化・アプリ内アップデート**：各社 Android ジェスチャーバー透明化に対応し、Release APK に **R8 コード＆リソース圧縮** を導入（約 22.7 MB・31% 削減）。アプリ内更新とオフライン更新履歴を内蔵。

### 4. フルスクリーンライトボックス & Supabase クラウド同期
- 複数枚のギャラリー閲覧と**無トリミング原画ライトボックス**に対応し、現地での聖地比較撮影用にワンタップでアルバム保存が可能。
- **Google ログイン**・**メールマジックリンク**に対応。訪問済み・行きたいリスト・ニックネーム・カスタムアイコン画像を Web と Android 間でリアルタイム双方向同期。

### 5. Google マップ自動候補マッチによるスポット追加・一括インポート・編集ログ
- **単体＆一括スポット追加（Google Places 複数候補マッチ）**：サーバー側 Edge Function（`calibrate-place`）経由で「エリア限定 / 全国検索」を切り替えながら Google マップ候補を最大 5 件取得し、**正確な緯度経度・公式名称・営業時間・定休日**を自動入力。画像のドラッグ＆ドロップ・`Ctrl+V` 貼り付けや Web 右側ミニマップでのピン微調整に対応。
- **全 207+ ヶ所の既存・追加スポットをクラウド編集＆再補正**：`spot_meta_overrides` により、管理者・共同編集者は既存スポットを含む全地点の名称・カテゴリ・エリア・営業状況・紹介文・営業時間・定休日をいつでも Web / Android 両端から更新可能。キーワード再検索（5 候補核対）や座標・Google マップ URL 直接貼り付けによる位置補正にも対応。
- **共同編集者申請＆監査ログ**：一般ユーザーからの共同編集者申請→オーナー承認のワークフローと、全編集履歴（`spot_edit_logs`）の閲覧に対応。

---

## 技術スタック

| レイヤー | 技術 |
| :--- | :--- |
| **Web フロントエンド** | React 19, TypeScript, Vite 6, Tailwind CSS 4, GSAP 3 (`@gsap/react`), MapLibre GL JS, Lucide Icons |
| **Android ネイティブ** | Kotlin 2.0, Jetpack Compose, Material 3, MapLibre Native Android 11, DataStore, Kotlinx Serialization |
| **バックエンド / 認証** | Supabase Auth (Google OAuth PKCE / Magic Link / Keystore AES-256-GCM), Postgres (RLS), Edge Functions (`calibrate-place`), Supabase Storage |
| **品質管理・配布** | Vitest + ESLint + Android JUnit + データ整合性チェック (`validate-data.mjs`), Cloudflare Pages (`hasunosora.pages.dev`), GitHub Releases (JDK 21 R8 署名済み APK) |

---

## ローカル開発・ビルド

### Web
```bash
npm --prefix apps/web install
npm run validate:data # 207 スポット整合性・3 箇所データ一致チェック
npm --prefix apps/web run test
npm --prefix apps/web run lint
npm run dev:web       # 共有データを同期してローカル開発サーバー起動 (http://localhost:5173)
npm run build:web     # 本番ビルド（main へプッシュすると Cloudflare Pages が自動デプロイ）
```

### Android（Hasutabi）
```bash
# JDK 21 と Android SDK 35 が必要です（Gradle syncSharedData により data/*.json が自動同期されます）
cd apps/android
./gradlew testDebugUnitTest
./gradlew assembleRelease
```

---

## 注意事項

- 本プロジェクトは『ラブライブ！蓮ノ空女学院スクールアイドルクラブ』の非営利ファンメイド聖地巡礼ツールです。地図タイルは OpenStreetMap / OpenFreeMap / Carto / 国土地理院 / Esri を利用しています。
- 聖地巡礼の際は各施設の営業時間・予約ルール・撮影マナーを守ってお楽しみください。
