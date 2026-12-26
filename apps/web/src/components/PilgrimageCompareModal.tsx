import { useEffect, useRef, useState } from 'react';
import { X, ImagePlus, Camera, Download, Loader2 } from 'lucide-react';
import type { Spot } from '../types';
import { useI18n } from '../i18n/LocaleContext';
import { getFeatureStrings } from '../i18n/featureStrings';
import { getSpotTitle } from '../i18n/translations';

type WatermarkStyle = 'minimal' | 'film' | 'washi' | 'fullbleed' | 'none';

interface CropTransform {
  scale: number;
  offsetXNorm: number;
  offsetYNorm: number;
}

const WATERMARK_OPTIONS: { id: WatermarkStyle; label: string }[] = [
  { id: 'minimal', label: '极简白框' },
  { id: 'film', label: '35mm 胶片' },
  { id: 'washi', label: '和纸印章' },
  { id: 'fullbleed', label: '满幅浮层' },
  { id: 'none', label: '无水印' }
];

const DEFAULT_TRANSFORM: CropTransform = { scale: 1, offsetXNorm: 0, offsetYNorm: 0 };

function isTransformModified(t: CropTransform): boolean {
  return t.scale > 1.01 || Math.abs(t.offsetXNorm) > 0.004 || Math.abs(t.offsetYNorm) > 0.004;
}

function clampTransform(
  img: HTMLImageElement | null,
  slotRatio: number,
  scale: number,
  offsetXNorm: number,
  offsetYNorm: number
): CropTransform {
  const clampedScale = Math.min(4, Math.max(1, scale));
  const safeSlotRatio = Math.max(0.2, slotRatio);
  const imgRatio =
    img && img.naturalHeight > 0 ? img.naturalWidth / img.naturalHeight : safeSlotRatio;
  const fillWRatio = (imgRatio > safeSlotRatio ? imgRatio / safeSlotRatio : 1) * clampedScale;
  const fillHRatio = (imgRatio < safeSlotRatio ? safeSlotRatio / imgRatio : 1) * clampedScale;
  const maxX = Math.max(0, fillWRatio - 1) / 2;
  const maxY = Math.max(0, fillHRatio - 1) / 2;
  return {
    scale: clampedScale,
    offsetXNorm: Math.min(maxX, Math.max(-maxX, offsetXNorm)),
    offsetYNorm: Math.min(maxY, Math.max(-maxY, offsetYNorm))
  };
}

function spotCategoryLabel(sourceTag: string): string {
  switch (sourceTag) {
    case 'activity':
    case 'activity_record':
      return '活动记录';
    case 'prep':
    case 'junbi_hasu':
      return '准备莲';
    case 'card':
      return '卡面';
    case 'art':
    case 'comic_illustration':
      return '插画漫画';
    case 'video':
    case 'pv_mv':
      return 'PV / MV';
    case 'wxm':
    case 'with_meets':
      return 'With×Meets';
    case 'seiyuu':
      return '声优探店';
    case 'collab':
    case 'collab_venue':
      return '联动场地';
    case 'other':
      return '其他圣地';
    default:
      return '莲之空圣地';
  }
}

function formatCoords(lat: number, lng: number): string {
  const latDir = lat >= 0 ? 'N' : 'S';
  const lngDir = lng >= 0 ? 'E' : 'W';
  return `${Math.abs(lat).toFixed(4)}°${latDir} · ${Math.abs(lng).toFixed(4)}°${lngDir}`;
}

function loadHtmlImage(src: string, crossOrigin = false): Promise<HTMLImageElement> {
  return new Promise((resolve, reject) => {
    const img = new Image();
    if (crossOrigin) img.crossOrigin = 'anonymous';
    img.onload = () => resolve(img);
    img.onerror = () => reject(new Error('图片加载失败'));
    img.src = src;
  });
}

function drawCoverTransformed(
  ctx: CanvasRenderingContext2D,
  img: HTMLImageElement,
  x: number,
  y: number,
  w: number,
  h: number,
  transform: CropTransform
) {
  const clamped = clampTransform(img, w / Math.max(1, h), transform.scale, transform.offsetXNorm, transform.offsetYNorm);
  const baseScale = Math.max(w / Math.max(1, img.naturalWidth), h / Math.max(1, img.naturalHeight));
  const totalScale = baseScale * clamped.scale;
  const drawW = img.naturalWidth * totalScale;
  const drawH = img.naturalHeight * totalScale;
  const dx = x + (w - drawW) / 2 + clamped.offsetXNorm * w;
  const dy = y + (h - drawH) / 2 + clamped.offsetYNorm * h;

  ctx.save();
  ctx.beginPath();
  ctx.rect(x, y, w, h);
  ctx.clip();
  ctx.drawImage(img, dx, dy, drawW, drawH);
  ctx.restore();
}

