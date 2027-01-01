import type { Locale } from './translations';

export interface RitualStrings {
  // Route planner
  routeDialogLabel: string;
  routeTitle: string;
  routeStartGps: string;
  routeStartStation: string;
  routeSummary: (startLabel: string, count: number, dist: string, time: string) => string;
  routeTimeHoursMins: (h: number, m: number) => string;
  routeTimeMins: (m: number) => string;
  routeFromStationBtn: string;
  routeFromGpsBtn: string;
  routeRequestGpsBtn: string;
  routeClosedWarning: (weekdayFull: string, count: number) => string;
  routeStatusClosed: string;
  routeStatusRestDay: string;
  routeLegHint: (dist: string, mins: number) => string;
  routeOpenMapsBtn: (overNine: boolean) => string;
  routeCloseLabel: string;
  routePlanCta: string;
  routeAlgoDirect: string;
  routeAlgoHeldKarp: string;
  routeAlgoTwoOpt: string;

  // Stamps & wall
  stampWallTitle: string;
  stampWallSubAdmin: string;
  stampWallSubUser: string;
  stampUnlockedHeading: (title: string) => string;
  stampSaveBtn: string;
  stampLockedLabel: string;
  stampNames: Record<string, string>;
  stampTitles: Record<string, string>;

  // Check-in journal bar
  journalVisitedFallback: string;
  journalEmptyHint: string;
  journalEditBtn: string;
  journalWriteBtn: string;
  journalPlaceholder: string;
  journalSaveBtn: string;

  // Footprint poster canvas
  posterDefaultNick: string;
  posterSubtitle: string;
  posterStatChecked: string;
  posterStatRate: string;
  posterStatCats: string;
  posterSectionCats: string;
  posterSectionFootprints: string;
  posterEmptyFootprints: string;
  posterFooterBrand: string;
  posterModalTitle: string;
  posterSaveBtn: string;
}

