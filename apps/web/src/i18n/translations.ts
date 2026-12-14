import type { SourceTagId, Spot, WeekdayCode } from '../types';
import type { BasemapId } from '../constants/basemaps';

export type Locale = 'zh' | 'ja' | 'en' | 'ko';
export type LocalePref = 'auto' | Locale;

export const LOCALE_OPTIONS: Array<{ id: LocalePref; label: string; native: string }> = [
  { id: 'auto', label: 'Auto', native: 'Auto' },
  { id: 'zh', label: '中文', native: '简体中文' },
  { id: 'ja', label: '日本語', native: '日本語' },
  { id: 'en', label: 'English', native: 'English' },
  { id: 'ko', label: '한국어', native: '한국어' }
];

export function detectSystemLocale(): Locale {
  if (typeof navigator === 'undefined') return 'zh';
  const langs = navigator.languages?.length ? navigator.languages : [navigator.language || 'zh'];
  for (const raw of langs) {
    const l = raw.toLowerCase();
    if (l.startsWith('ja')) return 'ja';
    if (l.startsWith('ko')) return 'ko';
    if (l.startsWith('zh')) return 'zh';
    if (l.startsWith('en')) return 'en';
  }
  return 'en';
}

export function resolveLocale(pref: LocalePref): Locale {
  return pref === 'auto' ? detectSystemLocale() : pref;
}

export interface TranslationBundle {
  htmlLang: string;
  pageTitle: string;
  searchPlaceholder: string;
  searchAria: string;
  clearSearch: string;
  expandGrid: string;
  collapseGrid: string;
  noSpotsInView: string;
  noSpotsHint: (total: number) => string;
  clearFilter: string;
  spotsCount: (n: number) => string;
  openDays: string;
  noDayFilter: string;
  dayVisit: (day: string) => string;
  defaultKanazawaHeader: string;
  kanazawaOverview: string;
  otherCitiesHeader: string;
  mediaManager: string;
  login: string;
  loggedIn: string;
  settings: string;
  settingsTitle: string;
  languageSection: string;
  languageHint: string;
  followSystem: (detected: string) => string;
  currentActive: string;
  basemapSection: string;
  exportProgress: string;
  exportHint: string;
  locateMe: string;
  switchBasemap: string;
  zoomIn: string;
  zoomOut: string;
  resetNorth: string;
  originalJaName: string;
  copy: string;
  copied: string;
  locatedIn: string;
  closedSelectedDay: string;
  reservationRequired: string;
  closedSuffix: string;
  childSpots: (n: number) => string;
  checkedIn: string;
  markCheckIn: string;
  googleMapsNav: string;
  calibrateCoord: string;
  framing: string;
  addPhoto: string;
  calibratedTag: string;
  shareCopied: string;
  copyCoords: string;
  nearestSpot: (dist: string) => string;
  useGoogleNav: string;
  devBadge: string;
  editorBadge: string;
  // Edit logs & Spot history
  editLogsTab: string;
  spotEditHistoryTitle: string;
  loadingLogs: string;
  emptyLogs: string;
  emptySpotLogs: string;
  googleAutoCalibrate: string;
  mapPickBtn: string;
  mapPickingBtn: string;
  // Account, Avatar & Collaborator
  accountTitle: string;
  signInTitle: string;
  nicknameLabel: string;
  handleLabel: string;
  customAvatarLabel: string;
  restoreGoogleAvatar: string;
  uploadAvatarPrompt: string;
  uploadAvatarHint: string;
  uploadingAvatar: string;
  selectBtn: string;
  saveProfileBtn: string;
  syncBtn: string;
  signOutBtn: string;
  syncedTag: string;
  syncingTag: string;
  applyCollabTitle: string;
  applyCollabHint: string;
  applyCollabPending: string;
  applyCollabRejected: string;
  applyNowBtn: string;
  reapplyBtn: string;
  pendingBadge: string;
  submitBtn: string;
  manageCollabBtn: string;
  // Add Spot
  addSpotBtn: string;
  addSpotTitle: string;
  saveAndPublishBtn: string;
  cancelBtn: string;
  statusLabels: Record<string, string>;
  weekdays: Record<WeekdayCode, string>;
  basemaps: Record<BasemapId, string>;
  categories: Record<
    SourceTagId,
    { label: string; plate: string; fullLabel: string; member: string }
  >;
}

