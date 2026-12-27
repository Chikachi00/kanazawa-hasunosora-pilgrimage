import { useEffect, useRef, useState } from 'react';
import {
  X,
  Globe,
  Layers,
  Download,
  Check,
  History,
  MapPin,
  ChevronRight,
  ChevronLeft,
  RefreshCw,
  LogOut,
  LogIn,
  Flag,
  ExternalLink,
  Sparkles,
  CheckCircle2,
  XCircle
} from 'lucide-react';
import type { User } from '@supabase/supabase-js';
import { BASEMAPS, type BasemapId } from '../constants/basemaps';
import { useI18n } from '../i18n/LocaleContext';
import { getFeatureStrings } from '../i18n/featureStrings';
import { LOCALE_OPTIONS, type Locale, type LocalePref } from '../i18n/translations';
import {
  fetchRecentSpotEditLogs,
  fetchSpotFeedbackReports,
  updateSpotFeedbackStatus,
  type SpotEditLogRow,
  type SpotFeedbackReport
} from '../lib/supabase';

interface SettingsModalProps {
  basemapId: BasemapId;
  user?: User | null;
  isAdmin?: boolean;
  syncStatus?: 'idle' | 'syncing' | 'synced' | 'error';
  onSyncNow?: () => void;
  onOpenAuth?: () => void;
  onSignOut?: () => void;
  onSelectBasemap: (id: BasemapId) => void;
  onExportCheckins: () => void;
  onJumpToSpotId?: (spotId: string) => void;
  onClose: () => void;
}

const SYSTEM_LOCALE_NAMES: Record<Locale, string> = {
  zh: '中文',
  ja: '日本語',
  en: 'English',
  ko: '한국어'
};

const FEEDBACK_CAT_LABELS: Record<string, string> = {
  closed_permanently: '已闭店/停业',
  hours_changed: '营业/定休变动',
  wrong_location: '坐标偏移',
  wrong_photo: '图片有误',
  other: '其他建议'
};

