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

const ALLOWED_IMAGE_MIMES = new Set([
  'image/jpeg',
  'image/png',
  'image/webp',
  'image/gif',
  'image/avif'
]);
const ALLOWED_IMAGE_EXTS = new Set(['jpg', 'jpeg', 'png', 'webp', 'gif', 'avif']);
const MAX_UPLOAD_IMAGE_BYTES = 15 * 1024 * 1024;

export async function uploadSpotImageFile(spotId: string, file: File): Promise<string> {
  const rawExt = (file.name.split('.').pop() || '').toLowerCase().replace(/[^a-z0-9]/g, '');
  if (file.type === 'image/svg+xml' || rawExt === 'svg') {
    throw new Error('不支持上传 SVG 文件，请选择 JPG / PNG / WebP 图片');
  }
  if (file.type && !ALLOWED_IMAGE_MIMES.has(file.type)) {
    throw new Error('仅支持 JPG / PNG / WebP / GIF / AVIF 格式图片');
  }
  if (file.size > MAX_UPLOAD_IMAGE_BYTES) {
    throw new Error('图片体积超过 15MB 限制');
  }
  const ext = ALLOWED_IMAGE_EXTS.has(rawExt) ? rawExt : 'jpg';
  const safeSpotId = spotId.replace(/[^a-zA-Z0-9_-]/g, '_');
  const rand = Math.random().toString(36).slice(2, 7);
  const filePath = `${safeSpotId}-${Date.now()}-${rand}.${ext}`;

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

export interface SpotMetaOverride {
  name_zh?: string | null;
  name_ja?: string | null;
  source_tag?: string | null;
  region_id?: string | null;
  place_type?: string | null;
  description?: string | null;
  hours?: string | null;
  closed_days?: string[] | null;
  status?: string | null;
}

export async function fetchGlobalSpotMeta(): Promise<Record<string, SpotMetaOverride>> {
  const { data, error } = await supabase
    .from('spot_meta_overrides')
    .select('spot_id, name_zh, name_ja, source_tag, region_id, place_type, description, hours, closed_days, status');
  if (error || !Array.isArray(data)) return {};
  const map: Record<string, SpotMetaOverride> = {};
  for (const row of data) {
    if (!row.spot_id) continue;
    map[row.spot_id] = {
      name_zh: row.name_zh ?? null,
      name_ja: row.name_ja ?? null,
      source_tag: row.source_tag ?? null,
      region_id: row.region_id ?? null,
      place_type: row.place_type ?? null,
      description: row.description ?? null,
      hours: row.hours ?? null,
      closed_days: Array.isArray(row.closed_days) ? row.closed_days : null,
      status: row.status ?? null
    };
  }
  return map;
}

export async function saveGlobalSpotMeta(
  spotId: string,
  meta: SpotMetaOverride,
  userId: string
): Promise<void> {
  const { error } = await supabase.from('spot_meta_overrides').upsert({
    spot_id: spotId,
    name_zh: meta.name_zh ?? null,
    name_ja: meta.name_ja ?? null,
    source_tag: meta.source_tag ?? null,
    region_id: meta.region_id ?? null,
    place_type: meta.place_type ?? null,
    description: meta.description ?? null,
    hours: meta.hours ?? null,
    closed_days: meta.closed_days ?? null,
    status: meta.status ?? null,
    updated_by: userId,
    updated_at: new Date().toISOString()
  });
  if (error) {
    if (error.message.includes('spot_meta_overrides') && (error.code === '42P01' || error.message.includes('schema cache'))) {
      throw new Error('请先在 Supabase SQL Editor 执行一次建表脚本（spot_meta_overrides）以启用内置点位云端编辑');
    }
    throw new Error(error.message);
  }
}

export async function deleteGlobalSpotMeta(spotId: string): Promise<void> {
  const { error } = await supabase
    .from('spot_meta_overrides')
    .delete()
    .eq('spot_id', spotId);
  if (error) throw new Error(error.message);
}

export interface CollaboratorRequestRow {
  id: string;
  user_id: string;
  email: string;
  nickname: string;
  reason: string;
  status: 'pending' | 'approved' | 'rejected';
  created_at: string;
  reviewed_at: string | null;
  reviewed_by: string | null;
}

export async function fetchMyCollaboratorRequest(
  email: string
): Promise<CollaboratorRequestRow | null> {
  if (!email) return null;
  const { data, error } = await supabase
    .from('collaborator_requests')
    .select('*')
    .ilike('email', email.trim())
    .maybeSingle();
  if (error || !data) return null;
  return data as CollaboratorRequestRow;
}

export async function submitCollaboratorRequest(
  userId: string,
  email: string,
  nickname: string,
  reason: string
): Promise<CollaboratorRequestRow> {
  const cleanEmail = email.trim().toLowerCase();
  const cleanReason = reason.trim();
  const existing = await fetchMyCollaboratorRequest(cleanEmail);
  if (existing && existing.status === 'rejected') {
    const { data, error } = await supabase
      .from('collaborator_requests')
      .update({
        nickname: nickname.trim() || '莲之空旅人',
        reason: cleanReason,
        status: 'pending',
        reviewed_at: null,
        reviewed_by: null
      })
      .eq('id', existing.id)
      .select()
      .single();
    if (error) throw new Error(error.message);
    return data as CollaboratorRequestRow;
  }
  const { data, error } = await supabase
    .from('collaborator_requests')
    .insert({
      user_id: userId,
      email: cleanEmail,
      nickname: nickname.trim() || '莲之空旅人',
      reason: cleanReason,
      status: 'pending'
    })
    .select()
    .single();
  if (error) throw new Error(error.message);
  return data as CollaboratorRequestRow;
}

export async function listCollaboratorRequests(): Promise<CollaboratorRequestRow[]> {
  const { data, error } = await supabase
    .from('collaborator_requests')
    .select('*')
    .order('created_at', { ascending: false });
  if (error) throw new Error(error.message);
  return (data ?? []) as CollaboratorRequestRow[];
}

export async function approveCollaboratorRequest(
  req: CollaboratorRequestRow,
  reviewerEmail: string
): Promise<AdminMember> {
  const added = await addCollaborator(
    req.email,
    req.nickname ? `${req.nickname}${req.reason ? ` · ${req.reason.slice(0, 24)}` : ''}` : req.reason.slice(0, 30)
  );
  const { error } = await supabase
    .from('collaborator_requests')
    .update({
      status: 'approved',
      reviewed_at: new Date().toISOString(),
      reviewed_by: reviewerEmail
    })
    .eq('id', req.id);
  if (error) throw new Error(error.message);
  return added;
}

export async function rejectCollaboratorRequest(
  reqId: string,
  reviewerEmail: string
): Promise<void> {
  const { error } = await supabase
    .from('collaborator_requests')
    .update({
      status: 'rejected',
      reviewed_at: new Date().toISOString(),
      reviewed_by: reviewerEmail
    })
    .eq('id', reqId);
  if (error) throw new Error(error.message);
}

export interface SpotEditLogRow {
  id: string;
  spot_id: string;
  spot_name: string;
  action: string;
  summary: string;
  actor_id: string | null;
  actor_email: string;
  actor_name: string;
  created_at: string;
}

export async function insertSpotEditLog(entry: {
  spotId: string;
  spotName: string;
  action: string;
  summary: string;
  actorId: string;
  actorEmail: string;
  actorName: string;
}): Promise<void> {
  await supabase.from('spot_edit_logs').insert({
    spot_id: entry.spotId,
    spot_name: entry.spotName,
    action: entry.action,
    summary: entry.summary,
    actor_id: entry.actorId,
    actor_email: entry.actorEmail,
    actor_name: entry.actorName
  });
}

export async function fetchSpotEditLogs(
  spotId: string,
  limit = 30
): Promise<SpotEditLogRow[]> {
  const { data, error } = await supabase
    .from('spot_edit_logs')
    .select('*')
    .eq('spot_id', spotId)
    .order('created_at', { ascending: false })
    .limit(limit);
  if (error || !Array.isArray(data)) return [];
  return data as SpotEditLogRow[];
}

export async function fetchRecentSpotEditLogs(limit = 60): Promise<SpotEditLogRow[]> {
  const { data, error } = await supabase
    .from('spot_edit_logs')
    .select('*')
    .order('created_at', { ascending: false })
    .limit(limit);
  if (error || !Array.isArray(data)) return [];
  return data as SpotEditLogRow[];
}

export interface CustomSpotPayload {
  id: string;
  name_zh: string;
  name_ja: string;
  source_tag: string;
  place_type: string;
  region_id: string;
  lat: number;
  lng: number;
  description: string;
  hours: string | null;
  closed_days: string[];
  image: string | null;
  status: string | null;
  created_by: string;
}

export async function fetchCustomSpots(): Promise<CustomSpotPayload[]> {
  const { data, error } = await supabase
    .from('custom_spots')
    .select('*')
    .order('created_at', { ascending: false });
  if (error || !Array.isArray(data)) return [];
  return data as CustomSpotPayload[];
}

export async function createCustomSpot(payload: CustomSpotPayload): Promise<CustomSpotPayload> {
  const { data, error } = await supabase
    .from('custom_spots')
    .insert({
      ...payload,
      lat: Number(payload.lat.toFixed(6)),
      lng: Number(payload.lng.toFixed(6)),
      updated_at: new Date().toISOString()
    })
    .select()
    .single();
  if (error) throw new Error(error.message);
  return data as CustomSpotPayload;
}

export async function updateCustomSpot(
  spotId: string,
  patch: {
    name_zh?: string;
    name_ja?: string;
    source_tag?: string;
    region_id?: string;
    place_type?: string;
    lat?: number;
    lng?: number;
    description?: string;
    hours?: string | null;
    closed_days?: string[];
    status?: string | null;
  }
): Promise<CustomSpotPayload> {
  const body: Record<string, unknown> = {
    ...patch,
    updated_at: new Date().toISOString()
  };
  if (typeof patch.lat === 'number' && Number.isFinite(patch.lat)) {
    body.lat = Number(patch.lat.toFixed(6));
  }
  if (typeof patch.lng === 'number' && Number.isFinite(patch.lng)) {
    body.lng = Number(patch.lng.toFixed(6));
  }
  const { data, error } = await supabase
    .from('custom_spots')
    .update(body)
    .eq('id', spotId)
    .select()
    .single();
  if (error) throw new Error(error.message);
  return data as CustomSpotPayload;
}

export async function deleteCustomSpot(spotId: string): Promise<void> {
  const { error } = await supabase.from('custom_spots').delete().eq('id', spotId);
  if (error) throw new Error(error.message);
}

export interface GoogleCalibratedPlace {
  lat: number;
  lng: number;
  displayName: string;
  formattedAddress: string;
  hours: string;
  closedDays?: string[];
  candidates?: GoogleCalibratedPlace[];
}

export async function calibratePlaceWithGoogle(
  query: string,
  regionHint = '金沢',
  maxResults = 5
): Promise<GoogleCalibratedPlace> {
  const { data, error } = await supabase.functions.invoke('calibrate-place', {
    body: { query, regionHint, maxResults }
  });
  if (error) {
    throw new Error(error.message || '调用 Google 校准服务失败');
  }
  if (data?.error) {
    throw new Error(data.error);
  }
  if (!data || !Number.isFinite(data.lat) || !Number.isFinite(data.lng)) {
    throw new Error('未返回有效坐标');
  }
  const result = data as GoogleCalibratedPlace;
  if (!Array.isArray(result.candidates) || result.candidates.length === 0) {
    result.candidates = [
      {
        lat: result.lat,
        lng: result.lng,
        displayName: result.displayName,
        formattedAddress: result.formattedAddress,
        hours: result.hours,
        closedDays: result.closedDays
      }
    ];
  }
  return result;
}

export interface SpotFeedbackReport {
  id: string;
  spot_id: string;
  spot_name: string;
  category: string;
  detail: string;
  reporter_email: string;
  reporter_name: string;
  status: 'pending' | 'resolved' | 'dismissed';
  created_at: string;
}

export async function submitSpotFeedback(payload: {
  spotId: string;
  spotName: string;
  category: string;
  detail: string;
  reporterId?: string | null;
  reporterEmail?: string;
  reporterName?: string;
}): Promise<void> {
  const { error } = await supabase.from('spot_feedback_reports').insert({
    spot_id: payload.spotId,
    spot_name: payload.spotName,
    category: payload.category,
    detail: payload.detail.trim(),
    reporter_id: payload.reporterId ?? null,
    reporter_email: payload.reporterEmail || '',
    reporter_name: payload.reporterName || '巡礼旅人',
    status: 'pending'
  });
  if (error) throw new Error(error.message);
}

export async function fetchSpotFeedbackReports(): Promise<SpotFeedbackReport[]> {
  const { data, error } = await supabase
    .from('spot_feedback_reports')
    .select('id,spot_id,spot_name,category,detail,reporter_email,reporter_name,status,created_at')
    .order('created_at', { ascending: false })
    .limit(80);
  if (error || !Array.isArray(data)) return [];
  return data as SpotFeedbackReport[];
}

export async function updateSpotFeedbackStatus(
  id: string,
  status: 'resolved' | 'dismissed',
  reviewerEmail: string
): Promise<void> {
  const { error } = await supabase
    .from('spot_feedback_reports')
    .update({ status, reviewed_by: reviewerEmail, reviewed_at: new Date().toISOString() })
    .eq('id', id);
  if (error) throw new Error(error.message);
}
