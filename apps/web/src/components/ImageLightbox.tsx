import { useEffect, useRef, useState } from 'react';
import {
  X,
  ExternalLink,
  ChevronLeft,
  ChevronRight,
  MoreHorizontal,
  Heart,
  Download
} from 'lucide-react';
import type { SpotMediaItem } from '../types';
import { useI18n } from '../i18n/LocaleContext';
import { getMobileStrings } from './mobile/mobileStrings';

interface ImageLightboxProps {
  images: SpotMediaItem[];
  initialIndex?: number;
  title: string;
  subtitle?: string;
  isFavorite?: boolean;
  onToggleFavorite?: () => void;
  onClose: () => void;
}

export function ImageLightbox({
  images,
  initialIndex = 0,
  title,
  subtitle,
  isFavorite = false,
  onToggleFavorite,
  onClose
}: ImageLightboxProps) {
  const { locale } = useI18n();
  const ms = getMobileStrings(locale);

  const [index, setIndex] = useState(() =>
    Math.min(Math.max(0, initialIndex), Math.max(0, images.length - 1))
  );
  const [actionSheetOpen, setActionSheetOpen] = useState(false);
  const [downloading, setDownloading] = useState(false);
  const longPressTimerRef = useRef<number | null>(null);

  const total = images.length;
  const current = images[index] ?? images[0];

  const goPrev = () => setIndex((i) => (i - 1 + total) % total);
  const goNext = () => setIndex((i) => (i + 1) % total);

  useEffect(() => {
    const onKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'Escape') {
        if (actionSheetOpen) setActionSheetOpen(false);
        else onClose();
      }
      if (total > 1 && e.key === 'ArrowLeft') goPrev();
      if (total > 1 && e.key === 'ArrowRight') goNext();
    };
    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [onClose, total, actionSheetOpen]);

  const clearLongPress = () => {
    if (longPressTimerRef.current !== null) {
      window.clearTimeout(longPressTimerRef.current);
      longPressTimerRef.current = null;
    }
  };

  const handleTouchStartImg = () => {
    clearLongPress();
    longPressTimerRef.current = window.setTimeout(() => {
      setActionSheetOpen(true);
    }, 480);
  };

  const handleSaveOriginal = async () => {
    if (!current) return;
    setDownloading(true);
    try {
      const res = await fetch(current.url, { mode: 'cors' });
      if (!res.ok) throw new Error('fetch failed');
      const blob = await res.blob();
      const url = URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = `${title.replace(/[\\/:*?"<>|]/g, '_')}_${index + 1}.jpg`;
      document.body.appendChild(a);
      a.click();
      a.remove();
      URL.revokeObjectURL(url);
    } catch {
      window.open(current.url, '_blank', 'noopener,noreferrer');
    } finally {
      setDownloading(false);
      setActionSheetOpen(false);
    }
  };

  if (!current) return null;

  return (
    <div
      role="dialog"
      aria-label={`完整图片：${title}`}
      onClick={onClose}
      className="fixed inset-0 z-[60] bg-black sm:bg-slate-950/90 sm:backdrop-blur-sm flex flex-col items-center justify-center p-0 sm:p-6"
      style={{
        paddingTop: 'env(safe-area-inset-top, 0px)',
        paddingBottom: 'env(safe-area-inset-bottom, 0px)'
      }}
    >
      {/* Mobile Edge-to-Edge Top Controls (Top-Left ×, Top-Right ···) */}
      <div
        className="sm:hidden w-full flex items-center justify-between px-4 pt-3 pb-2 text-white shrink-0"
        onClick={(e) => e.stopPropagation()}
      >
        <button
          type="button"
          onClick={onClose}
          aria-label="关闭大图预览"
          className="w-10 h-10 rounded-full bg-white/15 active:bg-white/25 text-white flex items-center justify-center cursor-pointer"
        >
          <X className="w-5 h-5" />
        </button>

        {total > 1 && (
          <span className="px-2.5 py-1 rounded-full bg-white/15 text-xs font-mono">
            {index + 1} / {total}
          </span>
        )}

        <button
          type="button"
          onClick={() => setActionSheetOpen(true)}
          aria-label="更多操作"
          className="w-10 h-10 rounded-full bg-white/15 active:bg-white/25 text-white flex items-center justify-center cursor-pointer"
        >
          <MoreHorizontal className="w-5 h-5" />
        </button>
      </div>

      {/* Desktop Top Toolbar */}
      <div
        className="hidden sm:flex w-full max-w-5xl items-center justify-between gap-4 pb-3 text-white"
        onClick={(e) => e.stopPropagation()}
      >
        <div className="min-w-0">
          <div className="flex items-center gap-2">
            <span className="text-sm font-bold truncate">{title}</span>
            {total > 1 && (
              <span className="px-2 py-0.5 rounded-full bg-white/15 text-[11px] font-mono shrink-0">
                {index + 1} / {total}
              </span>
            )}
          </div>
          {subtitle && <div className="text-xs text-slate-300 truncate">{subtitle}</div>}
        </div>
        <div className="flex items-center gap-2 shrink-0">
          <a
            href={current.url}
            target="_blank"
            rel="noopener noreferrer"
            className="h-8 px-3 rounded-lg bg-white/15 hover:bg-white/25 text-white text-xs font-medium inline-flex items-center gap-1.5 transition-colors"
          >
            <ExternalLink className="w-3.5 h-3.5" />
            <span>原图</span>
          </a>
          <button
            type="button"
            onClick={onClose}
            aria-label="关闭大图预览"
            className="w-8 h-8 rounded-full bg-white/15 hover:bg-white/25 text-white flex items-center justify-center cursor-pointer transition-colors"
          >
            <X className="w-4 h-4" />
          </button>
        </div>
      </div>

      {/* Main uncropped image with prev/next arrows */}
      <div
        className="relative flex-1 min-h-0 w-full max-w-6xl flex items-center justify-center px-2 sm:px-0"
        onClick={onClose}
      >
        {total > 1 && (
          <button
            type="button"
            aria-label="上一张"
            onClick={(e) => {
              e.stopPropagation();
              goPrev();
            }}
            className="absolute left-2 sm:left-3 z-10 w-10 h-10 rounded-full bg-white/15 hover:bg-white/30 text-white flex items-center justify-center cursor-pointer transition-colors"
          >
            <ChevronLeft className="w-6 h-6" />
          </button>
        )}

        <img
          key={current.url}
          src={current.url}
          alt={title}
          referrerPolicy="no-referrer"
          onClick={(e) => e.stopPropagation()}
          onTouchStart={handleTouchStartImg}
          onTouchEnd={clearLongPress}
          onTouchMove={clearLongPress}
          onContextMenu={(e) => {
            if (window.innerWidth < 640) {
              e.preventDefault();
              setActionSheetOpen(true);
            }
          }}
          className="animate-panel-enter max-w-full max-h-[76dvh] object-contain sm:rounded-xl shadow-2xl select-none"
        />

        {total > 1 && (
          <button
            type="button"
            aria-label="下一张"
            onClick={(e) => {
              e.stopPropagation();
              goNext();
            }}
            className="absolute right-2 sm:right-3 z-10 w-10 h-10 rounded-full bg-white/15 hover:bg-white/30 text-white flex items-center justify-center cursor-pointer transition-colors"
          >
            <ChevronRight className="w-6 h-6" />
          </button>
        )}
      </div>

      {/* Bottom thumbnail strip when multiple images exist */}
      {total > 1 && (
        <div
          className="pt-3 pb-3 sm:pb-0 px-3 flex items-center gap-2 overflow-x-auto no-scrollbar max-w-full"
          onClick={(e) => e.stopPropagation()}
        >
          {images.map((item, i) => (
            <button
              key={`${item.url}-${i}`}
              type="button"
              onClick={() => setIndex(i)}
              className={`relative shrink-0 w-16 h-11 rounded-lg overflow-hidden border-2 cursor-pointer transition-all ${
                i === index
                  ? 'border-rose-500 scale-105 opacity-100'
                  : 'border-white/25 opacity-55 hover:opacity-90'
              }`}
            >
              <img
                src={item.url}
                alt=""
                referrerPolicy="no-referrer"
                style={{ objectPosition: item.focus || '50% 50%' }}
                className="w-full h-full object-cover"
              />
            </button>
          ))}
        </div>
      )}

      {/* Mobile Pure-White Bottom Action Sheet (Kotlin replica: Favorite + Save HD Image) */}
      {actionSheetOpen && (
        <div
          onClick={(e) => {
            e.stopPropagation();
            setActionSheetOpen(false);
          }}
          className="fixed inset-0 z-[70] bg-black/45 flex items-end justify-center"
        >
          <div
            onClick={(e) => e.stopPropagation()}
            className="animate-sheet-up w-full max-w-lg bg-white rounded-t-3xl px-4 pt-2.5 shadow-2xl"
            style={{
              paddingBottom: 'calc(18px + env(safe-area-inset-bottom, 0px))'
            }}
          >
            <div className="w-9 h-1 rounded-full bg-slate-300 mx-auto mb-3" />

            <div className="space-y-1">
              {onToggleFavorite && (
                <button
                  type="button"
                  onClick={() => {
                    onToggleFavorite();
                    setActionSheetOpen(false);
                  }}
                  className="w-full flex items-center justify-between px-3 py-3 rounded-2xl active:bg-slate-100 transition cursor-pointer"
                >
                  <span className="flex items-center gap-3">
                    <span className="w-9 h-9 rounded-xl bg-slate-100 flex items-center justify-center text-rose-600">
                      <Heart
                        className="w-[18px] h-[18px]"
                        fill={isFavorite ? 'currentColor' : 'none'}
                      />
                    </span>
                    <span className="text-sm font-semibold text-slate-900">
                      {isFavorite ? ms.unfavoriteAction : ms.favoriteAction}
                    </span>
                  </span>
                  <ChevronRight className="w-4 h-4 text-slate-400" />
                </button>
              )}

              <button
                type="button"
                disabled={downloading}
                onClick={handleSaveOriginal}
                className="w-full flex items-center justify-between px-3 py-3 rounded-2xl active:bg-slate-100 transition cursor-pointer disabled:opacity-60"
              >
                <span className="flex items-center gap-3">
                  <span className="w-9 h-9 rounded-xl bg-slate-100 flex items-center justify-center text-slate-800">
                    <Download className="w-[18px] h-[18px]" />
                  </span>
                  <span className="text-sm font-semibold text-slate-900">
                    {downloading ? ms.downloadingImage : ms.saveOriginalImage}
                  </span>
                </span>
                <ChevronRight className="w-4 h-4 text-slate-400" />
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
