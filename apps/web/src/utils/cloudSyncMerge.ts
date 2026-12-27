export interface MergedUserProfile {
  nickname: string;
  handle: string;
  avatarUrl: string;
}

export interface CloudUserStateRow {
  nickname?: string | null;
  handle?: string | null;
  avatar_url?: string | null;
  checked_ids?: unknown;
  favorite_ids?: unknown;
  custom_images?: unknown;
  landmark_stamps?: unknown;
  checkin_dates?: unknown;
  checkin_notes?: unknown;
}

export interface LocalUserState {
  checkedIds: Set<string>;
  favoriteIds: Set<string>;
  customImages: Record<string, string>;
  unlockedStamps: Record<string, string>;
  checkinDates: Record<string, string>;
  checkinNotes: Record<string, string>;
}

export interface MergeCloudUserStateInput {
  remote: CloudUserStateRow | null | undefined;
  local: LocalUserState;
  isSwitchedAccount: boolean;
  googleName: string;
  defaultHandle: string;
  googleAvatar: string;
}

export interface MergedCloudUserState {
  profile: MergedUserProfile;
  checkedIds: Set<string>;
  favoriteIds: Set<string>;
  customImages: Record<string, string>;
  unlockedStamps: Record<string, string>;
  checkinDates: Record<string, string>;
  checkinNotes: Record<string, string>;
}

function asStringRecord(value: unknown): Record<string, string> {
  if (!value || typeof value !== 'object' || Array.isArray(value)) return {};
  const out: Record<string, string> = {};
  for (const [k, v] of Object.entries(value as Record<string, unknown>)) {
    if (typeof v === 'string') out[k] = v;
  }
  return out;
}

function asStringArray(value: unknown): string[] {
  if (!Array.isArray(value)) return [];
  return value.filter((item): item is string => typeof item === 'string');
}

/**
 * Merge cloud `pilgrimage_user_state` row with local state.
 * - Same account: union sets & merge maps (local entries win for same keys so unsynced local edits are preserved).
 * - Switched account: strictly isolate to remote row so previous user's localStorage never leaks.
 */
export function mergeCloudUserState({
  remote,
  local,
  isSwitchedAccount,
  googleName,
  defaultHandle,
  googleAvatar
}: MergeCloudUserStateInput): MergedCloudUserState {
  const profile: MergedUserProfile = {
    nickname:
      remote?.nickname && remote.nickname !== '莲之空旅人'
        ? remote.nickname
        : googleName,
    handle: remote?.handle || defaultHandle,
    avatarUrl: remote?.avatar_url || googleAvatar
  };

  const remoteChecked = asStringArray(remote?.checked_ids);
  const remoteFavorites = asStringArray(remote?.favorite_ids);
  const remoteImages = asStringRecord(remote?.custom_images);
  const remoteStamps = asStringRecord(remote?.landmark_stamps);
  const remoteDates = asStringRecord(remote?.checkin_dates);
  const remoteNotes = asStringRecord(remote?.checkin_notes);

  const checkedIds = isSwitchedAccount
    ? new Set<string>(remoteChecked)
    : new Set<string>([...local.checkedIds, ...remoteChecked]);
  const favoriteIds = isSwitchedAccount
    ? new Set<string>(remoteFavorites)
    : new Set<string>([...local.favoriteIds, ...remoteFavorites]);
  const customImages: Record<string, string> = isSwitchedAccount
    ? { ...remoteImages }
    : { ...remoteImages, ...local.customImages };
  const unlockedStamps: Record<string, string> = isSwitchedAccount
    ? { ...remoteStamps }
    : { ...remoteStamps, ...local.unlockedStamps };
  const checkinDates: Record<string, string> = isSwitchedAccount
    ? { ...remoteDates }
    : { ...remoteDates, ...local.checkinDates };
  const checkinNotes: Record<string, string> = isSwitchedAccount
    ? { ...remoteNotes }
    : { ...remoteNotes, ...local.checkinNotes };

  return {
    profile,
    checkedIds,
    favoriteIds,
    customImages,
    unlockedStamps,
    checkinDates,
    checkinNotes
  };
}
