import { useEffect, useRef, useState } from 'react';
import {
  X,
  Copy,
  Check,
  ExternalLink,
  Clock,
  CalendarOff,
  CheckCircle2,
  Circle,
  AlertTriangle,
  MapPin,
  ChevronRight,
  Heart,
  Upload,
  Loader2,
  Maximize2,
  SlidersHorizontal
} from 'lucide-react';
import type { CategoryConfig, Spot, WeekdayCode } from '../types';
import { PLACE_TYPE_META, WEEKDAYS } from '../constants/basemaps';

interface SpotDetailCardProps {
  spot: Spot;
  allSpots: Spot[];
  category?: CategoryConfig;
  isChecked: boolean;
  isFavorite: boolean;
  isAdmin: boolean;
  selectedWeekday: WeekdayCode | null;
  onToggleChecked: (spotId: string) => void;
  onToggleFavorite: (spotId: string) => void;
  onSetCustomImage: (spotId: string, url: string) => void;
  onAdminUploadImage: (spotId: string, file: File) => Promise<void>;
  onAdminSaveFocus: (spotId: string, imageUrl: string, focus: string) => Promise<void>;
  onPreviewImage: (spot: Spot) => void;
  onSelectSpot: (spot: Spot) => void;
  onClose: () => void;
}

const STATUS_LABELS: Record<string, { text: string; tone: string }> = {
  closed_permanently: { text: '现已停业', tone: 'bg-red-100 text-red-700 border-red-200' },
  renovating: { text: '整修/震后部分关闭', tone: 'bg-amber-100 text-amber-800 border-amber-200' },
  removed: { text: '搬迁/立牌已变动', tone: 'bg-amber-100 text-amber-800 border-amber-200' },
  no_photo: { text: '部分区域禁止拍照', tone: 'bg-rose-100 text-rose-700 border-rose-200' }
};

