import { useState } from 'react';
import { submitSpotFeedback } from '../../lib/supabase';
import type { Spot } from '../../types';

const FEEDBACK_CATEGORIES: ReadonlyArray<[string, string]> = [
  ['closed_permanently', '已停业/闭店'],
  ['hours_changed', '营业时间/定休变动'],
  ['moved_or_coord', '位置偏移/搬迁'],
  ['standee_changed', '立牌变动'],
  ['other', '其他']
];

interface SpotFeedbackPanelProps {
  spot: Spot;
  onClose: () => void;
  onFlashMsg: (msg: string) => void;
}

export function SpotFeedbackPanel({ spot, onClose, onFlashMsg }: SpotFeedbackPanelProps) {
  const [feedbackCat, setFeedbackCat] = useState('hours_changed');
  const [feedbackText, setFeedbackText] = useState('');
  const [submitting, setSubmitting] = useState(false);

  return (
    <div className="space-y-2 bg-amber-50/75 p-3 rounded-xl border border-amber-200/80">
      <div className="text-[11px] font-bold text-amber-900">点位勘误 / 闭店反馈</div>
      <div className="flex flex-wrap gap-1">
        {FEEDBACK_CATEGORIES.map(([code, label]) => (
          <button
            key={code}
            type="button"
            onClick={() => setFeedbackCat(code)}
            className={`px-2 py-0.5 rounded-full text-[10.5px] border cursor-pointer ${
              feedbackCat === code
                ? 'bg-rose-600 text-white border-rose-600 font-bold'
                : 'bg-white text-slate-600 border-amber-200'
            }`}
          >
            {label}
          </button>
        ))}
      </div>
      <textarea
        rows={2}
        value={feedbackText}
        onChange={(e) => setFeedbackText(e.target.value)}
        placeholder="补充说明（如新营业时间、停业情况、搬迁位置…）"
        className="w-full px-2.5 py-1.5 rounded-lg border border-amber-200 bg-white text-xs outline-none focus:border-rose-400 resize-none"
      />
      <div className="flex justify-end gap-1.5">
        <button
          type="button"
          onClick={onClose}
          className="px-2.5 py-1 rounded-lg bg-white border border-slate-200 text-slate-600 text-[11px] font-semibold cursor-pointer"
        >
          取消
        </button>
        <button
          type="button"
          disabled={submitting}
          onClick={async () => {
            setSubmitting(true);
            try {
              await submitSpotFeedback({
                spotId: spot.id,
                spotName: spot.nameZh || spot.nameJa,
                category: feedbackCat,
                detail: feedbackText.trim() || feedbackCat
              });
              setFeedbackText('');
              onClose();
              onFlashMsg('感谢反馈！管理员审核后会及时更新');
            } catch (err) {
              onFlashMsg(err instanceof Error ? err.message : '提交失败');
            } finally {
              setSubmitting(false);
            }
          }}
          className="px-3 py-1 rounded-lg bg-rose-600 hover:bg-rose-700 text-white text-[11px] font-bold cursor-pointer disabled:opacity-60"
        >
          {submitting ? '提交中…' : '提交反馈'}
        </button>
      </div>
    </div>
  );
}
