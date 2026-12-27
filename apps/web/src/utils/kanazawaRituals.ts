import type { Locale } from '../i18n/translations';
import { haversineMeters } from './geo';

export interface KanazawaLandmarkStamp {
  id: string;
  nameZh: string;
  kanji: string;
  emoji: string;
  title: string;
  quoteZh: string;
  quoteJa: string;
  quoteEn: string;
  quoteKo: string;
  lat: number;
  lng: number;
  radiusMeters: number;
  accentColor: string;
  softBgColor: string;
}

export const KANAZAWA_STATION_COORD = {
  lat: 36.578081,
  lng: 136.648176,
  triggerRadiusMeters: 1500
} as const;

export const KANAZAWA_LANDMARK_STAMPS: KanazawaLandmarkStamp[] = [
  {
    id: 'utatsuyama',
    nameZh: '卯辰山见晴台',
    kanji: '卯辰山',
    emoji: '🌅',
    title: '展望 · 卯辰山',
    quoteZh: '「从这里俯瞰的金泽全景，正是莲之空大家眺望过的风景。」',
    quoteJa: '「ここから見下ろす金沢の景色は、蓮ノ空のみんなが見ていた風景そのもの。」',
    quoteEn: '"The panoramic view of Kanazawa from here is the exact skyline Hasunosora gazed upon."',
    quoteKo: '「이곳에서 내려다보는 가나자와의 풍경은 하스노소라 멤버들이 바라보던 바로 그 하늘입니다.」',
    lat: 36.5718,
    lng: 136.6801,
    radiusMeters: 250,
    accentColor: '#EA580C',
    softBgColor: '#FFF7ED'
  },
  {
    id: 'tsuzumi',
    nameZh: '金泽站·鼓门',
    kanji: '鼓門',
    emoji: '⛩️',
    title: '始点 · 鼓門',
    quoteZh: '「穿过红漆鼓门，花咲く街的故事就在眼前展开。」',
    quoteJa: '「朱色の鼓門をくぐれば、花咲く街の物語が目の前に広がります。」',
    quoteEn: '"Step through Tsuzumi-mon Gate, and the story of the blooming city unfolds before you."',
    quoteKo: '「붉은 쓰즈미몬을 지나면 꽃 피는 거리의 이야기가 눈앞에 펼쳐집니다.」',
    lat: 36.578081,
    lng: 136.648176,
    radiusMeters: 220,
    accentColor: '#E11D48',
    softBgColor: '#FFF1F2'
  },
  {
    id: 'kenrokuen',
    nameZh: '兼六园',
    kanji: '兼六園',
    emoji: '🌿',
    title: '庭園 · 兼六園',
    quoteZh: '「四季流转的回游庭园，每一步都是画中景。」',
    quoteJa: '「四季折々に移ろう回遊式庭園、一歩ごとに絵のような景色。」',
    quoteEn: '"Through every turning season, each step in Kenroku-en feels like a living painting."',
    quoteKo: '「사계절이 흐르는 회유식 정원, 발걸음마다 한 폭의 그림 같은 풍경입니다.」',
    lat: 36.5621,
    lng: 136.6626,
    radiusMeters: 250,
    accentColor: '#059669',
    softBgColor: '#ECFDF5'
  },
  {
    id: 'higashi',
    nameZh: '东茶屋街',
    kanji: '茶屋街',
    emoji: '🏮',
    title: '茶屋 · ひがし',
    quoteZh: '「红壳格子与金箔微光，仿佛能听见悠扬的乐声。」',
    quoteJa: '「紅殻格子と金箔のきらめき、どこかから優しい音色が聞こえてきそう。」',
    quoteEn: '"Vermilion latticework and shimmering gold leaf — you can almost hear the melody in the air."',
    quoteKo: '「붉은 격자창과 금박의 반짝임 사이로 부드러운 선율이 들려오는 듯합니다.」',
    lat: 36.5724,
    lng: 136.6669,
    radiusMeters: 200,
    accentColor: '#B45309',
    softBgColor: '#FEF3C7'
  },
  {
    id: 'omicho',
    nameZh: '近江町市场',
    kanji: '近江町',
    emoji: '🍣',
    title: '市場 · 近江町',
    quoteZh: '「金泽的厨房热闹开市，记得尝一口海鲜与甜点！」',
    quoteJa: '「金沢の台所が賑わう時間、新鮮な海鮮と甘味もお忘れなく！」',
    quoteEn: '"Kanazawa\'s lively kitchen is open — don\'t miss the fresh seafood and sweets!"',
    quoteKo: '「활기찬 가나자와의 부엌, 신선한 해산물과 달콤한 디저트도 꼭 맛보세요!」',
    lat: 36.5718,
    lng: 136.6565,
    radiusMeters: 200,
    accentColor: '#0284C7',
    softBgColor: '#F0F9FF'
  }
];

export function getStampQuote(stamp: KanazawaLandmarkStamp, locale: Locale): string {
  switch (locale) {
    case 'ja':
      return stamp.quoteJa;
    case 'en':
      return stamp.quoteEn;
    case 'ko':
      return stamp.quoteKo;
    default:
      return stamp.quoteZh;
  }
}

export function formatTodayStampDate(): string {
  const now = new Date();
  const y = now.getFullYear();
  const m = String(now.getMonth() + 1).padStart(2, '0');
  const d = String(now.getDate()).padStart(2, '0');
  return `${y}.${m}.${d}`;
}

export function findNearbyUnlockableStamp(
  lat: number,
  lng: number,
  unlockedStamps: Record<string, string>
): KanazawaLandmarkStamp | null {
  for (const stamp of KANAZAWA_LANDMARK_STAMPS) {
    if (unlockedStamps[stamp.id]) continue;
    const dist = haversineMeters(lat, lng, stamp.lat, stamp.lng);
    if (dist <= stamp.radiusMeters) {
      return stamp;
    }
  }
  return null;
}

export function isNearKanazawaStation(lat: number, lng: number): boolean {
  return (
    haversineMeters(lat, lng, KANAZAWA_STATION_COORD.lat, KANAZAWA_STATION_COORD.lng) <=
    KANAZAWA_STATION_COORD.triggerRadiusMeters
  );
}

/** Web Vibration API progressive tick (safe no-op on iOS Safari / desktop) */
export function vibrateWebProgressiveTick(progress: number): void {
  if (typeof navigator === 'undefined' || typeof navigator.vibrate !== 'function') return;
  const p = Math.max(0, Math.min(1, progress));
  const durationMs = Math.round(10 + p * 14);
  try {
    navigator.vibrate(durationMs);
  } catch {
    // ignore
  }
}

export function vibrateWebTearSnap(): void {
  if (typeof navigator === 'undefined' || typeof navigator.vibrate !== 'function') return;
  try {
    navigator.vibrate([30, 26, 54]);
  } catch {
    // ignore
  }
}

export function vibrateWebStamp(doublePulse = false): void {
  if (typeof navigator === 'undefined' || typeof navigator.vibrate !== 'function') return;
  try {
    navigator.vibrate(doublePulse ? [28, 26, 50] : 28);
  } catch {
    // ignore
  }
}
