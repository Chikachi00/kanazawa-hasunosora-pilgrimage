import type { Locale } from './translations';

export type TransitPassFilter = 'ALL' | 'JR_HOKURIKU' | 'KANAZAWA_1DAY';
export type TransitCoverage = 'FREE' | 'WARN' | 'PAID';

export interface TransitRouteItem {
  id: string;
  sectionTitle?: string;
  isRail: boolean;
  title: string;
  subtitle: string;
  duration: string;
  frequency: string;
  platform: string;
  description: string;
  warning?: string;
  jrCoverage: TransitCoverage;
  bus1dCoverage: TransitCoverage;
  tagAll: string;
  tagJr: string;
  tagBus1d: string;
  defaultOrigin: string;
  destination: string;
  preferUserOrigin?: boolean;
  officialUrl: string;
}

export interface KanazawaQuickDest {
  name: string;
  stopHint: string;
  jrRec: string;
  normalRec: string;
  jrFree: boolean;
  mapDestination: string;
}

export interface TransitStrings {
  pageTitle: string;
  pageSubtitle: string;
  coverageMapBtn: string;
  quickDestBtn: string;
  passAll: string;
  passJr: string;
  passBus1d: string;
  segments: [string, string, string];
  jrOverviewTitle: string;
  bus1dOverviewTitle: string;
  jrRules: [string, string, string];
  bus1dRules: [string, string, string];
  onlyCoveredLabel: string;
  emptyCoveredTitle: string;
  emptyCoveredDesc: string;
  specDuration: string;
  specFrequency: string;
  specPlatform: string;
  liveScheduleBtn: string;
  officialTimetableBtn: string;
  kanazawaBusTip: string;
  destSheetTitle: string;
  destSheetSubJr: string;
  destSheetSubBus1d: string;
  destSheetSubAll: string;
  destRecTitle: string;
  destBadgeJrFree: string;
  destBadgeJrPaid: string;
  destBadgeNormalJr: string;
  destBadgeNormalHokutetsu: string;
  openGoogleNextBusBtn: string;
  closeLabel: string;
  lightboxTitle: string;
  lightboxAlt: string;
  lightboxCloseLabel: string;
  lightboxMoreLabel: string;
  lightboxHint: string;
  lightboxSaveBtn: string;
  cancelLabel: string;
  railRoutes: TransitRouteItem[];
  kanazawaBusRoutes: TransitRouteItem[];
  kagaNotoRoutes: TransitRouteItem[];
  quickDests: KanazawaQuickDest[];
}

