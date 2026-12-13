import { useEffect, useRef } from 'react';
import { Search, X, ChevronUp, ChevronDown, CheckCircle2, AlertTriangle, Images } from 'lucide-react';
import type { CategoryConfig, Spot, WeekdayCode } from '../types';
import { PLACE_TYPE_META } from '../constants/basemaps';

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
  const categoryMap = new Map(categories.map((c) => [c.id, c]));
  const searchInputRef = useRef<HTMLInputElement | null>(null);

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
    <div className="flex flex-col gap-1.5 w-full sm:w-[276px] pointer-events-auto">
      {/* Floating Anitabi-style search bar */}
      <div className="hud-surface relative flex items-center rounded-xl px-3 h-10 transition-shadow focus-within:ring-2 focus-within:ring-rose-500/25">
        <Search className="w-4 h-4 text-slate-400 shrink-0 mr-2" aria-hidden="true" />
        <input
          ref={searchInputRef}
          type="search"
          aria-label="搜索巡礼城市、地标、日语名或卡面"
          value={query}
          onChange={(e) => onQueryChange(e.target.value)}
          placeholder="搜索地标、日语名、卡面… (/)"
          className="w-full bg-transparent text-[13px] text-slate-800 placeholder:text-slate-400 outline-none"
        />
        {query && (
          <button
            type="button"
            onClick={() => onQueryChange('')}
            className="p-0.5 text-slate-400 hover:text-slate-600 cursor-pointer"
            aria-label="清空搜索"
          >
            <X className="w-4 h-4" />
          </button>
        )}
        <button
          type="button"
          onClick={onToggleCollapsed}
          aria-expanded={!collapsed}
          className="tabular-nums ml-1.5 pl-1.5 border-l border-slate-200/80 text-slate-500 hover:text-slate-800 flex items-center gap-0.5 text-[11px] font-semibold shrink-0 cursor-pointer"
          title={collapsed ? '展开视野地标网格' : '收起视野地标网格'}
        >
          <span>{visibleSpots.length}</span>
          {collapsed ? <ChevronDown className="w-3.5 h-3.5" /> : <ChevronUp className="w-3.5 h-3.5" />}
        </button>
      </div>

      {/* 3-column viewport-synced thumbnail grid (compact 3x3 Anitabi height) */}
      {!collapsed && (
        <div className="max-h-[212px] sm:max-h-[246px] overflow-y-auto no-scrollbar rounded-lg">
          {visibleSpots.length === 0 ? (
            <div className="bg-white/92 backdrop-blur-md rounded-xl p-4 text-center shadow-md border border-slate-200/70">
              <p className="text-xs text-slate-500">当前地图视野内没有匹配的巡礼点</p>
              <p className="text-[11px] text-slate-400 mt-1">
                当前筛选共 {totalFilteredCount} 处，可缩小地图或从右上角跳转其他城市
              </p>
            </div>
          ) : (
            <div className="grid grid-cols-3 gap-1">
              {visibleSpots.slice(0, 60).map((spot) => {
                const cat = categoryMap.get(spot.sourceTag);
                const place = PLACE_TYPE_META[spot.placeType];
                const isSelected = selectedSpotId === spot.id;
                const isChecked = checkedIds.has(spot.id);
                const isClosed = Boolean(
                  selectedWeekday && spot.closedDays?.includes(selectedWeekday)
                );

                return (
                  <button
                    key={spot.id}
                    type="button"
                    onClick={() => onSelectSpot(spot)}
                    onMouseEnter={() => onHoverSpot(spot.id)}
                    onMouseLeave={() => onHoverSpot(null)}
                    className={`group relative aspect-[4/3] rounded-lg overflow-hidden shadow-sm transition-[border-color,box-shadow] duration-200 text-left cursor-pointer border-2 ${
                      isSelected
                        ? 'border-rose-500 ring-2 ring-rose-500/35 z-10'
                        : 'border-white/90 hover:border-white hover:shadow-md'
                    }`}
                    style={{
                      backgroundColor: cat?.placeholderColor ?? '#8C706B'
                    }}
                  >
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
                        className="w-full h-full object-cover group-hover:scale-105 transition-transform duration-300"
                      />
                    ) : (
                      <div className="w-full h-full flex flex-col items-center justify-center pb-3 opacity-90">
                        <span className="text-xl drop-shadow-sm select-none">
                          {place?.emoji ?? '📍'}
                        </span>
                      </div>
                    )}

                    {/* Top-left source badge */}
                    <span
                      className="absolute top-1 left-1 px-1 py-0.2 rounded text-[9px] font-bold text-white shadow-sm leading-tight"
                      style={{ backgroundColor: cat?.color ?? '#E11D48' }}
                    >
                      {cat?.short}
                    </span>

                    {/* Top-right status icon (gallery count / checked / closed) */}
                    <div className="absolute top-1 right-1 flex items-center gap-0.5">
                      {spot.gallery && spot.gallery.length > 1 && (
                        <span
                          title={`共 ${spot.gallery.length} 张图`}
                          className="tabular-nums inline-flex items-center gap-0.5 px-1 py-0.2 rounded bg-black/60 text-white text-[8px] font-semibold backdrop-blur-xs"
                        >
                          <Images className="w-2.5 h-2.5" />
                          <span>{spot.gallery.length}</span>
                        </span>
                      )}
                      {isChecked && (
                        <CheckCircle2 className="w-3.5 h-3.5 text-emerald-400 fill-slate-900/70" />
                      )}
                      {isClosed && (
                        <span
                          title="所选日期可能定休"
                          className="bg-amber-500/95 text-white rounded px-1 text-[8px] font-bold leading-tight"
                        >
                          休
                        </span>
                      )}
                      {spot.status && spot.status !== 'open' && !isClosed && (
                        <AlertTriangle className="w-3 h-3 text-amber-300 drop-shadow" />
                      )}
                    </div>

                    {/* Bottom dark gradient title bar (Anitabi signature look) */}
                    <div className="absolute inset-x-0 bottom-0 bg-gradient-to-t from-black/80 via-black/45 to-transparent px-1.5 pt-3 pb-1">
                      <div className="text-[10px] font-medium text-white truncate leading-tight">
                        {spot.nameZh || spot.nameJa}
                      </div>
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
