-- Final milestone notification and Android device-token foundation.

create table if not exists public.notifications (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references public.users(id) on delete cascade,
  type text not null check (length(trim(type)) > 0),
  title text not null check (length(trim(title)) > 0),
  message text not null check (length(trim(message)) > 0),
  related_entity_type text,
  related_entity_id uuid,
  is_read boolean not null default false,
  created_at timestamptz not null default now()
);

create index if not exists notifications_user_created_idx on public.notifications(user_id, created_at desc);
create index if not exists notifications_user_unread_idx on public.notifications(user_id, is_read) where is_read = false;

create table if not exists public.device_tokens (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references public.users(id) on delete cascade,
  token text not null,
  platform text not null default 'android' check (platform in ('android')),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  unique(user_id, token)
);

create index if not exists device_tokens_user_idx on public.device_tokens(user_id);
create unique index if not exists device_tokens_token_idx on public.device_tokens(token);

drop trigger if exists set_device_tokens_updated_at on public.device_tokens;
create trigger set_device_tokens_updated_at
before update on public.device_tokens
for each row execute function public.set_updated_at();

alter table public.notifications enable row level security;
alter table public.device_tokens enable row level security;

drop policy if exists notifications_owner_read on public.notifications;
create policy notifications_owner_read on public.notifications
for select to authenticated using (user_id = (select auth.uid()));

drop policy if exists notifications_owner_update_read on public.notifications;
create policy notifications_owner_update_read on public.notifications
for update to authenticated using (user_id = (select auth.uid()))
with check (user_id = (select auth.uid()));

drop policy if exists device_tokens_owner_insert on public.device_tokens;
create policy device_tokens_owner_insert on public.device_tokens
for insert to authenticated with check (user_id = (select auth.uid()));

drop policy if exists device_tokens_owner_update on public.device_tokens;
create policy device_tokens_owner_update on public.device_tokens
for update to authenticated using (user_id = (select auth.uid()))
with check (user_id = (select auth.uid()));

drop policy if exists device_tokens_owner_delete on public.device_tokens;
create policy device_tokens_owner_delete on public.device_tokens
for delete to authenticated using (user_id = (select auth.uid()));

revoke all on public.notifications, public.device_tokens from anon, authenticated;
grant select, update(is_read) on public.notifications to authenticated;
grant insert, update(token, platform, updated_at), delete on public.device_tokens to authenticated;

alter publication supabase_realtime add table public.notifications;