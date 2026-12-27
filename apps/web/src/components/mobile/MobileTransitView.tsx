import { useEffect, useMemo, useRef, useState } from 'react';
import { createPortal } from 'react-dom';
import {
  Map as MapIcon,
  Compass,
  Ticket,
  TrainFront,
  Bus,
  Clock,
  RefreshCw,
  MapPin,
  Info,
  Navigation,
  ExternalLink,
  X,
  Download,
  MoreHorizontal
} from 'lucide-react';

type TransitPassFilter = 'ALL' | 'JR_HOKURIKU' | 'KANAZAWA_1DAY';
type TransitCoverage = 'FREE' | 'WARN' | 'PAID';

interface TransitRouteItem {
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

interface KanazawaQuickDest {
  name: string;
  stopHint: string;
  jrRec: string;
  normalRec: string;
  jrFree: boolean;
  mapDestination: string;
}

const PASS_OPTIONS: Array<{ id: TransitPassFilter; label: string }> = [
  { id: 'ALL', label: '全部交通' },
  { id: 'JR_HOKURIKU', label: 'JR 4日券 · ¥7,000' },
  { id: 'KANAZAWA_1DAY', label: '金泽 1日券 · ¥800' }
];

const SEGMENT_LABELS = ['城际铁路', '金泽巴士', '加贺・能登'] as const;

const TRANSIT_RAIL_ROUTES: TransitRouteItem[] = [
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
];

const TRANSIT_KANAZAWA_BUS_ROUTES: TransitRouteItem[] = [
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
];

const TRANSIT_KAGA_NOTO_ROUTES: TransitRouteItem[] = [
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
];

const KANAZAWA_QUICK_DESTS: KanazawaQuickDest[] = [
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
];

function openGoogleMapsTransit(origin: string, destination: string) {
  const params = new URLSearchParams({
    api: '1',
    origin,
    destination,
    travelmode: 'transit'
  });
  window.open(`https://www.google.com/maps/dir/?${params.toString()}`, '_blank', 'noopener,noreferrer');
}

/** Smooth 120Hz zero-corner-pop collapsible container using CSS Grid row animation + GPU opacity/transform */
function SmoothCollapsibleBox({
  visible,
  bottomGap = true,
  children
}: {
  visible: boolean;
  bottomGap?: boolean;
  children: React.ReactNode;
}) {
  return (
    <div
      aria-hidden={!visible}
      className="grid transition-[grid-template-rows,opacity] duration-220 ease-[cubic-bezier(0.32,0.72,0,1)] will-change-[grid-template-rows,opacity]"
      style={{
        gridTemplateRows: visible ? '1fr' : '0fr',
        opacity: visible ? 1 : 0,
        pointerEvents: visible ? 'auto' : 'none'
      }}
    >
      <div className="overflow-hidden min-h-0">
        <div
          className={`transition-transform duration-220 ease-[cubic-bezier(0.32,0.72,0,1)] will-change-transform ${
            bottomGap ? 'pb-3' : ''
          }`}
          style={{
            transform: visible ? 'translate3d(0, 0, 0)' : 'translate3d(0, -6px, 0)'
          }}
        >
          {children}
        </div>
      </div>
    </div>
  );
}

interface MobileTransitViewProps {
  userLocation: { lat: number; lng: number } | null;
  onOpenCoverageMap: () => void;
}

export function MobileTransitView({
  userLocation,
  onOpenCoverageMap
}: MobileTransitViewProps) {
  const [selectedPass, setSelectedPass] = useState<TransitPassFilter>('ALL');
  const [lastActivePass, setLastActivePass] = useState<TransitPassFilter>('JR_HOKURIKU');
  const [onlyCovered, setOnlyCovered] = useState(false);
  const [activeSegment, setActiveSegment] = useState<0 | 1 | 2>(0);
  const [slideDir, setSlideDir] = useState<1 | -1>(1);
  const [showDestSheet, setShowDestSheet] = useState(false);
  const [selectedDestIdx, setSelectedDestIdx] = useState(0);

  const segRoutes = useMemo(() => {
    if (activeSegment === 0) return TRANSIT_RAIL_ROUTES;
    if (activeSegment === 1) return TRANSIT_KANAZAWA_BUS_ROUTES;
    return TRANSIT_KAGA_NOTO_ROUTES;
  }, [activeSegment]);

  const hasVisibleRoute = useMemo(() => {
    if (selectedPass === 'ALL' || !onlyCovered) return segRoutes.length > 0;
    return segRoutes.some((r) => {
      const cov = selectedPass === 'JR_HOKURIKU' ? r.jrCoverage : r.bus1dCoverage;
      return cov !== 'PAID';
    });
  }, [segRoutes, selectedPass, onlyCovered]);

  const handleSelectSegment = (next: 0 | 1 | 2) => {
    if (next === activeSegment) return;
    setSlideDir(next > activeSegment ? 1 : -1);
    setActiveSegment(next);
  };

  const isJrOverview = lastActivePass === 'JR_HOKURIKU';
  const overviewRules = isJrOverview
    ? [
        {
          dot: '#047857',
          text: '覆盖：北陆新干线（敦贺–黑部宇奈月温泉）自由席、JR 七尾线、西日本 JR 巴士金泽市内线。'
        },
        {
          dot: '#B45309',
          text: '注意：七尾线经 IR 石川铁道（金泽–津幡）仅限直通过路，中途不可下车。'
        },
        {
          dot: '#A8A29E',
          text: '不含：北铁巴士（城下町周游/普通线）、加贺 CANBUS、能登巴士及新干线指定席。'
        }
      ]
    : [
        {
          dot: '#047857',
          text: '覆盖：城下町周游巴士（右/左回）、Flat Bus、市内指定区北铁普通线及西日本 JR 巴士。'
        },
        {
          dot: '#047857',
          text: '附带：出示当日券享 21 世纪美术馆等 27 处文化设施门票折扣，坐 4 趟即回本。'
        },
        {
          dot: '#A8A29E',
          text: '不含：JR 城际铁路、加贺 CANBUS 及能登长途巴士。'
        }
      ];

  const activeDest = KANAZAWA_QUICK_DESTS[selectedDestIdx] ?? KANAZAWA_QUICK_DESTS[0];
  const useJrInSheet = selectedPass === 'JR_HOKURIKU';

  return (
    <div
      className="fixed inset-0 z-25 flex flex-col overflow-hidden"
      style={{
        background: 'linear-gradient(180deg, #FDF6F3 0%, #F7F4EF 24%, #F7F4EF 100%)',
        paddingTop: 'env(safe-area-inset-top, 0px)'
      }}
    >
      {/* Top Editorial Header */}
      <div className="px-4 pt-3 pb-2.5 flex items-end justify-between gap-2 shrink-0 max-w-lg w-full mx-auto">
        <div>
          <h1 className="text-[24px] font-extrabold text-[#1C1917] tracking-tight leading-none">
            北陆交通
          </h1>
          <p className="text-[11.5px] text-[#78716C] mt-1 leading-none">
            金泽 · 加贺 · 能登 巡礼速查
          </p>
        </div>

        <div className="flex items-center gap-1.5 shrink-0">
          <button
            type="button"
            onClick={onOpenCoverageMap}
            className="px-2.5 py-1.5 rounded-full bg-white border border-[#EAE4DC] shadow-2xs text-[11px] font-bold text-[#1C1917] inline-flex items-center gap-1 active:scale-95 transition cursor-pointer"
          >
            <MapIcon className="w-3.5 h-3.5 text-[#E11D48]" />
            <span>覆盖图</span>
          </button>

          <button
            type="button"
            onClick={() => setShowDestSheet(true)}
            className="px-2.5 py-1.5 rounded-full bg-white border border-[#EAE4DC] shadow-2xs text-[11px] font-bold text-[#1C1917] inline-flex items-center gap-1 active:scale-95 transition cursor-pointer"
          >
            <Compass className="w-3.5 h-3.5 text-[#E11D48]" />
            <span>去哪怎么坐</span>
          </button>
        </div>
      </div>

      {/* Horizontal Scrollable Pass Filter Chips (Soft Sakura Selected State) */}
      <div className="px-4 pb-2.5 flex items-center gap-1.5 overflow-x-auto no-scrollbar shrink-0 max-w-lg w-full mx-auto">
        {PASS_OPTIONS.map((pass) => {
          const selected = selectedPass === pass.id;
          return (
            <button
              key={pass.id}
              type="button"
              onClick={() => {
                setSelectedPass(pass.id);
                if (pass.id === 'ALL') {
                  setOnlyCovered(false);
                } else {
                  setLastActivePass(pass.id);
                }
              }}
              className={`shrink-0 px-3 py-1.5 rounded-full text-[11.5px] inline-flex items-center gap-1 transition-[background-color,border-color,color,box-shadow] duration-200 cursor-pointer ${
                selected
                  ? 'bg-[#FFF1F2] border border-[#F4A5B2] text-[#9F1239] font-bold shadow-xs'
                  : 'bg-white border border-[#EAE4DC] text-[#78716C] font-medium active:bg-[#FAF7F2]'
              }`}
            >
              {pass.id !== 'ALL' && <Ticket className="w-3 h-3 shrink-0" />}
              <span>{pass.label}</span>
            </button>
          );
        })}
      </div>

      {/* 3-Segment GPU Sliding Capsule */}
      <div className="px-4 pb-2.5 shrink-0 max-w-lg w-full mx-auto">
        <div className="relative grid grid-cols-3 p-[3px] h-10 rounded-[14px] bg-[#ECE5DC]">
          <div
            aria-hidden="true"
            className="pointer-events-none absolute top-[3px] bottom-[3px] left-[3px] w-[calc((100%-6px)/3)] rounded-[11px] bg-white shadow-xs transition-transform duration-300 ease-[cubic-bezier(0.22,1,0.36,1)] will-change-transform"
            style={{ transform: `translate3d(${activeSegment * 100}%, 0, 0)` }}
          />
          {SEGMENT_LABELS.map((label, idx) => {
            const segId = idx as 0 | 1 | 2;
            const active = activeSegment === segId;
            return (
              <button
                key={label}
                type="button"
                onClick={() => handleSelectSegment(segId)}
                className={`relative z-10 rounded-[11px] text-[12.5px] font-bold transition-colors duration-200 cursor-pointer ${
                  active ? 'text-[#1C1917]' : 'text-[#78716C]'
                }`}
              >
                {label}
              </button>
            );
          })}
        </div>
      </div>

      {/* Main Scrollable Route Feed with Directional Slide Animation */}
      <div
        className="flex-1 overflow-y-auto px-4 pt-0.5 overscroll-contain max-w-lg w-full mx-auto"
        style={{ paddingBottom: 'calc(108px + env(safe-area-inset-bottom, 0px))' }}
      >
        {/* Zero-Reflow Smooth Collapsible Pass Overview Card */}
        <SmoothCollapsibleBox visible={selectedPass !== 'ALL'}>
          <div className="rounded-[18px] bg-white border border-[#E5DCD0] px-4 py-3.5 space-y-2.5">
            <div className="flex items-center justify-between gap-2">
              <div className="flex items-center gap-1.5 min-w-0">
                <Ticket className="w-4 h-4 text-[#1C1917] shrink-0" />
                <span className="text-[13.5px] font-extrabold text-[#1C1917] truncate">
                  {isJrOverview ? 'JR-WEST 北陆地区铁路周游券（4日）' : '金泽市内巴士 1 日自由乘车券'}
                </span>
              </div>
              <span className="shrink-0 px-2.5 py-0.5 rounded-full bg-[#FDF3E7] border border-[#F3DEC5] text-[11px] font-bold text-[#9A3412]">
                {isJrOverview ? '¥7,000' : '¥800'}
              </span>
            </div>

            <div className="space-y-1.5">
              {overviewRules.map((rule) => (
                <div key={rule.text} className="flex items-start gap-2">
                  <span
                    className="w-1.5 h-1.5 rounded-full mt-[6px] shrink-0"
                    style={{ backgroundColor: rule.dot }}
                  />
                  <p className="text-[11.5px] text-[#57534E] leading-[1.48]">{rule.text}</p>
                </div>
              ))}
            </div>

            <div className="h-px bg-[#F1ECE5]" />

            <div className="flex items-center justify-between">
              <span className="text-[12px] font-semibold text-[#1C1917]">
                仅显示当前周游券可用线路
              </span>
              <button
                type="button"
                role="switch"
                aria-checked={onlyCovered}
                onClick={() => setOnlyCovered((v) => !v)}
                className={`relative w-11 h-6 rounded-full transition-colors duration-200 cursor-pointer ${
                  onlyCovered ? 'bg-[#D64560]' : 'bg-[#D6D3D1]'
                }`}
              >
                <span
                  className="block w-5 h-5 rounded-full bg-white shadow-xs transition-transform duration-200 ease-[cubic-bezier(0.22,1,0.36,1)]"
                  style={{
                    transform: onlyCovered ? 'translate3d(22px, 0, 0)' : 'translate3d(2px, 0, 0)'
                  }}
                />
              </button>
            </div>
          </div>
        </SmoothCollapsibleBox>

        {/* Segment Content Wrapper with Directional Horizontal Slide */}
        <div
          key={activeSegment}
          className={slideDir > 0 ? 'animate-seg-slide-left' : 'animate-seg-slide-right'}
        >
          {/* Empty Covered State */}
          <SmoothCollapsibleBox visible={!hasVisibleRoute}>
            <div className="rounded-2xl bg-[#FFFBF7] border border-[#F1E3D5] px-4 py-6 text-center space-y-1">
              <div className="text-[13px] font-bold text-[#1C1917]">
                当前分类下没有该周游券覆盖线路
              </div>
              <p className="text-[11.5px] text-[#78716C]">
                可关闭上方「仅显示可用线路」查看自费接驳方式
              </p>
            </div>
          </SmoothCollapsibleBox>

          {/* Route Cards */}
          {segRoutes.map((route) => {
            const activeCoverage =
              selectedPass === 'KANAZAWA_1DAY' ? route.bus1dCoverage : route.jrCoverage;
            const isCoveredForSelected = selectedPass === 'ALL' || activeCoverage !== 'PAID';
            const isRouteVisible = selectedPass === 'ALL' || !onlyCovered || isCoveredForSelected;

            const badgeText =
              selectedPass === 'ALL'
                ? route.tagAll
                : selectedPass === 'JR_HOKURIKU'
                  ? route.tagJr
                  : route.tagBus1d;

            const pillStyle =
              activeCoverage === 'FREE'
                ? { bg: '#ECFDF5', fg: '#047857' }
                : activeCoverage === 'WARN'
                  ? { bg: '#FEF3C7', fg: '#B45309' }
                  : { bg: '#F5F2EC', fg: '#78716C' };

            const tileStyle =
              activeCoverage === 'FREE'
                ? { bg: '#ECFDF5', fg: '#047857' }
                : activeCoverage === 'WARN'
                  ? { bg: '#FEF3C7', fg: '#B45309' }
                  : { bg: '#F5F0E8', fg: '#44403C' };

            return (
              <SmoothCollapsibleBox key={route.id} visible={isRouteVisible}>
                <div className="space-y-1.5">
                  {route.sectionTitle && (
                    <div className="text-[11px] font-bold text-[#8C7A6B] pl-0.5">
                      {route.sectionTitle}
                    </div>
                  )}

                  <div
                    className="rounded-[20px] bg-white overflow-hidden shadow-2xs transition-[opacity,border-color] duration-220"
                    style={{
                      opacity: isCoveredForSelected ? 1 : 0.46,
                      border: `1px solid ${
                        selectedPass !== 'ALL' && isCoveredForSelected ? '#A7F3D0' : '#EAE4DC'
                      }`
                    }}
                  >
                    <div className="px-4 py-3.5 space-y-2.5">
                      {/* Header Row */}
                      <div className="flex items-start gap-2.5">
                        <div
                          className="w-[34px] h-[34px] rounded-[10px] flex items-center justify-center shrink-0 transition-colors duration-200"
                          style={{ backgroundColor: tileStyle.bg, color: tileStyle.fg }}
                        >
                          {route.isRail ? (
                            <TrainFront className="w-[18px] h-[18px]" />
                          ) : (
                            <Bus className="w-[18px] h-[18px]" />
                          )}
                        </div>

                        <div className="flex-1 min-w-0">
                          <div className="flex items-start justify-between gap-2">
                            <h3 className="text-[14.5px] font-extrabold text-[#1C1917] leading-[1.3]">
                              {route.title}
                            </h3>
                            <span
                              className="shrink-0 px-2 py-0.5 rounded-full text-[10px] font-bold transition-colors duration-200"
                              style={{ backgroundColor: pillStyle.bg, color: pillStyle.fg }}
                            >
                              {badgeText}
                            </span>
                          </div>
                          <p className="text-[11.5px] text-[#78716C] mt-0.5 leading-snug">
                            {route.subtitle}
                          </p>
                        </div>
                      </div>

                      {/* Warm Washi 3-Column Spec Strip */}
                      <div className="rounded-xl bg-[#FCF8F2] border border-[#F1E7DA] grid grid-cols-[1fr_1fr_1.1fr] divide-x divide-[#F1E7DA]">
                        <div className="px-2 py-2 space-y-0.5">
                          <div className="flex items-center gap-1 text-[10px] font-bold text-[#9A7B64]">
                            <Clock className="w-2.5 h-2.5" />
                            <span>耗时</span>
                          </div>
                          <div className="text-[11.5px] font-bold text-[#1C1917] leading-tight">
                            {route.duration}
                          </div>
                        </div>

                        <div className="px-2 py-2 space-y-0.5">
                          <div className="flex items-center gap-1 text-[10px] font-bold text-[#9A7B64]">
                            <RefreshCw className="w-2.5 h-2.5" />
                            <span>频次</span>
                          </div>
                          <div className="text-[11.5px] font-bold text-[#1C1917] leading-tight">
                            {route.frequency}
                          </div>
                        </div>

                        <div className="px-2 py-2 space-y-0.5">
                          <div className="flex items-center gap-1 text-[10px] font-bold text-[#9A7B64]">
                            <MapPin className="w-2.5 h-2.5" />
                            <span>站台</span>
                          </div>
                          <div className="text-[11.5px] font-bold text-[#1C1917] leading-tight">
                            {route.platform}
                          </div>
                        </div>
                      </div>

                      <p className="text-[12px] text-[#57534E] leading-[1.55]">
                        {route.description}
                      </p>

                      {route.warning && (
                        <div className="flex rounded-r-lg bg-[#FFFBF2] overflow-hidden">
                          <div className="w-[2.5px] bg-[#D97706] shrink-0" />
                          <div className="flex items-start gap-1.5 px-2.5 py-2">
                            <Info className="w-3.5 h-3.5 text-[#D97706] shrink-0 mt-0.5" />
                            <p className="text-[11px] text-[#92400E] leading-[1.5]">
                              {route.warning}
                            </p>
                          </div>
                        </div>
                      )}
                    </div>

                    {/* Crisp Hairline Action Footer */}
                    <div className="border-t border-[#F1ECE5] bg-[#FDFCFA] grid grid-cols-2 divide-x divide-[#F1ECE5]">
                      <button
                        type="button"
                        onClick={() => {
                          const origin =
                            route.preferUserOrigin && userLocation
                              ? `${userLocation.lat},${userLocation.lng}`
                              : route.defaultOrigin;
                          openGoogleMapsTransit(origin, route.destination);
                        }}
                        className="py-2.5 inline-flex items-center justify-center gap-1.5 text-[12px] font-bold text-[#1C1917] active:bg-[#F5F2EC] transition-colors cursor-pointer"
                      >
                        <Navigation className="w-3.5 h-3.5 text-[#57534E]" />
                        <span>实时班次</span>
                      </button>

                      <button
                        type="button"
                        onClick={() =>
                          window.open(route.officialUrl, '_blank', 'noopener,noreferrer')
                        }
                        className="py-2.5 inline-flex items-center justify-center gap-1.5 text-[12px] font-bold text-[#1C1917] active:bg-[#F5F2EC] transition-colors cursor-pointer"
                      >
                        <ExternalLink className="w-3.5 h-3.5 text-[#1C1917]" />
                        <span>官方时刻表</span>
                      </button>
                    </div>
                  </div>
                </div>
              </SmoothCollapsibleBox>
            );
          })}

          {/* Kanazawa Bus Tip Banner when Pass == ALL */}
          {activeSegment === 1 && (
            <SmoothCollapsibleBox visible={selectedPass === 'ALL'}>
              <div className="rounded-2xl bg-[#FFFBF7] border border-[#F1E3D5] px-3.5 py-3 flex items-start gap-2">
                <Info className="w-4 h-4 text-[#C2410C] shrink-0 mt-0.5" />
                <p className="text-[11.5px] text-[#57534E] leading-[1.55]">
                  选车建议：持有 JR 北陆 4 日券时，金泽市内优先走东口 4・5 号站台（西日本 JR 巴士）免费乘车；若当天需高频跑茶屋街、石引或大野港，再补一张 ¥800 一日券。
                </p>
              </div>
            </SmoothCollapsibleBox>
          )}
        </div>
      </div>

      {/* 「去哪怎么坐」Kanazawa Quick Destination Recommendation Bottom Sheet (Portaled above MobileBottomNav) */}
      {showDestSheet &&
        createPortal(
          <div
            role="dialog"
            aria-label="从金泽站出发 · 去哪怎么坐"
            onClick={() => setShowDestSheet(false)}
            className="fixed inset-0 z-[70] bg-slate-900/45 flex items-end justify-center"
          >
            <div
              onClick={(e) => e.stopPropagation()}
              className="animate-sheet-up w-full max-w-lg bg-[#F7F4EF] rounded-t-[26px] shadow-2xl px-4 pt-2.5 space-y-3"
              style={{ paddingBottom: 'calc(22px + env(safe-area-inset-bottom, 0px))' }}
            >
              <div className="flex justify-center">
                <div className="w-10 h-1 rounded-full bg-slate-300" />
              </div>

              <div className="flex items-start justify-between gap-2">
                <div>
                  <h2 className="text-[17px] font-extrabold text-[#1C1917]">
                    从金泽站出发 · 去哪怎么坐
                  </h2>
                  <p className="text-[11.5px] text-[#78716C] mt-0.5">
                    {selectedPass === 'JR_HOKURIKU'
                      ? '当前已选 JR 北陆 4 日券：优先推荐免费站台'
                      : selectedPass === 'KANAZAWA_1DAY'
                        ? '当前已选金泽巴士 1 日券：全市内巴士直乘'
                        : '点选金泽核心片区，立刻看站台与省钱建议'}
                  </p>
                </div>
                <button
                  type="button"
                  onClick={() => setShowDestSheet(false)}
                  className="w-8 h-8 rounded-full bg-white border border-[#EAE4DC] text-[#78716C] flex items-center justify-center cursor-pointer"
                  aria-label="关闭"
                >
                  <X className="w-4 h-4" />
                </button>
              </div>

              {/* 2-Column District Grid */}
              <div className="grid grid-cols-2 gap-2">
                {KANAZAWA_QUICK_DESTS.map((dest, idx) => {
                  const selected = idx === selectedDestIdx;
                  return (
                    <button
                      key={dest.name}
                      type="button"
                      onClick={() => setSelectedDestIdx(idx)}
                      className={`text-left px-3 py-2.5 rounded-[14px] transition-[background-color,border-color] duration-150 cursor-pointer ${
                        selected
                          ? 'bg-[#FFF1F2] border border-[#F4A5B2]'
                          : 'bg-white border border-[#EAE4DC] active:bg-[#FAF7F2]'
                      }`}
                    >
                      <div
                        className={`text-[12.5px] font-extrabold truncate ${
                          selected ? 'text-[#9F1239]' : 'text-[#1C1917]'
                        }`}
                      >
                        {dest.name}
                      </div>
                      <div className="text-[10.5px] text-[#78716C] truncate mt-0.5">
                        {dest.stopHint}
                      </div>
                    </button>
                  );
                })}
              </div>

              {/* Recommendation Result Card */}
              <div className="rounded-2xl bg-white border border-[#EAE4DC] p-3.5 space-y-2.5">
                <div className="flex items-center justify-between gap-2">
                  <span className="text-[13.5px] font-extrabold text-[#1C1917]">推荐乘车方案</span>
                  <span
                    className="px-2 py-0.5 rounded-full text-[10.5px] font-bold"
                    style={{
                      backgroundColor: activeDest.jrFree ? '#ECFDF5' : '#F5F2EC',
                      color: activeDest.jrFree ? '#047857' : '#78716C'
                    }}
                  >
                    {useJrInSheet
                      ? activeDest.jrFree
                        ? 'JR 券可免费坐'
                        : 'JR 券不含 · 需坐北铁'
                      : activeDest.jrFree
                        ? '支持 JR 券 / 1日券'
                        : '北铁线路'}
                  </span>
                </div>

                <p className="text-[12px] text-[#57534E] leading-[1.55]">
                  {useJrInSheet ? activeDest.jrRec : activeDest.normalRec}
                </p>

                <button
                  type="button"
                  onClick={() => {
                    setShowDestSheet(false);
                    const origin = userLocation
                      ? `${userLocation.lat},${userLocation.lng}`
                      : 'Kanazawa Station, Ishikawa, Japan';
                    openGoogleMapsTransit(origin, activeDest.mapDestination);
                  }}
                  className="w-full py-2.5 rounded-[11px] bg-[#FCF8F2] border border-[#EAE4DC] text-[12.5px] font-bold text-[#1C1917] inline-flex items-center justify-center gap-1.5 active:scale-[0.99] transition cursor-pointer"
                >
                  <Navigation className="w-3.5 h-3.5" />
                  <span>打开 Google 地图查下一班</span>
                </button>
              </div>
            </div>
          </div>,
          document.body
        )}
    </div>
  );
}

/**
 * Full-screen interactive Coverage Map Lightbox (hoisted above MobileBottomNav)
 * Supports pinch-to-zoom, pan, double-tap 2.2x reset, long-press save menu & direct download.
 */
export function CoverageMapLightbox({ onClose }: { onClose: () => void }) {
  const [scale, setScale] = useState(1);
  const [offset, setOffset] = useState({ x: 0, y: 0 });
  const [showSaveSheet, setShowSaveSheet] = useState(false);

  const pointersRef = useRef<Map<number, { x: number; y: number }>>(new Map());
  const pinchStartRef = useRef<{ dist: number; scale: number } | null>(null);
  const dragStartRef = useRef<{ x: number; y: number; ox: number; oy: number } | null>(null);
  const lastTapRef = useRef(0);
  const longPressTimerRef = useRef<number | null>(null);

  useEffect(() => {
    const onKey = (e: KeyboardEvent) => {
      if (e.key === 'Escape') {
        if (showSaveSheet) setShowSaveSheet(false);
        else onClose();
      }
    };
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, [onClose, showSaveSheet]);

  const clearLongPress = () => {
    if (longPressTimerRef.current) {
      window.clearTimeout(longPressTimerRef.current);
      longPressTimerRef.current = null;
    }
  };

  const handlePointerDown = (e: React.PointerEvent<HTMLDivElement>) => {
    e.currentTarget.setPointerCapture(e.pointerId);
    pointersRef.current.set(e.pointerId, { x: e.clientX, y: e.clientY });

    if (pointersRef.current.size === 1) {
      dragStartRef.current = { x: e.clientX, y: e.clientY, ox: offset.x, oy: offset.y };
      clearLongPress();
      longPressTimerRef.current = window.setTimeout(() => {
        setShowSaveSheet(true);
      }, 520);
    } else if (pointersRef.current.size === 2) {
      clearLongPress();
      const pts = [...pointersRef.current.values()];
      const dist = Math.hypot(pts[0].x - pts[1].x, pts[0].y - pts[1].y);
      pinchStartRef.current = { dist: Math.max(1, dist), scale };
    }
  };

  const handlePointerMove = (e: React.PointerEvent<HTMLDivElement>) => {
    if (!pointersRef.current.has(e.pointerId)) return;
    pointersRef.current.set(e.pointerId, { x: e.clientX, y: e.clientY });

    if (pointersRef.current.size === 2 && pinchStartRef.current) {
      const pts = [...pointersRef.current.values()];
      const dist = Math.hypot(pts[0].x - pts[1].x, pts[0].y - pts[1].y);
      const nextScale = Math.max(1, Math.min(4, pinchStartRef.current.scale * (dist / pinchStartRef.current.dist)));
      setScale(nextScale);
      if (nextScale <= 1.02) setOffset({ x: 0, y: 0 });
    } else if (pointersRef.current.size === 1 && dragStartRef.current) {
      const dx = e.clientX - dragStartRef.current.x;
      const dy = e.clientY - dragStartRef.current.y;
      if (Math.hypot(dx, dy) > 8) clearLongPress();
      if (scale > 1.02) {
        const limit = 260 * scale;
        setOffset({
          x: Math.max(-limit, Math.min(limit, dragStartRef.current.ox + dx)),
          y: Math.max(-limit, Math.min(limit, dragStartRef.current.oy + dy))
        });
      }
    }
  };

  const handlePointerUp = (e: React.PointerEvent<HTMLDivElement>) => {
    clearLongPress();
    pointersRef.current.delete(e.pointerId);
    if (pointersRef.current.size < 2) pinchStartRef.current = null;
    if (pointersRef.current.size === 0) {
      if (dragStartRef.current) {
        const moved = Math.hypot(e.clientX - dragStartRef.current.x, e.clientY - dragStartRef.current.y);
        if (moved < 10) {
          const now = Date.now();
          if (now - lastTapRef.current < 280) {
            if (scale > 1.05) {
              setScale(1);
              setOffset({ x: 0, y: 0 });
            } else {
              setScale(2.2);
            }
            lastTapRef.current = 0;
          } else {
            lastTapRef.current = now;
          }
        }
      }
      dragStartRef.current = null;
    }
  };

  const triggerDownload = () => {
    const a = document.createElement('a');
    a.href = './images/hokuriku-pass-coverage-map.jpg';
    a.download = 'Hasutabi_Hokuriku_Pass_Map.jpg';
    document.body.appendChild(a);
    a.click();
    document.body.removeChild(a);
    setShowSaveSheet(false);
  };

  return (
    <div
      role="dialog"
      aria-label="JR 北陆 4 日券适用区域覆盖图"
      className="animate-lightbox-in fixed inset-0 z-[75] bg-black flex flex-col select-none"
    >
      {/* Top Floating Bar */}
      <div
        className="absolute inset-x-0 top-0 z-10 flex items-center justify-between px-4 py-3"
        style={{ paddingTop: 'calc(12px + env(safe-area-inset-top, 0px))' }}
      >
        <button
          type="button"
          onClick={onClose}
          aria-label="关闭覆盖图"
          className="w-9 h-9 rounded-full bg-white/15 text-white flex items-center justify-center active:scale-95 transition cursor-pointer"
        >
          <X className="w-5 h-5" />
        </button>

        <span className="text-xs font-bold text-white/90">
          JR 北陆 4 日券适用区域图
        </span>

        <button
          type="button"
          onClick={() => setShowSaveSheet(true)}
          aria-label="更多操作"
          className="w-9 h-9 rounded-full bg-white/15 text-white flex items-center justify-center active:scale-95 transition cursor-pointer"
        >
          <MoreHorizontal className="w-5 h-5" />
        </button>
      </div>

      {/* Pinch-Zoomable Image Stage */}
      <div
        onPointerDown={handlePointerDown}
        onPointerMove={handlePointerMove}
        onPointerUp={handlePointerUp}
        onPointerCancel={handlePointerUp}
        className="flex-1 flex items-center justify-center overflow-hidden touch-none px-2"
      >
        <img
          src="./images/hokuriku-pass-coverage-map.jpg"
          alt="JR 北陆 4 日券适用区域覆盖图"
          draggable={false}
          className="max-w-full max-h-full object-contain will-change-transform transition-transform duration-75"
          style={{
            transform: `translate3d(${offset.x}px, ${offset.y}px, 0) scale(${scale})`
          }}
        />
      </div>

      {/* Bottom Hint */}
      <div
        className="absolute inset-x-0 bottom-0 z-10 flex justify-center pointer-events-none"
        style={{ paddingBottom: 'calc(18px + env(safe-area-inset-bottom, 0px))' }}
      >
        <span className="px-3 py-1 rounded-full bg-white/12 text-[11px] text-white/75">
          双指缩放 · 双击放大 · 长按保存图片
        </span>
      </div>

      {/* Save Sheet */}
      {showSaveSheet && (
        <div
          onClick={() => setShowSaveSheet(false)}
          className="fixed inset-0 z-20 bg-black/50 flex items-end justify-center"
        >
          <div
            onClick={(e) => e.stopPropagation()}
            className="animate-sheet-up w-full max-w-lg bg-[#18181B] rounded-t-[24px] p-4 space-y-2.5"
            style={{ paddingBottom: 'calc(20px + env(safe-area-inset-bottom, 0px))' }}
          >
            <button
              type="button"
              onClick={triggerDownload}
              className="w-full py-3 rounded-2xl bg-rose-600 text-white text-sm font-bold inline-flex items-center justify-center gap-2 active:scale-[0.99] transition cursor-pointer"
            >
              <Download className="w-4 h-4" />
              <span>保存高清覆盖图到本地</span>
            </button>
            <button
              type="button"
              onClick={() => setShowSaveSheet(false)}
              className="w-full py-2.5 rounded-2xl bg-white/10 text-white/85 text-sm font-semibold cursor-pointer"
            >
              取消
            </button>
          </div>
        </div>
      )}
    </div>
  );
}
