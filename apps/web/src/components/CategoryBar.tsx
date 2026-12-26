import { useRef, useState } from 'react';
import gsap from 'gsap';
import { useGSAP } from '@gsap/react';
import type { CategoryConfig, SourceTagId } from '../types';
import { useI18n } from '../i18n/LocaleContext';
import { useFastTap } from '../utils/useFastTap';

gsap.registerPlugin(useGSAP);

interface CategoryBarProps {
  categories: CategoryConfig[];
  activeCategories: Set<SourceTagId>;
  viewportCounts: Record<string, number>;
  onToggleCategory: (id: SourceTagId) => void;
  onResetCategories: () => void;
}

// 3-3-3 unit order: CB (花帆/梢/吟子) -> mcp (瑠璃乃/慈/姬芽) -> dc (沙耶香/缀理/小铃)
const CATEGORY_META: Record<SourceTagId, { src: string; member: string; plate: string }> = {
  activity: { src: './avatars/kaho.png', member: '花帆', plate: '活动' },
  prep: { src: './avatars/kozue.png', member: '梢', plate: '准备莲' },
  card: { src: './avatars/ginko.png', member: '吟子', plate: '卡面' },
  art: { src: './avatars/rurino.png', member: '瑠璃乃', plate: '插画' },
  video: { src: './avatars/megumi.png', member: '慈', plate: 'PV' },
  wxm: { src: './avatars/hime.png', member: '姬芽', plate: 'W×M' },
  seiyuu: { src: './avatars/sayaka.png', member: '沙耶香', plate: '声优' },
  collab: { src: './avatars/tsuzuri.png', member: '缀理', plate: '联动' },
  other: { src: './avatars/kosuzu.png', member: '小铃', plate: '其他' }
};

const LIGHT_ACCENT_IDS = new Set<SourceTagId>(['activity', 'other']);

function getBadgeTextColor(cat: CategoryConfig): string {
  return LIGHT_ACCENT_IDS.has(cat.id) ? '#291C07' : '#FFFFFF';
}

function getReadableOnWhite(cat: CategoryConfig): string {
  return LIGHT_ACCENT_IDS.has(cat.id) ? '#9A6700' : cat.color;
}

