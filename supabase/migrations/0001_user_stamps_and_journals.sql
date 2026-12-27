-- Add cloud sync columns for Kanazawa landmark stamps, check-in dates, and pilgrimage journal notes.
-- Safe & backwards-compatible: defaults to empty JSONB objects so older clients continue working seamlessly.

ALTER TABLE public.pilgrimage_user_state
  ADD COLUMN IF NOT EXISTS landmark_stamps jsonb NOT NULL DEFAULT '{}'::jsonb,
  ADD COLUMN IF NOT EXISTS checkin_dates jsonb NOT NULL DEFAULT '{}'::jsonb,
  ADD COLUMN IF NOT EXISTS checkin_notes jsonb NOT NULL DEFAULT '{}'::jsonb;
