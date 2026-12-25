import { useEffect, useMemo, useRef, useState } from 'react';
import {
  X,
  Search,
  Upload,
  Link as LinkIcon,
  MapPin,
  Loader2,
  CheckCircle2,
  Users,
  UserPlus,
  Trash2,
  Images,
  Plus,
  ImageOff,
  Sparkles,
  ChevronRight
} from 'lucide-react';
import type { CategoryConfig, SourceTagId, Spot } from '../types';
import {
  addCollaborator,
  approveCollaboratorRequest,
  listAdminMembers,
  listCollaboratorRequests,
  rejectCollaboratorRequest,
  removeCollaborator,
  supabase,
  type AdminMember,
  type CollaboratorRequestRow,
  type SpotMediaOverride
} from '../lib/supabase';
import { useI18n } from '../i18n/LocaleContext';
import { getFeatureStrings } from '../i18n/featureStrings';
import { getSpotTitle } from '../i18n/translations';

interface AdminMediaModalProps {
  spots: Spot[];
  categories: CategoryConfig[];
  globalOverrides: Record<string, SpotMediaOverride>;
  isOwner: boolean;
  initialTab?: 'media' | 'team';
  onUploadFiles: (spotId: string, files: File[]) => Promise<void>;
  onSaveUrl: (spotId: string, url: string) => Promise<void>;
  onOpenAddSpot?: () => void;
  onJumpToSpot: (spot: Spot) => void;
  onClose: () => void;
}

