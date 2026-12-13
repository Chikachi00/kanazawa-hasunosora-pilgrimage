import type { CategoryConfig, SourceTagId } from '../types';

interface CategoryBarProps {
  categories: CategoryConfig[];
  activeCategories: Set<SourceTagId>;
  viewportCounts: Record<string, number>;
  onToggleCategory: (id: SourceTagId) => void;
  onResetCategories: () => void;
}

const CATEGORY_AVATARS: Record<SourceTagId, { src: string; member: string }> = {
  activity: { src: './avatars/tsuzuri.png', member: '缀理' },
  prep: { src: './avatars/kaho.png', member: '花帆' },
  card: { src: './avatars/kozue.png', member: '梢' },
  art: { src: './avatars/sayaka.png', member: '沙耶香' },
  video: { src: './avatars/ginko.png', member: '吟子' },
  wxm: { src: './avatars/rurino.png', member: '瑠璃乃' },
  seiyuu: { src: './avatars/kosuzu.png', member: '小铃' },
  collab: { src: './avatars/hime.png', member: '姬芽' },
  other: { src: './avatars/megumi.png', member: '慈' }
};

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
      <div className="flex items-center gap-2 overflow-x-auto no-scrollbar py-1 px-1 max-w-full">
        {categories.map((cat) => {
          const isActive = activeCategories.has(cat.id);
          const count = viewportCounts[cat.id] ?? 0;
          const isDimmed = hasFilter && !isActive;
          const avatar = CATEGORY_AVATARS[cat.id];

          if (isActive) {
            return (
              <button
                key={cat.id}
                type="button"
                aria-pressed={true}
                aria-label={`取消筛选 ${cat.fullLabel}，当前视野 ${count} 处`}
                onClick={() => onToggleCategory(cat.id)}
                title={`${cat.fullLabel}（当前视野 ${count} 处）`}
                className="animate-pill-reveal shrink-0 h-11 pl-1.5 pr-3 rounded-full bg-white/95 backdrop-blur-md flex items-center gap-2 cursor-pointer border-2 active:scale-95 transition-[transform,box-shadow] duration-200"
                style={{
                  borderColor: cat.color,
                  boxShadow: `0 4px 14px ${cat.color}38`
                }}
              >
                <span className="w-8 h-8 rounded-full overflow-hidden shrink-0 bg-white border border-slate-100 shadow-xs">
                  <img
                    src={avatar.src}
                    alt={avatar.member}
                    className="w-full h-full object-cover"
                  />
                </span>
                <span className="flex flex-col items-start leading-tight text-left">
                  <span className="text-xs font-bold text-slate-900 whitespace-nowrap">
                    {cat.label}
                  </span>
                  <span
                    className="tabular-nums text-[10px] font-semibold whitespace-nowrap"
                    style={{ color: cat.color }}
                  >
                    {avatar.member} · {count} 处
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
              aria-label={`${cat.fullLabel}，当前视野 ${count} 处`}
              onClick={() => onToggleCategory(cat.id)}
              title={`${cat.fullLabel}（${avatar.member} · 当前视野 ${count} 处）`}
              className={`group relative shrink-0 w-11 h-11 rounded-full cursor-pointer transition-[transform,opacity,filter] duration-200 ease-out hover:-translate-y-0.5 active:scale-95 ${
                isDimmed ? 'opacity-45 grayscale-[35%] hover:opacity-90' : ''
              }`}
            >
              <span
                className="relative block w-full h-full rounded-full overflow-hidden border-2 bg-white shadow-sm group-hover:shadow-md transition-shadow"
                style={{ borderColor: cat.color }}
              >
                <img
                  src={avatar.src}
                  alt={avatar.member}
                  className="w-full h-full object-cover"
                />
                {/* Crisp bottom label strip */}
                <span
                  className="absolute inset-x-0 bottom-0 py-[2px] text-[10px] font-bold text-white text-center leading-none select-none"
                  style={{
                    background:
                      'linear-gradient(to top, rgba(15, 23, 42, 0.84) 0%, rgba(15, 23, 42, 0.42) 75%, transparent 100%)'
                  }}
                >
                  {cat.short}
                </span>
              </span>

              {/* Non-overlapping top-right counter badge */}
              <span
                className="tabular-nums absolute -top-1 -right-1 min-w-[18px] h-[16px] px-1 rounded-full text-[10px] font-bold text-white flex items-center justify-center shadow-xs border border-white"
                style={{
                  backgroundColor: count > 0 ? cat.color : '#94a3b8'
                }}
              >
                {count}
              </span>
            </button>
          );
        })}
      </div>

      {/* Clear filter pill underneath when active */}
      {hasFilter && (
        <button
          type="button"
          onClick={onResetCategories}
          className="animate-pill-reveal px-3 py-0.5 rounded-full bg-rose-600 hover:bg-rose-700 active:scale-95 text-white text-[11px] font-semibold shadow-sm transition-[background-color,transform] cursor-pointer"
        >
          ✕ 清除筛选
        </button>
      )}
    </div>
  );
}
