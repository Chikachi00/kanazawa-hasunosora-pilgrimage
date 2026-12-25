-- Create spot_meta_overrides table so admins/collaborators can edit metadata
-- (name, category, region, description, hours, closed_days, status) for ALL built-in spots.
-- Backwards-compatible: older app versions ignore this table with zero crash risk.

create table if not exists public.spot_meta_overrides (
  spot_id text primary key,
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
  updated_at timestamptz not null default now()
);

alter table public.spot_meta_overrides enable row level security;

drop policy if exists "Public read spot_meta_overrides" on public.spot_meta_overrides;
create policy "Public read spot_meta_overrides"
  on public.spot_meta_overrides
  for select
  using (true);

drop policy if exists "Admins upsert spot_meta_overrides" on public.spot_meta_overrides;
create policy "Admins upsert spot_meta_overrides"
  on public.spot_meta_overrides
  for insert
  with check (
    exists (
      select 1 from public.app_admins
      where lower(email) = lower(auth.jwt() ->> 'email')
    )
  );

drop policy if exists "Admins update spot_meta_overrides" on public.spot_meta_overrides;
create policy "Admins update spot_meta_overrides"
  on public.spot_meta_overrides
  for update
  using (
    exists (
      select 1 from public.app_admins
      where lower(email) = lower(auth.jwt() ->> 'email')
    )
  )
  with check (
    exists (
      select 1 from public.app_admins
      where lower(email) = lower(auth.jwt() ->> 'email')
    )
  );

drop policy if exists "Admins delete spot_meta_overrides" on public.spot_meta_overrides;
create policy "Admins delete spot_meta_overrides"
  on public.spot_meta_overrides
  for delete
  using (
    exists (
      select 1 from public.app_admins
      where lower(email) = lower(auth.jwt() ->> 'email')
    )
  );