export function CategoryBar({
  categories,
  activeCategories,
  viewportCounts,
  onToggleCategory,
  onResetCategories
}: CategoryBarProps) {
  const { t } = useI18n();
  const [hoveredCat, setHoveredCat] = useState<CategoryConfig | null>(null);
  const barRef = useRef<HTMLDivElement | null>(null);
  const hasFilter = activeCategories.size > 0;
  const fastTap = useFastTap<string>(12);

  useGSAP(
    () => {
      const mm = gsap.matchMedia();
      mm.add('(prefers-reduced-motion: no-preference)', () => {
        gsap.from('.cat-anim-item', {
          autoAlpha: 0,
          y: -8,
          duration: 0.34,
          stagger: 0.032,
          ease: 'power3.out',
          clearProps: 'transform,opacity,visibility'
        });
      });
      return () => mm.revert();
    },
    { scope: barRef }
  );

  return (
    <div
      ref={barRef}
      role="group"
      aria-label="按出处分类筛选"
      className="flex flex-col items-start gap-1.5 pointer-events-auto max-w-full"
    >
      {/* Mobile (< 640px): Sleek horizontal avatar + label + count pills */}
      <div className="flex sm:hidden items-center gap-2 overflow-x-auto no-scrollbar py-0.5 px-0.5 max-w-full">
        {categories.map((cat) => {
          const isActive = activeCategories.has(cat.id);
          const count = viewportCounts[cat.id] ?? 0;
          const isDimmed = hasFilter && !isActive;
          const meta = CATEGORY_META[cat.id];
          const tr = t.categories[cat.id];

          return (
            <button
              key={cat.id}
              type="button"
              aria-pressed={isActive}
              aria-label={`${tr.fullLabel} ${t.spotsCount(count)}`}
              {...fastTap(`m-${cat.id}`, () => onToggleCategory(cat.id))}
              className={`cat-anim-item shrink-0 h-9 pl-1 pr-2 rounded-full flex items-center gap-1.5 cursor-pointer active:scale-95 transition-[transform,opacity,border-color,box-shadow] duration-200 ${
                isActive
                  ? 'bg-white border-2 shadow-md'
                  : `hud-surface ${isDimmed ? 'opacity-50' : ''}`
              }`}
              style={
                isActive
                  ? { borderColor: cat.color, boxShadow: `0 3px 10px ${cat.color}30` }
                  : undefined
              }
            >
              <span
                className="w-7 h-7 rounded-full overflow-hidden shrink-0 bg-white border"
                style={{ borderColor: `${cat.color}66` }}
              >
                <img src={meta.src} alt={tr.member} className="w-full h-full object-cover" />
              </span>
              <span className="text-xs font-bold text-slate-800 whitespace-nowrap">
                {tr.label}
              </span>
              <span
                className="tabular-nums min-w-[22px] h-5 px-1.5 rounded-full text-[11px] font-bold flex items-center justify-center"
                style={{
                  backgroundColor: isActive ? cat.color : cat.bgColor,
                  color: isActive ? getBadgeTextColor(cat) : getReadableOnWhite(cat)
                }}
              >
                {count}
              </span>
            </button>
          );
        })}
      </div>

      {/* Desktop (>= 640px): Unobstructed HD chibi avatar + crisp bottom nameplate + click-to-expand pill */}
      <div className="hidden sm:flex items-start gap-2.5 overflow-x-auto no-scrollbar py-1 px-1 max-w-full">
        {categories.map((cat) => {
          const isActive = activeCategories.has(cat.id);
          const count = viewportCounts[cat.id] ?? 0;
          const isDimmed = hasFilter && !isActive;
          const meta = CATEGORY_META[cat.id];
          const tr = t.categories[cat.id];

          if (isActive) {
            return (
              <button
                key={cat.id}
                type="button"
                aria-pressed={true}
                aria-label={`${tr.fullLabel} ${t.spotsCount(count)}`}
                onClick={() => onToggleCategory(cat.id)}
                onMouseEnter={() => setHoveredCat(cat)}
                onMouseLeave={() => setHoveredCat((prev) => (prev?.id === cat.id ? null : prev))}
                className="animate-pill-reveal shrink-0 h-11 mt-0.5 pl-1.5 pr-3 rounded-full bg-white/95 backdrop-blur-md flex items-center gap-2 cursor-pointer border-2 active:scale-95 transition-[transform,box-shadow] duration-200"
                style={{
                  borderColor: cat.color,
                  boxShadow: `0 4px 14px ${cat.color}38`
                }}
              >
                <span className="w-8 h-8 rounded-full overflow-hidden shrink-0 bg-white border border-slate-100 shadow-xs">
                  <img src={meta.src} alt={tr.member} className="w-full h-full object-cover" />
                </span>
                <span className="flex flex-col items-start leading-tight text-left">
                  <span className="text-xs font-bold text-slate-900 whitespace-nowrap">
                    {tr.label}
                  </span>
                  <span
                    className="tabular-nums text-[10px] font-semibold whitespace-nowrap"
                    style={{ color: getReadableOnWhite(cat) }}
                  >
                    {tr.member} · {t.spotsCount(count)}
                  </span>
                </span>
              </button>
            );
          }

          return (
            <button
              key={cat.id}
              type="button"
              aria-pressed={false}
              aria-label={`${tr.fullLabel} ${t.spotsCount(count)}`}
              onClick={() => onToggleCategory(cat.id)}
              onMouseEnter={() => setHoveredCat(cat)}
              onMouseLeave={() => setHoveredCat((prev) => (prev?.id === cat.id ? null : prev))}
              className={`cat-anim-item group relative shrink-0 flex flex-col items-center cursor-pointer transition-[transform,opacity,filter] duration-200 ease-out hover:-translate-y-0.5 active:scale-95 ${
                isDimmed ? 'opacity-45 grayscale-[30%] hover:opacity-95' : ''
              }`}
            >
              {/* Clean 100% unobstructed chibi avatar */}
              <span className="relative block w-11 h-11">
                <span
                  className="block w-full h-full rounded-full overflow-hidden border-2 bg-white shadow-sm group-hover:shadow-md transition-shadow"
                  style={{ borderColor: cat.color }}
                >
                  <img src={meta.src} alt={tr.member} className="w-full h-full object-cover" />
                </span>
                <span
                  className="tabular-nums absolute -top-1 -right-1 min-w-[18px] h-[16px] px-1 rounded-full text-[10px] font-bold flex items-center justify-center shadow-xs border border-white"
                  style={{
                    backgroundColor: count > 0 ? cat.color : '#94a3b8',
                    color: count > 0 ? getBadgeTextColor(cat) : '#FFFFFF'
                  }}
                >
                  {count}
                </span>
              </span>

              {/* Crisp white frosted nameplate tucked below circle */}
              <span
                className="-mt-1.5 relative z-10 px-1.5 py-[1px] rounded-full bg-white/95 backdrop-blur-sm border shadow-xs text-[10px] font-bold text-slate-800 leading-tight whitespace-nowrap select-none"
                style={{ borderColor: `${cat.color}66` }}
              >
                {tr.plate}
              </span>
            </button>
          );
        })}
      </div>

      {/* Action / Instant Tooltip Row */}
      {(hasFilter || hoveredCat) && (
        <div className="flex items-center gap-2">
          {hasFilter && (
            <button
              type="button"
              onClick={onResetCategories}
              className="animate-pill-reveal px-3 py-0.5 rounded-full bg-rose-600 hover:bg-rose-700 active:scale-95 text-white text-[11px] font-semibold shadow-sm transition-[background-color,transform] cursor-pointer"
            >
              {t.clearFilter}
            </button>
          )}
          {hoveredCat && (
            <span className="hidden sm:inline-flex animate-pill-reveal items-center gap-1.5 px-2.5 py-0.5 rounded-full bg-white/92 backdrop-blur-md border border-slate-200/80 shadow-xs text-[11px] font-medium text-slate-700">
              <span
                className="w-2 h-2 rounded-full shrink-0"
                style={{ backgroundColor: hoveredCat.color }}
              />
              <span>
                {t.categories[hoveredCat.id].fullLabel} · {t.spotsCount(viewportCounts[hoveredCat.id] ?? 0)}
              </span>
            </span>
          )}
        </div>
      )}
    </div>
  );
}
