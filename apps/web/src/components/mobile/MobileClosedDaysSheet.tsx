import { useMemo, useState } from 'react';
import { Compass, ChevronRight, Image as ImageIcon } from 'lucide-react';
import type { CategoryConfig, Spot, WeekdayCode } from '../../types';
import { useI18n } from '../../i18n/LocaleContext';
import { getSpotTitle } from '../../i18n/translations';
import { getMobileStrings, getTodayWeekdayCode } from './mobileStrings';

const WEEKDAYS: WeekdayCode[] = ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'];
const DAY_SHORT_ZH: Record<WeekdayCode, string> = {
  Mon: '一',
  Tue: '二',
  Wed: '三',
  Thu: '四',
  Fri: '五',
  Sat: '六',
  Sun: '日'
};

function formatClosedBadge(days: WeekdayCode[] | undefined): string {
  if (!days || days.length === 0) return '定休';
  const indices = Array.from(
    new Set(days.map((d) => WEEKDAYS.indexOf(d)).filter((i) => i >= 0))
  ).sort((a, b) => a - b);
  if (indices.length === 0) return '定休';
  if (indices.length === 1) return `周${DAY_SHORT_ZH[WEEKDAYS[indices[0]]]}休`;
  const isContiguous =
    indices.length >= 3 && indices[indices.length - 1] - indices[0] + 1 === indices.length;
  if (isContiguous) {
    return `周${DAY_SHORT_ZH[WEEKDAYS[indices[0]]]}~${DAY_SHORT_ZH[WEEKDAYS[indices[indices.length - 1]]]}休`;
  }
  if (indices.length <= 3) {
    return `周${indices.map((i) => DAY_SHORT_ZH[WEEKDAYS[i]]).join('')}休`;
  }
  return `${indices.length}日定休`;
}

interface MobileClosedDaysSheetProps {
  spots: Spot[];
  categories: CategoryConfig[];
  selectedWeekday: WeekdayCode | null;
  onApplyMapWeekday: (day: WeekdayCode | null) => void;
  onJumpToSpot: (spot: Spot) => void;
  onClose: () => void;
}

