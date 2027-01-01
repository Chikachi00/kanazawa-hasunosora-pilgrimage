import { useEffect, useMemo, useRef, useState } from 'react';
import { createPortal } from 'react-dom';
import {
  Map as MapIcon,
  Compass,
  Ticket,
  TrainFront,
  Bus,
  Clock,
  RefreshCw,
  MapPin,
  Info,
  Navigation,
  ExternalLink,
  X,
  Download,
  MoreHorizontal
} from 'lucide-react';
import { useI18n } from '../../i18n/LocaleContext';
import {
  getTransitStrings,
  type TransitPassFilter
} from '../../i18n/transitStrings';

function openGoogleMapsTransit(origin: string, destination: string) {
  const params = new URLSearchParams({
    api: '1',
    origin,
    destination,
    travelmode: 'transit'
  });
  window.open(`https://www.google.com/maps/dir/?${params.toString()}`, '_blank', 'noopener,noreferrer');
}

/** Smooth 120Hz zero-corner-pop collapsible container using CSS Grid row animation + GPU opacity/transform */
function SmoothCollapsibleBox({
  visible,
  bottomGap = true,
  children
}: {
  visible: boolean;
  bottomGap?: boolean;
  children: React.ReactNode;
}) {
  return (
    <div
      aria-hidden={!visible}
      className="grid transition-[grid-template-rows,opacity] duration-220 ease-[cubic-bezier(0.32,0.72,0,1)] will-change-[grid-template-rows,opacity]"
      style={{
        gridTemplateRows: visible ? '1fr' : '0fr',
        opacity: visible ? 1 : 0,
        pointerEvents: visible ? 'auto' : 'none'
      }}
    >
      <div className="overflow-hidden min-h-0">
        <div
          className={`transition-transform duration-220 ease-[cubic-bezier(0.32,0.72,0,1)] will-change-transform ${
            bottomGap ? 'pb-3' : ''
          }`}
          style={{
            transform: visible ? 'translate3d(0, 0, 0)' : 'translate3d(0, -6px, 0)'
          }}
        >
          {children}
        </div>
      </div>
    </div>
  );
}

interface MobileTransitViewProps {
  userLocation: { lat: number; lng: number } | null;
  onOpenCoverageMap: () => void;
}