function drawRoundRectPath(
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

function renderComparisonCanvas(
  spot: Spot,
  refImg: HTMLImageElement,
  userImg: HTMLImageElement,
  layoutMode: 0 | 1 | 2,
  overlayAlpha: number,
  refTransform: CropTransform,
  userTransform: CropTransform,
  wmStyle: WatermarkStyle
): HTMLCanvasElement {
  const isFullBleed = wmStyle === 'fullbleed';
  const isFilm = wmStyle === 'film';
  const isNone = wmStyle === 'none';

  const pad = isFullBleed ? 0 : isNone ? 24 : 36;
  const topExtra = isFilm ? 46 : 0;
  const footerH =
    wmStyle === 'minimal' ? 114 : wmStyle === 'film' ? 132 : wmStyle === 'washi' ? 136 : 0;
  const gap = isFullBleed ? 4 : isFilm ? 14 : 18;

  const outW = layoutMode === 1 ? 1600 : layoutMode === 2 ? 1440 : 1280;
  const baseContentH = layoutMode === 1 ? 810 : layoutMode === 2 ? 960 : 1520;
  const outH = Math.round(baseContentH + topExtra + footerH);

  const canvas = document.createElement('canvas');
  canvas.width = outW;
  canvas.height = outH;
  const ctx = canvas.getContext('2d')!;

  ctx.fillStyle =
    wmStyle === 'film'
      ? '#141519'
      : wmStyle === 'washi'
        ? '#FAF7F2'
        : wmStyle === 'fullbleed'
          ? '#0F172A'
          : '#FFFFFF';
  ctx.fillRect(0, 0, outW, outH);

  // 35mm film top sprocket holes
  if (isFilm) {
    ctx.fillStyle = '#2B2E38';
    const count = layoutMode === 1 ? 14 : 11;
    const holeW = 42;
    const holeH = 24;
    const step = (outW - pad * 2 - holeW) / Math.max(1, count - 1);
    for (let i = 0; i < count; i++) {
      drawRoundRectPath(ctx, pad + i * step, 22, holeW, holeH, 6);
      ctx.fill();
    }
  }

  const contentTop = pad + topExtra;
  const contentBottom = outH - pad - footerH;

  if (layoutMode === 0) {
    const panelW = outW - pad * 2;
    const panelH = (contentBottom - contentTop - gap) / 2;
    drawCoverTransformed(ctx, refImg, pad, contentTop, panelW, panelH, refTransform);
    drawCoverTransformed(ctx, userImg, pad, contentTop + panelH + gap, panelW, panelH, userTransform);
  } else if (layoutMode === 1) {
    const panelW = (outW - pad * 2 - gap) / 2;
    const panelH = contentBottom - contentTop;
    drawCoverTransformed(ctx, refImg, pad, contentTop, panelW, panelH, refTransform);
    drawCoverTransformed(ctx, userImg, pad + panelW + gap, contentTop, panelW, panelH, userTransform);
  } else {
    const panelW = outW - pad * 2;
    const panelH = contentBottom - contentTop;
    drawCoverTransformed(ctx, userImg, pad, contentTop, panelW, panelH, userTransform);
    ctx.save();
    ctx.globalAlpha = Math.min(1, Math.max(0, overlayAlpha));
    drawCoverTransformed(ctx, refImg, pad, contentTop, panelW, panelH, refTransform);
    ctx.restore();
  }

  const now = new Date();
  const yyyy = now.getFullYear();
  const mm = String(now.getMonth() + 1).padStart(2, '0');
  const dd = String(now.getDate()).padStart(2, '0');
  const dateStr = `${yyyy}.${mm}.${dd}`;
  const filmDateStr = `'${String(yyyy).slice(-2)} ${mm} ${dd}`;
  const title = (spot.nameZh || spot.nameJa).slice(0, 24);
  const jaSub =
    spot.nameJa && spot.nameJa !== title ? spot.nameJa.slice(0, 28) : 'Kanazawa Pilgrimage';
  const coordsStr = formatCoords(spot.lat, spot.lng);
  const sans = '-apple-system, BlinkMacSystemFont, "PingFang SC", "Hiragino Sans", sans-serif';
  const mono = '"SF Mono", "JetBrains Mono", Consolas, monospace';

  if (wmStyle === 'minimal') {
    const footerTop = outH - footerH;
    ctx.textAlign = 'left';
    ctx.fillStyle = '#0F172A';
    ctx.font = `800 34px ${sans}`;
    ctx.fillText(title, pad, footerTop + 46);
    ctx.fillStyle = '#64748B';
    ctx.font = `500 22px ${sans}`;
    ctx.fillText(jaSub, pad, footerTop + 82);

    ctx.textAlign = 'right';
    ctx.fillStyle = '#E11D48';
    ctx.font = `800 24px ${sans}`;
    ctx.fillText('HASUTABI · 圣地巡礼对比', outW - pad, footerTop + 46);
    ctx.fillStyle = '#94A3B8';
    ctx.font = `500 21px ${sans}`;
    ctx.fillText(dateStr, outW - pad, footerTop + 82);
  } else if (wmStyle === 'film') {
    const footerTop = outH - footerH;
    ctx.textAlign = 'left';
    ctx.fillStyle = '#F8FAFC';
    ctx.font = `700 30px ${mono}`;
    ctx.fillText(title, pad, footerTop + 46);
    ctx.fillStyle = '#F59E0B';
    ctx.font = `500 21px ${mono}`;
    ctx.fillText(coordsStr, pad, footerTop + 84);

    ctx.textAlign = 'right';
    ctx.fillStyle = '#94A3B8';
    ctx.font = `500 20px ${mono}`;
    ctx.fillText('HASUTABI 400 · KANAZAWA', outW - pad, footerTop + 44);
    ctx.fillStyle = '#FB923C';
    ctx.font = `700 27px ${mono}`;
    ctx.fillText(filmDateStr, outW - pad, footerTop + 84);
  } else if (wmStyle === 'washi') {
    const footerTop = outH - footerH;
    ctx.save();
    ctx.strokeStyle = '#D6CAB8';
    ctx.lineWidth = 3;
    ctx.setLineDash([14, 10]);
    ctx.beginPath();
    ctx.moveTo(pad, footerTop + 6);
    ctx.lineTo(outW - pad, footerTop + 6);
    ctx.stroke();
    ctx.restore();

    const catText = spotCategoryLabel(spot.sourceTag);
    ctx.font = `700 20px ${sans}`;
    const catW = ctx.measureText(catText).width + 26;
    ctx.fillStyle = '#FFEDD5';
    drawRoundRectPath(ctx, pad, footerTop + 20, catW, 30, 8);
    ctx.fill();
    ctx.textAlign = 'left';
    ctx.fillStyle = '#9A3412';
    ctx.fillText(catText, pad + 13, footerTop + 42);

    ctx.fillStyle = '#292524';
    ctx.font = `800 32px ${sans}`;
    ctx.fillText(title, pad, footerTop + 88);
    ctx.fillStyle = '#78716C';
    ctx.font = `500 21px ${sans}`;
    ctx.fillText(`${jaSub} · Kanazawa`, pad, footerTop + 118);

    const stampSize = 86;
    const stampLeft = outW - pad - stampSize;
    const stampTop = footerTop + 24;

    ctx.textAlign = 'right';
    ctx.fillStyle = '#78716C';
    ctx.font = `500 20px ${sans}`;
    ctx.fillText(dateStr, stampLeft - 22, footerTop + 60);
    ctx.font = `700 20px ${sans}`;
    ctx.fillText('HASUTABI', stampLeft - 22, footerTop + 92);

    ctx.save();
    ctx.translate(stampLeft + stampSize / 2, stampTop + stampSize / 2);
    ctx.rotate((-4 * Math.PI) / 180);
    ctx.fillStyle = 'rgba(220, 38, 38, 0.06)';
    ctx.strokeStyle = '#DC2626';
    ctx.lineWidth = 4.5;
    drawRoundRectPath(ctx, -stampSize / 2, -stampSize / 2, stampSize, stampSize, 12);
    ctx.fill();
    ctx.stroke();
    ctx.fillStyle = '#DC2626';
    ctx.textAlign = 'center';
    ctx.font = `900 26px ${sans}`;
    ctx.fillText('金沢', 0, -6);
    ctx.fillText('巡礼', 0, 26);
    ctx.restore();
  } else if (wmStyle === 'fullbleed') {
    const scrimH = 190;
    const grad = ctx.createLinearGradient(0, outH - scrimH, 0, outH);
    grad.addColorStop(0, 'rgba(15, 23, 42, 0)');
    grad.addColorStop(0.45, 'rgba(15, 23, 42, 0.42)');
    grad.addColorStop(1, 'rgba(15, 23, 42, 0.86)');
    ctx.fillStyle = grad;
    ctx.fillRect(0, outH - scrimH, outW, scrimH);

    const mPad = 40;
    ctx.textAlign = 'left';
    ctx.fillStyle = '#FFFFFF';
    ctx.font = `800 38px ${sans}`;
    ctx.fillText(title, mPad, outH - 72);
    ctx.fillStyle = 'rgba(255,255,255,0.82)';
    ctx.font = `500 23px ${sans}`;
    ctx.fillText(`${jaSub} · ${dateStr}`, mPad, outH - 34);

    ctx.textAlign = 'right';
    ctx.fillStyle = '#FDA4AF';
    ctx.font = `800 25px ${sans}`;
    ctx.fillText('HASUTABI', outW - mPad, outH - 72);
    ctx.fillStyle = 'rgba(255,255,255,0.74)';
    ctx.font = `500 21px ${mono}`;
    ctx.fillText(coordsStr, outW - mPad, outH - 34);
  }

  return canvas;
}

interface InteractiveSlotProps {
  src: string | null;
  imgObj: HTMLImageElement | null;
  slotW: number;
  slotH: number;
  loading?: boolean;
  placeholder: string;
  resetLabel?: string;
  transform: CropTransform;
  onChange: (next: CropTransform) => void;
  onEmptyClick?: () => void;
  style?: React.CSSProperties;
  className?: string;
}

function InteractivePhotoSlot({
  src,
  imgObj,
  slotW,
  slotH,
  loading,
  placeholder,
  resetLabel = '重置',
  transform,
  onChange,
  onEmptyClick,
  style,
  className
}: InteractiveSlotProps) {
  const slotRef = useRef<HTMLDivElement | null>(null);
  const pointers = useRef<Map<number, { x: number; y: number }>>(new Map());
  const gestureStart = useRef<{
    scale: number;
    ox: number;
    oy: number;
    dist: number;
    midX: number;
    midY: number;
    moved: boolean;
    downTime: number;
  } | null>(null);
  const lastTapRef = useRef(0);

  const getSlotSize = () => {
    const rect = slotRef.current?.getBoundingClientRect();
    return { w: Math.max(1, rect?.width ?? 300), h: Math.max(1, rect?.height ?? 180) };
  };

  const handlePointerDown = (e: React.PointerEvent<HTMLDivElement>) => {
    if ((e.target as HTMLElement).dataset.resetBtn === '1') return;
    e.currentTarget.setPointerCapture(e.pointerId);
    pointers.current.set(e.pointerId, { x: e.clientX, y: e.clientY });
    const pts = Array.from(pointers.current.values());
    if (pts.length === 1) {
      gestureStart.current = {
        scale: transform.scale,
        ox: transform.offsetXNorm,
        oy: transform.offsetYNorm,
        dist: 0,
        midX: pts[0].x,
        midY: pts[0].y,
        moved: false,
        downTime: Date.now()
      };
    } else if (pts.length === 2) {
      const dist = Math.hypot(pts[1].x - pts[0].x, pts[1].y - pts[0].y);
      gestureStart.current = {
        scale: transform.scale,
        ox: transform.offsetXNorm,
        oy: transform.offsetYNorm,
        dist: Math.max(1, dist),
        midX: (pts[0].x + pts[1].x) / 2,
        midY: (pts[0].y + pts[1].y) / 2,
        moved: true,
        downTime: Date.now()
      };
    }
  };

  const handlePointerMove = (e: React.PointerEvent<HTMLDivElement>) => {
    if (!pointers.current.has(e.pointerId) || !gestureStart.current || !src) return;
    pointers.current.set(e.pointerId, { x: e.clientX, y: e.clientY });
    const pts = Array.from(pointers.current.values());
    const { w, h } = getSlotSize();
    const g = gestureStart.current;

    if (pts.length === 1) {
      const dx = pts[0].x - g.midX;
      const dy = pts[0].y - g.midY;
      if (Math.hypot(dx, dy) > 4) g.moved = true;
      if (!g.moved) return;
      onChange(clampTransform(imgObj, w / h, g.scale, g.ox + dx / w, g.oy + dy / h));
    } else if (pts.length >= 2) {
      const dist = Math.hypot(pts[1].x - pts[0].x, pts[1].y - pts[0].y);
      const midX = (pts[0].x + pts[1].x) / 2;
      const midY = (pts[0].y + pts[1].y) / 2;
      const nextScale = g.scale * (dist / Math.max(1, g.dist));
      const dx = midX - g.midX;
      const dy = midY - g.midY;
      g.moved = true;
      onChange(clampTransform(imgObj, w / h, nextScale, g.ox + dx / w, g.oy + dy / h));
    }
  };

  const handlePointerUp = (e: React.PointerEvent<HTMLDivElement>) => {
    const g = gestureStart.current;
    pointers.current.delete(e.pointerId);
    if (pointers.current.size === 0 && g) {
      const elapsed = Date.now() - g.downTime;
      if (!g.moved && elapsed < 280) {
        if (!src) {
          onEmptyClick?.();
        } else {
          const now = Date.now();
          if (now - lastTapRef.current < 300) {
            onChange(DEFAULT_TRANSFORM);
            lastTapRef.current = 0;
          } else {
            lastTapRef.current = now;
          }
        }
      }
      gestureStart.current = null;
    } else if (pointers.current.size === 1) {
      const pt = Array.from(pointers.current.values())[0];
      gestureStart.current = {
        scale: transform.scale,
        ox: transform.offsetXNorm,
        oy: transform.offsetYNorm,
        dist: 0,
        midX: pt.x,
        midY: pt.y,
        moved: true,
        downTime: Date.now()
      };
    }
  };

  const handleWheel = (e: React.WheelEvent<HTMLDivElement>) => {
    if (!src) return;
    e.preventDefault();
    const { w, h } = getSlotSize();
    const nextScale = transform.scale - e.deltaY * 0.002;
    onChange(clampTransform(imgObj, w / h, nextScale, transform.offsetXNorm, transform.offsetYNorm));
  };

  return (
    <div
      ref={slotRef}
      onPointerDown={handlePointerDown}
      onPointerMove={handlePointerMove}
      onPointerUp={handlePointerUp}
      onPointerCancel={handlePointerUp}
      onWheel={handleWheel}
      style={{ ...style, touchAction: 'none' }}
      className={`overflow-hidden select-none flex items-center justify-center ${className ?? ''}`}
    >
      {loading ? (
        <Loader2 className="w-5 h-5 animate-spin text-rose-600" />
      ) : src ? (
        (() => {
          const safeW = Math.max(1, slotW);
          const safeH = Math.max(1, slotH);
          const natW = imgObj?.naturalWidth || safeW;
          const natH = imgObj?.naturalHeight || safeH;
          const baseScale = Math.max(safeW / Math.max(1, natW), safeH / Math.max(1, natH));
          const drawW = natW * baseScale;
          const drawH = natH * baseScale;
          return (
            <img
              src={src}
              alt={placeholder}
              draggable={false}
              referrerPolicy="no-referrer"
              className="pointer-events-none shrink-0"
              style={{
                width: drawW,
                height: drawH,
                maxWidth: 'none',
                maxHeight: 'none',
                transform: `translate3d(${transform.offsetXNorm * safeW}px, ${transform.offsetYNorm * safeH}px, 0) scale(${transform.scale})`,
                transformOrigin: 'center center'
              }}
            />
          );
        })()
      ) : (
        <span className="text-xs font-medium text-slate-400 px-3 text-center">{placeholder}</span>
      )}

      {src && isTransformModified(transform) && (
        <button
          type="button"
          data-reset-btn="1"
          onClick={(e) => {
            e.stopPropagation();
            onChange(DEFAULT_TRANSFORM);
          }}
          className="absolute top-1.5 right-1.5 z-10 px-2 py-0.5 rounded-full bg-slate-900/70 text-white text-[10px] font-bold cursor-pointer"
        >
          {resetLabel}
        </button>
      )}
    </div>
  );
}

interface PilgrimageCompareModalProps {
  spot: Spot;
  referenceUrls: string[];
  onClose: () => void;
}

export function PilgrimageCompareModal({
  spot,
  referenceUrls,
  onClose
}: PilgrimageCompareModalProps) {
  const { locale } = useI18n();
  const fs = getFeatureStrings(locale);
  const localizedSpotTitle = getSpotTitle(spot, locale);
  const wmLabels: Record<WatermarkStyle, string> = {
    minimal: fs.wmMinimal,
    film: fs.wmFilm,
    washi: fs.wmWashi,
    fullbleed: fs.wmFullBleed,
    none: fs.wmNone
  };
  const [selectedRefIdx, setSelectedRefIdx] = useState(0);
  const [layoutMode, setLayoutMode] = useState<0 | 1 | 2>(0);
  const [wmStyle, setWmStyle] = useState<WatermarkStyle>('minimal');
  const [overlayAlpha, setOverlayAlpha] = useState(0.45);

  const [refImgObj, setRefImgObj] = useState<HTMLImageElement | null>(null);
  const [loadingRef, setLoadingRef] = useState(false);
  const [userPreviewUrl, setUserPreviewUrl] = useState<string | null>(null);
  const [userImgObj, setUserImgObj] = useState<HTMLImageElement | null>(null);
  const [exporting, setExporting] = useState(false);
  const [toastMsg, setToastMsg] = useState<string | null>(null);

  const [refTransform, setRefTransform] = useState<CropTransform>(DEFAULT_TRANSFORM);
  const [userTransform, setUserTransform] = useState<CropTransform>(DEFAULT_TRANSFORM);

  const stageRef = useRef<HTMLDivElement | null>(null);
  const [stageWidth, setStageWidth] = useState(320);

  const galleryInputRef = useRef<HTMLInputElement | null>(null);
  const cameraInputRef = useRef<HTMLInputElement | null>(null);

  const activeRefUrl = referenceUrls[selectedRefIdx] ?? '';

  useEffect(() => {
    const el = stageRef.current;
    if (!el) return;
    const ro = new ResizeObserver((entries) => {
      const w = entries[0]?.contentRect.width;
      if (w && w > 40) setStageWidth(w);
    });
    ro.observe(el);
    return () => ro.disconnect();
  }, []);

  useEffect(() => {
    if (!activeRefUrl) {
      setRefImgObj(null);
      return;
    }
    let cancelled = false;
    setLoadingRef(true);
    loadHtmlImage(activeRefUrl, true)
      .catch(() => loadHtmlImage(activeRefUrl, false))
      .then((img) => {
        if (!cancelled) {
          setRefImgObj(img);
          setRefTransform(DEFAULT_TRANSFORM);
        }
      })
      .catch(() => {
        if (!cancelled) setRefImgObj(null);
      })
      .finally(() => {
        if (!cancelled) setLoadingRef(false);
      });
    return () => {
      cancelled = true;
    };
  }, [activeRefUrl]);

  useEffect(() => {
    return () => {
      if (userPreviewUrl) URL.revokeObjectURL(userPreviewUrl);
    };
  }, [userPreviewUrl]);

  const handleUserFile = async (file: File | undefined) => {
    if (!file) return;
    const objUrl = URL.createObjectURL(file);
    try {
      const img = await loadHtmlImage(objUrl, false);
      setUserPreviewUrl((prev) => {
        if (prev) URL.revokeObjectURL(prev);
        return objUrl;
      });
      setUserImgObj(img);
      setUserTransform(DEFAULT_TRANSFORM);
    } catch {
      URL.revokeObjectURL(objUrl);
      setToastMsg(fs.compareLoadFail);
    }
  };

  const handleExport = async () => {
    if (!refImgObj || !userImgObj || exporting) return;
    setExporting(true);
    setToastMsg(null);
    try {
      const canvas = renderComparisonCanvas(
        spot,
        refImgObj,
        userImgObj,
        layoutMode,
        overlayAlpha,
        refTransform,
        userTransform,
        wmStyle
      );
      const blob = await new Promise<Blob | null>((res) => canvas.toBlob(res, 'image/png', 0.96));
      if (!blob) throw new Error('浏览器禁止导出跨域图片，建议在 App 端导出');
      const url = URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = `Hasutabi_Compare_${Date.now()}.png`;
      document.body.appendChild(a);
      a.click();
      a.remove();
      setTimeout(() => URL.revokeObjectURL(url), 1500);
      setToastMsg(fs.compareSavedToast);
    } catch (err) {
      setToastMsg(err instanceof Error ? err.message : '导出失败，请重试');
    } finally {
      setExporting(false);
    }
  };

  const gap = wmStyle === 'fullbleed' ? 2 : 6;
  const topBottomSlotH = stageWidth * (9 / 16);
  const sideSlotW = (stageWidth - gap) / 2;
  const sideSlotH = sideSlotW * (3 / 4);
  const overlaySlotH = stageWidth * (3 / 4);

  const stageH =
    layoutMode === 0 ? topBottomSlotH * 2 + gap : layoutMode === 1 ? sideSlotH : overlaySlotH;

  const refRect =
    layoutMode === 0
      ? { x: 0, y: 0, w: stageWidth, h: topBottomSlotH }
      : layoutMode === 1
        ? { x: 0, y: 0, w: sideSlotW, h: sideSlotH }
        : { x: 0, y: 0, w: stageWidth, h: overlaySlotH };

  const userRect =
    layoutMode === 0
      ? { x: 0, y: topBottomSlotH + gap, w: stageWidth, h: topBottomSlotH }
      : layoutMode === 1
        ? { x: sideSlotW + gap, y: 0, w: sideSlotW, h: sideSlotH }
        : { x: 0, y: 0, w: stageWidth, h: overlaySlotH };

  const morphTransition =
    'transform 0.42s cubic-bezier(0.22, 1.12, 0.36, 1), width 0.42s cubic-bezier(0.22, 1.12, 0.36, 1), height 0.42s cubic-bezier(0.22, 1.12, 0.36, 1), opacity 0.32s ease, border-radius 0.28s ease';

  const slotRadius = wmStyle === 'fullbleed' ? 0 : wmStyle === 'film' ? 4 : 10;
  const backdropMouseDownRef = useRef(false);
  const now = new Date();
  const dateStr = `${now.getFullYear()}.${String(now.getMonth() + 1).padStart(2, '0')}.${String(now.getDate()).padStart(2, '0')}`;
  const filmDateStr = `'${String(now.getFullYear()).slice(-2)} ${String(now.getMonth() + 1).padStart(2, '0')} ${String(now.getDate()).padStart(2, '0')}`;
  const coordsStr = formatCoords(spot.lat, spot.lng);

  return (
    <div
      role="dialog"
      aria-label="圣地实景对比拼图"
      className="fixed inset-0 z-50 flex items-end sm:items-center justify-center bg-slate-900/45 sm:backdrop-blur-[2px] sm:p-4"
      onMouseDown={(e) => {
        backdropMouseDownRef.current = e.target === e.currentTarget;
      }}
      onClick={(e) => {
        if (backdropMouseDownRef.current && e.target === e.currentTarget) {
          onClose();
        }
        backdropMouseDownRef.current = false;
      }}
    >
      <div
        className="w-full sm:max-w-[440px] max-h-[92vh] bg-[#F6F5F2] rounded-t-[26px] sm:rounded-[26px] shadow-2xl flex flex-col overflow-hidden"
        style={{ paddingBottom: 'env(safe-area-inset-bottom, 0px)' }}
        onClick={(e) => e.stopPropagation()}
      >
        {/* Drag Handle (mobile) */}
        <div className="flex justify-center pt-2.5 pb-1 sm:hidden shrink-0">
          <div className="w-10 h-1 rounded-full bg-slate-300" />
        </div>

        <div className="overflow-y-auto px-4 pt-2 sm:pt-4 pb-5 space-y-3">
          {/* Header + GPU Spring 3-Way Switcher */}
          <div className="flex items-center justify-between gap-2">
            <div className="min-w-0 flex-1">
              <div className="text-[17px] font-extrabold text-slate-900 truncate">
                {fs.compareTitle}
              </div>
              <div className="text-[11px] text-slate-500 truncate">
                {localizedSpotTitle} · {fs.compareHint}
              </div>
            </div>

            <div className="relative w-[138px] h-8 rounded-full bg-[#EAECEF] p-[3px] grid grid-cols-3 shrink-0">
              <div
                className="absolute top-[3px] left-[3px] h-[26px] rounded-full bg-white shadow-xs"
                style={{
                  width: 'calc((100% - 6px) / 3)',
                  transform: `translateX(${layoutMode * 100}%)`,
                  transition: 'transform 0.38s cubic-bezier(0.22, 1.18, 0.36, 1)'
                }}
              />
              {[fs.compareModeVertical, fs.compareModeHorizontal, fs.compareModeOverlay].map((lbl, idx) => (
                <button
                  key={lbl}
                  type="button"
                  onClick={() => setLayoutMode(idx as 0 | 1 | 2)}
                  className={`relative z-1 text-[11.5px] cursor-pointer transition-colors ${
                    layoutMode === idx ? 'font-bold text-slate-900' : 'font-medium text-slate-500'
                  }`}
                >
                  {lbl}
                </button>
              ))}
            </div>

            <button
              type="button"
              onClick={onClose}
              aria-label="关闭"
              className="w-8 h-8 rounded-full bg-white/80 hover:bg-white flex items-center justify-center text-slate-500 cursor-pointer shrink-0"
            >
              <X className="w-4 h-4" />
            </button>
          </div>

          {/* Reference Photo Strip if multiple */}
          {referenceUrls.length > 1 && (
            <div className="flex items-center gap-1.5 overflow-x-auto no-scrollbar">
              {referenceUrls.map((url, idx) => (
                <button
                  key={url}
                  type="button"
                  onClick={() => setSelectedRefIdx(idx)}
                  className={`w-16 h-10 rounded-lg overflow-hidden shrink-0 border-2 cursor-pointer transition ${
                    idx === selectedRefIdx ? 'border-rose-600' : 'border-slate-200'
                  }`}
                >
                  <img
                    src={url}
                    alt=""
                    referrerPolicy="no-referrer"
                    className="w-full h-full object-cover"
                  />
                </button>
              ))}
            </div>
          )}

          {/* Live Morphing Preview Canvas Card */}
          <div
            className="relative rounded-[18px] overflow-hidden border transition-colors duration-250"
            style={{
              backgroundColor:
                wmStyle === 'film'
                  ? '#141519'
                  : wmStyle === 'washi'
                    ? '#FAF7F2'
                    : wmStyle === 'fullbleed'
                      ? '#0F172A'
                      : '#FFFFFF',
              borderColor:
                wmStyle === 'film'
                  ? '#272932'
                  : wmStyle === 'washi'
                    ? '#E7DFD3'
                    : wmStyle === 'fullbleed'
                      ? '#1E293B'
                      : '#EAECEF'
            }}
          >
            <div
              style={{ padding: wmStyle === 'fullbleed' ? 0 : 10 }}
            >
              {/* 35mm Film Sprockets */}
              {wmStyle === 'film' && (
                <div className="flex justify-between px-1 pb-2">
                  {Array.from({ length: 9 }).map((_, i) => (
                    <div key={i} className="w-3.5 h-2 rounded-[2px] bg-[#2B2E38]" />
                  ))}
                </div>
              )}

              {/* Shared-Bounds Morph Stage */}
              <div
                ref={stageRef}
                className="relative w-full"
                style={{
                  height: stageH,
                  transition: 'height 0.42s cubic-bezier(0.22, 1.12, 0.36, 1)'
                }}
              >
                {/* User Real Photo Slot */}
                <InteractivePhotoSlot
                  src={userPreviewUrl}
                  imgObj={userImgObj}
                  slotW={userRect.w}
                  slotH={userRect.h}
                  placeholder={layoutMode === 2 ? fs.compareTapToOverlay : fs.compareTapToImport}
                  resetLabel={fs.compareReset}
                  transform={userTransform}
                  onChange={setUserTransform}
                  onEmptyClick={() => galleryInputRef.current?.click()}
                  className={`absolute top-0 left-0 z-1 ${
                    wmStyle === 'film' ? 'bg-[#1F222B]' : 'bg-slate-50'
                  } ${!userPreviewUrl && wmStyle !== 'fullbleed' ? 'border border-slate-200' : ''}`}
                  style={{
                    width: userRect.w,
                    height: userRect.h,
                    transform: `translate3d(${userRect.x}px, ${userRect.y}px, 0)`,
                    borderRadius: slotRadius,
                    willChange: 'transform, opacity',
                    transition: morphTransition
                  }}
                />

                {/* Reference Anime Photo Slot */}
                <InteractivePhotoSlot
                  src={activeRefUrl || null}
                  imgObj={refImgObj}
                  slotW={refRect.w}
                  slotH={refRect.h}
                  loading={loadingRef}
                  placeholder="Ref"
                  resetLabel={fs.compareReset}
                  transform={refTransform}
                  onChange={setRefTransform}
                  className={`absolute top-0 left-0 z-2 ${
                    layoutMode === 2
                      ? 'bg-transparent'
                      : wmStyle === 'film'
                        ? 'bg-[#1F222B]'
                        : 'bg-slate-100'
                  }`}
                  style={{
                    width: refRect.w,
                    height: refRect.h,
                    transform: `translate3d(${refRect.x}px, ${refRect.y}px, 0)`,
                    opacity: layoutMode === 2 ? overlayAlpha : 1,
                    borderRadius: slotRadius,
                    willChange: 'transform, opacity',
                    transition: morphTransition
                  }}
                />
              </div>

              {/* Watermark Footer */}
              {wmStyle === 'minimal' && (
                <div className="flex items-center justify-between gap-2 pt-2 px-1">
                  <div className="min-w-0">
                    <div className="text-xs font-extrabold text-slate-900 truncate">
                      {spot.nameZh || spot.nameJa}
                    </div>
                    <div className="text-[9.5px] text-slate-500 truncate">
                      {spot.nameJa || 'Kanazawa Pilgrimage'}
                    </div>
                  </div>
                  <div className="text-right shrink-0">
                    <div className="text-[10px] font-bold text-rose-600">
                      HASUTABI · 圣地巡礼对比
                    </div>
                    <div className="text-[9.5px] text-slate-400">{dateStr}</div>
                  </div>
                </div>
              )}

              {wmStyle === 'film' && (
                <div className="flex items-end justify-between gap-2 pt-2.5 px-1 font-mono">
                  <div className="min-w-0">
                    <div className="text-[11.5px] font-bold text-slate-50 truncate">
                      {spot.nameZh || spot.nameJa}
                    </div>
                    <div className="text-[9px] text-amber-500">{coordsStr}</div>
                  </div>
                  <div className="text-right shrink-0">
                    <div className="text-[8.5px] text-slate-400">HASUTABI 400 · KANAZAWA</div>
                    <div className="text-[10.5px] font-bold text-orange-400">{filmDateStr}</div>
                  </div>
                </div>
              )}

              {wmStyle === 'washi' && (
                <div className="mt-2 pt-2 px-1 border-t border-dashed border-[#D6CAB8] flex items-center justify-between gap-2">
                  <div className="min-w-0">
                    <span className="inline-block px-1.5 py-0.5 rounded bg-orange-100 text-orange-800 text-[9px] font-bold mb-0.5">
                      {spotCategoryLabel(spot.sourceTag)}
                    </span>
                    <div className="text-xs font-extrabold text-stone-800 truncate">
                      {spot.nameZh || spot.nameJa}
                    </div>
                    <div className="text-[9px] text-stone-500 truncate">
                      {spot.nameJa || 'Kanazawa'} · Kanazawa
                    </div>
                  </div>
                  <div className="flex items-center gap-2 shrink-0">
                    <div className="text-right text-[9px] text-stone-500 leading-tight">
                      <div>{dateStr}</div>
                      <div className="font-bold">HASUTABI</div>
                    </div>
                    <div className="w-8 h-8 rounded-[5px] border-[1.5px] border-red-600 bg-red-600/5 text-red-600 text-[9.5px] font-black leading-[1.08] flex items-center justify-center text-center -rotate-4">
                      金沢
                      <br />
                      巡礼
                    </div>
                  </div>
                </div>
              )}
            </div>

            {/* Full-Bleed Overlay Watermark */}
            {wmStyle === 'fullbleed' && (
              <div
                className="absolute inset-x-0 bottom-0 z-10 px-3 pt-7 pb-2.5 flex items-end justify-between gap-2 pointer-events-none"
                style={{
                  background:
                    'linear-gradient(to top, rgba(15,23,42,0.86) 0%, rgba(15,23,42,0.4) 55%, transparent 100%)'
                }}
              >
                <div className="min-w-0">
                  <div className="text-[13px] font-extrabold text-white truncate">
                    {spot.nameZh || spot.nameJa}
                  </div>
                  <div className="text-[9.5px] text-white/80 truncate">
                    {spot.nameJa || 'Kanazawa'} · {dateStr}
                  </div>
                </div>
                <div className="text-right shrink-0">
                  <div className="text-[9.5px] font-extrabold text-rose-300 tracking-wider">
                    HASUTABI
                  </div>
                  <div className="text-[8.5px] font-mono text-white/75">{coordsStr}</div>
                </div>
              </div>
            )}
          </div>

          {/* Overlay Opacity Slider (only in 叠图 mode) */}
          {layoutMode === 2 && (
            <div className="flex items-center gap-2.5 px-1">
              <span className="text-[11px] font-semibold text-slate-500 shrink-0">
                {fs.compareOverlayAlpha} {Math.round(overlayAlpha * 100)}%
              </span>
              <input
                type="range"
                min={0}
                max={1}
                step={0.02}
                value={overlayAlpha}
                onChange={(e) => setOverlayAlpha(Number(e.target.value))}
                className="flex-1 accent-rose-600 cursor-pointer"
              />
            </div>
          )}

          {/* 5 Watermark Style Pills */}
          <div className="flex items-center gap-1.5 overflow-x-auto no-scrollbar">
            {WATERMARK_OPTIONS.map((opt) => {
              const active = wmStyle === opt.id;
              return (
                <button
                  key={opt.id}
                  type="button"
                  onClick={() => setWmStyle(opt.id)}
                  className={`shrink-0 px-3 py-1.5 rounded-full text-[11.5px] font-bold border cursor-pointer transition-colors ${
                    active
                      ? 'bg-slate-900 text-white border-slate-900'
                      : 'bg-white text-slate-600 border-[#EAECEF]'
                  }`}
                >
                  {wmLabels[opt.id]}
                </button>
              );
            })}
          </div>

          {/* Hidden File Inputs */}
          <input
            ref={galleryInputRef}
            type="file"
            accept="image/*"
            className="hidden"
            onChange={(e) => {
              void handleUserFile(e.target.files?.[0]);
              e.target.value = '';
            }}
          />
          <input
            ref={cameraInputRef}
            type="file"
            accept="image/*"
            capture="environment"
            className="hidden"
            onChange={(e) => {
              void handleUserFile(e.target.files?.[0]);
              e.target.value = '';
            }}
          />

          {/* Gallery Import / Camera Shot Row */}
          <div className="grid grid-cols-2 gap-2">
            <button
              type="button"
              onClick={() => galleryInputRef.current?.click()}
              className="h-10 rounded-xl bg-white border border-[#EAECEF] text-slate-900 text-xs font-bold inline-flex items-center justify-center gap-1.5 active:scale-[0.98] transition cursor-pointer"
            >
              <ImagePlus className="w-4 h-4 text-slate-600" />
              <span>{fs.comparePickPhoto}</span>
            </button>
            <button
              type="button"
              onClick={() => cameraInputRef.current?.click()}
              className="h-10 rounded-xl bg-white border border-[#EAECEF] text-slate-900 text-xs font-bold inline-flex items-center justify-center gap-1.5 active:scale-[0.98] transition cursor-pointer"
            >
              <Camera className="w-4 h-4 text-slate-600" />
              <span>{fs.compareTakePhoto}</span>
            </button>
          </div>

          {toastMsg && (
            <div className="rounded-xl bg-slate-900 text-white text-xs font-semibold px-3 py-2 text-center">
              {toastMsg}
            </div>
          )}

          {/* Export Button */}
          <button
            type="button"
            disabled={exporting || !refImgObj || !userImgObj}
            onClick={() => void handleExport()}
            className="w-full h-11 rounded-[14px] bg-rose-600 hover:bg-rose-700 disabled:opacity-45 text-white text-sm font-bold inline-flex items-center justify-center gap-1.5 active:scale-[0.99] transition cursor-pointer"
          >
            {exporting ? (
              <Loader2 className="w-4 h-4 animate-spin" />
            ) : (
              <Download className="w-4 h-4" />
            )}
            <span>{fs.compareSaveBtn}</span>
          </button>
        </div>
      </div>
    </div>
  );
}