export const TRANSLATIONS: Record<Locale, TranslationBundle> = {
  zh: {
    htmlLang: 'zh-CN',
    pageTitle: '莲之空圣地巡礼地图 · 金泽',
    searchPlaceholder: '城市、地标、日语名、卡面...',
    searchAria: '搜索巡礼城市、地标、日语名或卡面',
    clearSearch: '清空搜索',
    expandGrid: '展开视野地标网格',
    collapseGrid: '收起视野地标网格',
    noSpotsInView: '当前地图视野内没有匹配的巡礼点',
    noSpotsHint: (t) => `当前筛选共 ${t} 处，可缩小地图或从右上角跳转其他城市`,
    clearFilter: '✕ 清除筛选',
    spotsCount: (n) => `${n} 处`,
    openDays: '营业日',
    noDayFilter: '不限（关闭提醒）',
    dayVisit: (d) => `${d}巡礼`,
    defaultKanazawaHeader: '默认区域 · 金泽 9 大片区',
    kanazawaOverview: '金泽市全景（默认）',
    otherCitiesHeader: '其他城市跳转',
    mediaManager: '图库管理',
    login: '登录',
    loggedIn: '已登录',
    settings: '设置',
    settingsTitle: '偏好设置',
    languageSection: '显示语言',
    languageHint: '默认自动跟随设备语言，切换即时生效无需刷新',
    followSystem: (d) => `跟随系统 (${d})`,
    currentActive: '当前生效',
    basemapSection: '默认底图样式',
    exportProgress: '导出打卡进度 JSON',
    exportHint: '备份本地打卡与想去记录',
    locateMe: '定位我的位置',
    switchBasemap: '切换地图底图',
    zoomIn: '放大地图',
    zoomOut: '缩小地图',
    resetNorth: '指北复位',
    originalJaName: '日语原名（用于检索）',
    copy: '复制',
    copied: '已复制',
    locatedIn: '位于：',
    closedSelectedDay: '所选日期可能定休',
    reservationRequired: '需提前预约',
    closedSuffix: '定休',
    childSpots: (n) => `包含子点位（${n}）`,
    checkedIn: '已打卡',
    markCheckIn: '标记打卡',
    googleMapsNav: 'Google 地图导航',
    calibrateCoord: '校准坐标',
    framing: '取景',
    addPhoto: '加图',
    calibratedTag: '· 已校准',
    shareCopied: '已复制点位直达分享链接！',
    copyCoords: '复制坐标',
    nearestSpot: (d) => `最近点（${d}）`,
    useGoogleNav: '使用谷歌导航',
    devBadge: 'DEV',
    editorBadge: '协作者',
    editLogsTab: '修改日志',
    spotEditHistoryTitle: '点位修改记录',
    loadingLogs: '正在加载修改记录…',
    emptyLogs: '暂无云端修改日志（协作者上传/删除图片或校准坐标后会自动记录）',
    emptySpotLogs: '该点位暂无云端修改记录',
    googleAutoCalibrate: 'Google 自动校准',
    mapPickBtn: '地图点选',
    mapPickingBtn: '点选模式中…',
    accountTitle: '个人账号与资料设置',
    signInTitle: '登录同步巡礼进度',
    nicknameLabel: '昵称',
    handleLabel: '个人 ID',
    customAvatarLabel: '自定义头像图片',
    restoreGoogleAvatar: '恢复谷歌默认',
    uploadAvatarPrompt: '点击或拖入本地图片导入头像',
    uploadAvatarHint: '自动居中裁剪为高清正方形，Web 与安卓端同步',
    uploadingAvatar: '正在裁剪并上传头像…',
    selectBtn: '选择',
    saveProfileBtn: '保存资料',
    syncBtn: '同步',
    signOutBtn: '退出',
    syncedTag: '已云端同步',
    syncingTag: '同步中…',
    applyCollabTitle: '申请成为图库协作者',
    applyCollabHint: '审核通过后可协助上传/修改巡礼点位图片',
    applyCollabPending: '已提交申请，等待主开发者审核通过',
    applyCollabRejected: '上次申请未通过，可补充说明重新申请',
    applyNowBtn: '立即申请',
    reapplyBtn: '重新申请',
    pendingBadge: '审核中',
    submitBtn: '提交',
    manageCollabBtn: '管理协作者',
    addSpotBtn: '新增地点',
    addSpotTitle: '新增巡礼地点（全站即时生效）',
    saveAndPublishBtn: '保存并发布到全站',
    cancelBtn: '取消',
    statusLabels: {
      closed_permanently: '现已停业',
      renovating: '整修/震后部分关闭',
      removed: '搬迁/立牌已变动',
      no_photo: '部分区域禁止拍照'
    },
    weekdays: { Mon: '周一', Tue: '周二', Wed: '周三', Thu: '周四', Fri: '周五', Sat: '周六', Sun: '周日' },
    basemaps: {
      liberty: '铁路详图 (默认)',
      pastel: '极简地图',
      gsi: '日本国土地理院',
      satellite: '高清卫星图'
    },
    categories: {
      activity: { label: '活动记录', plate: '活动', fullLabel: '活动记录 & Fes×Live', member: '花帆' },
      prep: { label: '准备莲', plate: '准备莲', fullLabel: '准备莲 (せーはす)', member: '梢' },
      card: { label: '卡面', plate: '卡面', fullLabel: 'UR / SR 卡面取景地', member: '吟子' },
      art: { label: '插画漫画', plate: '插画', fullLabel: 'flower / 四格 / LLdays / 封面', member: '瑠璃乃' },
      video: { label: 'PV / MV', plate: 'PV', fullLabel: '各类 PV、MV 与宣传映像', member: '慈' },
      wxm: { label: 'With×Meets', plate: 'W×M', fullLabel: 'With×Meets 直播提及', member: '姬芽' },
      seiyuu: { label: '声优探店', plate: '声优', fullLabel: '声优探店与推文打卡', member: '沙耶香' },
      collab: { label: '联动场地', plate: '联动', fullLabel: '石川县联动立牌与印章等', member: '缀理' },
      other: { label: '其他圣地', plate: '其他', fullLabel: 'Live 场馆 / 自发圣地 / 杂志', member: '小铃' }
    }
  },
  ja: {
    htmlLang: 'ja',
    pageTitle: '蓮ノ空 聖地巡礼マップ · 金沢',
    searchPlaceholder: '都市・スポット名・カード名で検索...',
    searchAria: '聖地スポットを検索',
    clearSearch: '検索をクリア',
    expandGrid: '一覧グリッドを展開',
    collapseGrid: '一覧グリッドを折りたたむ',
    noSpotsInView: '表示範囲内に一致する聖地がありません',
    noSpotsHint: (t) => `絞り込み結果 ${t} 件。地図を縮小するか右上のエリア切替をお試しください`,
    clearFilter: '✕ 絞り込み解除',
    spotsCount: (n) => `${n}件`,
    openDays: '営業日',
    noDayFilter: '指定なし（休業表示オフ）',
    dayVisit: (d) => `${d}曜日に巡礼`,
    defaultKanazawaHeader: 'デフォルト · 金沢 9 エリア',
    kanazawaOverview: '金沢市全域（デフォルト）',
    otherCitiesHeader: 'その他の都市へ移動',
    mediaManager: '画像管理',
    login: 'ログイン',
    loggedIn: 'ログイン済',
    settings: '設定',
    settingsTitle: '表示設定',
    languageSection: '表示言語',
    languageHint: '端末の言語を自動検出します。切替は即座に反映されます',
    followSystem: (d) => `端末に合わせる (${d})`,
    currentActive: '使用中',
    basemapSection: '地図スタイル',
    exportProgress: '巡礼記録を JSON 出力',
    exportHint: 'チェックインとお気に入りをバックアップ',
    locateMe: '現在地を表示',
    switchBasemap: '地図スタイル切替',
    zoomIn: '拡大',
    zoomOut: '縮小',
    resetNorth: '北を上にする',
    originalJaName: '公式・現地表記（検索用）',
    copy: 'コピー',
    copied: 'コピー済',
    locatedIn: '施設内：',
    closedSelectedDay: '選択日は定休日の可能性',
    reservationRequired: '要事前予約',
    closedSuffix: '定休',
    childSpots: (n) => `施設内スポット（${n}）`,
    checkedIn: '巡礼済み',
    markCheckIn: 'チェックイン',
    googleMapsNav: 'Google マップで案内',
    calibrateCoord: '座標補正',
    framing: 'トリミング',
    addPhoto: '画像追加',
    calibratedTag: '· 補正済',
    shareCopied: 'スポット共有リンクをコピーしました！',
    copyCoords: '座標コピー',
    nearestSpot: (d) => `最寄り（${d}）`,
    useGoogleNav: 'Google で案内',
    devBadge: 'DEV',
    editorBadge: '編集者',
    editLogsTab: '編集履歴',
    spotEditHistoryTitle: 'スポット編集履歴',
    loadingLogs: '編集履歴を読み込み中…',
    emptyLogs: 'まだ編集履歴はありません（画像の追加・削除や座標補正が自動記録されます）',
    emptySpotLogs: 'このスポットの編集履歴はまだありません',
    googleAutoCalibrate: 'Google 自動補正',
    mapPickBtn: '地図で選択',
    mapPickingBtn: '選択モード中…',
    accountTitle: 'アカウントとプロフィール設定',
    signInTitle: 'ログインして巡礼記録を同期',
    nicknameLabel: 'ニックネーム',
    handleLabel: 'ユーザー ID',
    customAvatarLabel: 'プロフィール画像',
    restoreGoogleAvatar: 'Google 既定に戻す',
    uploadAvatarPrompt: 'クリックまたはドロップで画像を選択',
    uploadAvatarHint: '自動で正方形にトリミングし、Web・Android 間で同期されます',
    uploadingAvatar: 'トリミングしてアップロード中…',
    selectBtn: '選択',
    saveProfileBtn: '保存',
    syncBtn: '同期',
    signOutBtn: 'ログアウト',
    syncedTag: 'クラウド同期済',
    syncingTag: '同期中…',
    applyCollabTitle: '編集者（コラボレーター）に応募',
    applyCollabHint: '承認されると聖地スポットの画像追加・編集が可能になります',
    applyCollabPending: '申請済みです。開発者の承認をお待ちください',
    applyCollabRejected: '前回の申請は承認されませんでした。再申請できます',
    applyNowBtn: '申請する',
    reapplyBtn: '再申請',
    pendingBadge: '審査中',
    submitBtn: '送信',
    manageCollabBtn: 'メンバー管理',
    addSpotBtn: 'スポット追加',
    addSpotTitle: '新しい聖地スポットを追加',
    saveAndPublishBtn: '保存して公開',
    cancelBtn: 'キャンセル',
    statusLabels: {
      closed_permanently: '閉店・営業終了',
      renovating: '改修中 / 一部休業',
      removed: '移転・パネル撤去済',
      no_photo: '一部撮影禁止'
    },
    weekdays: { Mon: '月', Tue: '火', Wed: '水', Thu: '木', Fri: '金', Sat: '土', Sun: '日' },
    basemaps: {
      liberty: '鉄道詳細 (標準)',
      pastel: 'シンプル地図',
      gsi: '国土地理院',
      satellite: '衛星写真'
    },
    categories: {
      activity: { label: '活動記録', plate: '活動', fullLabel: '活動記録 & Fes×Live', member: '花帆' },
      prep: { label: 'せーはす', plate: 'せーはす', fullLabel: 'せーので！はすのそら！', member: '梢' },
      card: { label: 'カード', plate: 'カード', fullLabel: 'UR / SR カード背景', member: '吟子' },
      art: { label: 'イラスト', plate: 'イラスト', fullLabel: 'flower / 4コマ / LLdays', member: '瑠璃乃' },
      video: { label: 'PV / MV', plate: 'PV', fullLabel: 'PV・MV・プロモーション映像', member: '慈' },
      wxm: { label: 'With×Meets', plate: 'W×M', fullLabel: 'With×Meets 配信言及', member: '姫芽' },
      seiyuu: { label: 'キャスト', plate: 'キャスト', fullLabel: 'キャスト訪問・SNS投稿', member: 'さやか' },
      collab: { label: 'コラボ', plate: 'コラボ', fullLabel: '石川県コラボ・パネル・スタンプ', member: '綴理' },
      other: { label: 'その他', plate: 'その他', fullLabel: 'ライブ会場・雑誌・聖地', member: '小鈴' }
    }
  },
  en: {
    htmlLang: 'en',
    pageTitle: 'Hasunosora Pilgrimage Map · Kanazawa',
    searchPlaceholder: 'Search spots, Japanese name, cards...',
    searchAria: 'Search pilgrimage spots',
    clearSearch: 'Clear search',
    expandGrid: 'Expand spot grid',
    collapseGrid: 'Collapse spot grid',
    noSpotsInView: 'No matching spots in current map view',
    noSpotsHint: (t) => `${t} matching spots total. Zoom out or jump to another city.`,
    clearFilter: '✕ Clear Filter',
    spotsCount: (n) => `${n}`,
    openDays: 'Hours',
    noDayFilter: 'Any day (Off)',
    dayVisit: (d) => `Visit on ${d}`,
    defaultKanazawaHeader: 'Default · 9 Kanazawa Areas',
    kanazawaOverview: 'Kanazawa City Overview',
    otherCitiesHeader: 'Other Cities',
    mediaManager: 'Media',
    login: 'Sign in',
    loggedIn: 'Signed in',
    settings: 'Settings',
    settingsTitle: 'Preferences',
    languageSection: 'Language',
    languageHint: 'Auto-detects your device language. Switches instantly without reload.',
    followSystem: (d) => `System (${d})`,
    currentActive: 'Active',
    basemapSection: 'Map Style',
    exportProgress: 'Export Check-ins JSON',
    exportHint: 'Backup local check-ins & wishlist',
    locateMe: 'My location',
    switchBasemap: 'Switch basemap',
    zoomIn: 'Zoom in',
    zoomOut: 'Zoom out',
    resetNorth: 'Reset north',
    originalJaName: 'Japanese Name (for Maps search)',
    copy: 'Copy',
    copied: 'Copied',
    locatedIn: 'Inside: ',
    closedSelectedDay: 'May be closed on selected day',
    reservationRequired: 'Reservation required',
    closedSuffix: ' Closed',
    childSpots: (n) => `Spots inside (${n})`,
    checkedIn: 'Visited',
    markCheckIn: 'Check in',
    googleMapsNav: 'Google Maps',
    calibrateCoord: 'Fix Pin',
    framing: 'Crop',
    addPhoto: 'Photos',
    calibratedTag: '· Calibrated',
    shareCopied: 'Direct spot link copied!',
    copyCoords: 'Copy Coords',
    nearestSpot: (d) => `Nearest (${d})`,
    useGoogleNav: 'Google Maps',
    devBadge: 'DEV',
    editorBadge: 'EDITOR',
    editLogsTab: 'Edit Logs',
    spotEditHistoryTitle: 'Spot Edit History',
    loadingLogs: 'Loading edit history…',
    emptyLogs: 'No edit logs yet (photo edits and pin calibrations are recorded automatically)',
    emptySpotLogs: 'No edit history for this spot yet',
    googleAutoCalibrate: 'Google Auto-Fix',
    mapPickBtn: 'Pick on Map',
    mapPickingBtn: 'Picking…',
    accountTitle: 'Account & Profile',
    signInTitle: 'Sign in to Sync Progress',
    nicknameLabel: 'Nickname',
    handleLabel: 'User ID',
    customAvatarLabel: 'Profile Avatar Photo',
    restoreGoogleAvatar: 'Use Google Default',
    uploadAvatarPrompt: 'Click or drop a local photo to set avatar',
    uploadAvatarHint: 'Auto-cropped to HD square & synced across Web and Android',
    uploadingAvatar: 'Cropping & uploading…',
    selectBtn: 'Choose',
    saveProfileBtn: 'Save Profile',
    syncBtn: 'Sync',
    signOutBtn: 'Sign out',
    syncedTag: 'Cloud Synced',
    syncingTag: 'Syncing…',
    applyCollabTitle: 'Apply to be a Collaborator',
    applyCollabHint: 'Upload & update pilgrimage spot photos once approved',
    applyCollabPending: 'Application submitted, waiting for owner review',
    applyCollabRejected: 'Previous request declined; you may reapply with a note',
    applyNowBtn: 'Apply',
    reapplyBtn: 'Reapply',
    pendingBadge: 'Pending',
    submitBtn: 'Submit',
    manageCollabBtn: 'Manage Team',
    addSpotBtn: 'Add Spot',
    addSpotTitle: 'Add Pilgrimage Spot (Live Globally)',
    saveAndPublishBtn: 'Save & Publish',
    cancelBtn: 'Cancel',
    statusLabels: {
      closed_permanently: 'Permanently Closed',
      renovating: 'Renovating / Partial Closure',
      removed: 'Relocated / Standee Changed',
      no_photo: 'No Photography in Some Areas'
    },
    weekdays: { Mon: 'Mon', Tue: 'Tue', Wed: 'Wed', Thu: 'Thu', Fri: 'Fri', Sat: 'Sat', Sun: 'Sun' },
    basemaps: {
      liberty: 'Rail Detail (Default)',
      pastel: 'Minimal Light',
      gsi: 'GSI Japan',
      satellite: 'Satellite'
    },
    categories: {
      activity: { label: 'Story', plate: 'Story', fullLabel: 'Activity Record & Fes×Live', member: 'Kaho' },
      prep: { label: 'Sehasu', plate: 'Sehasu', fullLabel: 'Se-no de! Hasunosora!', member: 'Kozue' },
      card: { label: 'Cards', plate: 'Cards', fullLabel: 'UR / SR Card Locations', member: 'Ginko' },
      art: { label: 'Art', plate: 'Art', fullLabel: 'Illustrations / Manga / LLdays', member: 'Rurino' },
      video: { label: 'PV / MV', plate: 'PV', fullLabel: 'PVs, MVs & Promo Videos', member: 'Megumi' },
      wxm: { label: 'With×Meets', plate: 'W×M', fullLabel: 'With×Meets Streams', member: 'Hime' },
      seiyuu: { label: 'Cast', plate: 'Cast', fullLabel: 'Cast Visits & Posts', member: 'Sayaka' },
      collab: { label: 'Collab', plate: 'Collab', fullLabel: 'Ishikawa Collabs & Standees', member: 'Tsuzuri' },
      other: { label: 'Other', plate: 'Other', fullLabel: 'Venues / Magazines / Others', member: 'Kosuzu' }
    }
  },
  ko: {
    htmlLang: 'ko',
    pageTitle: '하스노소라 성지순례 지도 · 가나자와',
    searchPlaceholder: '도시, 장소, 일본어명, 카드 검색...',
    searchAria: '성지순례 장소 검색',
    clearSearch: '검색 지우기',
    expandGrid: '목록 펼치기',
    collapseGrid: '목록 접기',
    noSpotsInView: '현재 지도 영역에 일치하는 성지가 없습니다',
    noSpotsHint: (t) => `필터 결과 총 ${t}곳. 지도를 축소하거나 다른 도시로 이동하세요.`,
    clearFilter: '✕ 필터 초기화',
    spotsCount: (n) => `${n}곳`,
    openDays: '휴무일',
    noDayFilter: '전체 (알림 끄기)',
    dayVisit: (d) => `${d}요일 순례`,
    defaultKanazawaHeader: '기본 지역 · 가나자와 9개 구역',
    kanazawaOverview: '가나자와시 전체 (기본)',
    otherCitiesHeader: '다른 도시로 이동',
    mediaManager: '이미지 관리',
    login: '로그인',
    loggedIn: '로그인됨',
    settings: '설정',
    settingsTitle: '환경 설정',
    languageSection: '표시 언어',
    languageHint: '기기 언어를 자동 감지하며 새로고침 없이 즉시 전환됩니다',
    followSystem: (d) => `시스템 언어 (${d})`,
    currentActive: '적용 중',
    basemapSection: '지도 스타일',
    exportProgress: '체크인 기록 JSON 내보내기',
    exportHint: '로컬 방문 및 찜 목록 백업',
    locateMe: '내 위치',
    switchBasemap: '지도 스타일 전환',
    zoomIn: '확대',
    zoomOut: '축소',
    resetNorth: '정북 방향 초기화',
    originalJaName: '일본어 원문명 (검색용)',
    copy: '복사',
    copied: '복사됨',
    locatedIn: '위치: ',
    closedSelectedDay: '선택한 요일 휴무 가능성',
    reservationRequired: '사전 예약 필요',
    closedSuffix: ' 휴무',
    childSpots: (n) => `내부 세부 스팟 (${n})`,
    checkedIn: '방문 완료',
    markCheckIn: '방문 체크',
    googleMapsNav: 'Google 지도 길찾기',
    calibrateCoord: '좌표 보정',
    framing: '구도',
    addPhoto: '사진 추가',
    calibratedTag: '· 보정됨',
    shareCopied: '스팟 공유 링크를 복사했습니다!',
    copyCoords: '좌표 복사',
    nearestSpot: (d) => `가장 가까운 곳 (${d})`,
    useGoogleNav: 'Google 길찾기',
    devBadge: 'DEV',
    editorBadge: '협업자',
    editLogsTab: '수정 로그',
    spotEditHistoryTitle: '장소 수정 기록',
    loadingLogs: '수정 기록을 불러오는 중…',
    emptyLogs: '아직 수정 로그가 없습니다 (사진 편집 및 좌표 보정 시 자동 기록됩니다)',
    emptySpotLogs: '이 장소의 수정 기록이 아직 없습니다',
    googleAutoCalibrate: 'Google 자동 보정',
    mapPickBtn: '지도에서 선택',
    mapPickingBtn: '선택 모드…',
    accountTitle: '계정 및 프로필 설정',
    signInTitle: '로그인하여 순례 기록 동기화',
    nicknameLabel: '닉네임',
    handleLabel: '사용자 ID',
    customAvatarLabel: '프로필 이미지',
    restoreGoogleAvatar: 'Google 기본값 복원',
    uploadAvatarPrompt: '클릭하거나 이미지를 드래그하여 업로드',
    uploadAvatarHint: '자동 정사각형 크롭 후 Web·Android 실시간 동기화',
    uploadingAvatar: '크롭 및 업로드 중…',
    selectBtn: '선택',
    saveProfileBtn: '저장',
    syncBtn: '동기화',
    signOutBtn: '로그아웃',
    syncedTag: '클라우드 동기화됨',
    syncingTag: '동기화 중…',
    applyCollabTitle: '갤러리 협업자 신청',
    applyCollabHint: '승인되면 성지 스팟 사진 업로드 및 수정 권한이 부여됩니다',
    applyCollabPending: '신청이 접수되었습니다. 개발자 승인을 기다려주세요',
    applyCollabRejected: '이전 신청이 반려되었습니다. 다시 신청할 수 있습니다',
    applyNowBtn: '신청하기',
    reapplyBtn: '다시 신청',
    pendingBadge: '심사 중',
    submitBtn: '제출',
    manageCollabBtn: '협업자 관리',
    addSpotBtn: '장소 추가',
    addSpotTitle: '새 성지 장소 추가 (전체 즉시 반영)',
    saveAndPublishBtn: '저장 및 게시',
    cancelBtn: '취소',
    statusLabels: {
      closed_permanently: '폐업 / 영업 종료',
      renovating: '보수 공사 / 일부 휴관',
      removed: '이전 / 패널 변경됨',
      no_photo: '일부 구역 촬영 금지'
    },
    weekdays: { Mon: '월', Tue: '화', Wed: '수', Thu: '목', Fri: '금', Sat: '토', Sun: '일' },
    basemaps: {
      liberty: '철도 상세 (기본)',
      pastel: '심플 라이트',
      gsi: '일본 국토지리원',
      satellite: '위성 지도'
    },
    categories: {
      activity: { label: '활동기록', plate: '활동', fullLabel: '활동기록 & Fes×Live', member: '카호' },
      prep: { label: '세하스', plate: '세하스', fullLabel: '세노데! 하스노소라!', member: '코즈에' },
      card: { label: '카드', plate: '카드', fullLabel: 'UR / SR 카드 배경지', member: '긴코' },
      art: { label: '일러스트', plate: '일러스트', fullLabel: 'flower / 4컷 / LLdays', member: '루리노' },
      video: { label: 'PV / MV', plate: 'PV', fullLabel: 'PV·MV 및 홍보 영상', member: '메구미' },
      wxm: { label: 'With×Meets', plate: 'W×M', fullLabel: 'With×Meets 방송 언급', member: '히메' },
      seiyuu: { label: '성우 방문', plate: '성우', fullLabel: '성우 방문 및 SNS 인증', member: '사야카' },
      collab: { label: '콜라보', plate: '콜라보', fullLabel: '이시카와 콜라보·스탠디', member: '츠즈리' },
      other: { label: '기타 성지', plate: '기타', fullLabel: '라이브 회장 / 잡지 / 기타', member: '코스즈' }
    }
  }
};

export function getSpotTitle(spot: Spot, locale: Locale): string {
  if (locale === 'zh') return spot.nameZh || spot.nameJa;
  return spot.nameJa || spot.nameZh;
}

export function getSpotDescription(spot: Spot, locale: Locale): string {
  if (locale === 'ja' && spot.descriptionJa) return spot.descriptionJa;
  if (locale === 'en' && spot.descriptionEn) return spot.descriptionEn;
  if (locale === 'ko' && spot.descriptionKo) return spot.descriptionKo;
  return spot.description;
}