export function SpotDetailCard({
  spot,
  allSpots,
  category,
  isChecked,
  isFavorite,
  isAdmin,
  selectedWeekday,
  onToggleChecked,
  onToggleFavorite,
  onSetCustomImage,
  onAdminUploadImage,
  onAdminSaveFocus,
  onPreviewImage,
  onSelectSpot,
  onClose
}: SpotDetailCardProps) {
  const [copied, setCopied] = useState(false);
  const [editingImage, setEditingImage] = useState(false);
  const [editingFocus, setEditingFocus] = useState(false);
  const [uploading, setUploading] = useState(false);
  const [savingFocus, setSavingFocus] = useState(false);
  const [isDragOver, setIsDragOver] = useState(false);
  const [uploadMsg, setUploadMsg] = useState<string | null>(null);
  const [imageDraft, setImageDraft] = useState(spot.image ?? '');
  const closeBtnRef = useRef<HTMLButtonElement | null>(null);

  const parseFocus = (f?: string): [number, number] => {
    const parts = (f || '50% 50%').replace(/%/g, '').trim().split(/\s+/).map(Number);
    const x = Number.isFinite(parts[0]) ? Math.min(100, Math.max(0, parts[0])) : 50;
    const y = Number.isFinite(parts[1]) ? Math.min(100, Math.max(0, parts[1])) : 50;
    return [x, y];
  };

  const [focusX, setFocusX] = useState<number>(() => parseFocus(spot.imageFocus)[0]);
  const [focusY, setFocusY] = useState<number>(() => parseFocus(spot.imageFocus)[1]);

  useEffect(() => {
    setImageDraft(spot.image ?? '');
    const [fx, fy] = parseFocus(spot.imageFocus);
    setFocusX(fx);
    setFocusY(fy);
    setEditingImage(false);
    setEditingFocus(false);
    setUploadMsg(null);
  }, [spot.id, spot.image, spot.imageFocus]);

  const liveFocusCss = editingFocus ? `${focusX}% ${focusY}%` : spot.imageFocus || '50% 50%';

  const runAdminUpload = async (file: File) => {
    if (!isAdmin) return;
    setUploading(true);
    setUploadMsg(null);
    try {
      await onAdminUploadImage(spot.id, file);
      setEditingImage(false);
      setUploadMsg('已上传为全站出处图！');
      setTimeout(() => setUploadMsg(null), 2200);
    } catch (err) {
      setUploadMsg(err instanceof Error ? err.message : '上传失败');
    } finally {
      setUploading(false);
    }
  };

  useEffect(() => {
    closeBtnRef.current?.focus();
    const onKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'Escape') onClose();
    };
    const onPaste = (e: ClipboardEvent) => {
      if (!isAdmin) return;
      const items = e.clipboardData?.items;
      if (!items) return;
      for (const item of items) {
        if (item.type.startsWith('image/')) {
          const file = item.getAsFile();
          if (file) {
            e.preventDefault();
            runAdminUpload(file);
            break;
          }
        }
      }
    };
    window.addEventListener('keydown', onKeyDown);
    window.addEventListener('paste', onPaste);
    return () => {
      window.removeEventListener('keydown', onKeyDown);
      window.removeEventListener('paste', onPaste);
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [spot.id, onClose, isAdmin]);

  const placeMeta = PLACE_TYPE_META[spot.placeType];
  const children = allSpots.filter((s) => s.parentId === spot.id);
  const parentSpot = spot.parentId ? allSpots.find((s) => s.id === spot.parentId) : undefined;
  const isClosedSelectedDay = Boolean(
    selectedWeekday && spot.closedDays?.includes(selectedWeekday)
  );

  const closedDaysLabel =
    spot.closedDays && spot.closedDays.length > 0
      ? spot.closedDays
          .map((d) => WEEKDAYS.find((w) => w.code === d)?.label ?? d)
          .join('、') + '定休'
      : null;

  const googleMapsUrl = spot.googleQuery
    ? `https://www.google.com/maps/search/?api=1&query=${encodeURIComponent(spot.googleQuery)}`
    : `https://www.google.com/maps/search/?api=1&query=${encodeURIComponent(spot.nameJa)}&center=${spot.lat},${spot.lng}`;

  const handleCopy = async () => {
    try {
      await navigator.clipboard.writeText(spot.nameJa);
      setCopied(true);
      setTimeout(() => setCopied(false), 1800);
    } catch {
      // Fallback ignored
    }
  };

  return (
    <div
      role="dialog"
      aria-label={spot.nameZh || spot.nameJa}
      onDragOver={(e) => {
        if (!isAdmin) return;
        e.preventDefault();
        e.dataTransfer.dropEffect = 'copy';
        if (!isDragOver) setIsDragOver(true);
      }}
      onDragLeave={(e) => {
        if (!e.currentTarget.contains(e.relatedTarget as Node | null)) {
          setIsDragOver(false);
        }
      }}
      onDrop={(e) => {
        if (!isAdmin) return;
        e.preventDefault();
        setIsDragOver(false);
        const file = Array.from(e.dataTransfer.files).find((f) =>
          f.type.startsWith('image/')
        );
        if (file) runAdminUpload(file);
      }}
      className={`animate-panel-enter fixed bottom-3 left-3 right-3 sm:left-auto sm:right-14 sm:bottom-5 sm:w-[370px] max-h-[74vh] flex flex-col bg-white/96 backdrop-blur-md rounded-2xl shadow-xl overflow-hidden z-30 transition-all ${
        isDragOver
          ? 'border-2 border-dashed border-rose-500 ring-4 ring-rose-500/20'
          : 'border border-slate-200/90'
      }`}
    >
      {/* Drag-and-drop & Uploading overlay for Admin */}
      {(isDragOver || uploading) && isAdmin && (
        <div className="pointer-events-none absolute inset-0 z-40 bg-rose-50/92 backdrop-blur-xs flex flex-col items-center justify-center gap-2 text-rose-700 p-4 text-center">
          {uploading ? (
            <>
              <Loader2 className="w-7 h-7 animate-spin text-rose-600" />
              <div className="text-xs font-bold">正在上传到云端图床（全站生效）…</div>
            </>
          ) : (
            <>
              <Upload className="w-7 h-7 text-rose-600" />
              <div className="text-xs font-bold">松开鼠标，直接上传为该点位全站出处图</div>
              <div className="text-[11px] text-rose-500">支持 JPG / PNG / WebP，也支持 Ctrl+V 粘贴截图</div>
            </>
          )}
        </div>
      )}
      {/* Header banner or image (click to open full-screen lightbox) */}
      <div
        onClick={() => {
          if (spot.image) onPreviewImage(spot);
        }}
        title={spot.image ? '点击查看完整原图' : undefined}
        className={`relative h-32 shrink-0 flex items-end p-3.5 ${spot.image ? 'cursor-zoom-in' : ''}`}
        style={{
          backgroundColor: category?.placeholderColor ?? '#7C5D68'
        }}
      >
        {spot.image && (
          <img
            src={spot.image}
            alt={spot.nameZh || spot.nameJa}
            referrerPolicy="no-referrer"
            onError={(e) => {
              e.currentTarget.style.display = 'none';
            }}
            style={{ objectPosition: liveFocusCss }}
            className="absolute inset-0 w-full h-full object-cover"
          />
        )}
        <div className="absolute inset-0 bg-gradient-to-t from-black/80 via-black/30 to-black/15" />

        {/* Top badges */}
        <div className="absolute top-2.5 left-3 flex items-center gap-1.5">
          <span
            className="px-2 py-0.5 rounded-full text-[11px] font-bold text-white shadow-sm"
            style={{ backgroundColor: category?.color ?? '#E11D48' }}
          >
            {category?.short} · {category?.label}
          </span>
          {placeMeta && (
            <span className="px-2 py-0.5 rounded-full text-[11px] font-medium bg-black/45 text-white backdrop-blur-sm">
              {placeMeta.emoji} {placeMeta.label}
            </span>
          )}
        </div>

        <div
          className="absolute top-2.5 right-2.5 flex items-center gap-1.5"
          onClick={(e) => e.stopPropagation()}
        >
          {spot.image && (
            <button
              type="button"
              aria-label="查看完整原图"
              title="查看完整原图"
              onClick={() => onPreviewImage(spot)}
              className="w-7 h-7 rounded-full bg-black/45 hover:bg-black/65 text-white flex items-center justify-center transition-colors cursor-pointer"
            >
              <Maximize2 className="w-3.5 h-3.5" />
            </button>
          )}
          <button
            type="button"
            aria-pressed={isFavorite}
            aria-label={isFavorite ? '取消收藏想去' : '收藏到想去清单'}
            onClick={() => onToggleFavorite(spot.id)}
            className="w-7 h-7 rounded-full bg-black/45 hover:bg-black/65 text-white flex items-center justify-center transition-colors cursor-pointer"
          >
            <Heart
              className={`w-3.5 h-3.5 ${isFavorite ? 'fill-rose-400 text-rose-400' : 'text-white'}`}
            />
          </button>
          <button
            ref={closeBtnRef}
            type="button"
            onClick={onClose}
            className="w-7 h-7 rounded-full bg-black/45 hover:bg-black/65 text-white flex items-center justify-center transition-colors cursor-pointer"
            aria-label="关闭详情"
          >
            <X className="w-4 h-4" />
          </button>
        </div>

        {/* Title */}
        <div className="relative z-10 w-full pr-6">
          <h2 className="text-base font-bold text-white leading-snug line-clamp-2">
            {spot.nameZh || spot.nameJa}
          </h2>
        </div>
      </div>

      {/* Scrollable body */}
      <div className="p-3.5 overflow-y-auto space-y-3 text-slate-700 select-text">
        {/* Original Japanese Name + Copy */}
        <div className="flex items-center justify-between gap-2 bg-slate-50 rounded-xl px-3 py-2 border border-slate-200/70">
          <div className="min-w-0">
            <div className="text-[10px] text-slate-400">日语原名（用于检索）</div>
            <div className="text-xs font-semibold text-slate-800 truncate">{spot.nameJa}</div>
          </div>
          <button
            type="button"
            onClick={handleCopy}
            className="shrink-0 inline-flex items-center gap-1 px-2.5 py-1 rounded-lg bg-white hover:bg-slate-100 border border-slate-200 text-[11px] font-medium text-slate-700 cursor-pointer transition-colors"
          >
            {copied ? (
              <>
                <Check className="w-3.5 h-3.5 text-emerald-600" />
                <span className="text-emerald-600">已复制</span>
              </>
            ) : (
              <>
                <Copy className="w-3.5 h-3.5" />
                <span>复制</span>
              </>
            )}
          </button>
        </div>

        {/* Parent breadcrumb */}
        {parentSpot && (
          <button
            type="button"
            onClick={() => onSelectSpot(parentSpot)}
            className="w-full flex items-center justify-between text-xs bg-indigo-50/70 hover:bg-indigo-50 text-indigo-700 px-3 py-1.5 rounded-lg border border-indigo-100 cursor-pointer transition-colors"
          >
            <span className="flex items-center gap-1.5 truncate">
              <MapPin className="w-3.5 h-3.5 shrink-0" />
              位于：{parentSpot.nameZh || parentSpot.nameJa}
            </span>
            <ChevronRight className="w-3.5 h-3.5 shrink-0" />
          </button>
        )}

        {/* Warnings */}
        {(spot.reservationRequired || (spot.status && spot.status !== 'open') || isClosedSelectedDay) && (
          <div className="flex flex-wrap gap-1.5">
            {isClosedSelectedDay && (
              <span className="inline-flex items-center gap-1 px-2 py-0.5 rounded-md text-[11px] font-semibold bg-red-100 text-red-700 border border-red-200">
                <CalendarOff className="w-3 h-3" />
                所选日期可能定休
              </span>
            )}
            {spot.reservationRequired && (
              <span className="inline-flex items-center gap-1 px-2 py-0.5 rounded-md text-[11px] font-semibold bg-orange-100 text-orange-800 border border-orange-200">
                <AlertTriangle className="w-3 h-3" />
                需提前预约
              </span>
            )}
            {spot.status && spot.status !== 'open' && STATUS_LABELS[spot.status] && (
              <span
                className={`inline-flex items-center gap-1 px-2 py-0.5 rounded-md text-[11px] font-semibold border ${STATUS_LABELS[spot.status].tone}`}
              >
                <AlertTriangle className="w-3 h-3" />
                {STATUS_LABELS[spot.status].text}
              </span>
            )}
          </div>
        )}

        {/* Description */}
        <div className="text-[13px] leading-relaxed text-slate-700">{spot.description}</div>

        {/* Hours & Closed days */}
        {(spot.hours || closedDaysLabel) && (
          <div className="space-y-1.5 bg-slate-50/80 rounded-xl p-2.5 border border-slate-100 text-xs">
            {spot.hours && (
              <div className="flex items-start gap-2">
                <Clock className="w-3.5 h-3.5 text-slate-400 mt-0.5 shrink-0" />
                <span className="text-slate-600">{spot.hours}</span>
              </div>
            )}
            {closedDaysLabel && (
              <div className="flex items-start gap-2">
                <CalendarOff className="w-3.5 h-3.5 text-rose-500 mt-0.5 shrink-0" />
                <span className="text-rose-600 font-medium">{closedDaysLabel}</span>
              </div>
            )}
          </div>
        )}

        {/* Child spots inside this venue */}
        {children.length > 0 && (
          <div className="space-y-1.5">
            <div className="text-[11px] font-semibold text-slate-500">
              包含子点位（{children.length}）
            </div>
            <div className="space-y-1 max-h-36 overflow-y-auto pr-0.5">
              {children.map((child) => (
                <button
                  key={child.id}
                  type="button"
                  onClick={() => onSelectSpot(child)}
                  className="w-full flex items-center justify-between gap-2 px-2.5 py-1.5 rounded-lg bg-slate-50 hover:bg-slate-100 border border-slate-200/60 text-left text-xs cursor-pointer transition-colors"
                >
                  <span className="truncate font-medium text-slate-700">
                    {child.nameZh || child.nameJa}
                  </span>
                  <ChevronRight className="w-3.5 h-3.5 text-slate-400 shrink-0" />
                </button>
              ))}
            </div>
          </div>
        )}

        {/* Coordinates & custom thumbnail / focus editors */}
        <div className="flex items-center justify-between gap-2 text-[10px] text-slate-400">
          <span className="font-mono">
            WGS-84: {spot.lat.toFixed(5)}, {spot.lng.toFixed(5)}
          </span>
          <div className="flex items-center gap-2.5">
            {isAdmin && spot.image && (
              <button
                type="button"
                onClick={() => {
                  setEditingFocus((v) => !v);
                  setEditingImage(false);
                }}
                className="inline-flex items-center gap-0.5 text-rose-600 hover:text-rose-700 font-semibold cursor-pointer"
              >
                <SlidersHorizontal className="w-3 h-3" />
                <span>调整取景</span>
              </button>
            )}
            <button
              type="button"
              onClick={() => {
                setEditingImage((v) => !v);
                setEditingFocus(false);
              }}
              className="text-sky-600 hover:text-sky-700 font-medium cursor-pointer"
            >
              {isAdmin ? '拖图 / 更换全站图' : spot.image ? '更换出处图' : '+ 设置出处图'}
            </button>
          </div>
        </div>

        {/* Interactive Thumbnail Crop/Focus Adjuster (live preview in card header!) */}
        {editingFocus && isAdmin && spot.image && (
          <div className="space-y-2.5 bg-rose-50/70 p-3 rounded-xl border border-rose-200/80">
            <div className="flex items-center justify-between">
              <span className="text-[11px] font-bold text-rose-800">调整缩略图截取位置（实时预览上方封图）</span>
              <span className="text-[10px] font-mono text-rose-600">{focusX}% {focusY}%</span>
            </div>

            {/* Quick framing presets */}
            <div className="flex items-center gap-1.5">
              {[
                { label: '偏上 (人像)', x: 50, y: 18 },
                { label: '居中', x: 50, y: 50 },
                { label: '偏下', x: 50, y: 82 }
              ].map((preset) => (
                <button
                  key={preset.label}
                  type="button"
                  onClick={() => {
                    setFocusX(preset.x);
                    setFocusY(preset.y);
                  }}
                  className="px-2 py-0.5 rounded-md bg-white hover:bg-rose-100 border border-rose-200 text-[10px] font-semibold text-rose-700 cursor-pointer"
                >
                  {preset.label}
                </button>
              ))}
            </div>

            <div className="space-y-1.5">
              <label className="flex items-center gap-2 text-[11px] text-slate-700">
                <span className="w-8 shrink-0">上下</span>
                <input
                  type="range"
                  min={0}
                  max={100}
                  value={focusY}
                  onChange={(e) => setFocusY(Number(e.target.value))}
                  className="flex-1 accent-rose-600 cursor-pointer"
                />
                <span className="w-8 text-right font-mono text-[10px]">{focusY}%</span>
              </label>
              <label className="flex items-center gap-2 text-[11px] text-slate-700">
                <span className="w-8 shrink-0">左右</span>
                <input
                  type="range"
                  min={0}
                  max={100}
                  value={focusX}
                  onChange={(e) => setFocusX(Number(e.target.value))}
                  className="flex-1 accent-rose-600 cursor-pointer"
                />
                <span className="w-8 text-right font-mono text-[10px]">{focusX}%</span>
              </label>
            </div>

            <div className="flex items-center justify-end gap-1.5">
              <button
                type="button"
                onClick={() => setEditingFocus(false)}
                className="px-2.5 py-1 rounded-lg bg-white border border-slate-200 text-[11px] text-slate-600 cursor-pointer"
              >
                取消
              </button>
              <button
                type="button"
                disabled={savingFocus}
                onClick={async () => {
                  if (!spot.image) return;
                  setSavingFocus(true);
                  try {
                    await onAdminSaveFocus(spot.id, spot.image, `${focusX}% ${focusY}%`);
                    setEditingFocus(false);
                    setUploadMsg('缩略图取景位置已全站保存！');
                    setTimeout(() => setUploadMsg(null), 2000);
                  } finally {
                    setSavingFocus(false);
                  }
                }}
                className="px-3 py-1 rounded-lg bg-rose-600 hover:bg-rose-700 text-white text-[11px] font-semibold cursor-pointer"
              >
                {savingFocus ? '保存中…' : '保存取景（全站生效）'}
              </button>
            </div>
          </div>
        )}

        {uploadMsg && (
          <div className="rounded-lg bg-emerald-50 border border-emerald-200 px-2.5 py-1 text-[11px] font-medium text-emerald-700">
            {uploadMsg}
          </div>
        )}

        {editingImage && (
          <div className="space-y-1.5 bg-slate-50 p-2.5 rounded-xl border border-slate-200">
            {isAdmin && (
              <label
                className={`w-full py-2 px-2 rounded-lg border border-dashed border-rose-300 bg-rose-50/70 hover:bg-rose-50 text-rose-700 text-[11px] font-semibold flex flex-col items-center justify-center gap-0.5 cursor-pointer transition-colors ${
                  uploading ? 'opacity-60 pointer-events-none' : ''
                }`}
              >
                <span className="inline-flex items-center gap-1">
                  {uploading ? (
                    <Loader2 className="w-3.5 h-3.5 animate-spin" />
                  ) : (
                    <Upload className="w-3.5 h-3.5" />
                  )}
                  <span>拖拽图片到本卡片，或点击选择本地图片</span>
                </span>
                <span className="text-[10px] font-normal text-rose-500">
                  也支持直接 Ctrl+V 粘贴剪贴板截图（全站生效）
                </span>
                <input
                  type="file"
                  accept="image/jpeg,image/png,image/webp,image/gif"
                  className="hidden"
                  onChange={(e) => {
                    const file = e.target.files?.[0];
                    e.target.value = '';
                    if (file) runAdminUpload(file);
                  }}
                />
              </label>
            )}
            <div className="flex items-center gap-1.5">
              <input
                type="url"
                value={imageDraft}
                onChange={(e) => setImageDraft(e.target.value)}
                placeholder={isAdmin ? '或粘贴全站出处图 URL…' : '粘贴卡面/准备莲剧集截图 URL…'}
                className="flex-1 bg-white text-xs px-2 py-1 rounded-lg border border-slate-200 outline-none"
              />
              <button
                type="button"
                onClick={() => {
                  onSetCustomImage(spot.id, imageDraft.trim());
                  setEditingImage(false);
                }}
                className="px-2.5 py-1 rounded-lg bg-slate-800 text-white text-[11px] font-semibold cursor-pointer"
              >
                保存
              </button>
            </div>
          </div>
        )}
      </div>

      {/* Bottom Action Bar */}
      <div className="p-3 bg-slate-50/90 border-t border-slate-200/80 flex items-center gap-2 shrink-0">
        <button
          type="button"
          onClick={() => onToggleChecked(spot.id)}
          className={`flex-1 h-9 rounded-xl text-xs font-semibold inline-flex items-center justify-center gap-1.5 border transition-all cursor-pointer ${
            isChecked
              ? 'bg-emerald-50 text-emerald-700 border-emerald-200 hover:bg-emerald-100'
              : 'bg-white text-slate-700 border-slate-200 hover:bg-slate-100'
          }`}
        >
          {isChecked ? (
            <>
              <CheckCircle2 className="w-4 h-4 text-emerald-600" />
              <span>已打卡</span>
            </>
          ) : (
            <>
              <Circle className="w-4 h-4 text-slate-400" />
              <span>标记打卡</span>
            </>
          )}
        </button>

        <a
          href={googleMapsUrl}
          target="_blank"
          rel="noopener noreferrer"
          className="flex-[1.35] h-9 rounded-xl bg-rose-600 hover:bg-rose-700 text-white text-xs font-semibold inline-flex items-center justify-center gap-1.5 shadow-sm transition-colors"
        >
          <ExternalLink className="w-3.5 h-3.5" />
          <span>Google 地图导航</span>
        </a>
      </div>
    </div>
  );
}
