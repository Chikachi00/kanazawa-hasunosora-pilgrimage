import { useEffect, useRef, useState } from 'react';
import { MapPin, Calendar, CheckCircle2, ChevronDown, Download, User as UserIcon, ImagePlus } from 'lucide-react';
import type { User } from '@supabase/supabase-js';
import type { AdminRole, UserProfile } from '../lib/supabase';
import type { RegionConfig, WeekdayCode } from '../types';
import { WEEKDAYS } from '../constants/basemaps';

interface TopRightToolbarProps {
  regions: RegionConfig[];
  currentRegionId: string;
  selectedWeekday: WeekdayCode | null;
  checkedCount: number;
  totalSpots: number;
  user: User | null;
  profile: UserProfile;
  adminRole: AdminRole;
  onJumpTo: (lat: number, lng: number, zoom: number, regionId: string) => void;
  onSelectWeekday: (day: WeekdayCode | null) => void;
  onExportCheckins: () => void;
  onOpenAuth: () => void;
  onOpenAdminMedia: () => void;
}

export function TopRightToolbar({
  regions,
  currentRegionId,
  selectedWeekday,
  checkedCount,
  totalSpots,
  user,
  profile,
  adminRole,
  onJumpTo,
  onSelectWeekday,
  onExportCheckins,
  onOpenAuth,
  onOpenAdminMedia
}: TopRightToolbarProps) {
  const isAdmin = adminRole !== null;
  const [regionMenuOpen, setRegionMenuOpen] = useState(false);
  const [dayMenuOpen, setDayMenuOpen] = useState(false);
  const toolbarRef = useRef<HTMLDivElement | null>(null);

  useEffect(() => {
    if (!regionMenuOpen && !dayMenuOpen) return;
    const onPointerDown = (e: MouseEvent) => {
      if (toolbarRef.current && !toolbarRef.current.contains(e.target as Node)) {
        setRegionMenuOpen(false);
        setDayMenuOpen(false);
      }
    };
    const onKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'Escape') {
        setRegionMenuOpen(false);
        setDayMenuOpen(false);
      }
    };
    window.addEventListener('mousedown', onPointerDown);
    window.addEventListener('keydown', onKeyDown);
    return () => {
      window.removeEventListener('mousedown', onPointerDown);
      window.removeEventListener('keydown', onKeyDown);
    };
  }, [regionMenuOpen, dayMenuOpen]);

  const currentRegion = regions.find((r) => r.id === currentRegionId) ?? regions[0];
  const currentDayLabel = selectedWeekday
    ? WEEKDAYS.find((w) => w.code === selectedWeekday)?.label
    : '营业日';

  return (
    <div ref={toolbarRef} className="flex items-center gap-1.5 pointer-events-auto">
      {/* City / Sub-area quick jump */}
      <div className="relative">
        <button
          type="button"
          aria-haspopup="menu"
          aria-expanded={regionMenuOpen}
          onClick={() => {
            setRegionMenuOpen((v) => !v);
            setDayMenuOpen(false);
          }}
          className="hud-surface h-9 px-3 rounded-xl text-xs font-semibold text-slate-800 inline-flex items-center gap-1.5 hover:bg-white active:scale-[0.98] transition-[background-color,transform] cursor-pointer"
        >
          <MapPin className="w-3.5 h-3.5 text-rose-600" />
          <span>{currentRegion?.name ?? '金泽市'}</span>
          <ChevronDown className="w-3.5 h-3.5 text-slate-400" />
        </button>

        {regionMenuOpen && (
          <div role="menu" className="hud-popover animate-menu-pop absolute right-0 mt-1.5 w-64 max-h-[70vh] overflow-y-auto rounded-xl p-2 z-40">
            <div className="px-2 py-1 text-[10px] font-bold uppercase tracking-wider text-slate-400">
              默认区域 · 金泽 9 大片区
            </div>
            {regions
              .filter((r) => r.id === 'kanazawa')
              .map((kz) => (
                <div key={kz.id} className="space-y-0.5 mb-2">
                  <button
                    type="button"
                    onClick={() => {
                      onJumpTo(kz.lat, kz.lng, kz.zoom, kz.id);
                      setRegionMenuOpen(false);
                    }}
                    className="w-full text-left px-2.5 py-1.5 rounded-lg text-xs font-bold text-rose-700 bg-rose-50 hover:bg-rose-100 cursor-pointer"
                  >
                    金泽市全景（默认）
                  </button>
                  <div className="grid grid-cols-1 gap-0.5 pl-1">
                    {kz.subAreas?.map((sub) => (
                      <button
                        key={sub.id}
                        type="button"
                        onClick={() => {
                          onJumpTo(sub.lat, sub.lng, sub.zoom, kz.id);
                          setRegionMenuOpen(false);
                        }}
                        className="w-full text-left px-2.5 py-1.5 rounded-lg text-xs text-slate-700 hover:bg-slate-100 cursor-pointer"
                      >
                        {sub.name}
                      </button>
                    ))}
                  </div>
                </div>
              ))}

            <div className="px-2 py-1 text-[10px] font-bold uppercase tracking-wider text-slate-400 border-t border-slate-100 pt-2">
              其他城市跳转
            </div>
            <div className="grid grid-cols-2 gap-1">
              {regions
                .filter((r) => r.id !== 'kanazawa')
                .map((r) => (
                  <button
                    key={r.id}
                    type="button"
                    onClick={() => {
                      onJumpTo(r.lat, r.lng, r.zoom, r.id);
                      setRegionMenuOpen(false);
                    }}
                    className={`text-left px-2.5 py-1.5 rounded-lg text-xs cursor-pointer transition-colors ${
                      currentRegionId === r.id
                        ? 'bg-slate-800 text-white font-semibold'
                        : 'text-slate-700 hover:bg-slate-100'
                    }`}
                  >
                    <div>{r.name}</div>
                    <div className="text-[10px] opacity-65">{r.group}</div>
                  </button>
                ))}
            </div>
          </div>
        )}
      </div>

      {/* Weekday closed-day checker */}
      <div className="relative">
        <button
          type="button"
          aria-haspopup="menu"
          aria-expanded={dayMenuOpen}
          onClick={() => {
            setDayMenuOpen((v) => !v);
            setRegionMenuOpen(false);
          }}
          className={`h-9 px-2.5 rounded-xl text-xs font-medium inline-flex items-center gap-1 active:scale-[0.98] transition-[background-color,transform] cursor-pointer ${
            selectedWeekday
              ? 'bg-amber-50 border border-amber-300 text-amber-800 shadow-sm'
              : 'hud-surface text-slate-700 hover:bg-white'
          }`}
          title="查看指定星期几的定休日提醒"
        >
          <Calendar className="w-3.5 h-3.5" />
          <span className="hidden sm:inline">{currentDayLabel}</span>
        </button>

        {dayMenuOpen && (
          <div role="menu" className="hud-popover animate-menu-pop absolute right-0 mt-1.5 w-36 rounded-xl p-1.5 z-40">
            <button
              type="button"
              onClick={() => {
                onSelectWeekday(null);
                setDayMenuOpen(false);
              }}
              className={`w-full text-left px-2.5 py-1.5 rounded-lg text-xs cursor-pointer ${
                selectedWeekday === null
                  ? 'bg-slate-800 text-white font-semibold'
                  : 'text-slate-700 hover:bg-slate-100'
              }`}
            >
              不限（关闭提醒）
            </button>
            {WEEKDAYS.map((w) => (
              <button
                key={w.code}
                type="button"
                onClick={() => {
                  onSelectWeekday(w.code);
                  setDayMenuOpen(false);
                }}
                className={`w-full text-left px-2.5 py-1.5 rounded-lg text-xs cursor-pointer ${
                  selectedWeekday === w.code
                    ? 'bg-amber-500 text-white font-semibold'
                    : 'text-slate-700 hover:bg-slate-100'
                }`}
              >
                {w.label}巡礼
              </button>
            ))}
          </div>
        )}
      </div>

      {/* Check-in progress pill + export */}
      <button
        type="button"
        onClick={onExportCheckins}
        title="点击导出打卡进度 JSON"
        className="hud-surface tabular-nums hidden md:inline-flex h-9 px-2.5 rounded-xl text-xs font-semibold text-slate-700 items-center gap-1.5 hover:bg-white active:scale-[0.98] transition-[background-color,transform] cursor-pointer"
      >
        <CheckCircle2 className="w-3.5 h-3.5 text-emerald-600" />
        <span>
          {checkedCount}/{totalSpots}
        </span>
        <Download className="w-3 h-3 text-slate-400" />
      </button>

      {/* Admin-only Global Media Manager Entry */}
      {isAdmin && (
        <button
          type="button"
          onClick={onOpenAdminMedia}
          title="管理员全站巡礼图库管理"
          className="h-9 px-2.5 rounded-xl bg-rose-600 hover:bg-rose-700 text-white shadow-md text-xs font-semibold inline-flex items-center gap-1.5 cursor-pointer transition-colors"
        >
          <ImagePlus className="w-3.5 h-3.5" />
          <span className="hidden sm:inline">图库管理</span>
        </button>
      )}

      {/* Account / Cloud Sync Login Button */}
      <button
        type="button"
        onClick={onOpenAuth}
        title={
          user
            ? `${isAdmin ? '[开发者] ' : ''}已登录：${profile.nickname || user.email}`
            : '登录账号同步巡礼进度'
        }
        className={`h-9 pl-1.5 pr-2.5 rounded-xl backdrop-blur-md shadow-md border text-xs font-semibold inline-flex items-center gap-1.5 cursor-pointer transition-colors ${
          user && isAdmin
            ? 'bg-gradient-to-r from-white/98 to-rose-50/95 border-rose-200/90 text-slate-800 hover:bg-white'
            : user
              ? 'bg-white/95 border-emerald-200 text-slate-800 hover:bg-white'
              : 'bg-white/95 border-slate-200/80 text-slate-800 hover:bg-white pl-2.5'
        }`}
      >
        {user && profile.avatarUrl ? (
          <span className={isAdmin ? 'dev-avatar-ring inline-flex shrink-0' : 'inline-flex shrink-0'}>
            <img
              src={profile.avatarUrl}
              alt="头像"
              referrerPolicy="no-referrer"
              className={`w-6 h-6 rounded-full object-cover ${
                isAdmin ? 'ring-1 ring-white' : 'border border-slate-200'
              }`}
            />
          </span>
        ) : (
          <UserIcon className="w-3.5 h-3.5" />
        )}
        <span className="max-w-[78px] truncate">
          {user ? (profile.nickname || user.email?.split('@')[0] || '已登录') : '登录'}
        </span>
        {user && isAdmin && (
          <span className="dev-badge-pill hidden sm:inline-flex items-center px-1.5 py-0.5 rounded-full text-[9px] font-extrabold tracking-wider text-white leading-none shadow-xs">
            {adminRole === 'owner' ? 'DEV' : '协作者'}
          </span>
        )}
      </button>
    </div>
  );
}
