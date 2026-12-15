import { useEffect, useRef, useState } from 'react';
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
  visibleSpots: Spot[];
  totalFilteredCount: number;
  selectedSpotId: string | null;
  checkedIds: Set<string>;
  selectedWeekday: WeekdayCode | null;
  basemapId: BasemapId;
  onSelectBasemap: (id: BasemapId) => void;
  mapBearing: number;
  onResetNorth: () => void;
  onLocateUser: () => void;
  onOpenClosedDays: () => void;
  isAdmin: boolean;
  onOpenAdminMedia: () => void;
  onSelectSpot: (spot: Spot) => void;
  hasOverlayCard: boolean;
}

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
  visibleSpots,
  totalFilteredCount,
  selectedSpotId,
  checkedIds,
  selectedWeekday,
  basemapId,
  onSelectBasemap,
  mapBearing,
  onResetNorth,
  onLocateUser,
  onOpenClosedDays,
  isAdmin,
  onOpenAdminMedia,
  onSelectSpot,
  hasOverlayCard
}: MobileMapChromeProps) {
  const { locale, t } = useI18n();
  const ms = getMobileStrings(locale);

  const [regionOpen, setRegionOpen] = useState(false);
  const [basemapOpen, setBasemapOpen] = useState(false);
  const [drawerExpanded, setDrawerExpanded] = useState(false);
  const touchStartYRef = useRef<number | null>(null);

  // Auto-expand drawer when user enters a search query so global results show immediately
  useEffect(() => {
    if (query.trim().length > 0) {
      setDrawerExpanded(true);
    }
  }, [query]);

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

  const categoryMap = new Map(categories.map((c) => [c.id, c]));
  const normalizedBearing = ((mapBearing % 360) + 360) % 360;
  const isOffNorth = normalizedBearing > 1 && normalizedBearing < 359;

  const handleTouchStart = (e: React.TouchEvent) => {
    touchStartYRef.current = e.touches[0]?.clientY ?? null;
  };

  const handleTouchEnd = (e: React.TouchEvent) => {
    if (touchStartYRef.current === null) return;
    const endY = e.changedTouches[0]?.clientY ?? touchStartYRef.current;
    const delta = endY - touchStartYRef.current;
    touchStartYRef.current = null;
    if (delta < -28) setDrawerExpanded(true);
    else if (delta > 28) setDrawerExpanded(false);
  };

  return (
    <>
      {/* Top Integrated Pill Search Bar + Horizontal Category Pills */}
      <div
        className="pointer-events-none fixed left-3 right-3 z-20 flex flex-col gap-2"
        style={{ top: 'calc(10px + env(safe-area-inset-top, 0px))' }}
      >
        {/* Integrated Region + Search Pill */}
        <div className="pointer-events-auto relative">
          <div className="hud-surface flex items-center h-11 rounded-full px-2 shadow-[0_6px_20px_rgba(15,23,42,0.09)]">
            <button
              type="button"
              onClick={() => {
                setRegionOpen((v) => !v);
                setBasemapOpen(false);
              }}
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
                onClick={() => {
                  onQueryChange('');
                  setDrawerExpanded(false);
                }}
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

          {/* Region Jump Popover */}
          {regionOpen && (
            <div className="hud-popover animate-menu-pop mt-1.5 rounded-2xl p-1.5 max-h-[50dvh] overflow-y-auto w-56">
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
                    className={`w-full text-left px-3 py-2 rounded-xl text-xs flex items-center justify-between cursor-pointer ${
                      active
                        ? 'bg-rose-50 text-rose-700 font-bold'
                        : 'text-slate-700 active:bg-slate-100'
                    }`}
                  >
                    <span className="truncate">{region.name}</span>
                    {region.id === 'kanazawa' && (
                      <span className="text-[10px] px-1.5 py-0.5 rounded-full bg-rose-100 text-rose-600 font-semibold">
                        默认
                      </span>
                    )}
                  </button>
                );
              })}
            </div>
          )}
        </div>

        {/* Horizontal Character Category Pill Bar */}
        <CategoryBar
          categories={categories}
          activeCategories={activeCategories}
          viewportCounts={viewportCounts}
          onToggleCategory={onToggleCategory}
          onResetCategories={onResetCategories}
        />
      </div>

      {/* Right-Side Floating Vertical Action Stack (Kotlin style) */}
      {!hasOverlayCard && (
        <div
          className="fixed right-3 z-20 flex flex-col items-end gap-2 transition-all duration-200"
          style={{
            bottom: drawerExpanded
              ? 'calc(60dvh + 90px)'
              : 'calc(146px + env(safe-area-inset-bottom, 0px))'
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
              onClick={onResetNorth}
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

          {isAdmin && (
            <button
              type="button"
              onClick={onOpenAdminMedia}
              aria-label={t.mediaManager}
              className="w-10 h-10 rounded-full bg-rose-50 border border-rose-200/90 text-rose-600 shadow-md flex items-center justify-center active:scale-95 transition-transform cursor-pointer"
            >
              <ImagePlus className="w-[18px] h-[18px]" />
            </button>
          )}

          <button
            type="button"
            onClick={() => {
              setBasemapOpen((v) => !v);
              setRegionOpen(false);
            }}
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
            onClick={onOpenClosedDays}
            aria-label={ms.kanazawaClosedTitle}
            className={`relative w-10 h-10 rounded-full shadow-md flex items-center justify-center active:scale-95 transition-transform cursor-pointer ${
              selectedWeekday
                ? 'bg-amber-500 text-white'
                : 'bg-slate-900 text-white'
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
            onClick={onLocateUser}
            aria-label={t.locateMe}
            className="w-10 h-10 rounded-full bg-white/95 border border-slate-200/80 text-slate-700 shadow-md flex items-center justify-center active:scale-95 transition-transform cursor-pointer"
          >
            <LocateFixed className="w-[18px] h-[18px]" />
          </button>
        </div>
      )}

      {/* Flush Pull-Up Spot Peek Drawer (right above floating bottom nav) */}
      {!hasOverlayCard && (
        <div
          className="fixed left-3 right-3 z-20 mx-auto max-w-[460px] bg-white/98 backdrop-blur-md rounded-2xl shadow-[0_10px_28px_rgba(15,23,42,0.13)] border border-slate-200/80 overflow-hidden transition-all duration-300 ease-[cubic-bezier(0.22,1,0.36,1)]"
          style={{
            bottom: 'calc(84px + env(safe-area-inset-bottom, 0px))'
          }}
        >
          {/* Touch-draggable handle + header bar */}
          <div
            onTouchStart={handleTouchStart}
            onTouchEnd={handleTouchEnd}
            onClick={() => setDrawerExpanded((v) => !v)}
            className="px-3.5 pt-1.5 pb-2 cursor-pointer select-none"
          >
            <div className="w-8 h-1 rounded-full bg-slate-300 mx-auto mb-1.5" />
            <div className="flex items-center justify-between gap-2">
              <div className="flex items-center gap-2 min-w-0">
                <span className="text-xs font-bold text-slate-800 truncate">
                  {query.trim()
                    ? ms.searchResultsCount(totalFilteredCount)
                    : ms.spotsInView(visibleSpots.length)}
                </span>
                {selectedWeekday && (
                  <span className="px-1.5 py-0.5 rounded-full bg-amber-100 text-amber-800 text-[10px] font-semibold shrink-0">
                    {ms.weekdaysShort[selectedWeekday]}
                  </span>
                )}
              </div>
              <span className="inline-flex items-center gap-0.5 text-[11px] font-semibold text-rose-600 shrink-0">
                {drawerExpanded ? (
                  <>
                    <span>{ms.collapseList}</span>
                    <ChevronDown className="w-3.5 h-3.5" />
                  </>
                ) : (
                  <>
                    <span>{ms.pullUpHint}</span>
                    <ChevronUp className="w-3.5 h-3.5" />
                  </>
                )}
              </span>
            </div>
          </div>

          {/* Expanded 3-column thumbnail grid */}
          {drawerExpanded && (
            <div className="px-2.5 pb-2.5 max-h-[46dvh] overflow-y-auto border-t border-slate-100 pt-2">
              {visibleSpots.length === 0 ? (
                <div className="py-8 text-center text-xs text-slate-400">
                  {t.noSpotsInView}
                </div>
              ) : (
                <div className="grid grid-cols-3 gap-1.5">
                  {visibleSpots.slice(0, 60).map((spot) => {
                    const cat = categoryMap.get(spot.sourceTag);
                    const place = PLACE_TYPE_META[spot.placeType];
                    const isSelected = spot.id === selectedSpotId;
                    const isChecked = checkedIds.has(spot.id);
                    const isClosedDay =
                      selectedWeekday && spot.closedDays?.includes(selectedWeekday);

                    return (
                      <button
                        key={spot.id}
                        type="button"
                        onClick={() => {
                          setDrawerExpanded(false);
                          onSelectSpot(spot);
                        }}
                        className={`relative aspect-[4/3] rounded-xl overflow-hidden text-left cursor-pointer border transition-transform active:scale-95 ${
                          isSelected
                            ? 'border-rose-500 ring-2 ring-rose-400/50'
                            : 'border-slate-200/70'
                        }`}
                        style={{ backgroundColor: cat?.placeholderColor ?? '#64748b' }}
                      >
                        {spot.image ? (
                          <img
                            src={spot.image}
                            alt={getSpotTitle(spot, locale)}
                            loading="lazy"
                            referrerPolicy="no-referrer"
                            style={{ objectPosition: spot.imageFocus || '50% 50%' }}
                            className="w-full h-full object-cover"
                          />
                        ) : (
                          <div className="w-full h-full flex items-center justify-center text-lg">
                            {place?.emoji ?? '📍'}
                          </div>
                        )}

                        <div className="absolute inset-x-0 bottom-0 bg-gradient-to-t from-black/80 via-black/40 to-transparent px-1.5 pt-4 pb-1">
                          <div className="text-[10px] font-semibold text-white truncate leading-tight">
                            {getSpotTitle(spot, locale)}
                          </div>
                        </div>

                        {cat && (
                          <span
                            className="absolute top-1 left-1 px-1 py-0.5 rounded text-[8px] font-bold text-white leading-none shadow-sm"
                            style={{ backgroundColor: cat.color }}
                          >
                            {cat.short}
                          </span>
                        )}

                        {isChecked && (
                          <span className="absolute top-1 right-1 w-4 h-4 rounded-full bg-emerald-500 text-white flex items-center justify-center shadow">
                            <Check className="w-2.5 h-2.5" strokeWidth={3} />
                          </span>
                        )}

                        {isClosedDay && !isChecked && (
                          <span className="absolute top-1 right-1 px-1 rounded bg-red-600 text-[8px] font-bold text-white">
                            休
                          </span>
                        )}
                      </button>
                    );
                  })}
                </div>
              )}
            </div>
          )}
        </div>
      )}
    </>
  );
}
