import { useEffect, useRef, useState } from 'react';
import gsap from 'gsap';
import { useGSAP } from '@gsap/react';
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
  ChevronLeft,
  ChevronRight,
  Heart,
  Upload,
  Loader2,
  Maximize2,
  SlidersHorizontal,
  Star,
  Trash2,
  Plus,
  Crosshair,
  RotateCcw,
  Share2,
  History,
  Camera
} from 'lucide-react';
import type { CategoryConfig, Spot, SpotMediaItem, WeekdayCode } from '../types';
import { PLACE_TYPE_META } from '../constants/basemaps';
import {
  calibratePlaceWithGoogle,
  fetchSpotEditLogs,
  submitSpotFeedback,
  type SpotEditLogRow
} from '../lib/supabase';
import { parseCoordsInput } from '../utils/geo';
import { useI18n } from '../i18n/LocaleContext';
import { getFeatureStrings } from '../i18n/featureStrings';
import { getSpotDescription, getSpotTitle } from '../i18n/translations';

gsap.registerPlugin(useGSAP);

interface SpotDetailCardProps {
  spot: Spot;
  allSpots: Spot[];
  category?: CategoryConfig;
  isChecked: boolean;
  isFavorite: boolean;
  isAdmin: boolean;
  hasCoordOverride: boolean;
  coordPickMode: boolean;
  draftCoord: { lat: number; lng: number } | null;
  selectedWeekday: WeekdayCode | null;
  onToggleChecked: (spotId: string) => void;
  onToggleFavorite: (spotId: string) => void;
  onSetCustomImage: (spotId: string, url: string) => void;
  onAdminUploadImages: (spotId: string, files: File[]) => Promise<void>;
  onAdminAddImageUrl: (spotId: string, url: string) => Promise<void>;
  onAdminSaveFocus: (spotId: string, index: number, focus: string) => Promise<void>;
  onAdminSetCover: (spotId: string, index: number) => Promise<void>;
  onAdminRemoveImage: (spotId: string, index: number) => Promise<void>;
  onUpdateCustomSpot?: (
    spotId: string,
    patch: { nameZh?: string; nameJa?: string; description?: string; hours?: string }
  ) => Promise<void>;
  onToggleCoordPickMode: (active: boolean) => void;
  onDraftCoordChange: (coord: { lat: number; lng: number } | null) => void;
  onAdminSaveCoord: (spotId: string, lat: number, lng: number) => Promise<void>;
  onAdminResetCoord: (spotId: string) => Promise<void>;
  onPreviewImage: (spot: Spot, index: number) => void;
  onOpenCompare?: (spot: Spot) => void;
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
  hasCoordOverride,
  coordPickMode,
  draftCoord,
  selectedWeekday,
  onToggleChecked,
  onToggleFavorite,
  onSetCustomImage,
  onAdminUploadImages,
  onAdminAddImageUrl,
  onAdminSaveFocus,
  onAdminSetCover,
  onAdminRemoveImage,
  onUpdateCustomSpot,
  onToggleCoordPickMode,
  onDraftCoordChange,
  onAdminSaveCoord,
  onAdminResetCoord,
  onPreviewImage,
  onOpenCompare,
  onSelectSpot,
  onClose
}: SpotDetailCardProps) {
  const { locale, t } = useI18n();
  const fs = getFeatureStrings(locale);
  const [copied, setCopied] = useState(false);
  const [editingImage, setEditingImage] = useState(false);
  const [editingFocus, setEditingFocus] = useState(false);
  const [editingCoord, setEditingCoord] = useState(false);
  const [editingCustomMeta, setEditingCustomMeta] = useState(false);
  const [feedbackOpen, setFeedbackOpen] = useState(false);
  const [feedbackCat, setFeedbackCat] = useState('hours_changed');
  const [feedbackText, setFeedbackText] = useState('');
  const [submittingFeedback, setSubmittingFeedback] = useState(false);
  const [metaNameZhDraft, setMetaNameZhDraft] = useState(spot.nameZh || '');
  const [metaNameJaDraft, setMetaNameJaDraft] = useState(spot.nameJa || '');
  const [metaDescDraft, setMetaDescDraft] = useState(spot.description || '');
  const [metaHoursDraft, setMetaHoursDraft] = useState(spot.hours || '');
  const [savingMeta, setSavingMeta] = useState(false);
  const [coordInput, setCoordInput] = useState('');
  const [savingCoord, setSavingCoord] = useState(false);
  const [googleCalibrating, setGoogleCalibrating] = useState(false);
  const [uploading, setUploading] = useState(false);
  const [savingFocus, setSavingFocus] = useState(false);
  const [isDragOver, setIsDragOver] = useState(false);
  const [uploadMsg, setUploadMsg] = useState<string | null>(null);
  const [imageDraft, setImageDraft] = useState('');
  const [activeIdx, setActiveIdx] = useState(0);
  const [showEditHistory, setShowEditHistory] = useState(false);
  const [spotLogs, setSpotLogs] = useState<SpotEditLogRow[]>([]);
  const [loadingLogs, setLoadingLogs] = useState(false);
  const closeBtnRef = useRef<HTMLButtonElement | null>(null);

  useEffect(() => {
    setShowEditHistory(false);
    setSpotLogs([]);
  }, [spot.id]);

  useEffect(() => {
    if (!showEditHistory) return;
    setLoadingLogs(true);
    fetchSpotEditLogs(spot.id, 30)
      .then(setSpotLogs)
      .catch(() => setSpotLogs([]))
      .finally(() => setLoadingLogs(false));
  }, [showEditHistory, spot.id]);
  const cardRef = useRef<HTMLDivElement | null>(null);

  useGSAP(
    () => {
      if (!cardRef.current) return;
      const mm = gsap.matchMedia();
      mm.add('(prefers-reduced-motion: no-preference)', () => {
        gsap.fromTo(
          cardRef.current,
          { autoAlpha: 0, y: 18, scale: 0.975 },
          {
            autoAlpha: 1,
            y: 0,
            scale: 1,
            duration: 0.34,
            ease: 'power3.out',
            overwrite: 'auto',
            clearProps: 'transform,opacity,visibility'
          }
        );
      });
      mm.add('(prefers-reduced-motion: reduce)', () => {
        gsap.fromTo(
          cardRef.current,
          { autoAlpha: 0 },
          { autoAlpha: 1, duration: 0.15, ease: 'none', clearProps: 'opacity,visibility' }
        );
      });
      return () => mm.revert();
    },
    { scope: cardRef, dependencies: [spot.id] }
  );

  const gallery: SpotMediaItem[] =
    spot.gallery && spot.gallery.length > 0
      ? spot.gallery
      : spot.image
        ? [{ url: spot.image, focus: spot.imageFocus || '50% 50%' }]
        : [];
  const hasAdminGallery = Boolean(spot.gallery && spot.gallery.length > 0);
  const safeIdx = gallery.length > 0 ? Math.min(activeIdx, gallery.length - 1) : 0;
  const activeMedia = gallery[safeIdx];

  const parseFocus = (f?: string): [number, number] => {
    const parts = (f || '50% 50%').replace(/%/g, '').trim().split(/\s+/).map(Number);
    const x = Number.isFinite(parts[0]) ? Math.min(100, Math.max(0, parts[0])) : 50;
    const y = Number.isFinite(parts[1]) ? Math.min(100, Math.max(0, parts[1])) : 50;
    return [x, y];
  };

  const [focusX, setFocusX] = useState<number>(() => parseFocus(activeMedia?.focus)[0]);
  const [focusY, setFocusY] = useState<number>(() => parseFocus(activeMedia?.focus)[1]);

  useEffect(() => {
    setActiveIdx(0);
    setImageDraft(isAdmin ? '' : spot.image ?? '');
    setEditingImage(false);
    setEditingFocus(false);
    setEditingCoord(false);
    setEditingCustomMeta(false);
    setMetaNameZhDraft(spot.nameZh || '');
    setMetaNameJaDraft(spot.nameJa || '');
    setMetaDescDraft(spot.description || '');
    setMetaHoursDraft(spot.hours || '');
    setCoordInput('');
    setUploadMsg(null);
  }, [spot.id, isAdmin, spot.image]);

  useEffect(() => {
    if (draftCoord) {
      setCoordInput(`${draftCoord.lat.toFixed(6)}, ${draftCoord.lng.toFixed(6)}`);
    }
  }, [draftCoord]);

  useEffect(() => {
    const [fx, fy] = parseFocus(activeMedia?.focus);
    setFocusX(fx);
    setFocusY(fy);
  }, [spot.id, safeIdx, activeMedia?.focus]);

  const liveFocusCss = editingFocus
    ? `${focusX}% ${focusY}%`
    : activeMedia?.focus || '50% 50%';

  const flashMsg = (msg: string) => {
    setUploadMsg(msg);
    setTimeout(() => setUploadMsg(null), 2400);
  };

  const runAdminUpload = async (files: File[]) => {
    if (!isAdmin) return;
    const valid = files.filter((f) => f.type.startsWith('image/'));
    if (valid.length === 0) return;
    setUploading(true);
    setUploadMsg(null);
    const prevCount = hasAdminGallery ? gallery.length : 0;
    try {
      await onAdminUploadImages(spot.id, valid);
      setEditingImage(false);
      setActiveIdx(prevCount);
      flashMsg(
        valid.length > 1
          ? `已追加 ${valid.length} 张图片到全站图集！`
          : prevCount > 0
            ? '已追加新图片到全站图集！'
            : '已上传为全站出处图！'
      );
    } catch (err) {
      setUploadMsg(err instanceof Error ? err.message : '上传失败');
    } finally {
      setUploading(false);
    }
  };

  useEffect(() => {
    const activeTag = document.activeElement?.tagName;
    if (activeTag !== 'INPUT' && activeTag !== 'TEXTAREA') {
      closeBtnRef.current?.focus();
    }
  }, [spot.id]);

  useEffect(() => {
    const onKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'Escape') onClose();
    };
    const onPaste = (e: ClipboardEvent) => {
      if (!isAdmin) return;
      const items = e.clipboardData?.items;
      if (!items) return;
      const files: File[] = [];
      for (const item of items) {
        if (item.type.startsWith('image/')) {
          const file = item.getAsFile();
          if (file) files.push(file);
        }
      }
      if (files.length > 0) {
        e.preventDefault();
        runAdminUpload(files);
      }
    };
    window.addEventListener('keydown', onKeyDown);
    window.addEventListener('paste', onPaste);
    return () => {
      window.removeEventListener('keydown', onKeyDown);
      window.removeEventListener('paste', onPaste);
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [spot.id, onClose, isAdmin, gallery.length, hasAdminGallery]);

  const placeMeta = PLACE_TYPE_META[spot.placeType];
  const children = allSpots.filter((s) => s.parentId === spot.id);
  const parentSpot = spot.parentId ? allSpots.find((s) => s.id === spot.parentId) : undefined;
  const isClosedSelectedDay = Boolean(
    selectedWeekday && spot.closedDays?.includes(selectedWeekday)
  );

  const closedDaysLabel =
    spot.closedDays && spot.closedDays.length > 0
      ? spot.closedDays.map((d) => t.weekdays[d] ?? d).join('、') + t.closedSuffix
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
      ref={cardRef}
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
        const files = Array.from(e.dataTransfer.files).filter((f) =>
          f.type.startsWith('image/')
        );
        if (files.length > 0) runAdminUpload(files);
      }}
      className={`bg-white border-t sm:border border-slate-200/80 shadow-[0_-12px_40px_rgba(15,23,42,0.16)] sm:shadow-[0_20px_48px_rgba(15,23,42,0.16)] fixed bottom-0 left-0 right-0 sm:left-auto sm:right-14 sm:bottom-5 sm:w-[374px] max-h-[82dvh] sm:max-h-[76vh] pb-[env(safe-area-inset-bottom,0px)] sm:pb-0 flex flex-col rounded-t-3xl sm:rounded-2xl overflow-hidden z-40 sm:z-30 transition-[border-color,box-shadow] ${
        isDragOver
          ? 'border-2 border-dashed border-rose-500 ring-4 ring-rose-500/20'
          : ''
      }`}
    >
      {/* Drag-and-drop & Uploading overlay for Admin */}
      {showEditHistory && (
        <div
          className="absolute inset-0 z-40 bg-white flex flex-col"
          onClick={(e) => e.stopPropagation()}
        >
          <div className="flex items-center justify-between px-4 py-3 border-b border-slate-100 shrink-0">
            <div className="flex items-center gap-2 min-w-0">
              <History className="w-4 h-4 text-rose-600 shrink-0" />
              <div className="min-w-0">
                <div className="text-xs font-bold text-slate-900 truncate">{t.spotEditHistoryTitle}</div>
                <div className="text-[10.5px] text-slate-500 truncate">{getSpotTitle(spot, locale)}</div>
              </div>
            </div>
            <button
              type="button"
              onClick={() => setShowEditHistory(false)}
              className="w-7 h-7 rounded-full hover:bg-slate-100 text-slate-500 flex items-center justify-center cursor-pointer"
              aria-label="Close"
            >
              <X className="w-4 h-4" />
            </button>
          </div>
          <div className="flex-1 overflow-y-auto p-3.5 space-y-2">
            {loadingLogs ? (
              <div className="py-10 text-center text-xs text-slate-400">{t.loadingLogs}</div>
            ) : spotLogs.length === 0 ? (
              <div className="py-10 text-center text-xs text-slate-400">
                {t.emptySpotLogs}
              </div>
            ) : (
              spotLogs.map((log) => (
                <div
                  key={log.id}
                  className="rounded-xl bg-slate-50 border border-slate-200/70 px-3 py-2.5 space-y-1"
                >
                  <div className="flex items-center justify-between gap-2">
                    <span className="text-xs font-bold text-slate-900 truncate">
                      {log.actor_name || log.actor_email || '协作者'}
                    </span>
                    <span className="text-[10px] text-slate-400 shrink-0 tabular-nums">
                      {new Date(log.created_at).toLocaleString('zh-CN', {
                        month: '2-digit',
                        day: '2-digit',
                        hour: '2-digit',
                        minute: '2-digit'
                      })}
                    </span>
                  </div>
                  <div className="text-[11.5px] text-slate-600">{log.summary}</div>
                </div>
              ))
            )}
          </div>
        </div>
      )}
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
              <div className="text-xs font-bold">松开鼠标，添加到该点位全站图集</div>
              <div className="text-[11px] text-rose-500">支持一次拖入多张图片，也支持 Ctrl+V 粘贴截图</div>
            </>
          )}
        </div>
      )}
      {/* Header banner or image (Mobile D2 full-bleed tall hero + Desktop compact banner) */}
      <div
        onClick={() => {
          if (activeMedia) onPreviewImage(spot, safeIdx);
        }}
        title={activeMedia ? '点击查看完整原图' : undefined}
        className={`relative h-52 sm:h-36 shrink-0 flex items-end p-3.5 ${activeMedia ? 'cursor-zoom-in' : ''}`}
        style={{
          backgroundColor: category?.placeholderColor ?? '#7C5D68'
        }}
      >
        {activeMedia && (
          <img
            src={activeMedia.url}
            alt={spot.nameZh || spot.nameJa}
            referrerPolicy="no-referrer"
            onError={(e) => {
              e.currentTarget.style.display = 'none';
            }}
            style={{ objectPosition: liveFocusCss }}
            className="absolute inset-0 w-full h-full object-cover"
          />
        )}
        <div className="absolute inset-0 bg-gradient-to-b from-black/30 via-transparent to-black/10 sm:bg-gradient-to-t sm:from-black/80 sm:via-black/30 sm:to-black/15" />

        {/* Gallery prev/next arrows when multiple images exist */}
        {gallery.length > 1 && (
          <>
            <button
              type="button"
              aria-label="上一张图"
              onClick={(e) => {
                e.stopPropagation();
                setActiveIdx((i) => (i - 1 + gallery.length) % gallery.length);
              }}
              className="absolute left-2 top-1/2 -translate-y-1/2 z-10 w-6 h-6 rounded-full bg-black/45 hover:bg-black/70 text-white flex items-center justify-center cursor-pointer transition-colors"
            >
              <ChevronLeft className="w-4 h-4" />
            </button>
            <button
              type="button"
              aria-label="下一张图"
              onClick={(e) => {
                e.stopPropagation();
                setActiveIdx((i) => (i + 1) % gallery.length);
              }}
              className="absolute right-2 top-1/2 -translate-y-1/2 z-10 w-6 h-6 rounded-full bg-black/45 hover:bg-black/70 text-white flex items-center justify-center cursor-pointer transition-colors"
            >
              <ChevronRight className="w-4 h-4" />
            </button>
          </>
        )}

        {/* Top badges (Desktop overlay; Mobile shows below hero in D2 style) */}
        <div className="hidden sm:flex absolute top-2.5 left-3 items-center gap-1.5">
          <span
            className="px-2 py-0.5 rounded-full text-[11px] font-bold shadow-sm"
            style={{
              backgroundColor: category?.color ?? '#E11D48',
              color:
                spot.sourceTag === 'activity' || spot.sourceTag === 'other'
                  ? '#291C07'
                  : '#FFFFFF'
            }}
          >
            {category ? t.categories[category.id].label : ''}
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
          {gallery.length > 1 && (
            <span className="px-1.5 py-0.5 rounded-full bg-black/50 text-white text-[10px] font-mono backdrop-blur-xs">
              {safeIdx + 1}/{gallery.length}
            </span>
          )}
          {activeMedia && (
            <button
              type="button"
              aria-label="查看完整原图"
              title="查看完整原图"
              onClick={() => onPreviewImage(spot, safeIdx)}
              className="w-7 h-7 rounded-full bg-black/45 hover:bg-black/65 text-white flex items-center justify-center transition-colors cursor-pointer"
            >
              <Maximize2 className="w-3.5 h-3.5" />
            </button>
          )}
          <button
            type="button"
            aria-label="查看点位修改记录"
            title="点位修改记录"
            onClick={() => setShowEditHistory((v) => !v)}
            className={`w-7 h-7 rounded-full text-white flex items-center justify-center transition-colors cursor-pointer ${
              showEditHistory ? 'bg-rose-600' : 'bg-black/45 hover:bg-black/65'
            }`}
          >
            <History className="w-3.5 h-3.5" />
          </button>
          <button
            type="button"
            aria-label="复制点位分享链接"
            title="复制点位直达分享链接"
            onClick={async () => {
              const url = `${window.location.origin}${window.location.pathname}?spot=${encodeURIComponent(spot.id)}`;
              try {
                await navigator.clipboard.writeText(url);
                flashMsg(t.shareCopied);
              } catch {
                flashMsg(url);
              }
            }}
            className="w-7 h-7 rounded-full bg-black/45 hover:bg-black/65 text-white flex items-center justify-center transition-colors cursor-pointer"
          >
            <Share2 className="w-3.5 h-3.5" />
          </button>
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

        {/* Desktop Title overlay (Mobile shows crisp D2 title below hero) */}
        <div className="hidden sm:block relative z-10 w-full pr-6">
          <h2 className="text-base font-bold text-white leading-snug line-clamp-2">
            {getSpotTitle(spot, locale)}
          </h2>
        </div>
      </div>

      {/* Multi-image Thumbnail Strip (visible when >1 images, or always for admin to add/manage) */}
      {(gallery.length > 1 || isAdmin) && (
        <div className="px-3 py-2 bg-slate-50/95 border-b border-slate-200/70 shrink-0 space-y-1.5">
          <div className="flex items-center gap-1.5 overflow-x-auto no-scrollbar">
            {gallery.map((item, i) => (
              <button
                key={`${item.url}-${i}`}
                type="button"
                onClick={() => setActiveIdx(i)}
                className={`relative shrink-0 w-12 h-9 rounded-md overflow-hidden border-2 cursor-pointer transition-all ${
                  i === safeIdx
                    ? 'border-rose-500 ring-2 ring-rose-500/20'
                    : 'border-slate-200 opacity-70 hover:opacity-100'
                }`}
              >
                <img
                  src={item.url}
                  alt=""
                  referrerPolicy="no-referrer"
                  style={{ objectPosition: item.focus || '50% 50%' }}
                  className="w-full h-full object-cover"
                />
                {i === 0 && gallery.length > 1 && (
                  <span className="absolute bottom-0 inset-x-0 bg-black/65 text-[8px] text-white text-center leading-tight">
                    封面
                  </span>
                )}
              </button>
            ))}

            {isAdmin && (
              <label
                title="追加一张或多张图片"
                className={`shrink-0 w-12 h-9 rounded-md border border-dashed border-rose-300 bg-rose-50/70 hover:bg-rose-100/70 text-rose-600 flex flex-col items-center justify-center cursor-pointer transition-colors ${
                  uploading ? 'opacity-50 pointer-events-none' : ''
                }`}
              >
                <Plus className="w-3.5 h-3.5" />
                <span className="text-[8px] font-semibold leading-none mt-0.5">加图</span>
                <input
                  type="file"
                  multiple
                  accept="image/jpeg,image/png,image/webp,image/gif"
                  className="hidden"
                  onChange={(e) => {
                    const files = Array.from(e.target.files ?? []);
                    e.target.value = '';
                    if (files.length > 0) runAdminUpload(files);
                  }}
                />
              </label>
            )}
          </div>

          {isAdmin && hasAdminGallery && (
            <div className="flex items-center justify-between text-[10px] text-slate-500">
              <span>共 {gallery.length} 张全站图（第 {safeIdx + 1} 张）</span>
              <div className="flex items-center gap-2">
                {safeIdx > 0 && (
                  <button
                    type="button"
                    onClick={async () => {
                      await onAdminSetCover(spot.id, safeIdx);
                      setActiveIdx(0);
                      flashMsg('已设为该点位封面图！');
                    }}
                    className="inline-flex items-center gap-0.5 text-amber-600 hover:text-amber-700 font-semibold cursor-pointer"
                  >
                    <Star className="w-3 h-3" />
                    <span>设为封面</span>
                  </button>
                )}
                {gallery.length > 1 && (
                  <button
                    type="button"
                    onClick={async () => {
                      await onAdminRemoveImage(spot.id, safeIdx);
                      setActiveIdx((i) => Math.max(0, i - 1));
                      flashMsg('已从图集删除该图片');
                    }}
                    className="inline-flex items-center gap-0.5 text-rose-600 hover:text-rose-700 font-semibold cursor-pointer"
                  >
                    <Trash2 className="w-3 h-3" />
                    <span>删此图</span>
                  </button>
                )}
              </div>
            </div>
          )}
        </div>
      )}

      {/* Scrollable body */}
      <div className="p-4 sm:p-3.5 overflow-y-auto space-y-3 text-slate-700 select-text">
        {/* Mobile D2 Clean White-Canvas Title + Badges Header */}
        <div className="sm:hidden space-y-1.5">
          <div className="flex items-center gap-1.5 flex-wrap">
            <span
              className="px-2 py-0.5 rounded-full text-[11px] font-bold"
              style={{
                backgroundColor: category?.color ?? '#E11D48',
                color:
                  spot.sourceTag === 'activity' || spot.sourceTag === 'other'
                    ? '#291C07'
                    : '#FFFFFF'
              }}
            >
              {category ? t.categories[category.id].label : ''}
            </span>
            {placeMeta && (
              <span className="px-2 py-0.5 rounded-full text-[11px] font-semibold bg-slate-100 text-slate-600">
                {placeMeta.emoji} {placeMeta.label}
              </span>
            )}
          </div>
          <h2 className="text-[20px] font-extrabold text-slate-900 leading-snug tracking-tight">
            {getSpotTitle(spot, locale)}
          </h2>
        </div>

        {/* Original Japanese Name + Copy */}
        <div className="flex items-center justify-between gap-2 bg-slate-50 rounded-xl px-3 py-2 border border-slate-200/70">
          <div className="min-w-0">
            <div className="text-[10px] text-slate-400">{t.originalJaName}</div>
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
                <span className="text-emerald-600">{t.copied}</span>
              </>
            ) : (
              <>
                <Copy className="w-3.5 h-3.5" />
                <span>{t.copy}</span>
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
              {t.locatedIn}
              {getSpotTitle(parentSpot, locale)}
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
                {t.closedSelectedDay}
              </span>
            )}
            {spot.reservationRequired && (
              <span className="inline-flex items-center gap-1 px-2 py-0.5 rounded-md text-[11px] font-semibold bg-orange-100 text-orange-800 border border-orange-200">
                <AlertTriangle className="w-3 h-3" />
                {t.reservationRequired}
              </span>
            )}
            {spot.status && spot.status !== 'open' && STATUS_LABELS[spot.status] && (
              <span
                className={`inline-flex items-center gap-1 px-2 py-0.5 rounded-md text-[11px] font-semibold border ${STATUS_LABELS[spot.status].tone}`}
              >
                <AlertTriangle className="w-3 h-3" />
                {t.statusLabels[spot.status] || STATUS_LABELS[spot.status].text}
              </span>
            )}
          </div>
        )}

        {/* Description */}
        <div className="text-[13px] leading-relaxed text-slate-700">{getSpotDescription(spot, locale)}</div>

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
              {t.childSpots(children.length)}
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

        {/* Pilgrimage Compare Collage & Spot Feedback Quick Actions */}
        {onOpenCompare && gallery.length > 0 && (
          <div className="grid grid-cols-2 gap-2">
            <button
              type="button"
              onClick={() => onOpenCompare(spot)}
              className="h-9 px-3 rounded-xl bg-rose-50/80 hover:bg-rose-100/70 border border-rose-200/80 text-rose-700 text-xs font-bold inline-flex items-center justify-center gap-1.5 active:scale-[0.98] transition cursor-pointer"
            >
              <Camera className="w-3.5 h-3.5 shrink-0" />
              <span>{fs.compareEntryBtn}</span>
            </button>
            <button
              type="button"
              onClick={() => {
                setFeedbackOpen((v) => !v);
                setEditingImage(false);
                setEditingFocus(false);
                setEditingCoord(false);
                setEditingCustomMeta(false);
              }}
              className="h-9 px-3 rounded-xl bg-slate-50 hover:bg-slate-100 border border-slate-200/80 text-slate-700 text-xs font-semibold inline-flex items-center justify-center gap-1.5 active:scale-[0.98] transition cursor-pointer"
            >
              <AlertTriangle className="w-3.5 h-3.5 text-amber-600 shrink-0" />
              <span>{fs.feedbackBtn}</span>
            </button>
          </div>
        )}

        {/* Coordinates & custom thumbnail / focus / coord editors */}
        <div className="flex items-center justify-between gap-2 text-[10px] text-slate-400">
          <span className="font-mono truncate">
            {spot.lat.toFixed(5)}, {spot.lng.toFixed(5)}
            {hasCoordOverride && (
              <span className="ml-1 text-emerald-600 font-sans font-semibold">{t.calibratedTag}</span>
            )}
          </span>
          <div className="flex items-center gap-2 shrink-0">
            {isAdmin && spot.id.startsWith('custom-') && onUpdateCustomSpot && (
              <button
                type="button"
                onClick={() => {
                  setEditingCustomMeta((v) => !v);
                  setMetaNameZhDraft(spot.nameZh || '');
                  setMetaNameJaDraft(spot.nameJa || '');
                  setMetaDescDraft(spot.description || '');
                  setMetaHoursDraft(spot.hours || '');
                  setEditingCoord(false);
                  setEditingFocus(false);
                  setEditingImage(false);
                }}
                className="text-indigo-600 hover:text-indigo-700 font-semibold cursor-pointer"
              >
                编辑简介
              </button>
            )}
            {isAdmin && (
              <button
                type="button"
                onClick={() => {
                  const next = !editingCoord;
                  setEditingCoord(next);
                  setEditingCustomMeta(false);
                  setEditingFocus(false);
                  setEditingImage(false);
                  if (!next) {
                    onToggleCoordPickMode(false);
                    onDraftCoordChange(null);
                  } else {
                    setCoordInput(`${spot.lat.toFixed(6)}, ${spot.lng.toFixed(6)}`);
                  }
                }}
                className="inline-flex items-center gap-0.5 text-emerald-600 hover:text-emerald-700 font-semibold cursor-pointer"
              >
                <Crosshair className="w-3 h-3" />
                <span>{t.calibrateCoord}</span>
              </button>
            )}
            {isAdmin && activeMedia && (
              <button
                type="button"
                onClick={() => {
                  setEditingFocus((v) => !v);
                  setEditingImage(false);
                  setEditingCoord(false);
                  onToggleCoordPickMode(false);
                  onDraftCoordChange(null);
                }}
                className="inline-flex items-center gap-0.5 text-rose-600 hover:text-rose-700 font-semibold cursor-pointer"
              >
                <SlidersHorizontal className="w-3 h-3" />
                <span>{t.framing}</span>
              </button>
            )}
            <button
              type="button"
              onClick={() => {
                setFeedbackOpen((v) => !v);
                setEditingImage(false);
                setEditingFocus(false);
                setEditingCoord(false);
                setEditingCustomMeta(false);
              }}
              className="text-slate-500 hover:text-rose-600 font-medium cursor-pointer"
            >
              {fs.feedbackBtn}
            </button>
            <button
              type="button"
              onClick={() => {
                setEditingImage((v) => !v);
                setFeedbackOpen(false);
                setEditingFocus(false);
                setEditingCoord(false);
                onToggleCoordPickMode(false);
                onDraftCoordChange(null);
              }}
              className="text-sky-600 hover:text-sky-700 font-medium cursor-pointer"
            >
              {isAdmin ? t.addPhoto : spot.image ? t.addPhoto : `+ ${t.addPhoto}`}
            </button>
          </div>
        </div>

        {/* Public Spot Feedback / Closure Report Form */}
        {feedbackOpen && (
          <div className="space-y-2 bg-amber-50/75 p-3 rounded-xl border border-amber-200/80">
            <div className="text-[11px] font-bold text-amber-900">点位勘误 / 闭店反馈</div>
            <div className="flex flex-wrap gap-1">
              {[
                ['closed_permanently', '已停业/闭店'],
                ['hours_changed', '营业时间/定休变动'],
                ['moved_or_coord', '位置偏移/搬迁'],
                ['standee_changed', '立牌变动'],
                ['other', '其他']
              ].map(([code, label]) => (
                <button
                  key={code}
                  type="button"
                  onClick={() => setFeedbackCat(code)}
                  className={`px-2 py-0.5 rounded-full text-[10.5px] border cursor-pointer ${
                    feedbackCat === code
                      ? 'bg-rose-600 text-white border-rose-600 font-bold'
                      : 'bg-white text-slate-600 border-amber-200'
                  }`}
                >
                  {label}
                </button>
              ))}
            </div>
            <textarea
              rows={2}
              value={feedbackText}
              onChange={(e) => setFeedbackText(e.target.value)}
              placeholder="补充说明（如新营业时间、停业情况、搬迁位置…）"
              className="w-full px-2.5 py-1.5 rounded-lg border border-amber-200 bg-white text-xs outline-none focus:border-rose-400 resize-none"
            />
            <div className="flex justify-end gap-1.5">
              <button
                type="button"
                onClick={() => setFeedbackOpen(false)}
                className="px-2.5 py-1 rounded-lg bg-white border border-slate-200 text-slate-600 text-[11px] font-semibold cursor-pointer"
              >
                取消
              </button>
              <button
                type="button"
                disabled={submittingFeedback}
                onClick={async () => {
                  setSubmittingFeedback(true);
                  try {
                    await submitSpotFeedback({
                      spotId: spot.id,
                      spotName: spot.nameZh || spot.nameJa,
                      category: feedbackCat,
                      detail: feedbackText.trim() || feedbackCat
                    });
                    setFeedbackText('');
                    setFeedbackOpen(false);
                    flashMsg('感谢反馈！管理员审核后会及时更新');
                  } catch (err) {
                    flashMsg(err instanceof Error ? err.message : '提交失败');
                  } finally {
                    setSubmittingFeedback(false);
                  }
                }}
                className="px-3 py-1 rounded-lg bg-rose-600 hover:bg-rose-700 text-white text-[11px] font-bold cursor-pointer disabled:opacity-60"
              >
                {submittingFeedback ? '提交中…' : '提交反馈'}
              </button>
            </div>
          </div>
        )}

        {/* Admin / Collaborator Custom Spot Name, Description & Hours Editor */}
        {editingCustomMeta && isAdmin && spot.id.startsWith('custom-') && onUpdateCustomSpot && (
          <div className="space-y-2 bg-indigo-50/75 p-3 rounded-xl border border-indigo-200/80">
            <div className="text-[11px] font-bold text-indigo-900">编辑新导入地点名称、简介与营业时间</div>
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-1.5">
              <input
                type="text"
                value={metaNameZhDraft}
                onChange={(e) => setMetaNameZhDraft(e.target.value)}
                placeholder="中文名称"
                className="w-full px-2.5 py-1.5 rounded-lg border border-indigo-200 bg-white text-xs outline-none focus:border-indigo-400"
              />
              <input
                type="text"
                value={metaNameJaDraft}
                onChange={(e) => setMetaNameJaDraft(e.target.value)}
                placeholder="日语原名"
                className="w-full px-2.5 py-1.5 rounded-lg border border-indigo-200 bg-white text-xs outline-none focus:border-indigo-400"
              />
            </div>
            <textarea
              rows={3}
              value={metaDescDraft}
              onChange={(e) => setMetaDescDraft(e.target.value)}
              placeholder="填写出处简介、巡礼机位或备注…"
              className="w-full px-2.5 py-1.5 rounded-lg border border-indigo-200 bg-white text-xs outline-none focus:border-indigo-400 resize-none"
            />
            <input
              type="text"
              value={metaHoursDraft}
              onChange={(e) => setMetaHoursDraft(e.target.value)}
              placeholder="营业时间（可选）"
              className="w-full px-2.5 py-1.5 rounded-lg border border-indigo-200 bg-white text-xs outline-none focus:border-indigo-400"
            />
            <div className="flex justify-end gap-1.5">
              <button
                type="button"
                onClick={() => setEditingCustomMeta(false)}
                className="px-2.5 py-1 rounded-lg bg-white border border-slate-200 text-slate-600 text-[11px] font-semibold cursor-pointer"
              >
                取消
              </button>
              <button
                type="button"
                disabled={savingMeta}
                onClick={async () => {
                  setSavingMeta(true);
                  try {
                    await onUpdateCustomSpot(spot.id, {
                      nameZh: metaNameZhDraft.trim(),
                      nameJa: metaNameJaDraft.trim(),
                      description: metaDescDraft.trim(),
                      hours: metaHoursDraft.trim()
                    });
                    setEditingCustomMeta(false);
                    flashMsg('已保存名称与简介并同步云端！');
                  } catch (err) {
                    flashMsg(err instanceof Error ? err.message : '保存失败');
                  } finally {
                    setSavingMeta(false);
                  }
                }}
                className="px-3 py-1 rounded-lg bg-indigo-600 hover:bg-indigo-700 text-white text-[11px] font-bold cursor-pointer disabled:opacity-60"
              >
                {savingMeta ? '保存中…' : '保存'}
              </button>
            </div>
          </div>
        )}

        {/* Admin / Collaborator Coordinate Fine-Tuning Panel */}
        {editingCoord && isAdmin && (
          <div className="space-y-2 bg-emerald-50/75 p-3 rounded-xl border border-emerald-200/80">
            <div className="flex items-center justify-between gap-1.5 flex-wrap">
              <span className="text-[11px] font-bold text-emerald-900">
                微调点位坐标（全站同步）
              </span>
              <div className="flex items-center gap-1">
                <button
                  type="button"
                  disabled={googleCalibrating}
                  onClick={async () => {
                    setGoogleCalibrating(true);
                    try {
                      const place = await calibratePlaceWithGoogle(
                        spot.nameJa || spot.nameZh,
                        spot.regionId === 'kanazawa' ? '金沢' : ''
                      );
                      onDraftCoordChange({ lat: place.lat, lng: place.lng });
                      setCoordInput(`${place.lat.toFixed(6)}, ${place.lng.toFixed(6)}`);
                      flashMsg(`Google 校准命中：${place.displayName || spot.nameJa}`);
                    } catch (err) {
                      flashMsg(err instanceof Error ? err.message : 'Google 校准失败');
                    } finally {
                      setGoogleCalibrating(false);
                    }
                  }}
                  className="px-2 py-0.5 rounded-md text-[10px] font-semibold inline-flex items-center gap-1 cursor-pointer bg-rose-600 hover:bg-rose-700 disabled:opacity-60 text-white transition-colors"
                >
                  {googleCalibrating ? (
                    <Loader2 className="w-3 h-3 animate-spin" />
                  ) : (
                    <MapPin className="w-3 h-3" />
                  )}
                  <span>{t.googleAutoCalibrate}</span>
                </button>
                <button
                  type="button"
                  onClick={() => onToggleCoordPickMode(!coordPickMode)}
                  className={`px-2 py-0.5 rounded-md text-[10px] font-semibold inline-flex items-center gap-1 cursor-pointer transition-colors ${
                    coordPickMode
                      ? 'bg-emerald-600 text-white shadow-xs'
                      : 'bg-white hover:bg-emerald-100 text-emerald-700 border border-emerald-200'
                  }`}
                >
                  <Crosshair className="w-3 h-3" />
                  <span>{coordPickMode ? t.mapPickingBtn : t.mapPickBtn}</span>
                </button>
              </div>
            </div>

            <input
              type="text"
              value={coordInput}
              onChange={(e) => {
                const val = e.target.value;
                setCoordInput(val);
                const parsed = parseCoordsInput(val);
                if (parsed) {
                  onDraftCoordChange(parsed);
                }
              }}
              placeholder="粘贴谷歌地图经纬度或链接（如 36.57808, 136.64782）"
              className="w-full h-8 px-2.5 rounded-lg bg-white border border-emerald-200 text-xs font-mono text-slate-800 outline-none focus:border-emerald-500"
            />

            <div className="text-[10px] text-emerald-700/90 leading-relaxed">
              支持直接点击地图落点（绿点预览），或从 Google 地图右键复制经纬度 / 粘贴谷歌地图网址自动解析。
            </div>

            <div className="flex items-center justify-between gap-1.5 pt-0.5">
              {hasCoordOverride ? (
                <button
                  type="button"
                  disabled={savingCoord}
                  onClick={async () => {
                    setSavingCoord(true);
                    try {
                      await onAdminResetCoord(spot.id);
                      setEditingCoord(false);
                      onToggleCoordPickMode(false);
                      onDraftCoordChange(null);
                      flashMsg('已恢复默认坐标');
                    } finally {
                      setSavingCoord(false);
                    }
                  }}
                  className="inline-flex items-center gap-1 px-2 py-1 rounded-lg bg-white hover:bg-slate-100 border border-slate-200 text-[10px] text-slate-600 font-medium cursor-pointer"
                >
                  <RotateCcw className="w-3 h-3" />
                  <span>恢复默认</span>
                </button>
              ) : (
                <span />
              )}

              <div className="flex items-center gap-1.5">
                <button
                  type="button"
                  onClick={() => {
                    setEditingCoord(false);
                    onToggleCoordPickMode(false);
                    onDraftCoordChange(null);
                  }}
                  className="px-2.5 py-1 rounded-lg bg-white border border-slate-200 text-[11px] text-slate-600 cursor-pointer"
                >
                  取消
                </button>
                <button
                  type="button"
                  disabled={savingCoord}
                  onClick={async () => {
                    const parsed = draftCoord ?? parseCoordsInput(coordInput);
                    if (!parsed) {
                      flashMsg('请输入有效经纬度，或在地图上点选位置');
                      return;
                    }
                    setSavingCoord(true);
                    try {
                      await onAdminSaveCoord(spot.id, parsed.lat, parsed.lng);
                      setEditingCoord(false);
                      onToggleCoordPickMode(false);
                      onDraftCoordChange(null);
                      flashMsg('新坐标已全站保存生效！');
                    } catch (err) {
                      flashMsg(err instanceof Error ? err.message : '保存坐标失败');
                    } finally {
                      setSavingCoord(false);
                    }
                  }}
                  className="px-3 py-1 rounded-lg bg-emerald-600 hover:bg-emerald-700 text-white text-[11px] font-semibold cursor-pointer"
                >
                  {savingCoord ? '保存中…' : '保存新坐标'}
                </button>
              </div>
            </div>
          </div>
        )}

        {/* Interactive Thumbnail Crop/Focus Adjuster (live preview in card header!) */}
        {editingFocus && isAdmin && activeMedia && (
          <div className="space-y-2.5 bg-rose-50/70 p-3 rounded-xl border border-rose-200/80">
            <div className="flex items-center justify-between">
              <span className="text-[11px] font-bold text-rose-800">
                调整第 {safeIdx + 1} 张图的截取位置（实时预览上方）
              </span>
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
                  if (!activeMedia) return;
                  setSavingFocus(true);
                  try {
                    await onAdminSaveFocus(spot.id, safeIdx, `${focusX}% ${focusY}%`);
                    setEditingFocus(false);
                    flashMsg('缩略图取景位置已全站保存！');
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
                  <span>拖拽单张或多张图片到本卡片，或点击批量选择</span>
                </span>
                <span className="text-[10px] font-normal text-rose-500">
                  也支持 Ctrl+V 粘贴截图追加至该点位图集（全站生效）
                </span>
                <input
                  type="file"
                  multiple
                  accept="image/jpeg,image/png,image/webp,image/gif"
                  className="hidden"
                  onChange={(e) => {
                    const files = Array.from(e.target.files ?? []);
                    e.target.value = '';
                    if (files.length > 0) runAdminUpload(files);
                  }}
                />
              </label>
            )}
            <div className="flex items-center gap-1.5">
              <input
                type="url"
                value={imageDraft}
                onChange={(e) => setImageDraft(e.target.value)}
                placeholder={isAdmin ? '或粘贴新图片 URL（追加到图集）…' : '粘贴卡面/准备莲剧集截图 URL…'}
                className="flex-1 bg-white text-xs px-2 py-1 rounded-lg border border-slate-200 outline-none"
              />
              <button
                type="button"
                onClick={async () => {
                  const trimmed = imageDraft.trim();
                  if (!trimmed) return;
                  if (isAdmin) {
                    const prevCount = hasAdminGallery ? gallery.length : 0;
                    await onAdminAddImageUrl(spot.id, trimmed);
                    setImageDraft('');
                    setEditingImage(false);
                    setActiveIdx(prevCount);
                    flashMsg('已追加图片链接到全站图集！');
                  } else {
                    onSetCustomImage(spot.id, trimmed);
                    setEditingImage(false);
                  }
                }}
                className="px-2.5 py-1 rounded-lg bg-slate-800 text-white text-[11px] font-semibold cursor-pointer"
              >
                {isAdmin ? '追加' : '保存'}
              </button>
            </div>
          </div>
        )}
      </div>

      {/* Bottom Action Bar */}
      <div className="p-3.5 sm:p-3 bg-white sm:bg-slate-50/90 border-t border-slate-100 sm:border-slate-200/80 flex items-center gap-2.5 sm:gap-2 shrink-0">
        <button
          type="button"
          onClick={() => onToggleChecked(spot.id)}
          className={`flex-1 h-11 sm:h-9 rounded-full sm:rounded-xl text-xs font-bold sm:font-semibold inline-flex items-center justify-center gap-1.5 border active:scale-[0.98] transition-[background-color,border-color,transform] cursor-pointer ${
            isChecked
              ? 'bg-emerald-50 text-emerald-700 border-emerald-200 hover:bg-emerald-100'
              : 'bg-[#F6F5F2] sm:bg-white text-slate-800 sm:text-slate-700 border-slate-200/80 hover:bg-slate-100'
          }`}
        >
          {isChecked ? (
            <>
              <CheckCircle2 className="w-4 h-4 text-emerald-600" />
              <span>{t.checkedIn}</span>
            </>
          ) : (
            <>
              <Circle className="w-4 h-4 text-slate-400" />
              <span>{t.markCheckIn}</span>
            </>
          )}
        </button>

        <a
          href={googleMapsUrl}
          target="_blank"
          rel="noopener noreferrer"
          className="flex-[1.35] h-11 sm:h-9 rounded-full sm:rounded-xl bg-rose-600 hover:bg-rose-700 active:scale-[0.98] text-white text-xs font-bold sm:font-semibold inline-flex items-center justify-center gap-1.5 shadow-sm transition-[background-color,transform]"
        >
          <ExternalLink className="w-3.5 h-3.5" />
          <span>{t.googleMapsNav}</span>
        </a>
      </div>
    </div>
  );
}
