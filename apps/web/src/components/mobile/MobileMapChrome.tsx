import { memo, useCallback, useEffect, useMemo, useRef, useState } from 'react';
import {
  Search,
  X,
  MapPin,
  ChevronDown,
  ChevronUp,
  Layers,
  Calendar,
  LocateFixed,
  ImagePlus,
  Plus,
  Check
} from 'lucide-react';
import type {
  CategoryConfig,
  RegionConfig,
  SourceTagId,
  Spot,
  WeekdayCode
} from '../../types';
import { BASEMAPS, PLACE_TYPE_META, type BasemapId } from '../../constants/basemaps';
import { CategoryBar } from '../CategoryBar';
import { useI18n } from '../../i18n/LocaleContext';
import { getSpotTitle } from '../../i18n/translations';
import { useFastTap } from '../../utils/useFastTap';
import { haversineMeters } from '../../utils/geo';
import { formatDistanceShort } from '../../utils/routePlanner';
import { getMobileStrings } from './mobileStrings';

interface MobileMapChromeProps {
  query: string;
  onQueryChange: (q: string) => void;
  regions: RegionConfig[];
  currentRegionId: string;
  onJumpToRegion: (lat: number, lng: number, zoom: number, regionId: string) => void;
  categories: CategoryConfig[];
  activeCategories: Set<SourceTagId>;
  viewportCounts: Record<string, number>;
  onToggleCategory: (id: SourceTagId) => void;
  onResetCategories: () => void;
  allSpots: Spot[];
  visibleSpots: Spot[];
  totalFilteredCount: number;
  selectedSpotId: string | null;
  checkedIds: Set<string>;
  favoriteIds: Set<string>;
  selectedWeekday: WeekdayCode | null;
  userLocation: { lat: number; lng: number } | null;
  basemapId: BasemapId;
  onSelectBasemap: (id: BasemapId) => void;
  mapBearing: number;
  onResetNorth: () => void;
  onLocateUser: () => void;
  onOpenClosedDays: () => void;
  isAdmin: boolean;
  onOpenAdminMedia: () => void;
  onOpenAddSpot?: () => void;
  onSelectSpot: (spot: Spot) => void;
  hasOverlayCard: boolean;
}

function rubberBand(val: number, min: number, max: number): number {
  if (val < min) return min - (1 - Math.exp(-(min - val) / 70)) * 34;
  if (val > max) return max + (1 - Math.exp(-(val - max) / 70)) * 34;
  return val;
}

interface DrawerSpotGridProps {
  spots: Spot[];
  categoryMap: Map<string, CategoryConfig>;
  selectedSpotId: string | null;
  checkedIds: Set<string>;
  selectedWeekday: WeekdayCode | null;
  userLocation: { lat: number; lng: number } | null;
  locale: 'zh' | 'ja' | 'en' | 'ko';
  emptyText: string;
  onSelect: (spot: Spot) => void;
}

