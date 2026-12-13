import { useEffect } from 'react';
import { X, ExternalLink } from 'lucide-react';

interface ImageLightboxProps {
  src: string;
  title: string;
  subtitle?: string;
  onClose: () => void;
}

export function ImageLightbox({ src, title, subtitle, onClose }: ImageLightboxProps) {
  useEffect(() => {
    const onKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'Escape') onClose();
    };
    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  }, [onClose]);

  return (
    <div
      role="dialog"
      aria-label={`完整图片：${title}`}
      onClick={onClose}
      className="fixed inset-0 z-[60] bg-slate-950/88 backdrop-blur-sm flex flex-col items-center justify-center p-4 sm:p-8"
    >
      {/* Top toolbar */}
      <div
        className="w-full max-w-5xl flex items-center justify-between gap-4 pb-3 text-white"
        onClick={(e) => e.stopPropagation()}
      >
        <div className="min-w-0">
          <div className="text-sm font-bold truncate">{title}</div>
          {subtitle && <div className="text-xs text-slate-300 truncate">{subtitle}</div>}
        </div>
        <div className="flex items-center gap-2 shrink-0">
          <a
            href={src}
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

      {/* Uncropped full image */}
      <div
        className="animate-panel-enter flex-1 min-h-0 w-full flex items-center justify-center"
        onClick={onClose}
      >
        <img
          src={src}
          alt={title}
          referrerPolicy="no-referrer"
          onClick={(e) => e.stopPropagation()}
          className="max-w-full max-h-[82vh] object-contain rounded-xl shadow-2xl select-none"
        />
      </div>
    </div>
  );
}
