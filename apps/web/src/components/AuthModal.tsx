import { useEffect, useRef, useState } from 'react';
import { X, Mail, LogOut, Cloud, CheckCircle2, Loader2, RotateCcw, Save, Code2, Sparkles, Users, Upload, Camera, Send, Clock } from 'lucide-react';
import type { User } from '@supabase/supabase-js';
import {
  fetchMyCollaboratorRequest,
  submitCollaboratorRequest,
  supabase,
  type AdminRole,
  type CollaboratorRequestRow,
  type UserProfile
} from '../lib/supabase';
import { useI18n } from '../i18n/LocaleContext';

async function resizeAvatarToSquareJpeg(file: File, maxDim = 512): Promise<Blob> {
  const bitmap = await createImageBitmap(file);
  const side = Math.min(bitmap.width, bitmap.height);
  const sx = Math.floor((bitmap.width - side) / 2);
  const sy = Math.floor((bitmap.height - side) / 2);
  const outSize = Math.min(side, maxDim);
  const canvas = document.createElement('canvas');
  canvas.width = outSize;
  canvas.height = outSize;
  const ctx = canvas.getContext('2d');
  if (!ctx) throw new Error('浏览器不支持图片裁剪');
  ctx.drawImage(bitmap, sx, sy, side, side, 0, 0, outSize, outSize);
  bitmap.close();
  return new Promise<Blob>((resolve, reject) => {
    canvas.toBlob(
      (blob) => (blob ? resolve(blob) : reject(new Error('生成头像图片失败'))),
      'image/jpeg',
      0.88
    );
  });
}

interface AuthModalProps {
  user: User | null;
  profile: UserProfile;
  adminRole: AdminRole;
  syncStatus: 'idle' | 'syncing' | 'synced' | 'error';
  checkedCount: number;
  favoriteCount: number;
  onSaveProfile: (next: UserProfile) => void;
  onSyncNow: () => void;
  onOpenTeamManager: () => void;
  onClose: () => void;
}