const RITUAL_STRINGS: Record<Locale, RitualStrings> = {
  zh: {
    routeDialogLabel: '巡礼路线智能规划',
    routeTitle: '巡礼路线规划',
    routeStartGps: '当前 GPS 位置',
    routeStartStation: '金泽站（鼓门）',
    routeSummary: (s, c, d, t) => `起点：${s} · 共 ${c} 站 · ${d}（步行${t}）`,
    routeTimeHoursMins: (h, m) => `约 ${h} 小时 ${m} 分`,
    routeTimeMins: (m) => `约 ${m} 分钟`,
    routeFromStationBtn: '从金泽站出发',
    routeFromGpsBtn: '从当前位置出发',
    routeRequestGpsBtn: '获取定位作为起点',
    routeClosedWarning: (w, c) => `今日（${w}）路线中有 ${c} 处地点标注定休，请注意避开。`,
    routeStatusClosed: '已停业',
    routeStatusRestDay: '今日定休',
    routeLegHint: (d, m) => `距上一站 ${d} · 步行约 ${m} 分`,
    routeOpenMapsBtn: (overNine) =>
      `在 Google 地图打开多点步行路线${overNine ? '（前 9 站）' : ''}`,
    routeCloseLabel: '关闭',
    routePlanCta: '智能顺路规划',
    routeAlgoDirect: '直达',
    routeAlgoHeldKarp: '精确最优 (Held-Karp)',
    routeAlgoTwoOpt: '2-Opt 局部最优',

    stampWallTitle: '金泽限定纪念章墙',
    stampWallSubAdmin: '实地 200m 打卡解锁 · 开发者可点击任意章预览',
    stampWallSubUser: '实地抵达 200m 内定位或打卡自动点亮',
    stampUnlockedHeading: (t) => `解锁「${t}」纪念章！`,
    stampSaveBtn: '收进护照印章墙',
    stampLockedLabel: '未解锁',
    stampNames: {
      utatsuyama: '卯辰山见晴台',
      tsuzumi: '金泽站·鼓门',
      kenrokuen: '兼六园',
      higashi: '东茶屋街',
      omicho: '近江町市场'
    },
    stampTitles: {
      utatsuyama: '展望 · 卯辰山',
      tsuzumi: '始点 · 鼓門',
      kenrokuen: '庭園 · 兼六園',
      higashi: '茶屋 · ひがし',
      omicho: '市場 · 近江町'
    },

    journalVisitedFallback: '已巡礼',
    journalEmptyHint: '留下一句巡礼足迹日记…',
    journalEditBtn: '编辑',
    journalWriteBtn: '写日记',
    journalPlaceholder: '记录这一刻的天气、心情或机位心得…',
    journalSaveBtn: '保存',

    posterDefaultNick: '莲之空旅人',
    posterSubtitle: '金泽莲之空圣地巡礼足迹',
    posterStatChecked: '已打卡圣地',
    posterStatRate: '全库制霸率',
    posterStatCats: '点亮分类',
    posterSectionCats: '分类打卡进度',
    posterSectionFootprints: '已打卡圣地足迹',
    posterEmptyFootprints: '金泽圣地巡礼即将启程 ✨',
    posterFooterBrand: 'Hasutabi · 莲之空圣地巡礼地图',
    posterModalTitle: 'Hasutabi 金泽巡礼足迹海报',
    posterSaveBtn: '保存海报图片 · 分享足迹'
  },

  ja: {
    routeDialogLabel: '巡礼ルート自動プラン',
    routeTitle: '巡礼ルート計画',
    routeStartGps: '現在地 (GPS)',
    routeStartStation: '金沢駅（鼓門）',
    routeSummary: (s, c, d, t) => `出発：${s} · 全 ${c} 箇所 · ${d}（徒歩${t}）`,
    routeTimeHoursMins: (h, m) => `約 ${h} 時間 ${m} 分`,
    routeTimeMins: (m) => `約 ${m} 分`,
    routeFromStationBtn: '金沢駅から出発',
    routeFromGpsBtn: '現在地から出発',
    routeRequestGpsBtn: '現在地を取得して出発',
    routeClosedWarning: (w, c) => `本日（${w}）はルート内に定休日が ${c} 箇所あります。ご注意ください。`,
    routeStatusClosed: '閉店',
    routeStatusRestDay: '本日定休',
    routeLegHint: (d, m) => `前の地点から ${d} · 徒歩約 ${m} 分`,
    routeOpenMapsBtn: (overNine) =>
      `Google マップで徒歩ルートを開く${overNine ? '（先頭9箇所）' : ''}`,
    routeCloseLabel: '閉じる',
    routePlanCta: 'ルート自動作成',
    routeAlgoDirect: '直行',
    routeAlgoHeldKarp: '厳密最適 (Held-Karp)',
    routeAlgoTwoOpt: '2-Opt 近似最適',

    stampWallTitle: '金沢限定スタンプ帳',
    stampWallSubAdmin: '現地200m以内で解禁 · 開発者はタップでプレビュー可',
    stampWallSubUser: '現地200m以内で位置情報取得またはチェックインで解禁',
    stampUnlockedHeading: (t) => `「${t}」スタンプを獲得！`,
    stampSaveBtn: 'スタンプ帳にしまう',
    stampLockedLabel: '未獲得',
    stampNames: {
      utatsuyama: '卯辰山見晴らし台',
      tsuzumi: '金沢駅・鼓門',
      kenrokuen: '兼六園',
      higashi: 'ひがし茶屋街',
      omicho: '近江町市場'
    },
    stampTitles: {
      utatsuyama: '展望 · 卯辰山',
      tsuzumi: '始点 · 鼓門',
      kenrokuen: '庭園 · 兼六園',
      higashi: '茶屋 · ひがし',
      omicho: '市場 · 近江町'
    },

    journalVisitedFallback: '訪問済',
    journalEmptyHint: '巡礼のひとことメモを残す…',
    journalEditBtn: '編集',
    journalWriteBtn: 'メモを書く',
    journalPlaceholder: '天気や感想、撮影アングルのメモなど…',
    journalSaveBtn: '保存',

    posterDefaultNick: '蓮ノ空の旅人',
    posterSubtitle: '金沢 蓮ノ空 聖地巡礼の足跡',
    posterStatChecked: '訪問済み',
    posterStatRate: '制覇率',
    posterStatCats: '解放カテゴリ',
    posterSectionCats: 'カテゴリ別進捗',
    posterSectionFootprints: '訪問した聖地',
    posterEmptyFootprints: '金沢巡礼の旅がもうすぐ始まります ✨',
    posterFooterBrand: 'Hasutabi · 蓮ノ空 聖地巡礼マップ',
    posterModalTitle: 'Hasutabi 金沢巡礼ポスター',
    posterSaveBtn: 'ポスター画像を保存してシェア'
  },

  en: {
    routeDialogLabel: 'Smart Pilgrimage Route Planner',
    routeTitle: 'Route Planner',
    routeStartGps: 'Current GPS',
    routeStartStation: 'Kanazawa Sta.',
    routeSummary: (s, c, d, t) => `Start: ${s} · ${c} stops · ${d} (walk ${t})`,
    routeTimeHoursMins: (h, m) => `~${h}h ${m}m`,
    routeTimeMins: (m) => `~${m} min`,
    routeFromStationBtn: 'Start at Kanazawa Sta.',
    routeFromGpsBtn: 'Start at My Location',
    routeRequestGpsBtn: 'Use My GPS Location',
    routeClosedWarning: (w, c) =>
      `${c} spot(s) on this route may be closed today (${w}).`,
    routeStatusClosed: 'Closed',
    routeStatusRestDay: 'Closed Today',
    routeLegHint: (d, m) => `${d} from prev · ~${m} min walk`,
    routeOpenMapsBtn: (overNine) =>
      `Open Walking Route in Google Maps${overNine ? ' (First 9)' : ''}`,
    routeCloseLabel: 'Close',
    routePlanCta: 'Plan Route',
    routeAlgoDirect: 'Direct',
    routeAlgoHeldKarp: 'Exact Optimal (Held-Karp)',
    routeAlgoTwoOpt: '2-Opt Optimized',

    stampWallTitle: 'Kanazawa Landmark Stamps',
    stampWallSubAdmin: 'Unlock within 200m · Dev preview enabled',
    stampWallSubUser: 'Auto-unlocks within 200m on site or on check-in',
    stampUnlockedHeading: (t) => `Unlocked "${t}" Stamp!`,
    stampSaveBtn: 'Keep in Passport',
    stampLockedLabel: 'Locked',
    stampNames: {
      utatsuyama: 'Utatsuyama Lookout',
      tsuzumi: 'Tsuzumi-mon Gate',
      kenrokuen: 'Kenroku-en Garden',
      higashi: 'Higashi Chaya',
      omicho: 'Omicho Market'
    },
    stampTitles: {
      utatsuyama: 'View · Utatsuyama',
      tsuzumi: 'Gate · Tsuzumi-mon',
      kenrokuen: 'Garden · Kenroku-en',
      higashi: 'District · Higashi',
      omicho: 'Market · Omicho'
    },

    journalVisitedFallback: 'Visited',
    journalEmptyHint: 'Add a quick pilgrimage journal note…',
    journalEditBtn: 'Edit',
    journalWriteBtn: 'Journal',
    journalPlaceholder: 'Weather, mood, or camera angle notes…',
    journalSaveBtn: 'Save',

    posterDefaultNick: 'Hasunosora Traveler',
    posterSubtitle: 'Kanazawa Hasunosora Pilgrimage Log',
    posterStatChecked: 'Visited',
    posterStatRate: 'Completion',
    posterStatCats: 'Categories',
    posterSectionCats: 'Category Progress',
    posterSectionFootprints: 'Visited Spots',
    posterEmptyFootprints: 'Your Kanazawa pilgrimage begins soon ✨',
    posterFooterBrand: 'Hasutabi · Hasunosora Pilgrimage Map',
    posterModalTitle: 'Hasutabi Kanazawa Footprint Poster',
    posterSaveBtn: 'Save Poster Image · Share'
  },

  ko: {
    routeDialogLabel: '성지순례 스마트 동선 계획',
    routeTitle: '순례 동선 계획',
    routeStartGps: '현재 위치 (GPS)',
    routeStartStation: '가나자와역 (쓰즈미몬)',
    routeSummary: (s, c, d, t) => `출발: ${s} · 총 ${c}곳 · ${d} (도보 ${t})`,
    routeTimeHoursMins: (h, m) => `약 ${h}시간 ${m}분`,
    routeTimeMins: (m) => `약 ${m}분`,
    routeFromStationBtn: '가나자와역 출발',
    routeFromGpsBtn: '현재 위치 출발',
    routeRequestGpsBtn: '현재 위치로 출발',
    routeClosedWarning: (w, c) =>
      `오늘(${w}) 경로에 정기 휴무 스팟이 ${c}곳 있습니다. 일정에 유의하세요.`,
    routeStatusClosed: '폐업',
    routeStatusRestDay: '오늘 휴무',
    routeLegHint: (d, m) => `이전 지점에서 ${d} · 도보 약 ${m}분`,
    routeOpenMapsBtn: (overNine) =>
      `Google 지도에서 도보 경로 열기${overNine ? ' (상위 9곳)' : ''}`,
    routeCloseLabel: '닫기',
    routePlanCta: '동선 자동 계획',
    routeAlgoDirect: '직행',
    routeAlgoHeldKarp: '정확 최적 (Held-Karp)',
    routeAlgoTwoOpt: '2-Opt 최적화',

    stampWallTitle: '가나자와 한정 스탬프북',
    stampWallSubAdmin: '현지 200m 내 해금 · 개발자 미리보기 가능',
    stampWallSubUser: '현지 200m 이내 위치 확인 또는 체크인 시 자동 해금',
    stampUnlockedHeading: (t) => `「${t}」 스탬프 획득!`,
    stampSaveBtn: '스탬프북에 보관',
    stampLockedLabel: '미획득',
    stampNames: {
      utatsuyama: '우타쓰야마 전망대',
      tsuzumi: '가나자와역 쓰즈미몬',
      kenrokuen: '겐로쿠엔',
      higashi: '히가시차야 거리',
      omicho: '오미초 시장'
    },
    stampTitles: {
      utatsuyama: '전망 · 우타쓰야마',
      tsuzumi: '시작 · 쓰즈미몬',
      kenrokuen: '정원 · 겐로쿠엔',
      higashi: '찻집 · 히가시',
      omicho: '시장 · 오미초'
    },

    journalVisitedFallback: '방문함',
    journalEmptyHint: '성지순례 한 줄 일기를 남겨보세요…',
    journalEditBtn: '수정',
    journalWriteBtn: '일기 쓰기',
    journalPlaceholder: '날씨, 기분, 촬영 포인트 메모…',
    journalSaveBtn: '저장',

    posterDefaultNick: '하스노소라 여행자',
    posterSubtitle: '가나자와 하스노소라 성지순례 발자취',
    posterStatChecked: '방문 완료',
    posterStatRate: '달성률',
    posterStatCats: '해금 분류',
    posterSectionCats: '분류별 진행률',
    posterSectionFootprints: '방문한 성지',
    posterEmptyFootprints: '가나자와 성지순례가 곧 시작됩니다 ✨',
    posterFooterBrand: 'Hasutabi · 하스노소라 성지순례 지도',
    posterModalTitle: 'Hasutabi 가나자와 순례 포스터',
    posterSaveBtn: '포스터 이미지 저장 · 공유'
  }
};

export function getRitualStrings(locale: Locale): RitualStrings {
  return RITUAL_STRINGS[locale] ?? RITUAL_STRINGS.zh;
}

export function formatRouteAlgorithmLabel(raw: string, locale: Locale): string {
  const rs = getRitualStrings(locale);
  if (raw.includes('Held-Karp')) return rs.routeAlgoHeldKarp;
  if (raw.includes('2-Opt')) return rs.routeAlgoTwoOpt;
  if (raw === 'Empty') return '';
  return rs.routeAlgoDirect;
}
