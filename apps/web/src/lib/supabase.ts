import { createClient } from '@supabase/supabase-js';
import type { SpotMediaItem } from '../types';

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

export type AdminRole = 'owner' | 'editor' | null;

export interface AdminMember {
  email: string;
  role: 'owner' | 'editor';
  note: string;
  created_at: string;
}

export async function fetchAdminRole(email?: string | null): Promise<AdminRole> {
  if (!email) return null;
  const { data, error } = await supabase
    .from('app_admins')
    .select('role')
    .ilike('email', email)
    .maybeSingle();
  if (error || !data?.role) return null;
  return data.role === 'owner' ? 'owner' : 'editor';
}

export async function checkIsAdmin(email?: string | null): Promise<boolean> {
  const role = await fetchAdminRole(email);
  return role !== null;
}

export async function listAdminMembers(): Promise<AdminMember[]> {
  const { data, error } = await supabase
    .from('app_admins')
    .select('email, role, note, created_at')
    .order('role', { ascending: false })
    .order('created_at', { ascending: true });
  if (error) throw new Error(error.message);
  return (data ?? []) as AdminMember[];
}

export async function addCollaborator(email: string, note = ''): Promise<AdminMember> {
  const normalized = email.trim().toLowerCase();
  if (!normalized || !normalized.includes('@')) {
    throw new Error('请输入有效的邮箱地址');
  }
  const { data, error } = await supabase
    .from('app_admins')
    .insert({ email: normalized, role: 'editor', note: note.trim() })
    .select('email, role, note, created_at')
    .single();
  if (error) {
    if (error.code === '23505') throw new Error('该邮箱已经在管理员/协作者名单中');
    throw new Error(error.message);
  }
  return data as AdminMember;
}

export async function removeCollaborator(email: string): Promise<void> {
  const { error } = await supabase
    .from('app_admins')
    .delete()
    .eq('email', email)
    .eq('role', 'editor');
  if (error) throw new Error(error.message);
}

export interface SpotMediaOverride {
  url: string;
  focus: string;
  gallery: SpotMediaItem[];
}

export async function fetchGlobalSpotMedia(): Promise<Record<string, SpotMediaOverride>> {
  const { data, error } = await supabase
    .from('spot_media_overrides')
    .select('spot_id, image_url, image_focus, gallery');
  if (error || !Array.isArray(data)) return {};
  const map: Record<string, SpotMediaOverride> = {};
  for (const row of data) {
    if (!row.spot_id) continue;
    const rawGallery = Array.isArray(row.gallery)
      ? (row.gallery as SpotMediaItem[]).filter((g) => Boolean(g?.url))
      : [];
    const gallery: SpotMediaItem[] =
      rawGallery.length > 0
        ? rawGallery
        : row.image_url
          ? [{ url: row.image_url, focus: row.image_focus || '50% 50%' }]
          : [];
    if (gallery.length > 0) {
      map[row.spot_id] = {
        url: gallery[0].url,
        focus: gallery[0].focus || row.image_focus || '50% 50%',
        gallery
      };
    }
  }
  return map;
}

export async function uploadSpotImageFile(spotId: string, file: File): Promise<string> {
  const ext = (file.name.split('.').pop() || 'jpg').toLowerCase().replace(/[^a-z0-9]/g, '');
  const safeSpotId = spotId.replace(/[^a-zA-Z0-9_-]/g, '_');
  const rand = Math.random().toString(36).slice(2, 7);
  const filePath = `${safeSpotId}-${Date.now()}-${rand}.${ext || 'jpg'}`;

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

export async function saveGlobalSpotGallery(
  spotId: string,
  gallery: SpotMediaItem[],
  userId: string
): Promise<void> {
  if (gallery.length === 0) {
    await deleteGlobalSpotMedia(spotId);
    return;
  }
  const cover = gallery[0];
  const { error } = await supabase.from('spot_media_overrides').upsert({
    spot_id: spotId,
    image_url: cover.url,
    image_focus: cover.focus || '50% 25%',
    gallery,
    updated_by: userId,
    updated_at: new Date().toISOString()
  });
  if (error) throw new Error(error.message);
}

export async function saveGlobalSpotMedia(
  spotId: string,
  imageUrl: string,
  userId: string,
  imageFocus = '50% 25%'
): Promise<void> {
  await saveGlobalSpotGallery(spotId, [{ url: imageUrl, focus: imageFocus }], userId);
}

export async function deleteGlobalSpotMedia(spotId: string): Promise<void> {
  const { error } = await supabase
    .from('spot_media_overrides')
    .delete()
    .eq('spot_id', spotId);
  if (error) throw new Error(error.message);
}

export interface SpotCoordOverride {
  lat: number;
  lng: number;
}

export async function fetchGlobalSpotCoords(): Promise<Record<string, SpotCoordOverride>> {
  const { data, error } = await supabase
    .from('spot_coord_overrides')
    .select('spot_id, lat, lng');
  if (error || !Array.isArray(data)) return {};
  const map: Record<string, SpotCoordOverride> = {};
  for (const row of data) {
    if (row.spot_id && Number.isFinite(row.lat) && Number.isFinite(row.lng)) {
      map[row.spot_id] = { lat: Number(row.lat), lng: Number(row.lng) };
    }
  }
  return map;
}

export async function saveGlobalSpotCoord(
  spotId: string,
  lat: number,
  lng: number,
  userId: string
): Promise<void> {
  const { error } = await supabase.from('spot_coord_overrides').upsert({
    spot_id: spotId,
    lat: Number(lat.toFixed(6)),
    lng: Number(lng.toFixed(6)),
    updated_by: userId,
    updated_at: new Date().toISOString()
  });
  if (error) throw new Error(error.message);
}

export async function deleteGlobalSpotCoord(spotId: string): Promise<void> {
  const { error } = await supabase
    .from('spot_coord_overrides')
    .delete()
    .eq('spot_id', spotId);
  if (error) throw new Error(error.message);
}
