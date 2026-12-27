import type { Locale } from '../../i18n/translations';
import type { WeekdayCode } from '../../types';

export interface MobileStrings {
  tabMap: string;
  tabTransit: string;
  tabFavorites: string;
  tabProfile: string;
  wantToGo: string;
  checkedInTab: string;
  emptyFavorites: string;
  emptyCheckedIn: string;
  exploreKanazawa: string;
  spotsInView: (n: number) => string;
  searchResultsCount: (n: number) => string;
  pullUpHint: string;
  collapseList: string;
  kanazawaClosedTitle: string;
  closedOnDayCount: (n: number) => string;
  noClosedSpots: string;
  locateOnMap: string;
  applyMapFilter: string;
  clearMapFilter: string;
  checkinStat: string;
  favoriteStat: string;
  categoryStat: string;
  cloudSynced: string;
  localOffline: string;
  signInSync: string;
  manageAccount: string;
  kanazawaMapCard: string;
  totalSpotsCount: (n: number) => string;
  closedLookupCard: string;
  todayClosedCount: (n: number) => string;
  categoryProgressTitle: string;
  categoryProgressHint: string;
  favoriteAction: string;
  unfavoriteAction: string;
  saveOriginalImage: string;
  downloadingImage: string;
  weekdaysShort: Record<WeekdayCode, string>;
  weekdaysFull: Record<WeekdayCode, string>;
}