export function MobileClosedDaysSheet({
  spots,
  categories,
  selectedWeekday,
  onApplyMapWeekday,
  onJumpToSpot,
  onClose
}: MobileClosedDaysSheetProps) {
  const { locale } = useI18n();
  const ms = getMobileStrings(locale);
  const todayCode = getTodayWeekdayCode();
  const [activeDay, setActiveDay] = useState<WeekdayCode>(selectedWeekday ?? todayCode);

  const activeDayIdx = Math.max(0, WEEKDAYS.indexOf(activeDay));

  const categoryMap = useMemo(
    () => new Map(categories.map((c) => [c.id, c])),
    [categories]
  );

  const dayCounts = useMemo(() => {
    const map: Record<WeekdayCode, number> = {
      Mon: 0,
      Tue: 0,
      Wed: 0,
      Thu: 0,
      Fri: 0,
      Sat: 0,
      Sun: 0
    };
    for (const s of spots) {
      if (s.status === 'closed_permanently' || !s.closedDays) continue;
      for (const d of s.closedDays) {
        if (d in map) map[d] += 1;
      }
    }
    return map;
  }, [spots]);

  const closedSpots = useMemo(
    () => spots.filter((s) => s.status !== 'closed_permanently' && s.closedDays?.includes(activeDay)),
    [spots, activeDay]
  );

  const isAppliedToMap = selectedWeekday === activeDay;

  return (
    <div
      role="dialog"
      aria-label={ms.kanazawaClosedTitle}
      onClick={onClose}
      className="fixed inset-0 z-50 bg-slate-900/40 flex items-end justify-center"
    >
      <div
        onClick={(e) => e.stopPropagation()}
        className="animate-sheet-up w-full max-w-lg bg-[#F6F5F2] rounded-t-[26px] shadow-2xl flex flex-col max-h-[84dvh]"
        style={{ paddingBottom: 'calc(18px + env(safe-area-inset-bottom, 0px))' }}
      >
        {/* Drag handle */}
        <div className="pt-2.5 pb-1.5 flex justify-center shrink-0">
          <div className="w-9 h-1 rounded-full bg-slate-300" />
        </div>

        {/* Header */}
        <div className="px-4 pb-3 flex items-center justify-between gap-2 shrink-0">
          <div className="min-w-0">
            <h2 className="text-[19px] font-extrabold text-slate-900 tracking-tight leading-tight">
              {ms.kanazawaClosedTitle}
            </h2>
            <div className="mt-0.5 flex items-center gap-2">
              <p className="text-xs text-slate-500 font-medium">
                {ms.weekdaysFull[activeDay]}
                {activeDay === todayCode ? '（今日）' : ''} · {ms.closedOnDayCount(closedSpots.length)}
              </p>
              {activeDay !== todayCode && (
                <button
                  type="button"
                  onClick={() => setActiveDay(todayCode)}
                  className="px-2 py-0.5 rounded-full bg-rose-50 text-rose-600 text-[10.5px] font-semibold cursor-pointer active:scale-95 transition-transform"
                >
                  回到今日
                </button>
              )}
            </div>
          </div>

          <button
            type="button"
            onClick={() => {
              onApplyMapWeekday(isAppliedToMap ? null : activeDay);
              onClose();
            }}
            className={`shrink-0 inline-flex items-center gap-1 px-3 py-1.5 rounded-full text-xs font-semibold cursor-pointer transition-colors border ${
              isAppliedToMap
                ? 'bg-rose-600 text-white border-rose-600'
                : 'bg-rose-50 text-rose-700 border-rose-200 active:bg-rose-100'
            }`}
          >
            <Compass className="w-3.5 h-3.5" />
            <span>{isAppliedToMap ? ms.clearMapFilter : '地图高亮'}</span>
          </button>
        </div>

        {/* 7-Day Single-Row GPU Spring Sliding Calendar Strip */}
        <div className="mx-4 mb-3 bg-white rounded-2xl p-1 border border-slate-200/80 shrink-0">
          <div className="relative grid grid-cols-7 h-[48px]">
            <div
              aria-hidden="true"
              className="pointer-events-none absolute top-0 bottom-0 left-0 w-[calc(100%/7)] rounded-xl bg-rose-600 shadow-[0_4px_12px_rgba(225,29,72,0.28)] transition-transform duration-300 ease-[cubic-bezier(0.32,0.72,0,1)] will-change-transform"
              style={{ transform: `translate3d(${activeDayIdx * 100}%, 0, 0)` }}
            />

            {WEEKDAYS.map((day) => {
              const active = day === activeDay;
              const isToday = day === todayCode;
              return (
                <button
                  key={day}
                  type="button"
                  onClick={() => setActiveDay(day)}
                  className="relative z-10 flex flex-col items-center justify-center rounded-xl cursor-pointer select-none"
                >
                  {isToday && (
                    <span
                      className={`absolute top-1 w-1 h-1 rounded-full transition-colors ${
                        active ? 'bg-white' : 'bg-rose-600'
                      }`}
                    />
                  )}
                  <span
                    className={`text-xs font-bold leading-tight transition-colors ${
                      active ? 'text-white' : 'text-slate-600'
                    }`}
                  >
                    {locale === 'zh' || locale === 'ja' ? DAY_SHORT_ZH[day] : ms.weekdaysShort[day]}
                  </span>
                  <span
                    className={`text-[10px] font-semibold leading-tight mt-0.5 transition-colors ${
                      active ? 'text-white/85' : 'text-slate-400'
                    }`}
                  >
                    {dayCounts[day]}
                  </span>
                </button>
              );
            })}
          </div>
        </div>

        {/* Unified White Thumbnail List (Plan A1+) */}
        <div className="flex-1 overflow-y-auto px-4 pb-2 overscroll-contain">
          {closedSpots.length === 0 ? (
            <div className="bg-white rounded-[20px] border border-slate-200/80 py-10 text-center text-xs font-semibold text-emerald-600">
              {ms.noClosedSpots}
            </div>
          ) : (
            <>
              <div className="bg-white rounded-[20px] border border-slate-200/80 overflow-hidden divide-y divide-slate-100">
                {closedSpots.map((spot) => {
                  const cat = categoryMap.get(spot.sourceTag);
                  const title = getSpotTitle(spot, locale);
                  const closedBadge = formatClosedBadge(spot.closedDays);
                  const coverUrl = spot.gallery?.[0]?.url || spot.image;
                  return (
                    <button
                      key={spot.id}
                      type="button"
                      onClick={() => {
                        onClose();
                        onJumpToSpot(spot);
                      }}
                      className="w-full flex items-center gap-3 px-3 py-2.5 text-left hover:bg-slate-50/80 active:bg-slate-100/70 transition-colors cursor-pointer"
                    >
                      <div className="relative w-[62px] h-[46px] rounded-[10px] overflow-hidden shrink-0 bg-slate-100 flex items-center justify-center">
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
                          <ImageIcon className="w-4 h-4 text-slate-300" />
                        )}
                        {cat && (
                          <span
                            className="absolute top-[3px] left-[3px] px-1 py-[1px] rounded text-[8px] font-bold text-white leading-none shadow-xs"
                            style={{ backgroundColor: cat.color }}
                          >
                            {cat.short}
                          </span>
                        )}
                      </div>

                      <div className="min-w-0 flex-1">
                        <div className="flex items-center gap-1.5">
                          <span className="text-[13.5px] font-bold text-slate-900 truncate">
                            {title}
                          </span>
                          <span className="shrink-0 px-1.5 py-[1px] rounded-full bg-amber-100 text-amber-800 text-[10px] font-bold">
                            {closedBadge}
                          </span>
                        </div>
                        {spot.nameJa && spot.nameJa !== title && (
                          <div className="text-[11px] text-slate-400 truncate mt-0.5">
                            {spot.nameJa}
                          </div>
                        )}
                        {spot.hours && (
                          <div className="text-[11px] text-slate-500 truncate mt-0.5">
                            {spot.hours}
                          </div>
                        )}
                      </div>

                      <ChevronRight className="w-4 h-4 text-slate-300 shrink-0" />
                    </button>
                  );
                })}
              </div>

              <div className="text-center text-[11px] text-slate-400 pt-3 pb-1">
                点击任意地点卡片即可直接飞向地图定位
              </div>
            </>
          )}
        </div>
      </div>
    </div>
  );
}
