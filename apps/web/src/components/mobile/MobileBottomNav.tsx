import { useRef } from 'react';
import { Map as MapIcon, Heart, User } from 'lucide-react';
import { useI18n } from '../../i18n/LocaleContext';
import { getMobileStrings } from './mobileStrings';

export type MobileTabId = 'map' | 'favorites' | 'profile';

interface MobileBottomNavProps {
  activeTab: MobileTabId;
  favoriteCount: number;
  onSelectTab: (tab: MobileTabId) => void;
}

const TABS: Array<{ id: MobileTabId; icon: typeof MapIcon }> = [
  { id: 'map', icon: MapIcon },
  { id: 'favorites', icon: Heart },
  { id: 'profile', icon: User }
];

export function MobileBottomNav({
  activeTab,
  favoriteCount,
  onSelectTab
}: MobileBottomNavProps) {
  const { locale } = useI18n();
  const ms = getMobileStrings(locale);
  const tapRef = useRef<{ id: MobileTabId | null; x: number; y: number; firedAt: number }>({
    id: null,
    x: 0,
    y: 0,
    firedAt: 0
  });

  const activeIndex = Math.max(
    0,
    TABS.findIndex((item) => item.id === activeTab)
  );

  const labels: Record<MobileTabId, string> = {
    map: ms.tabMap,
    favorites: ms.tabFavorites,
    profile: ms.tabProfile
  };

  return (
    <nav
      aria-label="主导航"
      className="fixed left-4 right-4 z-30 mx-auto max-w-[380px] pointer-events-auto"
      style={{ bottom: 'calc(12px + env(safe-area-inset-bottom, 0px))' }}
    >
      <div className="hud-surface relative grid grid-cols-3 p-1.5 rounded-full shadow-[0_12px_32px_rgba(15,23,42,0.14)]">
        {/* Continuous GPU-translated sliding white capsule (StageLog / Kotlin replica) */}
        <div
          aria-hidden="true"
          className="pointer-events-none absolute top-1.5 bottom-1.5 left-1.5 w-[calc((100%-12px)/3)] rounded-full bg-white shadow-[0_2px_10px_rgba(15,23,42,0.09)] transition-transform duration-300 ease-[cubic-bezier(0.22,1,0.36,1)] will-change-transform"
          style={{
            transform: `translate3d(${activeIndex * 100}%, 0, 0)`
          }}
        />

        {TABS.map(({ id, icon: Icon }) => {
          const isActive = id === activeTab;
          return (
            <button
              key={id}
              type="button"
              onPointerDown={(e) => {
                if (e.pointerType === 'mouse' && e.button !== 0) return;
                tapRef.current.id = id;
                tapRef.current.x = e.clientX;
                tapRef.current.y = e.clientY;
              }}
              onPointerCancel={() => {
                tapRef.current.id = null;
              }}
              onPointerUp={(e) => {
                if (e.pointerType === 'mouse') return;
                if (tapRef.current.id !== id) return;
                const dist = Math.hypot(e.clientX - tapRef.current.x, e.clientY - tapRef.current.y);
                tapRef.current.id = null;
                if (dist < 18) {
                  tapRef.current.firedAt = performance.now();
                  onSelectTab(id);
                }
              }}
              onClick={() => {
                if (performance.now() - tapRef.current.firedAt < 400) return;
                onSelectTab(id);
              }}
              aria-current={isActive ? 'page' : undefined}
              className={`relative z-10 flex flex-col items-center justify-center gap-0.5 h-[48px] rounded-full cursor-pointer touch-manipulation select-none transition-colors duration-200 ${
                isActive ? 'text-rose-600' : 'text-slate-500 active:text-slate-800'
              }`}
            >
              <span className="relative">
                <Icon
                  className="w-[19px] h-[19px]"
                  strokeWidth={isActive ? 2.4 : 1.9}
                  fill={isActive && id === 'favorites' ? 'currentColor' : 'none'}
                />
                {id === 'favorites' && favoriteCount > 0 && !isActive && (
                  <span className="absolute -top-1 -right-2 min-w-[14px] h-[14px] px-1 rounded-full bg-rose-500 text-white text-[9px] font-bold flex items-center justify-center leading-none">
                    {favoriteCount > 99 ? '99' : favoriteCount}
                  </span>
                )}
              </span>
              <span
                className={`text-[10px] leading-none ${
                  isActive ? 'font-bold' : 'font-medium'
                }`}
              >
                {labels[id]}
              </span>
            </button>
          );
        })}
      </div>
    </nav>
  );
}
