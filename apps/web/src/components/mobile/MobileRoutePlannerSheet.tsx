import { useMemo, useState } from 'react';
import { X, Route, Navigation, MapPin, AlertTriangle, Footprints, LocateFixed } from 'lucide-react';
import type { CategoryConfig, Spot, WeekdayCode } from '../../types';
import { useI18n } from '../../i18n/LocaleContext';
import { getSpotTitle } from '../../i18n/translations';
import { formatRouteAlgorithmLabel, getRitualStrings } from '../../i18n/ritualStrings';
import {
  buildGoogleMapsMultiStopUrl,
  formatDistanceShort,
  optimizePilgrimageRoute
} from '../../utils/routePlanner';
import { KANAZAWA_STATION_COORD } from '../../utils/kanazawaRituals';
import { getMobileStrings, getTodayWeekdayCode } from './mobileStrings';

interface MobileRoutePlannerSheetProps {
  spots: Spot[];
  categories: CategoryConfig[];
  userLocation: { lat: number; lng: number } | null;
  onRequestLocation: () => void;
  onJumpToSpot: (spot: Spot) => void;
  onClose: () => void;
}

export function MobileRoutePlannerSheet({
  spots,
  categories,
  userLocation,
  onRequestLocation,
  onJumpToSpot,
  onClose
}: MobileRoutePlannerSheetProps) {
  const { locale } = useI18n();
  const ms = getMobileStrings(locale);
  const rs = getRitualStrings(locale);
  const [startMode, setStartMode] = useState<'gps' | 'station'>(userLocation ? 'gps' : 'station');
  const todayCode: WeekdayCode = getTodayWeekdayCode();

  const categoryMap = useMemo(
    () => new Map(categories.map((c) => [c.id, c])),
    [categories]
  );

  const effectiveStart =
    startMode === 'gps' && userLocation
      ? { lat: userLocation.lat, lng: userLocation.lng, label: rs.routeStartGps }
      : { lat: KANAZAWA_STATION_COORD.lat, lng: KANAZAWA_STATION_COORD.lng, label: rs.routeStartStation };

  const plan = useMemo(
    () =>
      optimizePilgrimageRoute(
        spots,
        effectiveStart.lat,
        effectiveStart.lng,
        todayCode
      ),
    [spots, effectiveStart.lat, effectiveStart.lng, todayCode]
  );

  const closedTodayCount = useMemo(
    () => plan.stops.filter((s) => s.isClosedOnDay).length,
    [plan.stops]
  );

  const mapsUrl = useMemo(
    () =>
      buildGoogleMapsMultiStopUrl(
        effectiveStart.lat,
        effectiveStart.lng,
        plan.stops.map((s) => s.spot)
      ),
    [effectiveStart.lat, effectiveStart.lng, plan.stops]
  );

  const estHours = Math.floor(plan.totalWalkMinutes / 60);
  const estRemMins = plan.totalWalkMinutes % 60;
  const timeText =
    estHours > 0 ? rs.routeTimeHoursMins(estHours, estRemMins) : rs.routeTimeMins(plan.totalWalkMinutes);

  return (
    <div
      role="dialog"
      aria-label={rs.routeDialogLabel}
      onClick={onClose}
      className="fixed inset-0 z-[70] bg-slate-900/45 flex items-end justify-center"
    >
      <div
        onClick={(e) => e.stopPropagation()}
        className="animate-sheet-up w-full max-w-lg bg-[#F7F4EF] rounded-t-[26px] shadow-2xl flex flex-col max-h-[86dvh]"
        style={{ paddingBottom: 'calc(18px + env(safe-area-inset-bottom, 0px))' }}
      >
        {/* Drag Handle */}
        <div className="pt-2.5 pb-1.5 flex justify-center shrink-0">
          <div className="w-10 h-1 rounded-full bg-slate-300" />
        </div>

        {/* Header */}
        <div className="px-4 pb-3 flex items-start justify-between gap-2 shrink-0">
          <div className="min-w-0">
            <div className="flex items-center gap-1.5 flex-wrap">
              <Route className="w-4 h-4 text-rose-600 shrink-0" />
              <h2 className="text-[18px] font-extrabold text-slate-900">{rs.routeTitle}</h2>
              <span className="px-2 py-0.5 rounded-full bg-rose-50 text-[10px] font-bold text-rose-600">
                {formatRouteAlgorithmLabel(plan.algorithmLabel, locale)}
              </span>
            </div>
            <p className="text-[11.5px] text-slate-500 mt-0.5">
              {rs.routeSummary(
                effectiveStart.label,
                plan.stops.length,
                formatDistanceShort(plan.totalDistanceMeters),
                timeText
              )}
            </p>
          </div>

          <button
            type="button"
            onClick={onClose}
            aria-label={rs.routeCloseLabel}
            className="w-8 h-8 rounded-full bg-white border border-slate-200/80 text-slate-500 flex items-center justify-center cursor-pointer shrink-0"
          >
            <X className="w-4 h-4" />
          </button>
        </div>

        {/* Start Point Toggle Pill */}
        <div className="px-4 pb-2.5 flex items-center gap-2 shrink-0 flex-wrap">
          <button
            type="button"
            onClick={() => setStartMode('station')}
            className={`px-3 py-1.5 rounded-full text-[11.5px] font-bold transition cursor-pointer ${
              startMode === 'station' || !userLocation
                ? 'bg-[#FFF1F2] border border-[#F4A5B2] text-[#9F1239]'
                : 'bg-white border border-slate-200/80 text-slate-600'
            }`}
          >
            {rs.routeFromStationBtn}
          </button>

          <button
            type="button"
            onClick={() => {
              if (!userLocation) {
                onRequestLocation();
              }
              setStartMode('gps');
            }}
            className={`px-3 py-1.5 rounded-full text-[11.5px] font-bold inline-flex items-center gap-1 transition cursor-pointer ${
              startMode === 'gps' && userLocation
                ? 'bg-[#FFF1F2] border border-[#F4A5B2] text-[#9F1239]'
                : 'bg-white border border-slate-200/80 text-slate-600'
            }`}
          >
            <LocateFixed className="w-3.5 h-3.5" />
            <span>{userLocation ? rs.routeFromGpsBtn : rs.routeRequestGpsBtn}</span>
          </button>
        </div>

        {/* Today Closed Warning */}
        {closedTodayCount > 0 && (
          <div className="mx-4 mb-2.5 px-3 py-2 rounded-xl bg-amber-50 border border-amber-200/80 flex items-center gap-2 shrink-0">
            <AlertTriangle className="w-4 h-4 text-amber-600 shrink-0" />
            <span className="text-[11.5px] font-medium text-amber-900">
              {rs.routeClosedWarning(ms.weekdaysFull[todayCode], closedTodayCount)}
            </span>
          </div>
        )}

        {/* Ordered Stops List */}
        <div className="flex-1 overflow-y-auto px-4 pb-3 space-y-2 overscroll-contain">
          {plan.stops.map((item) => {
            const cat = categoryMap.get(item.spot.sourceTag);
            const title = getSpotTitle(item.spot, locale);
            return (
              <button
                key={item.spot.id}
                type="button"
                onClick={() => {
                  onClose();
                  onJumpToSpot(item.spot);
                }}
                className={`w-full text-left rounded-2xl bg-white border p-3 flex items-center gap-3 active:scale-[0.99] transition cursor-pointer ${
                  item.isPermanentlyClosed
                    ? 'border-red-200/70 opacity-60'
                    : item.isClosedOnDay
                      ? 'border-amber-300/80'
                      : 'border-slate-200/75'
                }`}
              >
                <div
                  className="w-7 h-7 rounded-full text-white text-xs font-extrabold flex items-center justify-center shrink-0 shadow-xs"
                  style={{
                    backgroundColor: item.isPermanentlyClosed
                      ? '#94A3B8'
                      : cat?.color ?? '#E11D48'
                  }}
                >
                  {item.order}
                </div>

                <div className="min-w-0 flex-1">
                  <div className="flex items-center gap-1.5">
                    <span className="text-[13.5px] font-bold text-slate-900 truncate">
                      {title}
                    </span>
                    {item.isPermanentlyClosed && (
                      <span className="shrink-0 px-1.5 py-0.5 rounded-full bg-red-100 text-red-700 text-[9.5px] font-bold">
                        {rs.routeStatusClosed}
                      </span>
                    )}
                    {item.isClosedOnDay && !item.isPermanentlyClosed && (
                      <span className="shrink-0 px-1.5 py-0.5 rounded-full bg-amber-100 text-amber-800 text-[9.5px] font-bold">
                        {rs.routeStatusRestDay}
                      </span>
                    )}
                  </div>
                  <div className="mt-0.5 flex items-center gap-2 text-[11px] text-slate-500">
                    <span className="inline-flex items-center gap-0.5">
                      <Footprints className="w-3 h-3 text-slate-400 shrink-0" />
                      {rs.routeLegHint(formatDistanceShort(item.legDistanceMeters), item.estimatedWalkMinutes)}
                    </span>
                  </div>
                </div>

                <MapPin className="w-4 h-4 text-slate-300 shrink-0" />
              </button>
            );
          })}
        </div>

        {/* Footer Action: Open Multi-Stop Google Maps Walking Route */}
        {mapsUrl && (
          <div className="px-4 pt-2 border-t border-slate-200/60 shrink-0">
            <a
              href={mapsUrl}
              target="_blank"
              rel="noopener noreferrer"
              className="w-full h-11 rounded-full bg-rose-600 text-white text-[13px] font-bold inline-flex items-center justify-center gap-1.5 shadow-md active:scale-[0.99] transition px-3"
            >
              <Navigation className="w-4 h-4 shrink-0" />
              <span className="truncate">
                {rs.routeOpenMapsBtn(plan.stops.filter((s) => !s.isPermanentlyClosed).length > 9)}
              </span>
            </a>
          </div>
        )}
      </div>
    </div>
  );
}
