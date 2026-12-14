import { useMemo, useState } from 'react';
import { Compass, Heart, CheckCircle2, MapPin, ChevronRight } from 'lucide-react';
import type { CategoryConfig, Spot } from '../../types';
import { PLACE_TYPE_META } from '../../constants/basemaps';
import { useI18n } from '../../i18n/LocaleContext';
import { getSpotTitle } from '../../i18n/translations';
import { getMobileStrings } from './mobileStrings';

interface MobileFavoritesViewProps {
  spots: Spot[];
  categories: CategoryConfig[];
  favoriteIds: Set<string>;
  checkedIds: Set<string>;
  onToggleFavorite: (spotId: string) => void;
  onJumpToSpot: (spot: Spot) => void;
  onGoExplore: () => void;
}

export function MobileFavoritesView({
  spots,
  categories,
  favoriteIds,
  checkedIds,
  onToggleFavorite,
  onJumpToSpot,
  onGoExplore
}: MobileFavoritesViewProps) {
  const { locale } = useI18n();
  const ms = getMobileStrings(locale);
  const [subTab, setSubTab] = useState<'favorites' | 'checked'>('favorites');

  const categoryMap = useMemo(
    () => new Map(categories.map((c) => [c.id, c])),
    [categories]
  );

  const favoriteSpots = useMemo(
    () => spots.filter((s) => favoriteIds.has(s.id)),
    [spots, favoriteIds]
  );

  const checkedSpots = useMemo(
    () => spots.filter((s) => checkedIds.has(s.id)),
    [spots, checkedIds]
  );

  const activeList = subTab === 'favorites' ? favoriteSpots : checkedSpots;

  return (
    <div
      className="fixed inset-0 z-25 bg-white flex flex-col overflow-hidden"
      style={{ paddingTop: 'env(safe-area-inset-top, 0px)' }}
    >
      {/* Header matching Kotlin FavoritesTabScreen */}
      <div className="px-5 pt-4 pb-2 flex items-center justify-between shrink-0">
        <h1 className="text-2xl font-extrabold tracking-tight text-slate-900">
          {ms.tabFavorites}
        </h1>
        <button
          type="button"
          onClick={onGoExplore}
          className="px-3 py-1.5 rounded-full bg-slate-100 text-xs font-semibold text-slate-700 active:scale-95 transition cursor-pointer inline-flex items-center gap-1"
        >
          <Compass className="w-3.5 h-3.5 text-rose-600" />
          <span>{ms.exploreKanazawa}</span>
        </button>
      </div>

      {/* Sub-tabs: Want to Go / Checked In */}
      <div className="px-5 flex items-center gap-6 border-b border-slate-100 shrink-0">
        <button
          type="button"
          onClick={() => setSubTab('favorites')}
          className={`relative py-2.5 text-sm font-bold cursor-pointer transition-colors ${
            subTab === 'favorites' ? 'text-rose-600' : 'text-slate-400'
          }`}
        >
          {ms.wantToGo}
          {favoriteSpots.length > 0 && (
            <span className="ml-1 text-xs font-semibold opacity-75">
              {favoriteSpots.length}
            </span>
          )}
          {subTab === 'favorites' && (
            <span className="absolute bottom-0 left-1/2 -translate-x-1/2 w-6 h-[3px] rounded-full bg-rose-600" />
          )}
        </button>

        <button
          type="button"
          onClick={() => setSubTab('checked')}
          className={`relative py-2.5 text-sm font-bold cursor-pointer transition-colors ${
            subTab === 'checked' ? 'text-rose-600' : 'text-slate-400'
          }`}
        >
          {ms.checkedInTab}
          {checkedSpots.length > 0 && (
            <span className="ml-1 text-xs font-semibold opacity-75">
              {checkedSpots.length}
            </span>
          )}
          {subTab === 'checked' && (
            <span className="absolute bottom-0 left-1/2 -translate-x-1/2 w-6 h-[3px] rounded-full bg-rose-600" />
          )}
        </button>
      </div>

      {/* Content */}
      <div
        className="flex-1 overflow-y-auto px-4 pt-3"
        style={{ paddingBottom: 'calc(96px + env(safe-area-inset-bottom, 0px))' }}
      >
        {activeList.length === 0 ? (
          <div className="h-full min-h-[360px] flex flex-col items-center justify-center text-center px-6">
            <img
              src="./empty-hasunosora-chibi.jpg"
              alt="Hasunosora"
              className="w-40 h-40 object-contain rounded-2xl select-none"
            />
            <p className="mt-4 text-sm font-bold text-slate-800">
              {subTab === 'favorites' ? ms.emptyFavorites : ms.emptyCheckedIn}
            </p>
            <button
              type="button"
              onClick={onGoExplore}
              className="mt-4 px-5 py-2.5 rounded-full bg-white border border-slate-200 shadow-sm text-xs font-bold text-slate-800 inline-flex items-center gap-1.5 active:scale-95 transition cursor-pointer"
            >
              <Compass className="w-4 h-4 text-slate-800" />
              <span>{ms.exploreKanazawa}</span>
            </button>
          </div>
        ) : (
          <div className="space-y-2.5">
            {activeList.map((spot) => {
              const cat = categoryMap.get(spot.sourceTag);
              const place = PLACE_TYPE_META[spot.placeType];
              const isFav = favoriteIds.has(spot.id);
              const isChecked = checkedIds.has(spot.id);

              return (
                <div
                  key={spot.id}
                  onClick={() => onJumpToSpot(spot)}
                  className="flex items-center gap-3 p-2.5 rounded-2xl bg-[#f8f7f4] border border-slate-200/70 active:scale-[0.99] transition cursor-pointer"
                >
                  <div
                    className="relative w-16 h-12 rounded-xl overflow-hidden shrink-0 flex items-center justify-center text-base"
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
                      <span>{place?.emoji ?? '📍'}</span>
                    )}
                    {cat && (
                      <span
                        className="absolute top-1 left-1 px-1 py-0.5 rounded text-[8px] font-bold text-white leading-none"
                        style={{ backgroundColor: cat.color }}
                      >
                        {cat.short}
                      </span>
                    )}
                  </div>

                  <div className="min-w-0 flex-1">
                    <div className="flex items-center gap-1.5">
                      <span className="text-[13px] font-bold text-slate-900 truncate">
                        {getSpotTitle(spot, locale)}
                      </span>
                      {isChecked && (
                        <CheckCircle2 className="w-3.5 h-3.5 text-emerald-500 shrink-0" />
                      )}
                    </div>
                    {spot.nameJa && spot.nameJa !== getSpotTitle(spot, locale) && (
                      <div className="text-[11px] text-slate-500 truncate mt-0.5">
                        {spot.nameJa}
                      </div>
                    )}
                  </div>

                  <div className="flex items-center gap-1 shrink-0">
                    {subTab === 'favorites' && (
                      <button
                        type="button"
                        onClick={(e) => {
                          e.stopPropagation();
                          onToggleFavorite(spot.id);
                        }}
                        aria-label={isFav ? ms.unfavoriteAction : ms.favoriteAction}
                        className="w-8 h-8 rounded-full bg-white border border-slate-200/80 flex items-center justify-center text-rose-500 active:scale-90 transition cursor-pointer"
                      >
                        <Heart
                          className="w-4 h-4"
                          fill={isFav ? 'currentColor' : 'none'}
                        />
                      </button>
                    )}
                    <span className="w-7 h-7 rounded-full flex items-center justify-center text-slate-400">
                      <MapPin className="w-3.5 h-3.5 text-rose-500" />
                      <ChevronRight className="w-3 h-3 -ml-0.5" />
                    </span>
                  </div>
                </div>
              );
            })}
          </div>
        )}
      </div>
    </div>
  );
}
