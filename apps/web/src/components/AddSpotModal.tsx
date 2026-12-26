import { useEffect, useRef, useState } from 'react';
import maplibregl from 'maplibre-gl';
import {
  X,
  MapPin,
  Sparkles,
  Upload,
  Loader2,
  CheckCircle2,
  Search,
  ExternalLink,
  Layers,
  ListPlus,
  Plus,
  Trash2,
  AlertCircle
} from 'lucide-react';
import type { CategoryConfig, PlaceType, RegionConfig, SourceTagId, WeekdayCode } from '../types';
import { BASEMAPS, PLACE_TYPE_META, WEEKDAYS } from '../constants/basemaps';
import { calibratePlaceWithGoogle, type GoogleCalibratedPlace } from '../lib/supabase';
import { parseCoordsInput } from '../utils/geo';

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

interface BatchDraftItem {
  key: string;
  rawQuery: string;
  nameZh: string;
  nameJa: string;
  sourceTag: SourceTagId;
  description: string;
  hours: string;
  closedDays: WeekdayCode[];
  lat: number | null;
  lng: number | null;
  formattedAddress: string;
  candidates: GoogleCalibratedPlace[];
  status: 'idle' | 'loading' | 'matched' | 'error';
  errorMsg?: string;
}

interface AddSpotModalProps {
  categories: CategoryConfig[];
  regions: RegionConfig[];
  onSubmit: (data: NewSpotFormData) => Promise<void>;
  onBatchSubmit?: (items: NewSpotFormData[]) => Promise<void>;
  onClose: () => void;
}

const VALID_WEEKDAYS = new Set<WeekdayCode>(['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun']);

function toWeekdayCodes(days?: string[]): WeekdayCode[] {
  if (!Array.isArray(days)) return [];
  return days.filter((d): d is WeekdayCode => VALID_WEEKDAYS.has(d as WeekdayCode));
}