const TRANSIT_STRINGS: Record<Locale, TransitStrings> = {
  zh: {
    pageTitle: '北陆交通',
    pageSubtitle: '金泽 · 加贺 · 能登 巡礼速查',
    coverageMapBtn: '覆盖图',
    quickDestBtn: '去哪怎么坐',
    passAll: '全部交通',
    passJr: 'JR 4日券 · ¥7,000',
    passBus1d: '金泽 1日券 · ¥800',
    segments: ['城际铁路', '金泽巴士', '加贺・能登'],
    jrOverviewTitle: 'JR-WEST 北陆地区铁路周游券（4日）',
    bus1dOverviewTitle: '金泽市内巴士 1 日自由乘车券',
    jrRules: [
      '覆盖：北陆新干线（敦贺–黑部宇奈月温泉）自由席、JR 七尾线、西日本 JR 巴士金泽市内线。',
      '注意：七尾线经 IR 石川铁道（金泽–津幡）仅限直通过路，中途不可下车。',
      '不含：北铁巴士（城下町周游/普通线）、加贺 CANBUS、能登巴士及新干线指定席。'
    ],
    bus1dRules: [
      '覆盖：城下町周游巴士（右/左回）、Flat Bus、市内指定区北铁普通线及西日本 JR 巴士。',
      '附带：出示当日券享 21 世纪美术馆等 27 处文化设施门票折扣，坐 4 趟即回本。',
      '不含：JR 城际铁路、加贺 CANBUS 及能登长途巴士。'
    ],
    onlyCoveredLabel: '仅显示当前周游券可用线路',
    emptyCoveredTitle: '当前分类下没有该周游券覆盖线路',
    emptyCoveredDesc: '可关闭上方「仅显示可用线路」查看自费接驳方式',
    specDuration: '耗时',
    specFrequency: '频次',
    specPlatform: '站台',
    liveScheduleBtn: '实时班次',
    officialTimetableBtn: '官方时刻表',
    kanazawaBusTip:
      '选车建议：持有 JR 北陆 4 日券时，金泽市内优先走东口 4・5 号站台（西日本 JR 巴士）免费乘车；若当天需高频跑茶屋街、石引或大野港，再补一张 ¥800 一日券。',
    destSheetTitle: '从金泽站出发 · 去哪怎么坐',
    destSheetSubJr: '当前已选 JR 北陆 4 日券：优先推荐免费站台',
    destSheetSubBus1d: '当前已选金泽巴士 1 日券：全市内巴士直乘',
    destSheetSubAll: '点选金泽核心片区，立刻看站台与省钱建议',
    destRecTitle: '推荐乘车方案',
    destBadgeJrFree: 'JR 券可免费坐',
    destBadgeJrPaid: 'JR 券不含 · 需坐北铁',
    destBadgeNormalJr: '支持 JR 券 / 1日券',
    destBadgeNormalHokutetsu: '北铁线路',
    openGoogleNextBusBtn: '打开 Google 地图查下一班',
    closeLabel: '关闭',
    lightboxTitle: 'JR 北陆 4 日券适用区域图',
    lightboxAlt: 'JR 北陆 4 日券适用区域覆盖图',
    lightboxCloseLabel: '关闭覆盖图',
    lightboxMoreLabel: '更多操作',
    lightboxHint: '双指缩放 · 双击放大 · 长按保存图片',
    lightboxSaveBtn: '保存高清覆盖图到本地',
    cancelLabel: '取消',
    railRoutes: [
      {
        id: 'rail-kaga',
        sectionTitle: '金泽 — 加贺 / 小松 / 福井方向',
        isRail: true,
        title: '金泽 → 加贺温泉 · 芦原温泉',
        subtitle: '北陆新干线（つるぎ / はくたか · 自由席）',
        duration: '约 25 分钟',
        frequency: '每小时 1–2 班',
        platform: '新干线 11–14 站台',
        description: '前往加贺温泉、山代/山中温泉、汤之国之森、月兔之里及吉崎渚公园最快线路。',
        warning: '2024 年后旧在来线已改为 IR 石川铁道，不适用 JR 4日券；请直接刷 Pass 乘新干线自由席。',
        jrCoverage: 'FREE',
        bus1dCoverage: 'PAID',
        tagAll: 'JR 4日券 自由席',
        tagJr: 'JR 券免费',
        tagBus1d: '1日券不含',
        defaultOrigin: 'Kanazawa Station, Ishikawa, Japan',
        destination: 'Kagaonsen Station, Ishikawa, Japan',
        officialUrl: 'https://www.westjr.co.jp/global/sc/ticket/pass/hokuriku/'
      },
      {
        id: 'rail-noto',
        sectionTitle: '金泽 — 能登方向',
        isRail: true,
        title: '金泽 → 羽咋 · 七尾 · 和仓温泉',
        subtitle: 'JR 七尾线（特急 能登かがり火 / 普通）',
        duration: '约 60–65 分钟',
        frequency: '每小时 1–2 班',
        platform: '在来线 3–6 号（看屏）',
        description: '前往羽咋、七尾与和仓温泉的铁路干线；去增穗浦海岸可在羽咋站换乘能登巴士。',
        warning: '金泽–津幡段借道 IR 石川铁道：JR 4日券仅限直通过路，中途下车将整段失效。',
        jrCoverage: 'WARN',
        bus1dCoverage: 'PAID',
        tagAll: 'JR 券过路可用',
        tagJr: '过路免费',
        tagBus1d: '1日券不含',
        defaultOrigin: 'Kanazawa Station, Ishikawa, Japan',
        destination: 'Wakuraonsen Station, Ishikawa, Japan',
        officialUrl: 'https://www.westjr.co.jp/global/sc/ticket/pass/hokuriku/'
      }
    ],
    kanazawaBusRoutes: [
      {
        id: 'bus-west-jr',
        sectionTitle: 'JR 北陆 4 日券可免费搭乘',
        isRail: false,
        title: '西日本 JR 巴士（金泽市内线）',
        subtitle: 'JR 巴士普通路线 · 支持 Suica / ICOCA',
        duration: '东茶屋街 10 分',
        frequency: '15–30 分/班',
        platform: '东口 4・5 号（多为5号）',
        description: '经停近江町市场（武藏ヶ辻）、桥场町（东茶屋街/卯辰山脚）、兼六园下·金泽城；下车出示 JR Pass 即可。',
        jrCoverage: 'FREE',
        bus1dCoverage: 'FREE',
        tagAll: 'JR / 1日券通用',
        tagJr: 'JR 券免费',
        tagBus1d: '1日券免费',
        defaultOrigin: 'Kanazawa Station, Ishikawa, Japan',
        destination: 'Higashi Chaya District, Kanazawa, Japan',
        preferUserOrigin: true,
        officialUrl: 'https://www.nishinihonjrbus.co.jp/route/kanazawa/'
      },
      {
        id: 'bus-loop',
        sectionTitle: '北铁巴士系（JR 券不含 · 适用 ¥800 一日券）',
        isRail: false,
        title: '城下町金泽周游巴士（RL / LL）',
        subtitle: '北陆铁道市区观光环线',
        duration: '环线约 45 分',
        frequency: '右 15 / 左 20 分',
        platform: '东口 7 号站台',
        description: '串联近江町市场、东茶屋街、兼六园、21 世纪美术馆与西茶屋街，约 8:30–18:00 运营。支持交通 IC 与信用卡拍卡。',
        jrCoverage: 'PAID',
        bus1dCoverage: 'FREE',
        tagAll: '1日券免费',
        tagJr: 'JR 券不含',
        tagBus1d: '1日券免费',
        defaultOrigin: 'Kanazawa Station, Ishikawa, Japan',
        destination: 'Kenroku-en, Kanazawa, Japan',
        preferUserOrigin: true,
        officialUrl: 'http://www.hokutetsu.co.jp/tourism-bus/castle-town'
      },
      {
        id: 'bus-hokutetsu-local',
        isRail: false,
        title: '北铁普通路线 & 金泽 Flat Bus',
        subtitle: '覆盖石引、卯辰山、大野港等城外机位',
        duration: '15–35 分钟',
        frequency: '按线路实时查',
        platform: '东口 1–11 / 西口',
        description: '前往石引图书馆、卯辰山周边、金泽港邮轮码头等非环线圣地的主力公交。',
        warning: '部分普通北铁巴士不支持 Suica / ICOCA，建议备好信用卡拍卡、¥800 一日券或零钱。',
        jrCoverage: 'PAID',
        bus1dCoverage: 'FREE',
        tagAll: '指定区 1日券免费',
        tagJr: 'JR 券不含',
        tagBus1d: '指定区免费',
        defaultOrigin: 'Kanazawa Station, Ishikawa, Japan',
        destination: 'Ishikawa Prefectural Library, Kanazawa, Japan',
        preferUserOrigin: true,
        officialUrl: 'http://www.hokutetsu.co.jp/route-bus'
      }
    ],
    kagaNotoRoutes: [
      {
        id: 'bus-canbus',
        sectionTitle: '加贺温泉区（JR 加贺温泉站发车）',
        isRail: false,
        title: '加贺周游巴士 CANBUS',
        subtitle: '山回线（山代/山中/汤之国）· 海回线（片山津/月兔之里）',
        duration: '单圈 60–90 分',
        frequency: '约 1 小时/班',
        platform: '加贺温泉站前',
        description: '约 8:30–18:00 运行，需另购 CANBUS 1日/2日券，覆盖加贺主要温泉街与圣地。',
        warning: '班次较稀疏，下车逛点前务必先确认好回程发车时刻。',
        jrCoverage: 'PAID',
        bus1dCoverage: 'PAID',
        tagAll: '另购 CANBUS 券',
        tagJr: 'JR 券不含',
        tagBus1d: '金泽券不含',
        defaultOrigin: 'Kagaonsen Station, Ishikawa, Japan',
        destination: 'Yamashiro Onsen, Kaga, Ishikawa, Japan',
        officialUrl: 'https://www.kaga-canbus.jp/'
      },
      {
        id: 'bus-noto',
        sectionTitle: '能登半岛接驳',
        isRail: false,
        title: '北铁能登巴士（羽咋 / 七尾方向）',
        subtitle: '增穗浦海岸（世界最长长椅）及沿岸路线',
        duration: '羽咋出发 50 分',
        frequency: '每日数班',
        platform: '羽咋 / 七尾站前',
        description: '能登地区农村班次较少，建议出发前直接通过 Google 地图确认当日往返班次。',
        jrCoverage: 'PAID',
        bus1dCoverage: 'PAID',
        tagAll: '单独购票',
        tagJr: 'JR 券不含',
        tagBus1d: '金泽券不含',
        defaultOrigin: 'Hakui Station, Ishikawa, Japan',
        destination: "World's Longest Bench, Shika, Ishikawa, Japan",
        officialUrl: 'http://www.hokutetsu.co.jp/route-bus'
      }
    ],
    quickDests: [
      {
        name: '东茶屋街 · 卯辰山',
        stopHint: '桥场町下车',
        jrRec: '优先东口 4・5 号站台「西日本 JR 巴士」→ 桥场町（JR 4日券免费，约 10 分钟）。去卯辰山见晴台可下车步行上山，或按实时导航换乘上山巴士。',
        normalRec: '东口 7 号站台「城下町周游巴士（右回 RL）」→ 桥场町（约 10 分钟，每 15 分一班，支持 Suica / 1日券）。',
        jrFree: true,
        mapDestination: 'Higashi Chaya District, Kanazawa, Japan'
      },
      {
        name: '兼六园 · 21世纪美术馆',
        stopHint: '兼六园下 / 广坂',
        jrRec: '东口 5 号站台「西日本 JR 巴士」→ 兼六园下·金泽城（JR 4日券免费，约 12 分钟）。',
        normalRec: '东口 7 号站台「城下町周游巴士（右/左回均可）」或东口 6 号站台往兼六园方向巴士（约 12–15 分钟）。',
        jrFree: true,
        mapDestination: 'Kenroku-en, Kanazawa, Japan'
      },
      {
        name: '近江町市场',
        stopHint: '武藏ヶ辻下车',
        jrRec: '东口 4・5 号站台「西日本 JR 巴士」→ 武藏ヶ辻（JR 4日券免费，约 5 分钟；步行也仅需 15 分钟）。',
        normalRec: '东口任意往香林坊/桥场町方向巴士几乎全停武藏ヶ辻（仅 2 站，约 5 分钟）。',
        jrFree: true,
        mapDestination: 'Omicho Market, Kanazawa, Japan'
      },
      {
        name: '西茶屋街 · 寺町',
        stopHint: '广小路下车',
        jrRec: 'JR 巴士不直达西茶屋街，建议改走东口 7 号站台「城下町周游巴士（左回 LL）」→ 广小路（约 15 分钟，支持 Suica / 1日券）。',
        normalRec: '东口 7 号站台「城下町周游巴士（左回 LL）」直达广小路（约 15 分钟，每 20 分一班）。',
        jrFree: false,
        mapDestination: 'Nishi Chaya District, Kanazawa, Japan'
      },
      {
        name: '石引 · 金泽图书馆',
        stopHint: '小立野方向',
        jrRec: 'JR 巴士不覆盖，请从东口 6 号站台乘北铁往小立野・石引方向巴士（注意部分普通北铁仅支持信用卡拍卡 / 1日券 / 现金）。',
        normalRec: '东口 6 号站台乘北铁往小立野・石引方向巴士（约 20 分钟），备好 ¥800 一日券或信用卡拍卡。',
        jrFree: false,
        mapDestination: 'Ishikawa Prefectural Library, Kanazawa, Japan'
      },
      {
        name: '大野港 · 邮轮码头',
        stopHint: '金泽港海边机位',
        jrRec: 'JR 巴士不覆盖，需从金泽站西口 3 号站台乘北铁往金泽港・大野方向巴士（约 25–30 分钟）。',
        normalRec: '金泽站西口 3 号站台乘北铁往金泽港・大野方向巴士（约 25–30 分钟，建议出发前看回程末班车）。',
        jrFree: false,
        mapDestination: 'Kanazawa Port Cruise Terminal, Ishikawa, Japan'
      }
    ]
  },

  ja: {
    pageTitle: '北陸交通ガイド',
    pageSubtitle: '金沢 · 加賀 · 能登 巡礼アクセス',
    coverageMapBtn: 'エリア図',
    quickDestBtn: '行き先別案内',
    passAll: 'すべて表示',
    passJr: 'JR 北陸4日券 · ¥7,000',
    passBus1d: '金沢 1日券 · ¥800',
    segments: ['都市間鉄道', '金沢バス', '加賀・能登'],
    jrOverviewTitle: 'JR西日本 北陸エリアパス（4日間）',
    bus1dOverviewTitle: '金沢市内 1日フリー乗車券',
    jrRules: [
      '対象：北陸新幹線（敦賀〜黒部宇奈月温泉）自由席、JR七尾線、西日本JRバス金沢市内路線。',
      '注意：七尾線のIRいしかわ鉄道区間（金沢〜津幡）は通過利用のみ有効（途中下車不可）。',
      '対象外：北鉄バス（城下まち金沢周遊・路線バス）、加賀キャンバス、能登バス、新幹線指定席。'
    ],
    bus1dRules: [
      '対象：城下まち金沢周遊バス（右/左回り）、ふらっとバス、市内エリアの北鉄路線バス＆西日本JRバス。',
      '特典：当日提示で21世紀美術館など27施設の入場割引あり。4回乗れば元が取れます。',
      '対象外：JR鉄道各線、加賀キャンバス、能登方面の特急・路線バス。'
    ],
    onlyCoveredLabel: 'このパスで使える路線のみ表示',
    emptyCoveredTitle: 'このカテゴリに対象路線はありません',
    emptyCoveredDesc: '上の「対象路線のみ表示」をオフにすると別料金の移動手段を確認できます',
    specDuration: '所要時間',
    specFrequency: '運行頻度',
    specPlatform: '乗り場',
    liveScheduleBtn: 'リアルタイム乗換',
    officialTimetableBtn: '公式時刻表',
    kanazawaBusTip:
      '選び方の目安：JR北陸4日パス利用時は金沢駅東口 4・5番乗り場の西日本JRバスが無料。茶屋街・石引・大野港を多く回る日は¥800の金沢1日フリー乗車券が便利です。',
    destSheetTitle: '金沢駅から · 行き先別おすすめ乗車',
    destSheetSubJr: 'JR北陸4日パス選択中：無料で乗れる乗り場を優先案内',
    destSheetSubBus1d: '金沢1日フリー乗車券選択中：市内バス全域が乗り放題',
    destSheetSubAll: '金沢の主要エリアを選ぶと乗り場とおすすめ路線を表示します',
    destRecTitle: 'おすすめ乗車プラン',
    destBadgeJrFree: 'JRパス無料',
    destBadgeJrPaid: 'JRパス対象外 · 北鉄利用',
    destBadgeNormalJr: 'JRパス / 1日券対応',
    destBadgeNormalHokutetsu: '北鉄バス路線',
    openGoogleNextBusBtn: 'Google マップで次の便を確認',
    closeLabel: '閉じる',
    lightboxTitle: 'JR 北陸エリアパス 適用エリア図',
    lightboxAlt: 'JR 北陸エリアパス 適用エリア図',
    lightboxCloseLabel: 'エリア図を閉じる',
    lightboxMoreLabel: 'メニュー',
    lightboxHint: 'ピンチで拡大 · ダブルタップ切替 · 長押しで保存',
    lightboxSaveBtn: '高画質エリア図を保存',
    cancelLabel: 'キャンセル',
    railRoutes: [
      {
        id: 'rail-kaga',
        sectionTitle: '金沢 — 加賀 / 小松 / 福井方面',
        isRail: true,
        title: '金沢 → 加賀温泉 · 芦原温泉',
        subtitle: '北陸新幹線（つるぎ / はくたか · 自由席）',
        duration: '約 25 分',
        frequency: '毎時 1–2 本',
        platform: '新幹線 11–14 番線',
        description: '加賀温泉、山代・山中温泉、ゆのくにの森、月うさぎの里、吉崎なぎさ公園への最速ルート。',
        warning: '2024年以降の旧在来線はIRいしかわ鉄道となりJR4日パス対象外。新幹線自由席をご利用ください。',
        jrCoverage: 'FREE',
        bus1dCoverage: 'PAID',
        tagAll: 'JR4日券 自由席',
        tagJr: 'JRパス無料',
        tagBus1d: '1日券対象外',
        defaultOrigin: 'Kanazawa Station, Ishikawa, Japan',
        destination: 'Kagaonsen Station, Ishikawa, Japan',
        officialUrl: 'https://www.westjr.co.jp/global/en/ticket/pass/hokuriku/'
      },
      {
        id: 'rail-noto',
        sectionTitle: '金沢 — 能登方面',
        isRail: true,
        title: '金沢 → 羽咋 · 七尾 · 和倉温泉',
        subtitle: 'JR 七尾線（特急 能登かがり火 / 普通）',
        duration: '約 60–65 分',
        frequency: '毎時 1–2 本',
        platform: '在来線 3–6 番線',
        description: '羽咋・七尾・和倉温泉への鉄道幹線。増穂浦海岸へは羽咋駅から能登バスへ乗り換え。',
        warning: '金沢〜津幡はIRいしかわ鉄道を通過利用：JR4日パスは直通のみ有効、途中下車すると無効になります。',
        jrCoverage: 'WARN',
        bus1dCoverage: 'PAID',
        tagAll: 'JRパス通過可',
        tagJr: '通過無料',
        tagBus1d: '1日券対象外',
        defaultOrigin: 'Kanazawa Station, Ishikawa, Japan',
        destination: 'Wakuraonsen Station, Ishikawa, Japan',
        officialUrl: 'https://www.westjr.co.jp/global/en/ticket/pass/hokuriku/'
      }
    ],
    kanazawaBusRoutes: [
      {
        id: 'bus-west-jr',
        sectionTitle: 'JR 北陸4日パスで無料乗車可能',
        isRail: false,
        title: '西日本 JR バス（金沢市内路線）',
        subtitle: 'JRバス一般路線 · Suica / ICOCA 対応',
        duration: 'ひがし茶屋街 10分',
        frequency: '15–30 分間隔',
        platform: '東口 4・5 番（主に5番）',
        description: '武蔵ヶ辻・近江町市場、橋場町（ひがし茶屋街・卯辰山）、兼六園下・金沢城を経由。降車時にJRパスを提示。',
        jrCoverage: 'FREE',
        bus1dCoverage: 'FREE',
        tagAll: 'JR / 1日券共通',
        tagJr: 'JRパス無料',
        tagBus1d: '1日券無料',
        defaultOrigin: 'Kanazawa Station, Ishikawa, Japan',
        destination: 'Higashi Chaya District, Kanazawa, Japan',
        preferUserOrigin: true,
        officialUrl: 'https://www.nishinihonjrbus.co.jp/route/kanazawa/'
      },
      {
        id: 'bus-loop',
        sectionTitle: '北鉄バス系（JRパス対象外 · ¥800 1日券対応）',
        isRail: false,
        title: '城下まち金沢周遊バス（RL / LL）',
        subtitle: '北陸鉄道 市内観光ループ路線',
        duration: '1周 約 45 分',
        frequency: '右 15 / 左 20 分',
        platform: '東口 7 番乗り場',
        description: '近江町市場・ひがし茶屋街・兼六園・21世紀美術館・にし茶屋街を結ぶ観光周遊バス（約8:30–18:00）。ICカード・タッチ決済対応。',
        jrCoverage: 'PAID',
        bus1dCoverage: 'FREE',
        tagAll: '1日券無料',
        tagJr: 'JRパス対象外',
        tagBus1d: '1日券無料',
        defaultOrigin: 'Kanazawa Station, Ishikawa, Japan',
        destination: 'Kenroku-en, Kanazawa, Japan',
        preferUserOrigin: true,
        officialUrl: 'http://www.hokutetsu.co.jp/tourism-bus/castle-town'
      },
      {
        id: 'bus-hokutetsu-local',
        isRail: false,
        title: '北鉄路線バス & 金沢ふらっとバス',
        subtitle: '石引・卯辰山・大野港など郊外スポット向け',
        duration: '15–35 分',
        frequency: '路線により異なる',
        platform: '東口 1–11 / 西口',
        description: '石川県立図書館、卯辰山周辺、金沢港クルーズターミナルなど周遊バス外エリアの主力路線。',
        warning: '一部の北鉄一般路線はSuica/ICOCA非対応。クレジットカードのタッチ決済、¥800 1日券、または小銭をご用意ください。',
        jrCoverage: 'PAID',
        bus1dCoverage: 'FREE',
        tagAll: '指定区内 1日券無料',
        tagJr: 'JRパス対象外',
        tagBus1d: '指定区内無料',
        defaultOrigin: 'Kanazawa Station, Ishikawa, Japan',
        destination: 'Ishikawa Prefectural Library, Kanazawa, Japan',
        preferUserOrigin: true,
        officialUrl: 'http://www.hokutetsu.co.jp/route-bus'
      }
    ],
    kagaNotoRoutes: [
      {
        id: 'bus-canbus',
        sectionTitle: '加賀温泉エリア（JR加賀温泉駅発）',
        isRail: false,
        title: '加賀周遊バス キャンバス（CANBUS）',
        subtitle: '山まわり（山代/山中/ゆのくに）· 海まわり（片山津/月うさぎ）',
        duration: '1周 60–90 分',
        frequency: '約 1 時間間隔',
        platform: '加賀温泉駅前',
        description: '約8:30–18:00運行。専用の1日/2日券が必要で、加賀温泉郷の主要聖地を網羅します。',
        warning: '本数が少ないため、降車前に必ず帰りの発車時刻を確認しておきましょう。',
        jrCoverage: 'PAID',
        bus1dCoverage: 'PAID',
        tagAll: 'CANBUS券別途',
        tagJr: 'JRパス対象外',
        tagBus1d: '金沢券対象外',
        defaultOrigin: 'Kagaonsen Station, Ishikawa, Japan',
        destination: 'Yamashiro Onsen, Kaga, Ishikawa, Japan',
        officialUrl: 'https://www.kaga-canbus.jp/'
      },
      {
        id: 'bus-noto',
        sectionTitle: '能登半島アクセス',
        isRail: false,
        title: '北鉄能登バス（羽咋 / 七尾方面）',
        subtitle: '増穂浦海岸（世界一長いベンチ）および沿岸路線',
        duration: '羽咋から約 50 分',
        frequency: '1日 数便',
        platform: '羽咋 / 七尾駅前',
        description: '能登方面のバスは本数が非常に限られるため、出発前にGoogleマップで往復便を確認するのがおすすめです。',
        jrCoverage: 'PAID',
        bus1dCoverage: 'PAID',
        tagAll: '別途運賃',
        tagJr: 'JRパス対象外',
        tagBus1d: '金沢券対象外',
        defaultOrigin: 'Hakui Station, Ishikawa, Japan',
        destination: "World's Longest Bench, Shika, Ishikawa, Japan",
        officialUrl: 'http://www.hokutetsu.co.jp/route-bus'
      }
    ],
    quickDests: [
      {
        name: 'ひがし茶屋街 · 卯辰山',
        stopHint: '橋場町 下車',
        jrRec: '東口 4・5番「西日本JRバス」→ 橋場町（JRパス無料・約10分）。卯辰山見晴台は徒歩で登るか、乗換案内で山側バスを利用。',
        normalRec: '東口 7番「城下まち金沢周遊バス（右回り RL）」→ 橋場町（約10分・15分間隔・Suica / 1日券対応）。',
        jrFree: true,
        mapDestination: 'Higashi Chaya District, Kanazawa, Japan'
      },
      {
        name: '兼六園 · 21世紀美術館',
        stopHint: '兼六園下 / 広坂',
        jrRec: '東口 5番「西日本JRバス」→ 兼六園下・金沢城（JRパス無料・約12分）。',
        normalRec: '東口 7番「城下まち金沢周遊バス（右/左回り）」または東口 6番 兼六園方面バス（約12–15分）。',
        jrFree: true,
        mapDestination: 'Kenroku-en, Kanazawa, Japan'
      },
      {
        name: '近江町市場',
        stopHint: '武蔵ヶ辻 下車',
        jrRec: '東口 4・5番「西日本JRバス」→ 武蔵ヶ辻（JRパス無料・約5分、徒歩でも約15分）。',
        normalRec: '東口から香林坊・橋場町方面へ向かうほぼ全便が武蔵ヶ辻に停車（2駅・約5分）。',
        jrFree: true,
        mapDestination: 'Omicho Market, Kanazawa, Japan'
      },
      {
        name: 'にし茶屋街 · 寺町',
        stopHint: '広小路 下車',
        jrRec: 'JRバスは直通しません。東口 7番「城下まち金沢周遊バス（左回り LL）」→ 広小路（約15分・Suica / 1日券対応）をご利用ください。',
        normalRec: '東口 7番「城下まち金沢周遊バス（左回り LL）」で広小路へ直行（約15分・20分間隔）。',
        jrFree: false,
        mapDestination: 'Nishi Chaya District, Kanazawa, Japan'
      },
      {
        name: '石引 · 石川県立図書館',
        stopHint: '小立野方面',
        jrRec: 'JRバス対象外。東口 6番から北鉄の小立野・石引方面バスに乗車（一部路線はタッチ決済・1日券・現金のみ）。',
        normalRec: '東口 6番から北鉄の小立野・石引方面バス（約20分）。¥800 1日券またはタッチ決済対応カードが便利です。',
        jrFree: false,
        mapDestination: 'Ishikawa Prefectural Library, Kanazawa, Japan'
      },
      {
        name: '大野港 · クルーズターミナル',
        stopHint: '金沢港エリア',
        jrRec: 'JRバス対象外。金沢駅西口 3番から北鉄の金沢港・大野方面バスに乗車（約25–30分）。',
        normalRec: '金沢駅西口 3番から北鉄の金沢港・大野方面バス（約25–30分）。帰りの終バス時刻も事前に確認してください。',
        jrFree: false,
        mapDestination: 'Kanazawa Port Cruise Terminal, Ishikawa, Japan'
      }
    ]
  },

  en: {
    pageTitle: 'Hokuriku Transit',
    pageSubtitle: 'Kanazawa · Kaga · Noto Rail & Bus Guide',
    coverageMapBtn: 'Area Map',
    quickDestBtn: 'How to Go',
    passAll: 'All Routes',
    passJr: 'JR 4-Day · ¥7,000',
    passBus1d: '1-Day Bus · ¥800',
    segments: ['Intercity Rail', 'Kanazawa Bus', 'Kaga · Noto'],
    jrOverviewTitle: 'JR-WEST Hokuriku Area Pass (4 Days)',
    bus1dOverviewTitle: 'Kanazawa City 1-Day Bus Pass',
    jrRules: [
      'Covers: Hokuriku Shinkansen (Tsuruga–Kurobe-Unazukionsen) non-reserved seats, JR Nanao Line, and West JR Bus city routes.',
      'Note: JR Nanao Line passes over IR Ishikawa Railway (Kanazawa–Tsubata) — valid for direct pass-through only, no stopovers.',
      'Excludes: Hokutetsu buses (Kanazawa Loop / local), Kaga CANBUS, Noto buses, and Shinkansen reserved seats.'
    ],
    bus1dRules: [
      'Covers: Kanazawa Loop Bus (RL/LL), Flat Bus, central Hokutetsu local buses, and West JR Bus.',
      'Perks: Discounts at 27 cultural sites (incl. 21st Century Museum); pays off in 4 rides.',
      'Excludes: JR intercity trains, Kaga CANBUS, and Noto long-distance buses.'
    ],
    onlyCoveredLabel: 'Show pass-covered routes only',
    emptyCoveredTitle: 'No routes covered by this pass here',
    emptyCoveredDesc: 'Turn off "Show pass-covered routes only" above to view separate-fare options',
    specDuration: 'Time',
    specFrequency: 'Freq',
    specPlatform: 'Platform',
    liveScheduleBtn: 'Live Departures',
    officialTimetableBtn: 'Timetable',
    kanazawaBusTip:
      'Tip: With the JR Hokuriku 4-Day Pass, use East Gate Platforms 4–5 (West JR Bus) for free rides in Kanazawa. If visiting Chaya districts, Ishibiki, or Ono Port heavily, add the ¥800 1-Day Bus Pass.',
    destSheetTitle: 'From Kanazawa Sta. · Best Bus',
    destSheetSubJr: 'JR 4-Day Pass active: prioritizing free JR Bus stops',
    destSheetSubBus1d: '1-Day Bus Pass active: unlimited city buses',
    destSheetSubAll: 'Pick a Kanazawa district for platform & fare tips',
    destRecTitle: 'Recommended Route',
    destBadgeJrFree: 'Free w/ JR Pass',
    destBadgeJrPaid: 'Not on JR · Hokutetsu',
    destBadgeNormalJr: 'JR / 1-Day OK',
    destBadgeNormalHokutetsu: 'Hokutetsu Bus',
    openGoogleNextBusBtn: 'Check Next Bus in Google Maps',
    closeLabel: 'Close',
    lightboxTitle: 'JR Hokuriku 4-Day Pass Area Map',
    lightboxAlt: 'JR Hokuriku 4-Day Pass coverage area map',
    lightboxCloseLabel: 'Close coverage map',
    lightboxMoreLabel: 'More actions',
    lightboxHint: 'Pinch to zoom · Double-tap reset · Long-press to save',
    lightboxSaveBtn: 'Save HD Coverage Map',
    cancelLabel: 'Cancel',
    railRoutes: [
      {
        id: 'rail-kaga',
        sectionTitle: 'Kanazawa — Kaga / Komatsu / Fukui',
        isRail: true,
        title: 'Kanazawa → Kagaonsen · Awaraonsen',
        subtitle: 'Hokuriku Shinkansen (Tsurugi / Hakutaka · Non-reserved)',
        duration: '~25 min',
        frequency: '1–2 / hr',
        platform: 'Shinkansen 11–14',
        description: 'Fastest link to Kaga Onsen, Yamashiro/Yamanaka Onsen, Yunokuni no Mori, Tsukiusagi, and Yoshizaki.',
        warning: 'The former local line is now IR Ishikawa Railway (not covered by JR Pass); board the Shinkansen non-reserved car directly.',
        jrCoverage: 'FREE',
        bus1dCoverage: 'PAID',
        tagAll: 'JR Pass Non-res.',
        tagJr: 'Free w/ JR',
        tagBus1d: 'Not covered',
        defaultOrigin: 'Kanazawa Station, Ishikawa, Japan',
        destination: 'Kagaonsen Station, Ishikawa, Japan',
        officialUrl: 'https://www.westjr.co.jp/global/en/ticket/pass/hokuriku/'
      },
      {
        id: 'rail-noto',
        sectionTitle: 'Kanazawa — Noto Peninsula',
        isRail: true,
        title: 'Kanazawa → Hakui · Nanao · Wakuraonsen',
        subtitle: 'JR Nanao Line (Ltd. Exp. Noto Kagaribi / Local)',
        duration: '~60–65 min',
        frequency: '1–2 / hr',
        platform: 'Local 3–6 (check board)',
        description: 'Main rail spine to Hakui, Nanao, and Wakura Onsen; transfer at Hakui for Noto buses to Masuhogaura Coast.',
        warning: 'Kanazawa–Tsubata runs over IR Ishikawa Railway: JR 4-Day Pass is valid for direct transit only — getting off mid-way voids the segment.',
        jrCoverage: 'WARN',
        bus1dCoverage: 'PAID',
        tagAll: 'JR Pass-through',
        tagJr: 'Direct Free',
        tagBus1d: 'Not covered',
        defaultOrigin: 'Kanazawa Station, Ishikawa, Japan',
        destination: 'Wakuraonsen Station, Ishikawa, Japan',
        officialUrl: 'https://www.westjr.co.jp/global/en/ticket/pass/hokuriku/'
      }
    ],
    kanazawaBusRoutes: [
      {
        id: 'bus-west-jr',
        sectionTitle: 'Free with JR Hokuriku 4-Day Pass',
        isRail: false,
        title: 'West JR Bus (Kanazawa City)',
        subtitle: 'Regular JR Bus · Accepts Suica / ICOCA',
        duration: 'Higashi Chaya 10m',
        frequency: 'Every 15–30m',
        platform: 'East 4–5 (mostly 5)',
        description: 'Stops at Omicho Market (Musashigatsuji), Hashibacho (Higashi Chaya / Utatsuyama), and Kenroku-en. Simply show your JR Pass when exiting.',
        jrCoverage: 'FREE',
        bus1dCoverage: 'FREE',
        tagAll: 'JR & 1-Day OK',
        tagJr: 'Free w/ JR',
        tagBus1d: 'Free w/ 1-Day',
        defaultOrigin: 'Kanazawa Station, Ishikawa, Japan',
        destination: 'Higashi Chaya District, Kanazawa, Japan',
        preferUserOrigin: true,
        officialUrl: 'https://www.nishinihonjrbus.co.jp/route/kanazawa/'
      },
      {
        id: 'bus-loop',
        sectionTitle: 'Hokutetsu Buses (Not on JR · ¥800 1-Day Pass)',
        isRail: false,
        title: 'Kanazawa Loop Bus (RL / LL)',
        subtitle: 'Hokutetsu Sightseeing Loop',
        duration: '~45m full loop',
        frequency: 'RL 15m / LL 20m',
        platform: 'East Gate #7',
        description: 'Connects Omicho Market, Higashi Chaya, Kenroku-en, 21st Century Museum, and Nishi Chaya (~8:30–18:00). Accepts IC cards & contactless.',
        jrCoverage: 'PAID',
        bus1dCoverage: 'FREE',
        tagAll: 'Free w/ 1-Day',
        tagJr: 'Not on JR',
        tagBus1d: 'Free w/ 1-Day',
        defaultOrigin: 'Kanazawa Station, Ishikawa, Japan',
        destination: 'Kenroku-en, Kanazawa, Japan',
        preferUserOrigin: true,
        officialUrl: 'http://www.hokutetsu.co.jp/tourism-bus/castle-town'
      },
      {
        id: 'bus-hokutetsu-local',
        isRail: false,
        title: 'Hokutetsu Local & Flat Bus',
        subtitle: 'Ishibiki, Utatsuyama, Ono Port & outer spots',
        duration: '15–35 min',
        frequency: 'Check live times',
        platform: 'East 1–11 / West',
        description: 'Main buses for Ishikawa Prefectural Library, Utatsuyama outskirts, and Kanazawa Port Cruise Terminal.',
        warning: 'Some local Hokutetsu buses do not accept Suica/ICOCA — keep a contactless card, ¥800 1-Day Pass, or coins handy.',
        jrCoverage: 'PAID',
        bus1dCoverage: 'FREE',
        tagAll: '1-Day Zone Free',
        tagJr: 'Not on JR',
        tagBus1d: 'Zone Free',
        defaultOrigin: 'Kanazawa Station, Ishikawa, Japan',
        destination: 'Ishikawa Prefectural Library, Kanazawa, Japan',
        preferUserOrigin: true,
        officialUrl: 'http://www.hokutetsu.co.jp/route-bus'
      }
    ],
    kagaNotoRoutes: [
      {
        id: 'bus-canbus',
        sectionTitle: 'Kaga Onsen Area (from JR Kagaonsen Sta.)',
        isRail: false,
        title: 'Kaga Sightseeing Bus CANBUS',
        subtitle: 'Mountain Loop (Yamashiro/Yamanaka) · Sea Loop (Katayamazu)',
        duration: '60–90m loop',
        frequency: '~1 / hr',
        platform: 'Kagaonsen Sta.',
        description: 'Runs ~8:30–18:00 with its own 1-day/2-day pass covering major Kaga hot springs and pilgrimage spots.',
        warning: 'Infrequent departures — always check your return bus time before exploring.',
        jrCoverage: 'PAID',
        bus1dCoverage: 'PAID',
        tagAll: 'CANBUS Pass',
        tagJr: 'Not on JR',
        tagBus1d: 'Not on 1-Day',
        defaultOrigin: 'Kagaonsen Station, Ishikawa, Japan',
        destination: 'Yamashiro Onsen, Kaga, Ishikawa, Japan',
        officialUrl: 'https://www.kaga-canbus.jp/'
      },
      {
        id: 'bus-noto',
        sectionTitle: 'Noto Peninsula Connections',
        isRail: false,
        title: 'Hokutetsu Noto Bus (Hakui / Nanao)',
        subtitle: "Masuhogaura Coast (World's Longest Bench) & coastal lines",
        duration: '50m from Hakui',
        frequency: 'Few daily',
        platform: 'Hakui / Nanao Sta.',
        description: 'Rural Noto buses run infrequently; confirm same-day round-trip times on Google Maps before heading out.',
        jrCoverage: 'PAID',
        bus1dCoverage: 'PAID',
        tagAll: 'Separate Fare',
        tagJr: 'Not on JR',
        tagBus1d: 'Not on 1-Day',
        defaultOrigin: 'Hakui Station, Ishikawa, Japan',
        destination: "World's Longest Bench, Shika, Ishikawa, Japan",
        officialUrl: 'http://www.hokutetsu.co.jp/route-bus'
      }
    ],
    quickDests: [
      {
        name: 'Higashi Chaya · Utatsuyama',
        stopHint: 'Stop: Hashibacho',
        jrRec: 'East Gate #4–5 "West JR Bus" → Hashibacho (Free w/ JR Pass, ~10m). Walk uphill to Utatsuyama Lookout or transfer via live transit directions.',
        normalRec: 'East Gate #7 "Kanazawa Loop (RL)" → Hashibacho (~10m, every 15m, Suica / 1-Day Pass OK).',
        jrFree: true,
        mapDestination: 'Higashi Chaya District, Kanazawa, Japan'
      },
      {
        name: 'Kenroku-en · 21st Museum',
        stopHint: 'Stop: Kenrokuen-shita',
        jrRec: 'East Gate #5 "West JR Bus" → Kenrokuen-shita / Kanazawa Castle (Free w/ JR Pass, ~12m).',
        normalRec: 'East Gate #7 "Kanazawa Loop (RL/LL)" or East Gate #6 buses toward Kenroku-en (~12–15m).',
        jrFree: true,
        mapDestination: 'Kenroku-en, Kanazawa, Japan'
      },
      {
        name: 'Omicho Market',
        stopHint: 'Stop: Musashigatsuji',
        jrRec: 'East Gate #4–5 "West JR Bus" → Musashigatsuji (Free w/ JR Pass, ~5m; also an easy 15m walk).',
        normalRec: 'Almost any East Gate bus toward Korinbo/Hashibacho stops at Musashigatsuji (2 stops, ~5m).',
        jrFree: true,
        mapDestination: 'Omicho Market, Kanazawa, Japan'
      },
      {
        name: 'Nishi Chaya · Teramachi',
        stopHint: 'Stop: Hirokoji',
        jrRec: 'Not served directly by JR Bus. Take East Gate #7 "Kanazawa Loop (LL)" → Hirokoji (~15m, Suica / 1-Day Pass OK).',
        normalRec: 'East Gate #7 "Kanazawa Loop (LL)" direct to Hirokoji (~15m, every 20m).',
        jrFree: false,
        mapDestination: 'Nishi Chaya District, Kanazawa, Japan'
      },
      {
        name: 'Ishibiki · Pref. Library',
        stopHint: 'Kodatsuno route',
        jrRec: 'Not covered by JR Bus. Take Hokutetsu from East Gate #6 toward Kodatsuno/Ishibiki (bring contactless card, 1-Day Pass, or cash).',
        normalRec: 'East Gate #6 Hokutetsu bus toward Kodatsuno/Ishibiki (~20m). ¥800 1-Day Pass or contactless card recommended.',
        jrFree: false,
        mapDestination: 'Ishikawa Prefectural Library, Kanazawa, Japan'
      },
      {
        name: 'Ono Port · Cruise Terminal',
        stopHint: 'Kanazawa Port coast',
        jrRec: 'Not covered by JR Bus. Take Hokutetsu from West Gate #3 toward Kanazawa Port / Ono (~25–30m).',
        normalRec: 'West Gate #3 Hokutetsu bus toward Kanazawa Port / Ono (~25–30m). Check the last return bus before leaving.',
        jrFree: false,
        mapDestination: 'Kanazawa Port Cruise Terminal, Ishikawa, Japan'
      }
    ]
  },

  ko: {
    pageTitle: '호쿠리쿠 교통',
    pageSubtitle: '가나자와 · 가가 · 노토 순례 교통 안내',
    coverageMapBtn: '노선도',
    quickDestBtn: '목적지별 버스',
    passAll: '전체 노선',
    passJr: 'JR 4일 패스 · ¥7,000',
    passBus1d: '1일 버스권 · ¥800',
    segments: ['도시 간 철도', '가나자와 버스', '가가 · 노토'],
    jrOverviewTitle: 'JR 서일본 호쿠리쿠 지역 패스 (4일)',
    bus1dOverviewTitle: '가나자와 시내 버스 1일 프리패스',
    jrRules: [
      '포함: 호쿠리쿠 신칸센(쓰루가–구로베우나즈키온센) 자유석, JR 나나오선, 서일본 JR 버스 시내 노선.',
      '주의: 나나오선의 IR 이시카와 철도 구간(가나자와–쓰바타)은 직통 통과만 가능(중도 하차 불가).',
      '제외: 호쿠테쓰 버스(주유·일반), 가가 캔버스, 노토 버스, 신칸센 지정석.'
    ],
    bus1dRules: [
      '포함: 조카마치 가나자와 주유 버스(우/좌회전), 플랫 버스, 시내 지정 구역 호쿠테쓰 및 서일본 JR 버스.',
      '혜택: 당일 제시 시 21세기 미술관 등 27개 문화시설 입장 할인, 4회 탑승 시 본전.',
      '제외: JR 도시 간 철도, 가가 캔버스, 노토 장거리 버스.'
    ],
    onlyCoveredLabel: '선택한 패스로 무료 탑승 가능한 노선만 보기',
    emptyCoveredTitle: '이 분류에는 해당 패스 적용 노선이 없습니다',
    emptyCoveredDesc: '위의 필터를 끄면 별도 요금 이동 수단을 확인할 수 있습니다',
    specDuration: '소요',
    specFrequency: '배차',
    specPlatform: '승강장',
    liveScheduleBtn: '실시간 시간표',
    officialTimetableBtn: '공식 시간표',
    kanazawaBusTip:
      '팁: JR 호쿠리쿠 4일 패스 소지 시 동쪽 출구 4·5번(서일본 JR 버스)을 무료로 이용하세요. 찻집 거리·이시비키·오노항을 많이 도는 날에는 ¥800 1일권이 유리합니다.',
    destSheetTitle: '가나자와역 출발 · 목적지별 추천',
    destSheetSubJr: 'JR 4일 패스 선택됨: 무료 승강장 우선 안내',
    destSheetSubBus1d: '가나자와 1일권 선택됨: 시내 버스 무제한',
    destSheetSubAll: '가나자와 주요 구역을 선택하면 승강장과 절약 팁을 안내합니다',
    destRecTitle: '추천 탑승 안내',
    destBadgeJrFree: 'JR 패스 무료',
    destBadgeJrPaid: 'JR 패스 제외 · 호쿠테쓰',
    destBadgeNormalJr: 'JR / 1일권 가능',
    destBadgeNormalHokutetsu: '호쿠테쓰 노선',
    openGoogleNextBusBtn: 'Google 지도에서 다음 버스 확인',
    closeLabel: '닫기',
    lightboxTitle: 'JR 호쿠리쿠 4일 패스 이용 구역도',
    lightboxAlt: 'JR 호쿠리쿠 4일 패스 이용 구역도',
    lightboxCloseLabel: '노선도 닫기',
    lightboxMoreLabel: '더보기',
    lightboxHint: '두 손가락 확대 · 더블탭 초기화 · 길게 눌러 저장',
    lightboxSaveBtn: '고화질 노선도 저장',
    cancelLabel: '취소',
    railRoutes: [
      {
        id: 'rail-kaga',
        sectionTitle: '가나자와 — 가가 / 고마쓰 / 후쿠이 방면',
        isRail: true,
        title: '가나자와 → 가가온센 · 아와라온센',
        subtitle: '호쿠리쿠 신칸센 (쓰루기 / 하쿠타카 · 자유석)',
        duration: '약 25분',
        frequency: '시간당 1–2회',
        platform: '신칸센 11–14번',
        description: '가가온센, 야마시로·야마나카 온천, 유노쿠니노모리, 달토끼 마을, 요시자키 방면 최단 노선.',
        warning: '2024년 이후 기존 재래선은 IR 이시카와 철도로 전환되어 JR 패스 미적용. 신칸센 자유석을 이용하세요.',
        jrCoverage: 'FREE',
        bus1dCoverage: 'PAID',
        tagAll: 'JR 패스 자유석',
        tagJr: 'JR 패스 무료',
        tagBus1d: '1일권 제외',
        defaultOrigin: 'Kanazawa Station, Ishikawa, Japan',
        destination: 'Kagaonsen Station, Ishikawa, Japan',
        officialUrl: 'https://www.westjr.co.jp/global/kr/ticket/pass/hokuriku/'
      },
      {
        id: 'rail-noto',
        sectionTitle: '가나자와 — 노토 방면',
        isRail: true,
        title: '가나자와 → 하쿠이 · 나나오 · 와쿠라온센',
        subtitle: 'JR 나나오선 (특급 노토카가리비 / 보통)',
        duration: '약 60–65분',
        frequency: '시간당 1–2회',
        platform: '재래선 3–6번',
        description: '하쿠이·나나오·와쿠라온센 철도 간선. 마스호가우라 해안은 하쿠이역에서 노토 버스로 환승.',
        warning: '가나자와–쓰바타 구간은 IR 이시카와 철도 통과: JR 패스는 직통 통과만 유효하며 중도 하차 시 무효.',
        jrCoverage: 'WARN',
        bus1dCoverage: 'PAID',
        tagAll: 'JR 통과 가능',
        tagJr: '통과 무료',
        tagBus1d: '1일권 제외',
        defaultOrigin: 'Kanazawa Station, Ishikawa, Japan',
        destination: 'Wakuraonsen Station, Ishikawa, Japan',
        officialUrl: 'https://www.westjr.co.jp/global/kr/ticket/pass/hokuriku/'
      }
    ],
    kanazawaBusRoutes: [
      {
        id: 'bus-west-jr',
        sectionTitle: 'JR 호쿠리쿠 4일 패스 무료 탑승',
        isRail: false,
        title: '서일본 JR 버스 (가나자와 시내선)',
        subtitle: 'JR 일반 노선 · Suica / ICOCA 지원',
        duration: '히가시차야 10분',
        frequency: '15–30분 간격',
        platform: '동쪽 4·5번(주로 5번)',
        description: '오미초 시장(무사시가쓰지), 하시바초(히가시차야·우타쓰야마), 겐로쿠엔 정차. 하차 시 JR 패스 제시.',
        jrCoverage: 'FREE',
        bus1dCoverage: 'FREE',
        tagAll: 'JR / 1일권 공용',
        tagJr: 'JR 패스 무료',
        tagBus1d: '1일권 무료',
        defaultOrigin: 'Kanazawa Station, Ishikawa, Japan',
        destination: 'Higashi Chaya District, Kanazawa, Japan',
        preferUserOrigin: true,
        officialUrl: 'https://www.nishinihonjrbus.co.jp/route/kanazawa/'
      },
      {
        id: 'bus-loop',
        sectionTitle: '호쿠테쓰 버스 (JR 제외 · ¥800 1일권 적용)',
        isRail: false,
        title: '조카마치 가나자와 주유 버스 (RL / LL)',
        subtitle: '호쿠리쿠 철도 시내 관광 순환선',
        duration: '1주 약 45분',
        frequency: '우 15 / 좌 20분',
        platform: '동쪽 7번 승강장',
        description: '오미초 시장·히가시차야·겐로쿠엔·21세기 미술관·니시차야 연결(약 8:30–18:00). 교통카드·컨택리스 결제 지원.',
        jrCoverage: 'PAID',
        bus1dCoverage: 'FREE',
        tagAll: '1일권 무료',
        tagJr: 'JR 패스 제외',
        tagBus1d: '1일권 무료',
        defaultOrigin: 'Kanazawa Station, Ishikawa, Japan',
        destination: 'Kenroku-en, Kanazawa, Japan',
        preferUserOrigin: true,
        officialUrl: 'http://www.hokutetsu.co.jp/tourism-bus/castle-town'
      },
      {
        id: 'bus-hokutetsu-local',
        isRail: false,
        title: '호쿠테쓰 일반 노선 & 플랫 버스',
        subtitle: '이시비키, 우타쓰야마, 오노항 등 외곽 스팟',
        duration: '15–35분',
        frequency: '노선별 실시간 확인',
        platform: '동쪽 1–11 / 서쪽',
        description: '이시카와 현립 도서관, 우타쓰야마 주변, 가나자와항 크루즈 터미널 방면 주력 버스.',
        warning: '일부 호쿠테쓰 일반 버스는 Suica/ICOCA 미지원. 컨택리스 카드, ¥800 1일권 또는 동전을 준비하세요.',
        jrCoverage: 'PAID',
        bus1dCoverage: 'FREE',
        tagAll: '지정구역 1일권 무료',
        tagJr: 'JR 패스 제외',
        tagBus1d: '지정구역 무료',
        defaultOrigin: 'Kanazawa Station, Ishikawa, Japan',
        destination: 'Ishikawa Prefectural Library, Kanazawa, Japan',
        preferUserOrigin: true,
        officialUrl: 'http://www.hokutetsu.co.jp/route-bus'
      }
    ],
    kagaNotoRoutes: [
      {
        id: 'bus-canbus',
        sectionTitle: '가가 온천 구역 (JR 가가온센역 출발)',
        isRail: false,
        title: '가가 주유 버스 CANBUS',
        subtitle: '산 순환(야마시로/야마나카) · 바다 순환(가타야마즈)',
        duration: '1주 60–90분',
        frequency: '약 1시간 간격',
        platform: '가가온센역 앞',
        description: '약 8:30–18:00 운행. 별도 1일/2일권 구매 필요, 가가 주요 온천가 및 성지 순환.',
        warning: '배차 간격이 길어 하차 전 반드시 돌아오는 버스 시각을 확인하세요.',
        jrCoverage: 'PAID',
        bus1dCoverage: 'PAID',
        tagAll: 'CANBUS 별도 구매',
        tagJr: 'JR 패스 제외',
        tagBus1d: '가나자와권 제외',
        defaultOrigin: 'Kagaonsen Station, Ishikawa, Japan',
        destination: 'Yamashiro Onsen, Kaga, Ishikawa, Japan',
        officialUrl: 'https://www.kaga-canbus.jp/'
      },
      {
        id: 'bus-noto',
        sectionTitle: '노토 반도 연계',
        isRail: false,
        title: '호쿠테쓰 노토 버스 (하쿠이 / 나나오)',
        subtitle: '마스호가우라 해안(세계 최장 벤치) 및 연안 노선',
        duration: '하쿠이 출발 50분',
        frequency: '일일 수회',
        platform: '하쿠이 / 나나오역 앞',
        description: '노토 지역 노선 버스는 편수가 적으므로 출발 전 Google 지도에서 왕복 시간을 꼭 확인하세요.',
        jrCoverage: 'PAID',
        bus1dCoverage: 'PAID',
        tagAll: '별도 요금',
        tagJr: 'JR 패스 제외',
        tagBus1d: '가나자와권 제외',
        defaultOrigin: 'Hakui Station, Ishikawa, Japan',
        destination: "World's Longest Bench, Shika, Ishikawa, Japan",
        officialUrl: 'http://www.hokutetsu.co.jp/route-bus'
      }
    ],
    quickDests: [
      {
        name: '히가시차야 · 우타쓰야마',
        stopHint: '하시바초 하차',
        jrRec: '동쪽 4·5번 「서일본 JR 버스」 → 하시바초 (JR 패스 무료, 약 10분). 우타쓰야마 전망대는 도보 이동 또는 실시간 환승 이용.',
        normalRec: '동쪽 7번 「가나자와 주유 버스(우회전 RL)」 → 하시바초 (약 10분, 15분 간격, Suica/1일권 가능).',
        jrFree: true,
        mapDestination: 'Higashi Chaya District, Kanazawa, Japan'
      },
      {
        name: '겐로쿠엔 · 21세기 미술관',
        stopHint: '겐로쿠엔시타 / 히로사카',
        jrRec: '동쪽 5번 「서일본 JR 버스」 → 겐로쿠엔시타·가나자와성 (JR 패스 무료, 약 12분).',
        normalRec: '동쪽 7번 「가나자와 주유 버스(우/좌회전)」 또는 동쪽 6번 겐로쿠엔 방면 버스 (약 12–15분).',
        jrFree: true,
        mapDestination: 'Kenroku-en, Kanazawa, Japan'
      },
      {
        name: '오미초 시장',
        stopHint: '무사시가쓰지 하차',
        jrRec: '동쪽 4·5번 「서일본 JR 버스」 → 무사시가쓰지 (JR 패스 무료, 약 5분 / 도보 15분).',
        normalRec: '동쪽 출구에서 고린보·하시바초 방면 대부분의 버스가 무사시가쓰지 정차 (2정거장, 약 5분).',
        jrFree: true,
        mapDestination: 'Omicho Market, Kanazawa, Japan'
      },
      {
        name: '니시차야 · 데라마치',
        stopHint: '히로코지 하차',
        jrRec: 'JR 버스 직통 없음. 동쪽 7번 「가나자와 주유 버스(좌회전 LL)」 → 히로코지 (약 15분, Suica/1일권 가능).',
        normalRec: '동쪽 7번 「가나자와 주유 버스(좌회전 LL)」로 히로코지 직통 (약 15분, 20분 간격).',
        jrFree: false,
        mapDestination: 'Nishi Chaya District, Kanazawa, Japan'
      },
      {
        name: '이시비키 · 현립 도서관',
        stopHint: '고다쓰노 방면',
        jrRec: 'JR 버스 미지원. 동쪽 6번에서 고다쓰노·이시비키 방면 호쿠테쓰 버스 이용(컨택리스 카드·1일권·현금 준비).',
        normalRec: '동쪽 6번 호쿠테쓰 버스 고다쓰노·이시비키 방면 (약 20분). ¥800 1일권 또는 컨택리스 카드 추천.',
        jrFree: false,
        mapDestination: 'Ishikawa Prefectural Library, Kanazawa, Japan'
      },
      {
        name: '오노항 · 크루즈 터미널',
        stopHint: '가나자와항 해변',
        jrRec: 'JR 버스 미지원. 서쪽 3번에서 가나자와항·오노 방면 호쿠테쓰 버스 이용 (약 25–30분).',
        normalRec: '서쪽 3번 호쿠테쓰 버스 가나자와항·오노 방면 (약 25–30분). 막차 시각을 미리 확인하세요.',
        jrFree: false,
        mapDestination: 'Kanazawa Port Cruise Terminal, Ishikawa, Japan'
      }
    ]
  }
};

export function getTransitStrings(locale: Locale): TransitStrings {
  return TRANSIT_STRINGS[locale] ?? TRANSIT_STRINGS.zh;
}
