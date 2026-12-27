import { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import { LocateFixed, Layers, Plus, Minus, Compass, CheckCircle2, AlertCircle } from 'lucide-react';
import type { User } from '@supabase/supabase-js';
import type {
  CategoryConfig,
  MapBounds,
  RegionsFile,
  SourceTagId,
  Spot,
  SpotMediaItem,
  WeekdayCode
} from './types';
import { BASEMAPS, type BasemapId } from './constants/basemaps';
import { MapCanvas, type MapCanvasHandle } from './components/MapCanvas';
import { CategoryBar } from './components/CategoryBar';
import { SpotGridPanel } from './components/SpotGridPanel';
import { SpotDetailCard } from './components/SpotDetailCard';
import { TopRightToolbar } from './components/TopRightToolbar';
import { NearbyPointCard } from './components/NearbyPointCard';
import { AuthModal } from './components/AuthModal';
import { AdminMediaModal } from './components/AdminMediaModal';
import { AddSpotModal, type NewSpotFormData } from './components/AddSpotModal';
import { ImageLightbox } from './components/ImageLightbox';
import { SettingsModal } from './components/SettingsModal';
import { PilgrimageCompareModal } from './components/PilgrimageCompareModal';
import { MobileBottomNav, type MobileTabId } from './components/mobile/MobileBottomNav';
import { MobileMapChrome } from './components/mobile/MobileMapChrome';
import { MobileTransitView, CoverageMapLightbox } from './components/mobile/MobileTransitView';
import { MobileFavoritesView } from './components/mobile/MobileFavoritesView';
import { MobileProfileView } from './components/mobile/MobileProfileView';
import { MobileClosedDaysSheet } from './components/mobile/MobileClosedDaysSheet';
import { MobileKanazawaTicketModal } from './components/mobile/MobileKanazawaTicketModal';
import { LandmarkStampUnlockDialog } from './components/mobile/MobileStampRituals';
import { getTodayWeekdayCode } from './components/mobile/mobileStrings';
import {
  findNearbyUnlockableStamp,
  formatTodayStampDate,
  isNearKanazawaStation,
  vibrateWebStamp,
  type KanazawaLandmarkStamp
} from './utils/kanazawaRituals';
import { formatDistanceShort } from './utils/routePlanner';
import { useI18n } from './i18n/LocaleContext';
import {
  createCustomSpot,
  deleteCustomSpot,
  deleteGlobalSpotCoord,
  fetchAdminRole,
  fetchCustomSpots,
  fetchGlobalSpotCoords,
  fetchGlobalSpotMedia,
  fetchGlobalSpotMeta,
  insertSpotEditLog,
  saveGlobalSpotCoord,
  saveGlobalSpotGallery,
  saveGlobalSpotMeta,
  supabase,
  updateCustomSpot,
  uploadSpotImageFile,
  type AdminRole,
  type CustomSpotPayload,
  type SpotCoordOverride,
  type SpotMediaOverride,
  type SpotMetaOverride,
  type UserProfile
} from './lib/supabase';
import { haversineMeters } from './utils/geo';
import { hydrateSpotsCatalog } from './utils/spotCatalog';
import { searchSpotsGlobally } from './utils/search';

const STORAGE_KEY = 'hasunosora_pilgrimage_checkins_v1';
const FAVORITES_KEY = 'hasunosora_pilgrimage_favorites_v1';
const CUSTOM_IMAGES_KEY = 'hasunosora_pilgrimage_custom_images_v1';
const PROFILE_KEY = 'hasunosora_pilgrimage_profile_v1';
const LAST_USER_ID_KEY = 'hasunosora_pilgrimage_last_uid_v1';
const STAMPS_KEY = 'hasunosora_pilgrimage_stamps_v1';
const CHECKIN_DATES_KEY = 'hasunosora_pilgrimage_checkin_dates_v1';
const CHECKIN_NOTES_KEY = 'hasunosora_pilgrimage_checkin_notes_v1';
const KANAZAWA_WELCOME_SEEN_KEY = 'hasunosora_kanazawa_welcome_seen_v1';

export default function App() {
  const { locale, t, switching } = useI18n();
  const mapRef = useRef<MapCanvasHandle | null>(null);

  const [spots, setSpots] = useState<Spot[]>([]);
  const [categories, setCategories] = useState<CategoryConfig[]>([]);
  const [regionsFile, setRegionsFile] = useState<RegionsFile | null>(null);
  const [loading, setLoading] = useState(true);
  const [loadError, setLoadError] = useState<string | null>(null);

  const [query, setQuery] = useState('');
  const [activeCategories, setActiveCategories] = useState<Set<SourceTagId>>(new Set());
  const [bounds, setBounds] = useState<MapBounds | null>(null);
  const initialSpotParamRef = useRef<string | null>(
    new URLSearchParams(window.location.search).get('spot')
  );
  const [selectedSpotId, setSelectedSpotId] = useState<string | null>(
    () => initialSpotParamRef.current
  );
  const [hoveredSpotId, setHoveredSpotId] = useState<string | null>(null);
  const [pickedPoint, setPickedPoint] = useState<{ lat: number; lng: number } | null>(null);
  const [currentRegionId, setCurrentRegionId] = useState('kanazawa');
  const [selectedWeekday, setSelectedWeekday] = useState<WeekdayCode | null>(null);
  const [basemapId, setBasemapId] = useState<BasemapId>('liberty');
  const [basemapMenuOpen, setBasemapMenuOpen] = useState(false);
  const basemapMenuRef = useRef<HTMLDivElement | null>(null);
  const [gridCollapsed, setGridCollapsed] = useState(false);

  // Mobile Shell state (< 640px mimics the Kotlin Android app experience)
  const [isMobile, setIsMobile] = useState<boolean>(() =>
    typeof window !== 'undefined' ? window.innerWidth < 640 : false
  );
  const [mobileTab, setMobileTab] = useState<MobileTabId>('map');
  const [mobileClosedDaysOpen, setMobileClosedDaysOpen] = useState(false);
  const [coverageMapOpen, setCoverageMapOpen] = useState(false);
  const [userLocation, setUserLocation] = useState<{ lat: number; lng: number } | null>(null);
  const [welcomeTicketState, setWelcomeTicketState] = useState<{ open: boolean; isTest: boolean }>({
    open: false,
    isTest: false
  });
  const [activeStampModal, setActiveStampModal] = useState<{
    stamp: KanazawaLandmarkStamp;
    date: string;
    isPreview: boolean;
  } | null>(null);
  const [unlockedStamps, setUnlockedStamps] = useState<Record<string, string>>(() => {
    try {
      const saved = localStorage.getItem(STAMPS_KEY);
      if (saved) return JSON.parse(saved);
    } catch {
      // ignore
    }
    return {};
  });
  const [checkinDates, setCheckinDates] = useState<Record<string, string>>(() => {
    try {
      const saved = localStorage.getItem(CHECKIN_DATES_KEY);
      if (saved) return JSON.parse(saved);
    } catch {
      // ignore
    }
    return {};
  });
  const [checkinNotes, setCheckinNotes] = useState<Record<string, string>>(() => {
    try {
      const saved = localStorage.getItem(CHECKIN_NOTES_KEY);
      if (saved) return JSON.parse(saved);
    } catch {
      // ignore
    }
    return {};
  });
  const [compareSpot, setCompareSpot] = useState<Spot | null>(null);
  const [mapBearing, setMapBearing] = useState(0);

  useEffect(() => {
    const mq = window.matchMedia('(max-width: 639px)');
    const onChange = (e: MediaQueryListEvent) => setIsMobile(e.matches);
    setIsMobile(mq.matches);
    mq.addEventListener('change', onChange);
    return () => mq.removeEventListener('change', onChange);
  }, []);

  useEffect(() => {
    if (!basemapMenuOpen) return;
    const onPointerDown = (e: MouseEvent) => {
      if (basemapMenuRef.current && !basemapMenuRef.current.contains(e.target as Node)) {
        setBasemapMenuOpen(false);
      }
    };
    const onKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'Escape') setBasemapMenuOpen(false);
    };
    window.addEventListener('mousedown', onPointerDown);
    window.addEventListener('keydown', onKeyDown);
    return () => {
      window.removeEventListener('mousedown', onPointerDown);
      window.removeEventListener('keydown', onKeyDown);
    };
  }, [basemapMenuOpen]);

  const [user, setUser] = useState<User | null>(null);
  const [adminRole, setAdminRole] = useState<AdminRole>(null);
  const isAdmin = adminRole !== null;
  const isOwner = adminRole === 'owner';
  const [authModalOpen, setAuthModalOpen] = useState(false);
  const [settingsOpen, setSettingsOpen] = useState(false);
  const [adminMediaOpen, setAdminMediaOpen] = useState(false);
  const [adminModalTab, setAdminModalTab] = useState<'media' | 'team'>('media');
  const [addSpotModalOpen, setAddSpotModalOpen] = useState(false);
  const [customSpots, setCustomSpots] = useState<Spot[]>([]);
  const [lightboxState, setLightboxState] = useState<{ spot: Spot; index: number } | null>(null);
  const [globalSpotMedia, setGlobalSpotMedia] = useState<Record<string, SpotMediaOverride>>({});
  const [globalSpotCoords, setGlobalSpotCoords] = useState<Record<string, SpotCoordOverride>>({});
  const [globalSpotMeta, setGlobalSpotMeta] = useState<Record<string, SpotMetaOverride>>({});
  const [coordPickMode, setCoordPickMode] = useState(false);
  const [draftCoord, setDraftCoord] = useState<{ lat: number; lng: number } | null>(null);
  const [syncStatus, setSyncStatus] = useState<'idle' | 'syncing' | 'synced' | 'error'>('idle');
  const [syncToast, setSyncToast] = useState<{ kind: 'success' | 'error'; text: string } | null>(null);
  const syncToastTimerRef = useRef<number | null>(null);

  const showSyncToast = useCallback((kind: 'success' | 'error', text: string) => {
    setSyncToast({ kind, text });
    if (syncToastTimerRef.current) {
      window.clearTimeout(syncToastTimerRef.current);
    }
    syncToastTimerRef.current = window.setTimeout(() => {
      setSyncToast(null);
      syncToastTimerRef.current = null;
    }, 2800);
  }, []);
  const [profile, setProfile] = useState<UserProfile>(() => {
    try {
      const saved = localStorage.getItem(PROFILE_KEY);
      if (saved) return JSON.parse(saved);
    } catch {
      // ignore
    }
    return { nickname: '莲之空旅人', handle: '', avatarUrl: '' };
  });

  const [checkedIds, setCheckedIds] = useState<Set<string>>(() => {
    try {
      const saved = localStorage.getItem(STORAGE_KEY);
      if (saved) {
        const parsed = JSON.parse(saved);
        if (Array.isArray(parsed)) return new Set(parsed);
      }
    } catch {
      // ignore storage errors
    }
    return new Set();
  });

  const [favoriteIds, setFavoriteIds] = useState<Set<string>>(() => {
    try {
      const saved = localStorage.getItem(FAVORITES_KEY);
      if (saved) {
        const parsed = JSON.parse(saved);
        if (Array.isArray(parsed)) return new Set(parsed);
      }
    } catch {
      // ignore storage errors
    }
    return new Set();
  });

  const [customImages, setCustomImages] = useState<Record<string, string>>(() => {
    try {
      const saved = localStorage.getItem(CUSTOM_IMAGES_KEY);
      if (saved) return JSON.parse(saved);
    } catch {
      // ignore
    }
    return {};
  });

  const pushCloudState = useCallback(
    async (
      targetUser: User,
      nextChecked: Set<string>,
      nextFavorites: Set<string>,
      nextImages: Record<string, string>,
      nextProfile: UserProfile,
      nextStamps?: Record<string, string>,
      nextCheckinDates?: Record<string, string>,
      nextCheckinNotes?: Record<string, string>
    ) => {
      setSyncStatus('syncing');
      const { error } = await supabase.from('pilgrimage_user_state').upsert({
        user_id: targetUser.id,
        nickname: nextProfile.nickname || '莲之空旅人',
        handle: nextProfile.handle || '',
        avatar_url: nextProfile.avatarUrl || '',
        checked_ids: [...nextChecked],
        favorite_ids: [...nextFavorites],
        custom_images: nextImages,
        landmark_stamps: nextStamps ?? unlockedStamps,
        checkin_dates: nextCheckinDates ?? checkinDates,
        checkin_notes: nextCheckinNotes ?? checkinNotes,
        updated_at: new Date().toISOString()
      });
      setSyncStatus(error ? 'error' : 'synced');
      return !error;
    },
    [unlockedStamps, checkinDates, checkinNotes]
  );

  const syncWithCloud = useCallback(
    async (targetUser: User, showFeedback = false) => {
      setSyncStatus('syncing');
      const { data, error } = await supabase
        .from('pilgrimage_user_state')
        .select(
          'nickname, handle, avatar_url, checked_ids, favorite_ids, custom_images, landmark_stamps, checkin_dates, checkin_notes'
        )
        .eq('user_id', targetUser.id)
        .maybeSingle();

      if (error) {
        setSyncStatus('error');
        if (showFeedback) {
          const failMsg =
            locale === 'ja'
              ? 'クラウド同期に失敗しました'
              : locale === 'en'
                ? 'Cloud sync failed, please retry'
                : locale === 'ko'
                  ? '클라우드 동기화 실패, 다시 시도해 주세요'
                  : '云端同步失败，请检查网络后重试';
          showSyncToast('error', failMsg);
        }
        return;
      }

      let prevUid: string | null = null;
      try {
        prevUid = localStorage.getItem(LAST_USER_ID_KEY);
      } catch {
        // ignore
      }
      const isSwitchedAccount = Boolean(prevUid && prevUid !== targetUser.id);

      const googleAvatar =
        (targetUser.user_metadata?.avatar_url as string | undefined) ||
        (targetUser.user_metadata?.picture as string | undefined) ||
        '';
      const googleName =
        (targetUser.user_metadata?.full_name as string | undefined) ||
        (targetUser.user_metadata?.name as string | undefined) ||
        targetUser.email?.split('@')[0] ||
        '莲之空旅人';
      const defaultHandle = targetUser.email?.split('@')[0] || '';

      // Strictly isolate profile per user: cloud row -> targetUser's Google metadata (never leak previous user's localStorage)
      const mergedProfile: UserProfile = {
        nickname:
          data?.nickname && data.nickname !== '莲之空旅人'
            ? data.nickname
            : googleName,
        handle: data?.handle || defaultHandle,
        avatarUrl: data?.avatar_url || googleAvatar
      };

      const remoteChecked = Array.isArray(data?.checked_ids) ? data.checked_ids : [];
      const remoteFavorites = Array.isArray(data?.favorite_ids) ? data.favorite_ids : [];
      const remoteImages =
        data?.custom_images && typeof data.custom_images === 'object' ? data.custom_images : {};
      const remoteStamps: Record<string, string> =
        data?.landmark_stamps && typeof data.landmark_stamps === 'object'
          ? (data.landmark_stamps as Record<string, string>)
          : {};
      const remoteDates: Record<string, string> =
        data?.checkin_dates && typeof data.checkin_dates === 'object'
          ? (data.checkin_dates as Record<string, string>)
          : {};
      const remoteNotes: Record<string, string> =
        data?.checkin_notes && typeof data.checkin_notes === 'object'
          ? (data.checkin_notes as Record<string, string>)
          : {};

      const mergedChecked = isSwitchedAccount
        ? new Set<string>(remoteChecked)
        : new Set<string>([...checkedIds, ...remoteChecked]);
      const mergedFavorites = isSwitchedAccount
        ? new Set<string>(remoteFavorites)
        : new Set<string>([...favoriteIds, ...remoteFavorites]);
      const mergedImages: Record<string, string> = isSwitchedAccount
        ? { ...remoteImages }
        : { ...remoteImages, ...customImages };
      const mergedStamps: Record<string, string> = isSwitchedAccount
        ? { ...remoteStamps }
        : { ...remoteStamps, ...unlockedStamps };
      const mergedDates: Record<string, string> = isSwitchedAccount
        ? { ...remoteDates }
        : { ...remoteDates, ...checkinDates };
      const mergedNotes: Record<string, string> = isSwitchedAccount
        ? { ...remoteNotes }
        : { ...remoteNotes, ...checkinNotes };

      setProfile(mergedProfile);
      setCheckedIds(mergedChecked);
      setFavoriteIds(mergedFavorites);
      setCustomImages(mergedImages);
      setUnlockedStamps(mergedStamps);
      setCheckinDates(mergedDates);
      setCheckinNotes(mergedNotes);
      try {
        localStorage.setItem(LAST_USER_ID_KEY, targetUser.id);
        localStorage.setItem(PROFILE_KEY, JSON.stringify(mergedProfile));
        localStorage.setItem(STORAGE_KEY, JSON.stringify([...mergedChecked]));
        localStorage.setItem(FAVORITES_KEY, JSON.stringify([...mergedFavorites]));
        localStorage.setItem(CUSTOM_IMAGES_KEY, JSON.stringify(mergedImages));
        localStorage.setItem(STAMPS_KEY, JSON.stringify(mergedStamps));
        localStorage.setItem(CHECKIN_DATES_KEY, JSON.stringify(mergedDates));
        localStorage.setItem(CHECKIN_NOTES_KEY, JSON.stringify(mergedNotes));
      } catch {
        // ignore
      }

      const ok = await pushCloudState(
        targetUser,
        mergedChecked,
        mergedFavorites,
        mergedImages,
        mergedProfile,
        mergedStamps,
        mergedDates,
        mergedNotes
      );
      if (showFeedback) {
        if (ok) {
          const c = mergedChecked.size;
          const f = mergedFavorites.size;
          const okMsg =
            locale === 'ja'
              ? `クラウド同期完了 · 訪問 ${c} · 行きたい ${f}`
              : locale === 'en'
                ? `Cloud synced · ${c} visited · ${f} wishlist`
                : locale === 'ko'
                  ? `클라우드 동기화 완료 · 방문 ${c} · 가고 싶음 ${f}`
                  : `云端同步成功 · 打卡 ${c} · 想去 ${f}`;
          showSyncToast('success', okMsg);
        } else {
          const failMsg =
            locale === 'ja'
              ? 'クラウド同期に失敗しました'
              : locale === 'en'
                ? 'Cloud sync failed, please retry'
                : locale === 'ko'
                  ? '클라우드 동기화 실패, 다시 시도해 주세요'
                  : '云端同步失败，请检查网络后重试';
          showSyncToast('error', failMsg);
        }
      }
    },
    [
      checkedIds,
      favoriteIds,
      customImages,
      unlockedStamps,
      checkinDates,
      checkinNotes,
      pushCloudState,
      locale,
      showSyncToast
    ]
  );

  const handleSaveProfile = (nextProfile: UserProfile) => {
    setProfile(nextProfile);
    try {
      localStorage.setItem(PROFILE_KEY, JSON.stringify(nextProfile));
    } catch {
      // ignore
    }
    if (user) pushCloudState(user, checkedIds, favoriteIds, customImages, nextProfile);
  };

  const mapCustomRowToSpot = (row: CustomSpotPayload): Spot => ({
    id: row.id,
    nameZh: row.name_zh,
    nameJa: row.name_ja,
    sourceTag: row.source_tag as SourceTagId,
    placeType: row.place_type as Spot['placeType'],
    regionId: row.region_id,
    lat: row.lat,
    lng: row.lng,
    description: row.description,
    hours: row.hours ?? undefined,
    closedDays: (Array.isArray(row.closed_days) ? row.closed_days : []) as WeekdayCode[],
    image: row.image ?? undefined,
    status: (row.status as Spot['status']) ?? undefined
  });

  useEffect(() => {
    // Load global admin-uploaded spot thumbnails, calibrated coordinates, metadata overrides & custom spots for all visitors
    fetchGlobalSpotMedia().then(setGlobalSpotMedia).catch(() => {});
    fetchGlobalSpotCoords().then(setGlobalSpotCoords).catch(() => {});
    fetchGlobalSpotMeta().then(setGlobalSpotMeta).catch(() => {});
    fetchCustomSpots()
      .then((rows) => setCustomSpots(rows.map(mapCustomRowToSpot)))
      .catch(() => {});

    supabase.auth.getSession().then(({ data }) => {
      const current = data.session?.user ?? null;
      setUser(current);
      fetchAdminRole(current?.email).then(setAdminRole).catch(() => setAdminRole(null));
      if (current) syncWithCloud(current);
    });

    const { data: sub } = supabase.auth.onAuthStateChange((event, session) => {
      const nextUser = session?.user ?? null;
      setUser(nextUser);
      fetchAdminRole(nextUser?.email).then(setAdminRole).catch(() => setAdminRole(null));
      if (nextUser) {
        syncWithCloud(nextUser);
      } else {
        setSyncStatus('idle');
        if (event === 'SIGNED_OUT') {
          setProfile({ nickname: '莲之空旅人', handle: '', avatarUrl: '' });
          setCheckedIds(new Set());
          setFavoriteIds(new Set());
          setCustomImages({});
          setUnlockedStamps({});
          setCheckinDates({});
          setCheckinNotes({});
          try {
            localStorage.removeItem(LAST_USER_ID_KEY);
            localStorage.removeItem(PROFILE_KEY);
            localStorage.removeItem(STORAGE_KEY);
            localStorage.removeItem(FAVORITES_KEY);
            localStorage.removeItem(CUSTOM_IMAGES_KEY);
            localStorage.removeItem(STAMPS_KEY);
            localStorage.removeItem(CHECKIN_DATES_KEY);
            localStorage.removeItem(CHECKIN_NOTES_KEY);
          } catch {
            // ignore
          }
        }
      }
    });

    return () => sub.subscription.unsubscribe();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const applyGalleryUpdate = async (spotId: string, nextGallery: SpotMediaItem[]) => {
    if (!user || !isAdmin) throw new Error('仅管理员可操作全站图库');
    await saveGlobalSpotGallery(spotId, nextGallery, user.id);
    setGlobalSpotMedia((prev) => {
      const next = { ...prev };
      if (nextGallery.length === 0) {
        delete next[spotId];
      } else {
        next[spotId] = {
          url: nextGallery[0].url,
          focus: nextGallery[0].focus || '50% 25%',
          gallery: nextGallery
        };
      }
      return next;
    });
  };

  const recordSpotEdit = (spotId: string, action: string, summary: string) => {
    if (!user) return;
    const spotObj = spots.find((s) => s.id === spotId);
    const spotName = spotObj ? spotObj.nameZh || spotObj.nameJa : spotId;
    insertSpotEditLog({
      spotId,
      spotName,
      action,
      summary,
      actorId: user.id,
      actorEmail: user.email || '',
      actorName: profile.nickname || user.email?.split('@')[0] || '协作者'
    }).catch(() => {});
  };

  const handleAdminUploadSpotFiles = async (spotId: string, files: File[]) => {
    if (!user || !isAdmin) throw new Error('仅管理员可上传全站图片');
    const valid = files.filter((f) => f.type.startsWith('image/'));
    if (valid.length === 0) return;
    const urls = await Promise.all(valid.map((f) => uploadSpotImageFile(spotId, f)));
    const existing = globalSpotMedia[spotId]?.gallery ?? [];
    const appended: SpotMediaItem[] = urls.map((url) => ({ url, focus: '50% 25%' }));
    await applyGalleryUpdate(spotId, [...existing, ...appended]);
    recordSpotEdit(spotId, 'upload_image', `上传了 ${valid.length} 张巡礼图片`);
  };

  const handleAdminAddSpotUrl = async (spotId: string, url: string) => {
    if (!user || !isAdmin) throw new Error('仅管理员可保存全站图片');
    const trimmed = url.trim();
    if (!trimmed) return;
    const existing = globalSpotMedia[spotId]?.gallery ?? [];
    await applyGalleryUpdate(spotId, [...existing, { url: trimmed, focus: '50% 25%' }]);
    recordSpotEdit(spotId, 'add_image_url', '添加了 1 张图片链接');
  };

  const handleAdminSaveSpotFocus = async (spotId: string, index: number, focus: string) => {
    if (!user || !isAdmin) throw new Error('仅管理员可保存取景位置');
    const existing = globalSpotMedia[spotId]?.gallery;
    const baseSpot = spots.find((s) => s.id === spotId);
    const list: SpotMediaItem[] =
      existing && existing.length > 0
        ? existing.map((item) => ({ ...item }))
        : baseSpot?.image
          ? [{ url: baseSpot.image, focus: baseSpot.imageFocus || '50% 50%' }]
          : [];
    if (!list[index]) return;
    list[index] = { ...list[index], focus };
    await applyGalleryUpdate(spotId, list);
    recordSpotEdit(spotId, 'update_focus', `调整了第 ${index + 1} 张图片的取景构图`);
  };

  const handleAdminSetCover = async (spotId: string, index: number) => {
    if (!user || !isAdmin) throw new Error('仅管理员可调整封面');
    const existing = globalSpotMedia[spotId]?.gallery;
    if (!existing || index <= 0 || index >= existing.length) return;
    const next = [...existing];
    const [picked] = next.splice(index, 1);
    next.unshift(picked);
    await applyGalleryUpdate(spotId, next);
    recordSpotEdit(spotId, 'set_cover', `将第 ${index + 1} 张图片设为封面`);
  };

  const handleAdminRemoveImage = async (spotId: string, index: number) => {
    if (!user || !isAdmin) throw new Error('仅管理员可删除图片');
    const existing = globalSpotMedia[spotId]?.gallery;
    if (!existing || index < 0 || index >= existing.length) return;
    const next = existing.filter((_, i) => i !== index);
    await applyGalleryUpdate(spotId, next);
    recordSpotEdit(spotId, 'delete_image', `删除了第 ${index + 1} 张巡礼图片`);
  };

  const handleAdminSaveSpotCoord = async (spotId: string, lat: number, lng: number) => {
    if (!user || !isAdmin) throw new Error('仅管理员或协作者可校准坐标');
    await saveGlobalSpotCoord(spotId, lat, lng, user.id);
    setGlobalSpotCoords((prev) => ({
      ...prev,
      [spotId]: { lat: Number(lat.toFixed(6)), lng: Number(lng.toFixed(6)) }
    }));
    recordSpotEdit(spotId, 'update_coord', `校准坐标为 ${lat.toFixed(5)}, ${lng.toFixed(5)}`);
    mapRef.current?.flyTo(lat, lng, 17);
  };

  const handleAdminResetSpotCoord = async (spotId: string) => {
    if (!user || !isAdmin) throw new Error('仅管理员或协作者可操作');
    await deleteGlobalSpotCoord(spotId);
    setGlobalSpotCoords((prev) => {
      const next = { ...prev };
      delete next[spotId];
      return next;
    });
    recordSpotEdit(spotId, 'reset_coord', '恢复了点位默认坐标');
  };

  const handleCreateCustomSpot = async (form: NewSpotFormData) => {
    if (!user || !isAdmin) throw new Error('仅开发者或协作者可新增巡礼地点');
    const newId = `custom-${Date.now()}-${Math.random().toString(36).slice(2, 6)}`;
    let uploadedUrl: string | null = null;
    if (form.imageFile) {
      uploadedUrl = await uploadSpotImageFile(newId, form.imageFile);
    }
    const created = await createCustomSpot({
      id: newId,
      name_zh: form.nameZh,
      name_ja: form.nameJa,
      source_tag: form.sourceTag,
      place_type: form.placeType,
      region_id: form.regionId,
      lat: form.lat,
      lng: form.lng,
      description: form.description,
      hours: form.hours || null,
      closed_days: form.closedDays,
      image: uploadedUrl,
      status: null,
      created_by: user.id
    });
    if (uploadedUrl) {
      await applyGalleryUpdate(newId, [{ url: uploadedUrl, focus: '50% 25%' }]);
    }
    const newSpot = mapCustomRowToSpot(created);
    setCustomSpots((prev) => [newSpot, ...prev]);
    insertSpotEditLog({
      spotId: newId,
      spotName: newSpot.nameZh || newSpot.nameJa,
      action: 'add_spot',
      summary: `新增了巡礼地点「${newSpot.nameZh || newSpot.nameJa}」`,
      actorId: user.id,
      actorEmail: user.email || '',
      actorName: profile.nickname || user.email?.split('@')[0] || '协作者'
    }).catch(() => {});
    setSelectedSpotId(newId);
    mapRef.current?.flyTo(newSpot.lat, newSpot.lng, 16.5);
  };

  const handleBatchCreateCustomSpots = async (items: NewSpotFormData[]) => {
    if (!user || !isAdmin) throw new Error('仅开发者或协作者可批量导入巡礼地点');
    const createdList: Spot[] = [];
    for (const form of items) {
      const newId = `custom-${Date.now()}-${Math.random().toString(36).slice(2, 6)}`;
      const created = await createCustomSpot({
        id: newId,
        name_zh: form.nameZh,
        name_ja: form.nameJa,
        source_tag: form.sourceTag,
        place_type: form.placeType,
        region_id: form.regionId,
        lat: form.lat,
        lng: form.lng,
        description: form.description,
        hours: form.hours || null,
        closed_days: form.closedDays,
        image: null,
        status: null,
        created_by: user.id
      });
      createdList.push(mapCustomRowToSpot(created));
    }
    if (createdList.length > 0) {
      setCustomSpots((prev) => [...createdList, ...prev]);
      insertSpotEditLog({
        spotId: createdList[0].id,
        spotName: createdList[0].nameZh || createdList[0].nameJa,
        action: 'add_spot',
        summary: `批量导入了 ${createdList.length} 处巡礼地点（含「${createdList[0].nameZh || createdList[0].nameJa}」等）`,
        actorId: user.id,
        actorEmail: user.email || '',
        actorName: profile.nickname || user.email?.split('@')[0] || '协作者'
      }).catch(() => {});
      setSelectedSpotId(createdList[0].id);
      mapRef.current?.flyTo(createdList[0].lat, createdList[0].lng, 15.5);
    }
  };

  const handleUpdateSpotMeta = async (
    spotId: string,
    patch: {
      nameZh?: string;
      nameJa?: string;
      sourceTag?: SourceTagId;
      regionId?: string;
      placeType?: Spot['placeType'];
      description?: string;
      hours?: string;
      closedDays?: WeekdayCode[];
      status?: Spot['status'];
      lat?: number;
      lng?: number;
    }
  ) => {
    if (!user || !isAdmin) throw new Error('仅开发者或协作者可编辑点位信息');
    const cleanLine = (s?: string) => s?.replace(/\s*[\r\n]+\s*/g, ' ').trim();
    const cleanZh = patch.nameZh !== undefined ? cleanLine(patch.nameZh) : undefined;
    const cleanJa = patch.nameJa !== undefined ? cleanLine(patch.nameJa) : undefined;
    const hasCoord =
      typeof patch.lat === 'number' &&
      typeof patch.lng === 'number' &&
      Number.isFinite(patch.lat) &&
      Number.isFinite(patch.lng);

    if (spotId.startsWith('custom-')) {
      const updated = await updateCustomSpot(spotId, {
        ...(cleanZh !== undefined ? { name_zh: cleanZh } : {}),
        ...(cleanJa !== undefined ? { name_ja: cleanJa } : {}),
        ...(patch.sourceTag !== undefined ? { source_tag: patch.sourceTag } : {}),
        ...(patch.regionId !== undefined ? { region_id: patch.regionId } : {}),
        ...(patch.placeType !== undefined ? { place_type: patch.placeType } : {}),
        ...(patch.description !== undefined ? { description: patch.description } : {}),
        ...(patch.hours !== undefined ? { hours: patch.hours || null } : {}),
        ...(patch.closedDays !== undefined ? { closed_days: patch.closedDays } : {}),
        ...(patch.status !== undefined ? { status: patch.status || 'open' } : {}),
        ...(hasCoord ? { lat: patch.lat, lng: patch.lng } : {})
      });
      const mapped = mapCustomRowToSpot(updated);
      setCustomSpots((prev) => prev.map((s) => (s.id === spotId ? mapped : s)));
      if (hasCoord) {
        // Also clear or update spot_coord_overrides if previously overridden
        await saveGlobalSpotCoord(spotId, patch.lat!, patch.lng!, user.id).catch(() => {});
        setGlobalSpotCoords((prev) => ({
          ...prev,
          [spotId]: { lat: Number(patch.lat!.toFixed(6)), lng: Number(patch.lng!.toFixed(6)) }
        }));
      }
      insertSpotEditLog({
        spotId,
        spotName: mapped.nameZh || mapped.nameJa,
        action: 'update_spot',
        summary: `更新了「${mapped.nameZh || mapped.nameJa}」的点位资料${hasCoord ? '与坐标' : ''}`,
        actorId: user.id,
        actorEmail: user.email || '',
        actorName: profile.nickname || user.email?.split('@')[0] || '协作者'
      }).catch(() => {});
      return;
    }

    // Built-in spot: save to spot_meta_overrides (+ spot_coord_overrides if coordinates changed)
    const nextOverride: SpotMetaOverride = {
      ...(globalSpotMeta[spotId] || {}),
      ...(cleanZh !== undefined ? { name_zh: cleanZh || null } : {}),
      ...(cleanJa !== undefined ? { name_ja: cleanJa || null } : {}),
      ...(patch.sourceTag !== undefined ? { source_tag: patch.sourceTag } : {}),
      ...(patch.regionId !== undefined ? { region_id: patch.regionId } : {}),
      ...(patch.placeType !== undefined ? { place_type: patch.placeType } : {}),
      ...(patch.description !== undefined ? { description: patch.description } : {}),
      ...(patch.hours !== undefined ? { hours: patch.hours } : {}),
      ...(patch.closedDays !== undefined ? { closed_days: patch.closedDays } : {}),
      ...(patch.status !== undefined ? { status: patch.status || 'open' } : {})
    };
    await saveGlobalSpotMeta(spotId, nextOverride, user.id);
    setGlobalSpotMeta((prev) => ({ ...prev, [spotId]: nextOverride }));
    if (hasCoord) {
      await saveGlobalSpotCoord(spotId, patch.lat!, patch.lng!, user.id);
      setGlobalSpotCoords((prev) => ({
        ...prev,
        [spotId]: { lat: Number(patch.lat!.toFixed(6)), lng: Number(patch.lng!.toFixed(6)) }
      }));
    }
    const targetName = cleanZh || cleanJa || spotId;
    insertSpotEditLog({
      spotId,
      spotName: targetName,
      action: 'update_spot_meta',
      summary: `更新了「${targetName}」的点位资料${hasCoord ? '与坐标' : ''}`,
      actorId: user.id,
      actorEmail: user.email || '',
      actorName: profile.nickname || user.email?.split('@')[0] || '协作者'
    }).catch(() => {});
  };

  const handleDeleteCustomSpot = async (spotId: string) => {
    if (!user || !isAdmin || !spotId.startsWith('custom-')) {
      throw new Error('仅开发者或协作者可删除自定义点位');
    }
    const target = customSpots.find((s) => s.id === spotId);
    await deleteCustomSpot(spotId);
    setCustomSpots((prev) => prev.filter((s) => s.id !== spotId));
    setSelectedSpotId(null);
    setCoordPickMode(false);
    setDraftCoord(null);
    insertSpotEditLog({
      spotId,
      spotName: target?.nameZh || target?.nameJa || spotId,
      action: 'delete_spot',
      summary: `删除了自定义点位「${target?.nameZh || target?.nameJa || spotId}」`,
      actorId: user.id,
      actorEmail: user.email || '',
      actorName: profile.nickname || user.email?.split('@')[0] || '协作者'
    }).catch(() => {});
  };

  const handleSetCustomImage = (spotId: string, url: string) => {
    if (isAdmin && user && url) {
      handleAdminAddSpotUrl(spotId, url).catch(() => {});
      return;
    }
    setCustomImages((prev) => {
      const next = { ...prev };
      if (url) next[spotId] = url;
      else delete next[spotId];
      try {
        localStorage.setItem(CUSTOM_IMAGES_KEY, JSON.stringify(next));
      } catch {
        // ignore
      }
      if (user) pushCloudState(user, checkedIds, favoriteIds, next, profile);
      return next;
    });
  };

  const loadData = () => {
    setLoading(true);
    setLoadError(null);
    Promise.all([
      fetch('./data/hasunosora.json').then((r) => {
        if (!r.ok) throw new Error('无法加载巡礼点位数据');
        return r.json();
      }),
      fetch('./data/categories.json').then((r) => r.json()),
      fetch('./data/regions.json').then((r) => r.json())
    ])
      .then(([spotsData, catsData, regData]) => {
        setSpots(spotsData);
        setCategories(catsData);
        setRegionsFile(regData);
        setCurrentRegionId(regData.defaultRegionId || 'kanazawa');
        const spotParam = initialSpotParamRef.current;
        if (spotParam && Array.isArray(spotsData)) {
          const target = spotsData.find((s: Spot) => s.id === spotParam);
          if (target) {
            setSelectedSpotId(target.id);
          } else if (spotParam.startsWith('custom-')) {
            // Keep selectedSpotId pending until customSpots finishes loading from Supabase
            setSelectedSpotId(spotParam);
          } else {
            setSelectedSpotId(null);
          }
        }
      })
      .catch((err) => {
        setLoadError(err instanceof Error ? err.message : '数据加载失败');
      })
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    loadData();
  }, []);

  const toggleChecked = (spotId: string) => {
    const next = new Set(checkedIds);
    const adding = !next.has(spotId);
    if (adding) next.add(spotId);
    else next.delete(spotId);
    setCheckedIds(next);
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify([...next]));
    } catch {
      // ignore
    }
    let nextDates = checkinDates;
    if (adding) {
      const today = formatTodayStampDate();
      nextDates = { ...checkinDates, [spotId]: today };
      setCheckinDates(nextDates);
      try {
        localStorage.setItem(CHECKIN_DATES_KEY, JSON.stringify(nextDates));
      } catch {
        // ignore
      }
    }
    if (user) {
      void pushCloudState(
        user,
        next,
        favoriteIds,
        customImages,
        profile,
        unlockedStamps,
        nextDates,
        checkinNotes
      );
    }
  };

  const handleSaveCheckinNote = useCallback(
    (spotId: string, note: string) => {
      const updated = { ...checkinNotes };
      if (note) updated[spotId] = note;
      else delete updated[spotId];
      setCheckinNotes(updated);
      try {
        localStorage.setItem(CHECKIN_NOTES_KEY, JSON.stringify(updated));
      } catch {
        // ignore
      }
      if (user) {
        void pushCloudState(
          user,
          checkedIds,
          favoriteIds,
          customImages,
          profile,
          unlockedStamps,
          checkinDates,
          updated
        );
      }
    },
    [
      checkinNotes,
      user,
      pushCloudState,
      checkedIds,
      favoriteIds,
      customImages,
      profile,
      unlockedStamps,
      checkinDates
    ]
  );

  const handleLocationAcquired = useCallback(
    (loc: { lat: number; lng: number }) => {
      setUserLocation(loc);
      // 1) Check 5 Kanazawa Landmark Proximity Stamps (200m-250m)
      const nearbyStamp = findNearbyUnlockableStamp(loc.lat, loc.lng, unlockedStamps);
      if (nearbyStamp) {
        const today = formatTodayStampDate();
        const updatedStamps = { ...unlockedStamps, [nearbyStamp.id]: today };
        setUnlockedStamps(updatedStamps);
        try {
          localStorage.setItem(STAMPS_KEY, JSON.stringify(updatedStamps));
        } catch {
          // ignore
        }
        if (user) {
          void pushCloudState(
            user,
            checkedIds,
            favoriteIds,
            customImages,
            profile,
            updatedStamps,
            checkinDates,
            checkinNotes
          );
        }
        vibrateWebStamp(true);
        setActiveStampModal({ stamp: nearbyStamp, date: today, isPreview: false });
      }
      // 2) Check Kanazawa Station 1.5km first-arrival Welcome Ticket Easter Egg
      if (isNearKanazawaStation(loc.lat, loc.lng)) {
        try {
          const seen = localStorage.getItem(KANAZAWA_WELCOME_SEEN_KEY);
          if (!seen) {
            localStorage.setItem(KANAZAWA_WELCOME_SEEN_KEY, '1');
            setWelcomeTicketState({ open: true, isTest: false });
          }
        } catch {
          // ignore
        }
      }
    },
    [
      unlockedStamps,
      user,
      pushCloudState,
      checkedIds,
      favoriteIds,
      customImages,
      profile,
      checkinDates,
      checkinNotes
    ]
  );

  // Silent one-shot GPS check on mobile mount (ONLY when geolocation permission is already granted)
  const silentGeoCheckedRef = useRef(false);
  useEffect(() => {
    if (!isMobile || silentGeoCheckedRef.current || !navigator.geolocation) return;
    silentGeoCheckedRef.current = true;
    const runSilentFix = () => {
      navigator.geolocation.getCurrentPosition(
        (pos) => {
          handleLocationAcquired({
            lat: pos.coords.latitude,
            lng: pos.coords.longitude
          });
        },
        () => {
          // ignore silently
        },
        { enableHighAccuracy: false, timeout: 6000, maximumAge: 60000 }
      );
    };
    if (navigator.permissions?.query) {
      navigator.permissions
        .query({ name: 'geolocation' })
        .then((res) => {
          if (res.state === 'granted') runSilentFix();
        })
        .catch(() => {});
    }
  }, [isMobile, handleLocationAcquired]);

  const requestFreshUserLocation = useCallback(() => {
    if (!navigator.geolocation) return;
    navigator.geolocation.getCurrentPosition(
      (pos) => {
        handleLocationAcquired({
          lat: pos.coords.latitude,
          lng: pos.coords.longitude
        });
      },
      () => {
        // ignore if denied
      },
      { enableHighAccuracy: true, timeout: 8000 }
    );
  }, [handleLocationAcquired]);

  const toggleFavorite = (spotId: string) => {
    const next = new Set(favoriteIds);
    if (next.has(spotId)) next.delete(spotId);
    else next.add(spotId);
    setFavoriteIds(next);
    try {
      localStorage.setItem(FAVORITES_KEY, JSON.stringify([...next]));
    } catch {
      // ignore
    }
    if (user) pushCloudState(user, checkedIds, next, customImages, profile);
  };

  const toggleCategory = (id: SourceTagId) => {
    setActiveCategories((prev) => {
      const next = new Set(prev);
      if (next.has(id)) next.delete(id);
      else next.add(id);
      return next;
    });
  };

  const hydratedSpots = useMemo(
    () =>
      hydrateSpotsCatalog({
        builtInSpots: spots,
        customSpots,
        globalSpotMedia,
        globalSpotCoords,
        globalSpotMeta,
        customImages
      }),
    [spots, customSpots, globalSpotMedia, globalSpotCoords, globalSpotMeta, customImages]
  );

  // Smart global search across all spots (CJK/Shinjitai/Kana/Romaji/aliases/subsequence)
  const searchMatchedSpots = useMemo(() => {
    return searchSpotsGlobally(hydratedSpots, query, regionsFile?.regions ?? []);
  }, [hydratedSpots, query, regionsFile]);

  // Spots filtered by both search and selected categories
  const filteredSpots = useMemo(() => {
    if (activeCategories.size === 0) return searchMatchedSpots;
    return searchMatchedSpots.filter((s) => activeCategories.has(s.sourceTag));
  }, [searchMatchedSpots, activeCategories]);

  // Global results when searching; viewport-filtered spots when browsing the map
  const isSearching = query.trim().length > 0;
  const visibleSpots = useMemo(() => {
    if (isSearching) return filteredSpots;
    if (!bounds) return filteredSpots.filter((s) => s.regionId === 'kanazawa');
    return filteredSpots.filter(
      (s) =>
        s.lat <= bounds.north &&
        s.lat >= bounds.south &&
        s.lng <= bounds.east &&
        s.lng >= bounds.west
    );
  }, [filteredSpots, bounds, isSearching]);

  // Live counts per source category (global when searching, viewport when browsing)
  const viewportCounts = useMemo(() => {
    const counts: Record<string, number> = {};
    const pool = isSearching
      ? searchMatchedSpots
      : bounds
        ? searchMatchedSpots.filter(
            (s) =>
              s.lat <= bounds.north &&
              s.lat >= bounds.south &&
              s.lng <= bounds.east &&
              s.lng >= bounds.west
          )
        : searchMatchedSpots.filter((s) => s.regionId === 'kanazawa');

    for (const s of pool) {
      counts[s.sourceTag] = (counts[s.sourceTag] ?? 0) + 1;
    }
    return counts;
  }, [searchMatchedSpots, bounds, isSearching]);

  const selectedSpot = useMemo(
    () => hydratedSpots.find((s) => s.id === selectedSpotId) ?? null,
    [hydratedSpots, selectedSpotId]
  );

  const nearbySpots = useMemo(() => {
    if (!pickedPoint) return [];
    const pool = filteredSpots.length > 0 ? filteredSpots : hydratedSpots;
    return pool
      .map((spot) => ({
        spot,
        distanceMeters: haversineMeters(pickedPoint.lat, pickedPoint.lng, spot.lat, spot.lng)
      }))
      .sort((a, b) => a.distanceMeters - b.distanceMeters)
      .slice(0, 6);
  }, [pickedPoint, filteredSpots, hydratedSpots]);

  const validCheckedCount = useMemo(
    () => hydratedSpots.filter((s) => checkedIds.has(s.id)).length,
    [hydratedSpots, checkedIds]
  );

  const handlePreviewSpotImage = useCallback((spot: Spot) => {
    if (spot.gallery?.length || spot.image) {
      setLightboxState({ spot, index: 0 });
    }
  }, []);

  const defaultCenter = useMemo(() => {
    const params = new URLSearchParams(window.location.search);
    const spotParam = initialSpotParamRef.current || params.get('spot');
    if (spotParam && hydratedSpots.length > 0) {
      const target = hydratedSpots.find((s) => s.id === spotParam);
      if (target) {
        return { lat: target.lat, lng: target.lng, zoom: 16.4 };
      }
    }
    const c = params.get('c');
    const z = params.get('z');
    if (c) {
      const [lngStr, latStr] = c.split(',');
      const lng = Number(lngStr);
      const lat = Number(latStr);
      const zoom = z ? Number(z) : 13.8;
      if (Number.isFinite(lat) && Number.isFinite(lng) && Number.isFinite(zoom)) {
        return { lat, lng, zoom };
      }
    }
    const def = regionsFile?.regions.find((r) => r.id === (regionsFile.defaultRegionId || 'kanazawa'));
    return def
      ? { lat: def.lat, lng: def.lng, zoom: def.zoom }
      : { lat: 36.5685, lng: 136.6531, zoom: 13.8 };
  }, [regionsFile, hydratedSpots]);

  // If opened via ?spot= and cloud-calibrated coords arrive after mount, fly smoothly to the updated pin
  const syncedInitialCoordRef = useRef(false);
  useEffect(() => {
    const id = initialSpotParamRef.current;
    if (!id || syncedInitialCoordRef.current) return;
    const coord = globalSpotCoords[id];
    if (coord) {
      syncedInitialCoordRef.current = true;
      mapRef.current?.flyTo(coord.lat, coord.lng, 16.4);
    }
  }, [globalSpotCoords]);

  // Keep ?spot= in sync with selectedSpotId (only after initial data load completes)
  useEffect(() => {
    if (loading) return;
    const url = new URL(window.location.href);
    if (selectedSpotId) {
      url.searchParams.set('spot', selectedSpotId);
    } else {
      url.searchParams.delete('spot');
    }
    window.history.replaceState(null, '', url.pathname + url.search);
  }, [selectedSpotId, loading]);

  const handleSelectSpot = (spot: Spot | null) => {
    setSelectedSpotId(spot?.id ?? null);
    setCoordPickMode(false);
    setDraftCoord(null);
    if (spot) {
      setPickedPoint(null);
      mapRef.current?.flyTo(spot.lat, spot.lng, 16.4);
    }
  };

  const handleExportCheckins = () => {
    const payload = {
      exportedAt: new Date().toISOString(),
      checkedIds: [...checkedIds],
      favoriteIds: [...favoriteIds],
      customImages
    };
    const blob = new Blob([JSON.stringify(payload, null, 2)], { type: 'application/json' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = 'hasunosora-checkins.json';
    a.click();
    URL.revokeObjectURL(url);
  };

  if (loading) {
    return (
      <div
        role="status"
        aria-busy="true"
        aria-label="正在加载莲之空金泽圣地巡礼地图"
        className="relative w-full h-full bg-[#f7f5f0] p-3"
      >
        <div className="flex flex-col sm:flex-row gap-2">
          <div className="w-full sm:w-[276px] space-y-2">
            <div className="h-10 rounded-lg bg-white/90 border border-slate-200/70 animate-pulse" />
            <div className="grid grid-cols-3 gap-1">
              {Array.from({ length: 9 }).map((_, i) => (
                <div key={i} className="aspect-[4/3] rounded-lg bg-slate-200/70 animate-pulse" />
              ))}
            </div>
          </div>
          <div className="flex items-center gap-1.5">
            {Array.from({ length: 9 }).map((_, i) => (
              <div key={i} className="w-10 h-10 rounded-full bg-slate-200/80 animate-pulse" />
            ))}
          </div>
        </div>
      </div>
    );
  }

  if (loadError) {
    return (
      <div className="w-full h-full flex flex-col items-center justify-center bg-[#f7f5f0] p-6 text-center">
        <p className="text-sm font-semibold text-slate-800">{loadError}</p>
        <p className="text-xs text-slate-500 mt-1">请检查本地数据文件是否已同步</p>
        <button
          type="button"
          onClick={loadData}
          className="mt-4 px-4 py-2 rounded-lg bg-rose-600 hover:bg-rose-700 text-white text-xs font-semibold cursor-pointer"
        >
          重新加载
        </button>
      </div>
    );
  }

  return (
    <div className="relative w-full h-full overflow-hidden">
      {/* Full-screen MapLibre canvas */}
      <MapCanvas
        ref={mapRef}
        spots={filteredSpots}
        categories={categories}
        selectedSpotId={selectedSpotId}
        hoveredSpotId={hoveredSpotId}
        pickedPoint={pickedPoint}
        coordPickMode={coordPickMode}
        draftCoord={draftCoord}
        checkedIds={checkedIds}
        selectedWeekday={selectedWeekday}
        basemapId={basemapId}
        initialCenter={defaultCenter}
        onSelectSpot={(s) => {
          setSelectedSpotId(s?.id ?? null);
          setCoordPickMode(false);
          setDraftCoord(null);
          if (s) setPickedPoint(null);
        }}
        onMapBlankClick={(pt) => {
          setSelectedSpotId(null);
          setCoordPickMode(false);
          setDraftCoord(null);
          setPickedPoint(pt);
        }}
        onPickCoord={(pt) => {
          setDraftCoord(pt);
        }}
        onHoverSpot={setHoveredSpotId}
        onPreviewSpotImage={handlePreviewSpotImage}
        onBoundsChange={setBounds}
        onBearingChange={setMapBearing}
        onUserLocationChange={handleLocationAcquired}
      />

      {/* Desktop Top Floating HUD (Anitabi 1:1 layout, hidden on mobile) */}
      {!isMobile && (
      <div
        className={`pointer-events-none fixed top-3 left-3 right-3 z-20 flex flex-col sm:flex-row sm:items-start gap-2 transition-opacity duration-150 ${
          switching ? 'opacity-85' : 'opacity-100'
        }`}
      >
        {/* Left column: Search bar + 3-column viewport-synced thumbnail grid */}
        <SpotGridPanel
          query={query}
          onQueryChange={(next) => {
            setQuery(next);
            if (next.trim()) setGridCollapsed(false);
          }}
          visibleSpots={visibleSpots}
          totalFilteredCount={filteredSpots.length}
          categories={categories}
          selectedSpotId={selectedSpotId}
          checkedIds={checkedIds}
          selectedWeekday={selectedWeekday}
          collapsed={gridCollapsed}
          onToggleCollapsed={() => setGridCollapsed((v) => !v)}
          onSelectSpot={handleSelectSpot}
          onHoverSpot={setHoveredSpotId}
        />

        {/* Center-top: Horizontal circular source-category badge bar + Top-right toolbar */}
        <div className="flex-1 min-w-0 flex flex-col-reverse sm:flex-row sm:items-start justify-between gap-2">
          <CategoryBar
            categories={categories}
            activeCategories={activeCategories}
            viewportCounts={viewportCounts}
            onToggleCategory={toggleCategory}
            onResetCategories={() => setActiveCategories(new Set())}
          />

          {/* Top-right: City jump + Closed-day checker + Check-in counter */}
          {regionsFile && (
            <div className="shrink-0 self-end sm:self-auto">
              <TopRightToolbar
                regions={regionsFile.regions}
                currentRegionId={currentRegionId}
                selectedWeekday={selectedWeekday}
                checkedCount={validCheckedCount}
                totalSpots={hydratedSpots.length}
                user={user}
                profile={profile}
                adminRole={adminRole}
                onJumpTo={(lat, lng, zoom, regionId) => {
                  setCurrentRegionId(regionId);
                  mapRef.current?.flyTo(lat, lng, zoom);
                }}
                onSelectWeekday={setSelectedWeekday}
                onExportCheckins={handleExportCheckins}
                onOpenSettings={() => setSettingsOpen(true)}
                onOpenAuth={() => setAuthModalOpen(true)}
                onOpenAdminMedia={() => {
                  setAdminModalTab('media');
                  setAdminMediaOpen(true);
                }}
              />
            </div>
          )}
        </div>
      </div>
      )}

      {/* Desktop Bottom-right Map Controls (Locate + Basemap Switcher + Zoom +/-, hidden on mobile) */}
      {!isMobile && (
      <div
        ref={basemapMenuRef}
        className="fixed right-3 bottom-12 z-20 flex flex-col items-end gap-1.5"
      >
        {basemapMenuOpen && (
          <div
            role="menu"
            className="hud-popover animate-menu-pop mb-1 rounded-xl p-1.5 flex flex-col gap-1 min-w-[144px]"
          >
            {BASEMAPS.map((bm) => (
              <button
                key={bm.id}
                type="button"
                role="menuitemradio"
                aria-checked={basemapId === bm.id}
                onClick={() => {
                  setBasemapId(bm.id);
                  setBasemapMenuOpen(false);
                }}
                className={`text-left px-2.5 py-1.5 rounded-lg text-xs cursor-pointer transition-colors ${
                  basemapId === bm.id
                    ? 'bg-rose-600 text-white font-semibold'
                    : 'text-slate-700 hover:bg-slate-100'
                }`}
              >
                {t.basemaps[bm.id]}
              </button>
            ))}
          </div>
        )}

        <button
          type="button"
          onClick={() => mapRef.current?.locateUser()}
          title={t.locateMe}
          aria-label={t.locateMe}
          className="hud-surface w-9 h-9 rounded-xl hover:bg-white active:scale-95 transition-[background-color,transform] flex items-center justify-center text-slate-700 cursor-pointer"
        >
          <LocateFixed className="w-4 h-4" />
        </button>

        <button
          type="button"
          onClick={() => setBasemapMenuOpen((v) => !v)}
          aria-haspopup="menu"
          aria-expanded={basemapMenuOpen}
          title={t.switchBasemap}
          aria-label={t.switchBasemap}
          className={`w-9 h-9 rounded-xl active:scale-95 transition-[background-color,transform] flex items-center justify-center cursor-pointer ${
            basemapMenuOpen
              ? 'bg-rose-600 text-white shadow-md'
              : 'hud-surface hover:bg-white text-slate-700'
          }`}
        >
          <Layers className="w-4 h-4" />
        </button>

        <div className="hud-surface flex flex-col rounded-xl overflow-hidden">
          <button
            type="button"
            onClick={() => mapRef.current?.zoomIn()}
            title={t.zoomIn}
            aria-label={t.zoomIn}
            className="w-9 h-9 hover:bg-slate-100/90 active:bg-slate-200/70 flex items-center justify-center text-slate-700 border-b border-slate-200/70 cursor-pointer transition-colors"
          >
            <Plus className="w-4 h-4" />
          </button>
          <button
            type="button"
            onClick={() => mapRef.current?.zoomOut()}
            title={t.zoomOut}
            aria-label={t.zoomOut}
            className="w-9 h-9 hover:bg-slate-100/90 active:bg-slate-200/70 flex items-center justify-center text-slate-700 border-b border-slate-200/70 cursor-pointer transition-colors"
          >
            <Minus className="w-4 h-4" />
          </button>
          <button
            type="button"
            onClick={() => mapRef.current?.resetNorth()}
            title={t.resetNorth}
            aria-label={t.resetNorth}
            className="w-9 h-9 hover:bg-slate-100/90 active:bg-slate-200/70 flex items-center justify-center text-slate-700 cursor-pointer transition-colors"
          >
            <Compass className="w-4 h-4" />
          </button>
        </div>
      </div>
      )}

      {/* Mobile Shell (< 640px): Kotlin-style Map Chrome, Favorites Tab, Profile Tab & Sliding Bottom Nav */}
      {isMobile && mobileTab === 'map' && regionsFile && (
        <MobileMapChrome
          query={query}
          onQueryChange={setQuery}
          regions={regionsFile.regions}
          currentRegionId={currentRegionId}
          onJumpToRegion={(lat, lng, zoom, regionId) => {
            setCurrentRegionId(regionId);
            mapRef.current?.flyTo(lat, lng, zoom);
          }}
          categories={categories}
          activeCategories={activeCategories}
          viewportCounts={viewportCounts}
          onToggleCategory={toggleCategory}
          onResetCategories={() => setActiveCategories(new Set())}
          allSpots={hydratedSpots}
          visibleSpots={visibleSpots}
          totalFilteredCount={filteredSpots.length}
          selectedSpotId={selectedSpotId}
          checkedIds={checkedIds}
          favoriteIds={favoriteIds}
          selectedWeekday={selectedWeekday}
          userLocation={userLocation}
          basemapId={basemapId}
          onSelectBasemap={setBasemapId}
          mapBearing={mapBearing}
          onResetNorth={() => mapRef.current?.resetNorth()}
          onLocateUser={() => mapRef.current?.locateUser()}
          onOpenClosedDays={() => setMobileClosedDaysOpen(true)}
          isAdmin={isAdmin}
          onOpenAdminMedia={() => {
            setAdminModalTab('media');
            setAdminMediaOpen(true);
          }}
          onOpenAddSpot={() => setAddSpotModalOpen(true)}
          onSelectSpot={handleSelectSpot}
          hasOverlayCard={Boolean(selectedSpot || (pickedPoint && nearbySpots.length > 0))}
        />
      )}

      {isMobile && mobileTab === 'transit' && (
        <MobileTransitView
          userLocation={userLocation}
          onOpenCoverageMap={() => setCoverageMapOpen(true)}
        />
      )}

      {isMobile && mobileTab === 'favorites' && (
        <MobileFavoritesView
          nickname={profile.nickname}
          spots={hydratedSpots}
          categories={categories}
          favoriteIds={favoriteIds}
          checkedIds={checkedIds}
          userLocation={userLocation}
          onRequestLocation={requestFreshUserLocation}
          onToggleFavorite={toggleFavorite}
          onJumpToSpot={(spot) => {
            setMobileTab('map');
            handleSelectSpot(spot);
          }}
          onGoExplore={() => setMobileTab('map')}
        />
      )}

      {isMobile && mobileTab === 'profile' && (
        <MobileProfileView
          spots={hydratedSpots}
          categories={categories}
          checkedIds={checkedIds}
          favoriteIds={favoriteIds}
          unlockedStamps={unlockedStamps}
          user={user}
          profile={profile}
          adminRole={adminRole}
          syncStatus={syncStatus}
          onOpenSettings={() => setSettingsOpen(true)}
          onOpenAuth={() => setAuthModalOpen(true)}
          onOpenClosedDays={() => setMobileClosedDaysOpen(true)}
          onOpenAdminMedia={() => {
            setAdminModalTab('media');
            setAdminMediaOpen(true);
          }}
          onOpenTeamManager={() => {
            setAdminModalTab('team');
            setAdminMediaOpen(true);
          }}
          onOpenWelcomeTicketTest={() =>
            setWelcomeTicketState({ open: true, isTest: true })
          }
          onClickLandmarkStamp={(stamp, date, isPreview) =>
            setActiveStampModal({
              stamp,
              date: date || formatTodayStampDate(),
              isPreview
            })
          }
          onGoToMap={() => setMobileTab('map')}
          onFilterCategoryOnMap={(catId) => {
            setActiveCategories(new Set([catId]));
            setMobileTab('map');
          }}
        />
      )}

      {isMobile && !selectedSpot && !lightboxState && !coverageMapOpen && (
        <MobileBottomNav
          activeTab={mobileTab}
          favoriteCount={favoriteIds.size}
          onSelectTab={(tab) => {
            setMobileTab(tab);
            if (tab !== 'map') {
              setPickedPoint(null);
            }
          }}
        />
      )}

      {isMobile && coverageMapOpen && (
        <CoverageMapLightbox onClose={() => setCoverageMapOpen(false)} />
      )}

      {welcomeTicketState.open && (() => {
        const refLat = userLocation?.lat ?? 36.578081;
        const refLng = userLocation?.lng ?? 136.648176;
        const kanazawaSpots = hydratedSpots.filter((s) => s.regionId === 'kanazawa');
        const sortedByDist = [...kanazawaSpots]
          .filter((s) => s.status !== 'closed_permanently')
          .map((s) => ({
            spot: s,
            dist: haversineMeters(refLat, refLng, s.lat, s.lng)
          }))
          .sort((a, b) => a.dist - b.dist);
        const nearest = sortedByDist[0] ?? null;
        const todayCode = getTodayWeekdayCode();
        const todayClosedKanazawaCount = kanazawaSpots.filter(
          (s) => s.status !== 'closed_permanently' && s.closedDays?.includes(todayCode)
        ).length;
        const kanazawaCheckedCount = kanazawaSpots.filter((s) => checkedIds.has(s.id)).length;
        return (
          <MobileKanazawaTicketModal
            nearestSpot={nearest?.spot ?? null}
            nearestDistanceLabel={nearest ? formatDistanceShort(nearest.dist) : null}
            todayClosedKanazawaCount={todayClosedKanazawaCount}
            kanazawaCheckedCount={kanazawaCheckedCount}
            kanazawaTotalCount={kanazawaSpots.length}
            isTestPreview={welcomeTicketState.isTest}
            onGoNearestSpot={(spot) => {
              setWelcomeTicketState({ open: false, isTest: false });
              setMobileTab('map');
              handleSelectSpot(spot);
            }}
            onDismiss={() => setWelcomeTicketState({ open: false, isTest: false })}
          />
        );
      })()}

      {activeStampModal && (
        <LandmarkStampUnlockDialog
          stamp={activeStampModal.stamp}
          unlockedDate={activeStampModal.date}
          isPreview={activeStampModal.isPreview}
          onDismiss={() => setActiveStampModal(null)}
        />
      )}

      {isMobile && mobileClosedDaysOpen && (
        <MobileClosedDaysSheet
          spots={hydratedSpots}
          categories={categories}
          selectedWeekday={selectedWeekday}
          onApplyMapWeekday={setSelectedWeekday}
          onJumpToSpot={(spot) => {
            setMobileTab('map');
            handleSelectSpot(spot);
          }}
          onClose={() => setMobileClosedDaysOpen(false)}
        />
      )}

      {/* Arbitrary Clicked Point -> Nearest Pilgrimage Spots & Distance Card */}
      {pickedPoint && !selectedSpot && nearbySpots.length > 0 && (
        <NearbyPointCard
          point={pickedPoint}
          nearbySpots={nearbySpots}
          categories={categories}
          onJumpToSpot={(spot) => handleSelectSpot(spot)}
          onClose={() => setPickedPoint(null)}
        />
      )}

      {/* Floating banner when Coordinate Calibration Pick Mode is active */}
      {coordPickMode && selectedSpot && (
        <div className="fixed top-16 left-1/2 -translate-x-1/2 z-40 px-3.5 py-2 rounded-full bg-emerald-600 text-white shadow-xl text-xs font-semibold flex items-center gap-2.5 animate-pill-reveal">
          <span>
            📍 正在为「{selectedSpot.nameZh || selectedSpot.nameJa}」选点：点击地图任意位置落点（可切卫星图更清晰）
          </span>
          <button
            type="button"
            onClick={() => setCoordPickMode(false)}
            className="px-2 py-0.5 rounded-full bg-white/20 hover:bg-white/30 text-[11px] cursor-pointer"
          >
            退出选点
          </button>
        </div>
      )}

      {/* Spot Detail Floating Card */}
      {selectedSpot && (
        <SpotDetailCard
          spot={selectedSpot}
          allSpots={hydratedSpots}
          categories={categories}
          regions={regionsFile?.regions ?? []}
          category={categories.find((c) => c.id === selectedSpot.sourceTag)}
          isChecked={checkedIds.has(selectedSpot.id)}
          isFavorite={favoriteIds.has(selectedSpot.id)}
          checkinDate={checkinDates[selectedSpot.id]}
          checkinNote={checkinNotes[selectedSpot.id]}
          onSaveCheckinNote={handleSaveCheckinNote}
          isAdmin={isAdmin}
          hasCoordOverride={Boolean(globalSpotCoords[selectedSpot.id])}
          coordPickMode={coordPickMode}
          draftCoord={draftCoord}
          selectedWeekday={selectedWeekday}
          onToggleChecked={toggleChecked}
          onToggleFavorite={toggleFavorite}
          onSetCustomImage={handleSetCustomImage}
          onAdminUploadImages={handleAdminUploadSpotFiles}
          onAdminAddImageUrl={handleAdminAddSpotUrl}
          onAdminSaveFocus={handleAdminSaveSpotFocus}
          onAdminSetCover={handleAdminSetCover}
          onAdminRemoveImage={handleAdminRemoveImage}
          onUpdateSpotMeta={handleUpdateSpotMeta}
          onDeleteCustomSpot={handleDeleteCustomSpot}
          onToggleCoordPickMode={setCoordPickMode}
          onDraftCoordChange={(pt) => {
            setDraftCoord(pt);
            if (pt) mapRef.current?.flyTo(pt.lat, pt.lng, 17);
          }}
          onAdminSaveCoord={handleAdminSaveSpotCoord}
          onAdminResetCoord={handleAdminResetSpotCoord}
          onPreviewImage={(spot, index) => {
            if (spot.gallery?.length || spot.image) {
              setLightboxState({ spot, index });
            }
          }}
          onOpenCompare={(spot) => setCompareSpot(spot)}
          onSelectSpot={handleSelectSpot}
          onClose={() => {
            setSelectedSpotId(null);
            setCoordPickMode(false);
            setDraftCoord(null);
          }}
        />
      )}
      {/* Admin Global Spot Media & Collaborator Manager */}
      {adminMediaOpen && isAdmin && (
        <AdminMediaModal
          spots={hydratedSpots}
          categories={categories}
          globalOverrides={globalSpotMedia}
          isOwner={isOwner}
          initialTab={adminModalTab}
          onUploadFiles={handleAdminUploadSpotFiles}
          onSaveUrl={handleAdminAddSpotUrl}
          onOpenAddSpot={() => {
            setAdminMediaOpen(false);
            setAddSpotModalOpen(true);
          }}
          onJumpToSpot={(spot) => handleSelectSpot(spot)}
          onClose={() => setAdminMediaOpen(false)}
        />
      )}

      {/* Admin / Collaborator Manual Add Spot Modal */}
      {addSpotModalOpen && isAdmin && regionsFile && (
        <AddSpotModal
          categories={categories}
          regions={regionsFile.regions}
          onSubmit={handleCreateCustomSpot}
          onBatchSubmit={handleBatchCreateCustomSpots}
          onClose={() => setAddSpotModalOpen(false)}
        />
      )}

      {/* Full-Screen Uncropped Image Lightbox */}
      {lightboxState && (
        <ImageLightbox
          images={
            lightboxState.spot.gallery && lightboxState.spot.gallery.length > 0
              ? lightboxState.spot.gallery
              : lightboxState.spot.image
                ? [
                    {
                      url: lightboxState.spot.image,
                      focus: lightboxState.spot.imageFocus || '50% 50%'
                    }
                  ]
                : []
          }
          initialIndex={lightboxState.index}
          title={lightboxState.spot.nameZh || lightboxState.spot.nameJa}
          subtitle={lightboxState.spot.description}
          isFavorite={favoriteIds.has(lightboxState.spot.id)}
          onToggleFavorite={() => toggleFavorite(lightboxState.spot.id)}
          onClose={() => setLightboxState(null)}
        />
      )}

      {/* Settings & Language Modal */}
      {settingsOpen && (
        <SettingsModal
          basemapId={basemapId}
          user={user}
          isAdmin={isAdmin}
          syncStatus={syncStatus}
          onSyncNow={() => {
            if (user) void syncWithCloud(user, true);
          }}
          onOpenAuth={() => setAuthModalOpen(true)}
          onSignOut={() => {
            void supabase.auth.signOut();
          }}
          onSelectBasemap={setBasemapId}
          onExportCheckins={handleExportCheckins}
          onJumpToSpotId={(spotId) => {
            const target = hydratedSpots.find((s) => s.id === spotId);
            if (target) {
              setSettingsOpen(false);
              handleSelectSpot(target);
            }
          }}
          onClose={() => setSettingsOpen(false)}
        />
      )}

      {/* Pilgrimage Real-World Comparison Collage Modal */}
      {compareSpot && (
        <PilgrimageCompareModal
          spot={compareSpot}
          referenceUrls={
            compareSpot.gallery && compareSpot.gallery.length > 0
              ? compareSpot.gallery.map((g) => g.url)
              : compareSpot.image
                ? [compareSpot.image]
                : []
          }
          onClose={() => setCompareSpot(null)}
        />
      )}

      {/* Auth & Cloud Sync Modal */}
      {authModalOpen && (
        <AuthModal
          user={user}
          profile={profile}
          adminRole={adminRole}
          syncStatus={syncStatus}
          checkedCount={checkedIds.size}
          favoriteCount={favoriteIds.size}
          onSaveProfile={handleSaveProfile}
          onSyncNow={() => {
            if (user) void syncWithCloud(user, true);
          }}
          onOpenTeamManager={() => {
            setAdminModalTab('team');
            setAdminMediaOpen(true);
          }}
          onClose={() => setAuthModalOpen(false)}
        />
      )}

      {/* Floating Cloud Sync Feedback Toast (Desktop & Mobile Web) */}
      {syncToast && (
        <div
          role="status"
          aria-live="polite"
          className="pointer-events-none fixed inset-x-0 z-[90] flex justify-center px-4"
          style={{ top: 'calc(18px + env(safe-area-inset-top, 0px))' }}
        >
          <div className="animate-panel-enter inline-flex items-center gap-2 px-4 py-2.5 rounded-full bg-slate-900/95 text-white text-xs font-semibold shadow-[0_12px_32px_rgba(15,23,42,0.28)] border border-white/10">
            {syncToast.kind === 'success' ? (
              <CheckCircle2 className="w-4 h-4 text-emerald-400 shrink-0" />
            ) : (
              <AlertCircle className="w-4 h-4 text-rose-400 shrink-0" />
            )}
            <span>{syncToast.text}</span>
          </div>
        </div>
      )}
    </div>
  );
}
