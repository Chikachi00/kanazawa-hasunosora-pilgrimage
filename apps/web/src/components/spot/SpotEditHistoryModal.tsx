import { History, X } from 'lucide-react';
import type { SpotEditLogRow } from '../../lib/supabase';
import type { Locale } from '../../i18n/translations';
import { getSpotTitle } from '../../i18n/translations';
import type { Spot } from '../../types';

interface SpotEditHistoryModalProps {
  spot: Spot;
  locale: Locale;
  title: string;
  loadingLabel: string;
  emptyLabel: string;
  loading: boolean;
  logs: SpotEditLogRow[];
  onClose: () => void;
}

export function SpotEditHistoryModal({
  spot,
  locale,
  title,
  loadingLabel,
  emptyLabel,
  loading,
  logs,
  onClose
}: SpotEditHistoryModalProps) {
  return (
    <div
      className="absolute inset-0 z-40 bg-white flex flex-col"
      onClick={(e) => e.stopPropagation()}
    >
      <div className="flex items-center justify-between px-4 py-3 border-b border-slate-100 shrink-0">
        <div className="flex items-center gap-2 min-w-0">
          <History className="w-4 h-4 text-rose-600 shrink-0" />
          <div className="min-w-0">
            <div className="text-xs font-bold text-slate-900 truncate">{title}</div>
            <div className="text-[10.5px] text-slate-500 truncate">{getSpotTitle(spot, locale)}</div>
          </div>
        </div>
        <button
          type="button"
          onClick={onClose}
          className="w-7 h-7 rounded-full hover:bg-slate-100 text-slate-500 flex items-center justify-center cursor-pointer"
          aria-label="Close"
        >
          <X className="w-4 h-4" />
        </button>
      </div>
      <div className="flex-1 overflow-y-auto p-3.5 space-y-2">
        {loading ? (
          <div className="py-10 text-center text-xs text-slate-400">{loadingLabel}</div>
        ) : logs.length === 0 ? (
          <div className="py-10 text-center text-xs text-slate-400">{emptyLabel}</div>
        ) : (
          logs.map((log) => (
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
  );
}
