import { useEffect, useState } from 'react';
import { X, Copy, Check, ExternalLink, Navigation } from 'lucide-react';
import type { CategoryConfig, Spot } from '../types';
import { PLACE_TYPE_META } from '../constants/basemaps';
import { formatDistance } from '../utils/geo';
import { useI18n } from '../i18n/LocaleContext';
import { getSpotTitle } from '../i18n/translations';

export interface NearbySpotItem {
  spot: Spot;
  distanceMeters: number;
}

interface NearbyPointCardProps {
  point: { lat: number; lng: number };
  nearbySpots: NearbySpotItem[];
  categories: CategoryConfig[];
  onJumpToSpot: (spot: Spot) => void;
  onClose: () => void;
}

export function NearbyPointCard({
  point,
  nearbySpots,
  categories,
  onJumpToSpot,
  onClose
}: NearbyPointCardProps) {
  const { locale, t } = useI18n();
  const [copied, setCopied] = useState(false);
  const categoryMap = new Map(categories.map((c) => [c.id, c]));

  useEffect(() => {
    const onKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'Escape') onClose();
    };
    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  }, [onClose]);

  const coordText = `${point.lng.toFixed(6)}, ${point.lat.toFixed(6)}`;
  const googleNavUrl = `https://www.google.com/maps/search/?api=1&query=${point.lat},${point.lng}`;
  const nearest = nearbySpots[0];

  const handleCopyCoords = async () => {
    try {
      await navigator.clipboard.writeText(`${point.lat.toFixed(6)}, ${point.lng.toFixed(6)}`);
      setCopied(true);
      setTimeout(() => setCopied(false), 1600);
    } catch {
      // ignore
    }
  };

  return (
    <div
      role="dialog"
      aria-label="附近巡礼点"
      className="animate-panel-enter fixed bottom-[calc(84px+env(safe-area-inset-bottom,0px))] sm:bottom-4 left-1/2 -translate-x-1/2 w-[calc(100%-24px)] max-w-[360px] bg-white/[0.98] sm:backdrop-blur-md rounded-2xl shadow-2xl border border-slate-200/90 overflow-hidden z-30"
    >
      {/* Top horizontal strip of nearest pilgrimage spots with distance badges (Anitabi-style) */}
      <div className="relative bg-slate-100/90 p-2">
        <button
          type="button"
          onClick={onClose}
          aria-label="关闭附近点位卡片"
          className="absolute top-2 right-2 z-20 w-6 h-6 rounded-full bg-black/50 hover:bg-black/70 text-white flex items-center justify-center cursor-pointer transition-colors"
        >
          <X className="w-3.5 h-3.5" />
        </button>

        <div className="flex items-center gap-1.5 overflow-x-auto no-scrollbar pr-6">
          {nearbySpots.map(({ spot, distanceMeters }) => {
            const cat = categoryMap.get(spot.sourceTag);
            const place = PLACE_TYPE_META[spot.placeType];

            return (
              <button
                key={spot.id}
                type="button"
                onClick={() => onJumpToSpot(spot)}
                className="group relative shrink-0 w-[108px] h-[76px] rounded-xl overflow-hidden text-left shadow-sm border border-white cursor-pointer"
                style={{ backgroundColor: cat?.placeholderColor ?? '#8C706B' }}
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
                  <div className="w-full h-full flex items-center justify-center pb-3">
                    <span className="text-xl select-none">{place?.emoji ?? '📍'}</span>
                  </div>
                )}

                {/* Source badge top-left */}
                <span
                  className="absolute top-1 left-1 px-1 rounded text-[9px] font-bold text-white leading-tight"
                  style={{ backgroundColor: cat?.color ?? '#E11D48' }}
                >
                  {cat?.short}
                </span>

                {spot.status === 'closed_permanently' && (
                  <span className="absolute top-1 right-1 px-1 py-0.5 rounded bg-red-600 text-[8px] font-bold text-white leading-none shadow-sm">
                    {locale === 'ja' ? '閉店' : locale === 'en' ? 'Closed' : locale === 'ko' ? '폐업' : '已停业'}
                  </span>
                )}

                {/* Bottom dark gradient with distance + name */}
                <div className="absolute inset-x-0 bottom-0 bg-gradient-to-t from-black/85 via-black/45 to-transparent px-1.5 pt-3 pb-1">
                  <div className="tabular-nums text-[10px] font-bold text-amber-300 leading-none">
                    {formatDistance(distanceMeters)}
                  </div>
                  <div className="text-[10px] font-medium text-white truncate mt-0.5 leading-tight">
                    {getSpotTitle(spot, locale)}
                  </div>
                </div>
              </button>
            );
          })}
        </div>
      </div>

      {/* Coordinates & Action Row */}
      <div className="p-3 space-y-2.5 select-text">
        <div className="flex items-center justify-between gap-2">
          <div className="tabular-nums text-xs font-mono text-slate-600 truncate">{coordText}</div>
          <button
            type="button"
            onClick={handleCopyCoords}
            className="shrink-0 inline-flex items-center gap-1 px-2 py-0.5 rounded-md bg-slate-100 hover:bg-slate-200 text-[11px] font-medium text-slate-700 cursor-pointer transition-colors"
          >
            {copied ? (
              <>
                <Check className="w-3 h-3 text-emerald-600" />
                <span className="text-emerald-600">{t.copied}</span>
              </>
            ) : (
              <>
                <Copy className="w-3 h-3" />
                <span>{t.copyCoords}</span>
              </>
            )}
          </button>
        </div>

        <div className="flex items-center gap-2">
          {nearest && (
            <button
              type="button"
              onClick={() => onJumpToSpot(nearest.spot)}
              className="flex-1 h-9 rounded-xl bg-sky-50 hover:bg-sky-100 text-sky-700 border border-sky-200 text-xs font-semibold inline-flex items-center justify-center gap-1.5 cursor-pointer transition-colors"
            >
              <Navigation className="w-3.5 h-3.5" />
              <span>{t.nearestSpot(formatDistance(nearest.distanceMeters))}</span>
            </button>
          )}

          <a
            href={googleNavUrl}
            target="_blank"
            rel="noopener noreferrer"
            className="flex-1 h-9 rounded-xl bg-white hover:bg-slate-50 text-slate-800 border border-slate-200 text-xs font-semibold inline-flex items-center justify-center gap-1.5 shadow-xs transition-colors"
          >
            <ExternalLink className="w-3.5 h-3.5 text-rose-600" />
            <span>{t.useGoogleNav}</span>
          </a>
        </div>
      </div>
    </div>
  );
}
