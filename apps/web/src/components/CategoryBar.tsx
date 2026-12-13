import type { CategoryConfig, SourceTagId } from '../types';

interface CategoryBarProps {
  categories: CategoryConfig[];
  activeCategories: Set<SourceTagId>;
  viewportCounts: Record<string, number>;
  onToggleCategory: (id: SourceTagId) => void;
  onResetCategories: () => void;
}

export function CategoryBar({
  categories,
  activeCategories,
  viewportCounts,
  onToggleCategory,
  onResetCategories
}: CategoryBarProps) {
  const hasFilter = activeCategories.size > 0;

  return (
    <div
      role="group"
      aria-label="按出处分类筛选"
      className="flex flex-col items-start gap-1.5 pointer-events-auto max-w-full"
    >
      <div className="flex items-center gap-1.5 overflow-x-auto no-scrollbar py-0.5 px-0.5 max-w-full">
        {categories.map((cat) => {
          const isActive = activeCategories.has(cat.id);
          const count = viewportCounts[cat.id] ?? 0;
          const isDimmed = hasFilter && !isActive;

          return (
            <button
              key={cat.id}
              type="button"
              aria-pressed={isActive}
              aria-label={`${cat.fullLabel}，当前视野 ${count} 处`}
              onClick={() => onToggleCategory(cat.id)}
              title={`${cat.fullLabel}（当前视野 ${count} 处）`}
              className={`relative shrink-0 w-10 h-10 rounded-full flex items-center justify-center font-bold shadow-sm transition-[transform,opacity,box-shadow] duration-200 ease-out active:scale-95 cursor-pointer border-2 border-white ${
                isActive
                  ? 'ring-2 ring-blue-500/90 shadow-md -translate-y-0.5'
                  : isDimmed
                    ? 'opacity-40 grayscale-[35%] hover:opacity-85 hover:-translate-y-0.5'
                    : 'hover:shadow-md hover:-translate-y-0.5'
              }`}
              style={{
                backgroundColor: cat.color,
                color: '#FFFFFF',
                fontSize: cat.short.length > 1 ? '10px' : '14px'
              }}
            >
              <span className="leading-none select-none">{cat.short}</span>
              <span
                className="tabular-nums absolute -bottom-0.5 -right-0.5 min-w-[18px] h-[16px] px-1 rounded-full text-[10px] font-bold flex items-center justify-center shadow-sm border border-white/90"
                style={{
                  backgroundColor: isActive ? '#2563EB' : count > 0 ? '#0f172a' : '#94a3b8',
                  color: '#ffffff'
                }}
              >
                {count}
              </span>
            </button>
          );
        })}
      </div>

      {/* Signature Anitabi blue "清除筛选" pill underneath when filtered */}
      {hasFilter && (
        <button
          type="button"
          onClick={onResetCategories}
          className="animate-pill-reveal px-2.5 py-0.5 rounded-full bg-blue-600 hover:bg-blue-700 text-white text-[11px] font-semibold shadow-sm transition-colors cursor-pointer"
        >
          清除筛选
        </button>
      )}
    </div>
  );
}
