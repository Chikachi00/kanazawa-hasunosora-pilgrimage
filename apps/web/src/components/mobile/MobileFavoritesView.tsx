import { useMemo, useState } from 'react';
import { createPortal } from 'react-dom';
import { Compass, Sparkles, ChevronRight, Download, X, Route } from 'lucide-react';
import type { CategoryConfig, Spot } from '../../types';
import { PLACE_TYPE_META } from '../../constants/basemaps';
import { useI18n } from '../../i18n/LocaleContext';
import { getFeatureStrings } from '../../i18n/featureStrings';
import { getRitualStrings } from '../../i18n/ritualStrings';
import { TRANSLATIONS, getSpotTitle, type Locale } from '../../i18n/translations';
import { getMobileStrings } from './mobileStrings';
import { MobileRoutePlannerSheet } from './MobileRoutePlannerSheet';

interface MobileFavoritesViewProps {
  nickname?: string;
  spots: Spot[];
  categories: CategoryConfig[];
  favoriteIds: Set<string>;
  checkedIds: Set<string>;
  userLocation: { lat: number; lng: number } | null;
  onRequestLocation: () => void;
  onToggleFavorite: (spotId: string) => void;
  onJumpToSpot: (spot: Spot) => void;
  onGoExplore: () => void;
}

function drawRoundedRect(
  ctx: CanvasRenderingContext2D,
  x: number,
  y: number,
  w: number,
  h: number,
  r: number
) {
  ctx.beginPath();
  ctx.moveTo(x + r, y);
  ctx.lineTo(x + w - r, y);
  ctx.quadraticCurveTo(x + w, y, x + w, y + r);
  ctx.lineTo(x + w, y + h - r);
  ctx.quadraticCurveTo(x + w, y + h, x + w - r, y + h);
  ctx.lineTo(x + r, y + h);
  ctx.quadraticCurveTo(x, y + h, x, y + h - r);
  ctx.lineTo(x, y + r);
  ctx.quadraticCurveTo(x, y, x + r, y);
  ctx.closePath();
}

