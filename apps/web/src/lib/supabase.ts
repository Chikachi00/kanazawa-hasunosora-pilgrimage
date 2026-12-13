import { createClient } from '@supabase/supabase-js';

export const SUPABASE_URL =
  import.meta.env.VITE_SUPABASE_URL || 'https://mfgwzqitwjhbdvpxvrfp.supabase.co';

export const SUPABASE_PUBLISHABLE_KEY =
  import.meta.env.VITE_SUPABASE_ANON_KEY || 'sb_publishable_HkikTqEEqsCQLqGjMOXmKA_uqijEEE_';

export const supabase = createClient(SUPABASE_URL, SUPABASE_PUBLISHABLE_KEY, {
  auth: {
    persistSession: true,
    autoRefreshToken: true,
    detectSessionInUrl: true
  }
});

export interface CloudUserState {
  user_id: string;
  nickname: string;
  handle: string;
  avatar_url: string;
  checked_ids: string[];
  favorite_ids: string[];
  custom_images: Record<string, string>;
  updated_at?: string;
}

export interface UserProfile {
  nickname: string;
  handle: string;
  avatarUrl: string;
}

export async function checkIsAdmin(email?: string | null): Promise<boolean> {
  if (!email) return false;
  const { data, error } = await supabase
    .from('app_admins')
    .select('email')
    .ilike('email', email)
    .maybeSingle();
  return !error && Boolean(data?.email);
}

export interface SpotMediaOverride {
  url: string;
  focus: string;
}

export async function fetchGlobalSpotMedia(): Promise<Record<string, SpotMediaOverride>> {
  const { data, error } = await supabase
    .from('spot_media_overrides')
    .select('spot_id, image_url, image_focus');
  if (error || !Array.isArray(data)) return {};
  const map: Record<string, SpotMediaOverride> = {};
  for (const row of data) {
    if (row.spot_id && row.image_url) {
      map[row.spot_id] = {
        url: row.image_url,
        focus: row.image_focus || '50% 50%'
      };
    }
  }
  return map;
}

export async function uploadSpotImageFile(spotId: string, file: File): Promise<string> {
  const ext = (file.name.split('.').pop() || 'jpg').toLowerCase().replace(/[^a-z0-9]/g, '');
  const safeSpotId = spotId.replace(/[^a-zA-Z0-9_-]/g, '_');
  const filePath = `${safeSpotId}-${Date.now()}.${ext || 'jpg'}`;

  const { error: uploadError } = await supabase.storage
    .from('spot-images')
    .upload(filePath, file, {
      cacheControl: '31536000',
      upsert: true
    });

  if (uploadError) {
    throw new Error(uploadError.message);
  }

  const { data } = supabase.storage.from('spot-images').getPublicUrl(filePath);
  return data.publicUrl;
}

export async function saveGlobalSpotMedia(
  spotId: string,
  imageUrl: string,
  userId: string,
  imageFocus = '50% 50%'
): Promise<void> {
  const { error } = await supabase.from('spot_media_overrides').upsert({
    spot_id: spotId,
    image_url: imageUrl,
    image_focus: imageFocus,
    updated_by: userId,
    updated_at: new Date().toISOString()
  });
  if (error) throw new Error(error.message);
}

export async function deleteGlobalSpotMedia(spotId: string): Promise<void> {
  const { error } = await supabase
    .from('spot_media_overrides')
    .delete()
    .eq('spot_id', spotId);
  if (error) throw new Error(error.message);
}
