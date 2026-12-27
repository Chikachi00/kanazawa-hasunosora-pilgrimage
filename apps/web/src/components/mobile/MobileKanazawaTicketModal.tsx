import { useEffect, useMemo, useRef, useState } from 'react';
import { X, Scissors, Compass } from 'lucide-react';
import type { Spot } from '../../types';
import { useI18n } from '../../i18n/LocaleContext';
import { getSpotTitle, type Locale } from '../../i18n/translations';
import {
  formatTodayStampDate,
  vibrateWebProgressiveTick,
  vibrateWebTearSnap
} from '../../utils/kanazawaRituals';

const NINE_MEMBER_AVATARS = [
  './avatars/kozue.png',
  './avatars/ginko.png',
  './avatars/sayaka.png',
  './avatars/tsuzuri.png',
  './avatars/kaho.png', // Center-highlighted
  './avatars/kosuzu.png',
  './avatars/rurino.png',
  './avatars/megumi.png',
  './avatars/hime.png'
];

interface TicketCopy {
  stamp: string;
  title: string;
  subtitle: string;
  sliderLabel: string;
  stubHint: string;
  nearestPrefix: string;
  closedSummary: (n: number) => string;
  progressLabel: (done: number, total: number) => string;
  primaryBtn: string;
  secondaryBtn: string;
}

function ticketCopyFor(locale: Locale): TicketCopy {
  switch (locale) {
    case 'ja':
      return {
        stamp: 'ARRIVED · 金沢',
        title: '金沢へようこそ！',
        subtitle: '「花咲く街・金沢へようこそ。聖地巡礼の旅が始まります。」',
        sliderLabel: '右へスライドして改札を通る →',
        stubHint: '切り取り線に沿ってスライド',
        nearestPrefix: '最寄りの聖地',
        closedSummary: (n) =>
          n > 0 ? `本日、金沢で定休の聖地は ${n} 件` : '本日、金沢の主要聖地は営業中',
        progressLabel: (done, total) => `金沢制覇 ${done} / ${total}`,
        primaryBtn: '一番近い聖地を見る',
        secondaryBtn: 'このまま自由に探索する'
      };
    case 'en':
      return {
        stamp: 'ARRIVED · KANAZAWA',
        title: 'Welcome to Kanazawa!',
        subtitle: '"Welcome to the blooming city of Kanazawa. Your pilgrimage begins now."',
        sliderLabel: 'Slide right to tear ticket →',
        stubHint: 'TEAR ALONG PERFORATION',
        nearestPrefix: 'Nearest spot',
        closedSummary: (n) =>
          n > 0 ? `${n} Kanazawa spots closed today` : 'No Kanazawa spots closed today',
        progressLabel: (done, total) => `Kanazawa progress ${done} / ${total}`,
        primaryBtn: 'Go to Nearest Spot',
        secondaryBtn: 'Start Exploring Freely'
      };
    case 'ko':
      return {
        stamp: 'ARRIVED · 가나자와',
        title: '가나자와에 오신 것을 환영합니다!',
        subtitle: '「꽃 피는 거리 가나자와에서 성지순례 여행을 시작해 보세요.」',
        sliderLabel: '오른쪽으로 밀어 티켓 뜯기 →',
        stubHint: '점선을 따라 슬라이드',
        nearestPrefix: '가장 가까운 성지',
        closedSummary: (n) =>
          n > 0 ? `오늘 가나자와 휴무 성지 ${n}곳` : '오늘 가나자와 휴무 성지 없음',
        progressLabel: (done, total) => `가나자와 진행도 ${done} / ${total}`,
        primaryBtn: '가장 가까운 성지 보기',
        secondaryBtn: '자유롭게 둘러보기'
      };
    default:
      return {
        stamp: 'ARRIVED · 金沢',
        title: '欢迎来到金泽！',
        subtitle: '「欢迎来到花咲く街・金泽，巡礼之旅正式开始。」',
        sliderLabel: '向右滑动撕开金泽车票 →',
        stubHint: '沿虚线拉开检票',
        nearestPrefix: '距最近圣地',
        closedSummary: (n) =>
          n > 0 ? `今日金泽有 ${n} 处圣地定休` : '今日金泽主要圣地均正常开放',
        progressLabel: (done, total) =>
          done === 0
            ? `金泽圣地进度 0 / ${total} · 准备点亮第一站！`
            : `金泽圣地进度 ${done} / ${total}（${Math.round((done * 100) / Math.max(1, total))}%）`,
        primaryBtn: '去最近的圣地看看',
        secondaryBtn: '收下欢迎，开始自由探索'
      };
  }
}