function renderWebPosterDataUrl(
  nickname: string,
  spots: Spot[],
  categories: CategoryConfig[],
  checkedIds: Set<string>,
  locale: Locale
): string {
  const rs = getRitualStrings(locale);
  const w = 1080;
  const h = 1480;
  const canvas = document.createElement('canvas');
  canvas.width = w;
  canvas.height = h;
  const ctx = canvas.getContext('2d');
  if (!ctx) return '';

  const bg = ctx.createLinearGradient(0, 0, w, h);
  bg.addColorStop(0, '#FFFDF9');
  bg.addColorStop(0.52, '#FFF3F6');
  bg.addColorStop(1, '#F5F7FA');
  ctx.fillStyle = bg;
  ctx.fillRect(0, 0, w, h);

  ctx.fillStyle = 'rgba(225, 29, 72, 0.08)';
  ctx.beginPath();
  ctx.arc(w - 110, 120, 240, 0, Math.PI * 2);
  ctx.fill();

  const pad = 72;
  const fontStack = '-apple-system, BlinkMacSystemFont, "PingFang SC", "Microsoft YaHei", sans-serif';

  ctx.fillStyle = '#E11D48';
  ctx.font = `800 32px ${fontStack}`;
  ctx.fillText('HASUTABI · KANAZAWA', pad, 118);

  const now = new Date();
  const dateStr = `${now.getFullYear()}.${String(now.getMonth() + 1).padStart(2, '0')}.${String(now.getDate()).padStart(2, '0')}`;
  ctx.fillStyle = '#94A3B8';
  ctx.font = `700 26px ${fontStack}`;
  ctx.textAlign = 'right';
  ctx.fillText(dateStr, w - pad, 118);
  ctx.textAlign = 'left';

  // Avatar circle
  const avaCx = pad + 56;
  const avaCy = 236;
  const avaGrad = ctx.createLinearGradient(avaCx - 56, avaCy - 56, avaCx + 56, avaCy + 56);
  avaGrad.addColorStop(0, '#F43F5E');
  avaGrad.addColorStop(1, '#F59E0B');
  ctx.fillStyle = avaGrad;
  ctx.beginPath();
  ctx.arc(avaCx, avaCy, 56, 0, Math.PI * 2);
  ctx.fill();
  ctx.lineWidth = 6;
  ctx.strokeStyle = '#FFFFFF';
  ctx.stroke();

  const displayNick = (nickname || rs.posterDefaultNick).trim();
  ctx.fillStyle = '#FFFFFF';
  ctx.font = `800 46px ${fontStack}`;
  ctx.textAlign = 'center';
  ctx.fillText(displayNick.slice(0, 1), avaCx, avaCy + 16);
  ctx.textAlign = 'left';

  ctx.fillStyle = '#0F172A';
  ctx.font = `800 46px ${fontStack}`;
  ctx.fillText(displayNick.slice(0, 14), pad + 140, 228);

  ctx.fillStyle = '#64748B';
  ctx.font = `500 27px ${fontStack}`;
  ctx.fillText(rs.posterSubtitle, pad + 140, 272);

  // Stats card
  const totalSpots = Math.max(1, spots.length);
  const checkedCount = spots.filter((s) => checkedIds.has(s.id)).length;
  const pct = Math.min(100, Math.round((checkedCount / totalSpots) * 100));
  const unlockedCats = categories.filter((c) =>
    spots.some((s) => s.sourceTag === c.id && checkedIds.has(s.id))
  ).length;

  drawRoundedRect(ctx, pad, 336, w - pad * 2, 164, 34);
  ctx.fillStyle = 'rgba(255,255,255,0.92)';
  ctx.fill();
  ctx.lineWidth = 2.5;
  ctx.strokeStyle = '#F1E5E8';
  ctx.stroke();

  const stats = [
    { num: String(checkedCount), lbl: rs.posterStatChecked, color: '#E11D48' },
    { num: `${pct}%`, lbl: rs.posterStatRate, color: '#0F172A' },
    { num: `${unlockedCats}/${categories.length}`, lbl: rs.posterStatCats, color: '#0F172A' }
  ];
  const colW = (w - pad * 2) / 3;
  stats.forEach((st, i) => {
    const cx = pad + colW * i + colW / 2;
    ctx.textAlign = 'center';
    ctx.fillStyle = st.color;
    ctx.font = `800 52px ${fontStack}`;
    ctx.fillText(st.num, cx, 418);
    ctx.fillStyle = '#64748B';
    ctx.font = `500 24px ${fontStack}`;
    ctx.fillText(st.lbl, cx, 464);
  });
  ctx.textAlign = 'left';

  // 9 Categories 3x3
  ctx.fillStyle = '#334155';
  ctx.font = `700 29px ${fontStack}`;
  ctx.fillText(rs.posterSectionCats, pad, 566);

  const gap = 20;
  const tileW = (w - pad * 2 - gap * 2) / 3;
  const tileH = 114;
  categories.slice(0, 9).forEach((cat, idx) => {
    const r = Math.floor(idx / 3);
    const c = idx % 3;
    const x = pad + c * (tileW + gap);
    const y = 594 + r * (tileH + gap);

    drawRoundedRect(ctx, x, y, tileW, tileH, 22);
    ctx.fillStyle = 'rgba(255,255,255,0.92)';
    ctx.fill();
    ctx.strokeStyle = '#F1E5E8';
    ctx.stroke();

    const catSpots = spots.filter((s) => s.sourceTag === cat.id);
    const done = catSpots.filter((s) => checkedIds.has(s.id)).length;
    const total = Math.max(1, catSpots.length);

    const localizedCatLabel =
      TRANSLATIONS[locale]?.categories?.[cat.id]?.label || cat.label;
    ctx.fillStyle = '#1E293B';
    ctx.font = `700 ${locale === 'en' ? 21 : 24}px ${fontStack}`;
    ctx.fillText(localizedCatLabel.slice(0, locale === 'en' ? 10 : 6), x + 22, y + 48);

    ctx.fillStyle = '#64748B';
    ctx.font = `600 22px ${fontStack}`;
    ctx.textAlign = 'right';
    ctx.fillText(`${done}/${total}`, x + tileW - 22, y + 48);
    ctx.textAlign = 'left';

    drawRoundedRect(ctx, x + 22, y + 74, tileW - 44, 14, 7);
    ctx.fillStyle = '#F1F5F9';
    ctx.fill();

    if (done > 0) {
      const frac = Math.max(0.08, Math.min(1, done / total));
      drawRoundedRect(ctx, x + 22, y + 74, (tileW - 44) * frac, 14, 7);
      ctx.fillStyle = cat.color || '#E11D48';
      ctx.fill();
    }
  });

  // Checked footprints
  const footTitleY = 1044;
  ctx.fillStyle = '#334155';
  ctx.font = `700 29px ${fontStack}`;
  ctx.fillText(rs.posterSectionFootprints, pad, footTitleY);

  const checkedList = spots.filter((s) => checkedIds.has(s.id)).slice(0, 9);
  if (checkedList.length === 0) {
    drawRoundedRect(ctx, pad, footTitleY + 26, w - pad * 2, 230, 26);
    ctx.fillStyle = 'rgba(255,255,255,0.92)';
    ctx.fill();
    ctx.strokeStyle = '#F1E5E8';
    ctx.stroke();
    ctx.fillStyle = '#94A3B8';
    ctx.font = `600 29px ${fontStack}`;
    ctx.textAlign = 'center';
    ctx.fillText(rs.posterEmptyFootprints, w / 2, footTitleY + 150);
    ctx.textAlign = 'left';
  } else {
    const chipH = 74;
    const chipGap = 16;
    checkedList.forEach((spot, idx) => {
      const r = Math.floor(idx / 3);
      const c = idx % 3;
      const x = pad + c * (tileW + gap);
      const y = footTitleY + 28 + r * (chipH + chipGap);
      drawRoundedRect(ctx, x, y, tileW, chipH, 20);
      ctx.fillStyle = 'rgba(255,255,255,0.92)';
      ctx.fill();
      ctx.strokeStyle = '#F1E5E8';
      ctx.stroke();

      ctx.fillStyle = '#10B981';
      ctx.beginPath();
      ctx.arc(x + 26, y + chipH / 2, 7, 0, Math.PI * 2);
      ctx.fill();

      const rawTitle = getSpotTitle(spot, locale);
      const shortTitle = rawTitle.length > 9 ? `${rawTitle.slice(0, 8)}…` : rawTitle;
      ctx.fillStyle = '#0F172A';
      ctx.font = `700 23px ${fontStack}`;
      ctx.fillText(shortTitle, x + 46, y + chipH / 2 + 8);
    });
  }

  // Footer
  const footY = h - 92;
  ctx.strokeStyle = '#E2E8F0';
  ctx.lineWidth = 2;
  ctx.beginPath();
  ctx.moveTo(pad, footY - 46);
  ctx.lineTo(w - pad, footY - 46);
  ctx.stroke();

  ctx.fillStyle = '#94A3B8';
  ctx.font = `500 25px ${fontStack}`;
  ctx.fillText(rs.posterFooterBrand, pad, footY);

  ctx.fillStyle = '#E11D48';
  ctx.font = `700 25px ${fontStack}`;
  ctx.textAlign = 'right';
  ctx.fillText('hasunosora.pages.dev', w - pad, footY);

  return canvas.toDataURL('image/png');
}