const CHANGELOG_ITEMS = [
  {
    version: 'v1.3.7',
    date: '2026.12.28',
    notes: [
      '修复双端「编辑点位资料」无法修改「场所类型」（车站/机场、景点、餐饮、路过/机位等 11 类）的问题，现支持全站云端同步'
    ]
  },
  {
    version: 'v1.3.5',
    date: '2026.12.28',
    notes: [
      '交互手感与动效节奏精修：Android 新增核心按钮按压微缩反馈与轻触级马达滴答，手机端 Web 修复禁用缩放、16px 输入框防 iOS 放大与控件防长按误选'
    ]
  },
  {
    version: 'v1.3.4',
    date: '2026.12.28',
    notes: [
      '金泽 5 枚地标纪念章、打卡日期手账与巡礼日记全面接入 Supabase 云端同步，Android 与 Web 双端自动互通合并'
    ]
  },
  {
    version: 'v1.3.3',
    date: '2026.12.28',
    notes: [
      '手机端 Web 全面同步 App 最新功能：新增「北陆交通」4-Tab 底部导航、周游券平滑筛选卡片、3 段滑动胶囊与高清覆盖图双指缩放灯箱',
      '手机端 Web 同步上线「金泽站欢迎车票」1:1 跟手撕票彩蛋、5 枚金泽地标纪念章墙、打卡花瓣邮戳与日记、想去清单 Open-TSP 路线规划与地图按距离排序'
    ]
  },
  {
    version: 'v1.3.0',
    date: '2026.12.27',
    notes: [
      '新增「北陆交通」独立标签页，覆盖金泽・加贺・能登城际铁路、西日本 JR 巴士与北铁巴士，支持 JR 北陆 4 日券 / 金泽 1 日券一键对照',
      '新增「去哪怎么坐」金泽片区速查弹窗与超分高清 JR 覆盖图全屏缩放查看'
    ]
  },
  {
    version: 'v1.2.0',
    date: '2026.12.27',
    notes: [
      '新增抵达金泽站 1.5km 车票撕开欢迎彩蛋、5 枚金泽限定地标纪念章护照墙与打卡花瓣邮戳仪式',
      '新增想去清单 Open-TSP（Held-Karp / 2-Opt）智能步行路线规划与 Google 地图多点导航导出'
    ]
  },
  {
    version: 'v1.1.7',
    date: '2026.12.22',
    notes: [
      'Android 端云端取景焦点（focus）读写与全站渲染闭环，双端所见即所得'
    ]
  },
  {
    version: 'v1.1.6',
    date: '2026.12.22',
    notes: [
      'Android 全屏原图灯箱支持左右丝滑滑动翻看该地点的全部图集'
    ]
  },
  {
    version: 'v1.1.5',
    date: '2026.12.22',
    notes: [
      '全库巡礼点位扩充至 207 处（新增香林寺、金泽市町民文化馆、青少年综合研修中心前、石川综合体育中心、世界最长长椅）',
      '补齐手取鱼乐园高清图并升级 11 处点位封面为高清 WebP 原图'
    ]
  },
  {
    version: 'v1.1.4',
    date: '2026.12.22',
    notes: [
      'Android 新增纯触屏滑动微调图片取景位置，保存后全站双端同步',
      '双端圣地对比拼图改为完整无裁切原图渲染，彻底消除缩放拖动留白',
      'Web 端修复桌面比例尺重叠并提升点位卡片标题对比度至 9.5:1+'
    ]
  },
  {
    version: 'v1.1.3',
    date: '2026.12.21',
    notes: [
      'Android 与 Web 双端全量四语适配（简体中文 / 日本語 / English / 한국어）',
      '手机端 Web 极限帧率优化：限制 WebGL 像素比、移除毛玻璃回读与长列表虚拟化'
    ]
  },
  {
    version: 'v1.1.2',
    date: '2026.12.21',
    notes: [
      '修复 Android 端圣地对比拼图点击「满幅浮层」水印闪退问题',
      '手机端 Web 全面对齐 App 端 D2 详情页、精简「我的」页、收藏顶栏与独立图库/协作者弹窗'
    ]
  },
  {
    version: 'v1.1.1',
    date: '2026.12.21',
    notes: [
      '圣地对比拼图升级双图触控缩放拖动对齐与 5 款巡礼水印模板',
      '上下 / 左右 / 叠图切换升级为共享画布弹簧变形过渡',
      '手机端 Web 全面对齐 App 端图库管理、协作者与系统设置设计'
    ]
  },
  {
    version: 'v1.1.0',
    date: '2026.12.21',
    notes: [
      '新增金泽离线矢量底图包（App 端支持无网流畅缩放）',
      '新增圣地实景对比拼图工作台，支持相册导入与现场拍照',
      '上线公开点位勘误/闭店反馈通道与开发者审核队列'
    ]
  },
  {
    version: 'v1.0.13',
    date: '2026.12.21',
    notes: [
      '重构收藏页排版与足迹纪念海报一键生成',
      '支持在地图与点位页直接新增自定义圣地并自动校准坐标与定休日'
    ]
  }
];

type SettingsView = 'main' | 'logs' | 'feedback' | 'changelog';