const STRINGS: Record<Locale, MobileStrings> = {
  zh: {
    tabMap: '地图',
    tabTransit: '交通',
    tabFavorites: '收藏',
    tabProfile: '我的',
    wantToGo: '想去',
    checkedInTab: '已打卡',
    emptyFavorites: '还没有收藏巡礼点',
    emptyCheckedIn: '还没有打卡记录',
    exploreKanazawa: '去金泽探索',
    spotsInView: (n) => `视野内 ${n} 处圣地`,
    searchResultsCount: (n) => `找到 ${n} 处匹配圣地`,
    pullUpHint: '展开列表',
    collapseList: '收起',
    kanazawaClosedTitle: '金泽定休速查',
    closedOnDayCount: (n) => `该日 ${n} 处休息`,
    noClosedSpots: '当天暂无标注定休的巡礼点',
    locateOnMap: '定位',
    applyMapFilter: '在地图标红',
    clearMapFilter: '取消地图标红',
    checkinStat: '打卡',
    favoriteStat: '想去',
    categoryStat: '分类',
    cloudSynced: '云端账号已同步',
    localOffline: '本地离线档案',
    signInSync: '登录云端同步',
    manageAccount: '管理账号',
    kanazawaMapCard: '金泽巡礼地图',
    totalSpotsCount: (n) => `共 ${n} 处圣地`,
    closedLookupCard: '定休速查',
    todayClosedCount: (n) => `今日 ${n} 家休息`,
    categoryProgressTitle: '分类打卡进度',
    categoryProgressHint: '点击任意分类可在地图筛选对应点位',
    favoriteAction: '收藏',
    unfavoriteAction: '取消收藏',
    saveOriginalImage: '保存 / 查看高清原图',
    downloadingImage: '正在保存...',
    weekdaysShort: {
      Mon: '周一',
      Tue: '周二',
      Wed: '周三',
      Thu: '周四',
      Fri: '周五',
      Sat: '周六',
      Sun: '周日'
    },
    weekdaysFull: {
      Mon: '周一',
      Tue: '周二',
      Wed: '周三',
      Thu: '周四',
      Fri: '周五',
      Sat: '周六',
      Sun: '周日'
    }
  },
  ja: {
    tabMap: 'マップ',
    tabTransit: '交通',
    tabFavorites: 'お気に入り',
    tabProfile: 'マイページ',
    wantToGo: '行きたい',
    checkedInTab: '巡礼済み',
    emptyFavorites: 'お気に入りの聖地はまだありません',
    emptyCheckedIn: '巡礼済みのスポットはまだありません',
    exploreKanazawa: '金沢マップへ',
    spotsInView: (n) => `表示エリア内 ${n} 件`,
    searchResultsCount: (n) => `${n} 件のスポットが見つかりました`,
    pullUpHint: '一覧を開く',
    collapseList: '閉じる',
    kanazawaClosedTitle: '金沢 定休日チェック',
    closedOnDayCount: (n) => `休業 ${n} 件`,
    noClosedSpots: 'この曜日に定休日のスポットはありません',
    locateOnMap: '地図へ',
    applyMapFilter: '地図に反映',
    clearMapFilter: '絞り込み解除',
    checkinStat: '巡礼',
    favoriteStat: 'お気に入り',
    categoryStat: 'カテゴリ',
    cloudSynced: 'クラウド同期済み',
    localOffline: 'ローカル保存中',
    signInSync: 'ログインして同期',
    manageAccount: 'アカウント管理',
    kanazawaMapCard: '金沢巡礼マップ',
    totalSpotsCount: (n) => `全 ${n} スポット`,
    closedLookupCard: '定休日チェック',
    todayClosedCount: (n) => `本日 ${n} 件休業`,
    categoryProgressTitle: 'カテゴリ別巡礼進捗',
    categoryProgressHint: 'カテゴリをタップして地図で絞り込み',
    favoriteAction: 'お気に入りに追加',
    unfavoriteAction: 'お気に入りを解除',
    saveOriginalImage: '高画質画像を保存 / 開く',
    downloadingImage: '保存中...',
    weekdaysShort: {
      Mon: '月',
      Tue: '火',
      Wed: '水',
      Thu: '木',
      Fri: '金',
      Sat: '土',
      Sun: '日'
    },
    weekdaysFull: {
      Mon: '月曜',
      Tue: '火曜',
      Wed: '水曜',
      Thu: '木曜',
      Fri: '金曜',
      Sat: '土曜',
      Sun: '日曜'
    }
  },
  en: {
    tabMap: 'Map',
    tabTransit: 'Transit',
    tabFavorites: 'Saved',
    tabProfile: 'Profile',
    wantToGo: 'Want to Go',
    checkedInTab: 'Visited',
    emptyFavorites: 'No saved pilgrimage spots yet',
    emptyCheckedIn: 'No check-ins recorded yet',
    exploreKanazawa: 'Explore Kanazawa',
    spotsInView: (n) => `${n} spots in view`,
    searchResultsCount: (n) => `${n} matching spots`,
    pullUpHint: 'Expand',
    collapseList: 'Collapse',
    kanazawaClosedTitle: 'Kanazawa Closed Days',
    closedOnDayCount: (n) => `${n} closed`,
    noClosedSpots: 'No spots listed as closed on this day',
    locateOnMap: 'Locate',
    applyMapFilter: 'Highlight on map',
    clearMapFilter: 'Clear map highlight',
    checkinStat: 'Visited',
    favoriteStat: 'Saved',
    categoryStat: 'Categories',
    cloudSynced: 'Cloud synced',
    localOffline: 'Local offline profile',
    signInSync: 'Sign in to sync',
    manageAccount: 'Account',
    kanazawaMapCard: 'Kanazawa Map',
    totalSpotsCount: (n) => `${n} total spots`,
    closedLookupCard: 'Closed Days',
    todayClosedCount: (n) => `${n} closed today`,
    categoryProgressTitle: 'Progress by Category',
    categoryProgressHint: 'Tap any category to filter on the map',
    favoriteAction: 'Save to Favorites',
    unfavoriteAction: 'Remove from Favorites',
    saveOriginalImage: 'Save / Open HD Image',
    downloadingImage: 'Saving...',
    weekdaysShort: {
      Mon: 'Mon',
      Tue: 'Tue',
      Wed: 'Wed',
      Thu: 'Thu',
      Fri: 'Fri',
      Sat: 'Sat',
      Sun: 'Sun'
    },
    weekdaysFull: {
      Mon: 'Monday',
      Tue: 'Tuesday',
      Wed: 'Wednesday',
      Thu: 'Thursday',
      Fri: 'Friday',
      Sat: 'Saturday',
      Sun: 'Sunday'
    }
  },
  ko: {
    tabMap: '지도',
    tabTransit: '교통',
    tabFavorites: '즐겨찾기',
    tabProfile: '내 정보',
    wantToGo: '가고 싶은 곳',
    checkedInTab: '방문 완료',
    emptyFavorites: '저장된 성지가 아직 없습니다',
    emptyCheckedIn: '방문 기록이 아직 없습니다',
    exploreKanazawa: '가나자와 탐색',
    spotsInView: (n) => `화면 내 성지 ${n}곳`,
    searchResultsCount: (n) => `검색 결과 ${n}곳`,
    pullUpHint: '목록 열기',
    collapseList: '접기',
    kanazawaClosedTitle: '가나자와 휴무일 확인',
    closedOnDayCount: (n) => `${n}곳 휴무`,
    noClosedSpots: '해당 요일에 휴무로 표시된 장소가 없습니다',
    locateOnMap: '위치',
    applyMapFilter: '지도에 표시',
    clearMapFilter: '지도 표시 해제',
    checkinStat: '방문',
    favoriteStat: '즐겨찾기',
    categoryStat: '카테고리',
    cloudSynced: '클라우드 동기화됨',
    localOffline: '로컬 오프라인 프로필',
    signInSync: '로그인 및 동기화',
    manageAccount: '계정 관리',
    kanazawaMapCard: '가나자와 성지 지도',
    totalSpotsCount: (n) => `총 ${n}곳`,
    closedLookupCard: '휴무일 확인',
    todayClosedCount: (n) => `오늘 ${n}곳 휴무`,
    categoryProgressTitle: '카테고리별 진행률',
    categoryProgressHint: '카테고리를 눌러 지도에서 필터링하세요',
    favoriteAction: '즐겨찾기 추가',
    unfavoriteAction: '즐겨찾기 해제',
    saveOriginalImage: '원본 고화질 저장 / 열기',
    downloadingImage: '저장 중...',
    weekdaysShort: {
      Mon: '월',
      Tue: '화',
      Wed: '수',
      Thu: '목',
      Fri: '금',
      Sat: '토',
      Sun: '일'
    },
    weekdaysFull: {
      Mon: '월요일',
      Tue: '화요일',
      Wed: '수요일',
      Thu: '목요일',
      Fri: '금요일',
      Sat: '토요일',
      Sun: '일요일'
    }
  }
};

export function getMobileStrings(locale: Locale): MobileStrings {
  return STRINGS[locale] ?? STRINGS.zh;
}

export function getTodayWeekdayCode(): WeekdayCode {
  const day = new Date().getDay();
  const map: WeekdayCode[] = ['Sun', 'Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat'];
  return map[day] ?? 'Mon';
}
