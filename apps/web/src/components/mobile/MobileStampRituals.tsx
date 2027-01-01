import { useEffect, useRef } from 'react';
import { useI18n } from '../../i18n/LocaleContext';
import { getRitualStrings } from '../../i18n/ritualStrings';
import {
  KANAZAWA_LANDMARK_STAMPS,
  getStampQuote,
  type KanazawaLandmarkStamp
} from '../../utils/kanazawaRituals';

/**
 * Celebratory sakura & category-colored petal burst overlay (Canvas 60/120fps)
 */
export function CheckinPetalBurstOverlay({
  triggerKey,
  accentColor = '#E11D48'
}: {
  triggerKey: number;
  accentColor?: string;
}) {
  const canvasRef = useRef<HTMLCanvasElement | null>(null);

  useEffect(() => {
    if (triggerKey <= 0) return;
    const canvas = canvasRef.current;
    if (!canvas) return;
    const dpr = Math.min(window.devicePixelRatio || 1, 2);
    const w = canvas.clientWidth || 320;
    const h = canvas.clientHeight || 420;
    canvas.width = w * dpr;
    canvas.height = h * dpr;
    const ctx = canvas.getContext('2d');
    if (!ctx) return;
    ctx.scale(dpr, dpr);

    const palette = [accentColor, '#F43F5E', '#FCD34D', '#FFFFFF'];
    const particles = Array.from({ length: 24 }, (_, i) => {
      const angle = Math.random() * Math.PI * 2;
      const speed = 2.6 + Math.random() * 5.2;
      const originX = i < 12 ? 0.28 : 0.78;
      const originY = i < 12 ? 0.76 : 0.28;
      return {
        x: originX * w,
        y: originY * h,
        vx: Math.cos(angle) * speed,
        vy: Math.sin(angle) * speed - 3.0,
        rot: Math.random() * Math.PI * 2,
        vrot: (Math.random() - 0.5) * 0.28,
        size: 7 + Math.random() * 7,
        color: palette[i % palette.length],
        life: 1
      };
    });

    let rafId = 0;
    const startTime = performance.now();
    const tick = (now: number) => {
      if (now - startTime > 980) {
        ctx.clearRect(0, 0, w, h);
        return;
      }
      ctx.clearRect(0, 0, w, h);
      let alive = false;
      for (const p of particles) {
        p.vx *= 0.97;
        p.vy += 0.22;
        p.x += p.vx;
        p.y += p.vy;
        p.rot += p.vrot;
        p.life = Math.max(0, p.life - 0.024);
        if (p.life <= 0.02) continue;
        alive = true;
        ctx.save();
        ctx.translate(p.x, p.y);
        ctx.rotate(p.rot);
        ctx.globalAlpha = p.life;
        ctx.fillStyle = p.color;
        ctx.beginPath();
        ctx.ellipse(0, 0, p.size * 0.7, p.size * 0.4, 0, 0, Math.PI * 2);
        ctx.fill();
        ctx.restore();
      }
      if (alive) {
        rafId = requestAnimationFrame(tick);
      } else {
        ctx.clearRect(0, 0, w, h);
      }
    };
    rafId = requestAnimationFrame(tick);
    return () => cancelAnimationFrame(rafId);
  }, [triggerKey, accentColor]);

  if (triggerKey <= 0) return null;

  return (
    <canvas
      ref={canvasRef}
      aria-hidden="true"
      className="pointer-events-none absolute inset-0 z-30 w-full h-full"
    />
  );
}

/**
 * Celebratory Kanazawa Landmark Stamp Unlock Modal
 */
