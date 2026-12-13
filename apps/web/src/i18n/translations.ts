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
