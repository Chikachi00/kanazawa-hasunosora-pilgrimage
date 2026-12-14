import { useMemo, useState } from 'react';
import { X, CalendarOff, MapPin, ChevronRight } from 'lucide-react';
import type { CategoryConfig, Spot, WeekdayCode } from '../../types';
import { useI18n } from '../../i18n/LocaleContext';
import { getSpotTitle } from '../../i18n/translations';
import { getMobileStrings, getTodayWeekdayCode } from './mobileStrings';

const WEEKDAYS: WeekdayCode[] = ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'];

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
  const [activeDay, setActiveDay] = useState<WeekdayCode>(
    selectedWeekday ?? getTodayWeekdayCode()
  );

  const categoryMap = useMemo(
    () => new Map(categories.map((c) => [c.id, c])),
    [categories]
  );

  const closedSpots = useMemo(() => {
    return spots.filter((s) => s.closedDays?.includes(activeDay));
  }, [spots, activeDay]);

  const isAppliedToMap = selectedWeekday === activeDay;

  return (
    <div
      role="dialog"
      aria-label={ms.kanazawaClosedTitle}
      onClick={onClose}
      className="fixed inset-0 z-50 bg-slate-900/40 backdrop-blur-[2px] flex items-end justify-center"
    >
      <div
        onClick={(e) => e.stopPropagation()}
        className="animate-sheet-up w-full max-w-lg bg-white rounded-t-3xl shadow-2xl flex flex-col max-h-[82dvh]"
        style={{ paddingBottom: 'calc(16px + env(safe-area-inset-bottom, 0px))' }}
      >
        {/* Drag handle */}
        <div className="pt-2.5 pb-1 flex justify-center shrink-0">
          <div className="w-9 h-1 rounded-full bg-slate-300" />
        </div>

        {/* Header */}
        <div className="px-4 pt-1 pb-3 flex items-center justify-between border-b border-slate-100 shrink-0">
          <div className="flex items-center gap-2">
            <div className="w-8 h-8 rounded-xl bg-amber-50 text-amber-600 flex items-center justify-center">
              <CalendarOff className="w-4 h-4" />
            </div>
            <div>
              <h2 className="text-sm font-bold text-slate-900">{ms.kanazawaClosedTitle}</h2>
              <p className="text-[11px] text-slate-500">
                {ms.weekdaysFull[activeDay]} · {ms.closedOnDayCount(closedSpots.length)}
              </p>
            </div>
          </div>

          <div className="flex items-center gap-1.5">
            <button
              type="button"
              onClick={() => onApplyMapWeekday(isAppliedToMap ? null : activeDay)}
              className={`px-2.5 py-1.5 rounded-full text-[11px] font-semibold cursor-pointer transition-colors ${
                isAppliedToMap
                  ? 'bg-rose-600 text-white'
                  : 'bg-slate-100 text-slate-700 hover:bg-slate-200'
              }`}
            >
              {isAppliedToMap ? ms.clearMapFilter : ms.applyMapFilter}
            </button>
            <button
              type="button"
              onClick={onClose}
              aria-label="关闭"
              className="w-8 h-8 rounded-full bg-slate-100 text-slate-500 flex items-center justify-center cursor-pointer"
            >
              <X className="w-4 h-4" />
            </button>
          </div>
        </div>

        {/* Weekday tabs */}
        <div className="px-4 py-2.5 flex items-center gap-1.5 overflow-x-auto no-scrollbar border-b border-slate-100 shrink-0">
          {WEEKDAYS.map((day) => {
            const count = spots.filter((s) => s.closedDays?.includes(day)).length;
            const active = day === activeDay;
            return (
              <button
                key={day}
                type="button"
                onClick={() => setActiveDay(day)}
                className={`shrink-0 px-3 py-1.5 rounded-full text-xs font-semibold cursor-pointer transition-colors flex items-center gap-1 ${
                  active
                    ? 'bg-slate-900 text-white shadow-sm'
                    : 'bg-slate-100 text-slate-600'
                }`}
              >
                <span>{ms.weekdaysShort[day]}</span>
                <span
                  className={`text-[10px] px-1.5 py-0.2 rounded-full ${
                    active ? 'bg-white/20 text-white' : 'bg-white text-slate-500'
                  }`}
                >
                  {count}
                </span>
              </button>
            );
          })}
        </div>

        {/* Closed spots list */}
        <div className="flex-1 overflow-y-auto px-4 py-2.5 space-y-2">
          {closedSpots.length === 0 ? (
            <div className="py-10 text-center text-xs text-slate-400">
              {ms.noClosedSpots}
            </div>
          ) : (
            closedSpots.map((spot) => {
              const cat = categoryMap.get(spot.sourceTag);
              return (
                <div
                  key={spot.id}
                  onClick={() => {
                    onClose();
                    onJumpToSpot(spot);
                  }}
                  className="flex items-center gap-3 p-2.5 rounded-2xl bg-slate-50 hover:bg-slate-100/80 active:scale-[0.99] transition cursor-pointer"
                >
                  <div
                    className="w-11 h-11 rounded-xl overflow-hidden shrink-0 flex items-center justify-center text-white text-xs font-bold"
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
                      <span>{cat?.short ?? '圣'}</span>
                    )}
                  </div>
                  <div className="min-w-0 flex-1">
                    <div className="text-xs font-bold text-slate-900 truncate">
                      {getSpotTitle(spot, locale)}
                    </div>
                    {spot.hours && (
                      <div className="text-[11px] text-amber-700 truncate mt-0.5">
                        {spot.hours}
                      </div>
                    )}
                  </div>
                  <span className="shrink-0 inline-flex items-center gap-0.5 px-2.5 py-1 rounded-full bg-white border border-slate-200 text-[11px] font-semibold text-rose-600">
                    <MapPin className="w-3 h-3" />
                    {ms.locateOnMap}
                    <ChevronRight className="w-3 h-3" />
                  </span>
                </div>
              );
            })
          )}
        </div>
      </div>
    </div>
  );
}
