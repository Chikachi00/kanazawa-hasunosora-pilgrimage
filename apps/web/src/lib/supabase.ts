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