const DrawerSpotGrid = memo(function DrawerSpotGrid({
  spots,
  categoryMap,
  selectedSpotId,
  checkedIds,
  selectedWeekday,
  userLocation,
  locale,
  emptyText,
  onSelect
}: DrawerSpotGridProps) {
  const fastTap = useFastTap<string>(14);

  if (spots.length === 0) {
    return <div className="py-10 text-center text-xs text-slate-400">{emptyText}</div>;
  }

  return (
    <div className="grid grid-cols-3 gap-1.5">
      {spots.map((spot) => {
        const cat = categoryMap.get(spot.sourceTag);
        const place = PLACE_TYPE_META[spot.placeType];
        const isSelected = spot.id === selectedSpotId;
        const isChecked = checkedIds.has(spot.id);
        const isClosedDay = selectedWeekday && spot.closedDays?.includes(selectedWeekday);
        const title = getSpotTitle(spot, locale);

        return (
          <button
            key={spot.id}
            type="button"
            {...fastTap(spot.id, () => onSelect(spot))}
            className={`relative aspect-[4/3] rounded-[11px] overflow-hidden text-left cursor-pointer touch-manipulation border active:scale-95 transition-transform ${
              isSelected ? 'border-rose-500 ring-2 ring-rose-400/50' : 'border-slate-200/70'
            }`}
            style={{ backgroundColor: cat?.placeholderColor ?? '#64748b' }}
          >
            {spot.image ? (
              <img
                src={spot.image}
                alt={title}
                decoding="async"
                referrerPolicy="no-referrer"
                style={{ objectPosition: spot.imageFocus || '50% 50%' }}
                className="w-full h-full object-cover"
              />
            ) : (
              <div className="w-full h-full flex items-center justify-center text-lg">
                {place?.emoji ?? '📍'}
              </div>
            )}

            <div className="absolute inset-x-0 bottom-0 bg-gradient-to-t from-black/80 via-black/35 to-transparent px-1.5 pt-4 pb-1 flex items-end justify-between gap-1">
              <div className="text-[10px] font-semibold text-white truncate leading-tight">
                {title}
              </div>
              {userLocation && (
                <span className="shrink-0 text-[8.5px] font-bold text-white/90 bg-black/45 px-1 py-[1px] rounded leading-none">
                  {formatDistanceShort(
                    haversineMeters(userLocation.lat, userLocation.lng, spot.lat, spot.lng)
                  )}
                </span>
              )}
            </div>

            {cat && (
              <span
                className="absolute top-1 left-1 px-1 py-0.5 rounded text-[8px] font-bold text-white leading-none shadow-sm"
                style={{ backgroundColor: cat.color }}
              >
                {cat.short}
              </span>
            )}

            {spot.status === 'closed_permanently' ? (
              <span className="absolute top-1 right-1 px-1 py-0.5 rounded bg-red-600 text-[8px] font-bold text-white leading-none shadow-sm">
                {locale === 'ja' ? '閉店' : locale === 'en' ? 'Closed' : locale === 'ko' ? '폐업' : '已停业'}
              </span>
            ) : isChecked ? (
              <span className="absolute top-1 right-1 w-4 h-4 rounded-full bg-emerald-500 text-white flex items-center justify-center shadow">
                <Check className="w-2.5 h-2.5" strokeWidth={3} />
              </span>
            ) : isClosedDay ? (
              <span className="absolute top-1 right-1 px-1 rounded bg-amber-500 text-[8px] font-bold text-white">
                休
              </span>
            ) : null}
          </button>
        );
      })}
    </div>
  );
});

