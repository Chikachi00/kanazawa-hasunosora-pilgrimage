import { useRef, useState } from 'react';
import {
  X,
  MapPin,
  Sparkles,
  Upload,
  Loader2,
  CheckCircle2,
  KeyRound,
  Search
} from 'lucide-react';
import type { CategoryConfig, PlaceType, RegionConfig, SourceTagId, WeekdayCode } from '../types';
import { PLACE_TYPE_META, WEEKDAYS } from '../constants/basemaps';
import { parseCoordsInput } from '../utils/geo';

const GOOGLE_KEY_STORAGE = 'hasunosora_google_places_api_key_local';

export interface NewSpotFormData {
  nameZh: string;
  nameJa: string;
  sourceTag: SourceTagId;
  placeType: PlaceType;
  regionId: string;
  lat: number;
  lng: number;
  description: string;
  hours: string;
  closedDays: WeekdayCode[];
  imageFile: File | null;
}

interface AddSpotModalProps {
  categories: CategoryConfig[];
  regions: RegionConfig[];
  onSubmit: (data: NewSpotFormData) => Promise<void>;
  onClose: () => void;
}

export function AddSpotModal({
  categories,
  regions,
  onSubmit,
  onClose
}: AddSpotModalProps) {
  const [nameZh, setNameZh] = useState('');
  const [nameJa, setNameJa] = useState('');
  const [sourceTag, setSourceTag] = useState<SourceTagId>('activity');
  const [placeType, setPlaceType] = useState<PlaceType>(
    (Object.keys(PLACE_TYPE_META)[0] as PlaceType) || 'other'
  );
  const [regionId, setRegionId] = useState('kanazawa');
  const [latStr, setLatStr] = useState('');
  const [lngStr, setLngStr] = useState('');
  const [coordPaste, setCoordPaste] = useState('');
  const [description, setDescription] = useState('');
  const [hours, setHours] = useState('');
  const [closedDays, setClosedDays] = useState<WeekdayCode[]>([]);
  const [imageFile, setImageFile] = useState<File | null>(null);
  const [imagePreviewUrl, setImagePreviewUrl] = useState<string | null>(null);

  // Google Places API calibration state (API key stored ONLY in user's local browser)
  const [googleKey, setGoogleKey] = useState(() => {
    try {
      return localStorage.getItem(GOOGLE_KEY_STORAGE) || '';
    } catch {
      return '';
    }
  });
  const [showKeyInput, setShowKeyInput] = useState(false);
  const [calibrating, setCalibrating] = useState(false);
  const [calibrateMsg, setCalibrateMsg] = useState<{ type: 'ok' | 'err'; text: string } | null>(null);

  const [submitting, setSubmitting] = useState(false);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);
  const fileInputRef = useRef<HTMLInputElement | null>(null);

  const handleSaveKey = (val: string) => {
    setGoogleKey(val);
    try {
      localStorage.setItem(GOOGLE_KEY_STORAGE, val.trim());
    } catch {
      // ignore
    }
  };

  const handleGoogleCalibrate = async () => {
    const key = googleKey.trim();
    if (!key) {
      setShowKeyInput(true);
      setCalibrateMsg({ type: 'err', text: '请先填入你的 Google Places API Key（仅缓存在本机浏览器）' });
      return;
    }
    const queryText = (nameJa.trim() || nameZh.trim());
    if (!queryText) {
      setCalibrateMsg({ type: 'err', text: '请先输入日语原名或中文名再校准' });
      return;
    }
    setCalibrating(true);
    setCalibrateMsg(null);
    try {
      const regionName = regions.find((r) => r.id === regionId)?.name || '金沢';
      const searchStr =
        regionId === 'kanazawa' && !queryText.includes('金沢') && !queryText.includes('金泽')
          ? `${queryText} 金沢`
          : `${queryText} ${regionName}`;

      const res = await fetch('https://places.googleapis.com/v1/places:searchText', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'X-Goog-Api-Key': key,
          'X-Goog-FieldMask':
            'places.displayName,places.location,places.formattedAddress,places.regularOpeningHours'
        },
        body: JSON.stringify({
          textQuery: searchStr,
          languageCode: 'ja',
          maxResultCount: 1
        })
      });
      if (!res.ok) {
        const errBody = await res.text();
        throw new Error(`Google Places API (${res.status}): ${errBody.slice(0, 120)}`);
      }
      const data = await res.json();
      const place = data?.places?.[0];
      if (!place?.location) {
        throw new Error('未在 Google 地图找到匹配地点，可尝试补充更完整的日语名称');
      }
      setLatStr(Number(place.location.latitude).toFixed(6));
      setLngStr(Number(place.location.longitude).toFixed(6));
      if (!nameJa.trim() && place.displayName?.text) {
        setNameJa(place.displayName.text);
      }
      const weekdayDesc: string[] | undefined = place.regularOpeningHours?.weekdayDescriptions;
      if (!hours.trim() && Array.isArray(weekdayDesc) && weekdayDesc.length > 0) {
        setHours(weekdayDesc[0].replace(/^[^:：]+[:：]\s*/, ''));
      }
      setCalibrateMsg({
        type: 'ok',
        text: `已精准校准：${place.displayName?.text || queryText}（${place.formattedAddress || '坐标已填充'}）`
      });
    } catch (err) {
      setCalibrateMsg({
        type: 'err',
        text: err instanceof Error ? err.message : 'Google 校准失败'
      });
    } finally {
      setCalibrating(false);
    }
  };

  const handleApplyCoordPaste = () => {
    const parsed = parseCoordsInput(coordPaste);
    if (!parsed) {
      setCalibrateMsg({ type: 'err', text: '无法识别坐标，请粘贴“纬度, 经度”或完整 Google Maps 链接' });
      return;
    }
    setLatStr(parsed.lat.toFixed(6));
    setLngStr(parsed.lng.toFixed(6));
    setCoordPaste('');
    setCalibrateMsg({ type: 'ok', text: `已解析坐标：${parsed.lat.toFixed(6)}, ${parsed.lng.toFixed(6)}` });
  };

  const toggleClosedDay = (day: WeekdayCode) => {
    setClosedDays((prev) => (prev.includes(day) ? prev.filter((d) => d !== day) : [...prev, day]));
  };

  const handleSelectImage = (file: File) => {
    if (!file.type.startsWith('image/')) return;
    setImageFile(file);
    const url = URL.createObjectURL(file);
    setImagePreviewUrl(url);
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setErrorMsg(null);
    const lat = Number(latStr);
    const lng = Number(lngStr);
    if (!nameZh.trim() && !nameJa.trim()) {
      setErrorMsg('请至少填写中文名或日语原名');
      return;
    }
    if (!Number.isFinite(lat) || !Number.isFinite(lng) || lat === 0 || lng === 0) {
      setErrorMsg('请先通过 Google 校准或粘贴坐标填入有效经纬度');
      return;
    }
    setSubmitting(true);
    try {
      await onSubmit({
        nameZh: nameZh.trim() || nameJa.trim(),
        nameJa: nameJa.trim() || nameZh.trim(),
        sourceTag,
        placeType,
        regionId,
        lat,
        lng,
        description: description.trim() || '莲之空圣地巡礼点位',
        hours: hours.trim(),
        closedDays,
        imageFile
      });
      onClose();
    } catch (err) {
      setErrorMsg(err instanceof Error ? err.message : '新增地点失败');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div
      role="dialog"
      aria-label="手动新增巡礼地点"
      className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/45 backdrop-blur-[2px] p-3 sm:p-5"
      onClick={onClose}
    >
      <div
        className="animate-panel-enter w-full max-w-[540px] max-h-[88vh] flex flex-col bg-white rounded-2xl shadow-2xl border border-slate-200 overflow-hidden"
        onClick={(e) => e.stopPropagation()}
      >
        {/* Header */}
        <div className="flex items-center justify-between px-5 py-3.5 border-b border-slate-100 shrink-0">
          <div className="flex items-center gap-2">
            <MapPin className="w-4 h-4 text-rose-600" />
            <h2 className="text-sm font-bold text-slate-900">新增巡礼地点（全站即时生效）</h2>
          </div>
          <button
            type="button"
            onClick={onClose}
            aria-label="关闭"
            className="w-7 h-7 rounded-full hover:bg-slate-100 text-slate-500 flex items-center justify-center cursor-pointer"
          >
            <X className="w-4 h-4" />
          </button>
        </div>

        <form onSubmit={handleSubmit} className="flex-1 overflow-y-auto p-5 space-y-4">
          {/* Names */}
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
            <div className="space-y-1">
              <label className="text-[11px] font-semibold text-slate-600">中文名称 *</label>
              <input
                type="text"
                value={nameZh}
                onChange={(e) => setNameZh(e.target.value)}
                placeholder="如：金泽站 鼓门"
                className="w-full h-9 px-3 rounded-xl bg-slate-50 border border-slate-200 text-xs text-slate-800 outline-none focus:border-rose-400"
              />
            </div>
            <div className="space-y-1">
              <label className="text-[11px] font-semibold text-slate-600">日语原名 *</label>
              <input
                type="text"
                value={nameJa}
                onChange={(e) => setNameJa(e.target.value)}
                placeholder="如：金沢駅 鼓門"
                className="w-full h-9 px-3 rounded-xl bg-slate-50 border border-slate-200 text-xs text-slate-800 outline-none focus:border-rose-400"
              />
            </div>
          </div>

          {/* Category + Place Type + Region */}
          <div className="grid grid-cols-3 gap-2.5">
            <div className="space-y-1">
              <label className="text-[11px] font-semibold text-slate-600">出处分类</label>
              <select
                value={sourceTag}
                onChange={(e) => setSourceTag(e.target.value as SourceTagId)}
                className="w-full h-9 px-2.5 rounded-xl bg-slate-50 border border-slate-200 text-xs text-slate-800 outline-none focus:border-rose-400"
              >
                {categories.map((c) => (
                  <option key={c.id} value={c.id}>
                    {c.short} · {c.label}
                  </option>
                ))}
              </select>
            </div>
            <div className="space-y-1">
              <label className="text-[11px] font-semibold text-slate-600">场所类型</label>
              <select
                value={placeType}
                onChange={(e) => setPlaceType(e.target.value as PlaceType)}
                className="w-full h-9 px-2.5 rounded-xl bg-slate-50 border border-slate-200 text-xs text-slate-800 outline-none focus:border-rose-400"
              >
                {(Object.keys(PLACE_TYPE_META) as PlaceType[]).map((pt) => (
                  <option key={pt} value={pt}>
                    {PLACE_TYPE_META[pt].emoji} {PLACE_TYPE_META[pt].label}
                  </option>
                ))}
              </select>
            </div>
            <div className="space-y-1">
              <label className="text-[11px] font-semibold text-slate-600">所属地区</label>
              <select
                value={regionId}
                onChange={(e) => setRegionId(e.target.value)}
                className="w-full h-9 px-2.5 rounded-xl bg-slate-50 border border-slate-200 text-xs text-slate-800 outline-none focus:border-rose-400"
              >
                {regions.map((r) => (
                  <option key={r.id} value={r.id}>
                    {r.name}
                  </option>
                ))}
              </select>
            </div>
          </div>

          {/* Google Places API Calibration + Coords */}
          <div className="rounded-xl bg-rose-50/55 border border-rose-200/80 p-3.5 space-y-2.5">
            <div className="flex items-center justify-between gap-2">
              <div className="text-xs font-bold text-rose-900 inline-flex items-center gap-1.5">
                <Sparkles className="w-3.5 h-3.5 text-rose-600" />
                <span>坐标校准（支持 Google Places API）</span>
              </div>
              <button
                type="button"
                onClick={() => setShowKeyInput((v) => !v)}
                className="inline-flex items-center gap-1 text-[11px] text-slate-600 hover:text-rose-600 cursor-pointer"
              >
                <KeyRound className="w-3 h-3" />
                <span>{googleKey ? '修改 API Key' : '配置 API Key'}</span>
              </button>
            </div>

            {showKeyInput && (
              <input
                type="password"
                value={googleKey}
                onChange={(e) => handleSaveKey(e.target.value)}
                placeholder="粘贴你的 Google Places API Key（仅保存在本机浏览器）"
                className="w-full h-8 px-2.5 rounded-lg bg-white border border-rose-200 text-[11px] font-mono text-slate-800 outline-none focus:border-rose-400"
              />
            )}

            <div className="flex flex-wrap items-center gap-2">
              <button
                type="button"
                disabled={calibrating}
                onClick={() => void handleGoogleCalibrate()}
                className="h-8 px-3 rounded-lg bg-rose-600 hover:bg-rose-700 disabled:opacity-60 text-white text-[11.5px] font-semibold inline-flex items-center gap-1.5 cursor-pointer transition-colors"
              >
                {calibrating ? <Loader2 className="w-3.5 h-3.5 animate-spin" /> : <Search className="w-3.5 h-3.5" />}
                <span>用 Google API 自动校准坐标</span>
              </button>
              <div className="flex-1 min-w-[180px] flex items-center gap-1">
                <input
                  type="text"
                  value={coordPaste}
                  onChange={(e) => setCoordPaste(e.target.value)}
                  placeholder="或粘贴 Google 地图链接 / 经纬度"
                  className="flex-1 h-8 px-2.5 rounded-lg bg-white border border-slate-200 text-[11px] text-slate-800 outline-none focus:border-rose-400"
                />
                {coordPaste.trim() && (
                  <button
                    type="button"
                    onClick={handleApplyCoordPaste}
                    className="h-8 px-2.5 rounded-lg bg-slate-900 text-white text-[11px] font-semibold cursor-pointer"
                  >
                    解析
                  </button>
                )}
              </div>
            </div>

            <div className="grid grid-cols-2 gap-2">
              <input
                type="text"
                value={latStr}
                onChange={(e) => setLatStr(e.target.value)}
                placeholder="纬度 Lat（如 36.578081）"
                className="h-8 px-2.5 rounded-lg bg-white border border-slate-200 text-xs font-mono text-slate-800 outline-none focus:border-rose-400"
              />
              <input
                type="text"
                value={lngStr}
                onChange={(e) => setLngStr(e.target.value)}
                placeholder="经度 Lng（如 136.647820）"
                className="h-8 px-2.5 rounded-lg bg-white border border-slate-200 text-xs font-mono text-slate-800 outline-none focus:border-rose-400"
              />
            </div>

            {calibrateMsg && (
              <div
                className={`text-[11px] font-medium flex items-center gap-1 ${
                  calibrateMsg.type === 'ok' ? 'text-emerald-700' : 'text-rose-600'
                }`}
              >
                {calibrateMsg.type === 'ok' && <CheckCircle2 className="w-3.5 h-3.5 shrink-0" />}
                <span>{calibrateMsg.text}</span>
              </div>
            )}
          </div>

          {/* Description */}
          <div className="space-y-1">
            <label className="text-[11px] font-semibold text-slate-600">出处与巡礼说明</label>
            <textarea
              rows={2}
              value={description}
              onChange={(e) => setDescription(e.target.value)}
              placeholder="如：准备莲第 38 集成员探店打卡处 / 活动记录第 12 话取景地"
              className="w-full p-2.5 rounded-xl bg-slate-50 border border-slate-200 text-xs text-slate-800 outline-none focus:border-rose-400 resize-none"
            />
          </div>

          {/* Hours + Closed Days */}
          <div className="space-y-2">
            <input
              type="text"
              value={hours}
              onChange={(e) => setHours(e.target.value)}
              placeholder="营业时间（可选，如 10:00-18:00）"
              className="w-full h-9 px-3 rounded-xl bg-slate-50 border border-slate-200 text-xs text-slate-800 outline-none focus:border-rose-400"
            />
            <div className="flex items-center gap-1.5 flex-wrap">
              <span className="text-[11px] font-semibold text-slate-500 mr-1">定休日：</span>
              {WEEKDAYS.map((w) => {
                const active = closedDays.includes(w.code);
                return (
                  <button
                    key={w.code}
                    type="button"
                    onClick={() => toggleClosedDay(w.code)}
                    className={`px-2 py-0.5 rounded-full text-[11px] font-semibold cursor-pointer border transition-colors ${
                      active
                        ? 'bg-rose-600 text-white border-rose-600'
                        : 'bg-slate-50 text-slate-600 border-slate-200 hover:bg-slate-100'
                    }`}
                  >
                    {w.label}
                  </button>
                );
              })}
            </div>
          </div>

          {/* Optional Cover Image Upload */}
          <div className="space-y-1">
            <label className="text-[11px] font-semibold text-slate-600">封面配图（可选，支持拖入）</label>
            <input
              ref={fileInputRef}
              type="file"
              accept="image/*"
              className="hidden"
              onChange={(e) => {
                const f = e.target.files?.[0];
                if (f) handleSelectImage(f);
                e.currentTarget.value = '';
              }}
            />
            <div
              onClick={() => fileInputRef.current?.click()}
              onDragOver={(e) => e.preventDefault()}
              onDrop={(e) => {
                e.preventDefault();
                const f = e.dataTransfer.files?.[0];
                if (f) handleSelectImage(f);
              }}
              className="flex items-center gap-3 p-2.5 rounded-xl border border-dashed border-slate-300 bg-slate-50 hover:bg-slate-100/70 cursor-pointer transition-colors"
            >
              {imagePreviewUrl ? (
                <img
                  src={imagePreviewUrl}
                  alt="预览"
                  className="w-16 h-11 rounded-lg object-cover shrink-0 border border-slate-200"
                />
              ) : (
                <div className="w-16 h-11 rounded-lg bg-white border border-slate-200 flex items-center justify-center text-slate-400 shrink-0">
                  <Upload className="w-4 h-4" />
                </div>
              )}
              <div className="text-xs text-slate-600">
                {imageFile ? imageFile.name : '点击或拖入一张图片作为该地点封面（可稍后再追加多图）'}
              </div>
            </div>
          </div>

          {errorMsg && (
            <div className="rounded-xl bg-rose-50 border border-rose-200 px-3 py-2 text-xs text-rose-700 font-medium">
              {errorMsg}
            </div>
          )}

          <div className="flex items-center justify-end gap-2 pt-2 border-t border-slate-100">
            <button
              type="button"
              onClick={onClose}
              className="h-9 px-4 rounded-xl bg-slate-100 hover:bg-slate-200 text-slate-700 text-xs font-semibold cursor-pointer"
            >
              取消
            </button>
            <button
              type="submit"
              disabled={submitting}
              className="h-9 px-5 rounded-xl bg-rose-600 hover:bg-rose-700 disabled:opacity-60 text-white text-xs font-semibold inline-flex items-center gap-1.5 cursor-pointer"
            >
              {submitting && <Loader2 className="w-3.5 h-3.5 animate-spin" />}
              <span>保存并发布到全站</span>
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
