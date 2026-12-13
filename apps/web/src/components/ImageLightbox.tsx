import { useEffect, useState } from 'react';
import { X, ExternalLink, ChevronLeft, ChevronRight } from 'lucide-react';
import type { SpotMediaItem } from '../types';

interface ImageLightboxProps {
  images: SpotMediaItem[];
  initialIndex?: number;
  title: string;
  subtitle?: string;
  onClose: () => void;
}

export function ImageLightbox({
  images,
  initialIndex = 0,
  title,
  subtitle,
  onClose
}: ImageLightboxProps) {
  const [index, setIndex] = useState(() =>
    Math.min(Math.max(0, initialIndex), Math.max(0, images.length - 1))
  );

  const total = images.length;
  const current = images[index] ?? images[0];

  const goPrev = () => setIndex((i) => (i - 1 + total) % total);
  const goNext = () => setIndex((i) => (i + 1) % total);

  useEffect(() => {
    const onKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'Escape') onClose();
      if (total > 1 && e.key === 'ArrowLeft') goPrev();
      if (total > 1 && e.key === 'ArrowRight') goNext();
    };
    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [onClose, total]);

  if (!current) return null;

  return (
    <div
      role="dialog"
      aria-label={`完整图片：${title}`}
      onClick={onClose}
      className="fixed inset-0 z-[60] bg-slate-950/90 backdrop-blur-sm flex flex-col items-center justify-center p-4 sm:p-6"
    >
      {/* Top toolbar */}
      <div
        className="w-full max-w-5xl flex items-center justify-between gap-4 pb-3 text-white"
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
        className="relative flex-1 min-h-0 w-full max-w-6xl flex items-center justify-center"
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
            className="absolute left-1 sm:left-3 z-10 w-10 h-10 rounded-full bg-white/15 hover:bg-white/30 text-white flex items-center justify-center cursor-pointer transition-colors"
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
          className="animate-panel-enter max-w-full max-h-[76vh] object-contain rounded-xl shadow-2xl select-none"
        />

        {total > 1 && (
          <button
            type="button"
            aria-label="下一张"
            onClick={(e) => {
              e.stopPropagation();
              goNext();
            }}
            className="absolute right-1 sm:right-3 z-10 w-10 h-10 rounded-full bg-white/15 hover:bg-white/30 text-white flex items-center justify-center cursor-pointer transition-colors"
          >
            <ChevronRight className="w-6 h-6" />
          </button>
        )}
      </div>

      {/* Bottom thumbnail strip when multiple images exist */}
      {total > 1 && (
        <div
          className="pt-3 flex items-center gap-2 overflow-x-auto no-scrollbar max-w-full"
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
    </div>
  );
}