export function MobileFavoritesView({
  nickname,
  spots,
  categories,
  favoriteIds,
  checkedIds,
  userLocation,
  onRequestLocation,
  onJumpToSpot,
  onGoExplore
}: MobileFavoritesViewProps) {
  const { locale } = useI18n();
  const fs = getFeatureStrings(locale);
  const ms = getMobileStrings(locale);
  const [subTab, setSubTab] = useState<'favorites' | 'checked'>('favorites');
  const [posterUrl, setPosterUrl] = useState<string | null>(null);
  const [routeSheetOpen, setRouteSheetOpen] = useState(false);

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

  const openPoster = () => {
    const rs = getRitualStrings(locale);
    const url = renderWebPosterDataUrl(
      nickname || rs.posterDefaultNick,
      spots,
      categories,
      checkedIds,
      locale
    );
    if (url) setPosterUrl(url);
  };

  return (
    <div
      className="fixed inset-0 z-25 bg-[#F7F7F5] flex flex-col overflow-hidden"
      style={{ paddingTop: 'env(safe-area-inset-top, 0px)' }}
    >
      {/* Single-Row Top Bar: Clean Bold 24px Title-Tabs (no red underline) aligned with "足迹海报" Pill */}
      <div className="px-4 pt-4 pb-3.5 flex items-center justify-between gap-2 shrink-0 max-w-lg w-full mx-auto">
        <div className="flex items-baseline gap-5">
          <button
            type="button"
            onClick={() => setSubTab('favorites')}
            className="cursor-pointer text-left inline-flex items-baseline gap-1"
          >
            <span
              className={`transition-[font-size,color] duration-200 leading-none ${
                subTab === 'favorites'
                  ? 'text-[24px] font-extrabold text-slate-900'
                  : 'text-[17px] font-bold text-slate-400'
              }`}
            >
              {ms.wantToGo}
            </span>
            {favoriteSpots.length > 0 && (
              <span
                className={`text-[13px] font-bold leading-none ${
                  subTab === 'favorites' ? 'text-rose-600' : 'text-slate-400'
                }`}
              >
                {favoriteSpots.length}
              </span>
            )}
          </button>

          <button
            type="button"
            onClick={() => setSubTab('checked')}
            className="cursor-pointer text-left inline-flex items-baseline gap-1"
          >
            <span
              className={`transition-[font-size,color] duration-200 leading-none ${
                subTab === 'checked'
                  ? 'text-[24px] font-extrabold text-slate-900'
                  : 'text-[17px] font-bold text-slate-400'
              }`}
            >
              {ms.checkedInTab}
            </span>
            {checkedSpots.length > 0 && (
              <span
                className={`text-[13px] font-bold leading-none ${
                  subTab === 'checked' ? 'text-rose-600' : 'text-slate-400'
                }`}
              >
                {checkedSpots.length}
              </span>
            )}
          </button>
        </div>

        <div className="flex items-center gap-1.5 shrink-0">
          {subTab === 'favorites' && favoriteSpots.length >= 2 && (
            <button
              type="button"
              onClick={() => setRouteSheetOpen(true)}
              className="px-2.5 py-1.5 rounded-full bg-[#FFF1F2] border border-[#F4A5B2] shadow-xs text-xs font-bold text-[#9F1239] active:scale-95 transition cursor-pointer inline-flex items-center gap-1"
            >
              <Route className="w-3.5 h-3.5 text-rose-600" />
              <span>{getRitualStrings(locale).routePlanCta}</span>
            </button>
          )}
          <button
            type="button"
            onClick={openPoster}
            className="px-3 py-1.5 rounded-full bg-white border border-slate-200/80 shadow-xs text-xs font-bold text-slate-700 active:scale-95 transition cursor-pointer inline-flex items-center gap-1"
          >
            <Sparkles className="w-3.5 h-3.5 text-rose-600" />
            <span>{fs.footprintPosterBtn}</span>
          </button>
        </div>
      </div>

      {/* Content */}
      <div
        className="flex-1 overflow-y-auto px-4 pt-1 overscroll-contain max-w-lg w-full mx-auto"
        style={{ paddingBottom: 'calc(104px + env(safe-area-inset-bottom, 0px))' }}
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
              className="mt-4 px-5 py-2.5 rounded-full bg-rose-600 text-white shadow-sm text-xs font-bold inline-flex items-center gap-1.5 active:scale-95 transition cursor-pointer"
            >
              <Compass className="w-4 h-4" />
              <span>{ms.exploreKanazawa}</span>
            </button>
          </div>
        ) : (
          <>
            <div className="bg-white rounded-[20px] border border-slate-200/80 overflow-hidden divide-y divide-slate-100">
              {activeList.map((spot) => {
                const cat = categoryMap.get(spot.sourceTag);
                const place = PLACE_TYPE_META[spot.placeType];
                const isChecked = checkedIds.has(spot.id);
                const title = getSpotTitle(spot, locale);
                const coverUrl = spot.gallery?.[0]?.url || spot.image;
                return (
                  <div
                    key={spot.id}
                    onClick={() => onJumpToSpot(spot)}
                    className="perf-list-row h-[90px] flex items-center gap-3.5 px-3.5 hover:bg-slate-50/80 active:bg-slate-100/70 transition-colors cursor-pointer"
                  >
                    <div
                      className="relative w-[76px] h-[56px] rounded-xl overflow-hidden shrink-0 flex items-center justify-center text-lg"
                      style={{ backgroundColor: cat?.placeholderColor ?? '#64748b' }}
                    >
                      {coverUrl ? (
                        <img
                          src={coverUrl}
                          alt={title}
                          loading="lazy"
                          decoding="async"
                          referrerPolicy="no-referrer"
                          style={{ objectPosition: spot.imageFocus || '50% 50%' }}
                          className="w-full h-full object-cover"
                        />
                      ) : (
                        <span>{place?.emoji ?? '📍'}</span>
                      )}
                      {cat && (
                        <span
                          className="absolute top-1 left-1 px-1 py-[1px] rounded text-[8.5px] font-bold text-white leading-none shadow-xs"
                          style={{ backgroundColor: cat.color }}
                        >
                          {cat.short}
                        </span>
                      )}
                    </div>

                    <div className="min-w-0 flex-1 space-y-0.5">
                      <div className="flex items-center gap-1.5">
                        <div className="text-[15px] font-bold text-slate-900 truncate">
                          {title}
                        </div>
                        {spot.status === 'closed_permanently' && (
                          <span className="shrink-0 px-1.5 py-[1px] rounded-full bg-red-100 text-red-700 text-[9.5px] font-bold">
                            {locale === 'ja' ? '閉店' : locale === 'en' ? 'Closed' : locale === 'ko' ? '폐업' : '已停业'}
                          </span>
                        )}
                      </div>
                      {spot.nameJa && spot.nameJa !== title && (
                        <div className="text-xs text-slate-400 truncate">
                          {spot.nameJa}
                        </div>
                      )}
                      <div className="flex items-center gap-1.5">
                        {isChecked && subTab === 'favorites' && (
                          <span className="shrink-0 px-1.5 py-[1px] rounded-full bg-emerald-50 text-emerald-600 text-[10px] font-bold">
                            已打卡
                          </span>
                        )}
                        {spot.hours && (
                          <span className="text-[11.5px] text-slate-500 truncate">
                            {spot.hours}
                          </span>
                        )}
                      </div>
                    </div>

                    {/* A1+ minimal subtle chevron (same as Kanazawa Closed-Days sheet) */}
                    <ChevronRight className="w-4 h-4 text-slate-300 shrink-0" />
                  </div>
                );
              })}
            </div>

            <div className="text-center text-[11px] text-slate-400 pt-3">
              点击任意地点卡片即可直接飞向地图定位
            </div>
          </>
        )}
      </div>

      {/* Wishlist Open-TSP Route Planner Sheet (Portaled above MobileBottomNav) */}
      {routeSheetOpen &&
        createPortal(
          <MobileRoutePlannerSheet
            spots={favoriteSpots}
            categories={categories}
            userLocation={userLocation}
            onRequestLocation={onRequestLocation}
            onJumpToSpot={onJumpToSpot}
            onClose={() => setRouteSheetOpen(false)}
          />,
          document.body
        )}

      {/* Pilgrimage Footprint Poster Modal (Portaled above MobileBottomNav) */}
      {posterUrl &&
        createPortal(
          <div
            role="dialog"
            aria-label={getRitualStrings(locale).posterModalTitle}
            onClick={() => setPosterUrl(null)}
            className="fixed inset-0 z-[70] bg-black/75 flex items-end sm:items-center justify-center p-3"
          >
            <div
              onClick={(e) => e.stopPropagation()}
              className="animate-sheet-up w-full max-w-sm bg-[#18181B] rounded-3xl p-4 flex flex-col items-center gap-3"
              style={{ paddingBottom: 'calc(16px + env(safe-area-inset-bottom, 0px))' }}
            >
              <div className="w-full flex items-center justify-between">
                <span className="text-sm font-bold text-white">{getRitualStrings(locale).posterModalTitle}</span>
                <button
                  type="button"
                  onClick={() => setPosterUrl(null)}
                  aria-label={getRitualStrings(locale).routeCloseLabel}
                  className="w-7 h-7 rounded-full bg-white/10 text-white/80 flex items-center justify-center cursor-pointer"
                >
                  <X className="w-4 h-4" />
                </button>
              </div>
              <img
                src={posterUrl}
                alt={getRitualStrings(locale).posterModalTitle}
                className="w-[82%] max-h-[60dvh] object-contain rounded-2xl shadow-2xl"
              />
              <a
                href={posterUrl}
                download={`Hasutabi_Footprint_${Date.now()}.png`}
                className="w-full py-3 rounded-2xl bg-rose-600 text-white text-xs font-bold inline-flex items-center justify-center gap-1.5 shadow-lg active:scale-[0.99] transition"
              >
                <Download className="w-4 h-4" />
                <span>{getRitualStrings(locale).posterSaveBtn}</span>
              </a>
            </div>
          </div>,
          document.body
        )}
    </div>
  );
}