export function SettingsModal({
  basemapId,
  user = null,
  isAdmin = false,
  syncStatus = 'idle',
  onSyncNow,
  onOpenAuth,
  onSignOut,
  onSelectBasemap,
  onExportCheckins,
  onJumpToSpotId,
  onClose
}: SettingsModalProps) {
  const { locale, pref, systemLocale, t, setPref } = useI18n();
  const fs = getFeatureStrings(locale);
  const [view, setView] = useState<SettingsView>('main');
  const [logs, setLogs] = useState<SpotEditLogRow[]>([]);
  const [loadingLogs, setLoadingLogs] = useState(false);

  const [reports, setReports] = useState<SpotFeedbackReport[]>([]);
  const [loadingReports, setLoadingReports] = useState(false);
  const [resolvingId, setResolvingId] = useState<string | null>(null);

  useEffect(() => {
    if (view !== 'logs') return;
    setLoadingLogs(true);
    fetchRecentSpotEditLogs(60)
      .then(setLogs)
      .catch(() => setLogs([]))
      .finally(() => setLoadingLogs(false));
  }, [view]);

  useEffect(() => {
    if (view !== 'feedback' || !isAdmin) return;
    setLoadingReports(true);
    fetchSpotFeedbackReports()
      .then(setReports)
      .catch(() => setReports([]))
      .finally(() => setLoadingReports(false));
  }, [view, isAdmin]);

  useEffect(() => {
    const onKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'Escape') {
        if (view !== 'main') setView('main');
        else onClose();
      }
    };
    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  }, [onClose, view]);

  const handleResolveReport = async (id: string, status: 'resolved' | 'dismissed') => {
    setResolvingId(id);
    try {
      await updateSpotFeedbackStatus(id, status, user?.email || 'admin');
      setReports((prev) => prev.map((r) => (r.id === id ? { ...r, status } : r)));
    } finally {
      setResolvingId(null);
    }
  };

  const viewTitle =
    view === 'logs'
      ? t.editLogsTab
      : view === 'feedback'
        ? fs.feedbackReviewTitle
        : view === 'changelog'
          ? fs.changelogTitle
          : t.settingsTitle;

  const backdropMouseDownRef = useRef(false);
  return (
    <div
      role="dialog"
      aria-label={t.settingsTitle}
      className="fixed inset-0 z-50 flex items-end sm:items-center justify-center bg-slate-900/40 sm:backdrop-blur-[2px] sm:p-4"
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
        className="w-full sm:max-w-[420px] max-h-[88vh] bg-[#F6F5F2] rounded-t-[26px] sm:rounded-[26px] shadow-2xl flex flex-col overflow-hidden"
        style={{ paddingBottom: 'env(safe-area-inset-bottom, 0px)' }}
        onClick={(e) => e.stopPropagation()}
      >
        {/* Mobile sheet drag handle */}
        <div className="flex justify-center pt-2.5 pb-1 sm:hidden shrink-0">
          <div className="w-10 h-1 rounded-full bg-slate-300" />
        </div>

        {/* Header */}
        <div className="flex items-center justify-between gap-2 px-4 sm:px-5 pt-2 sm:pt-4 pb-3 shrink-0">
          <div className="flex items-center gap-1.5 min-w-0">
            {view !== 'main' && (
              <button
                type="button"
                onClick={() => setView('main')}
                className="w-7 h-7 rounded-full bg-white border border-[#EAECEF] flex items-center justify-center text-slate-700 cursor-pointer shrink-0"
              >
                <ChevronLeft className="w-4 h-4" />
              </button>
            )}
            <h2 className="text-[18px] font-extrabold text-slate-900 truncate">{viewTitle}</h2>
          </div>

          <button
            type="button"
            onClick={onClose}
            aria-label="关闭"
            className="w-8 h-8 rounded-full bg-white border border-[#EAECEF] flex items-center justify-center text-slate-500 hover:text-slate-800 cursor-pointer shrink-0"
          >
            <X className="w-4 h-4" />
          </button>
        </div>

        {/* Body */}
        <div className="flex-1 overflow-y-auto px-4 sm:px-5 pb-5 space-y-3">
          {view === 'logs' && (
            <div className="space-y-2">
              {loadingLogs ? (
                <div className="space-y-2">
                  {[1, 2, 3, 4].map((n) => (
                    <div
                      key={n}
                      className="h-14 rounded-2xl bg-white border border-[#EAECEF] animate-pulse"
                    />
                  ))}
                </div>
              ) : logs.length === 0 ? (
                <div className="py-12 text-center text-xs text-slate-400">{t.emptyLogs}</div>
              ) : (
                logs.map((log) => (
                  <button
                    key={log.id}
                    type="button"
                    onClick={() => onJumpToSpotId?.(log.spot_id)}
                    className="w-full text-left rounded-2xl bg-white hover:bg-rose-50/40 border border-[#EAECEF] px-3.5 py-2.5 space-y-1 transition cursor-pointer"
                  >
                    <div className="flex items-center justify-between gap-2">
                      <span className="inline-flex items-center gap-1 text-xs font-bold text-slate-900 truncate">
                        <MapPin className="w-3 h-3 text-rose-600 shrink-0" />
                        <span className="truncate">{log.spot_name || log.spot_id}</span>
                      </span>
                      <span className="text-[10px] text-slate-400 shrink-0 tabular-nums">
                        {new Date(log.created_at).toLocaleString('zh-CN', {
                          month: '2-digit',
                          day: '2-digit',
                          hour: '2-digit',
                          minute: '2-digit'
                        })}
                      </span>
                    </div>
                    <div className="text-[11px] text-slate-600">
                      <span className="font-semibold text-rose-700">
                        {log.actor_name || log.actor_email || '协作者'}
                      </span>
                      <span> · {log.summary}</span>
                    </div>
                  </button>
                ))
              )}
            </div>
          )}

          {view === 'feedback' && isAdmin && (
            <div className="space-y-2.5">
              {loadingReports ? (
                <div className="space-y-2">
                  {[1, 2, 3].map((n) => (
                    <div
                      key={n}
                      className="h-20 rounded-2xl bg-white border border-[#EAECEF] animate-pulse"
                    />
                  ))}
                </div>
              ) : reports.length === 0 ? (
                <div className="bg-white rounded-2xl border border-[#EAECEF] py-12 text-center text-xs text-slate-400">
                  {fs.feedbackEmpty}
                </div>
              ) : (
                reports.map((rep) => {
                  const isPending = rep.status === 'pending';
                  return (
                    <div
                      key={rep.id}
                      className="bg-white rounded-2xl border border-[#EAECEF] p-3.5 space-y-2"
                    >
                      <div className="flex items-start justify-between gap-2">
                        <button
                          type="button"
                          onClick={() => onJumpToSpotId?.(rep.spot_id)}
                          className="text-left min-w-0 cursor-pointer"
                        >
                          <div className="text-xs font-extrabold text-slate-900 truncate">
                            {rep.spot_name || rep.spot_id}
                          </div>
                          <div className="text-[10px] text-slate-400 mt-0.5">
                            {new Date(rep.created_at).toLocaleString('zh-CN', {
                              month: '2-digit',
                              day: '2-digit',
                              hour: '2-digit',
                              minute: '2-digit'
                            })}
                            {rep.reporter_email ? ` · ${rep.reporter_email}` : ` · ${fs.feedbackAnonymous}`}
                          </div>
                        </button>
                        <span
                          className={`shrink-0 px-2 py-0.5 rounded-full text-[10px] font-bold ${
                            rep.status === 'resolved'
                              ? 'bg-emerald-50 text-emerald-700'
                              : rep.status === 'dismissed'
                                ? 'bg-slate-100 text-slate-500'
                                : 'bg-amber-50 text-amber-700'
                          }`}
                        >
                          {fs.feedbackCats[rep.category] || FEEDBACK_CAT_LABELS[rep.category] || rep.category}
                        </span>
                      </div>

                      <div className="text-xs text-slate-700 leading-relaxed bg-[#F8FAFC] rounded-xl px-3 py-2">
                        {rep.detail}
                      </div>

                      {isPending && (
                        <div className="flex items-center justify-end gap-1.5 pt-0.5">
                          <button
                            type="button"
                            disabled={resolvingId === rep.id}
                            onClick={() => void handleResolveReport(rep.id, 'dismissed')}
                            className="h-7 px-2.5 rounded-full bg-slate-100 hover:bg-slate-200 text-slate-600 text-[11px] font-semibold inline-flex items-center gap-1 cursor-pointer"
                          >
                            <XCircle className="w-3.5 h-3.5" />
                            <span>{fs.feedbackDismissBtn}</span>
                          </button>
                          <button
                            type="button"
                            disabled={resolvingId === rep.id}
                            onClick={() => void handleResolveReport(rep.id, 'resolved')}
                            className="h-7 px-3 rounded-full bg-emerald-600 hover:bg-emerald-700 text-white text-[11px] font-bold inline-flex items-center gap-1 cursor-pointer"
                          >
                            <CheckCircle2 className="w-3.5 h-3.5" />
                            <span>{fs.feedbackApproveBtn}</span>
                          </button>
                        </div>
                      )}
                    </div>
                  );
                })
              )}
            </div>
          )}

          {view === 'changelog' && (
            <div className="bg-white rounded-2xl border border-[#EAECEF] p-4 space-y-4">
              {CHANGELOG_ITEMS.map((item, idx) => (
                <div key={item.version} className="relative pl-5">
                  {idx < CHANGELOG_ITEMS.length - 1 && (
                    <div className="absolute left-[5px] top-4 bottom-[-16px] w-[1.5px] bg-slate-200" />
                  )}
                  <div
                    className={`absolute left-0 top-1.5 w-[11px] h-[11px] rounded-full border-2 border-white ${
                      idx === 0 ? 'bg-rose-600' : 'bg-slate-300'
                    }`}
                  />
                  <div className="flex items-center gap-2">
                    <span className="text-xs font-extrabold text-slate-900">{item.version}</span>
                    {idx === 0 && (
                      <span className="px-1.5 py-0.2 rounded-full bg-rose-50 text-rose-600 text-[9.5px] font-bold">
                        {fs.changelogLatest}
                      </span>
                    )}
                    <span className="text-[10.5px] text-slate-400 ml-auto">{item.date}</span>
                  </div>
                  <ul className="mt-1.5 space-y-1 text-[11.5px] text-slate-600 list-disc pl-3.5">
                    {item.notes.map((line) => (
                      <li key={line}>{line}</li>
                    ))}
                  </ul>
                </div>
              ))}
            </div>
          )}

          {view === 'main' && (
            <>
              {/* 1. Compact Cloud Sync Card (App A2 Style) */}
              <div className="bg-white rounded-2xl border border-[#EAECEF] p-3.5 space-y-2.5">
                <div className="flex items-center justify-between gap-2">
                  <div className="min-w-0">
                    <div className="text-[11px] font-bold text-rose-600">
                      {fs.cloudSyncEyebrow}
                    </div>
                    <div className="text-[13px] font-bold text-slate-900 truncate mt-0.5">
                      {user ? user.email : fs.localOfflineMode}
                    </div>
                  </div>
                  {user ? (
                    <span className="shrink-0 px-2 py-0.5 rounded-full bg-emerald-50 text-emerald-700 text-[10px] font-bold">
                      {fs.cloudConnected}
                    </span>
                  ) : null}
                </div>

                <div className="flex items-center gap-2">
                  {user ? (
                    <>
                      <button
                        type="button"
                        onClick={onSyncNow}
                        disabled={syncStatus === 'syncing'}
                        className="flex-1 h-9 rounded-full bg-rose-600 hover:bg-rose-700 disabled:opacity-75 text-white text-xs font-bold inline-flex items-center justify-center gap-1.5 cursor-pointer transition"
                      >
                        <RefreshCw
                          className={`w-3.5 h-3.5 ${syncStatus === 'syncing' ? 'animate-spin' : ''}`}
                        />
                        <span>{syncStatus === 'syncing' ? fs.syncingBtn : fs.syncNowBtn}</span>
                      </button>
                      {onSignOut && (
                        <button
                          type="button"
                          onClick={onSignOut}
                          className="h-9 px-3.5 rounded-full bg-white border border-slate-200 hover:bg-slate-50 text-slate-600 text-xs font-semibold inline-flex items-center gap-1 cursor-pointer"
                        >
                          <LogOut className="w-3.5 h-3.5" />
                          <span>{fs.signOutBtn}</span>
                        </button>
                      )}
                    </>
                  ) : (
                    onOpenAuth && (
                      <button
                        type="button"
                        onClick={() => {
                          onClose();
                          onOpenAuth();
                        }}
                        className="w-full h-9 rounded-full bg-rose-600 hover:bg-rose-700 text-white text-xs font-bold inline-flex items-center justify-center gap-1.5 cursor-pointer"
                      >
                        <LogIn className="w-3.5 h-3.5" />
                        <span>{fs.signInSyncBtn}</span>
                      </button>
                    )
                  )}
                </div>
              </div>

              {/* 2. Grouped Operations Card (Edit Logs + Admin Feedback Review + Export) */}
              <div className="bg-white rounded-2xl border border-[#EAECEF] divide-y divide-slate-100 overflow-hidden">
                <button
                  type="button"
                  onClick={() => setView('logs')}
                  className="w-full px-4 py-3 flex items-center justify-between gap-2.5 hover:bg-slate-50/70 transition cursor-pointer text-left"
                >
                  <div className="flex items-center gap-2.5 min-w-0">
                    <div className="w-7 h-7 rounded-lg bg-rose-50 text-rose-600 flex items-center justify-center shrink-0">
                      <History className="w-4 h-4" />
                    </div>
                    <div className="min-w-0">
                      <div className="text-[13px] font-bold text-slate-900">{t.editLogsTab}</div>
                      <div className="text-[10.5px] text-slate-400 truncate">
                        {fs.editLogsHint}
                      </div>
                    </div>
                  </div>
                  <ChevronRight className="w-4 h-4 text-slate-300 shrink-0" />
                </button>

                {isAdmin && (
                  <button
                    type="button"
                    onClick={() => setView('feedback')}
                    className="w-full px-4 py-3 flex items-center justify-between gap-2.5 hover:bg-slate-50/70 transition cursor-pointer text-left"
                  >
                    <div className="flex items-center gap-2.5 min-w-0">
                      <div className="w-7 h-7 rounded-lg bg-amber-50 text-amber-600 flex items-center justify-center shrink-0">
                        <Flag className="w-4 h-4" />
                      </div>
                      <div className="min-w-0">
                        <div className="text-[13px] font-bold text-slate-900">{fs.feedbackReviewTitle}</div>
                        <div className="text-[10.5px] text-slate-400 truncate">
                          {fs.feedbackReviewHint}
                        </div>
                      </div>
                    </div>
                    <ChevronRight className="w-4 h-4 text-slate-300 shrink-0" />
                  </button>
                )}

                <button
                  type="button"
                  onClick={onExportCheckins}
                  className="w-full px-4 py-3 flex items-center justify-between gap-2.5 hover:bg-slate-50/70 transition cursor-pointer text-left"
                >
                  <div className="flex items-center gap-2.5 min-w-0">
                    <div className="w-7 h-7 rounded-lg bg-slate-100 text-slate-600 flex items-center justify-center shrink-0">
                      <Download className="w-4 h-4" />
                    </div>
                    <div className="min-w-0">
                      <div className="text-[13px] font-bold text-slate-900">{t.exportProgress}</div>
                      <div className="text-[10.5px] text-slate-400 truncate">{t.exportHint}</div>
                    </div>
                  </div>
                  <ChevronRight className="w-4 h-4 text-slate-300 shrink-0" />
                </button>
              </div>

              {/* 3. Language & Basemap Grouped Card */}
              <div className="bg-white rounded-2xl border border-[#EAECEF] p-4 space-y-4">
                <div className="space-y-2">
                  <div className="flex items-center gap-1.5 text-xs font-extrabold text-slate-900">
                    <Globe className="w-3.5 h-3.5 text-rose-600" />
                    <span>{t.languageSection}</span>
                  </div>
                  <div className="grid grid-cols-2 gap-1.5">
                    {LOCALE_OPTIONS.map((opt) => {
                      const isSelected = pref === opt.id;
                      const label =
                        opt.id === 'auto'
                          ? t.followSystem(SYSTEM_LOCALE_NAMES[systemLocale])
                          : opt.native;
                      return (
                        <button
                          key={opt.id}
                          type="button"
                          onClick={() => setPref(opt.id as LocalePref)}
                          className={`h-8.5 px-3 rounded-xl text-xs font-semibold flex items-center justify-between gap-1.5 cursor-pointer transition ${
                            opt.id === 'auto' ? 'col-span-2' : ''
                          } ${
                            isSelected
                              ? 'bg-rose-50 text-rose-700 border-[1.5px] border-rose-500'
                              : 'bg-[#F8FAFC] hover:bg-slate-100 text-slate-700 border border-slate-200/70'
                          }`}
                        >
                          <span className="truncate">{label}</span>
                          {isSelected && <Check className="w-3.5 h-3.5 text-rose-600 shrink-0" />}
                        </button>
                      );
                    })}
                  </div>
                </div>

                <div className="space-y-2 pt-3 border-t border-slate-100">
                  <div className="flex items-center gap-1.5 text-xs font-extrabold text-slate-900">
                    <Layers className="w-3.5 h-3.5 text-slate-500" />
                    <span>{t.basemapSection}</span>
                  </div>
                  <div className="grid grid-cols-2 gap-1.5">
                    {BASEMAPS.map((bm) => {
                      const active = basemapId === bm.id;
                      return (
                        <button
                          key={bm.id}
                          type="button"
                          onClick={() => onSelectBasemap(bm.id)}
                          className={`h-8 px-2.5 rounded-xl text-[11px] font-semibold text-left truncate cursor-pointer transition ${
                            active
                              ? 'bg-slate-900 text-white'
                              : 'bg-[#F8FAFC] hover:bg-slate-100 text-slate-700 border border-slate-200/70'
                          }`}
                        >
                          {t.basemaps[bm.id]}
                        </button>
                      );
                    })}
                  </div>
                </div>
              </div>

              {/* 4. Compact Info Footer Card (App A2 Non-Bloated Info Rows) */}
              <div className="bg-white rounded-2xl border border-[#EAECEF] divide-y divide-slate-100 overflow-hidden">
                <a
                  href="https://github.com/Chikachi00/kanazawa-hasunosora-pilgrimage"
                  target="_blank"
                  rel="noopener noreferrer"
                  className="w-full px-4 py-2.5 flex items-center justify-between text-xs hover:bg-slate-50/70 transition"
                >
                  <span className="font-semibold text-slate-700">{fs.githubRepoTitle}</span>
                  <span className="inline-flex items-center gap-1 text-[11px] text-slate-400">
                    <span>Chikachi00</span>
                    <ExternalLink className="w-3 h-3" />
                  </span>
                </a>
                <button
                  type="button"
                  onClick={() => setView('changelog')}
                  className="w-full px-4 py-2.5 flex items-center justify-between text-xs hover:bg-slate-50/70 transition cursor-pointer"
                >
                  <span className="inline-flex items-center gap-1.5 font-semibold text-slate-700">
                    <Sparkles className="w-3.5 h-3.5 text-rose-500" />
                    <span>Hasutabi Web · v1.1.7</span>
                  </span>
                  <span className="inline-flex items-center gap-0.5 text-[11px] font-semibold text-rose-600">
                    <span>{fs.changelogTitle}</span>
                    <ChevronRight className="w-3.5 h-3.5" />
                  </span>
                </button>
              </div>
            </>
          )}
        </div>
      </div>
    </div>
  );
}
