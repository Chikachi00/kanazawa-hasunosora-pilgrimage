import { describe, expect, it } from 'vitest';
import {
  KANAZAWA_LANDMARK_STAMPS,
  KANAZAWA_STATION_COORD,
  findNearbyUnlockableStamp,
  formatTodayStampDate,
  getStampQuote,
  isNearKanazawaStation
} from './kanazawaRituals';

describe('kanazawaRituals', () => {
  it('detects Kanazawa Station within 1.5km and rejects far coordinates', () => {
    expect(isNearKanazawaStation(KANAZAWA_STATION_COORD.lat, KANAZAWA_STATION_COORD.lng)).toBe(true);
    // ~1.0km away from Kanazawa Station
    expect(isNearKanazawaStation(36.5718, 136.6565)).toBe(true);
    // Tokyo Station (~300km away)
    expect(isNearKanazawaStation(35.6812, 139.7671)).toBe(false);
    // ~2.5km east of Kanazawa Station
    expect(isNearKanazawaStation(36.578081, 136.678)).toBe(false);
  });

  it('unlocks matching landmark within radius and skips already unlocked stamps', () => {
    const utatsuyama = KANAZAWA_LANDMARK_STAMPS.find((s) => s.id === 'utatsuyama')!;
    const hit = findNearbyUnlockableStamp(utatsuyama.lat, utatsuyama.lng, {});
    expect(hit?.id).toBe('utatsuyama');

    const skipped = findNearbyUnlockableStamp(utatsuyama.lat, utatsuyama.lng, {
      utatsuyama: '2026.12.27'
    });
    expect(skipped).toBeNull();

    // Far away returns null
    expect(findNearbyUnlockableStamp(35.6812, 139.7671, {})).toBeNull();
  });

  it('returns localized stamp quotes for all 4 locales and formats YYYY.MM.DD dates', () => {
    const tsuzumi = KANAZAWA_LANDMARK_STAMPS.find((s) => s.id === 'tsuzumi')!;
    expect(getStampQuote(tsuzumi, 'zh')).toContain('鼓门');
    expect(getStampQuote(tsuzumi, 'ja')).toContain('鼓門');
    expect(getStampQuote(tsuzumi, 'en')).toContain('Tsuzumi-mon');
    expect(getStampQuote(tsuzumi, 'ko')).toContain('쓰즈미몬');
    expect(formatTodayStampDate()).toMatch(/^\d{4}\.\d{2}\.\d{2}$/);
  });
});