export function MobileTransitView({
  userLocation,
  onOpenCoverageMap
}: MobileTransitViewProps) {
  const { locale } = useI18n();
  const ts = useMemo(() => getTransitStrings(locale), [locale]);

  const [selectedPass, setSelectedPass] = useState<TransitPassFilter>('ALL');
  const [lastActivePass, setLastActivePass] = useState<TransitPassFilter>('JR_HOKURIKU');
  const [onlyCovered, setOnlyCovered] = useState(false);
  const [activeSegment, setActiveSegment] = useState<0 | 1 | 2>(0);
  const [slideDir, setSlideDir] = useState<1 | -1>(1);
  const [showDestSheet, setShowDestSheet] = useState(false);
  const [selectedDestIdx, setSelectedDestIdx] = useState(0);

  const passOptions = useMemo<Array<{ id: TransitPassFilter; label: string }>>(
    () => [
      { id: 'ALL', label: ts.passAll },
      { id: 'JR_HOKURIKU', label: ts.passJr },
      { id: 'KANAZAWA_1DAY', label: ts.passBus1d }
    ],
    [ts]
  );

  const segRoutes = useMemo(() => {
    if (activeSegment === 0) return ts.railRoutes;
    if (activeSegment === 1) return ts.kanazawaBusRoutes;
    return ts.kagaNotoRoutes;
  }, [activeSegment, ts]);

  const hasVisibleRoute = useMemo(() => {
    if (selectedPass === 'ALL' || !onlyCovered) return segRoutes.length > 0;
    return segRoutes.some((r) => {
      const cov = selectedPass === 'JR_HOKURIKU' ? r.jrCoverage : r.bus1dCoverage;
      return cov !== 'PAID';
    });
  }, [segRoutes, selectedPass, onlyCovered]);

  const handleSelectSegment = (next: 0 | 1 | 2) => {
    if (next === activeSegment) return;
    setSlideDir(next > activeSegment ? 1 : -1);
    setActiveSegment(next);
  };

  const isJrOverview = lastActivePass === 'JR_HOKURIKU';
  const overviewRules = isJrOverview
    ? [
        { dot: '#047857', text: ts.jrRules[0] },
        { dot: '#B45309', text: ts.jrRules[1] },
        { dot: '#A8A29E', text: ts.jrRules[2] }
      ]
    : [
        { dot: '#047857', text: ts.bus1dRules[0] },
        { dot: '#047857', text: ts.bus1dRules[1] },
        { dot: '#A8A29E', text: ts.bus1dRules[2] }
      ];

  const activeDest = ts.quickDests[selectedDestIdx] ?? ts.quickDests[0];
  const useJrInSheet = selectedPass === 'JR_HOKURIKU';

  return (
    <div
      className="fixed inset-0 z-25 flex flex-col overflow-hidden"
      style={{
        background: 'linear-gradient(180deg, #FDF6F3 0%, #F7F4EF 24%, #F7F4EF 100%)',
        paddingTop: 'env(safe-area-inset-top, 0px)'
      }}
    >
      {/* Top Editorial Header */}
      <div className="px-4 pt-3 pb-2.5 flex items-end justify-between gap-2 shrink-0 max-w-lg w-full mx-auto">
        <div className="min-w-0">
          <h1 className="text-[22px] sm:text-[24px] font-extrabold text-[#1C1917] tracking-tight leading-none truncate">
            {ts.pageTitle}
          </h1>
          <p className="text-[11.5px] text-[#78716C] mt-1 leading-none truncate">
            {ts.pageSubtitle}
          </p>
        </div>

        <div className="flex items-center gap-1.5 shrink-0">
          <button
            type="button"
            onClick={onOpenCoverageMap}
            className="px-2.5 py-1.5 rounded-full bg-white border border-[#EAE4DC] shadow-2xs text-[11px] font-bold text-[#1C1917] inline-flex items-center gap-1 active:scale-95 transition cursor-pointer whitespace-nowrap"
          >
            <MapIcon className="w-3.5 h-3.5 text-[#E11D48] shrink-0" />
            <span>{ts.coverageMapBtn}</span>
          </button>

          <button
            type="button"
            onClick={() => setShowDestSheet(true)}
            className="px-2.5 py-1.5 rounded-full bg-white border border-[#EAE4DC] shadow-2xs text-[11px] font-bold text-[#1C1917] inline-flex items-center gap-1 active:scale-95 transition cursor-pointer whitespace-nowrap"
          >
            <Compass className="w-3.5 h-3.5 text-[#E11D48] shrink-0" />
            <span>{ts.quickDestBtn}</span>
          </button>
        </div>
      </div>

      {/* Horizontal Scrollable Pass Filter Chips (Soft Sakura Selected State) */}
      <div className="px-4 pb-2.5 flex items-center gap-1.5 overflow-x-auto no-scrollbar shrink-0 max-w-lg w-full mx-auto">
        {passOptions.map((pass) => {
          const selected = selectedPass === pass.id;
          return (
            <button
              key={pass.id}
              type="button"
              onClick={() => {
                setSelectedPass(pass.id);
                if (pass.id === 'ALL') {
                  setOnlyCovered(false);
                } else {
                  setLastActivePass(pass.id);
                }
              }}
              className={`shrink-0 px-3 py-1.5 rounded-full text-[11.5px] inline-flex items-center gap-1 transition-[background-color,border-color,color,box-shadow] duration-200 cursor-pointer ${
                selected
                  ? 'bg-[#FFF1F2] border border-[#F4A5B2] text-[#9F1239] font-bold shadow-xs'
                  : 'bg-white border border-[#EAE4DC] text-[#78716C] font-medium active:bg-[#FAF7F2]'
              }`}
            >
              {pass.id !== 'ALL' && <Ticket className="w-3 h-3 shrink-0" />}
              <span>{pass.label}</span>
            </button>
          );
        })}
      </div>

      {/* 3-Segment GPU Sliding Capsule */}
      <div className="px-4 pb-2.5 shrink-0 max-w-lg w-full mx-auto">
        <div className="relative grid grid-cols-3 p-[3px] h-10 rounded-[14px] bg-[#ECE5DC]">
          <div
            aria-hidden="true"
            className="pointer-events-none absolute top-[3px] bottom-[3px] left-[3px] w-[calc((100%-6px)/3)] rounded-[11px] bg-white shadow-xs transition-transform duration-300 ease-[cubic-bezier(0.22,1,0.36,1)] will-change-transform"
            style={{ transform: `translate3d(${activeSegment * 100}%, 0, 0)` }}
          />
          {ts.segments.map((label, idx) => {
            const segId = idx as 0 | 1 | 2;
            const active = activeSegment === segId;
            return (
              <button
                key={segId}
                type="button"
                onClick={() => handleSelectSegment(segId)}
                className={`relative z-10 rounded-[11px] px-1 text-[12px] font-bold transition-colors duration-200 cursor-pointer truncate ${
                  active ? 'text-[#1C1917]' : 'text-[#78716C]'
                }`}
              >
                {label}
              </button>
            );
          })}
        </div>
      </div>

      {/* Main Scrollable Route Feed with Directional Slide Animation */}
      <div
        className="flex-1 overflow-y-auto px-4 pt-0.5 overscroll-contain max-w-lg w-full mx-auto"
        style={{ paddingBottom: 'calc(108px + env(safe-area-inset-bottom, 0px))' }}
      >
        {/* Zero-Reflow Smooth Collapsible Pass Overview Card */}
        <SmoothCollapsibleBox visible={selectedPass !== 'ALL'}>
          <div className="rounded-[18px] bg-white border border-[#E5DCD0] px-4 py-3.5 space-y-2.5">
            <div className="flex items-center justify-between gap-2">
              <div className="flex items-center gap-1.5 min-w-0">
                <Ticket className="w-4 h-4 text-[#1C1917] shrink-0" />
                <span className="text-[13.5px] font-extrabold text-[#1C1917] truncate">
                  {isJrOverview ? ts.jrOverviewTitle : ts.bus1dOverviewTitle}
                </span>
              </div>
              <span className="shrink-0 px-2.5 py-0.5 rounded-full bg-[#FDF3E7] border border-[#F3DEC5] text-[11px] font-bold text-[#9A3412]">
                {isJrOverview ? '¥7,000' : '¥800'}
              </span>
            </div>

            <div className="space-y-1.5">
              {overviewRules.map((rule) => (
                <div key={rule.text} className="flex items-start gap-2">
                  <span
                    className="w-1.5 h-1.5 rounded-full mt-[6px] shrink-0"
                    style={{ backgroundColor: rule.dot }}
                  />
                  <p className="text-[11.5px] text-[#57534E] leading-[1.48]">{rule.text}</p>
                </div>
              ))}
            </div>

            <div className="h-px bg-[#F1ECE5]" />

            <div className="flex items-center justify-between gap-2">
              <span className="text-[12px] font-semibold text-[#1C1917]">
                {ts.onlyCoveredLabel}
              </span>
              <button
                type="button"
                role="switch"
                aria-checked={onlyCovered}
                onClick={() => setOnlyCovered((v) => !v)}
                className={`relative shrink-0 w-11 h-6 rounded-full transition-colors duration-200 cursor-pointer ${
                  onlyCovered ? 'bg-[#D64560]' : 'bg-[#D6D3D1]'
                }`}
              >
                <span
                  className="block w-5 h-5 rounded-full bg-white shadow-xs transition-transform duration-200 ease-[cubic-bezier(0.22,1,0.36,1)]"
                  style={{
                    transform: onlyCovered ? 'translate3d(22px, 0, 0)' : 'translate3d(2px, 0, 0)'
                  }}
                />
              </button>
            </div>
          </div>
        </SmoothCollapsibleBox>

        {/* Segment Content Wrapper with Directional Horizontal Slide */}
        <div
          key={activeSegment}
          className={slideDir > 0 ? 'animate-seg-slide-left' : 'animate-seg-slide-right'}
        >
          {/* Empty Covered State */}
          <SmoothCollapsibleBox visible={!hasVisibleRoute}>
            <div className="rounded-2xl bg-[#FFFBF7] border border-[#F1E3D5] px-4 py-6 text-center space-y-1">
              <div className="text-[13px] font-bold text-[#1C1917]">
                {ts.emptyCoveredTitle}
              </div>
              <p className="text-[11.5px] text-[#78716C]">
                {ts.emptyCoveredDesc}
              </p>
            </div>
          </SmoothCollapsibleBox>

          {/* Route Cards */}
          {segRoutes.map((route) => {
            const activeCoverage =
              selectedPass === 'KANAZAWA_1DAY' ? route.bus1dCoverage : route.jrCoverage;
            const isCoveredForSelected = selectedPass === 'ALL' || activeCoverage !== 'PAID';
            const isRouteVisible = selectedPass === 'ALL' || !onlyCovered || isCoveredForSelected;

            const badgeText =
              selectedPass === 'ALL'
                ? route.tagAll
                : selectedPass === 'JR_HOKURIKU'
                  ? route.tagJr
                  : route.tagBus1d;

            const pillStyle =
              activeCoverage === 'FREE'
                ? { bg: '#ECFDF5', fg: '#047857' }
                : activeCoverage === 'WARN'
                  ? { bg: '#FEF3C7', fg: '#B45309' }
                  : { bg: '#F5F2EC', fg: '#78716C' };

            const tileStyle =
              activeCoverage === 'FREE'
                ? { bg: '#ECFDF5', fg: '#047857' }
                : activeCoverage === 'WARN'
                  ? { bg: '#FEF3C7', fg: '#B45309' }
                  : { bg: '#F5F0E8', fg: '#44403C' };

            return (
              <SmoothCollapsibleBox key={route.id} visible={isRouteVisible}>
                <div className="space-y-1.5">
                  {route.sectionTitle && (
                    <div className="text-[11px] font-bold text-[#8C7A6B] pl-0.5">
                      {route.sectionTitle}
                    </div>
                  )}

                  <div
                    className="rounded-[20px] bg-white overflow-hidden shadow-2xs transition-[opacity,border-color] duration-220"
                    style={{
                      opacity: isCoveredForSelected ? 1 : 0.46,
                      border: `1px solid ${
                        selectedPass !== 'ALL' && isCoveredForSelected ? '#A7F3D0' : '#EAE4DC'
                      }`
                    }}
                  >
                    <div className="px-4 py-3.5 space-y-2.5">
                      {/* Header Row */}
                      <div className="flex items-start gap-2.5">
                        <div
                          className="w-[34px] h-[34px] rounded-[10px] flex items-center justify-center shrink-0 transition-colors duration-200"
                          style={{ backgroundColor: tileStyle.bg, color: tileStyle.fg }}
                        >
                          {route.isRail ? (
                            <TrainFront className="w-[18px] h-[18px]" />
                          ) : (
                            <Bus className="w-[18px] h-[18px]" />
                          )}
                        </div>

                        <div className="flex-1 min-w-0">
                          <div className="flex items-start justify-between gap-2">
                            <h3 className="text-[14.5px] font-extrabold text-[#1C1917] leading-[1.3]">
                              {route.title}
                            </h3>
                            <span
                              className="shrink-0 px-2 py-0.5 rounded-full text-[10px] font-bold transition-colors duration-200"
                              style={{ backgroundColor: pillStyle.bg, color: pillStyle.fg }}
                            >
                              {badgeText}
                            </span>
                          </div>
                          <p className="text-[11.5px] text-[#78716C] mt-0.5 leading-snug">
                            {route.subtitle}
                          </p>
                        </div>
                      </div>

                      {/* Warm Washi 3-Column Spec Strip */}
                      <div className="rounded-xl bg-[#FCF8F2] border border-[#F1E7DA] grid grid-cols-[1fr_1fr_1.1fr] divide-x divide-[#F1E7DA]">
                        <div className="px-2 py-2 space-y-0.5">
                          <div className="flex items-center gap-1 text-[10px] font-bold text-[#9A7B64]">
                            <Clock className="w-2.5 h-2.5 shrink-0" />
                            <span className="truncate">{ts.specDuration}</span>
                          </div>
                          <div className="text-[11.5px] font-bold text-[#1C1917] leading-tight">
                            {route.duration}
                          </div>
                        </div>

                        <div className="px-2 py-2 space-y-0.5">
                          <div className="flex items-center gap-1 text-[10px] font-bold text-[#9A7B64]">
                            <RefreshCw className="w-2.5 h-2.5 shrink-0" />
                            <span className="truncate">{ts.specFrequency}</span>
                          </div>
                          <div className="text-[11.5px] font-bold text-[#1C1917] leading-tight">
                            {route.frequency}
                          </div>
                        </div>

                        <div className="px-2 py-2 space-y-0.5">
                          <div className="flex items-center gap-1 text-[10px] font-bold text-[#9A7B64]">
                            <MapPin className="w-2.5 h-2.5 shrink-0" />
                            <span className="truncate">{ts.specPlatform}</span>
                          </div>
                          <div className="text-[11.5px] font-bold text-[#1C1917] leading-tight">
                            {route.platform}
                          </div>
                        </div>
                      </div>

                      <p className="text-[12px] text-[#57534E] leading-[1.55]">
                        {route.description}
                      </p>

                      {route.warning && (
                        <div className="flex rounded-r-lg bg-[#FFFBF2] overflow-hidden">
                          <div className="w-[2.5px] bg-[#D97706] shrink-0" />
                          <div className="flex items-start gap-1.5 px-2.5 py-2">
                            <Info className="w-3.5 h-3.5 text-[#D97706] shrink-0 mt-0.5" />
                            <p className="text-[11px] text-[#92400E] leading-[1.5]">
                              {route.warning}
                            </p>
                          </div>
                        </div>
                      )}
                    </div>

                    {/* Crisp Hairline Action Footer */}
                    <div className="border-t border-[#F1ECE5] bg-[#FDFCFA] grid grid-cols-2 divide-x divide-[#F1ECE5]">
                      <button
                        type="button"
                        onClick={() => {
                          const origin =
                            route.preferUserOrigin && userLocation
                              ? `${userLocation.lat},${userLocation.lng}`
                              : route.defaultOrigin;
                          openGoogleMapsTransit(origin, route.destination);
                        }}
                        className="py-2.5 px-2 inline-flex items-center justify-center gap-1.5 text-[12px] font-bold text-[#1C1917] active:bg-[#F5F2EC] transition-colors cursor-pointer"
                      >
                        <Navigation className="w-3.5 h-3.5 text-[#57534E] shrink-0" />
                        <span className="truncate">{ts.liveScheduleBtn}</span>
                      </button>

                      <button
                        type="button"
                        onClick={() =>
                          window.open(route.officialUrl, '_blank', 'noopener,noreferrer')
                        }
                        className="py-2.5 px-2 inline-flex items-center justify-center gap-1.5 text-[12px] font-bold text-[#1C1917] active:bg-[#F5F2EC] transition-colors cursor-pointer"
                      >
                        <ExternalLink className="w-3.5 h-3.5 text-[#1C1917] shrink-0" />
                        <span className="truncate">{ts.officialTimetableBtn}</span>
                      </button>
                    </div>
                  </div>
                </div>
              </SmoothCollapsibleBox>
            );
          })}

          {/* Kanazawa Bus Tip Banner when Pass == ALL */}
          {activeSegment === 1 && (
            <SmoothCollapsibleBox visible={selectedPass === 'ALL'}>
              <div className="rounded-2xl bg-[#FFFBF7] border border-[#F1E3D5] px-3.5 py-3 flex items-start gap-2">
                <Info className="w-4 h-4 text-[#C2410C] shrink-0 mt-0.5" />
                <p className="text-[11.5px] text-[#57534E] leading-[1.55]">
                  {ts.kanazawaBusTip}
                </p>
              </div>
            </SmoothCollapsibleBox>
          )}
        </div>
      </div>

      {/* Kanazawa Quick Destination Recommendation Bottom Sheet (Portaled above MobileBottomNav) */}
      {showDestSheet &&
        createPortal(
          <div
            role="dialog"
            aria-label={ts.destSheetTitle}
            onClick={() => setShowDestSheet(false)}
            className="fixed inset-0 z-[70] bg-slate-900/45 flex items-end justify-center"
          >
            <div
              onClick={(e) => e.stopPropagation()}
              className="animate-sheet-up w-full max-w-lg bg-[#F7F4EF] rounded-t-[26px] shadow-2xl px-4 pt-2.5 space-y-3"
              style={{ paddingBottom: 'calc(22px + env(safe-area-inset-bottom, 0px))' }}
            >
              <div className="flex justify-center">
                <div className="w-10 h-1 rounded-full bg-slate-300" />
              </div>

              <div className="flex items-start justify-between gap-2">
                <div className="min-w-0">
                  <h2 className="text-[17px] font-extrabold text-[#1C1917]">
                    {ts.destSheetTitle}
                  </h2>
                  <p className="text-[11.5px] text-[#78716C] mt-0.5">
                    {selectedPass === 'JR_HOKURIKU'
                      ? ts.destSheetSubJr
                      : selectedPass === 'KANAZAWA_1DAY'
                        ? ts.destSheetSubBus1d
                        : ts.destSheetSubAll}
                  </p>
                </div>
                <button
                  type="button"
                  onClick={() => setShowDestSheet(false)}
                  className="w-8 h-8 rounded-full bg-white border border-[#EAE4DC] text-[#78716C] flex items-center justify-center shrink-0 cursor-pointer"
                  aria-label={ts.closeLabel}
                >
                  <X className="w-4 h-4" />
                </button>
              </div>

              {/* 2-Column District Grid */}
              <div className="grid grid-cols-2 gap-2">
                {ts.quickDests.map((dest, idx) => {
                  const selected = idx === selectedDestIdx;
                  return (
                    <button
                      key={dest.mapDestination}
                      type="button"
                      onClick={() => setSelectedDestIdx(idx)}
                      className={`text-left px-3 py-2.5 rounded-[14px] transition-[background-color,border-color] duration-150 cursor-pointer ${
                        selected
                          ? 'bg-[#FFF1F2] border border-[#F4A5B2]'
                          : 'bg-white border border-[#EAE4DC] active:bg-[#FAF7F2]'
                      }`}
                    >
                      <div
                        className={`text-[12.5px] font-extrabold truncate ${
                          selected ? 'text-[#9F1239]' : 'text-[#1C1917]'
                        }`}
                      >
                        {dest.name}
                      </div>
                      <div className="text-[10.5px] text-[#78716C] truncate mt-0.5">
                        {dest.stopHint}
                      </div>
                    </button>
                  );
                })}
              </div>

              {/* Recommendation Result Card */}
              <div className="rounded-2xl bg-white border border-[#EAE4DC] p-3.5 space-y-2.5">
                <div className="flex items-center justify-between gap-2">
                  <span className="text-[13.5px] font-extrabold text-[#1C1917]">
                    {ts.destRecTitle}
                  </span>
                  <span
                    className="shrink-0 px-2 py-0.5 rounded-full text-[10.5px] font-bold"
                    style={{
                      backgroundColor: activeDest.jrFree ? '#ECFDF5' : '#F5F2EC',
                      color: activeDest.jrFree ? '#047857' : '#78716C'
                    }}
                  >
                    {useJrInSheet
                      ? activeDest.jrFree
                        ? ts.destBadgeJrFree
                        : ts.destBadgeJrPaid
                      : activeDest.jrFree
                        ? ts.destBadgeNormalJr
                        : ts.destBadgeNormalHokutetsu}
                  </span>
                </div>

                <p className="text-[12px] text-[#57534E] leading-[1.55]">
                  {useJrInSheet ? activeDest.jrRec : activeDest.normalRec}
                </p>

                <button
                  type="button"
                  onClick={() => {
                    setShowDestSheet(false);
                    const origin = userLocation
                      ? `${userLocation.lat},${userLocation.lng}`
                      : 'Kanazawa Station, Ishikawa, Japan';
                    openGoogleMapsTransit(origin, activeDest.mapDestination);
                  }}
                  className="w-full py-2.5 rounded-[11px] bg-[#FCF8F2] border border-[#EAE4DC] text-[12.5px] font-bold text-[#1C1917] inline-flex items-center justify-center gap-1.5 active:scale-[0.99] transition cursor-pointer"
                >
                  <Navigation className="w-3.5 h-3.5 shrink-0" />
                  <span>{ts.openGoogleNextBusBtn}</span>
                </button>
              </div>
            </div>
          </div>,
          document.body
        )}
    </div>
  );
}

