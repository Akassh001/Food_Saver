begin;

create extension if not exists pgcrypto with schema extensions;
create extension if not exists postgis with schema extensions;

create type public.user_role as enum ('hotel_owner', 'worker', 'ngo');
create type public.account_status as enum ('pending', 'active', 'rejected');
create type public.food_type as enum ('veg', 'non_veg', 'both');
create type public.worker_hotel_status as enum ('pending', 'approved', 'rejected');
create type public.donation_status as enum ('pending', 'accepted', 'assigned', 'in_transit', 'delivered', 'cancelled');
create type public.ngo_request_status as enum ('open', 'fulfilled');

create table public.users (
  id uuid primary key references auth.users(id) on delete cascade,
  name text not null check (length(btrim(name)) between 1 and 120),
  email text not null unique check (email = lower(email)),
  phone text not null check (length(btrim(phone)) between 7 and 20),
  role public.user_role not null,
  photo_url text,
  fcm_token text,
  status public.account_status not null default 'pending',
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create table public.hotels (
  id uuid primary key default gen_random_uuid(),
  owner_id uuid not null unique references public.users(id) on delete cascade,
  name text not null check (length(btrim(name)) between 1 and 160),
  description text,
  address text not null check (length(btrim(address)) > 0),
  latitude double precision not null check (latitude between -90 and 90),
  longitude double precision not null check (longitude between -180 and 180),
  location extensions.geography(point, 4326) generated always as
    (extensions.st_setsrid(extensions.st_makepoint(longitude, latitude), 4326)::extensions.geography) stored,
  photo_url text,
  food_type public.food_type not null,
  capacity text,
  phone text not null check (length(btrim(phone)) between 7 and 20),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create table public.ngos (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null unique references public.users(id) on delete cascade,
  name text not null check (length(btrim(name)) between 1 and 160),
  description text,
  address text not null check (length(btrim(address)) > 0),
  latitude double precision not null check (latitude between -90 and 90),
  longitude double precision not null check (longitude between -180 and 180),
  location extensions.geography(point, 4326) generated always as
    (extensions.st_setsrid(extensions.st_makepoint(longitude, latitude), 4326)::extensions.geography) stored,
  photo_url text,
  food_type_needed public.food_type not null,
  people_served integer not null check (people_served > 0),
  operating_hours text not null check (length(btrim(operating_hours)) > 0),
  phone text not null check (length(btrim(phone)) between 7 and 20),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create table public.worker_hotel_links (
  id uuid primary key default gen_random_uuid(),
  worker_id uuid not null references public.users(id) on delete cascade,
  hotel_id uuid not null references public.hotels(id) on delete cascade,
  status public.worker_hotel_status not null default 'pending',
  requested_at timestamptz not null default now(),
  reviewed_at timestamptz,
  reviewed_by uuid references public.users(id),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  constraint review_fields_consistent check (
    (status = 'pending' and reviewed_at is null and reviewed_by is null) or
    (status in ('approved', 'rejected') and reviewed_at is not null and reviewed_by is not null)
  )
);

create unique index worker_hotel_one_open_link
  on public.worker_hotel_links(worker_id, hotel_id)
  where status in ('pending', 'approved');
create unique index worker_one_approved_hotel
  on public.worker_hotel_links(worker_id)
  where status = 'approved';

create table public.ngo_requests (
  id uuid primary key default gen_random_uuid(),
  ngo_id uuid not null references public.ngos(id) on delete cascade,
  food_type public.food_type not null,
  quantity text not null check (length(btrim(quantity)) > 0),
  description text not null check (length(btrim(description)) > 0),
  latitude double precision check (latitude between -90 and 90),
  longitude double precision check (longitude between -180 and 180),
  status public.ngo_request_status not null default 'open',
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  constraint request_coordinates_paired check ((latitude is null) = (longitude is null))
);

create table public.donations (
  id uuid primary key default gen_random_uuid(),
  hotel_id uuid not null references public.hotels(id),
  ngo_id uuid not null references public.ngos(id),
  worker_id uuid references public.users(id),
  food_description text not null check (length(btrim(food_description)) > 0),
  quantity text not null check (length(btrim(quantity)) > 0),
  status public.donation_status not null default 'pending',
  created_at timestamptz not null default now(),
  accepted_at timestamptz,
  assigned_at timestamptz,
  picked_up_at timestamptz,
  delivered_at timestamptz,
  cancelled_at timestamptz,
  updated_at timestamptz not null default now(),
  constraint donation_state_consistent check (
    (status = 'pending' and accepted_at is null and assigned_at is null and picked_up_at is null and delivered_at is null and cancelled_at is null) or
    (status = 'accepted' and accepted_at is not null and assigned_at is null and picked_up_at is null and delivered_at is null and cancelled_at is null) or
    (status = 'assigned' and accepted_at is not null and assigned_at is not null and worker_id is not null and picked_up_at is null and delivered_at is null and cancelled_at is null) or
    (status = 'in_transit' and accepted_at is not null and assigned_at is not null and worker_id is not null and picked_up_at is not null and delivered_at is null and cancelled_at is null) or
    (status = 'delivered' and accepted_at is not null and assigned_at is not null and worker_id is not null and picked_up_at is not null and delivered_at is not null and cancelled_at is null) or
    (status = 'cancelled' and cancelled_at is not null and delivered_at is null)
  )
);

create table public.worker_locations (
  id uuid primary key default gen_random_uuid(),
  worker_id uuid not null references public.users(id) on delete cascade,
  donation_id uuid not null references public.donations(id) on delete cascade,
  latitude double precision not null check (latitude between -90 and 90),
  longitude double precision not null check (longitude between -180 and 180),
  accuracy_meters double precision check (accuracy_meters is null or accuracy_meters >= 0),
  updated_at timestamptz not null default now(),
  unique(worker_id, donation_id)
);

create index hotels_location_gix on public.hotels using gist(location);
create index ngos_location_gix on public.ngos using gist(location);
create index donations_hotel_created_idx on public.donations(hotel_id, created_at desc);
create index donations_ngo_created_idx on public.donations(ngo_id, created_at desc);
create index donations_worker_created_idx on public.donations(worker_id, created_at desc) where worker_id is not null;
create index ngo_requests_open_idx on public.ngo_requests(created_at desc) where status = 'open';

create function public.set_updated_at()
returns trigger language plpgsql set search_path = '' as $$
begin
  new.updated_at = now();
  return new;
end;
$$;

create trigger users_set_updated_at before update on public.users for each row execute function public.set_updated_at();
create trigger hotels_set_updated_at before update on public.hotels for each row execute function public.set_updated_at();
create trigger ngos_set_updated_at before update on public.ngos for each row execute function public.set_updated_at();
create trigger worker_links_set_updated_at before update on public.worker_hotel_links for each row execute function public.set_updated_at();
create trigger ngo_requests_set_updated_at before update on public.ngo_requests for each row execute function public.set_updated_at();
create trigger donations_set_updated_at before update on public.donations for each row execute function public.set_updated_at();

create function public.protect_user_authorization_fields()
returns trigger language plpgsql set search_path = '' as $$
begin
  if (new.role is distinct from old.role or new.status is distinct from old.status)
    and current_setting('foodsaver.authorization_update', true) is distinct from 'trusted' then
    raise exception using errcode = '42501', message = 'role_and_status_are_server_managed';
  end if;
  return new;
end;
$$;

create trigger users_protect_authorization
before update on public.users for each row execute function public.protect_user_authorization_fields();

create or replace function public.nearby_ngos(
  user_latitude double precision,
  user_longitude double precision,
  radius_km double precision default 10
)
returns table (
  id uuid,
  name text,
  description text,
  address text,
  latitude double precision,
  longitude double precision,
  photo_url text,
  food_type_needed public.food_type,
  people_served integer,
  operating_hours text,
  phone text,
  distance_km double precision
)
language sql stable security invoker set search_path = '' as $$
  select n.id, n.name, n.description, n.address, n.latitude, n.longitude,
    n.photo_url, n.food_type_needed, n.people_served, n.operating_hours, n.phone,
    extensions.st_distance(
      n.location,
      extensions.st_setsrid(extensions.st_makepoint(user_longitude, user_latitude), 4326)::extensions.geography
    ) / 1000.0 as distance_km
  from public.ngos n
  where auth.uid() is not null
    and user_latitude between -90 and 90
    and user_longitude between -180 and 180
    and radius_km > 0 and radius_km <= 100
    and extensions.st_dwithin(
      n.location,
      extensions.st_setsrid(extensions.st_makepoint(user_longitude, user_latitude), 4326)::extensions.geography,
      radius_km * 1000.0
    )
  order by distance_km
  limit 100;
$$;

create function public.review_worker_hotel_link(link_id uuid, next_status public.worker_hotel_status)
returns public.worker_hotel_links
language plpgsql security definer set search_path = '' as $$
declare result public.worker_hotel_links;
begin
  if next_status not in ('approved', 'rejected') then
    raise exception using errcode = '22023', message = 'invalid_review_status';
  end if;
  update public.worker_hotel_links l
  set status = next_status, reviewed_at = now(), reviewed_by = auth.uid()
  where l.id = link_id and l.status = 'pending'
    and exists (select 1 from public.hotels h where h.id = l.hotel_id and h.owner_id = auth.uid())
  returning * into result;
  if result.id is null then
    raise exception using errcode = '42501', message = 'link_not_reviewable';
  end if;
  perform set_config('foodsaver.authorization_update', 'trusted', true);
  update public.users
  set status = case when next_status = 'approved' then 'active'::public.account_status else 'rejected'::public.account_status end
  where id = result.worker_id;
  return result;
end;
$$;

create function public.transition_donation_status(
  donation_id uuid,
  next_status public.donation_status,
  assigned_worker_id uuid default null
)
returns public.donations
language plpgsql security definer set search_path = '' as $$
declare current_row public.donations;
declare actor_role public.user_role;
declare owns_hotel boolean;
declare owns_ngo boolean;
begin
  if auth.uid() is null then raise exception using errcode = '28000', message = 'authentication_required'; end if;
  select * into current_row from public.donations d where d.id = donation_id for update;
  if current_row.id is null then raise exception using errcode = 'P0002', message = 'donation_not_found'; end if;
  select role into actor_role from public.users where id = auth.uid();
  owns_hotel := exists(select 1 from public.hotels where id = current_row.hotel_id and owner_id = auth.uid());
  owns_ngo := exists(select 1 from public.ngos where id = current_row.ngo_id and user_id = auth.uid());

  if current_row.status = 'pending' and next_status = 'accepted' and owns_ngo then
    update public.donations set status='accepted', accepted_at=now() where id=donation_id returning * into current_row;
  elsif current_row.status = 'accepted' and next_status = 'assigned' and owns_hotel
    and assigned_worker_id is not null
    and exists(select 1 from public.worker_hotel_links where worker_id=assigned_worker_id and hotel_id=current_row.hotel_id and status='approved') then
    update public.donations set status='assigned', worker_id=assigned_worker_id, assigned_at=now() where id=donation_id returning * into current_row;
  elsif current_row.status = 'assigned' and next_status = 'in_transit' and current_row.worker_id = auth.uid() then
    update public.donations set status='in_transit', picked_up_at=now() where id=donation_id returning * into current_row;
  elsif current_row.status = 'in_transit' and next_status = 'delivered'
    and (current_row.worker_id = auth.uid() or owns_ngo) then
    update public.donations set status='delivered', delivered_at=now() where id=donation_id returning * into current_row;
    delete from public.worker_locations where worker_locations.donation_id = transition_donation_status.donation_id;
  elsif current_row.status in ('pending','accepted','assigned') and next_status = 'cancelled'
    and (owns_hotel or owns_ngo) then
    update public.donations set status='cancelled', cancelled_at=now() where id=donation_id returning * into current_row;
    delete from public.worker_locations where worker_locations.donation_id = transition_donation_status.donation_id;
  else
    raise exception using errcode = '22023', message = 'invalid_or_unauthorized_transition';
  end if;
  return current_row;
end;
$$;

revoke all on function public.review_worker_hotel_link(uuid, public.worker_hotel_status) from public, anon;
grant execute on function public.review_worker_hotel_link(uuid, public.worker_hotel_status) to authenticated;
revoke all on function public.transition_donation_status(uuid, public.donation_status, uuid) from public, anon;
grant execute on function public.transition_donation_status(uuid, public.donation_status, uuid) to authenticated;
revoke all on function public.nearby_ngos(double precision, double precision, double precision) from public, anon;
grant execute on function public.nearby_ngos(double precision, double precision, double precision) to authenticated;

alter table public.users enable row level security;
alter table public.hotels enable row level security;
alter table public.ngos enable row level security;
alter table public.worker_hotel_links enable row level security;
alter table public.ngo_requests enable row level security;
alter table public.donations enable row level security;
alter table public.worker_locations enable row level security;

create policy users_read_self on public.users for select to authenticated using ((select auth.uid()) = id);
create policy users_insert_self on public.users for insert to authenticated with check ((select auth.uid()) = id and status = 'pending');
create policy users_update_self on public.users for update to authenticated using ((select auth.uid()) = id) with check ((select auth.uid()) = id);

create policy hotels_read_authenticated on public.hotels for select to authenticated using (true);
create policy hotels_insert_owner on public.hotels for insert to authenticated with check (owner_id=(select auth.uid()) and exists(select 1 from public.users u where u.id=(select auth.uid()) and u.role='hotel_owner'));
create policy hotels_update_owner on public.hotels for update to authenticated using (owner_id=(select auth.uid())) with check (owner_id=(select auth.uid()));

create policy ngos_read_authenticated on public.ngos for select to authenticated using (true);
create policy ngos_insert_owner on public.ngos for insert to authenticated with check (user_id=(select auth.uid()) and exists(select 1 from public.users u where u.id=(select auth.uid()) and u.role='ngo'));
create policy ngos_update_owner on public.ngos for update to authenticated using (user_id=(select auth.uid())) with check (user_id=(select auth.uid()));

create policy links_read_participants on public.worker_hotel_links for select to authenticated using (
  worker_id=(select auth.uid()) or exists(select 1 from public.hotels h where h.id=hotel_id and h.owner_id=(select auth.uid()))
);
create policy links_insert_worker on public.worker_hotel_links for insert to authenticated with check (
  worker_id=(select auth.uid()) and status='pending' and reviewed_at is null and reviewed_by is null
  and exists(select 1 from public.users u where u.id=(select auth.uid()) and u.role='worker')
);

create policy requests_read_owner_or_open on public.ngo_requests for select to authenticated using (
  exists(select 1 from public.ngos n where n.id=ngo_id and n.user_id=(select auth.uid()))
  or (
    status='open'
    and exists(select 1 from public.users u where u.id=(select auth.uid()) and u.role='hotel_owner')
  )
);
create policy requests_insert_owner on public.ngo_requests for insert to authenticated with check (exists(select 1 from public.ngos n where n.id=ngo_id and n.user_id=(select auth.uid())));
create policy requests_update_owner on public.ngo_requests for update to authenticated using (exists(select 1 from public.ngos n where n.id=ngo_id and n.user_id=(select auth.uid()))) with check (exists(select 1 from public.ngos n where n.id=ngo_id and n.user_id=(select auth.uid())));

create policy donations_read_participants on public.donations for select to authenticated using (
  worker_id=(select auth.uid())
  or exists(select 1 from public.hotels h where h.id=hotel_id and h.owner_id=(select auth.uid()))
  or exists(select 1 from public.ngos n where n.id=ngo_id and n.user_id=(select auth.uid()))
);
create policy donations_insert_hotel_owner on public.donations for insert to authenticated with check (
  status='pending' and worker_id is null and exists(select 1 from public.hotels h where h.id=hotel_id and h.owner_id=(select auth.uid()))
);

create policy locations_read_participants on public.worker_locations for select to authenticated using (
  exists(select 1 from public.donations d where d.id=donation_id and d.status in ('assigned','in_transit') and (
    d.worker_id=(select auth.uid())
    or exists(select 1 from public.hotels h where h.id=d.hotel_id and h.owner_id=(select auth.uid()))
    or exists(select 1 from public.ngos n where n.id=d.ngo_id and n.user_id=(select auth.uid()))
  ))
);
create policy locations_insert_assigned_worker on public.worker_locations for insert to authenticated with check (
  worker_id=(select auth.uid()) and exists(select 1 from public.donations d where d.id=donation_id and d.worker_id=(select auth.uid()) and d.status in ('assigned','in_transit'))
);
create policy locations_update_assigned_worker on public.worker_locations for update to authenticated using (worker_id=(select auth.uid())) with check (
  worker_id=(select auth.uid()) and exists(select 1 from public.donations d where d.id=donation_id and d.worker_id=(select auth.uid()) and d.status in ('assigned','in_transit'))
);
create policy locations_delete_assigned_worker on public.worker_locations for delete to authenticated using (worker_id=(select auth.uid()));

revoke all on public.users, public.hotels, public.ngos, public.worker_hotel_links, public.ngo_requests, public.donations, public.worker_locations from anon, authenticated;
grant select, insert on public.users to authenticated;
grant update(name, email, phone, photo_url, fcm_token) on public.users to authenticated;
grant select, insert, update on public.hotels, public.ngos, public.ngo_requests to authenticated;
grant select, insert on public.worker_hotel_links, public.donations to authenticated;
grant select, insert, update, delete on public.worker_locations to authenticated;

insert into storage.buckets(id, name, public, file_size_limit, allowed_mime_types) values
  ('profile-images','profile-images',false,5242880,array['image/jpeg','image/png','image/webp']),
  ('hotel-images','hotel-images',false,5242880,array['image/jpeg','image/png','image/webp']),
  ('ngo-images','ngo-images',false,5242880,array['image/jpeg','image/png','image/webp'])
on conflict (id) do update set public=excluded.public, file_size_limit=excluded.file_size_limit, allowed_mime_types=excluded.allowed_mime_types;

create policy profile_images_owner_access on storage.objects for all to authenticated
using (bucket_id='profile-images' and (storage.foldername(name))[1]=(select auth.uid())::text)
with check (bucket_id='profile-images' and (storage.foldername(name))[1]=(select auth.uid())::text);
create policy hotel_images_owner_access on storage.objects for all to authenticated
using (bucket_id='hotel-images' and exists(select 1 from public.hotels h where h.id::text=(storage.foldername(name))[1] and h.owner_id=(select auth.uid())))
with check (bucket_id='hotel-images' and exists(select 1 from public.hotels h where h.id::text=(storage.foldername(name))[1] and h.owner_id=(select auth.uid())));
create policy ngo_images_owner_access on storage.objects for all to authenticated
using (bucket_id='ngo-images' and exists(select 1 from public.ngos n where n.id::text=(storage.foldername(name))[1] and n.user_id=(select auth.uid())))
with check (bucket_id='ngo-images' and exists(select 1 from public.ngos n where n.id::text=(storage.foldername(name))[1] and n.user_id=(select auth.uid())));
create policy hotel_images_authenticated_read on storage.objects for select to authenticated
using (bucket_id='hotel-images');
create policy ngo_images_authenticated_read on storage.objects for select to authenticated
using (bucket_id='ngo-images');

alter publication supabase_realtime add table public.worker_hotel_links, public.donations, public.worker_locations, public.ngo_requests;

commit;