export function AdminMediaModal({
  spots,
  categories,
  globalOverrides,
  isOwner,
  initialTab = 'media',
  onUploadFiles,
  onSaveUrl,
  onOpenAddSpot,
  onJumpToSpot,
  onClose
}: AdminMediaModalProps) {
  const { locale, t } = useI18n();
  const fs = getFeatureStrings(locale);
  const [activeTab, setActiveTab] = useState<'media' | 'team'>(isOwner ? initialTab : 'media');
  const [query, setQuery] = useState('');
  const [filterMode, setFilterMode] = useState<'all' | 'overridden' | 'default'>('all');
  const [categoryFilter, setCategoryFilter] = useState<SourceTagId | 'all'>('all');
  const [busySpotId, setBusySpotId] = useState<string | null>(null);
  const backdropMouseDownRef = useRef(false);
  const [dragOverSpotId, setDragOverSpotId] = useState<string | null>(null);
  const [urlDrafts, setUrlDrafts] = useState<Record<string, string>>({});
  const [editingUrlId, setEditingUrlId] = useState<string | null>(null);
  const [feedback, setFeedback] = useState<{ type: 'ok' | 'err'; text: string } | null>(null);

  // Collaborator management state (Owner only)
  const [members, setMembers] = useState<AdminMember[]>([]);
  const [requests, setRequests] = useState<CollaboratorRequestRow[]>([]);
  const [loadingMembers, setLoadingMembers] = useState(false);
  const [inviteEmail, setInviteEmail] = useState('');
  const [inviteNote, setInviteNote] = useState('');
  const [inviting, setInviting] = useState(false);
  const [removingEmail, setRemovingEmail] = useState<string | null>(null);
  const [reviewingReqId, setReviewingReqId] = useState<string | null>(null);

  const pendingRequests = useMemo(
    () => requests.filter((r) => r.status === 'pending'),
    [requests]
  );

  useEffect(() => {
    if (isOwner) {
      listCollaboratorRequests()
        .then(setRequests)
        .catch(() => {});
    }
  }, [isOwner]);

  useEffect(() => {
    if (isOwner && activeTab === 'team') {
      setLoadingMembers(true);
      Promise.all([listAdminMembers(), listCollaboratorRequests()])
        .then(([m, reqs]) => {
          setMembers(m);
          setRequests(reqs);
        })
        .catch((err) =>
          setFeedback({ type: 'err', text: err instanceof Error ? err.message : '加载成员失败' })
        )
        .finally(() => setLoadingMembers(false));
    }
  }, [isOwner, activeTab]);

  useEffect(() => {
    const onKey = (e: KeyboardEvent) => {
      if (e.key === 'Escape') onClose();
    };
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, [onClose]);

  const handleApproveRequest = async (req: CollaboratorRequestRow) => {
    setReviewingReqId(req.id);
    setFeedback(null);
    try {
      const { data } = await supabase.auth.getUser();
      const reviewer = data.user?.email || 'owner';
      const added = await approveCollaboratorRequest(req, reviewer);
      setMembers((prev) => (prev.some((m) => m.email === added.email) ? prev : [...prev, added]));
      setRequests((prev) =>
        prev.map((r) => (r.id === req.id ? { ...r, status: 'approved' } : r))
      );
      setFeedback({ type: 'ok', text: `已通过 ${req.email} 的协作者申请` });
    } catch (err) {
      setFeedback({ type: 'err', text: err instanceof Error ? err.message : '审批失败' });
    } finally {
      setReviewingReqId(null);
    }
  };

  const handleRejectRequest = async (req: CollaboratorRequestRow) => {
    setReviewingReqId(req.id);
    setFeedback(null);
    try {
      const { data } = await supabase.auth.getUser();
      const reviewer = data.user?.email || 'owner';
      await rejectCollaboratorRequest(req.id, reviewer);
      setRequests((prev) =>
        prev.map((r) => (r.id === req.id ? { ...r, status: 'rejected' } : r))
      );
      setFeedback({ type: 'ok', text: `已拒绝 ${req.email} 的申请` });
    } catch (err) {
      setFeedback({ type: 'err', text: err instanceof Error ? err.message : '操作失败' });
    } finally {
      setReviewingReqId(null);
    }
  };

  const handleInviteCollaborator = async (e: React.FormEvent) => {
    e.preventDefault();
    const trimmed = inviteEmail.trim().toLowerCase();
    if (!trimmed) return;
    setInviting(true);
    setFeedback(null);
    try {
      const added = await addCollaborator(trimmed, inviteNote);
      setMembers((prev) => [...prev, added]);
      setInviteEmail('');
      setInviteNote('');
      setFeedback({
        type: 'ok',
        text: `已添加 ${added.email} 为协作者`
      });
    } catch (err) {
      setFeedback({
        type: 'err',
        text: err instanceof Error ? err.message : '添加失败'
      });
    } finally {
      setInviting(false);
    }
  };

  const handleRemoveCollaborator = async (email: string) => {
    setRemovingEmail(email);
    setFeedback(null);
    try {
      await removeCollaborator(email);
      setMembers((prev) => prev.filter((m) => m.email !== email));
      setFeedback({ type: 'ok', text: `已撤销 ${email} 的协作者权限` });
    } catch (err) {
      setFeedback({
        type: 'err',
        text: err instanceof Error ? err.message : '移除失败'
      });
    } finally {
      setRemovingEmail(null);
    }
  };

  const overriddenCount = Object.keys(globalOverrides).length;
  const filterIdx = filterMode === 'all' ? 0 : filterMode === 'overridden' ? 1 : 2;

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
            ? `已批量上传 ${valid.length} 张图片并追加至全站图集`
            : '图片已上传并同步至全站图库'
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
      setFeedback({ type: 'ok', text: '全站出处图链接已保存' });
    } catch (err) {
      setFeedback({
        type: 'err',
        text: err instanceof Error ? err.message : '保存失败'
      });
    } finally {
      setBusySpotId(null);
    }
  };

  return (
    <div
      role="dialog"
      aria-label={activeTab === 'team' ? '协作者与申请管理' : '全站图库管理'}
      className="fixed inset-0 z-50 flex items-end sm:items-center justify-center bg-slate-900/45 sm:backdrop-blur-[2px] sm:p-5"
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
        className="w-full sm:max-w-[760px] h-[90vh] sm:h-[85vh] flex flex-col bg-[#F6F5F2] rounded-t-[26px] sm:rounded-[26px] shadow-2xl overflow-hidden"
        style={{ paddingBottom: 'env(safe-area-inset-bottom, 0px)' }}
        onClick={(e) => e.stopPropagation()}
      >
        {/* Mobile sheet drag handle */}
        <div className="flex justify-center pt-2.5 pb-1 sm:hidden shrink-0">
          <div className="w-10 h-1 rounded-full bg-slate-300" />
        </div>

        {/* Header (App A1 Style) */}
        <div className="px-4 sm:px-5 pt-2 sm:pt-4 pb-3 flex items-start justify-between gap-2 shrink-0">
          <div className="min-w-0 flex-1">
            <h2 className="text-[19px] font-extrabold text-slate-900 tracking-tight truncate">
              {activeTab === 'team' ? fs.collabTitle : fs.galleryTitle}
            </h2>
            <p className="text-[11.5px] text-slate-500 mt-0.5 truncate">
              {activeTab === 'team'
                ? fs.collabSub
                : fs.gallerySub(overriddenCount, spots.length)}
            </p>
          </div>

          <div className="flex items-center gap-1.5 shrink-0">
            {activeTab === 'media' && onOpenAddSpot && (
              <button
                type="button"
                onClick={onOpenAddSpot}
                className="h-8 px-3 rounded-full bg-rose-600 hover:bg-rose-700 text-white text-[11.5px] font-bold inline-flex items-center gap-1 cursor-pointer active:scale-95 transition"
              >
                <Plus className="w-3.5 h-3.5" />
                <span>{t.addSpotBtn}</span>
              </button>
            )}
            <button
              type="button"
              onClick={onClose}
              aria-label="关闭"
              className="w-8 h-8 rounded-full bg-white border border-[#EAECEF] flex items-center justify-center text-slate-500 hover:text-slate-800 cursor-pointer"
            >
              <X className="w-4 h-4" />
            </button>
          </div>
        </div>

        {/* Owner Mode Switcher (Desktop only; Mobile opens dedicated clean sheet like App) */}
        {isOwner && (
          <div className="hidden sm:block px-5 pb-2.5 shrink-0">
            <div className="relative h-9 rounded-full bg-[#EAECEF] p-[3px] grid grid-cols-2">
              <div
                className="absolute top-[3px] left-[3px] h-[30px] rounded-full bg-white shadow-xs"
                style={{
                  width: 'calc(50% - 3px)',
                  transform: `translateX(${activeTab === 'team' ? '100%' : '0%'})`,
                  transition: 'transform 0.36s cubic-bezier(0.22, 1.16, 0.36, 1)'
                }}
              />
              <button
                type="button"
                onClick={() => {
                  setActiveTab('media');
                  setFeedback(null);
                }}
                className={`relative z-1 inline-flex items-center justify-center gap-1.5 text-xs cursor-pointer transition-colors ${
                  activeTab === 'media' ? 'font-bold text-slate-900' : 'font-medium text-slate-500'
                }`}
              >
                <Images className="w-3.5 h-3.5" />
                <span>{fs.tabGallery}</span>
              </button>
              <button
                type="button"
                onClick={() => {
                  setActiveTab('team');
                  setFeedback(null);
                }}
                className={`relative z-1 inline-flex items-center justify-center gap-1.5 text-xs cursor-pointer transition-colors ${
                  activeTab === 'team' ? 'font-bold text-slate-900' : 'font-medium text-slate-500'
                }`}
              >
                <Users className="w-3.5 h-3.5" />
                <span>{fs.tabCollab}</span>
                {pendingRequests.length > 0 && (
                  <span className="px-1.5 py-0.2 rounded-full bg-rose-600 text-white text-[10px] font-bold">
                    {pendingRequests.length}
                  </span>
                )}
              </button>
            </div>
          </div>
        )}

        {activeTab === 'team' && isOwner ? (
          /* Collaborator Manager (App Modern Grouped Cards) */
          <div className="flex-1 overflow-y-auto px-4 sm:px-5 pb-6 space-y-3.5">
            {feedback && (
              <div
                className={`rounded-2xl px-3.5 py-2.5 text-xs font-semibold flex items-center gap-1.5 ${
                  feedback.type === 'ok'
                    ? 'bg-emerald-50 text-emerald-700 border border-emerald-200'
                    : 'bg-rose-50 text-rose-700 border border-rose-200'
                }`}
              >
                {feedback.type === 'ok' && <CheckCircle2 className="w-4 h-4 shrink-0" />}
                <span>{feedback.text}</span>
              </div>
            )}

            {/* Pending Applications Queue */}
            {pendingRequests.length > 0 && (
              <div className="bg-white rounded-2xl border border-amber-200/80 p-3.5 space-y-2.5">
                <div className="flex items-center justify-between">
                  <span className="text-xs font-extrabold text-amber-800">
                    {fs.pendingRequests(pendingRequests.length)}
                  </span>
                  <span className="text-[10.5px] text-amber-600">通过后自动授予编辑权限</span>
                </div>
                <div className="space-y-2">
                  {pendingRequests.map((req) => (
                    <div
                      key={req.id}
                      className="rounded-xl bg-[#FAF8F4] border border-amber-100 p-3 flex flex-col sm:flex-row sm:items-center justify-between gap-2.5"
                    >
                      <div className="min-w-0">
                        <div className="text-xs font-bold text-slate-900 truncate">
                          {req.nickname || '莲之空旅人'}
                        </div>
                        <div className="text-[11px] text-slate-500 truncate">{req.email}</div>
                        {req.reason && (
                          <div className="text-[11px] text-slate-600 mt-1">{req.reason}</div>
                        )}
                      </div>
                      <div className="flex items-center gap-1.5 shrink-0">
                        <button
                          type="button"
                          disabled={reviewingReqId === req.id}
                          onClick={() => void handleApproveRequest(req)}
                          className="h-8 px-3 rounded-full bg-emerald-600 hover:bg-emerald-700 disabled:opacity-50 text-white text-[11px] font-bold cursor-pointer"
                        >
                          {fs.approveBtn}
                        </button>
                        <button
                          type="button"
                          disabled={reviewingReqId === req.id}
                          onClick={() => void handleRejectRequest(req)}
                          className="h-8 px-3 rounded-full bg-white border border-slate-200 text-slate-600 hover:text-rose-600 text-[11px] font-semibold cursor-pointer"
                        >
                          {fs.rejectBtn}
                        </button>
                      </div>
                    </div>
                  ))}
                </div>
              </div>
            )}

            {/* Direct Add Collaborator White Card */}
            <form
              onSubmit={handleInviteCollaborator}
              className="bg-white rounded-2xl border border-[#EAECEF] p-4 space-y-2.5"
            >
              <div className="text-[13px] font-extrabold text-slate-900">{fs.directAddCollab}</div>
              <input
                type="email"
                required
                value={inviteEmail}
                onChange={(e) => setInviteEmail(e.target.value)}
                placeholder={fs.collabEmailPlaceholder}
                className="w-full h-10 px-3.5 rounded-xl bg-[#F8FAFC] border border-slate-200/90 text-xs text-slate-900 outline-none focus:border-rose-500 focus:bg-white transition"
              />
              <div className="flex items-center gap-2">
                <input
                  type="text"
                  value={inviteNote}
                  onChange={(e) => setInviteNote(e.target.value)}
                  placeholder={fs.collabNotePlaceholder}
                  className="flex-1 h-10 px-3.5 rounded-xl bg-[#F8FAFC] border border-slate-200/90 text-xs text-slate-900 outline-none focus:border-rose-500 focus:bg-white transition"
                />
                <button
                  type="submit"
                  disabled={inviting || !inviteEmail.trim()}
                  className="h-10 px-4 rounded-xl bg-rose-600 hover:bg-rose-700 disabled:bg-slate-200 disabled:text-slate-400 text-white text-xs font-bold inline-flex items-center gap-1.5 cursor-pointer shrink-0 transition"
                >
                  {inviting ? (
                    <Loader2 className="w-3.5 h-3.5 animate-spin" />
                  ) : (
                    <UserPlus className="w-3.5 h-3.5" />
                  )}
                  <span>{fs.addBtn}</span>
                </button>
              </div>
            </form>

            {/* Current Members Grouped White Card */}
            <div className="space-y-2">
              <div className="px-1 text-xs font-extrabold text-slate-700">
                {fs.currentMembers(members.length)}
              </div>
              {loadingMembers ? (
                <div className="bg-white rounded-2xl border border-[#EAECEF] py-10 flex items-center justify-center gap-2 text-xs text-slate-400">
                  <Loader2 className="w-4 h-4 animate-spin" />
                  <span>正在加载成员…</span>
                </div>
              ) : (
                <div className="bg-white rounded-2xl border border-[#EAECEF] divide-y divide-slate-100 overflow-hidden">
                  {members.map((m) => (
                    <div
                      key={m.email}
                      className="flex items-center justify-between gap-2.5 px-4 py-3.5"
                    >
                      <div className="min-w-0 flex-1">
                        <div className="flex items-center gap-2 flex-wrap">
                          <span className="text-[13px] font-bold text-slate-900 truncate">
                            {m.email}
                          </span>
                          {m.role === 'owner' ? (
                            <span className="inline-flex items-center gap-0.5 px-2 py-0.5 rounded-full bg-rose-600 text-white text-[10px] font-bold shrink-0">
                              <Sparkles className="w-2.5 h-2.5" />
                              <span>{fs.devBadgeShort}</span>
                            </span>
                          ) : (
                            <span className="inline-flex items-center gap-0.5 px-2 py-0.5 rounded-full bg-indigo-600 text-white text-[10px] font-bold shrink-0">
                              <Sparkles className="w-2.5 h-2.5" />
                              <span>{fs.editorBadgeShort}</span>
                            </span>
                          )}
                        </div>
                        {m.note && (
                          <div className="text-[11px] text-slate-500 mt-0.5 truncate">{m.note}</div>
                        )}
                      </div>
                      {m.role === 'editor' && (
                        <button
                          type="button"
                          disabled={removingEmail === m.email}
                          onClick={() => void handleRemoveCollaborator(m.email)}
                          aria-label={`移除 ${m.email}`}
                          className="w-8 h-8 rounded-full hover:bg-rose-50 text-rose-500 flex items-center justify-center cursor-pointer shrink-0 transition"
                        >
                          {removingEmail === m.email ? (
                            <Loader2 className="w-4 h-4 animate-spin" />
                          ) : (
                            <Trash2 className="w-4 h-4" />
                          )}
                        </button>
                      )}
                    </div>
                  ))}
                </div>
              )}
            </div>
          </div>
        ) : (
          /* Gallery Manager (App A1 Clean Photo-First Rows) */
          <>
            <div className="px-4 sm:px-5 pb-3 space-y-2.5 shrink-0">
              {/* Search Box */}
              <div className="flex items-center bg-white rounded-2xl border border-[#EAECEF] px-3.5 h-10">
                <Search className="w-4 h-4 text-slate-400 mr-2 shrink-0" />
                <input
                  type="text"
                  value={query}
                  onChange={(e) => setQuery(e.target.value)}
                  placeholder={fs.searchSpotPlaceholder}
                  className="w-full bg-transparent text-xs text-slate-900 outline-none"
                />
                {query && (
                  <button
                    type="button"
                    onClick={() => setQuery('')}
                    className="text-slate-400 hover:text-slate-600 cursor-pointer"
                  >
                    <X className="w-3.5 h-3.5" />
                  </button>
                )}
              </div>

              {/* GPU Spring Sliding 3-Way Filter Pill */}
              <div className="relative h-9 rounded-full bg-[#EAECEF] p-[3px] grid grid-cols-3">
                <div
                  className="absolute top-[3px] left-[3px] h-[30px] rounded-full bg-white shadow-xs"
                  style={{
                    width: 'calc((100% - 6px) / 3)',
                    transform: `translateX(${filterIdx * 100}%)`,
                    transition: 'transform 0.36s cubic-bezier(0.22, 1.16, 0.36, 1)'
                  }}
                />
                {(
                  [
                    ['all', fs.filterAll(spots.length)],
                    ['overridden', fs.filterUploaded(overriddenCount)],
                    ['default', fs.filterMissing(spots.length - overriddenCount)]
                  ] as const
                ).map(([key, label]) => (
                  <button
                    key={key}
                    type="button"
                    onClick={() => setFilterMode(key)}
                    className={`relative z-1 text-[11.5px] cursor-pointer transition-colors ${
                      filterMode === key ? 'font-bold text-slate-900' : 'font-medium text-slate-500'
                    }`}
                  >
                    {label}
                  </button>
                ))}
              </div>

              {/* Category Chips */}
              <div className="flex items-center gap-1.5 overflow-x-auto no-scrollbar">
                <button
                  type="button"
                  onClick={() => setCategoryFilter('all')}
                  className={`shrink-0 px-2.5 py-1 rounded-full text-[11px] font-bold cursor-pointer transition ${
                    categoryFilter === 'all'
                      ? 'bg-slate-900 text-white'
                      : 'bg-white border border-[#EAECEF] text-slate-600'
                  }`}
                >
                  {fs.allCategories}
                </button>
                {categories.map((cat) => (
                  <button
                    key={cat.id}
                    type="button"
                    onClick={() => setCategoryFilter(cat.id)}
                    className={`shrink-0 px-2.5 py-1 rounded-full text-[11px] font-bold cursor-pointer border transition ${
                      categoryFilter === cat.id
                        ? 'text-white border-transparent'
                        : 'bg-white text-slate-700 border-[#EAECEF]'
                    }`}
                    style={categoryFilter === cat.id ? { backgroundColor: cat.color } : undefined}
                  >
                    {t.categories[cat.id]?.label ?? cat.label}
                  </button>
                ))}
              </div>

              {feedback && (
                <div
                  className={`rounded-xl px-3 py-2 text-xs font-semibold flex items-center gap-1.5 ${
                    feedback.type === 'ok'
                      ? 'bg-emerald-50 text-emerald-700 border border-emerald-200'
                      : 'bg-rose-50 text-rose-700 border border-rose-200'
                  }`}
                >
                  {feedback.type === 'ok' && <CheckCircle2 className="w-3.5 h-3.5 shrink-0" />}
                  <span>{feedback.text}</span>
                </div>
              )}
            </div>

            {/* Spot Cards List (A1 Clean Photo Thumbnail Style) */}
            <div className="flex-1 overflow-y-auto px-4 sm:px-5 pb-6 space-y-2">
              {filtered.map((spot) => {
                const override = globalOverrides[spot.id];
                const hasOverride = Boolean(override);
                const galleryCount = override?.gallery?.length ?? (hasOverride ? 1 : 0);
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
                      if (files.length > 0) void handleFilesChange(spot.id, files);
                    }}
                    className={`perf-list-row relative rounded-2xl p-2.5 transition-colors ${
                      isDragOver
                        ? 'bg-rose-50 border-2 border-dashed border-rose-500'
                        : 'bg-white border border-[#EAECEF]'
                    }`}
                  >
                    <div className="flex items-center gap-3">
                      {/* Clean A1 Real Photo Thumbnail (no distracting round category icon!) */}
                      <button
                        type="button"
                        onClick={() => {
                          onJumpToSpot(spot);
                          onClose();
                        }}
                        className="relative w-[72px] h-[52px] rounded-xl overflow-hidden shrink-0 bg-[#F3F4F6] flex items-center justify-center cursor-pointer"
                      >
                        {spot.image ? (
                          <img
                            src={spot.image}
                            alt={spot.nameZh || spot.nameJa}
                            loading="lazy"
                            referrerPolicy="no-referrer"
                            style={{ objectPosition: spot.imageFocus || '50% 50%' }}
                            className="w-full h-full object-cover"
                          />
                        ) : (
                          <ImageOff className="w-4 h-4 text-slate-300" />
                        )}
                      </button>

                      {/* Title & Japanese Sub */}
                      <div
                        className="flex-1 min-w-0 cursor-pointer"
                        onClick={() => {
                          onJumpToSpot(spot);
                          onClose();
                        }}
                      >
                        <div className="text-[13.5px] font-bold text-slate-900 truncate">
                          {getSpotTitle(spot, locale)}
                        </div>
                        <div className="text-[11px] text-slate-400 truncate mt-0.5">
                          {spot.nameJa}
                        </div>
                      </div>

                      {/* Right Status Pill + Quick Upload */}
                      <div className="flex items-center gap-1.5 shrink-0">
                        <span
                          className={`px-2 py-0.5 rounded-full text-[10.5px] font-bold ${
                            hasOverride
                              ? 'bg-emerald-50 text-emerald-700'
                              : 'bg-amber-50 text-amber-700'
                          }`}
                        >
                          {hasOverride ? fs.photosCount(galleryCount) : fs.missingPhotoBadge}
                        </span>

                        <label
                          title={fs.uploadBtn}
                          className={`h-8 px-2.5 rounded-full bg-rose-600 hover:bg-rose-700 text-white text-[11px] font-bold inline-flex items-center gap-1 cursor-pointer transition ${
                            isBusy ? 'opacity-60 pointer-events-none' : ''
                          }`}
                        >
                          {isBusy ? (
                            <Loader2 className="w-3.5 h-3.5 animate-spin" />
                          ) : (
                            <Upload className="w-3.5 h-3.5" />
                          )}
                          <span className="hidden sm:inline">{fs.uploadBtn}</span>
                          <input
                            type="file"
                            multiple
                            accept="image/jpeg,image/png,image/webp,image/gif"
                            className="hidden"
                            onChange={(e) => {
                              const files = Array.from(e.target.files ?? []);
                              e.target.value = '';
                              void handleFilesChange(spot.id, files);
                            }}
                          />
                        </label>

                        <button
                          type="button"
                          title="粘贴图片链接"
                          onClick={() => {
                            setEditingUrlId(isEditingUrl ? null : spot.id);
                            setUrlDrafts((prev) => ({
                              ...prev,
                              [spot.id]: prev[spot.id] ?? spot.image ?? ''
                            }));
                          }}
                          className="w-8 h-8 rounded-full bg-[#F3F4F6] hover:bg-slate-200 text-slate-600 flex items-center justify-center cursor-pointer"
                        >
                          <LinkIcon className="w-3.5 h-3.5" />
                        </button>

                        <button
                          type="button"
                          title="在地图上查看"
                          onClick={() => {
                            onJumpToSpot(spot);
                            onClose();
                          }}
                          className="hidden sm:flex w-7 h-7 rounded-full hover:bg-slate-100 text-slate-400 hover:text-rose-600 items-center justify-center cursor-pointer"
                        >
                          <MapPin className="w-3.5 h-3.5" />
                        </button>
                        <ChevronRight className="w-4 h-4 text-slate-300 sm:hidden" />
                      </div>
                    </div>

                    {isEditingUrl && (
                      <div className="flex items-center gap-1.5 pt-2.5 mt-2.5 border-t border-slate-100">
                        <input
                          type="url"
                          value={urlDrafts[spot.id] ?? spot.image ?? ''}
                          onChange={(e) =>
                            setUrlDrafts((prev) => ({ ...prev, [spot.id]: e.target.value }))
                          }
                          placeholder="粘贴高清图片 URL…"
                          className="flex-1 h-8 px-2.5 rounded-xl bg-[#F8FAFC] border border-slate-200 text-xs outline-none focus:border-rose-400"
                        />
                        <button
                          type="button"
                          disabled={isBusy}
                          onClick={() => void handleSaveUrl(spot.id)}
                          className="h-8 px-3 rounded-xl bg-slate-900 text-white text-[11px] font-bold cursor-pointer"
                        >
                          保存
                        </button>
                      </div>
                    )}
                  </div>
                );
              })}
            </div>
          </>
        )}
      </div>
    </div>
  );
}
