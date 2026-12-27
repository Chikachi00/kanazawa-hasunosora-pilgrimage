import { describe, expect, it } from 'vitest';
import { mergeCloudUserState } from './cloudSyncMerge';

describe('mergeCloudUserState', () => {
  const baseLocal = {
    checkedIds: new Set(['kz-omicho', 'kz-station']),
    favoriteIds: new Set(['kz-kenrokuen']),
    customImages: { 'kz-omicho': 'https://local.img/a.jpg' },
    unlockedStamps: { tsuzumi: '2026.12.27' },
    checkinDates: { 'kz-omicho': '2026.12.27' },
    checkinNotes: { 'kz-omicho': '海鲜盖饭超好吃' }
  };

  it('merges same-account local and remote state without losing local edits or remote history', () => {
    const merged = mergeCloudUserState({
      remote: {
        nickname: '花帆推',
        handle: 'kaho_fan',
        avatar_url: 'https://cloud.img/avatar.png',
        checked_ids: ['kz-higashi', 'kz-omicho'],
        favorite_ids: ['kz-utatsuyama'],
        custom_images: { 'kz-higashi': 'https://cloud.img/h.jpg' },
        landmark_stamps: { kenrokuen: '2026.12.26', tsuzumi: '2026.12.25' },
        checkin_dates: { 'kz-higashi': '2026.12.26' },
        checkin_notes: { 'kz-higashi': '傍晚灯笼很美', 'kz-omicho': '旧备注' }
      },
      local: baseLocal,
      isSwitchedAccount: false,
      googleName: 'Google User',
      defaultHandle: 'guser',
      googleAvatar: 'https://google.img/a.png'
    });

    expect(merged.profile).toEqual({
      nickname: '花帆推',
      handle: 'kaho_fan',
      avatarUrl: 'https://cloud.img/avatar.png'
    });
    expect([...merged.checkedIds].sort()).toEqual(['kz-higashi', 'kz-omicho', 'kz-station']);
    expect([...merged.favoriteIds].sort()).toEqual(['kz-kenrokuen', 'kz-utatsuyama']);
    expect(merged.unlockedStamps).toEqual({
      kenrokuen: '2026.12.26',
      tsuzumi: '2026.12.27'
    });
    expect(merged.checkinDates).toEqual({
      'kz-higashi': '2026.12.26',
      'kz-omicho': '2026.12.27'
    });
    expect(merged.checkinNotes).toEqual({
      'kz-higashi': '傍晚灯笼很美',
      'kz-omicho': '海鲜盖饭超好吃'
    });
  });

  it('strictly isolates state when switching accounts so previous local data never leaks', () => {
    const merged = mergeCloudUserState({
      remote: {
        nickname: '莲之空旅人',
        handle: '',
        avatar_url: '',
        checked_ids: ['kz-kenrokuen'],
        favorite_ids: [],
        landmark_stamps: { kenrokuen: '2026.12.20' },
        checkin_dates: { 'kz-kenrokuen': '2026.12.20' },
        checkin_notes: {}
      },
      local: baseLocal,
      isSwitchedAccount: true,
      googleName: 'New Account',
      defaultHandle: 'newuser',
      googleAvatar: 'https://google.img/new.png'
    });

    expect(merged.profile).toEqual({
      nickname: 'New Account',
      handle: 'newuser',
      avatarUrl: 'https://google.img/new.png'
    });
    expect([...merged.checkedIds]).toEqual(['kz-kenrokuen']);
    expect([...merged.favoriteIds]).toEqual([]);
    expect(merged.customImages).toEqual({});
    expect(merged.unlockedStamps).toEqual({ kenrokuen: '2026.12.20' });
    expect(merged.checkinDates).toEqual({ 'kz-kenrokuen': '2026.12.20' });
    expect(merged.checkinNotes).toEqual({});
  });

  it('gracefully handles missing or malformed legacy remote fields', () => {
    const merged = mergeCloudUserState({
      remote: {
        checked_ids: null,
        favorite_ids: 'invalid',
        landmark_stamps: null,
        checkin_dates: undefined,
        checkin_notes: ['bad']
      },
      local: baseLocal,
      isSwitchedAccount: false,
      googleName: 'Fallback Name',
      defaultHandle: 'fallback',
      googleAvatar: ''
    });

    expect(merged.profile.nickname).toBe('Fallback Name');
    expect([...merged.checkedIds].sort()).toEqual(['kz-omicho', 'kz-station']);
    expect(merged.unlockedStamps).toEqual({ tsuzumi: '2026.12.27' });
    expect(merged.checkinNotes).toEqual({ 'kz-omicho': '海鲜盖饭超好吃' });
  });
});