export function LandmarkStampUnlockDialog({
  stamp,
  unlockedDate,
  isPreview = false,
  onDismiss
}: {
  stamp: KanazawaLandmarkStamp;
  unlockedDate: string;
  isPreview?: boolean;
  onDismiss: () => void;
}) {
  const { locale } = useI18n();
  const rs = getRitualStrings(locale);
  const localizedTitle = rs.stampTitles[stamp.id] ?? stamp.title;

  useEffect(() => {
    const onKey = (e: KeyboardEvent) => {
      if (e.key === 'Escape') onDismiss();
    };
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, [onDismiss]);

  return (
    <div
      role="dialog"
      aria-label={stamp.title}
      onClick={onDismiss}
      className="fixed inset-0 z-[82] bg-slate-900/50 flex items-center justify-center px-6"
    >
      <div
        onClick={(e) => e.stopPropagation()}
        className="animate-panel-enter relative w-full max-w-[340px] rounded-[26px] bg-white shadow-2xl overflow-hidden px-5 py-6 flex flex-col items-center text-center"
      >
        <CheckinPetalBurstOverlay triggerKey={1} accentColor={stamp.accentColor} />

        <span className="px-2.5 py-1 rounded-full bg-[#FDF7E7] border border-[#C6922D]/35 text-[10px] font-extrabold text-[#9A6D18] tracking-wider">
          {isPreview ? 'LANDMARK STAMP · PREVIEW' : 'LANDMARK STAMP UNLOCKED'}
        </span>

        <div
          className="animate-stamp-slam mt-4 w-[114px] h-[114px] rounded-full flex flex-col items-center justify-center"
          style={{
            backgroundColor: stamp.softBgColor,
            border: `3.5px solid ${stamp.accentColor}`,
            transform: 'rotate(-8deg)'
          }}
        >
          <span className="text-[30px] leading-none">{stamp.emoji}</span>
          <span
            className="mt-1 text-[13px] font-black tracking-wider leading-none"
            style={{ color: stamp.accentColor }}
          >
            {stamp.kanji}
          </span>
          <span
            className="mt-1 text-[9px] font-bold opacity-85"
            style={{ color: stamp.accentColor }}
          >
            {unlockedDate}
          </span>
        </div>

        <h3 className="mt-4 text-[18px] font-extrabold text-slate-900">
          {rs.stampUnlockedHeading(localizedTitle)}
        </h3>

        <p className="mt-2 text-[12.5px] text-slate-600 leading-relaxed">
          {getStampQuote(stamp, locale)}
        </p>

        <button
          type="button"
          onClick={onDismiss}
          className="mt-5 w-full h-11 rounded-full bg-rose-600 text-white text-[13.5px] font-bold shadow-sm active:scale-[0.98] transition cursor-pointer"
        >
          {rs.stampSaveBtn}
        </button>
      </div>
    </div>
  );
}

/**
 * 5-Stamp Kanazawa Passport Wall Card for Mobile Profile
 */
export function KanazawaStampWallCard({
  unlockedStamps,
  isAdmin,
  onClickStamp
}: {
  unlockedStamps: Record<string, string>;
  isAdmin: boolean;
  onClickStamp: (stamp: KanazawaLandmarkStamp, date: string | null, isPreview: boolean) => void;
}) {
  const { locale } = useI18n();
  const rs = getRitualStrings(locale);
  const unlockedCount = KANAZAWA_LANDMARK_STAMPS.filter((s) => Boolean(unlockedStamps[s.id])).length;

  return (
    <div className="bg-white rounded-[22px] p-4 border border-slate-200/70 shadow-xs space-y-3">
      <div className="flex items-start justify-between gap-2">
        <div>
          <h2 className="text-[15px] font-extrabold text-slate-900">{rs.stampWallTitle}</h2>
          <p className="text-[11px] text-slate-400 mt-0.5">
            {isAdmin ? rs.stampWallSubAdmin : rs.stampWallSubUser}
          </p>
        </div>
        <span className="shrink-0 px-2.5 py-0.5 rounded-full bg-rose-50 text-[11px] font-extrabold text-rose-600">
          {unlockedCount} / {KANAZAWA_LANDMARK_STAMPS.length}
        </span>
      </div>

      <div className="grid grid-cols-3 gap-2">
        {KANAZAWA_LANDMARK_STAMPS.map((stamp) => {
          const date = unlockedStamps[stamp.id] ?? null;
          const unlocked = Boolean(date);
          const clickable = unlocked || isAdmin;
          const localizedName = rs.stampNames[stamp.id] ?? stamp.nameZh;
          return (
            <button
              key={stamp.id}
              type="button"
              disabled={!clickable}
              onClick={() => onClickStamp(stamp, date, !unlocked)}
              className={`rounded-2xl bg-[#F6F5F2] border border-slate-900/5 px-1.5 py-2.5 flex flex-col items-center gap-1.5 transition ${
                clickable ? 'active:scale-95 cursor-pointer' : 'cursor-default'
              }`}
            >
              <div
                className="w-[58px] h-[58px] rounded-full flex flex-col items-center justify-center transition-transform"
                style={
                  unlocked
                    ? {
                        backgroundColor: stamp.softBgColor,
                        border: `2.2px solid ${stamp.accentColor}`,
                        transform: 'rotate(-7deg)'
                      }
                    : {
                        border: '1.8px dashed #CBD5E1'
                      }
                }
              >
                <span className={`text-[18px] leading-none ${unlocked ? '' : 'opacity-40'}`}>
                  {stamp.emoji}
                </span>
                <span
                  className={`mt-0.5 text-[9px] font-black leading-none ${
                    unlocked ? '' : 'text-slate-500 opacity-45'
                  }`}
                  style={unlocked ? { color: stamp.accentColor } : undefined}
                >
                  {stamp.kanji}
                </span>
              </div>

              <div
                className={`text-[10.5px] font-bold truncate max-w-full ${
                  unlocked ? 'text-slate-900' : 'text-slate-500'
                }`}
              >
                {localizedName}
              </div>
              <div
                className="text-[9px] font-medium leading-none"
                style={{ color: unlocked ? stamp.accentColor : '#94A3B8' }}
              >
                {date ?? rs.stampLockedLabel}
              </div>
            </button>
          );
        })}
      </div>
    </div>
  );
}