export function AddSpotModal({
  categories,
  regions,
  onSubmit,
  onBatchSubmit,
  onClose
}: AddSpotModalProps) {
  const [mode, setMode] = useState<'single' | 'batch'>('single');

  // Single-spot state
  const [googleSearchText, setGoogleSearchText] = useState('');
  const [noRegionLimit, setNoRegionLimit] = useState(false);
  const [candidates, setCandidates] = useState<GoogleCalibratedPlace[]>([]);
  const backdropMouseDownRef = useRef(false);
  const nameZhManuallyEditedRef = useRef(false);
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
  const [isDragOver, setIsDragOver] = useState(false);

  const [calibrating, setCalibrating] = useState(false);
  const [calibrateMsg, setCalibrateMsg] = useState<{ type: 'ok' | 'err'; text: string } | null>(null);
  const [submitting, setSubmitting] = useState(false);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);
  const fileInputRef = useRef<HTMLInputElement | null>(null);

  // Batch-import state
  const [batchRawText, setBatchRawText] = useState('');
  const [batchItems, setBatchItems] = useState<BatchDraftItem[]>([]);
  const [selectedBatchKey, setSelectedBatchKey] = useState<string | null>(null);
  const [batchMatching, setBatchMatching] = useState(false);
  const [batchSaving, setBatchSaving] = useState(false);

  // Live right-side mini-map state
  const [miniBasemap, setMiniBasemap] = useState<'liberty' | 'satellite'>('liberty');
  const [mobileMapOpen, setMobileMapOpen] = useState(false);
  const mapContainerRef = useRef<HTMLDivElement | null>(null);
  const miniMapRef = useRef<maplibregl.Map | null>(null);
  const markerRef = useRef<maplibregl.Marker | null>(null);
  const modeRef = useRef(mode);
  const selectedBatchKeyRef = useRef(selectedBatchKey);
  modeRef.current = mode;
  selectedBatchKeyRef.current = selectedBatchKey;

  const activePreviewCoords = (() => {
    if (mode === 'single') {
      const la = Number(latStr);
      const ln = Number(lngStr);
      if (Number.isFinite(la) && Number.isFinite(ln) && la !== 0 && ln !== 0) {
        return { lat: la, lng: ln };
      }
      return null;
    }
    const sel = batchItems.find((b) => b.key === selectedBatchKey) || batchItems.find((b) => b.lat !== null);
    if (sel && sel.lat !== null && sel.lng !== null) {
      return { lat: sel.lat, lng: sel.lng };
    }
    return null;
  })();

  // Initialize right-side live MapLibre preview map
  useEffect(() => {
    if (!mapContainerRef.current) return;
    const styleObj = BASEMAPS.find((b) => b.id === miniBasemap)?.style ?? BASEMAPS[0].style;
    const map = new maplibregl.Map({
      container: mapContainerRef.current,
      style: styleObj as maplibregl.StyleSpecification | string,
      center: [136.6562, 36.5613],
      zoom: 13.5,
      attributionControl: { compact: true }
    });
    miniMapRef.current = map;

    const handleMapClick = (e: maplibregl.MapMouseEvent) => {
      const lat = Number(e.lngLat.lat.toFixed(6));
      const lng = Number(e.lngLat.lng.toFixed(6));
      if (modeRef.current === 'single') {
        setLatStr(lat.toFixed(6));
        setLngStr(lng.toFixed(6));
        setCalibrateMsg({ type: 'ok', text: `已在右侧地图手动微调落点：${lat.toFixed(6)}, ${lng.toFixed(6)}` });
      } else if (selectedBatchKeyRef.current) {
        const key = selectedBatchKeyRef.current;
        setBatchItems((prev) =>
          prev.map((it) => (it.key === key ? { ...it, lat, lng, status: 'matched' } : it))
        );
      }
    };
    map.on('click', handleMapClick);

    return () => {
      markerRef.current?.remove();
      markerRef.current = null;
      map.remove();
      miniMapRef.current = null;
    };
  }, []);

  // Resize mini-map cleanly when toggled open on mobile
  useEffect(() => {
    if (mobileMapOpen && miniMapRef.current) {
      const id = window.setTimeout(() => miniMapRef.current?.resize(), 60);
      return () => window.clearTimeout(id);
    }
  }, [mobileMapOpen]);

  // Switch mini-map style (Street / Satellite)
  useEffect(() => {
    const map = miniMapRef.current;
    if (!map) return;
    const styleObj = BASEMAPS.find((b) => b.id === miniBasemap)?.style;
    if (styleObj) {
      map.setStyle(styleObj as maplibregl.StyleSpecification | string);
    }
  }, [miniBasemap]);

  // Sync draggable pin & camera when activePreviewCoords change
  useEffect(() => {
    const map = miniMapRef.current;
    if (!map) return;
    if (!activePreviewCoords) {
      markerRef.current?.remove();
      markerRef.current = null;
      return;
    }
    const { lat, lng } = activePreviewCoords;
    if (!markerRef.current) {
      const m = new maplibregl.Marker({ color: '#E11D48', draggable: true })
        .setLngLat([lng, lat])
        .addTo(map);
      m.on('dragend', () => {
        const pos = m.getLngLat();
        const newLat = Number(pos.lat.toFixed(6));
        const newLng = Number(pos.lng.toFixed(6));
        if (modeRef.current === 'single') {
          setLatStr(newLat.toFixed(6));
          setLngStr(newLng.toFixed(6));
          setCalibrateMsg({ type: 'ok', text: `已拖动大头针微调至：${newLat.toFixed(6)}, ${newLng.toFixed(6)}` });
        } else if (selectedBatchKeyRef.current) {
          const key = selectedBatchKeyRef.current;
          setBatchItems((prev) =>
            prev.map((it) => (it.key === key ? { ...it, lat: newLat, lng: newLng, status: 'matched' } : it))
          );
        }
      });
      markerRef.current = m;
    } else {
      markerRef.current.setLngLat([lng, lat]);
    }
    map.flyTo({ center: [lng, lat], zoom: Math.max(map.getZoom(), 16), duration: 480 });
  }, [activePreviewCoords?.lat, activePreviewCoords?.lng]);

  const applyCandidateToSingle = (place: GoogleCalibratedPlace, searchTermOverride?: string) => {
    setLatStr(place.lat.toFixed(6));
    setLngStr(place.lng.toFixed(6));
    if (place.displayName) {
      setNameJa(place.displayName);
      if (!nameZh.trim() || !nameZhManuallyEditedRef.current) {
        const nextZh = (searchTermOverride ?? googleSearchText).trim() || place.displayName;
        setNameZh(nextZh);
        nameZhManuallyEditedRef.current = false;
      }
    }
    if (place.hours) setHours(place.hours);
    const parsedClosed = toWeekdayCodes(place.closedDays);
    if (parsedClosed.length > 0) setClosedDays(parsedClosed);
    setCalibrateMsg({
      type: 'ok',
      text: `已匹配：${place.displayName}（${place.formattedAddress || '坐标已填充'}）`
    });
  };

  const handleGoogleSearchSingle = async (overrideQuery?: string): Promise<{ lat: number; lng: number } | null> => {
    const queryText =
      overrideQuery !== undefined
        ? overrideQuery.trim()
        : googleSearchText.trim() || nameJa.trim() || nameZh.trim();
    if (!queryText) {
      setCalibrateMsg({ type: 'err', text: '请先输入地点名称（中文或日语）再搜索' });
      return null;
    }
    setCalibrating(true);
    setCalibrateMsg(null);
    try {
      const regionName = regions.find((r) => r.id === regionId)?.name || '金沢';
      const hint = noRegionLimit ? '' : regionId === 'kanazawa' ? '金沢' : regionName;
      const res = await calibratePlaceWithGoogle(queryText, hint, 5);
      const list = res.candidates && res.candidates.length > 0 ? res.candidates : [res];
      setCandidates(list);
      applyCandidateToSingle(list[0], queryText);
      return { lat: list[0].lat, lng: list[0].lng };
    } catch (err) {
      setCandidates([]);
      setCalibrateMsg({
        type: 'err',
        text: err instanceof Error ? err.message : 'Google 地图匹配失败'
      });
      return null;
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
    setImagePreviewUrl((prev) => {
      if (prev) URL.revokeObjectURL(prev);
      return URL.createObjectURL(file);
    });
  };

  // Support Ctrl+V pasting screenshots directly into AddSpotModal (single mode)
  useEffect(() => {
    const onPaste = (e: ClipboardEvent) => {
      if (modeRef.current !== 'single') return;
      const items = e.clipboardData?.items;
      if (!items) return;
      for (const item of items) {
        if (item.type.startsWith('image/')) {
          const file = item.getAsFile();
          if (file) {
            e.preventDefault();
            handleSelectImage(file);
            break;
          }
        }
      }
    };
    window.addEventListener('paste', onPaste);
    return () => window.removeEventListener('paste', onPaste);
  }, []);

  const handleSubmitSingle = async (e: React.FormEvent) => {
    e.preventDefault();
    setErrorMsg(null);
    const trimmedZh = nameZh.trim();
    const trimmedJa = nameJa.trim();
    if (!trimmedZh && !trimmedJa) {
      setErrorMsg('请至少填写中文名称或日语原名');
      return;
    }

    let lat = Number(latStr);
    let lng = Number(lngStr);
    if (!Number.isFinite(lat) || !Number.isFinite(lng) || lat === 0 || lng === 0) {
      const calibrated = await handleGoogleSearchSingle();
      if (!calibrated) {
        setErrorMsg('自动校准未找到坐标，请点击右侧地图手动落点或粘贴坐标');
        return;
      }
      lat = calibrated.lat;
      lng = calibrated.lng;
    }

    setSubmitting(true);
    try {
      await onSubmit({
        nameZh: trimmedZh || trimmedJa,
        nameJa: trimmedJa || trimmedZh,
        sourceTag,
        placeType,
        regionId,
        lat,
        lng,
        description: description.trim(),
        hours: hours.trim(),
        closedDays,
        imageFile
      });
      onClose();
    } catch (err) {
      setErrorMsg(err instanceof Error ? err.message : '保存失败');
    } finally {
      setSubmitting(false);
    }
  };

  // Batch helpers
  const parseBatchLinesAndMatch = async () => {
    const lines = batchRawText
      .split(/\r?\n/)
      .map((l) => l.trim())
      .filter(Boolean);
    if (lines.length === 0) {
      setErrorMsg('请先粘贴要批量导入的地点名称（每行一个）');
      return;
    }
    setErrorMsg(null);
    const initialItems: BatchDraftItem[] = lines.map((line, idx) => {
      const parts = line.split(/[|｜\t]/).map((p) => p.trim());
      const name = parts[0] || line;
      const desc = parts.length >= 2 ? parts.slice(1).join(' · ') : '';
      return {
        key: `b-${Date.now()}-${idx}`,
        rawQuery: name,
        nameZh: name,
        nameJa: '',
        sourceTag,
        description: desc,
        hours: '',
        closedDays: [],
        lat: null,
        lng: null,
        formattedAddress: '',
        candidates: [],
        status: 'loading'
      };
    });
    setBatchItems(initialItems);
    setSelectedBatchKey(initialItems[0]?.key ?? null);
    setBatchMatching(true);

    const regionName = regions.find((r) => r.id === regionId)?.name || '金沢';
    const hint = noRegionLimit ? '' : regionId === 'kanazawa' ? '金沢' : regionName;

    for (const item of initialItems) {
      try {
        const res = await calibratePlaceWithGoogle(item.rawQuery, hint, 5);
        const list = res.candidates && res.candidates.length > 0 ? res.candidates : [res];
        const top = list[0];
        setBatchItems((prev) =>
          prev.map((cur) =>
            cur.key === item.key
              ? {
                  ...cur,
                  nameJa: top.displayName || cur.rawQuery,
                  lat: top.lat,
                  lng: top.lng,
                  hours: top.hours || '',
                  closedDays: toWeekdayCodes(top.closedDays),
                  formattedAddress: top.formattedAddress || '',
                  candidates: list,
                  status: 'matched'
                }
              : cur
          )
        );
      } catch (err) {
        setBatchItems((prev) =>
          prev.map((cur) =>
            cur.key === item.key
              ? {
                  ...cur,
                  status: 'error',
                  errorMsg: err instanceof Error ? err.message : '未找到匹配'
                }
              : cur
          )
        );
      }
    }
    setBatchMatching(false);
  };

  const handleSaveBatch = async () => {
    const valid = batchItems.filter((it) => it.lat !== null && it.lng !== null);
    if (valid.length === 0) {
      setErrorMsg('没有已校准坐标的可导入地点，请先匹配或点击右侧地图标点');
      return;
    }
    setBatchSaving(true);
    setErrorMsg(null);
    try {
      const payloads: NewSpotFormData[] = valid.map((it) => ({
        nameZh: it.nameZh.trim() || it.nameJa.trim() || it.rawQuery,
        nameJa: it.nameJa.trim() || it.nameZh.trim() || it.rawQuery,
        sourceTag: it.sourceTag,
        placeType,
        regionId,
        lat: it.lat!,
        lng: it.lng!,
        description: it.description.trim(),
        hours: it.hours.trim(),
        closedDays: it.closedDays,
        imageFile: null
      }));
      if (onBatchSubmit) {
        await onBatchSubmit(payloads);
      } else {
        for (const p of payloads) {
          await onSubmit(p);
        }
      }
      onClose();
    } catch (err) {
      setErrorMsg(err instanceof Error ? err.message : '批量保存失败');
    } finally {
      setBatchSaving(false);
    }
  };

  const matchedBatchCount = batchItems.filter((it) => it.lat !== null && it.lng !== null).length;

  return (
    <div
      className="fixed inset-0 z-50 bg-slate-900/50 sm:backdrop-blur-xs flex items-end sm:items-center justify-center p-0 sm:p-4"
      onDragOver={(e) => {
        if (e.dataTransfer.types.includes('Files')) {
          e.preventDefault();
          e.dataTransfer.dropEffect = 'copy';
        }
      }}
      onDrop={(e) => {
        if (e.dataTransfer.files?.length > 0) {
          e.preventDefault();
          setIsDragOver(false);
          if (modeRef.current === 'single') {
            const img = Array.from(e.dataTransfer.files).find((f) => f.type.startsWith('image/'));
            if (img) handleSelectImage(img);
          }
        }
      }}
      onMouseDown={(e) => {
        backdropMouseDownRef.current = e.target === e.currentTarget;
      }}
      onClick={(e) => {
        if (backdropMouseDownRef.current && e.target === e.currentTarget) {
          onClose();
        }
        backdropMouseDownRef.current = false;
      }}
    >
      <div
        onDragOver={(e) => {
          if (mode !== 'single' || !e.dataTransfer.types.includes('Files')) return;
          e.preventDefault();
          e.stopPropagation();
          e.dataTransfer.dropEffect = 'copy';
          if (!isDragOver) setIsDragOver(true);
        }}
        onDragLeave={(e) => {
          if (!e.currentTarget.contains(e.relatedTarget as Node | null)) {
            setIsDragOver(false);
          }
        }}
        onDrop={(e) => {
          if (mode !== 'single') return;
          e.preventDefault();
          e.stopPropagation();
          setIsDragOver(false);
          const img = Array.from(e.dataTransfer.files).find((f) => f.type.startsWith('image/'));
          if (img) handleSelectImage(img);
        }}
        style={{ paddingBottom: 'env(safe-area-inset-bottom, 0px)' }}
        className={`w-full sm:max-w-5xl max-h-[92dvh] bg-[#F6F5F2] sm:bg-white rounded-t-[26px] sm:rounded-3xl shadow-2xl border-t sm:border overflow-hidden flex flex-col animate-sheet-up sm:animate-panel-enter transition-[border-color,box-shadow] ${
          isDragOver ? 'border-rose-500 ring-4 ring-rose-500/20' : 'border-slate-200'
        }`}
        onClick={(e) => e.stopPropagation()}
      >
        {/* Mobile sheet drag handle */}
        <div className="flex justify-center pt-2.5 pb-1 sm:hidden shrink-0">
          <div className="w-10 h-1 rounded-full bg-slate-300" />
        </div>

        {/* Top Header + GPU-Sliding Capsule Mode Switcher */}
        <div className="px-4 sm:px-5 pt-2 sm:py-3.5 pb-3 border-b border-slate-200/70 flex items-center justify-between gap-2.5 bg-[#F6F5F2] sm:bg-white shrink-0">
          <div className="flex items-center gap-2.5 min-w-0">
            <div className="hidden sm:flex w-9 h-9 rounded-2xl bg-rose-600 text-white items-center justify-center shadow-sm shrink-0">
              <MapPin className="w-4.5 h-4.5" />
            </div>
            <div className="min-w-0">
              <h2 className="text-[17px] sm:text-base font-extrabold sm:font-bold text-slate-900 truncate">
                新增巡礼地点
              </h2>
              <p className="text-[11px] text-slate-500 truncate">
                搜店名自动匹配 Google 地图候选，支持单条与批量导入
              </p>
            </div>
          </div>

          <div className="flex items-center gap-2 shrink-0">
            <div className="relative inline-grid grid-cols-2 p-[3px] rounded-full bg-slate-200/80 sm:bg-slate-100 min-w-[120px] sm:min-w-[164px]">
              <div
                aria-hidden="true"
                className="pointer-events-none absolute top-[3px] bottom-[3px] left-[3px] w-[calc(50%-3px)] rounded-full bg-white shadow-xs transition-transform duration-300 ease-[cubic-bezier(0.32,0.72,0,1)] will-change-transform"
                style={{ transform: `translate3d(${mode === 'batch' ? 100 : 0}%, 0, 0)` }}
              />
              <button
                type="button"
                onClick={() => setMode('single')}
                className={`relative z-10 inline-flex items-center justify-center gap-1 px-2.5 sm:px-3 py-1 rounded-full text-[11.5px] sm:text-xs cursor-pointer transition-colors ${
                  mode === 'single' ? 'font-bold text-slate-900' : 'font-medium text-slate-500'
                }`}
              >
                <Plus className="w-3.5 h-3.5 hidden sm:inline" />
                <span>单条</span>
              </button>
              <button
                type="button"
                onClick={() => setMode('batch')}
                className={`relative z-10 inline-flex items-center justify-center gap-1 px-2.5 sm:px-3 py-1 rounded-full text-[11.5px] sm:text-xs cursor-pointer transition-colors ${
                  mode === 'batch' ? 'font-bold text-slate-900' : 'font-medium text-slate-500'
                }`}
              >
                <ListPlus className="w-3.5 h-3.5 hidden sm:inline" />
                <span>批量</span>
              </button>
            </div>

            <button
              type="button"
              onClick={onClose}
              className="w-8 h-8 rounded-full bg-white sm:bg-slate-100 hover:bg-slate-200 border border-slate-200/80 sm:border-0 text-slate-600 flex items-center justify-center cursor-pointer"
              aria-label="关闭"
            >
              <X className="w-4 h-4" />
            </button>
          </div>
        </div>

        {/* Main Split Body: Left Form/Batch + Right Live Map (collapsible on mobile) */}
        <div className="flex-1 min-h-0 flex flex-col lg:grid lg:grid-cols-12 overflow-hidden">
          {/* LEFT PANE */}
          <div className="flex-1 lg:flex-none lg:col-span-7 overflow-y-auto overscroll-contain p-3.5 sm:p-5 lg:border-r border-slate-200/70">
            {mode === 'single' ? (
              <form
                onSubmit={handleSubmitSingle}
                onKeyDown={(e) => {
                  if (e.key === 'Enter' && (e.target as HTMLElement)?.tagName === 'INPUT') {
                    e.preventDefault();
                  }
                }}
                className="space-y-3.5"
              >
                {/* Google Maps Instant Search Box (Hasutabi A1/A2 unified style) */}
                <div className="p-3 rounded-2xl bg-[#F6F5F2] border border-slate-200/80 space-y-2">
                  <div className="flex items-center justify-between gap-2 flex-wrap">
                    <span className="text-xs font-bold text-slate-900 inline-flex items-center gap-1.5">
                      <Sparkles className="w-3.5 h-3.5 text-rose-600" />
                      搜索 Google 地图自动匹配地点
                    </span>
                    <button
                      type="button"
                      onClick={() => setNoRegionLimit((v) => !v)}
                      className={`px-2 py-0.5 rounded-full text-[10.5px] font-semibold border cursor-pointer transition-colors ${
                        noRegionLimit
                          ? 'bg-amber-50 text-amber-700 border-amber-200'
                          : 'bg-white text-slate-600 border-slate-200 hover:bg-slate-50'
                      }`}
                    >
                      {noRegionLimit ? '全日本不限区' : '限定当前地区'}
                    </button>
                  </div>
                  <div className="flex gap-1.5">
                    <div className="relative flex-1 min-w-0">
                      <input
                        type="text"
                        value={googleSearchText}
                        onPaste={(e) => {
                          const text = e.clipboardData.getData('text');
                          const lines = text.split(/\r?\n/).map((l) => l.trim()).filter(Boolean);
                          if (lines.length >= 2) {
                            e.preventDefault();
                            setGoogleSearchText(lines[1]);
                            if (!nameZh.trim()) setNameZh(lines[0]);
                            if (!nameJa.trim()) setNameJa(lines[1]);
                          }
                        }}
                        onChange={(e) => setGoogleSearchText(e.target.value)}
                        onKeyDown={(e) => {
                          if (e.key === 'Enter') {
                            e.preventDefault();
                            e.stopPropagation();
                            if (e.nativeEvent.isComposing || e.keyCode === 229) return;
                            if (!googleSearchText.trim()) {
                              setCalibrateMsg({ type: 'err', text: '请输入要搜索的地点名称后再按回车' });
                              return;
                            }
                            handleGoogleSearchSingle(googleSearchText);
                          }
                        }}
                        placeholder="输入店名 / 日语名 / 地标（例如：近江町市場、グリルオーツカ）"
                        className="w-full pl-3 pr-7 py-2 rounded-xl border border-slate-200 bg-white text-xs text-slate-900 outline-none focus:border-rose-400"
                      />
                      {googleSearchText && (
                        <button
                          type="button"
                          onClick={() => {
                            setGoogleSearchText('');
                            setCalibrateMsg(null);
                          }}
                          aria-label="清空搜索词"
                          className="absolute right-2 top-1/2 -translate-y-1/2 w-4 h-4 rounded-full bg-slate-200/80 hover:bg-slate-300 text-slate-600 flex items-center justify-center cursor-pointer"
                        >
                          <X className="w-2.5 h-2.5" />
                        </button>
                      )}
                    </div>
                    <button
                      type="button"
                      disabled={calibrating}
                      onClick={() => handleGoogleSearchSingle(googleSearchText)}
                      className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-xl bg-rose-600 hover:bg-rose-700 text-white text-xs font-bold cursor-pointer disabled:opacity-60 shrink-0"
                    >
                      {calibrating ? (
                        <Loader2 className="w-3.5 h-3.5 animate-spin" />
                      ) : (
                        <Search className="w-3.5 h-3.5" />
                      )}
                      <span>搜索匹配</span>
                    </button>
                  </div>

                  {/* Google Candidates Dropdown */}
                  {candidates.length > 0 && (
                    <div className="space-y-1 pt-1">
                      <div className="text-[10.5px] font-semibold text-slate-600">
                        匹配到 {candidates.length} 个 Google 地图结果（点选切换）：
                      </div>
                      <div className="max-h-36 overflow-y-auto space-y-1 pr-0.5">
                        {candidates.map((c, idx) => {
                          const isPicked =
                            latStr === c.lat.toFixed(6) && lngStr === c.lng.toFixed(6);
                          return (
                            <button
                              key={`${c.lat}-${c.lng}-${idx}`}
                              type="button"
                              onClick={() => applyCandidateToSingle(c)}
                              className={`w-full text-left px-2.5 py-2 rounded-xl border text-xs transition-colors cursor-pointer ${
                                isPicked
                                  ? 'bg-rose-50/90 border-rose-500 ring-1 ring-rose-400/30'
                                  : 'bg-white border-slate-200/80 hover:bg-rose-50/40'
                              }`}
                            >
                              <div className="flex items-center justify-between gap-2">
                                <span className="font-bold text-slate-900 truncate">
                                  {c.displayName || '未命名地点'}
                                </span>
                                {isPicked && (
                                  <span className="text-[10px] font-bold text-rose-600 shrink-0">
                                    当前选中
                                  </span>
                                )}
                              </div>
                              <div className="text-[10.5px] text-slate-500 truncate mt-0.5">
                                {c.formattedAddress}
                              </div>
                            </button>
                          );
                        })}
                      </div>
                    </div>
                  )}

                  {calibrateMsg && (
                    <div
                      className={`text-[11px] flex items-center gap-1.5 ${
                        calibrateMsg.type === 'ok' ? 'text-emerald-700 font-medium' : 'text-rose-600'
                      }`}
                    >
                      {calibrateMsg.type === 'ok' && (
                        <CheckCircle2 className="w-3.5 h-3.5 shrink-0" />
                      )}
                      <span className="truncate">{calibrateMsg.text}</span>
                    </div>
                  )}
                </div>

                {/* Names */}
                <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                  <div>
                    <label className="block text-xs font-semibold text-slate-700 mb-1">
                      中文名称 <span className="text-rose-500">*</span>
                    </label>
                    <input
                      type="text"
                      value={nameZh}
                      onChange={(e) => {
                        const raw = e.target.value;
                        const lines = raw.split(/\r?\n/).map((l) => l.trim()).filter(Boolean);
                        if (lines.length >= 2) {
                          setNameZh(lines[0]);
                          setNameJa(lines[1]);
                          nameZhManuallyEditedRef.current = true;
                        } else {
                          setNameZh(raw);
                          nameZhManuallyEditedRef.current = raw.trim().length > 0;
                        }
                      }}
                      placeholder="例如：金泽城公园 石川门"
                      className="w-full px-3 py-2 rounded-xl border border-slate-200 text-xs focus:border-rose-400 outline-none"
                    />
                  </div>
                  <div>
                    <label className="block text-xs font-semibold text-slate-700 mb-1">
                      日语原名（Google 自动填充）
                    </label>
                    <input
                      type="text"
                      value={nameJa}
                      onChange={(e) => setNameJa(e.target.value)}
                      placeholder="例如：金沢城公園 石川門"
                      className="w-full px-3 py-2 rounded-xl border border-slate-200 text-xs focus:border-rose-400 outline-none"
                    />
                  </div>
                </div>

                {/* Category / Place Type / Region */}
                <div className="grid grid-cols-3 gap-2.5">
                  <div>
                    <label className="block text-xs font-semibold text-slate-700 mb-1">出处分类</label>
                    <select
                      value={sourceTag}
                      onChange={(e) => setSourceTag(e.target.value as SourceTagId)}
                      className="w-full px-2.5 py-2 rounded-xl border border-slate-200 text-xs bg-white outline-none focus:border-rose-400"
                    >
                      {categories.map((c) => (
                        <option key={c.id} value={c.id}>
                          {c.label}
                        </option>
                      ))}
                    </select>
                  </div>
                  <div>
                    <label className="block text-xs font-semibold text-slate-700 mb-1">场所类型</label>
                    <select
                      value={placeType}
                      onChange={(e) => setPlaceType(e.target.value as PlaceType)}
                      className="w-full px-2.5 py-2 rounded-xl border border-slate-200 text-xs bg-white outline-none focus:border-rose-400"
                    >
                      {Object.entries(PLACE_TYPE_META).map(([k, meta]) => (
                        <option key={k} value={k}>
                          {meta.emoji} {meta.label}
                        </option>
                      ))}
                    </select>
                  </div>
                  <div>
                    <label className="block text-xs font-semibold text-slate-700 mb-1">所属城市</label>
                    <select
                      value={regionId}
                      onChange={(e) => setRegionId(e.target.value)}
                      className="w-full px-2.5 py-2 rounded-xl border border-slate-200 text-xs bg-white outline-none focus:border-rose-400"
                    >
                      {regions.map((r) => (
                        <option key={r.id} value={r.id}>
                          {r.name}
                        </option>
                      ))}
                    </select>
                  </div>
                </div>

                {/* Coordinates + Google Maps Link Paste */}
                <div className="grid grid-cols-1 sm:grid-cols-12 gap-2">
                  <div className="sm:col-span-3">
                    <label className="block text-[10.5px] font-semibold text-slate-500 mb-0.5">纬度 Lat</label>
                    <input
                      type="text"
                      value={latStr}
                      onChange={(e) => setLatStr(e.target.value)}
                      placeholder="36.561325"
                      className="w-full px-2.5 py-1.5 rounded-xl border border-slate-200 bg-slate-50 text-xs font-mono outline-none focus:bg-white focus:border-rose-400"
                    />
                  </div>
                  <div className="sm:col-span-3">
                    <label className="block text-[10.5px] font-semibold text-slate-500 mb-0.5">经度 Lng</label>
                    <input
                      type="text"
                      value={lngStr}
                      onChange={(e) => setLngStr(e.target.value)}
                      placeholder="136.656205"
                      className="w-full px-2.5 py-1.5 rounded-xl border border-slate-200 bg-slate-50 text-xs font-mono outline-none focus:bg-white focus:border-rose-400"
                    />
                  </div>
                  <div className="sm:col-span-6">
                    <label className="block text-[10.5px] font-semibold text-slate-500 mb-0.5">
                      或粘贴 Google Maps 链接解析
                    </label>
                    <div className="flex gap-1">
                      <input
                        type="text"
                        value={coordPaste}
                        onChange={(e) => setCoordPaste(e.target.value)}
                        onKeyDown={(e) => {
                          if (e.key === 'Enter' && !e.nativeEvent.isComposing && e.keyCode !== 229) {
                            e.preventDefault();
                            handleApplyCoordPaste();
                          }
                        }}
                        placeholder="粘贴 Google Maps URL 或坐标…"
                        className="flex-1 min-w-0 px-2.5 py-1.5 rounded-xl border border-slate-200 text-xs outline-none focus:border-rose-400"
                      />
                      <button
                        type="button"
                        onClick={handleApplyCoordPaste}
                        className="px-2.5 py-1.5 rounded-lg bg-slate-100 hover:bg-slate-200 text-slate-700 text-xs font-semibold cursor-pointer shrink-0"
                      >
                        解析
                      </button>
                    </div>
                  </div>
                </div>

                {/* Hours & Closed Days */}
                <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                  <div>
                    <label className="block text-xs font-semibold text-slate-700 mb-1">营业时间</label>
                    <input
                      type="text"
                      value={hours}
                      onChange={(e) => setHours(e.target.value)}
                      placeholder="例如：10:00-18:00"
                      className="w-full px-3 py-1.5 rounded-xl border border-slate-200 text-xs outline-none focus:border-rose-400"
                    />
                  </div>
                  <div>
                    <label className="block text-xs font-semibold text-slate-700 mb-1">定休日</label>
                    <div className="flex flex-wrap gap-1">
                      {WEEKDAYS.map((w) => {
                        const active = closedDays.includes(w.code);
                        return (
                          <button
                            key={w.code}
                            type="button"
                            onClick={() => toggleClosedDay(w.code)}
                            className={`px-2 py-1 rounded-lg text-[11px] font-semibold border cursor-pointer transition-colors ${
                              active
                                ? 'bg-amber-500 text-white border-amber-500'
                                : 'bg-white text-slate-600 border-slate-200 hover:bg-slate-50'
                            }`}
                          >
                            {w.label}
                          </button>
                        );
                      })}
                    </div>
                  </div>
                </div>

                {/* Description */}
                <div>
                  <label className="block text-xs font-semibold text-slate-700 mb-1">
                    出处简介 / 巡礼备注（导入后也可随时修改）
                  </label>
                  <textarea
                    rows={2}
                    value={description}
                    onChange={(e) => setDescription(e.target.value)}
                    placeholder="例如：活动记录第 X 话、某卡面觉醒前背景、成员同款机位与点单推荐…"
                    className="w-full px-3 py-2 rounded-xl border border-slate-200 text-xs outline-none focus:border-rose-400 resize-none"
                  />
                </div>

                {/* Optional Cover Image */}
                <div>
                  <label className="block text-xs font-semibold text-slate-700 mb-1">封面图（可选）</label>
                  <input
                    ref={fileInputRef}
                    type="file"
                    accept="image/jpeg,image/png,image/webp,image/gif,image/avif"
                    className="hidden"
                    onChange={(e) => {
                      const f = e.target.files?.[0];
                      if (f) handleSelectImage(f);
                    }}
                  />
                  <div className="flex items-center gap-3">
                    {imagePreviewUrl ? (
                      <div className="relative w-24 h-16 rounded-xl overflow-hidden border border-slate-200 shrink-0">
                        <img src={imagePreviewUrl} alt="预览" className="w-full h-full object-cover" />
                        <button
                          type="button"
                          onClick={() => {
                            setImageFile(null);
                            setImagePreviewUrl(null);
                          }}
                          className="absolute top-1 right-1 w-5 h-5 rounded-full bg-black/60 text-white flex items-center justify-center cursor-pointer"
                        >
                          <X className="w-3 h-3" />
                        </button>
                      </div>
                    ) : null}
                    <button
                      type="button"
                      onClick={() => fileInputRef.current?.click()}
                      className={`flex-1 py-2.5 px-3 rounded-xl border border-dashed text-xs font-medium inline-flex items-center justify-center gap-1.5 cursor-pointer transition-colors ${
                        isDragOver
                          ? 'border-rose-500 bg-rose-50 text-rose-700'
                          : 'border-slate-300 hover:border-rose-400 hover:bg-rose-50/40 text-slate-600'
                      }`}
                    >
                      <Upload className="w-3.5 h-3.5 text-rose-500 shrink-0" />
                      <span className="truncate">
                        {isDragOver
                          ? '松开鼠标即可设为封面图'
                          : imageFile
                            ? `已选：${imageFile.name}`
                            : '点击选择、直接拖入或 Ctrl+V 粘贴封面图'}
                      </span>
                    </button>
                  </div>
                </div>

                {errorMsg && (
                  <div className="px-3 py-2 rounded-xl bg-rose-50 border border-rose-200 text-xs text-rose-700">
                    {errorMsg}
                  </div>
                )}

                <div className="flex items-center justify-end gap-2 pt-1">
                  <button
                    type="button"
                    onClick={onClose}
                    className="px-4 py-2 rounded-xl bg-slate-100 hover:bg-slate-200 text-slate-700 text-xs font-semibold cursor-pointer"
                  >
                    取消
                  </button>
                  <button
                    type="submit"
                    disabled={submitting}
                    className="px-5 py-2 rounded-xl bg-rose-600 hover:bg-rose-700 text-white text-xs font-bold shadow-sm inline-flex items-center gap-1.5 cursor-pointer disabled:opacity-60"
                  >
                    {submitting && <Loader2 className="w-3.5 h-3.5 animate-spin" />}
                    <span>保存到云端地图</span>
                  </button>
                </div>
              </form>
            ) : (
              /* BATCH IMPORT MODE (Hasutabi A1/A2 unified style) */
              <div className="space-y-3.5">
                <div className="p-3 rounded-2xl bg-[#F6F5F2] border border-slate-200/80 space-y-2.5">
                  <div className="flex items-center justify-between gap-2 flex-wrap">
                    <span className="text-xs font-bold text-slate-900">
                      批量粘贴地点清单（每行一条，支持「店名 | 简介」）
                    </span>
                    <div className="flex items-center gap-1.5 flex-wrap">
                      <button
                        type="button"
                        onClick={() => setNoRegionLimit((v) => !v)}
                        className={`px-2 py-0.5 rounded-full text-[10.5px] font-semibold border cursor-pointer transition-colors ${
                          noRegionLimit
                            ? 'bg-amber-50 text-amber-700 border-amber-200'
                            : 'bg-white text-slate-600 border-slate-200 hover:bg-slate-50'
                        }`}
                      >
                        {noRegionLimit ? '全日本不限区' : '限定当前地区'}
                      </button>
                      <select
                        value={sourceTag}
                        onChange={(e) => setSourceTag(e.target.value as SourceTagId)}
                        className="px-2 py-1 rounded-xl border border-slate-200 text-[11px] bg-white outline-none focus:border-rose-400"
                      >
                        {categories.map((c) => (
                          <option key={c.id} value={c.id}>
                            默认：{c.label}
                          </option>
                        ))}
                      </select>
                      <select
                        value={regionId}
                        onChange={(e) => setRegionId(e.target.value)}
                        className="px-2 py-1 rounded-xl border border-slate-200 text-[11px] bg-white outline-none focus:border-rose-400"
                      >
                        {regions.map((r) => (
                          <option key={r.id} value={r.id}>
                            {r.name}
                          </option>
                        ))}
                      </select>
                    </div>
                  </div>

                  <textarea
                    rows={4}
                    value={batchRawText}
                    onChange={(e) => setBatchRawText(e.target.value)}
                    placeholder={`示例（每行一个，可用 | 附带简介）：\n金沢おでん 赤玉 本店 | 成员探店同款金泽关东煮\nひがし茶屋街 箔一 | 金箔冰淇淋圣地\n卯辰山公園 見晴らし台`}
                    className="w-full px-3 py-2 rounded-xl border border-slate-200 bg-white text-xs outline-none focus:border-rose-400 resize-none font-mono"
                  />

                  <div className="flex items-center justify-between gap-2">
                    <span className="text-[11px] text-slate-500">
                      匹配完成后，点击任意条目可在右侧地图核对落点、切换候选并编辑简介
                    </span>
                    <button
                      type="button"
                      disabled={batchMatching}
                      onClick={parseBatchLinesAndMatch}
                      className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-xl bg-rose-600 hover:bg-rose-700 text-white text-xs font-bold cursor-pointer disabled:opacity-60 shrink-0"
                    >
                      {batchMatching ? (
                        <Loader2 className="w-3.5 h-3.5 animate-spin" />
                      ) : (
                        <Sparkles className="w-3.5 h-3.5" />
                      )}
                      <span>一键批量匹配 Google 地图</span>
                    </button>
                  </div>
                </div>

                {/* Matched Batch Preview List with Inline Description Editing */}
                {batchItems.length > 0 && (
                  <div className="space-y-2">
                    <div className="text-xs font-bold text-slate-700 flex items-center justify-between">
                      <span>匹配结果（已就绪 {matchedBatchCount} / {batchItems.length} 处）</span>
                      <span className="text-[11px] font-normal text-slate-400">点选条目可在右侧拖动大头针微调</span>
                    </div>
                    <div className="space-y-2 max-h-[300px] overflow-y-auto pr-0.5">
                      {batchItems.map((item) => {
                        const isSel = selectedBatchKey === item.key;
                        return (
                          <div
                            key={item.key}
                            onClick={() => setSelectedBatchKey(item.key)}
                            className={`p-2.5 rounded-2xl border transition-colors cursor-pointer space-y-2 ${
                              isSel
                                ? 'bg-rose-50/40 border-rose-300'
                                : 'bg-white border-slate-200 hover:bg-slate-50/70'
                            }`}
                          >
                            <div className="flex items-center justify-between gap-2">
                              <div className="flex items-center gap-1.5 min-w-0 flex-1">
                                {item.status === 'loading' && (
                                  <Loader2 className="w-3.5 h-3.5 animate-spin text-emerald-600 shrink-0" />
                                )}
                                {item.status === 'matched' && (
                                  <CheckCircle2 className="w-3.5 h-3.5 text-emerald-600 shrink-0" />
                                )}
                                {item.status === 'error' && (
                                  <AlertCircle className="w-3.5 h-3.5 text-rose-500 shrink-0" />
                                )}
                                <input
                                  type="text"
                                  value={item.nameZh}
                                  onClick={(e) => e.stopPropagation()}
                                  onChange={(e) =>
                                    setBatchItems((prev) =>
                                      prev.map((x) =>
                                        x.key === item.key ? { ...x, nameZh: e.target.value } : x
                                      )
                                    )
                                  }
                                  className="font-bold text-xs text-slate-900 bg-transparent border-b border-transparent focus:border-rose-400 outline-none flex-1 min-w-0"
                                />
                              </div>

                              <select
                                value={item.sourceTag}
                                onClick={(e) => e.stopPropagation()}
                                onChange={(e) =>
                                  setBatchItems((prev) =>
                                    prev.map((x) =>
                                      x.key === item.key
                                        ? { ...x, sourceTag: e.target.value as SourceTagId }
                                        : x
                                    )
                                  )
                                }
                                className="px-1.5 py-0.5 rounded-lg border border-slate-200 text-[10.5px] bg-white outline-none"
                              >
                                {categories.map((c) => (
                                  <option key={c.id} value={c.id}>
                                    {c.label}
                                  </option>
                                ))}
                              </select>

                              <button
                                type="button"
                                onClick={(e) => {
                                  e.stopPropagation();
                                  setBatchItems((prev) => prev.filter((x) => x.key !== item.key));
                                }}
                                className="text-slate-400 hover:text-rose-500 cursor-pointer"
                                aria-label="移除"
                              >
                                <Trash2 className="w-3.5 h-3.5" />
                              </button>
                            </div>

                            {item.status === 'matched' ? (
                              <div className="space-y-1.5">
                                <div className="text-[10.5px] text-slate-500 truncate">
                                  {item.nameJa} · {item.formattedAddress || `${item.lat?.toFixed(5)}, ${item.lng?.toFixed(5)}`}
                                </div>
                                {item.candidates.length > 1 && isSel && (
                                  <div className="flex flex-wrap gap-1">
                                    {item.candidates.map((cand, cIdx) => {
                                      const activeC =
                                        item.lat === cand.lat && item.lng === cand.lng;
                                      return (
                                        <button
                                          key={cIdx}
                                          type="button"
                                          onClick={(e) => {
                                            e.stopPropagation();
                                            setBatchItems((prev) =>
                                              prev.map((x) =>
                                                x.key === item.key
                                                  ? {
                                                      ...x,
                                                      nameJa: cand.displayName || x.nameJa,
                                                      lat: cand.lat,
                                                      lng: cand.lng,
                                                      hours: cand.hours || x.hours,
                                                      closedDays: toWeekdayCodes(cand.closedDays),
                                                      formattedAddress: cand.formattedAddress || ''
                                                    }
                                                  : x
                                              )
                                            );
                                          }}
                                          className={`px-2 py-0.5 rounded-full text-[10px] border cursor-pointer ${
                                            activeC
                                              ? 'bg-rose-600 text-white border-rose-600 font-bold'
                                              : 'bg-white text-slate-600 border-slate-200 hover:bg-rose-50/40'
                                          }`}
                                        >
                                          候选 {cIdx + 1}: {cand.displayName.slice(0, 12)}
                                        </button>
                                      );
                                    })}
                                  </div>
                                )}
                              </div>
                            ) : item.status === 'error' ? (
                              <div className="text-[10.5px] text-rose-600">
                                {item.errorMsg}（可选中此项后点击右侧地图直接落点）
                              </div>
                            ) : null}

                            {/* Inline Description Editor for each imported spot */}
                            <input
                              type="text"
                              value={item.description}
                              onClick={(e) => e.stopPropagation()}
                              onChange={(e) =>
                                setBatchItems((prev) =>
                                  prev.map((x) =>
                                    x.key === item.key ? { ...x, description: e.target.value } : x
                                  )
                                )
                              }
                              placeholder="填写该地点简介 / 巡礼备注…"
                              className="w-full px-2.5 py-1.5 rounded-lg border border-slate-200/90 bg-white text-[11px] outline-none focus:border-rose-400"
                            />
                          </div>
                        );
                      })}
                    </div>
                  </div>
                )}

                {errorMsg && (
                  <div className="px-3 py-2 rounded-xl bg-rose-50 border border-rose-200 text-xs text-rose-700">
                    {errorMsg}
                  </div>
                )}

                <div className="flex items-center justify-end gap-2 pt-1">
                  <button
                    type="button"
                    onClick={onClose}
                    className="px-4 py-2 rounded-xl bg-slate-100 hover:bg-slate-200 text-slate-700 text-xs font-semibold cursor-pointer"
                  >
                    取消
                  </button>
                  <button
                    type="button"
                    disabled={batchSaving || batchMatching || matchedBatchCount === 0}
                    onClick={handleSaveBatch}
                    className="px-5 py-2 rounded-xl bg-rose-600 hover:bg-rose-700 text-white text-xs font-bold shadow-sm inline-flex items-center gap-1.5 cursor-pointer disabled:opacity-50"
                  >
                    {batchSaving && <Loader2 className="w-3.5 h-3.5 animate-spin" />}
                    <span>批量入库 ({matchedBatchCount} 处)</span>
                  </button>
                </div>
              </div>
            )}
          </div>

          {/* Mobile Map Preview Toggle Bar */}
          <div className="lg:hidden px-3.5 py-2 bg-white border-t border-slate-200/80 flex items-center justify-between shrink-0">
            <span className="text-[11px] font-semibold text-slate-600 truncate">
              {activePreviewCoords
                ? `已定位：${activePreviewCoords.lat.toFixed(5)}, ${activePreviewCoords.lng.toFixed(5)}`
                : '校准预览地图（可展开点选落点）'}
            </span>
            <button
              type="button"
              onClick={() => setMobileMapOpen((v) => !v)}
              className="px-2.5 py-1 rounded-full bg-rose-50 border border-rose-200 text-rose-600 text-[11px] font-bold cursor-pointer shrink-0"
            >
              {mobileMapOpen ? '收起地图' : '展开地图微调'}
            </button>
          </div>

          {/* RIGHT PANE: Live Interactive Calibration Map */}
          <div
            className={`lg:col-span-5 relative bg-slate-100 flex-col shrink-0 ${
              mobileMapOpen ? 'flex h-[220px] lg:h-auto' : 'hidden lg:flex'
            }`}
          >
            <div ref={mapContainerRef} className="w-full flex-1 min-h-[200px]" />

            {/* Top-left hint pill */}
            <div className="pointer-events-none absolute top-3 left-3 z-10 px-2.5 py-1 rounded-full bg-white/92 border border-slate-200/80 shadow-sm text-[11px] font-semibold text-slate-700">
              {activePreviewCoords
                ? '可拖动红标或点击地图微调位置'
                : '搜索地点后将自动定位到这里'}
            </div>

            {/* Top-right Street / Satellite switcher */}
            <button
              type="button"
              onClick={() => setMiniBasemap((m) => (m === 'liberty' ? 'satellite' : 'liberty'))}
              className="absolute top-3 right-3 z-10 inline-flex items-center gap-1 px-2.5 py-1.5 rounded-full bg-white/95 hover:bg-white border border-slate-200/90 shadow-sm text-[11px] font-bold text-slate-700 cursor-pointer"
            >
              <Layers className="w-3.5 h-3.5 text-rose-600" />
              <span>{miniBasemap === 'liberty' ? '切卫星图' : '切街道图'}</span>
            </button>

            {/* Bottom bar: Live coordinates + Open in Google Maps to verify */}
            {activePreviewCoords && (
              <div className="absolute bottom-3 inset-x-3 z-10 px-3 py-2 rounded-2xl bg-white/95 border border-slate-200/90 shadow-md flex items-center justify-between gap-2">
                <span className="text-[11px] font-mono text-slate-600 truncate">
                  {activePreviewCoords.lat.toFixed(6)}, {activePreviewCoords.lng.toFixed(6)}
                </span>
                <a
                  href={`https://www.google.com/maps/search/?api=1&query=${activePreviewCoords.lat},${activePreviewCoords.lng}`}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="inline-flex items-center gap-1 text-[11px] font-bold text-rose-600 hover:text-rose-700 shrink-0"
                >
                  <span>Google 地图核对</span>
                  <ExternalLink className="w-3 h-3" />
                </a>
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
