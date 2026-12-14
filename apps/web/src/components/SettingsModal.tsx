import { useEffect, useState } from 'react';
import { X, Globe, Layers, Download, Check, History, MapPin } from 'lucide-react';
import { BASEMAPS, type BasemapId } from '../constants/basemaps';
import { useI18n } from '../i18n/LocaleContext';
import { LOCALE_OPTIONS, type Locale, type LocalePref } from '../i18n/translations';
import { fetchRecentSpotEditLogs, type SpotEditLogRow } from '../lib/supabase';

interface SettingsModalProps {
  basemapId: BasemapId;
  onSelectBasemap: (id: BasemapId) => void;
  onExportCheckins: () => void;
  onJumpToSpotId?: (spotId: string) => void;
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
  onJumpToSpotId,
  onClose
}: SettingsModalProps) {
  const { pref, systemLocale, t, setPref } = useI18n();
  const [tab, setTab] = useState<'general' | 'logs'>('general');
  const [logs, setLogs] = useState<SpotEditLogRow[]>([]);
  const [loadingLogs, setLoadingLogs] = useState(false);

  useEffect(() => {
    if (tab !== 'logs') return;
    setLoadingLogs(true);
    fetchRecentSpotEditLogs(60)
      .then(setLogs)
      .catch(() => setLogs([]))
      .finally(() => setLoadingLogs(false));
  }, [tab]);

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
        {/* Header + Tab Switcher */}
        <div className="flex items-center justify-between gap-2 px-5 py-3.5 border-b border-slate-100">
          <div className="flex items-center bg-slate-100 p-0.5 rounded-xl border border-slate-200/70">
            <button
              type="button"
              onClick={() => setTab('general')}
              className={`px-2.5 py-1 rounded-lg text-xs font-semibold inline-flex items-center gap-1.5 cursor-pointer transition-colors ${
                tab === 'general' ? 'bg-white text-slate-900 shadow-xs' : 'text-slate-500 hover:text-slate-900'
              }`}
            >
              <Globe className="w-3.5 h-3.5 text-rose-600" />
              <span>{t.settingsTitle}</span>
            </button>
            <button
              type="button"
              onClick={() => setTab('logs')}
              className={`px-2.5 py-1 rounded-lg text-xs font-semibold inline-flex items-center gap-1.5 cursor-pointer transition-colors ${
                tab === 'logs' ? 'bg-white text-slate-900 shadow-xs' : 'text-slate-500 hover:text-slate-900'
              }`}
            >
              <History className="w-3.5 h-3.5 text-rose-600" />
              <span>修改日志</span>
            </button>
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

        {tab === 'logs' ? (
          <div className="p-4 max-h-[65vh] overflow-y-auto space-y-2">
            {loadingLogs ? (
              <div className="py-10 text-center text-xs text-slate-400">正在加载全站修改日志…</div>
            ) : logs.length === 0 ? (
              <div className="py-10 text-center text-xs text-slate-400">
                暂无云端修改日志（协作者上传/删除图片或校准坐标后会自动记录）
              </div>
            ) : (
              logs.map((log) => (
                <button
                  key={log.id}
                  type="button"
                  onClick={() => onJumpToSpotId?.(log.spot_id)}
                  className="w-full text-left rounded-xl bg-slate-50 hover:bg-rose-50/60 border border-slate-200/70 hover:border-rose-200 px-3 py-2.5 space-y-1 transition-colors cursor-pointer"
                >
                  <div className="flex items-center justify-between gap-2">
                    <span className="inline-flex items-center gap-1 text-xs font-bold text-slate-900 truncate">
                      <MapPin className="w-3 h-3 text-rose-600 shrink-0" />
                      <span className="truncate">{log.spot_name || log.spot_id}</span>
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
                  <div className="text-[11px] text-slate-600">
                    <span className="font-semibold text-rose-700">{log.actor_name || log.actor_email || '协作者'}</span>
                    <span> · {log.summary}</span>
                  </div>
                </button>
              ))
            )}
          </div>
        ) : (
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
        )}
      </div>
    </div>
  );
}