interface MobileKanazawaTicketModalProps {
  nearestSpot: Spot | null;
  nearestDistanceLabel: string | null;
  todayClosedKanazawaCount: number;
  kanazawaCheckedCount: number;
  kanazawaTotalCount: number;
  isTestPreview?: boolean;
  onGoNearestSpot: (spot: Spot) => void;
  onDismiss: () => void;
}

export function MobileKanazawaTicketModal({
  nearestSpot,
  nearestDistanceLabel,
  todayClosedKanazawaCount,
  kanazawaCheckedCount,
  kanazawaTotalCount,
  isTestPreview = false,
  onGoNearestSpot,
  onDismiss
}: MobileKanazawaTicketModalProps) {
  const { locale } = useI18n();
  const copy = useMemo(() => ticketCopyFor(locale), [locale]);
  const todayDateStr = useMemo(() => formatTodayStampDate(), []);

  const [progress, setProgress] = useState(0);
  const [isDragging, setIsDragging] = useState(false);
  const [isDetaching, setIsDetaching] = useState(false);
  const [showRevealedPanel, setShowRevealedPanel] = useState(false);

  const railRef = useRef<HTMLDivElement | null>(null);
  const canvasRef = useRef<HTMLCanvasElement | null>(null);
  const dragStartRef = useRef<{ x: number; startProgress: number; railWidth: number } | null>(null);
  const lastHapticTickRef = useRef(0);
  const tornRef = useRef(false);

  // Gold-leaf & sakura petal burst canvas animation
  const launchBurst = () => {
    const canvas = canvasRef.current;
    if (!canvas) return;
    const dpr = Math.min(window.devicePixelRatio || 1, 2);
    const w = canvas.clientWidth || window.innerWidth;
    const h = canvas.clientHeight || window.innerHeight;
    canvas.width = w * dpr;
    canvas.height = h * dpr;
    const ctx = canvas.getContext('2d');
    if (!ctx) return;
    ctx.scale(dpr, dpr);

    const colors = ['#F43F5E', '#FB7185', '#F59E0B', '#FCD34D', '#F9A8D4'];
    const particles = Array.from({ length: 34 }, (_, idx) => {
      const angle = Math.random() * Math.PI * 2;
      const speed = 3.5 + Math.random() * 7.5;
      return {
        x: (0.12 + (idx % 6) * 0.15 + (Math.random() - 0.5) * 0.06) * w,
        y: 0.54 * h,
        vx: Math.cos(angle) * speed,
        vy: Math.sin(angle) * speed - 4.5,
        rot: Math.random() * Math.PI * 2,
        vrot: (Math.random() - 0.5) * 0.24,
        size: 8 + Math.random() * 8,
        isGold: idx % 2 === 0,
        color: colors[idx % colors.length],
        life: 1
      };
    });

    const startTime = performance.now();
    const tick = (now: number) => {
      if (now - startTime > 1900) {
        ctx.clearRect(0, 0, w, h);
        return;
      }
      ctx.clearRect(0, 0, w, h);
      let alive = false;
      for (const p of particles) {
        p.vx *= 0.985;
        p.vy += 0.24;
        p.x += p.vx;
        p.y += p.vy;
        p.rot += p.vrot;
        p.life = Math.max(0, p.life - 0.016);
        if (p.life <= 0.02) continue;
        alive = true;
        ctx.save();
        ctx.translate(p.x, p.y);
        ctx.rotate(p.rot);
        ctx.globalAlpha = p.life;
        ctx.fillStyle = p.color;
        if (p.isGold) {
          ctx.fillRect(-p.size * 0.5, -p.size * 0.35, p.size, p.size * 0.7);
        } else {
          ctx.beginPath();
          ctx.ellipse(0, 0, p.size * 0.65, p.size * 0.38, 0, 0, Math.PI * 2);
          ctx.fill();
        }
        ctx.restore();
      }
      if (alive) {
        requestAnimationFrame(tick);
      } else {
        ctx.clearRect(0, 0, w, h);
      }
    };
    requestAnimationFrame(tick);
  };

  const triggerCompleteTear = () => {
    if (tornRef.current) return;
    tornRef.current = true;
    setIsDragging(false);
    setProgress(1);
    setIsDetaching(true);
    vibrateWebTearSnap();
    launchBurst();
    window.setTimeout(() => {
      setShowRevealedPanel(true);
    }, 340);
  };

  useEffect(() => {
    const onKey = (e: KeyboardEvent) => {
      if (e.key === 'Escape') onDismiss();
    };
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, [onDismiss]);

  const handlePointerDown = (e: React.PointerEvent<HTMLDivElement>) => {
    if (tornRef.current) return;
    const rail = railRef.current;
    if (!rail) return;
    const knobPx = 42;
    const padPx = 8;
    const railWidth = Math.max(1, rail.clientWidth - knobPx - padPx);
    dragStartRef.current = { x: e.clientX, startProgress: progress, railWidth };
    setIsDragging(true);
    e.currentTarget.setPointerCapture(e.pointerId);
  };

  const handlePointerMove = (e: React.PointerEvent<HTMLDivElement>) => {
    if (!dragStartRef.current || tornRef.current) return;
    const { x, startProgress, railWidth } = dragStartRef.current;
    const next = Math.max(0, Math.min(1, startProgress + (e.clientX - x) / railWidth));
    setProgress(next);

    // Nonlinear progressive haptic tick in BOTH directions
    const tickIdx = Math.floor(Math.pow(next, 1.65) * 20);
    if (tickIdx !== lastHapticTickRef.current) {
      lastHapticTickRef.current = tickIdx;
      if (next > 0.03) {
        vibrateWebProgressiveTick(next);
      }
    }
    if (next >= 0.96) {
      dragStartRef.current = null;
      triggerCompleteTear();
    }
  };

  const handlePointerUp = () => {
    if (!dragStartRef.current || tornRef.current) return;
    dragStartRef.current = null;
    setIsDragging(false);
    if (progress >= 0.72) {
      triggerCompleteTear();
    } else {
      lastHapticTickRef.current = 0;
      setProgress(0);
    }
  };

  const pctWidth =
    kanazawaTotalCount > 0
      ? Math.max(3, Math.min(100, Math.round((kanazawaCheckedCount / kanazawaTotalCount) * 100)))
      : 3;

  const stubTranslateY = isDetaching ? 124 : progress * 14;
  const stubTranslateX = isDetaching ? 36 : 0;
  const stubRotate = isDetaching ? -15.2 : -progress * 5.2;
  const stubOpacity = isDetaching ? 0 : 1;

  return (
    <div
      role="dialog"
      aria-label={copy.title}
      onClick={onDismiss}
      className="fixed inset-0 z-[80] bg-slate-900/50 flex items-center justify-center px-5"
    >
      {/* Full-Screen Particle Canvas Overlay */}
      <canvas
        ref={canvasRef}
        aria-hidden="true"
        className="pointer-events-none fixed inset-0 z-20 w-full h-full"
      />

      <div
        onClick={(e) => e.stopPropagation()}
        className="animate-panel-enter relative z-10 w-full max-w-[360px] flex flex-col items-center"
      >
        {/* ===== TOP TICKET HALF ===== */}
        <div
          className={`w-full bg-white shadow-2xl overflow-hidden transition-[border-radius] duration-300 ${
            showRevealedPanel ? 'rounded-[26px]' : 'rounded-t-[26px]'
          }`}
        >
          {/* Hokuriku Shinkansen Rose-to-Gold Top Accent Stripe */}
          <div
            className="h-[5px] w-full"
            style={{
              background: 'linear-gradient(90deg, #E11D48 0%, #F43F5E 50%, #D9A032 100%)'
            }}
          />

          {/* Hero Area */}
          <div
            className="relative px-[18px] py-3.5 flex flex-col items-center"
            style={{
              background: 'linear-gradient(180deg, #FFF6F7 0%, #FFFAF6 55%, #FFFFFF 100%)'
            }}
          >
            {/* Top Bar */}
            <div className="w-full flex items-center justify-between gap-2">
              <div className="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full bg-[#FDF7E7] border border-[#C6922D]/35">
                <span className="w-1.5 h-1.5 rounded-full bg-[#D9A032]" />
                <span className="text-[10px] font-extrabold text-[#9A6D18] tracking-wide">
                  {isTestPreview ? `${copy.stamp} · TEST` : copy.stamp}
                </span>
              </div>

              <div className="flex items-center gap-1">
                <span className="text-[10.5px] font-bold text-slate-400">{todayDateStr}</span>
                <button
                  type="button"
                  onClick={onDismiss}
                  aria-label="关闭"
                  className="w-7 h-7 rounded-full text-slate-400 active:bg-slate-100 flex items-center justify-center cursor-pointer"
                >
                  <X className="w-4 h-4" />
                </button>
              </div>
            </div>

            {/* Route Line */}
            <div className="mt-1.5 flex items-center gap-2">
              <span className="text-[9.5px] font-extrabold tracking-widest text-slate-400">
                HASUTABI PASS
              </span>
              <span className="w-7 h-px bg-slate-300" />
              <span className="text-[10.5px] font-extrabold tracking-widest text-rose-600">
                KANAZAWA
              </span>
            </div>

            {/* 9-Member Chibi Ribbon (lifts gently while tearing) */}
            <div
              className="mt-2.5 flex items-center justify-center will-change-transform"
              style={{
                transition: isDragging ? 'none' : 'transform 260ms cubic-bezier(0.22,1,0.36,1)',
                transform: showRevealedPanel
                  ? 'translate3d(0, 0, 0) scale(1)'
                  : `translate3d(0, ${-progress * 6}px, 0) scale(${1 + progress * 0.045})`
              }}
            >
              {NINE_MEMBER_AVATARS.map((src, idx) => {
                const isCenter = idx === 4;
                return (
                  <div
                    key={src}
                    className={`rounded-full bg-white overflow-hidden shrink-0 ${
                      isCenter
                        ? 'w-11 h-11 border-[2.5px] border-white shadow-md z-10'
                        : 'w-[35px] h-[35px] border-2 border-white shadow-xs'
                    }`}
                    style={{
                      marginLeft: idx === 0 ? 0 : -8,
                      zIndex: isCenter ? 10 : 5 - Math.abs(idx - 4)
                    }}
                  >
                    <img
                      src={src}
                      alt=""
                      draggable={false}
                      className="w-full h-full object-cover"
                    />
                  </div>
                );
              })}
            </div>

            <h2 className="mt-3 text-[21px] font-extrabold text-slate-900 text-center leading-tight">
              {copy.title}
            </h2>
            <p className="mt-1.5 text-[12.5px] font-medium text-slate-500 text-center leading-relaxed">
              {copy.subtitle}
            </p>

            {/* Slamming "済 · KANAZAWA" Arrival Stamp */}
            {showRevealedPanel && (
              <div
                aria-hidden="true"
                className="animate-stamp-slam absolute top-9 right-2.5 w-[62px] h-[62px] rounded-full bg-rose-50/75 border-[2.5px] border-rose-600/80 flex flex-col items-center justify-center pointer-events-none"
                style={{ transform: 'rotate(-14deg)' }}
              >
                <span className="text-[16px] font-black text-rose-600/90 leading-none">済</span>
                <span className="text-[7.5px] font-extrabold text-rose-600/80 tracking-wider mt-0.5">
                  KANAZAWA
                </span>
              </div>
            )}
          </div>

          {/* ===== UNFOLDED ARRIVAL INFO PANEL (after tearing) ===== */}
          {showRevealedPanel && (
            <div className="animate-panel-enter px-[18px] pb-[18px] pt-1 space-y-3">
              <div className="rounded-[18px] bg-[#F6F5F2] border border-slate-900/6 px-3.5 py-3 space-y-2.5">
                {nearestSpot && (
                  <div className="flex items-center gap-2.5">
                    <span className="w-[26px] h-[26px] rounded-lg bg-white border border-slate-900/6 flex items-center justify-center text-[13px] shrink-0">
                      📍
                    </span>
                    <span className="text-[12px] font-semibold text-slate-900 truncate flex-1">
                      {copy.nearestPrefix}「{getSpotTitle(nearestSpot, locale)}」
                    </span>
                    {nearestDistanceLabel && (
                      <span className="shrink-0 px-2 py-0.5 rounded-full bg-rose-50 text-[10.5px] font-extrabold text-rose-600">
                        {nearestDistanceLabel}
                      </span>
                    )}
                  </div>
                )}

                <div className="flex items-center gap-2.5">
                  <span className="w-[26px] h-[26px] rounded-lg bg-white border border-slate-900/6 flex items-center justify-center text-[13px] shrink-0">
                    📅
                  </span>
                  <span className="text-[12px] font-medium text-slate-700">
                    {copy.closedSummary(todayClosedKanazawaCount)}
                  </span>
                </div>

                <div className="flex items-center gap-2.5">
                  <span className="w-[26px] h-[26px] rounded-lg bg-white border border-slate-900/6 flex items-center justify-center text-[13px] shrink-0">
                    ✨
                  </span>
                  <div className="flex-1 min-w-0">
                    <div className="text-[12px] font-semibold text-slate-900">
                      {copy.progressLabel(kanazawaCheckedCount, kanazawaTotalCount)}
                    </div>
                    <div className="mt-1.5 h-[5px] w-full rounded-full bg-slate-200 overflow-hidden">
                      <div
                        className="h-full rounded-full"
                        style={{
                          width: `${pctWidth}%`,
                          background: 'linear-gradient(90deg, #F43F5E 0%, #E11D48 100%)'
                        }}
                      />
                    </div>
                  </div>
                </div>
              </div>

              <div className="space-y-2">
                {nearestSpot && (
                  <button
                    type="button"
                    onClick={() => onGoNearestSpot(nearestSpot)}
                    className="w-full h-11 rounded-full bg-rose-600 text-white text-[13.5px] font-bold inline-flex items-center justify-center gap-1.5 shadow-sm active:scale-[0.98] transition cursor-pointer"
                  >
                    <Compass className="w-4 h-4" />
                    <span>{copy.primaryBtn}</span>
                  </button>
                )}

                <button
                  type="button"
                  onClick={onDismiss}
                  className="w-full h-10 rounded-full bg-white border border-slate-200 text-slate-600 text-[12.5px] font-semibold active:bg-slate-50 transition cursor-pointer"
                >
                  {copy.secondaryBtn}
                </button>
              </div>
            </div>
          )}
        </div>

        {/* ===== TEAR-OFF BOTTOM STUB (1:1 Finger Tracking!) ===== */}
        {!showRevealedPanel && (
          <div
            className="w-full will-change-transform"
            style={{
              transformOrigin: '100% 0%',
              transition: isDragging
                ? 'none'
                : 'transform 340ms cubic-bezier(0.22,1,0.36,1), opacity 320ms ease-out',
              transform: `translate3d(${stubTranslateX}px, ${stubTranslateY}px, 0) rotate(${stubRotate}deg)`,
              opacity: stubOpacity
            }}
          >
            {/* Perforated Tear Track with Side Semi-Circle Notches */}
            <div className="relative h-[22px] w-full bg-white flex items-center px-4 overflow-hidden">
              <div className="w-full h-[2px] border-t-2 border-dashed border-slate-300 relative">
                {progress > 0.01 && (
                  <div
                    className="absolute -top-[2.5px] left-0 h-[3.5px] rounded-full"
                    style={{
                      width: `${progress * 100}%`,
                      background: 'linear-gradient(90deg, #E11D48 0%, #F59E0B 100%)'
                    }}
                  />
                )}
              </div>
              <span className="absolute -left-[9px] top-1/2 -translate-y-1/2 w-[18px] h-[18px] rounded-full bg-slate-900/50" />
              <span className="absolute -right-[9px] top-1/2 -translate-y-1/2 w-[18px] h-[18px] rounded-full bg-slate-900/50" />
            </div>

            {/* Tear-off Stub Card */}
            <div className="w-full bg-[#FAF8F5] rounded-b-[26px] shadow-xl px-[18px] pt-2 pb-4">
              {/* 1:1 Finger-tracking Slide-to-Tear Rail */}
              <div
                ref={railRef}
                onPointerDown={handlePointerDown}
                onPointerMove={handlePointerMove}
                onPointerUp={handlePointerUp}
                onPointerCancel={handlePointerUp}
                className="relative w-full h-[50px] rounded-full bg-[#F6F5F2] border-[1.5px] border-slate-200 overflow-hidden select-none touch-none cursor-grab active:cursor-grabbing flex items-center"
              >
                {/* Progress Tint Fill */}
                <div
                  className="absolute inset-y-0 left-0 pointer-events-none"
                  style={{
                    width: `${Math.min(100, (progress + 0.1) * 100)}%`,
                    background:
                      'linear-gradient(90deg, rgba(225,29,72,0.12) 0%, rgba(245,158,11,0.15) 100%)'
                  }}
                />

                {/* Center Prompt Label */}
                <span
                  className="w-full text-center pl-8 text-[12.5px] font-bold text-slate-600 pointer-events-none"
                  style={{ opacity: Math.max(0, 1 - progress * 1.5) }}
                >
                  {copy.sliderLabel}
                </span>

                {/* Draggable Scissors Pull-Tab Knob */}
                <div
                  className="absolute left-1 w-[42px] h-[42px] rounded-full flex items-center justify-center text-white shadow-md pointer-events-none will-change-transform"
                  style={{
                    background: 'linear-gradient(135deg, #F43F5E 0%, #E11D48 100%)',
                    transition: isDragging ? 'none' : 'transform 260ms cubic-bezier(0.22,1,0.36,1)',
                    transform: `translate3d(${
                      progress *
                      Math.max(0, (railRef.current?.clientWidth ?? 280) - 50)
                    }px, 0, 0) rotate(${progress * 28}deg)`
                  }}
                >
                  <Scissors className="w-[18px] h-[18px]" />
                </div>
              </div>

              <div className="mt-2.5 px-1 flex items-center justify-between text-[9.5px] font-bold text-slate-400">
                <span className="tracking-wider">NO. 103-105 · HOKURIKU</span>
                <span>{copy.stubHint}</span>
              </div>
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