/**
 * Full-screen interactive Coverage Map Lightbox (hoisted above MobileBottomNav)
 * Supports pinch-to-zoom, pan, double-tap 2.2x reset, long-press save menu & direct download.
 */
export function CoverageMapLightbox({ onClose }: { onClose: () => void }) {
  const { locale } = useI18n();
  const ts = useMemo(() => getTransitStrings(locale), [locale]);

  const [scale, setScale] = useState(1);
  const [offset, setOffset] = useState({ x: 0, y: 0 });
  const [showSaveSheet, setShowSaveSheet] = useState(false);

  const pointersRef = useRef<Map<number, { x: number; y: number }>>(new Map());
  const pinchStartRef = useRef<{ dist: number; scale: number } | null>(null);
  const dragStartRef = useRef<{ x: number; y: number; ox: number; oy: number } | null>(null);
  const lastTapRef = useRef(0);
  const longPressTimerRef = useRef<number | null>(null);

  useEffect(() => {
    const onKey = (e: KeyboardEvent) => {
      if (e.key === 'Escape') {
        if (showSaveSheet) setShowSaveSheet(false);
        else onClose();
      }
    };
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, [onClose, showSaveSheet]);

  const clearLongPress = () => {
    if (longPressTimerRef.current) {
      window.clearTimeout(longPressTimerRef.current);
      longPressTimerRef.current = null;
    }
  };

  const handlePointerDown = (e: React.PointerEvent<HTMLDivElement>) => {
    e.currentTarget.setPointerCapture(e.pointerId);
    pointersRef.current.set(e.pointerId, { x: e.clientX, y: e.clientY });

    if (pointersRef.current.size === 1) {
      dragStartRef.current = { x: e.clientX, y: e.clientY, ox: offset.x, oy: offset.y };
      clearLongPress();
      longPressTimerRef.current = window.setTimeout(() => {
        setShowSaveSheet(true);
      }, 520);
    } else if (pointersRef.current.size === 2) {
      clearLongPress();
      const pts = [...pointersRef.current.values()];
      const dist = Math.hypot(pts[0].x - pts[1].x, pts[0].y - pts[1].y);
      pinchStartRef.current = { dist: Math.max(1, dist), scale };
    }
  };

  const handlePointerMove = (e: React.PointerEvent<HTMLDivElement>) => {
    if (!pointersRef.current.has(e.pointerId)) return;
    pointersRef.current.set(e.pointerId, { x: e.clientX, y: e.clientY });

    if (pointersRef.current.size === 2 && pinchStartRef.current) {
      const pts = [...pointersRef.current.values()];
      const dist = Math.hypot(pts[0].x - pts[1].x, pts[0].y - pts[1].y);
      const nextScale = Math.max(1, Math.min(4, pinchStartRef.current.scale * (dist / pinchStartRef.current.dist)));
      setScale(nextScale);
      if (nextScale <= 1.02) setOffset({ x: 0, y: 0 });
    } else if (pointersRef.current.size === 1 && dragStartRef.current) {
      const dx = e.clientX - dragStartRef.current.x;
      const dy = e.clientY - dragStartRef.current.y;
      if (Math.hypot(dx, dy) > 8) clearLongPress();
      if (scale > 1.02) {
        const limit = 260 * scale;
        setOffset({
          x: Math.max(-limit, Math.min(limit, dragStartRef.current.ox + dx)),
          y: Math.max(-limit, Math.min(limit, dragStartRef.current.oy + dy))
        });
      }
    }
  };

  const handlePointerUp = (e: React.PointerEvent<HTMLDivElement>) => {
    clearLongPress();
    pointersRef.current.delete(e.pointerId);
    if (pointersRef.current.size < 2) pinchStartRef.current = null;
    if (pointersRef.current.size === 0) {
      if (dragStartRef.current) {
        const moved = Math.hypot(e.clientX - dragStartRef.current.x, e.clientY - dragStartRef.current.y);
        if (moved < 10) {
          const now = Date.now();
          if (now - lastTapRef.current < 280) {
            if (scale > 1.05) {
              setScale(1);
              setOffset({ x: 0, y: 0 });
            } else {
              setScale(2.2);
            }
            lastTapRef.current = 0;
          } else {
            lastTapRef.current = now;
          }
        }
      }
      dragStartRef.current = null;
    }
  };

  const triggerDownload = () => {
    const a = document.createElement('a');
    a.href = './images/hokuriku-pass-coverage-map.jpg';
    a.download = 'Hasutabi_Hokuriku_Pass_Map.jpg';
    document.body.appendChild(a);
    a.click();
    document.body.removeChild(a);
    setShowSaveSheet(false);
  };

  return (
    <div
      role="dialog"
      aria-label={ts.lightboxAlt}
      className="animate-lightbox-in fixed inset-0 z-[75] bg-black flex flex-col select-none"
    >
      {/* Top Floating Bar */}
      <div
        className="absolute inset-x-0 top-0 z-10 flex items-center justify-between px-4 py-3"
        style={{ paddingTop: 'calc(12px + env(safe-area-inset-top, 0px))' }}
      >
        <button
          type="button"
          onClick={onClose}
          aria-label={ts.lightboxCloseLabel}
          className="w-9 h-9 rounded-full bg-white/15 text-white flex items-center justify-center active:scale-95 transition cursor-pointer"
        >
          <X className="w-5 h-5" />
        </button>

        <span className="text-xs font-bold text-white/90 truncate px-2">
          {ts.lightboxTitle}
        </span>

        <button
          type="button"
          onClick={() => setShowSaveSheet(true)}
          aria-label={ts.lightboxMoreLabel}
          className="w-9 h-9 rounded-full bg-white/15 text-white flex items-center justify-center active:scale-95 transition cursor-pointer"
        >
          <MoreHorizontal className="w-5 h-5" />
        </button>
      </div>

      {/* Pinch-Zoomable Image Stage */}
      <div
        onPointerDown={handlePointerDown}
        onPointerMove={handlePointerMove}
        onPointerUp={handlePointerUp}
        onPointerCancel={handlePointerUp}
        className="flex-1 flex items-center justify-center overflow-hidden touch-none px-2"
      >
        <img
          src="./images/hokuriku-pass-coverage-map.jpg"
          alt={ts.lightboxAlt}
          draggable={false}
          className="max-w-full max-h-full object-contain will-change-transform transition-transform duration-75"
          style={{
            transform: `translate3d(${offset.x}px, ${offset.y}px, 0) scale(${scale})`
          }}
        />
      </div>

      {/* Bottom Hint */}
      <div
        className="absolute inset-x-0 bottom-0 z-10 flex justify-center pointer-events-none"
        style={{ paddingBottom: 'calc(18px + env(safe-area-inset-bottom, 0px))' }}
      >
        <span className="px-3 py-1 rounded-full bg-white/12 text-[11px] text-white/75">
          {ts.lightboxHint}
        </span>
      </div>

      {/* Save Sheet */}
      {showSaveSheet && (
        <div
          onClick={() => setShowSaveSheet(false)}
          className="fixed inset-0 z-20 bg-black/50 flex items-end justify-center"
        >
          <div
            onClick={(e) => e.stopPropagation()}
            className="animate-sheet-up w-full max-w-lg bg-[#18181B] rounded-t-[24px] p-4 space-y-2.5"
            style={{ paddingBottom: 'calc(20px + env(safe-area-inset-bottom, 0px))' }}
          >
            <button
              type="button"
              onClick={triggerDownload}
              className="w-full py-3 rounded-2xl bg-rose-600 text-white text-sm font-bold inline-flex items-center justify-center gap-2 active:scale-[0.99] transition cursor-pointer"
            >
              <Download className="w-4 h-4" />
              <span>{ts.lightboxSaveBtn}</span>
            </button>
            <button
              type="button"
              onClick={() => setShowSaveSheet(false)}
              className="w-full py-2.5 rounded-2xl bg-white/10 text-white/85 text-sm font-semibold cursor-pointer"
            >
              {ts.cancelLabel}
            </button>
          </div>
        </div>
      )}
    </div>
  );
}
