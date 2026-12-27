interface SpotFocusEditorPanelProps {
  photoIndex: number;
  focusX: number;
  focusY: number;
  saving: boolean;
  onChangeX: (x: number) => void;
  onChangeY: (y: number) => void;
  onCancel: () => void;
  onSave: () => Promise<void>;
}

const FOCUS_PRESETS = [
  { label: '偏上 (人像)', x: 50, y: 18 },
  { label: '居中', x: 50, y: 50 },
  { label: '偏下', x: 50, y: 82 }
];

export function SpotFocusEditorPanel({
  photoIndex,
  focusX,
  focusY,
  saving,
  onChangeX,
  onChangeY,
  onCancel,
  onSave
}: SpotFocusEditorPanelProps) {
  return (
    <div className="space-y-2.5 bg-rose-50/70 p-3 rounded-xl border border-rose-200/80">
      <div className="flex items-center justify-between">
        <span className="text-[11px] font-bold text-rose-800">
          调整第 {photoIndex + 1} 张图的截取位置（实时预览上方）
        </span>
        <span className="text-[10px] font-mono text-rose-600">
          {focusX}% {focusY}%
        </span>
      </div>

      <div className="flex items-center gap-1.5">
        {FOCUS_PRESETS.map((preset) => (
          <button
            key={preset.label}
            type="button"
            onClick={() => {
              onChangeX(preset.x);
              onChangeY(preset.y);
            }}
            className="px-2 py-0.5 rounded-md bg-white hover:bg-rose-100 border border-rose-200 text-[10px] font-semibold text-rose-700 cursor-pointer"
          >
            {preset.label}
          </button>
        ))}
      </div>

      <div className="space-y-1.5">
        <label className="flex items-center gap-2 text-[11px] text-slate-700">
          <span className="w-8 shrink-0">上下</span>
          <input
            type="range"
            min={0}
            max={100}
            value={focusY}
            onChange={(e) => onChangeY(Number(e.target.value))}
            className="flex-1 accent-rose-600 cursor-pointer"
          />
          <span className="w-8 text-right font-mono text-[10px]">{focusY}%</span>
        </label>
        <label className="flex items-center gap-2 text-[11px] text-slate-700">
          <span className="w-8 shrink-0">左右</span>
          <input
            type="range"
            min={0}
            max={100}
            value={focusX}
            onChange={(e) => onChangeX(Number(e.target.value))}
            className="flex-1 accent-rose-600 cursor-pointer"
          />
          <span className="w-8 text-right font-mono text-[10px]">{focusX}%</span>
        </label>
      </div>

      <div className="flex items-center justify-end gap-1.5">
        <button
          type="button"
          onClick={onCancel}
          className="px-2.5 py-1 rounded-lg bg-white border border-slate-200 text-[11px] text-slate-600 cursor-pointer"
        >
          取消
        </button>
        <button
          type="button"
          disabled={saving}
          onClick={onSave}
          className="px-3 py-1 rounded-lg bg-rose-600 hover:bg-rose-700 text-white text-[11px] font-semibold cursor-pointer"
        >
          {saving ? '保存中…' : '保存取景（全站生效）'}
        </button>
      </div>
    </div>
  );
}
