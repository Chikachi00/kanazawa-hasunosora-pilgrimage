import { useMemo } from 'react';
import {
  Settings,
  Pencil,
  Cloud,
  CloudOff,
  Compass,
  Calendar,
  ChevronRight,
  ImagePlus,
  Users
} from 'lucide-react';
import type { User } from '@supabase/supabase-js';
import type { CategoryConfig, SourceTagId, Spot } from '../../types';
import type { AdminRole, UserProfile } from '../../lib/supabase';
import { useI18n } from '../../i18n/LocaleContext';
import { getMobileStrings, getTodayWeekdayCode } from './mobileStrings';

interface MobileProfileViewProps {
  spots: Spot[];
  categories: CategoryConfig[];
  checkedIds: Set<string>;
  favoriteIds: Set<string>;
  user: User | null;
  profile: UserProfile;
  adminRole: AdminRole;
  syncStatus: 'idle' | 'syncing' | 'synced' | 'error';
  onOpenSettings: () => void;
  onOpenAuth: () => void;
  onOpenClosedDays: () => void;
  onOpenAdminMedia: () => void;
  onOpenTeamManager: () => void;
  onGoToMap: () => void;
  onFilterCategoryOnMap: (categoryId: SourceTagId) => void;
}

export function MobileProfileView({
  spots,
  categories,
  checkedIds,
  favoriteIds,
  user,
  profile,
  adminRole,
  syncStatus,
  onOpenSettings,
  onOpenAuth,
  onOpenClosedDays,
  onOpenAdminMedia,
  onOpenTeamManager,
  onGoToMap,
  onFilterCategoryOnMap
}: MobileProfileViewProps) {
  const { locale, t } = useI18n();
  const ms = getMobileStrings(locale);
  const isAdmin = adminRole !== null;

  const todayCode = getTodayWeekdayCode();
  const todayClosedCount = useMemo(
    () => spots.filter((s) => s.closedDays?.includes(todayCode)).length,
    [spots, todayCode]
  );

  const categoryProgress = useMemo(() => {
    return categories.map((cat) => {
      const catSpots = spots.filter((s) => s.sourceTag === cat.id);
      const done = catSpots.filter((s) => checkedIds.has(s.id)).length;
      return {
        cat,
        total: catSpots.length,
        done
      };
    });
  }, [categories, spots, checkedIds]);

  const unlockedCategories = categoryProgress.filter((c) => c.done > 0).length;
  const totalPct =
    spots.length > 0 ? Math.round((checkedIds.size / spots.length) * 100) : 0;

  return (
    <div
      className="fixed inset-0 z-25 bg-[#F7F5F0] overflow-y-auto"
      style={{
        paddingTop: 'env(safe-area-inset-top, 0px)',
        paddingBottom: 'calc(96px + env(safe-area-inset-bottom, 0px))'
      }}
    >
      <div className="px-4 pt-3 space-y-3.5 max-w-lg mx-auto">
        {/* Top bar with Admin shortcuts (Gallery + Collaborators) & Settings gear */}
        <div className="flex items-center justify-end gap-2">
          {isAdmin && (
            <button
              type="button"
              onClick={onOpenAdminMedia}
              aria-label={t.mediaManager}
              className="h-9 px-3 rounded-full bg-rose-50 border border-rose-200/80 text-rose-700 text-[11px] font-bold inline-flex items-center gap-1.5 shadow-xs active:scale-95 transition cursor-pointer"
            >
              <ImagePlus className="w-3.5 h-3.5 text-rose-600" />
              <span>{t.mediaManager}</span>
            </button>
          )}
          {adminRole === 'owner' && (
            <button
              type="button"
              onClick={onOpenTeamManager}
              className="h-9 px-3 rounded-full bg-indigo-50 border border-indigo-200/80 text-indigo-700 text-[11px] font-bold inline-flex items-center gap-1.5 shadow-xs active:scale-95 transition cursor-pointer"
            >
              <Users className="w-3.5 h-3.5 text-indigo-600" />
              <span>管理协作者</span>
            </button>
          )}
          <button
            type="button"
            onClick={onOpenSettings}
            aria-label={t.settings}
            className="w-10 h-10 rounded-full bg-white border border-slate-200/80 text-slate-700 flex items-center justify-center shadow-xs active:scale-95 transition cursor-pointer"
          >
            <Settings className="w-[19px] h-[19px]" />
          </button>
        </div>

        {/* Profile Identity Row */}
        <div
          onClick={onOpenAuth}
          className="flex items-center gap-3.5 px-1 cursor-pointer active:opacity-85 transition"
        >
          <div className={isAdmin ? 'dev-avatar-ring shrink-0' : 'shrink-0'}>
            <div className="w-16 h-16 rounded-full bg-white border-2 border-white shadow-sm overflow-hidden flex items-center justify-center text-xl font-bold text-rose-600">
              {profile.avatarUrl ? (
                <img
                  src={profile.avatarUrl}
                  alt={profile.nickname}
                  className="w-full h-full object-cover"
                />
              ) : (
                <span>{(profile.nickname || '莲').slice(0, 1)}</span>
              )}
            </div>
          </div>

          <div className="min-w-0 flex-1">
            <div className="flex items-center gap-1.5 flex-wrap">
              <span className="text-xl font-extrabold text-slate-900 truncate max-w-[160px]">
                {profile.nickname || '莲之空旅人'}
              </span>
              {adminRole === 'owner' && (
                <span className="dev-badge-pill px-2 py-0.5 rounded-full text-[10px] font-bold text-white shadow-xs">
                  {t.devBadge}
                </span>
              )}
              {adminRole === 'editor' && (
                <span className="px-2 py-0.5 rounded-full bg-indigo-600 text-[10px] font-bold text-white shadow-xs">
                  {t.editorBadge}
                </span>
              )}
              <Pencil className="w-3.5 h-3.5 text-slate-400 shrink-0" />
            </div>

            <div className="mt-0.5 text-xs text-slate-500 flex items-center gap-1.5 truncate">
              {user ? (
                <>
                  <Cloud className="w-3.5 h-3.5 text-emerald-600 shrink-0" />
                  <span className="truncate">
                    {profile.handle ? `@${profile.handle}` : user.email}
                  </span>
                </>
              ) : (
                <>
                  <CloudOff className="w-3.5 h-3.5 text-slate-400 shrink-0" />
                  <span>{ms.localOffline}</span>
                </>
              )}
            </div>
          </div>
        </div>

        {/* 3-stat compact bar */}
        <div className="flex items-center gap-5 px-1.5 pt-0.5">
          <div className="flex items-baseline gap-1">
            <span className="text-lg font-extrabold text-slate-900">
              {checkedIds.size}
            </span>
            <span className="text-xs text-slate-500">{ms.checkinStat}</span>
          </div>
          <div className="flex items-baseline gap-1">
            <span className="text-lg font-extrabold text-slate-900">
              {favoriteIds.size}
            </span>
            <span className="text-xs text-slate-500">{ms.favoriteStat}</span>
          </div>
          <div className="flex items-baseline gap-1">
            <span className="text-lg font-extrabold text-slate-900">
              {unlockedCategories}/{categories.length}
            </span>
            <span className="text-xs text-slate-500">{ms.categoryStat}</span>
          </div>
        </div>

        {/* Minimal Cloud Sync Entry Card */}
        <button
          type="button"
          onClick={onOpenAuth}
          className="w-full bg-white rounded-2xl p-3.5 border border-slate-200/70 shadow-xs flex items-center justify-between active:scale-[0.99] transition cursor-pointer"
        >
          <div className="flex items-center gap-2.5 min-w-0">
            <div
              className={`w-9 h-9 rounded-xl flex items-center justify-center shrink-0 ${
                user
                  ? 'bg-emerald-50 text-emerald-600'
                  : 'bg-rose-50 text-rose-600'
              }`}
            >
              <Cloud className="w-4 h-4" />
            </div>
            <div className="text-left min-w-0">
              <div className="text-xs font-bold text-slate-900">
                {user ? ms.cloudSynced : ms.signInSync}
              </div>
              <div className="text-[11px] text-slate-500 truncate">
                {user
                  ? syncStatus === 'syncing'
                    ? 'Syncing...'
                    : user.email
                  : ms.localOffline}
              </div>
            </div>
          </div>
          <span className="shrink-0 px-2.5 py-1 rounded-full bg-slate-100 text-[11px] font-semibold text-slate-700">
            {user ? ms.manageAccount : t.login}
          </span>
        </button>

        {/* 2-Column Quick Cards (Kanazawa Map + Closed Days Lookup) */}
        <div className="grid grid-cols-2 gap-2.5">
          <button
            type="button"
            onClick={onGoToMap}
            className="bg-white rounded-2xl p-3.5 border border-slate-200/70 shadow-xs flex items-center justify-between text-left active:scale-[0.98] transition cursor-pointer"
          >
            <div className="min-w-0">
              <div className="text-xs font-bold text-slate-900 truncate">
                {ms.kanazawaMapCard}
              </div>
              <div className="text-[11px] text-slate-500 mt-0.5">
                {ms.totalSpotsCount(spots.length)}
              </div>
            </div>
            <div className="w-8 h-8 rounded-full bg-rose-50 text-rose-600 flex items-center justify-center shrink-0">
              <Compass className="w-4 h-4" />
            </div>
          </button>

          <button
            type="button"
            onClick={onOpenClosedDays}
            className="bg-white rounded-2xl p-3.5 border border-slate-200/70 shadow-xs flex items-center justify-between text-left active:scale-[0.98] transition cursor-pointer"
          >
            <div className="min-w-0">
              <div className="text-xs font-bold text-slate-900 truncate">
                {ms.closedLookupCard}
              </div>
              <div className="text-[11px] text-amber-700 mt-0.5 truncate">
                {ms.todayClosedCount(todayClosedCount)}
              </div>
            </div>
            <div className="w-8 h-8 rounded-full bg-amber-50 text-amber-600 flex items-center justify-center shrink-0">
              <Calendar className="w-4 h-4" />
            </div>
          </button>
        </div>

        {/* Category Progress Card */}
        <div className="bg-white rounded-2xl p-4 border border-slate-200/70 shadow-xs">
          <div className="flex items-start justify-between gap-2">
            <div>
              <h2 className="text-sm font-bold text-slate-900">
                {ms.categoryProgressTitle}
              </h2>
              <p className="text-[11px] text-slate-400 mt-0.5">
                {ms.categoryProgressHint}
              </p>
            </div>
            <span className="text-sm font-extrabold text-rose-600">
              {totalPct}%
            </span>
          </div>

          {/* Overall progress bar */}
          <div className="mt-3 h-1.5 w-full rounded-full bg-rose-100 overflow-hidden">
            <div
              className="h-full rounded-full bg-rose-500 transition-all duration-300"
              style={{ width: `${Math.max(totalPct, checkedIds.size > 0 ? 3 : 0)}%` }}
            />
          </div>

          {/* Per-category rows */}
          <div className="mt-4 space-y-3">
            {categoryProgress.map(({ cat, total, done }) => {
              const pct = total > 0 ? Math.round((done / total) * 100) : 0;
              return (
                <button
                  key={cat.id}
                  type="button"
                  onClick={() => onFilterCategoryOnMap(cat.id)}
                  className="w-full flex items-center gap-3 text-left active:opacity-75 transition cursor-pointer"
                >
                  <span
                    className="w-8 h-8 rounded-full flex items-center justify-center text-white text-xs font-bold shrink-0"
                    style={{ backgroundColor: cat.color }}
                  >
                    {cat.short}
                  </span>
                  <div className="flex-1 min-w-0">
                    <div className="flex items-center justify-between text-xs">
                      <span className="font-semibold text-slate-800 truncate">
                        {t.categories[cat.id]?.label ?? cat.label}
                      </span>
                      <span className="text-[11px] font-mono text-slate-500 shrink-0 ml-2">
                        {done} / {total}
                      </span>
                    </div>
                    <div className="mt-1.5 h-1.5 w-full rounded-full bg-slate-100 overflow-hidden">
                      <div
                        className="h-full rounded-full transition-all duration-300"
                        style={{
                          width: `${pct}%`,
                          backgroundColor: cat.color
                        }}
                      />
                    </div>
                  </div>
                  <ChevronRight className="w-4 h-4 text-slate-300 shrink-0" />
                </button>
              );
            })}
          </div>
        </div>
      </div>
    </div>
  );
}
