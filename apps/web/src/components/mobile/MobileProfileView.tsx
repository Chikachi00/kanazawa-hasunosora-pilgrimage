import { useMemo } from 'react';
import {
  Settings,
  Pencil,
  Camera,
  Compass,
  Calendar,
  ChevronRight,
  ImagePlus,
  Users,
  Ticket
} from 'lucide-react';
import type { User } from '@supabase/supabase-js';
import type { CategoryConfig, SourceTagId, Spot } from '../../types';
import type { AdminRole, UserProfile } from '../../lib/supabase';
import { useI18n } from '../../i18n/LocaleContext';
import { getFeatureStrings } from '../../i18n/featureStrings';
import { getMobileStrings, getTodayWeekdayCode } from './mobileStrings';
import { KanazawaStampWallCard } from './MobileStampRituals';
import type { KanazawaLandmarkStamp } from '../../utils/kanazawaRituals';

interface MobileProfileViewProps {
  spots: Spot[];
  categories: CategoryConfig[];
  checkedIds: Set<string>;
  favoriteIds: Set<string>;
  unlockedStamps: Record<string, string>;
  user: User | null;
  profile: UserProfile;
  adminRole: AdminRole;
  syncStatus: 'idle' | 'syncing' | 'synced' | 'error';
  onOpenSettings: () => void;
  onOpenAuth: () => void;
  onOpenClosedDays: () => void;
  onOpenAdminMedia: () => void;
  onOpenTeamManager: () => void;
  onOpenWelcomeTicketTest?: () => void;
  onClickLandmarkStamp: (stamp: KanazawaLandmarkStamp, date: string | null, isPreview: boolean) => void;
  onGoToMap: () => void;
  onFilterCategoryOnMap: (categoryId: SourceTagId) => void;
}

export function MobileProfileView({
  spots,
  categories,
  checkedIds,
  favoriteIds,
  unlockedStamps,
  user,
  profile,
  adminRole,
  onOpenSettings,
  onOpenAuth,
  onOpenClosedDays,
  onOpenAdminMedia,
  onOpenTeamManager,
  onOpenWelcomeTicketTest,
  onClickLandmarkStamp,
  onGoToMap,
  onFilterCategoryOnMap
}: MobileProfileViewProps) {
  const { locale, t } = useI18n();
  const fs = getFeatureStrings(locale);
  const ms = getMobileStrings(locale);
  const isAdmin = adminRole !== null;

  const todayCode = getTodayWeekdayCode();
  const todayClosedCount = useMemo(
    () => spots.filter((s) => s.status !== 'closed_permanently' && s.closedDays?.includes(todayCode)).length,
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
  const validCheckedCount = useMemo(
    () => spots.filter((s) => checkedIds.has(s.id)).length,
    [spots, checkedIds]
  );
  const totalPct =
    spots.length > 0 ? Math.min(100, Math.round((validCheckedCount / spots.length) * 100)) : 0;

  return (
    <div
      className="fixed inset-0 z-25 bg-[#F7F7F5] overflow-y-auto"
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
              className="h-9 px-3 rounded-full bg-white border border-slate-200/80 text-slate-700 text-[11px] font-bold inline-flex items-center gap-1.5 shadow-xs active:scale-95 transition cursor-pointer"
            >
              <Users className="w-3.5 h-3.5 text-slate-600" />
              <span>{fs.manageCollabBtn}</span>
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

        {/* Profile Identity Row (App-matched with bottom-right camera badge) */}
        <div
          onClick={onOpenAuth}
          className="flex items-center gap-3.5 px-1 cursor-pointer active:opacity-85 transition"
        >
          <div className="relative shrink-0">
            <div className={isAdmin ? 'dev-avatar-ring' : ''}>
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
            <span className="absolute -right-0.5 -bottom-0.5 w-6 h-6 rounded-full bg-white border border-slate-200 shadow-xs flex items-center justify-center text-slate-600">
              <Camera className="w-3 h-3" />
            </span>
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
                <span className="px-2 py-0.5 rounded-full bg-slate-900 text-[10px] font-bold text-white shadow-xs">
                  {t.editorBadge}
                </span>
              )}
              <Pencil className="w-3.5 h-3.5 text-slate-400 shrink-0" />
            </div>

            <div className="mt-0.5 text-xs text-slate-500 truncate">
              {user
                ? profile.handle
                  ? `ID @${profile.handle}`
                  : user.email
                : ms.localOffline}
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

        {/* Kanazawa 5-Landmark Passport Stamp Wall */}
        <KanazawaStampWallCard
          unlockedStamps={unlockedStamps}
          isAdmin={isAdmin}
          onClickStamp={onClickLandmarkStamp}
        />

        {/* Developer Manual Welcome Ticket Test Entry */}
        {isAdmin && onOpenWelcomeTicketTest && (
          <button
            type="button"
            onClick={onOpenWelcomeTicketTest}
            className="w-full bg-white rounded-2xl px-4 py-3 border border-rose-200/70 shadow-xs flex items-center justify-between text-left active:scale-[0.99] transition cursor-pointer"
          >
            <div className="flex items-center gap-2.5 min-w-0">
              <span className="w-8 h-8 rounded-full bg-rose-50 text-rose-600 flex items-center justify-center shrink-0">
                <Ticket className="w-4 h-4" />
              </span>
              <div className="min-w-0">
                <div className="text-xs font-bold text-slate-900 truncate">
                  预览金泽站欢迎车票彩蛋
                </div>
                <div className="text-[11px] text-slate-400 truncate">
                  开发者测试入口 · 模拟抵达金泽站 1.5km 检票仪式
                </div>
              </div>
            </div>
            <ChevronRight className="w-4 h-4 text-slate-300 shrink-0" />
          </button>
        )}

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