export function AuthModal({
  user,
  profile,
  adminRole,
  syncStatus,
  checkedCount,
  favoriteCount,
  onSaveProfile,
  onSyncNow,
  onOpenTeamManager,
  onClose
}: AuthModalProps) {
  const { t } = useI18n();
  const isAdmin = adminRole !== null;
  const isOwner = adminRole === 'owner';
  const [email, setEmail] = useState('');
  const [sending, setSending] = useState(false);
  const [sentMessage, setSentMessage] = useState<string | null>(null);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);

  const [nicknameDraft, setNicknameDraft] = useState(profile.nickname);
  const [handleDraft, setHandleDraft] = useState(profile.handle);
  const [avatarDraft, setAvatarDraft] = useState(profile.avatarUrl);
  const [uploadingAvatar, setUploadingAvatar] = useState(false);
  const [avatarDragOver, setAvatarDragOver] = useState(false);
  const [savedNotice, setSavedNotice] = useState(false);
  const avatarFileInputRef = useRef<HTMLInputElement | null>(null);

  // Collaborator application state (for non-admin signed-in users)
  const [collabReq, setCollabReq] = useState<CollaboratorRequestRow | null>(null);
  const [showApplyForm, setShowApplyForm] = useState(false);
  const [applyReason, setApplyReason] = useState('');
  const [applyingCollab, setApplyingCollab] = useState(false);

  useEffect(() => {
    if (user?.email && !isAdmin) {
      fetchMyCollaboratorRequest(user.email)
        .then(setCollabReq)
        .catch(() => setCollabReq(null));
    } else {
      setCollabReq(null);
    }
  }, [user?.email, isAdmin]);

  const handleApplyCollaborator = async () => {
    if (!user?.email) return;
    setApplyingCollab(true);
    setErrorMsg(null);
    try {
      const created = await submitCollaboratorRequest(
        user.id,
        user.email,
        nicknameDraft || profile.nickname,
        applyReason || '申请协助维护金泽莲之空巡礼点位图片'
      );
      setCollabReq(created);
      setShowApplyForm(false);
      setApplyReason('');
    } catch (err) {
      setErrorMsg(err instanceof Error ? err.message : '提交申请失败');
    } finally {
      setApplyingCollab(false);
    }
  };

  useEffect(() => {
    setNicknameDraft(profile.nickname);
    setHandleDraft(profile.handle);
    setAvatarDraft(profile.avatarUrl);
  }, [profile]);

  const googleAvatar =
    (user?.user_metadata?.avatar_url as string | undefined) ||
    (user?.user_metadata?.picture as string | undefined) ||
    '';

  const handleGoogleLogin = async () => {
    setErrorMsg(null);
    const { error } = await supabase.auth.signInWithOAuth({
      provider: 'google',
      options: {
        redirectTo: window.location.origin + window.location.pathname,
        queryParams: {
          prompt: 'select_account'
        }
      }
    });
    if (error) {
      setErrorMsg(error.message);
    }
  };

  const handleEmailMagicLink = async (e: React.FormEvent) => {
    e.preventDefault();
    const trimmed = email.trim();
    if (!trimmed) return;
    setSending(true);
    setErrorMsg(null);
    setSentMessage(null);

    const { error } = await supabase.auth.signInWithOtp({
      email: trimmed,
      options: {
        emailRedirectTo: window.location.origin + window.location.pathname
      }
    });

    setSending(false);
    if (error) {
      setErrorMsg(error.message);
    } else {
      setSentMessage(`一键登录链接已发送到 ${trimmed}，请打开邮件点击链接即可自动登录并同步数据！`);
    }
  };

  const handleImportAvatarFile = async (file: File) => {
    if (!user) return;
    if (!file.type.startsWith('image/')) {
      setErrorMsg('请选择图片文件（JPG / PNG / WebP）');
      return;
    }
    setUploadingAvatar(true);
    setErrorMsg(null);
    try {
      const jpegBlob = await resizeAvatarToSquareJpeg(file, 512);
      const path = `${user.id}/avatar-${Date.now()}.jpg`;
      const { error: uploadErr } = await supabase.storage
        .from('avatars')
        .upload(path, jpegBlob, { contentType: 'image/jpeg', upsert: true });
      if (uploadErr) throw uploadErr;
      const { data } = supabase.storage.from('avatars').getPublicUrl(path);
      const publicUrl = data.publicUrl;
      setAvatarDraft(publicUrl);
      onSaveProfile({
        nickname: nicknameDraft.trim() || '莲之空旅人',
        handle: handleDraft.trim().replace(/^@+/, ''),
        avatarUrl: publicUrl
      });
      setSavedNotice(true);
      setTimeout(() => setSavedNotice(false), 1800);
    } catch (err) {
      setErrorMsg(err instanceof Error ? err.message : '头像上传失败');
    } finally {
      setUploadingAvatar(false);
    }
  };

  const handleSaveProfileForm = (e: React.FormEvent) => {
    e.preventDefault();
    onSaveProfile({
      nickname: nicknameDraft.trim() || '莲之空旅人',
      handle: handleDraft.trim().replace(/^@+/, ''),
      avatarUrl: avatarDraft.trim() || googleAvatar
    });
    setSavedNotice(true);
    setTimeout(() => setSavedNotice(false), 1800);
  };

  const handleSignOut = async () => {
    await supabase.auth.signOut();
    onClose();
  };

  const previewAvatar = avatarDraft.trim() || googleAvatar;
  const backdropMouseDownRef = useRef(false);

  return (
    <div
      role="dialog"
      aria-label="账号与云端同步"
      className="fixed inset-0 z-50 flex items-end sm:items-center justify-center bg-slate-900/45 sm:backdrop-blur-[2px] sm:p-4"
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
        className="animate-sheet-up sm:animate-panel-enter w-full sm:max-w-[400px] max-h-[90dvh] bg-[#F6F5F2] sm:bg-white rounded-t-[26px] sm:rounded-[24px] shadow-2xl border-t sm:border border-slate-200 flex flex-col overflow-hidden"
        style={{ paddingBottom: 'env(safe-area-inset-bottom, 0px)' }}
        onClick={(e) => e.stopPropagation()}
      >
        {/* Mobile sheet drag handle */}
        <div className="flex justify-center pt-2.5 pb-1 sm:hidden shrink-0">
          <div className="w-10 h-1 rounded-full bg-slate-300" />
        </div>

        <div className="flex items-center justify-between px-4 sm:px-5 pt-2 sm:pt-4 pb-3 border-b border-slate-200/70 sm:border-slate-100 shrink-0">
          <div className="flex items-center gap-2">
            <Cloud className="w-4 h-4 text-rose-600" />
            <h2 className="text-base sm:text-sm font-extrabold sm:font-bold text-slate-900">
              {user ? t.accountTitle : t.signInTitle}
            </h2>
          </div>
          <button
            type="button"
            onClick={onClose}
            aria-label="关闭登录弹窗"
            className="w-8 h-8 rounded-full bg-white sm:bg-transparent hover:bg-slate-100 border border-slate-200/80 sm:border-0 flex items-center justify-center text-slate-500 cursor-pointer"
          >
            <X className="w-4 h-4" />
          </button>
        </div>

        <div className="p-4 sm:p-5 space-y-4 overflow-y-auto overscroll-contain">
          {user ? (
            <form onSubmit={handleSaveProfileForm} className="space-y-3.5">
              {/* Avatar Preview + Email + Sync Status */}
              <div
                className={`rounded-xl p-3 border space-y-2.5 ${
                  isAdmin
                    ? 'bg-gradient-to-br from-rose-50/90 via-white to-amber-50/70 border-rose-200/80'
                    : 'bg-slate-50 border-slate-200/70'
                }`}
              >
                <div className="flex items-center gap-3.5">
                  <div className="relative shrink-0">
                    <div className={isAdmin ? 'dev-avatar-ring' : ''}>
                      <div
                        className={`w-14 h-14 rounded-full overflow-hidden bg-gradient-to-br from-rose-500 to-pink-400 flex items-center justify-center text-white font-bold text-xl border-2 border-white shadow-sm`}
                      >
                        {previewAvatar ? (
                          <img
                            src={previewAvatar}
                            alt="头像"
                            referrerPolicy="no-referrer"
                            onError={(e) => {
                              e.currentTarget.style.display = 'none';
                            }}
                            className="w-full h-full object-cover"
                          />
                        ) : (
                          <span>蓮</span>
                        )}
                      </div>
                    </div>
                    {isAdmin && (
                      <span
                        title="开发者认证"
                        className="absolute -bottom-0.5 -right-0.5 w-5 h-5 rounded-full bg-gradient-to-br from-rose-600 to-amber-500 text-white border-2 border-white shadow-sm flex items-center justify-center"
                      >
                        <Code2 className="w-2.5 h-2.5" />
                      </span>
                    )}
                  </div>
                  <div className="min-w-0 flex-1">
                    <div className="flex items-center gap-1.5 flex-wrap">
                      <span className="text-sm font-bold text-slate-900 truncate">
                        {nicknameDraft || '莲之空旅人'}
                      </span>
                      {isAdmin && (
                        <span className="dev-badge-pill inline-flex items-center gap-0.5 px-2 py-0.5 rounded-full text-[10px] font-bold text-white shadow-xs shrink-0">
                          <Sparkles className="w-2.5 h-2.5" />
                          <span>{isOwner ? '开发者' : '协作者'}</span>
                        </span>
                      )}
                    </div>
                    <div className="text-[11px] text-slate-500 truncate">
                      {handleDraft ? `@${handleDraft}` : user.email}
                    </div>
                    <div className="flex items-center gap-2 pt-1 text-[11px]">
                      <span className="inline-flex items-center gap-1 text-emerald-600 font-medium">
                        <CheckCircle2 className="w-3.5 h-3.5" />
                        {syncStatus === 'syncing' ? t.syncingTag : t.syncedTag}
                      </span>
                      <span className="text-slate-400">
                        · 打卡 {checkedCount} · 想去 {favoriteCount}
                      </span>
                    </div>
                  </div>
                </div>

                {isAdmin ? (
                  <div className="flex items-center justify-between gap-2 px-2.5 py-1.5 rounded-lg bg-white/80 border border-rose-200/60 text-[10px] text-rose-700 font-medium">
                    <span className="inline-flex items-center gap-1 min-w-0">
                      <Code2 className="w-3 h-3 text-rose-600 shrink-0" />
                      <span className="truncate">
                        {isOwner ? '主开发者 · 全站图库与成员管理' : '协作者权限 · 已解锁全站图库管理'}
                      </span>
                    </span>
                    {isOwner ? (
                      <button
                        type="button"
                        onClick={() => {
                          onClose();
                          onOpenTeamManager();
                        }}
                        className="shrink-0 inline-flex items-center gap-1 px-2 py-0.5 rounded-md bg-rose-600 hover:bg-rose-700 text-white text-[10px] font-semibold cursor-pointer transition-colors"
                      >
                        <Users className="w-2.5 h-2.5" />
                        <span>{t.manageCollabBtn}</span>
                      </button>
                    ) : (
                      <span className="font-mono text-[9px] text-amber-600 font-bold shrink-0">EDITOR</span>
                    )}
                  </div>
                ) : (
                  <div className="rounded-lg bg-white border border-slate-200/80 px-2.5 py-2 space-y-2">
                    <div className="flex items-center justify-between gap-2">
                      <div className="min-w-0">
                        <div className="text-[11px] font-bold text-slate-800 flex items-center gap-1">
                          <Users className="w-3.5 h-3.5 text-rose-600 shrink-0" />
                          <span>{t.applyCollabTitle}</span>
                        </div>
                        <div className="text-[10px] text-slate-500">
                          {collabReq?.status === 'pending'
                            ? t.applyCollabPending
                            : collabReq?.status === 'rejected'
                              ? t.applyCollabRejected
                              : t.applyCollabHint}
                        </div>
                      </div>
                      {collabReq?.status === 'pending' ? (
                        <span className="shrink-0 inline-flex items-center gap-1 px-2 py-0.5 rounded-full bg-amber-50 border border-amber-200 text-amber-700 text-[10px] font-semibold">
                          <Clock className="w-3 h-3" />
                          <span>{t.pendingBadge}</span>
                        </span>
                      ) : (
                        <button
                          type="button"
                          onClick={() => setShowApplyForm((v) => !v)}
                          className="shrink-0 px-2.5 py-1 rounded-lg bg-rose-50 hover:bg-rose-100 text-rose-700 border border-rose-200 text-[10.5px] font-semibold cursor-pointer transition-colors"
                        >
                          {showApplyForm ? t.cancelBtn : collabReq?.status === 'rejected' ? t.reapplyBtn : t.applyNowBtn}
                        </button>
                      )}
                    </div>
                    {showApplyForm && collabReq?.status !== 'pending' && (
                      <div className="flex items-center gap-1.5 pt-0.5">
                        <input
                          type="text"
                          value={applyReason}
                          onChange={(e) => setApplyReason(e.target.value)}
                          placeholder="简短说明（如：想帮忙补全准备莲/卡面图）"
                          className="flex-1 h-8 px-2.5 rounded-lg bg-slate-50 border border-slate-200 text-[11px] text-slate-800 outline-none focus:border-rose-400"
                        />
                        <button
                          type="button"
                          disabled={applyingCollab}
                          onClick={() => void handleApplyCollaborator()}
                          className="h-8 px-2.5 rounded-lg bg-rose-600 hover:bg-rose-700 disabled:opacity-60 text-white text-[11px] font-semibold inline-flex items-center gap-1 cursor-pointer shrink-0"
                        >
                          {applyingCollab ? (
                            <Loader2 className="w-3 h-3 animate-spin" />
                          ) : (
                            <Send className="w-3 h-3" />
                          )}
                          <span>{t.submitBtn}</span>
                        </button>
                      </div>
                    )}
                  </div>
                )}
              </div>

              {/* Nickname */}
              <div className="space-y-1">
                <label className="text-[11px] font-semibold text-slate-600">{t.nicknameLabel}</label>
                <input
                  type="text"
                  value={nicknameDraft}
                  onChange={(e) => setNicknameDraft(e.target.value)}
                  placeholder="例如：くるす"
                  className="w-full h-9 px-3 rounded-xl bg-slate-50 border border-slate-200 text-xs text-slate-800 outline-none focus:border-rose-400"
                />
              </div>

              {/* User ID / Handle */}
              <div className="space-y-1">
                <label className="text-[11px] font-semibold text-slate-600">{t.handleLabel}</label>
                <div className="flex items-center h-9 px-3 rounded-xl bg-slate-50 border border-slate-200 focus-within:border-rose-400">
                  <span className="text-xs text-slate-400 mr-1">@</span>
                  <input
                    type="text"
                    value={handleDraft}
                    onChange={(e) => setHandleDraft(e.target.value)}
                    placeholder="自定义你的巡礼 ID"
                    className="w-full bg-transparent text-xs text-slate-800 outline-none"
                  />
                </div>
              </div>

              {/* Local Avatar Image Import (click or drag-and-drop) */}
              <div className="space-y-1.5">
                <div className="flex items-center justify-between">
                  <label className="text-[11px] font-semibold text-slate-600">
                    {t.customAvatarLabel}
                  </label>
                  {googleAvatar && avatarDraft !== googleAvatar && (
                    <button
                      type="button"
                      onClick={() => {
                        setAvatarDraft(googleAvatar);
                        onSaveProfile({
                          nickname: nicknameDraft.trim() || '莲之空旅人',
                          handle: handleDraft.trim().replace(/^@+/, ''),
                          avatarUrl: googleAvatar
                        });
                      }}
                      className="inline-flex items-center gap-0.5 text-[11px] text-sky-600 hover:text-sky-700 font-medium cursor-pointer"
                    >
                      <RotateCcw className="w-3 h-3" />
                      <span>{t.restoreGoogleAvatar}</span>
                    </button>
                  )}
                </div>
                <input
                  ref={avatarFileInputRef}
                  type="file"
                  accept="image/jpeg,image/png,image/webp,image/gif,image/avif"
                  className="hidden"
                  onChange={(e) => {
                    const file = e.target.files?.[0];
                    if (file) void handleImportAvatarFile(file);
                    e.currentTarget.value = '';
                  }}
                />
                <div
                  onClick={() => !uploadingAvatar && avatarFileInputRef.current?.click()}
                  onDragOver={(e) => {
                    e.preventDefault();
                    setAvatarDragOver(true);
                  }}
                  onDragLeave={() => setAvatarDragOver(false)}
                  onDrop={(e) => {
                    e.preventDefault();
                    setAvatarDragOver(false);
                    const file = e.dataTransfer.files?.[0];
                    if (file) void handleImportAvatarFile(file);
                  }}
                  className={`flex items-center justify-between gap-2.5 px-3 py-2.5 rounded-xl border border-dashed cursor-pointer transition-colors ${
                    avatarDragOver
                      ? 'bg-rose-50 border-rose-400 text-rose-700'
                      : 'bg-slate-50 hover:bg-slate-100/80 border-slate-300 text-slate-700'
                  }`}
                >
                  <div className="flex items-center gap-2.5 min-w-0">
                    <span className="w-8 h-8 rounded-full bg-white border border-slate-200 flex items-center justify-center shrink-0 text-rose-600">
                      {uploadingAvatar ? (
                        <Loader2 className="w-4 h-4 animate-spin" />
                      ) : (
                        <Camera className="w-4 h-4" />
                      )}
                    </span>
                    <div className="min-w-0">
                      <div className="text-xs font-semibold text-slate-800">
                        {uploadingAvatar ? t.uploadingAvatar : t.uploadAvatarPrompt}
                      </div>
                      <div className="text-[10px] text-slate-400">
                        {t.uploadAvatarHint}
                      </div>
                    </div>
                  </div>
                  <span className="shrink-0 inline-flex items-center gap-1 px-2.5 py-1 rounded-lg bg-white border border-slate-200 text-[11px] font-semibold text-rose-600">
                    <Upload className="w-3 h-3" />
                    <span>{t.selectBtn}</span>
                  </span>
                </div>
                {errorMsg && (
                  <p className="text-[11px] text-rose-600 font-medium">{errorMsg}</p>
                )}
              </div>

              {savedNotice && (
                <div className="rounded-xl bg-emerald-50 border border-emerald-200 px-3 py-1.5 text-xs text-emerald-700 font-medium">
                  资料已保存并同步到云端！
                </div>
              )}

              <div className="flex items-center gap-2 pt-1">
                <button
                  type="submit"
                  className="flex-1 h-9 rounded-xl bg-rose-600 hover:bg-rose-700 text-white text-xs font-semibold inline-flex items-center justify-center gap-1.5 cursor-pointer transition-colors"
                >
                  <Save className="w-3.5 h-3.5" />
                  <span>{t.saveProfileBtn}</span>
                </button>
                <button
                  type="button"
                  onClick={onSyncNow}
                  className="h-9 px-3 rounded-xl bg-slate-100 hover:bg-slate-200 text-slate-700 text-xs font-semibold cursor-pointer transition-colors"
                >
                  {t.syncBtn}
                </button>
                <button
                  type="button"
                  onClick={handleSignOut}
                  className="h-9 px-3 rounded-xl bg-white hover:bg-rose-50 text-rose-600 border border-rose-200 text-xs font-semibold inline-flex items-center gap-1 cursor-pointer transition-colors"
                >
                  <LogOut className="w-3.5 h-3.5" />
                  <span>{t.signOutBtn}</span>
                </button>
              </div>
            </form>
          ) : (
            <>
              <p className="text-xs text-slate-500 leading-relaxed">
                登录后，你的金泽巡礼<strong>头像、ID、打卡进度和想去收藏</strong>将在 Web 端和 Android 端自动实时同步。
              </p>

              {/* Google One-Click Login */}
              <button
                type="button"
                onClick={handleGoogleLogin}
                className="w-full h-10 rounded-xl bg-white hover:bg-slate-50 border border-slate-300 text-slate-800 text-xs font-semibold flex items-center justify-center gap-2 shadow-xs cursor-pointer transition-colors"
              >
                <svg className="w-4 h-4" viewBox="0 0 24 24" aria-hidden="true">
                  <path
                    fill="#4285F4"
                    d="M23.49 12.27c0-.79-.07-1.54-.2-2.27H12v4.3h6.45a5.52 5.52 0 0 1-2.39 3.62v3h3.87c2.26-2.08 3.56-5.15 3.56-8.65z"
                  />
                  <path
                    fill="#34A853"
                    d="M12 24c3.24 0 5.95-1.07 7.93-2.91l-3.87-3c-1.07.72-2.45 1.15-4.06 1.15-3.12 0-5.77-2.11-6.72-4.96H1.28v3.1A12 12 0 0 0 12 24z"
                  />
                  <path
                    fill="#FBBC05"
                    d="M5.28 14.28A7.2 7.2 0 0 1 4.9 12c0-.79.14-1.56.38-2.28v-3.1H1.28A12 12 0 0 0 0 12c0 1.94.46 3.77 1.28 5.38l4-3.1z"
                  />
                  <path
                    fill="#EA4335"
                    d="M12 4.77c1.76 0 3.34.61 4.58 1.8l3.44-3.44C17.95 1.19 15.24 0 12 0A12 12 0 0 0 1.28 6.62l4 3.1c.95-2.85 3.6-4.95 6.72-4.95z"
                  />
                </svg>
                <span>使用 Google 账号一键登录</span>
              </button>

              <div className="flex items-center gap-2 text-[11px] text-slate-400">
                <div className="flex-1 h-px bg-slate-200" />
                <span>或使用邮箱免密登录</span>
                <div className="flex-1 h-px bg-slate-200" />
              </div>

              <form onSubmit={handleEmailMagicLink} className="space-y-2.5">
                <div className="relative flex items-center bg-slate-50 rounded-xl border border-slate-200 px-3 h-10">
                  <Mail className="w-4 h-4 text-slate-400 mr-2 shrink-0" />
                  <input
                    type="email"
                    required
                    value={email}
                    onChange={(e) => setEmail(e.target.value)}
                    placeholder="输入你的邮箱地址…"
                    className="w-full bg-transparent text-xs text-slate-800 placeholder:text-slate-400 outline-none"
                  />
                </div>
                <button
                  type="submit"
                  disabled={sending}
                  className="w-full h-10 rounded-xl bg-rose-600 hover:bg-rose-700 disabled:opacity-60 text-white text-xs font-semibold flex items-center justify-center gap-1.5 cursor-pointer transition-colors"
                >
                  {sending && <Loader2 className="w-3.5 h-3.5 animate-spin" />}
                  <span>发送邮箱一键登录链接</span>
                </button>
              </form>

              {sentMessage && (
                <div className="rounded-xl bg-emerald-50 border border-emerald-200 p-2.5 text-xs text-emerald-700 leading-relaxed">
                  {sentMessage}
                </div>
              )}

              {errorMsg && (
                <div className="rounded-xl bg-rose-50 border border-rose-200 p-2.5 text-xs text-rose-700 leading-relaxed">
                  {errorMsg}
                </div>
              )}
            </>
          )}
        </div>
      </div>
    </div>
  );
}
