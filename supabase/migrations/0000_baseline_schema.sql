-- Hasutabi Baseline Schema Snapshot (exported from live Supabase project mfgwzqitwjhbdvpxvrfp)
-- Idempotent DDL for disaster recovery & local/staging environment reproduction.

-- 1. Tables
CREATE TABLE IF NOT EXISTS public.app_admins (
  email text PRIMARY KEY,
  role text NOT NULL DEFAULT 'editor' CHECK (role IN ('owner', 'editor')),
  note text NOT NULL DEFAULT '',
  created_at timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS public.pilgrimage_user_state (
  user_id uuid PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
  nickname text NOT NULL DEFAULT '莲之空旅人',
  handle text NOT NULL DEFAULT '',
  avatar_url text NOT NULL DEFAULT '',
  checked_ids text[] NOT NULL DEFAULT '{}'::text[],
  favorite_ids text[] NOT NULL DEFAULT '{}'::text[],
  custom_images jsonb NOT NULL DEFAULT '{}'::jsonb,
  landmark_stamps jsonb NOT NULL DEFAULT '{}'::jsonb,
  checkin_dates jsonb NOT NULL DEFAULT '{}'::jsonb,
  checkin_notes jsonb NOT NULL DEFAULT '{}'::jsonb,
  updated_at timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS public.custom_spots (
  id text PRIMARY KEY,
  name_zh text NOT NULL DEFAULT '',
  name_ja text NOT NULL DEFAULT '',
  source_tag text NOT NULL DEFAULT 'activity',
  place_type text NOT NULL DEFAULT 'spot',
  region_id text NOT NULL DEFAULT 'kanazawa',
  lat double precision NOT NULL,
  lng double precision NOT NULL,
  description text NOT NULL DEFAULT '',
  hours text,
  closed_days jsonb NOT NULL DEFAULT '[]'::jsonb,
  image text,
  status text,
  created_by uuid,
  created_at timestamptz NOT NULL DEFAULT now(),
  updated_at timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS public.spot_media_overrides (
  spot_id text PRIMARY KEY,
  image_url text NOT NULL,
  caption text NOT NULL DEFAULT '',
  image_focus text NOT NULL DEFAULT '50% 50%',
  gallery jsonb NOT NULL DEFAULT '[]'::jsonb,
  updated_by uuid REFERENCES auth.users(id),
  updated_at timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS public.spot_coord_overrides (
  spot_id text PRIMARY KEY,
  lat double precision NOT NULL,
  lng double precision NOT NULL,
  updated_by uuid REFERENCES auth.users(id),
  updated_at timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS public.spot_meta_overrides (
  spot_id text PRIMARY KEY,
  name_zh text,
  name_ja text,
  source_tag text,
  region_id text,
  place_type text,
  description text,
  hours text,
  closed_days text[],
  status text,
  updated_by uuid,
  updated_at timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS public.collaborator_requests (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id uuid NOT NULL,
  email text NOT NULL UNIQUE,
  nickname text NOT NULL DEFAULT '',
  reason text NOT NULL DEFAULT '',
  status text NOT NULL DEFAULT 'pending' CHECK (status IN ('pending', 'approved', 'rejected')),
  created_at timestamptz NOT NULL DEFAULT now(),
  reviewed_at timestamptz,
  reviewed_by text
);

CREATE TABLE IF NOT EXISTS public.spot_edit_logs (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  spot_id text NOT NULL,
  spot_name text NOT NULL DEFAULT '',
  action text NOT NULL,
  summary text NOT NULL DEFAULT '',
  actor_id uuid,
  actor_email text NOT NULL DEFAULT '',
  actor_name text NOT NULL DEFAULT '',
  created_at timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS public.spot_feedback_reports (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  spot_id text NOT NULL,
  spot_name text NOT NULL DEFAULT '',
  category text NOT NULL DEFAULT 'other',
  detail text NOT NULL DEFAULT '',
  reporter_id uuid,
  reporter_email text NOT NULL DEFAULT '',
  reporter_name text NOT NULL DEFAULT '',
  status text NOT NULL DEFAULT 'pending',
  reviewed_by text,
  reviewed_at timestamptz,
  created_at timestamptz NOT NULL DEFAULT now()
);

-- 2. Helper Functions
CREATE OR REPLACE FUNCTION public.is_app_admin()
RETURNS boolean
LANGUAGE sql
STABLE SECURITY DEFINER
SET search_path TO 'public'
AS $$
  SELECT EXISTS (
    SELECT 1 FROM public.app_admins
    WHERE lower(email) = lower(COALESCE(auth.jwt() ->> 'email', ''))
  );
$$;

CREATE OR REPLACE FUNCTION public.is_app_owner()
RETURNS boolean
LANGUAGE sql
STABLE SECURITY DEFINER
SET search_path TO 'public'
AS $$
  SELECT EXISTS (
    SELECT 1 FROM public.app_admins
    WHERE lower(email) = lower(COALESCE(auth.jwt() ->> 'email', ''))
      AND role = 'owner'
  );
$$;

-- 3. Enable RLS
ALTER TABLE public.app_admins ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.pilgrimage_user_state ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.custom_spots ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.spot_media_overrides ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.spot_coord_overrides ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.spot_meta_overrides ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.collaborator_requests ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.spot_edit_logs ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.spot_feedback_reports ENABLE ROW LEVEL SECURITY;

-- 4. Key RLS Policies (canonical snapshot; see pg_policies on live DB for full list)
-- Storage buckets: public read on `spot-images` (admin write/delete) & `avatars` (owner write/delete by auth.uid() folder prefix).
