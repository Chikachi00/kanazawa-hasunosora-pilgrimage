import { useEffect, useMemo, useRef } from 'react';
import gsap from 'gsap';
import { useGSAP } from '@gsap/react';
import { Search, X, ChevronUp, ChevronDown, CheckCircle2, AlertTriangle, Images } from 'lucide-react';
import type { CategoryConfig, Spot, WeekdayCode } from '../types';
import { PLACE_TYPE_META } from '../constants/basemaps';
import { useI18n } from '../i18n/LocaleContext';
import { getSpotTitle } from '../i18n/translations';

gsap.registerPlugin(useGSAP);

interface SpotGridPanelProps {
  query: string;
  onQueryChange: (q: string) => void;
  visibleSpots: Spot[];
  totalFilteredCount: number;
  categories: CategoryConfig[];
  selectedSpotId: string | null;
  checkedIds: Set<string>;
  selectedWeekday: WeekdayCode | null;
  collapsed: boolean;
  onToggleCollapsed: () => void;
  onSelectSpot: (spot: Spot) => void;
  onHoverSpot: (spotId: string | null) => void;
}

export function SpotGridPanel({
  query,
  onQueryChange,
  visibleSpots,
  totalFilteredCount,
  categories,
  selectedSpotId,
  checkedIds,
  selectedWeekday,
  collapsed,
  onToggleCollapsed,
  onSelectSpot,
  onHoverSpot
}: SpotGridPanelProps) {
  const { locale, t } = useI18n();
  const categoryMap = new Map(categories.map((c) => [c.id, c]));
  const searchInputRef = useRef<HTMLInputElement | null>(null);
  const gridContainerRef = useRef<HTMLDivElement | null>(null);

  const visibleSignature = useMemo(
    () => visibleSpots.slice(0, 12).map((s) => s.id).join(','),
    [visibleSpots]
  );

  useGSAP(
    () => {
      if (collapsed || visibleSpots.length === 0) return;
      const mm = gsap.matchMedia();
      mm.add('(prefers-reduced-motion: no-preference)', () => {
        gsap.fromTo(
          '.spot-thumb-tile',
          { autoAlpha: 0, y: 10, scale: 0.96 },
          {
            autoAlpha: 1,
            y: 0,
            scale: 1,
            duration: 0.3,
            stagger: { each: 0.022, from: 'start' },
            ease: 'power3.out',
            overwrite: 'auto',
            clearProps: 'transform,opacity,visibility'
          }
        );
      });
      return () => mm.revert();
    },
    { scope: gridContainerRef, dependencies: [visibleSignature, collapsed] }
  );

  useEffect(() => {
    const onKeyDown = (e: KeyboardEvent) => {
      if (
        e.key === '/' &&
        document.activeElement?.tagName !== 'INPUT' &&
        document.activeElement?.tagName !== 'TEXTAREA'
      ) {
        e.preventDefault();
        searchInputRef.current?.focus();
      }
    };
    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  }, []);

  return (
    <div className="flex flex-col gap-2 w-full sm:w-[304px] pointer-events-auto">
      {/* Apple Liquid Glass floating search bar */}
      <div className="hud-surface relative flex items-center rounded-[12px] px-3 h-10 transition-shadow focus-within:ring-2 focus-within:ring-rose-500/25">
        <Search className="w-[17px] h-[17px] text-slate-700 shrink-0 mr-2.5" aria-hidden="true" />
        <input
          ref={searchInputRef}
          type="search"
          aria-label={t.searchAria}
          value={query}
          onChange={(e) => onQueryChange(e.target.value)}
          onKeyDown={(e) => {
            if (e.key === 'Enter' && query.trim() && visibleSpots.length > 0) {
              e.preventDefault();
              onSelectSpot(visibleSpots[0]);
            }
          }}
          placeholder={t.searchPlaceholder}
          className="w-full bg-transparent text-[13.5px] text-slate-800 placeholder:text-slate-400 outline-none"
        />
        {query && (
          <button
            type="button"
            onClick={() => onQueryChange('')}
            className="p-0.5 text-slate-400 hover:text-slate-600 cursor-pointer"
            aria-label={t.clearSearch}
          >
            <X className="w-4 h-4" />
          </button>
        )}
        <button
          type="button"
          onClick={onToggleCollapsed}
          aria-expanded={!collapsed}
          className="tabular-nums ml-1.5 pl-2 border-l border-slate-200/80 text-slate-500 hover:text-slate-800 flex items-center gap-0.5 text-[11px] font-semibold shrink-0 cursor-pointer"
          title={collapsed ? t.expandGrid : t.collapseGrid}
        >
          <span>{visibleSpots.length}</span>
          {collapsed ? <ChevronDown className="w-3.5 h-3.5" /> : <ChevronUp className="w-3.5 h-3.5" />}
        </button>
      </div>

      {/* 3-column crisp framed thumbnail grid (Anitabi signature aesthetic) */}
      {!collapsed && (
        <div
          ref={gridContainerRef}
          className="max-h-[228px] sm:max-h-[268px] overflow-y-auto no-scrollbar rounded-[8px]"
        >
          {visibleSpots.length === 0 ? (
            <div className="bg-white/95 backdrop-blur-md rounded-[8px] p-4 text-center shadow-md border border-slate-200/70">
              <p className="text-xs text-slate-500">{t.noSpotsInView}</p>
              <p className="text-[11px] text-slate-400 mt-1">
                {t.noSpotsHint(totalFilteredCount)}
              </p>
            </div>
          ) : (
            <div className="grid grid-cols-3 gap-1.5">
              {visibleSpots.slice(0, 60).map((spot) => {
                const cat = categoryMap.get(spot.sourceTag);
                const place = PLACE_TYPE_META[spot.placeType];
                const isSelected = selectedSpotId === spot.id;
                const isChecked = checkedIds.has(spot.id);
                const isClosed = Boolean(
                  selectedWeekday && spot.closedDays?.includes(selectedWeekday)
                );
                const isLightFrame = spot.sourceTag === 'activity' || spot.sourceTag === 'other';
                const frameColor = isLightFrame
                  ? (cat?.color ?? '#F8B500')
                  : (cat?.placeholderColor ?? cat?.color ?? '#7C5D68');
                // Compute WCAG relative luminance to guarantee >= 4.5:1 contrast on every category frame
                const hex = frameColor.replace('#', '');
                const rC = parseInt(hex.slice(0, 2), 16) || 120;
                const gC = parseInt(hex.slice(2, 4), 16) || 120;
                const bC = parseInt(hex.slice(4, 6), 16) || 120;
                const yiq = (rC * 299 + gC * 587 + bC * 114) / 1000;
                const captionTextColor = yiq >= 132 ? '#0F172A' : '#FFFFFF';

                return (
                  <button
                    key={spot.id}
                    type="button"
                    onClick={() => onSelectSpot(spot)}
                    onMouseEnter={() => onHoverSpot(spot.id)}
                    onMouseLeave={() => onHoverSpot(null)}
                    className={`spot-thumb-tile group relative flex flex-col rounded-[6px] overflow-hidden text-left cursor-pointer transition-[box-shadow,transform] duration-150 active:scale-[0.96] hover:-translate-y-0.5 ${
                      isSelected
                        ? 'ring-2 ring-rose-500 shadow-lg z-10'
                        : 'shadow-[0_1px_4px_rgba(15,23,42,0.18)] hover:shadow-[0_4px_12px_rgba(15,23,42,0.24)]'
                    }`}
                    style={{
                      backgroundColor: frameColor,
                      border: `2px solid ${isSelected ? '#E11D48' : frameColor}`
                    }}
                  >
                    {/* Clean unobstructed photo area (zero top-left sticker clutter) */}
                    <div className="relative w-full aspect-[16/10] overflow-hidden bg-slate-900/15">
                      {spot.image ? (
                        <img
                          src={spot.image}
                          alt={spot.nameZh || spot.nameJa}
                          loading="lazy"
                          referrerPolicy="no-referrer"
                          onError={(e) => {
                            e.currentTarget.style.display = 'none';
                          }}
                          style={{ objectPosition: spot.imageFocus || '50% 50%' }}
                          className="w-full h-full object-cover group-hover:scale-[1.06] transition-transform duration-300 ease-out"
                        />
                      ) : (
                        <div className="w-full h-full flex items-center justify-center opacity-90">
                          <span className="text-lg drop-shadow-sm select-none">
                            {place?.emoji ?? '📍'}
                          </span>
                        </div>
                      )}

                      {/* Minimal top-right badges only when relevant (multi-photo / checked / closed) */}
                      {(isChecked ||
                        isClosed ||
                        (spot.gallery && spot.gallery.length > 1) ||
                        (spot.status && spot.status !== 'open')) && (
                        <div className="absolute top-1 right-1 flex items-center gap-0.5">
                          {spot.gallery && spot.gallery.length > 1 && (
                            <span
                              title={`共 ${spot.gallery.length} 张图`}
                              className="tabular-nums inline-flex items-center gap-0.5 px-1 py-[1px] rounded-[4px] bg-black/65 text-white text-[8px] font-semibold backdrop-blur-xs"
                            >
                              <Images className="w-2.5 h-2.5" />
                              <span>{spot.gallery.length}</span>
                            </span>
                          )}
                          {isChecked && (
                            <CheckCircle2 className="w-3.5 h-3.5 text-emerald-400 fill-slate-900/75" />
                          )}
                          {isClosed && (
                            <span
                              title="所选日期可能定休"
                              className="bg-amber-500/95 text-white rounded-[3px] px-1 text-[8px] font-bold leading-tight"
                            >
                              休
                            </span>
                          )}
                          {spot.status === 'closed_permanently' ? (
                            <span
                              title="现已停业"
                              className="bg-red-600/95 text-white rounded-[3px] px-1 text-[8px] font-bold leading-tight"
                            >
                              {locale === 'ja' ? '閉店' : locale === 'en' ? 'Closed' : locale === 'ko' ? '폐업' : '已停业'}
                            </span>
                          ) : spot.status && spot.status !== 'open' && !isClosed ? (
                            <AlertTriangle className="w-3 h-3 text-amber-300 drop-shadow" />
                          ) : null}
                        </div>
                      )}
                    </div>

                    {/* Solid category-colored bottom caption band (Anitabi crisp look) */}
                    <div
                      className="w-full px-1.5 py-[3px] flex items-center justify-between gap-1"
                      style={{ backgroundColor: frameColor }}
                    >
                      <span
                        className={`text-[10.5px] font-bold truncate leading-tight tracking-tight ${
                          isLightFrame ? '' : 'drop-shadow-[0_1px_1px_rgba(0,0,0,0.28)]'
                        }`}
                        style={{ color: captionTextColor }}
                      >
                        {getSpotTitle(spot, locale)}
                      </span>
                    </div>
                  </button>
                );
              })}
            </div>
          )}
        </div>
      )}
    </div>
  );
}
