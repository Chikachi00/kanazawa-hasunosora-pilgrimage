import { useMemo, useState } from 'react';
import {
  X,
  Search,
  Upload,
  Link as LinkIcon,
  RotateCcw,
  MapPin,
  Loader2,
  CheckCircle2,
  ShieldCheck
} from 'lucide-react';
import type { CategoryConfig, SourceTagId, Spot } from '../types';
import type { SpotMediaOverride } from '../lib/supabase';

interface AdminMediaModalProps {
  spots: Spot[];
  categories: CategoryConfig[];
  globalOverrides: Record<string, SpotMediaOverride>;
  onUploadFiles: (spotId: string, files: File[]) => Promise<void>;
  onSaveUrl: (spotId: string, url: string) => Promise<void>;
  onResetOverride: (spotId: string) => Promise<void>;
  onJumpToSpot: (spot: Spot) => void;
  onClose: () => void;
}

export function AdminMediaModal({
  spots,
  categories,
  globalOverrides,
  onUploadFiles,
  onSaveUrl,
  onResetOverride,
  onJumpToSpot,
  onClose
}: AdminMediaModalProps) {
  const [query, setQuery] = useState('');
  const [filterMode, setFilterMode] = useState<'all' | 'overridden' | 'default'>('all');
  const [categoryFilter, setCategoryFilter] = useState<SourceTagId | 'all'>('all');
  const [busySpotId, setBusySpotId] = useState<string | null>(null);
  const [dragOverSpotId, setDragOverSpotId] = useState<string | null>(null);
  const [urlDrafts, setUrlDrafts] = useState<Record<string, string>>({});
  const [editingUrlId, setEditingUrlId] = useState<string | null>(null);
  const [feedback, setFeedback] = useState<{ type: 'ok' | 'err'; text: string } | null>(null);

  const categoryMap = useMemo(() => new Map(categories.map((c) => [c.id, c])), [categories]);
  const overriddenCount = Object.keys(globalOverrides).length;

  const filtered = useMemo(() => {
    const q = query.trim().toLowerCase();
    return spots.filter((s) => {
      const hasOverride = Boolean(globalOverrides[s.id]);
      if (filterMode === 'overridden' && !hasOverride) return false;
      if (filterMode === 'default' && hasOverride) return false;
      if (categoryFilter !== 'all' && s.sourceTag !== categoryFilter) return false;
      if (!q) return true;
      return (
        s.nameJa.toLowerCase().includes(q) ||
        s.nameZh.toLowerCase().includes(q) ||
        s.description.toLowerCase().includes(q)
      );
    });
  }, [spots, globalOverrides, filterMode, categoryFilter, query]);

  const handleFilesChange = async (spotId: string, files: File[]) => {
    const valid = files.filter((f) => f.type.startsWith('image/'));
    if (valid.length === 0) return;
    setBusySpotId(spotId);
    setFeedback(null);
    try {
      await onUploadFiles(spotId, valid);
      setFeedback({
        type: 'ok',
        text:
          valid.length > 1
            ? `已批量上传 ${valid.length} 张图片并追加至全站图集！`
            : '图片已上传至云端图床并对全站生效！'
      });
    } catch (err) {
      setFeedback({
        type: 'err',
        text: err instanceof Error ? err.message : '上传失败，请检查管理员权限'
      });
    } finally {
      setBusySpotId(null);
    }
  };

  const handleSaveUrl = async (spotId: string) => {
    const url = (urlDrafts[spotId] || '').trim();
    if (!url) return;
    setBusySpotId(spotId);
    setFeedback(null);
    try {
      await onSaveUrl(spotId, url);
      setEditingUrlId(null);
      setFeedback({ type: 'ok', text: '全站出处图链接已保存！' });
    } catch (err) {
      setFeedback({
        type: 'err',
        text: err instanceof Error ? err.message : '保存失败'
      });
    } finally {
      setBusySpotId(null);
    }
  };

  const handleReset = async (spotId: string) => {
    setBusySpotId(spotId);
    setFeedback(null);
    try {
      await onResetOverride(spotId);
      setFeedback({ type: 'ok', text: '已恢复默认缩略图' });
    } catch (err) {
      setFeedback({
        type: 'err',
        text: err instanceof Error ? err.message : '恢复失败'
      });
    } finally {
      setBusySpotId(null);
    }
  };

  return (
    <div
      role="dialog"
      aria-label="管理员全站图库管理"
      className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/45 backdrop-blur-[2px] p-3 sm:p-6"
      onClick={onClose}
    >
      <div
        className="animate-panel-enter w-full max-w-[820px] h-[86vh] flex flex-col bg-white rounded-2xl shadow-2xl border border-slate-200 overflow-hidden"
        onClick={(e) => e.stopPropagation()}
      >
        {/* Header */}
        <div className="flex items-center justify-between px-5 py-3.5 border-b border-slate-100 shrink-0">
          <div className="flex items-center gap-2">
            <ShieldCheck className="w-5 h-5 text-rose-600" />
            <div>
              <h2 className="text-sm font-bold text-slate-900">管理员 · 全站巡礼图库管理</h2>
              <p className="text-[11px] text-slate-500">
                支持从桌面一次拖拽单张或多张图片到任意点位行追加进图集，立即对全站生效
              </p>
            </div>
          </div>
          <button
            type="button"
            onClick={onClose}
            aria-label="关闭图库管理"
            className="w-8 h-8 rounded-full hover:bg-slate-100 flex items-center justify-center text-slate-500 cursor-pointer"
          >
            <X className="w-4 h-4" />
          </button>
        </div>

        {/* Filters */}
        <div className="px-5 py-3 bg-slate-50/80 border-b border-slate-100 space-y-2.5 shrink-0">
          <div className="flex flex-col sm:flex-row gap-2">
            <div className="flex-1 flex items-center bg-white rounded-xl border border-slate-200 px-3 h-9">
              <Search className="w-4 h-4 text-slate-400 mr-2 shrink-0" />
              <input
                type="text"
                value={query}
                onChange={(e) => setQuery(e.target.value)}
                placeholder="搜索点位名、日语名、准备莲期数或卡面名…"
                className="w-full bg-transparent text-xs text-slate-800 outline-none"
              />
            </div>

            <div className="flex items-center gap-1 bg-slate-200/70 p-1 rounded-xl shrink-0">
              {(
                [
                  ['all', `全部 (${spots.length})`],
                  ['overridden', `已传全站图 (${overriddenCount})`],
                  ['default', `未替换 (${spots.length - overriddenCount})`]
                ] as const
              ).map(([key, label]) => (
                <button
                  key={key}
                  type="button"
                  onClick={() => setFilterMode(key)}
                  className={`px-2.5 py-1 rounded-lg text-[11px] font-semibold cursor-pointer transition-colors ${
                    filterMode === key
                      ? 'bg-white text-slate-900 shadow-xs'
                      : 'text-slate-600 hover:text-slate-900'
                  }`}
                >
                  {label}
                </button>
              ))}
            </div>
          </div>

          <div className="flex items-center gap-1.5 overflow-x-auto no-scrollbar">
            <button
              type="button"
              onClick={() => setCategoryFilter('all')}
              className={`shrink-0 px-2.5 py-1 rounded-full text-[11px] font-semibold cursor-pointer ${
                categoryFilter === 'all'
                  ? 'bg-slate-900 text-white'
                  : 'bg-white border border-slate-200 text-slate-600'
              }`}
            >
              全部分类
            </button>
            {categories.map((cat) => (
              <button
                key={cat.id}
                type="button"
                onClick={() => setCategoryFilter(cat.id)}
                className={`shrink-0 px-2.5 py-1 rounded-full text-[11px] font-semibold cursor-pointer border ${
                  categoryFilter === cat.id
                    ? 'text-white border-transparent'
                    : 'bg-white text-slate-700 border-slate-200'
                }`}
                style={categoryFilter === cat.id ? { backgroundColor: cat.color } : undefined}
              >
                {cat.short} · {cat.label}
              </button>
            ))}
          </div>

          {feedback && (
            <div
              className={`rounded-lg px-3 py-1.5 text-xs font-medium flex items-center gap-1.5 ${
                feedback.type === 'ok'
                  ? 'bg-emerald-50 text-emerald-700 border border-emerald-200'
                  : 'bg-rose-50 text-rose-700 border border-rose-200'
              }`}
            >
              {feedback.type === 'ok' && <CheckCircle2 className="w-3.5 h-3.5" />}
              <span>{feedback.text}</span>
            </div>
          )}
        </div>

        {/* Spot List */}
        <div className="flex-1 overflow-y-auto p-4 space-y-2.5">
          {filtered.map((spot) => {
            const cat = categoryMap.get(spot.sourceTag);
            const override = globalOverrides[spot.id];
            const hasOverride = Boolean(override);
            const galleryCount = override?.gallery?.length ?? 0;
            const isBusy = busySpotId === spot.id;
            const isDragOver = dragOverSpotId === spot.id;
            const isEditingUrl = editingUrlId === spot.id;

            return (
              <div
                key={spot.id}
                onDragOver={(e) => {
                  e.preventDefault();
                  e.dataTransfer.dropEffect = 'copy';
                  if (dragOverSpotId !== spot.id) setDragOverSpotId(spot.id);
                }}
                onDragLeave={(e) => {
                  if (!e.currentTarget.contains(e.relatedTarget as Node | null)) {
                    setDragOverSpotId((prev) => (prev === spot.id ? null : prev));
                  }
                }}
                onDrop={(e) => {
                  e.preventDefault();
                  setDragOverSpotId(null);
                  const files = Array.from(e.dataTransfer.files).filter((f) =>
                    f.type.startsWith('image/')
                  );
                  if (files.length > 0) handleFilesChange(spot.id, files);
                }}
                className={`relative flex flex-col sm:flex-row sm:items-center gap-3 p-3 rounded-xl transition-all ${
                  isDragOver
                    ? 'bg-rose-50/90 border-2 border-dashed border-rose-500 ring-2 ring-rose-500/20'
                    : 'bg-white border border-slate-200/80 hover:border-slate-300'
                }`}
              >
                {isDragOver && (
                  <div className="pointer-events-none absolute inset-0 z-10 rounded-xl bg-rose-50/85 backdrop-blur-[1px] flex items-center justify-center text-xs font-bold text-rose-600">
                    松开鼠标，立即上传为「{spot.nameZh || spot.nameJa}」全站出处图
                  </div>
                )}
                {/* Thumbnail Preview */}
                <div
                  className="relative w-full sm:w-28 h-20 rounded-lg overflow-hidden shrink-0 border border-slate-200"
                  style={{ backgroundColor: cat?.placeholderColor ?? '#8C706B' }}
                >
                  {spot.image && (
                    <img
                      src={spot.image}
                      alt={spot.nameZh || spot.nameJa}
                      loading="lazy"
                      referrerPolicy="no-referrer"
                      style={{ objectPosition: spot.imageFocus || '50% 50%' }}
                      className="w-full h-full object-cover"
                    />
                  )}
                  <span
                    className="absolute top-1 left-1 px-1.5 py-0.5 rounded text-[9px] font-bold text-white"
                    style={{ backgroundColor: cat?.color ?? '#E11D48' }}
                  >
                    {cat?.short}
                  </span>
                  {hasOverride && (
                    <span className="absolute bottom-1 right-1 px-1.5 py-0.5 rounded bg-emerald-600/90 text-[9px] font-bold text-white">
                      {galleryCount > 1 ? `${galleryCount} 张图` : '全站图'}
                    </span>
                  )}
                </div>

                {/* Info */}
                <div className="flex-1 min-w-0 space-y-1">
                  <div className="flex items-center gap-2">
                    <span className="text-xs font-bold text-slate-900 truncate">
                      {spot.nameZh || spot.nameJa}
                    </span>
                    <button
                      type="button"
                      onClick={() => {
                        onJumpToSpot(spot);
                        onClose();
                      }}
                      title="在地图上定位"
                      className="text-slate-400 hover:text-rose-600 cursor-pointer shrink-0"
                    >
                      <MapPin className="w-3.5 h-3.5" />
                    </button>
                  </div>
                  <div className="text-[11px] text-slate-500 truncate">{spot.nameJa}</div>
                  <div className="text-[11px] text-slate-400 line-clamp-1">{spot.description}</div>

                  {isEditingUrl && (
                    <div className="flex items-center gap-1.5 pt-1">
                      <input
                        type="url"
                        value={urlDrafts[spot.id] ?? spot.image ?? ''}
                        onChange={(e) =>
                          setUrlDrafts((prev) => ({ ...prev, [spot.id]: e.target.value }))
                        }
                        placeholder="粘贴图片 URL…"
                        className="flex-1 h-7 px-2 rounded-lg bg-slate-50 border border-slate-200 text-xs outline-none"
                      />
                      <button
                        type="button"
                        disabled={isBusy}
                        onClick={() => handleSaveUrl(spot.id)}
                        className="h-7 px-2.5 rounded-lg bg-slate-900 text-white text-[11px] font-semibold cursor-pointer"
                      >
                        保存
                      </button>
                    </div>
                  )}
                </div>

                {/* Actions */}
                <div className="flex items-center gap-1.5 shrink-0">
                  <label
                    className={`h-8 px-2.5 rounded-lg bg-rose-600 hover:bg-rose-700 text-white text-[11px] font-semibold inline-flex items-center gap-1 cursor-pointer transition-colors ${
                      isBusy ? 'opacity-60 pointer-events-none' : ''
                    }`}
                  >
                    {isBusy ? (
                      <Loader2 className="w-3.5 h-3.5 animate-spin" />
                    ) : (
                      <Upload className="w-3.5 h-3.5" />
                    )}
                    <span>{hasOverride ? '追加传图' : '本地传图'}</span>
                    <input
                      type="file"
                      multiple
                      accept="image/jpeg,image/png,image/webp,image/gif"
                      className="hidden"
                      onChange={(e) => {
                        const files = Array.from(e.target.files ?? []);
                        e.target.value = '';
                        handleFilesChange(spot.id, files);
                      }}
                    />
                  </label>

                  <button
                    type="button"
                    onClick={() => {
                      setEditingUrlId(isEditingUrl ? null : spot.id);
                      setUrlDrafts((prev) => ({
                        ...prev,
                        [spot.id]: prev[spot.id] ?? spot.image ?? ''
                      }));
                    }}
                    className="h-8 px-2.5 rounded-lg bg-slate-100 hover:bg-slate-200 text-slate-700 text-[11px] font-semibold inline-flex items-center gap-1 cursor-pointer"
                  >
                    <LinkIcon className="w-3 h-3" />
                    <span>图链</span>
                  </button>

                  {hasOverride && (
                    <button
                      type="button"
                      disabled={isBusy}
                      onClick={() => handleReset(spot.id)}
                      title="恢复默认缩略图"
                      className="h-8 w-8 rounded-lg bg-white hover:bg-slate-100 border border-slate-200 text-slate-500 flex items-center justify-center cursor-pointer"
                    >
                      <RotateCcw className="w-3.5 h-3.5" />
                    </button>
                  )}
                </div>
              </div>
            );
          })}
        </div>
      </div>
    </div>
  );
}
