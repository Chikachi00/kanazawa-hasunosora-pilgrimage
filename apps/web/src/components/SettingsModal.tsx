import { useEffect } from 'react';
import { X, Globe, Layers, Download, Check } from 'lucide-react';
import { BASEMAPS, type BasemapId } from '../constants/basemaps';
import { useI18n } from '../i18n/LocaleContext';
import { LOCALE_OPTIONS, type Locale, type LocalePref } from '../i18n/translations';

interface SettingsModalProps {
  basemapId: BasemapId;
  onSelectBasemap: (id: BasemapId) => void;
  onExportCheckins: () => void;
  onClose: () => void;
}

const SYSTEM_LOCALE_NAMES: Record<Locale, string> = {
  zh: '中文',
  ja: '日本語',
  en: 'English',
  ko: '한국어'
};

export function SettingsModal({
  basemapId,
  onSelectBasemap,
  onExportCheckins,
  onClose
}: SettingsModalProps) {
  const { pref, systemLocale, t, setPref } = useI18n();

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
      aria-label={t.settingsTitle}
      className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/35 backdrop-blur-[2px] p-4"
      onClick={onClose}
    >
      <div
        className="animate-panel-enter w-full max-w-[380px] bg-white rounded-2xl shadow-2xl border border-slate-200 overflow-hidden"
        onClick={(e) => e.stopPropagation()}
      >
        {/* Header */}
        <div className="flex items-center justify-between px-5 py-4 border-b border-slate-100">
          <div className="flex items-center gap-2">
            <Globe className="w-4 h-4 text-rose-600" />
            <h2 className="text-sm font-bold text-slate-900">{t.settingsTitle}</h2>
          </div>
          <button
            type="button"
            onClick={onClose}
            aria-label="Close"
            className="w-7 h-7 rounded-full hover:bg-slate-100 flex items-center justify-center text-slate-500 cursor-pointer"
          >
            <X className="w-4 h-4" />
          </button>
        </div>

        <div className="p-5 space-y-5">
          {/* Language Switcher */}
          <div className="space-y-2.5">
            <div>
              <div className="text-xs font-bold text-slate-900">{t.languageSection}</div>
              <div className="text-[11px] text-slate-500 mt-0.5">{t.languageHint}</div>
            </div>

            <div className="grid grid-cols-2 gap-1.5">
              {LOCALE_OPTIONS.map((opt) => {
                const isSelected = pref === opt.id;
                const label =
                  opt.id === 'auto'
                    ? t.followSystem(SYSTEM_LOCALE_NAMES[systemLocale])
                    : opt.native;

                return (
                  <button
                    key={opt.id}
                    type="button"
                    onClick={() => setPref(opt.id as LocalePref)}
                    className={`h-9 px-3 rounded-xl text-xs font-semibold flex items-center justify-between gap-1.5 cursor-pointer active:scale-[0.98] transition-[background-color,border-color,color,transform] duration-150 ${
                      opt.id === 'auto' ? 'col-span-2' : ''
                    } ${
                      isSelected
                        ? 'bg-rose-50 text-rose-700 border-2 border-rose-500 shadow-xs'
                        : 'bg-slate-50 hover:bg-slate-100 text-slate-700 border border-slate-200/80'
                    }`}
                  >
                    <span className="truncate">{label}</span>
                    {isSelected && <Check className="w-3.5 h-3.5 text-rose-600 shrink-0" />}
                  </button>
                );
              })}
            </div>
          </div>

          {/* Basemap Style */}
          <div className="space-y-2 pt-1 border-t border-slate-100">
            <div className="flex items-center gap-1.5 text-xs font-bold text-slate-900">
              <Layers className="w-3.5 h-3.5 text-slate-500" />
              <span>{t.basemapSection}</span>
            </div>
            <div className="grid grid-cols-2 gap-1.5">
              {BASEMAPS.map((bm) => {
                const active = basemapId === bm.id;
                return (
                  <button
                    key={bm.id}
                    type="button"
                    onClick={() => onSelectBasemap(bm.id)}
                    className={`h-8 px-2.5 rounded-xl text-[11px] font-semibold text-left truncate cursor-pointer transition-colors ${
                      active
                        ? 'bg-slate-900 text-white'
                        : 'bg-slate-50 hover:bg-slate-100 text-slate-700 border border-slate-200/70'
                    }`}
                  >
                    {t.basemaps[bm.id]}
                  </button>
                );
              })}
            </div>
          </div>

          {/* Export Check-ins */}
          <div className="pt-1 border-t border-slate-100">
            <button
              type="button"
              onClick={onExportCheckins}
              className="w-full h-9 px-3 rounded-xl bg-slate-50 hover:bg-slate-100 border border-slate-200/80 text-xs font-semibold text-slate-700 flex items-center justify-between cursor-pointer transition-colors"
            >
              <span className="inline-flex items-center gap-2">
                <Download className="w-3.5 h-3.5 text-slate-500" />
                <span>{t.exportProgress}</span>
              </span>
              <span className="text-[10px] text-slate-400 font-normal">{t.exportHint}</span>
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}