export function MobileMapChrome({
  query,
  onQueryChange,
  regions,
  currentRegionId,
  onJumpToRegion,
  categories,
  activeCategories,
  viewportCounts,
  onToggleCategory,
  onResetCategories,
  allSpots,
  visibleSpots,
  totalFilteredCount,
  selectedSpotId,
  checkedIds,
  favoriteIds,
  selectedWeekday,
  userLocation,
  basemapId,
  onSelectBasemap,
  mapBearing,
  onResetNorth,
  onLocateUser,
  onOpenClosedDays,
  isAdmin,
  onOpenAdminMedia,
  onOpenAddSpot,
  onSelectSpot,
  hasOverlayCard
}: MobileMapChromeProps) {
  const { locale, t } = useI18n();
  const ms = getMobileStrings(locale);
  const fastTap = useFastTap<string>(16);

  const [regionOpen, setRegionOpen] = useState(false);
  const [basemapOpen, setBasemapOpen] = useState(false);
  const [sheetMode, setSheetMode] = useState<0 | 1>(0); // 0 = Explore, 1 = Wishlist
  const [sortNearest, setSortNearest] = useState(false);
  const [visibleLimit, setVisibleLimit] = useState(18);

  // Pure DOM refs for LITERAL 0-React-re-render 60/120fps GPU spring physics
  const sheetRef = useRef<HTMLDivElement | null>(null);
  const scrimRef = useRef<HTMLDivElement | null>(null);
  const maskRef = useRef<HTMLDivElement | null>(null);
  const chevRef = useRef<HTMLSpanElement | null>(null);
  const handleBarRef = useRef<HTMLDivElement | null>(null);
  const toggleTextRef = useRef<HTMLSpanElement | null>(null);

  const maxOpenPx = useMemo(() => {
    if (typeof window === 'undefined') return 410;
    return Math.min(410, Math.max(300, Math.round(window.innerHeight * 0.56)));
  }, []);
  const halfOpenPx = useMemo(() => Math.round(maxOpenPx * 0.57), [maxOpenPx]);
  const detents = useMemo(() => [0, halfOpenPx, maxOpenPx], [halfOpenPx, maxOpenPx]);

  const physRef = useRef({
    pos: 0,
    target: 0,
    dragging: false,
    rawDragPos: 0,
    lastY: 0,
    lastT: 0,
    dragVel: 0,
    wasOpen: false,
    wasFull: false
  });

  const collapseLabelRef = useRef(ms.collapseList);
  const pullUpLabelRef = useRef(ms.pullUpHint);
  collapseLabelRef.current = ms.collapseList;
  pullUpLabelRef.current = ms.pullUpHint;

  const syncChromeForPos = useCallback(
    (p: number) => {
      const openNow = p > 24;
      if (openNow !== physRef.current.wasOpen) {
        physRef.current.wasOpen = openNow;
        if (chevRef.current) {
          chevRef.current.style.transform = openNow ? 'rotate(180deg)' : 'rotate(0deg)';
        }
        if (toggleTextRef.current) {
          toggleTextRef.current.textContent = openNow
            ? collapseLabelRef.current
            : pullUpLabelRef.current;
        }
        if (maskRef.current) {
          maskRef.current.style.opacity = openNow ? '1' : '0';
        }
      }
      const fullNow = p > halfOpenPx + (maxOpenPx - halfOpenPx) * 0.45;
      if (fullNow !== physRef.current.wasFull) {
        physRef.current.wasFull = fullNow;
        if (scrimRef.current) {
          scrimRef.current.style.opacity = fullNow ? '0.14' : '0';
        }
      }
    },
    [halfOpenPx, maxOpenPx]
  );

  // 100% Hardware Compositor-Thread animation (zero JS rAF frames -> locked 120Hz on Xiaomi 14!)
  const springTo = useCallback(
    (targetPos: number, initialVel = 0, instant = false) => {
      const st = physRef.current;
      const dist = Math.abs(targetPos - st.pos);
      st.target = targetPos;
      st.pos = targetPos;
      const translateY = maxOpenPx - targetPos;

      const el = sheetRef.current;
      if (el) {
        if (instant || dist < 1) {
          el.style.transition = 'none';
          el.style.transform = `translate3d(0, ${translateY.toFixed(1)}px, 0)`;
        } else {
          // Velocity-adaptive duration (220ms–360ms) with critically-damped iOS/Compose curve
          const speedBoost = Math.min(120, Math.abs(initialVel) * 0.08);
          const durMs = Math.round(Math.max(210, Math.min(360, 260 + dist * 0.24 - speedBoost)));
          el.style.transition = `transform ${durMs}ms cubic-bezier(0.22, 1, 0.36, 1)`;
          el.style.transform = `translate3d(0, ${translateY.toFixed(1)}px, 0)`;
        }
      }
      syncChromeForPos(targetPos);
    },
    [maxOpenPx, syncChromeForPos]
  );

  // Initialize collapsed position on mount
  useEffect(() => {
    springTo(0, 0, true);
  }, [springTo]);

  // Reset rendered batch size when switching tabs/search
  useEffect(() => {
    setVisibleLimit(18);
  }, [sheetMode, query]);

  // Auto-open to half detent when user types a search query
  useEffect(() => {
    if (query.trim().length > 0) {
      setSheetMode(0);
      if (physRef.current.pos < halfOpenPx * 0.7) {
        springTo(halfOpenPx);
      }
    }
  }, [query, halfOpenPx, springTo]);

  const handlePointerDown = (e: React.PointerEvent<HTMLDivElement>) => {
    if ((e.target as HTMLElement).closest('button')) return;
    const st = physRef.current;
    const el = sheetRef.current;
    // If grabbed mid-transition, capture exact live hardware-composited Y position with 0 jump
    if (el) {
      const matrix = new DOMMatrixReadOnly(window.getComputedStyle(el).transform);
      const liveTranslateY = Number.isFinite(matrix.m42) ? matrix.m42 : maxOpenPx - st.pos;
      st.pos = Math.max(0, Math.min(maxOpenPx, maxOpenPx - liveTranslateY));
      el.style.transition = 'none';
      el.style.transform = `translate3d(0, ${liveTranslateY.toFixed(1)}px, 0)`;
    }
    st.dragging = true;
    st.dragVel = 0;
    st.rawDragPos = st.pos;
    st.lastY = e.clientY;
    st.lastT = performance.now();
    if (handleBarRef.current) {
      handleBarRef.current.style.width = '48px';
      handleBarRef.current.style.backgroundColor = '#94a3b8';
    }
    e.currentTarget.setPointerCapture(e.pointerId);
  };

  const handlePointerMove = (e: React.PointerEvent<HTMLDivElement>) => {
    const st = physRef.current;
    if (!st.dragging) return;
    const now = performance.now();
    const dy = st.lastY - e.clientY; // positive when dragging UP
    const dt = Math.max(1, now - st.lastT) / 1000;
    st.dragVel = st.dragVel * 0.5 + (dy / dt) * 0.5;
    st.rawDragPos += dy;
    st.pos = rubberBand(st.rawDragPos, 0, maxOpenPx);
    st.lastY = e.clientY;
    st.lastT = now;
    if (sheetRef.current) {
      const translateY = maxOpenPx - st.pos;
      sheetRef.current.style.transform = `translate3d(0, ${translateY.toFixed(1)}px, 0)`;
    }
    syncChromeForPos(st.pos);
  };

  const finishDrag = (e?: React.PointerEvent<HTMLDivElement>) => {
    const st = physRef.current;
    if (e && e.currentTarget.hasPointerCapture(e.pointerId)) {
      try {
        e.currentTarget.releasePointerCapture(e.pointerId);
      } catch {
        // ignore
      }
    }
    if (!st.dragging) return;
    st.dragging = false;
    if (handleBarRef.current) {
      handleBarRef.current.style.width = '40px';
      handleBarRef.current.style.backgroundColor = '#cbd5e1';
    }

    const projected = st.pos + st.dragVel * 0.15;
    let best = detents[0];
    let bestDist = Infinity;
    for (const d of detents) {
      const dist = Math.abs(projected - d);
      if (dist < bestDist) {
        bestDist = dist;
        best = d;
      }
    }
    springTo(best, Math.max(-1800, Math.min(1800, st.dragVel)));
  };

  const currentRegion = regions.find((r) => r.id === currentRegionId);
  const currentRegionLabel =
    currentRegion?.id === 'kanazawa'
      ? locale === 'en'
        ? 'Kanazawa'
        : locale === 'ko'
          ? '가나자와'
          : locale === 'ja'
            ? '金沢市'
            : '金泽市'
      : currentRegion?.name || (locale === 'en' ? 'Kanazawa' : '金泽市');

  const categoryMap = useMemo(
    () => new Map(categories.map((c) => [c.id, c])),
    [categories]
  );
  const wishlistSpots = useMemo(
    () => allSpots.filter((s) => favoriteIds.has(s.id)),
    [allSpots, favoriteIds]
  );
  const sheetSpots = useMemo(() => {
    const base = sheetMode === 0 ? visibleSpots : wishlistSpots;
    if (!sortNearest || !userLocation) return base;
    return [...base].sort(
      (a, b) =>
        haversineMeters(userLocation.lat, userLocation.lng, a.lat, a.lng) -
        haversineMeters(userLocation.lat, userLocation.lng, b.lat, b.lng)
    );
  }, [sheetMode, visibleSpots, wishlistSpots, sortNearest, userLocation]);
  const slicedSheetSpots = useMemo(
    () => sheetSpots.slice(0, visibleLimit),
    [sheetSpots, visibleLimit]
  );
  const handleSelectGridSpot = useCallback(
    (spot: Spot) => {
      springTo(0);
      onSelectSpot(spot);
    },
    [springTo, onSelectSpot]
  );

  const normalizedBearing = ((mapBearing % 360) + 360) % 360;
  const isOffNorth = normalizedBearing > 1 && normalizedBearing < 359;

  const exploreLabel =
    locale === 'en' ? 'Explore' : locale === 'ja' ? '探索' : locale === 'ko' ? '탐색' : '探索';
  const wishLabel =
    locale === 'en' ? 'Wishlist' : locale === 'ja' ? '行きたい' : locale === 'ko' ? '찜' : '想去';

  return (
    <>
      {/* Top Integrated Pill Search Bar + Horizontal Category Pills */}
      <div
        className="pointer-events-none fixed left-3 right-3 z-20 flex flex-col gap-2"
        style={{ top: 'calc(10px + env(safe-area-inset-top, 0px))' }}
      >
        <div className="pointer-events-auto relative">
          <div className="hud-surface flex items-center h-11 rounded-full px-2 shadow-[0_6px_20px_rgba(15,23,42,0.09)]">
            <button
              type="button"
              {...fastTap('region-toggle', () => {
                setRegionOpen((v) => !v);
                setBasemapOpen(false);
              })}
              className="shrink-0 flex items-center gap-1 pl-2 pr-2.5 h-8 rounded-full text-xs font-bold text-slate-800 active:bg-slate-100 cursor-pointer"
            >
              <MapPin className="w-3.5 h-3.5 text-rose-600 shrink-0" />
              <span className="max-w-[74px] truncate">{currentRegionLabel}</span>
              <ChevronDown className="w-3 h-3 text-slate-400" />
            </button>

            <div className="w-px h-4 bg-slate-200 shrink-0" />

            <input
              type="text"
              value={query}
              onChange={(e) => onQueryChange(e.target.value)}
              placeholder={t.searchPlaceholder}
              aria-label={t.searchAria}
              className="flex-1 min-w-0 bg-transparent px-2.5 text-[13px] text-slate-800 placeholder:text-slate-400 focus:outline-none"
            />

            {query ? (
              <button
                type="button"
                {...fastTap('clear-search', () => {
                  onQueryChange('');
                  springTo(0);
                })}
                aria-label={t.clearSearch}
                className="w-7 h-7 mr-1 rounded-full bg-slate-200/80 text-slate-600 flex items-center justify-center cursor-pointer"
              >
                <X className="w-3.5 h-3.5" />
              </button>
            ) : (
              <div className="w-8 h-8 flex items-center justify-center text-slate-400 shrink-0">
                <Search className="w-4 h-4" />
              </div>
            )}
          </div>
        </div>

        <CategoryBar
          categories={categories}
          activeCategories={activeCategories}
          viewportCounts={viewportCounts}
          onToggleCategory={onToggleCategory}
          onResetCategories={onResetCategories}
        />
      </div>

      {/* App-Style Bottom Sheet for Region & Kanazawa 9 Sub-Areas */}
      {regionOpen && (
        <div
          role="dialog"
          aria-label="选择巡礼地区"
          onClick={() => setRegionOpen(false)}
          className="fixed inset-0 z-50 bg-slate-900/40 flex items-end justify-center"
        >
          <div
            onClick={(e) => e.stopPropagation()}
            className="animate-sheet-up w-full max-w-lg bg-[#F6F5F2] rounded-t-[26px] shadow-2xl flex flex-col max-h-[82dvh]"
            style={{ paddingBottom: 'calc(18px + env(safe-area-inset-bottom, 0px))' }}
          >
            <div className="pt-2.5 pb-1.5 flex justify-center shrink-0">
              <div className="w-10 h-1 rounded-full bg-slate-300" />
            </div>
            <div className="px-4 pb-3 flex items-center justify-between shrink-0">
              <div>
                <h2 className="text-[18px] font-extrabold text-slate-900">选择巡礼地区</h2>
                <p className="text-[11px] text-slate-500 mt-0.5">支持一键飞跃金泽各大热门圣地商圈</p>
              </div>
              <button
                type="button"
                onClick={() => setRegionOpen(false)}
                className="w-8 h-8 rounded-full bg-white border border-slate-200/80 text-slate-500 flex items-center justify-center cursor-pointer"
                aria-label="关闭"
              >
                <X className="w-4 h-4" />
              </button>
            </div>

            <div className="flex-1 overflow-y-auto px-4 pb-2 space-y-3 overscroll-contain">
              {/* Kanazawa Sub-Areas Quick Jump Card */}
              {regions.find((r) => r.id === 'kanazawa')?.subAreas && (
                <div className="bg-white rounded-[20px] border border-slate-200/80 p-3 space-y-2">
                  <div className="text-[11px] font-bold text-slate-500">金泽市内热门子区域</div>
                  <div className="flex flex-wrap gap-1.5">
                    {regions
                      .find((r) => r.id === 'kanazawa')!
                      .subAreas!.map((sub) => (
                        <button
                          key={sub.id}
                          type="button"
                          onClick={() => {
                            onJumpToRegion(sub.lat, sub.lng, sub.zoom, 'kanazawa');
                            setRegionOpen(false);
                          }}
                          className="px-2.5 py-1.5 rounded-full bg-[#F6F5F2] hover:bg-rose-50 hover:text-rose-700 border border-slate-200/70 text-[11.5px] font-semibold text-slate-700 active:scale-95 transition cursor-pointer"
                        >
                          {sub.name}
                        </button>
                      ))}
                  </div>
                </div>
              )}

              {/* All Regions List Card */}
              <div className="bg-white rounded-[20px] border border-slate-200/80 overflow-hidden divide-y divide-slate-100">
                {regions.map((region) => {
                  const active = region.id === currentRegionId;
                  return (
                    <button
                      key={region.id}
                      type="button"
                      onClick={() => {
                        onJumpToRegion(region.lat, region.lng, region.zoom, region.id);
                        setRegionOpen(false);
                      }}
                      className={`w-full text-left px-4 py-3 text-[13.5px] flex items-center justify-between cursor-pointer transition-colors ${
                        active ? 'bg-rose-50/70 text-rose-700 font-bold' : 'text-slate-800 active:bg-slate-50'
                      }`}
                    >
                      <div className="min-w-0">
                        <span className="truncate">{region.name}</span>
                        {region.nameJa && region.nameJa !== region.name && (
                          <span className="ml-2 text-[11px] text-slate-400 font-normal">{region.nameJa}</span>
                        )}
                      </div>
                      <div className="flex items-center gap-1.5 shrink-0">
                        {region.id === 'kanazawa' && (
                          <span className="text-[10px] px-2 py-0.5 rounded-full bg-rose-100 text-rose-600 font-semibold">
                            默认
                          </span>
                        )}
                        {active && <Check className="w-4 h-4 text-rose-600" />}
                      </div>
                    </button>
                  );
                })}
              </div>
            </div>
          </div>
        </div>
      )}

      {/* Subtle Map Depth Scrim (compositor-only CSS opacity transition, never mutated per-frame) */}
      <div
        ref={scrimRef}
        aria-hidden="true"
        className="pointer-events-none fixed inset-0 z-15 bg-slate-900 transition-opacity duration-200 ease-out"
        style={{ opacity: 0 }}
      />

      {/* Right-Side Floating Vertical Action Stack (GPU transform only, no layout reflow) */}
      <div
        className={`fixed right-3 z-20 flex flex-col items-end gap-2 will-change-transform transition-[transform,opacity] duration-300 ease-[cubic-bezier(0.32,0.72,0,1)] ${
          hasOverlayCard ? 'pointer-events-none opacity-0 translate-x-6' : 'opacity-100'
        }`}
        style={{
          bottom: 'calc(154px + env(safe-area-inset-bottom, 0px))'
        }}
      >
        {basemapOpen && (
          <div className="hud-popover animate-menu-pop rounded-2xl p-1.5 flex flex-col gap-1 min-w-[138px]">
            {BASEMAPS.map((bm) => (
              <button
                key={bm.id}
                type="button"
                onClick={() => {
                  onSelectBasemap(bm.id);
                  setBasemapOpen(false);
                }}
                className={`text-left px-3 py-2 rounded-xl text-xs cursor-pointer transition-colors ${
                  basemapId === bm.id
                    ? 'bg-rose-600 text-white font-semibold'
                    : 'text-slate-700 active:bg-slate-100'
                }`}
              >
                {t.basemaps[bm.id]}
              </button>
            ))}
          </div>
        )}

        {isOffNorth && (
          <button
            type="button"
            {...fastTap('reset-north', onResetNorth)}
            aria-label={t.resetNorth}
            title={t.resetNorth}
            className="animate-panel-enter w-10 h-10 rounded-full bg-white/95 border border-slate-200/80 shadow-md flex items-center justify-center active:scale-95 transition-transform cursor-pointer"
          >
            <svg
              viewBox="0 0 24 24"
              className="w-5 h-5 will-change-transform"
              style={{ transform: `rotate(${-mapBearing}deg)` }}
              aria-hidden="true"
            >
              <polygon points="12,2 16,12 8,12" fill="#E11D48" />
              <polygon points="12,22 16,12 8,12" fill="#CBD5E1" />
              <circle cx="12" cy="12" r="1.8" fill="#FFFFFF" />
            </svg>
          </button>
        )}

        {isAdmin && onOpenAddSpot && (
          <button
            type="button"
            {...fastTap('add-spot', onOpenAddSpot)}
            aria-label="新增巡礼地点"
            className="w-10 h-10 rounded-full bg-white/95 border border-rose-200 text-rose-600 shadow-md flex items-center justify-center active:scale-95 transition-transform cursor-pointer"
          >
            <Plus className="w-[19px] h-[19px]" />
          </button>
        )}

        {isAdmin && (
          <button
            type="button"
            {...fastTap('admin-media', onOpenAdminMedia)}
            aria-label={t.mediaManager}
            className="w-10 h-10 rounded-full bg-rose-50 border border-rose-200/90 text-rose-600 shadow-md flex items-center justify-center active:scale-95 transition-transform cursor-pointer"
          >
            <ImagePlus className="w-[18px] h-[18px]" />
          </button>
        )}

        <button
          type="button"
          {...fastTap('basemap-toggle', () => {
            setBasemapOpen((v) => !v);
            setRegionOpen(false);
          })}
          aria-label={t.switchBasemap}
          className={`w-10 h-10 rounded-full shadow-md flex items-center justify-center active:scale-95 transition-transform cursor-pointer ${
            basemapOpen
              ? 'bg-rose-600 text-white'
              : 'bg-white/95 border border-slate-200/80 text-slate-700'
          }`}
        >
          <Layers className="w-[18px] h-[18px]" />
        </button>

        <button
          type="button"
          {...fastTap('closed-days', onOpenClosedDays)}
          aria-label={ms.kanazawaClosedTitle}
          className={`relative w-10 h-10 rounded-full shadow-md flex items-center justify-center active:scale-95 transition-transform cursor-pointer ${
            selectedWeekday ? 'bg-amber-500 text-white' : 'bg-slate-900 text-white'
          }`}
        >
          <Calendar className="w-[18px] h-[18px]" />
          {selectedWeekday && (
            <span className="absolute -top-1 -right-1 px-1 h-4 rounded-full bg-rose-600 text-[9px] font-bold text-white flex items-center justify-center">
              {ms.weekdaysShort[selectedWeekday]}
            </span>
          )}
        </button>

        <button
          type="button"
          {...fastTap('locate-user', onLocateUser)}
          aria-label={t.locateMe}
          className="w-10 h-10 rounded-full bg-white/95 border border-slate-200/80 text-slate-700 shadow-md flex items-center justify-center active:scale-95 transition-transform cursor-pointer"
        >
          <LocateFixed className="w-[18px] h-[18px]" />
        </button>
      </div>

      {/* Apple Maps-Grade Zero-Re-Render GPU Spring Bottom Drawer (kept mounted -> smooth cross-slide with overlays!) */}
      <div
        className={`fixed inset-x-0 bottom-0 z-20 pointer-events-none transition-[transform,opacity] duration-300 ease-[cubic-bezier(0.32,0.72,0,1)] ${
          hasOverlayCard ? 'translate-y-[120%] opacity-0' : 'translate-y-0 opacity-100'
        }`}
      >
        <div
          ref={sheetRef}
          onTransitionEnd={(e) => {
            if (e.target === sheetRef.current && e.propertyName === 'transform') {
              sheetRef.current.style.transition = 'none';
            }
          }}
          className="pointer-events-auto mx-auto max-w-[480px] bg-white rounded-t-[26px] shadow-[0_-2px_12px_rgba(15,23,42,0.08)] border-t border-slate-200/70 will-change-transform flex flex-col"
          style={{
            height: `${maxOpenPx + 148}px`,
            paddingBottom: 'calc(84px + env(safe-area-inset-bottom, 0px))',
            transform: `translate3d(0, ${maxOpenPx}px, 0)`,
            backfaceVisibility: 'hidden',
            contain: 'layout paint style'
          }}
        >
          {/* Draggable Header: Handle + GPU-Sliding Explore/Wishlist Pill + Expand Toggle */}
          <div
            onPointerDown={handlePointerDown}
            onPointerMove={handlePointerMove}
            onPointerUp={finishDrag}
            onPointerCancel={finishDrag}
            className="px-3.5 pt-2 pb-2.5 select-none touch-none cursor-grab active:cursor-grabbing shrink-0"
          >
            <div className="flex justify-center py-1 mb-1.5">
              <div
                ref={handleBarRef}
                className="h-1 rounded-full transition-[width,background-color] duration-150"
                style={{ width: '40px', backgroundColor: '#cbd5e1' }}
              />
            </div>

            <div className="flex items-center justify-between gap-1.5">
              {/* GPU-Sliding Segmented Pill (探索 | 想去) */}
              <div className="relative inline-grid grid-cols-2 p-[3px] rounded-full bg-slate-100 min-w-[148px]">
                <div
                  aria-hidden="true"
                  className="pointer-events-none absolute top-[3px] bottom-[3px] left-[3px] w-[calc(50%-3px)] rounded-full bg-white shadow-xs transition-transform duration-300 ease-[cubic-bezier(0.32,0.72,0,1)] will-change-transform"
                  style={{ transform: `translate3d(${sheetMode * 100}%, 0, 0)` }}
                />
                <button
                  type="button"
                  {...fastTap('sheet-explore', () => {
                    setSheetMode(0);
                    if (physRef.current.pos < halfOpenPx * 0.5) springTo(halfOpenPx);
                  })}
                  className={`relative z-10 px-2.5 py-1 rounded-full text-[11px] cursor-pointer transition-colors whitespace-nowrap ${
                    sheetMode === 0 ? 'font-bold text-slate-900' : 'font-medium text-slate-500'
                  }`}
                >
                  {exploreLabel} ({query.trim() ? totalFilteredCount : visibleSpots.length})
                </button>
                <button
                  type="button"
                  {...fastTap('sheet-wish', () => {
                    setSheetMode(1);
                    if (physRef.current.pos < halfOpenPx * 0.5) springTo(halfOpenPx);
                  })}
                  className={`relative z-10 px-2.5 py-1 rounded-full text-[11px] cursor-pointer transition-colors whitespace-nowrap ${
                    sheetMode === 1 ? 'font-bold text-slate-900' : 'font-medium text-slate-500'
                  }`}
                >
                  {wishLabel} ({favoriteIds.size})
                </button>
              </div>

              <div className="flex items-center gap-1 shrink-0">
                <button
                  type="button"
                  {...fastTap('sheet-nearest', () => {
                    if (!userLocation) {
                      onLocateUser();
                      setSortNearest(true);
                    } else {
                      setSortNearest((v) => !v);
                    }
                    if (physRef.current.pos < halfOpenPx * 0.5) springTo(halfOpenPx);
                  })}
                  className={`px-2 py-1 rounded-full text-[10.5px] font-bold transition cursor-pointer ${
                    sortNearest && userLocation
                      ? 'bg-[#FFF1F2] text-[#9F1239] border border-[#F4A5B2]'
                      : 'bg-slate-100 text-slate-500 active:bg-slate-200'
                  }`}
                >
                  最近
                </button>
                <button
                  type="button"
                  {...fastTap('sheet-toggle', () => springTo(physRef.current.wasOpen ? 0 : halfOpenPx))}
                  className="inline-flex items-center gap-0.5 px-2 py-1 rounded-full text-xs font-semibold text-slate-500 active:bg-slate-100 cursor-pointer shrink-0"
                >
                  <span ref={toggleTextRef}>{ms.pullUpHint}</span>
                  <span
                    ref={chevRef}
                    className="inline-flex transition-transform duration-300 ease-[cubic-bezier(0.32,0.72,0,1)]"
                  >
                    <ChevronUp className="w-4 h-4" />
                  </span>
                </button>
              </div>
            </div>
          </div>

          {/* Memoized, content-visibility-free 3-column thumbnail grid (zero decode stalls on drag!) */}
          <div
            onPointerDownCapture={() => {
              // If the user taps a card while the drawer's CSS ease-out tail is still settling,
              // immediately lock the sheet at its target Y so Chrome never suppresses the first tap.
              const el = sheetRef.current;
              const st = physRef.current;
              if (el && !st.dragging && el.style.transition && el.style.transition !== 'none') {
                const targetTranslateY = maxOpenPx - st.target;
                el.style.transition = 'none';
                el.style.transform = `translate3d(0, ${targetTranslateY.toFixed(1)}px, 0)`;
              }
            }}
            onScroll={(e) => {
              const el = e.currentTarget;
              if (
                visibleLimit < sheetSpots.length &&
                el.scrollTop + el.clientHeight >= el.scrollHeight - 180
              ) {
                setVisibleLimit((n) => Math.min(sheetSpots.length, n + 24));
              }
            }}
            className="flex-1 px-3 pb-16 overflow-y-auto overscroll-contain"
          >
            <DrawerSpotGrid
              spots={slicedSheetSpots}
              categoryMap={categoryMap}
              selectedSpotId={selectedSpotId}
              checkedIds={checkedIds}
              selectedWeekday={selectedWeekday}
              userLocation={userLocation}
              locale={locale}
              emptyText={sheetMode === 0 ? t.noSpotsInView : '还没有收藏想去的地标'}
              onSelect={handleSelectGridSpot}
            />
          </div>
        </div>
      </div>

      {/* Soft white-mist fade mask behind the floating bottom nav bar (compositor-only CSS opacity) */}
      <div
        ref={maskRef}
        aria-hidden="true"
        className={`pointer-events-none fixed inset-x-0 bottom-0 z-25 h-[106px] transition-opacity duration-200 ease-out ${
          hasOverlayCard ? 'hidden' : ''
        }`}
        style={{
          opacity: 0,
          background:
            'linear-gradient(to bottom, rgba(255,255,255,0) 0%, rgba(255,255,255,0.88) 42%, rgba(255,255,255,0.99) 76%, #ffffff 100%)'
        }}
      />
    </>
  );
}
