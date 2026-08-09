begin;

create type public.worker_assignment_status as enum ('pending', 'accepted');

alter table public.donations
  drop constraint donation_state_consistent,
  add column assignment_status public.worker_assignment_status,
  add column assignment_accepted_at timestamptz,
  add column receipt_confirmed_at timestamptz,
  add column receipt_confirmed_by uuid references public.users(id);

update public.donations
set assignment_status = case when status in ('assigned','in_transit','delivered') then 'accepted'::public.worker_assignment_status else null end,
    assignment_accepted_at = case when status in ('assigned','in_transit','delivered') then assigned_at else null end;

alter table public.donations add constraint donation_state_consistent check (
  (status = 'pending' and accepted_at is null and assigned_at is null and worker_id is null and assignment_status is null and assignment_accepted_at is null and picked_up_at is null and delivered_at is null and cancelled_at is null and receipt_confirmed_at is null and receipt_confirmed_by is null) or
  (status = 'accepted' and accepted_at is not null and assigned_at is null and worker_id is null and assignment_status is null and assignment_accepted_at is null and picked_up_at is null and delivered_at is null and cancelled_at is null and receipt_confirmed_at is null and receipt_confirmed_by is null) or
  (status = 'assigned' and accepted_at is not null and assigned_at is not null and worker_id is not null and assignment_status is not null and picked_up_at is null and delivered_at is null and cancelled_at is null and receipt_confirmed_at is null and receipt_confirmed_by is null and ((assignment_status = 'pending' and assignment_accepted_at is null) or (assignment_status = 'accepted' and assignment_accepted_at is not null))) or
  (status = 'in_transit' and accepted_at is not null and assigned_at is not null and worker_id is not null and assignment_status = 'accepted' and assignment_accepted_at is not null and picked_up_at is not null and delivered_at is null and cancelled_at is null and receipt_confirmed_at is null and receipt_confirmed_by is null) or
  (status = 'delivered' and accepted_at is not null and assigned_at is not null and worker_id is not null and assignment_status = 'accepted' and assignment_accepted_at is not null and picked_up_at is not null and delivered_at is not null and cancelled_at is null and ((receipt_confirmed_at is null and receipt_confirmed_by is null) or (receipt_confirmed_at is not null and receipt_confirmed_by is not null))) or
  (status = 'cancelled' and cancelled_at is not null and delivered_at is null and receipt_confirmed_at is null and receipt_confirmed_by is null)
);

create or replace function public.handle_new_auth_user()
returns trigger
language plpgsql security definer set search_path = '' as $$$
declare
  profile_role public.user_role;
  profile_status public.account_status;
  created_hotel_id uuid;
  created_ngo_id uuid;
  selected_hotel_id uuid;
  metadata jsonb := coalesce(new.raw_user_meta_data, '{}'::jsonb);
begin
  if metadata->>'role' not in ('hotel_owner', 'worker', 'ngo') then
    raise exception using errcode = '22023', message = 'invalid_registration_role';
  end if;
  profile_role := (metadata->>'role')::public.user_role;
  profile_status := case when profile_role = 'worker' then 'pending'::public.account_status else 'active'::public.account_status end;

  insert into public.users(id, name, email, phone, role, photo_url, status)
  values (
    new.id,
    nullif(btrim(metadata->>'name'), ''),
    lower(new.email),
    nullif(btrim(metadata->>'phone'), ''),
    profile_role,
    nullif(metadata->>'photo_url', ''),
    profile_status
  );

  if profile_role = 'hotel_owner' then
    insert into public.hotels(owner_id, name, description, address, latitude, longitude, photo_url, food_type, capacity, phone)
    values (
      new.id,
      nullif(btrim(metadata->>'organisation_name'), ''),
      nullif(btrim(metadata->>'description'), ''),
      nullif(btrim(metadata->>'address'), ''),
      (metadata->>'latitude')::double precision,
      (metadata->>'longitude')::double precision,
      nullif(metadata->>'organisation_photo_url', ''),
      coalesce(nullif(metadata->>'food_type', ''), 'both')::public.food_type,
      nullif(btrim(metadata->>'capacity'), ''),
      coalesce(nullif(btrim(metadata->>'organisation_phone'), ''), nullif(btrim(metadata->>'phone'), ''))
    ) returning id into created_hotel_id;
  elsif profile_role = 'ngo' then
    insert into public.ngos(user_id, name, description, address, latitude, longitude, photo_url, food_type_needed, people_served, operating_hours, phone)
    values (
      new.id,
      nullif(btrim(metadata->>'organisation_name'), ''),
      nullif(btrim(metadata->>'description'), ''),
      nullif(btrim(metadata->>'address'), ''),
      (metadata->>'latitude')::double precision,
      (metadata->>'longitude')::double precision,
      nullif(metadata->>'organisation_photo_url', ''),
      coalesce(nullif(metadata->>'food_type', ''), 'both')::public.food_type,
      (metadata->>'people_served')::integer,
      nullif(btrim(metadata->>'operating_hours'), ''),
      coalesce(nullif(btrim(metadata->>'organisation_phone'), ''), nullif(btrim(metadata->>'phone'), ''))
    ) returning id into created_ngo_id;
  else
    selected_hotel_id := (metadata->>'selected_hotel_id')::uuid;
    if not exists(select 1 from public.hotels where id = selected_hotel_id) then
      raise exception using errcode = 'P0002', message = 'hotel_not_found';
    end if;
    insert into public.worker_hotel_links(worker_id, hotel_id) values (new.id, selected_hotel_id);
  end if;

  return new;
exception
  when not_null_violation or check_violation or invalid_text_representation then
    raise exception using errcode = '22023', message = 'invalid_registration_profile';
end;
$$;

create trigger on_auth_user_created
  after insert on auth.users
  for each row execute function public.handle_new_auth_user();

create or replace function public.respond_to_worker_assignment(donation_id uuid, accept_assignment boolean)
returns public.donations
language plpgsql security definer set search_path = '' as $$$
declare result public.donations;
begin
  select * into result from public.donations where id = donation_id for update;
  if result.id is null then
    raise exception using errcode = 'P0002', message = 'donation_not_found';
  end if;
  if result.worker_id is distinct from auth.uid() or result.status <> 'assigned' or result.assignment_status <> 'pending' then
    raise exception using errcode = '42501', message = 'assignment_not_actionable';
  end if;

  if accept_assignment then
    update public.donations
      set assignment_status = 'accepted', assignment_accepted_at = now()
      where id = donation_id returning * into result;
  else
    update public.donations
      set status = 'accepted', worker_id = null, assigned_at = null, assignment_status = null, assignment_accepted_at = null
      where id = donation_id returning * into result;
  end if;
  return result;
end;
$$;

create or replace function public.confirm_donation_receipt(donation_id uuid)
returns public.donations
language plpgsql security definer set search_path = '' as $$$
declare result public.donations;
begin
  select * into result from public.donations where id = donation_id for update;
  if result.id is null then
    raise exception using errcode = 'P0002', message = 'donation_not_found';
  end if;
  if result.status <> 'delivered' or not exists(
    select 1 from public.ngos where id = result.ngo_id and user_id = auth.uid()
  ) then
    raise exception using errcode = '42501', message = 'receipt_not_confirmable';
  end if;
  if result.receipt_confirmed_at is not null then
    raise exception using errcode = '23505', message = 'receipt_already_confirmed';
  end if;
  update public.donations
    set receipt_confirmed_at = now(), receipt_confirmed_by = auth.uid()
    where id = donation_id returning * into result;
  return result;
end;
$$;

create or replace function public.transition_donation_status(
  donation_id uuid,
  next_status public.donation_status,
  assigned_worker_id uuid default null
)
returns public.donations
language plpgsql security definer set search_path = '' as $$$
declare current_row public.donations;
declare owns_hotel boolean;
declare owns_ngo boolean;
begin
  if auth.uid() is null then raise exception using errcode = '28000', message = 'authentication_required'; end if;
  select * into current_row from public.donations d where d.id = donation_id for update;
  if current_row.id is null then raise exception using errcode = 'P0002', message = 'donation_not_found'; end if;
  owns_hotel := exists(select 1 from public.hotels where id = current_row.hotel_id and owner_id = auth.uid());
  owns_ngo := exists(select 1 from public.ngos where id = current_row.ngo_id and user_id = auth.uid());

  if current_row.status = 'pending' and next_status = 'accepted' and owns_ngo then
    update public.donations set status='accepted', accepted_at=now() where id=donation_id returning * into current_row;
  elsif current_row.status = 'accepted' and next_status = 'assigned' and owns_hotel
    and assigned_worker_id is not null
    and exists(
      select 1 from public.worker_hotel_links l join public.users u on u.id=l.worker_id
      where l.worker_id=assigned_worker_id and l.hotel_id=current_row.hotel_id and l.status='approved' and u.status='active'
    ) then
    update public.donations set status='assigned', worker_id=assigned_worker_id, assigned_at=now(), assignment_status='pending', assignment_accepted_at=null where id=donation_id returning * into current_row;
  elsif current_row.status = 'assigned' and next_status = 'in_transit' and current_row.worker_id = auth.uid() and current_row.assignment_status = 'accepted' then
    update public.donations set status='in_transit', picked_up_at=now() where id=donation_id returning * into current_row;
  elsif current_row.status = 'in_transit' and next_status = 'delivered' and current_row.worker_id = auth.uid() then
    update public.donations set status='delivered', delivered_at=now() where id=donation_id returning * into current_row;
    delete from public.worker_locations where worker_locations.donation_id = transition_donation_status.donation_id;
  elsif current_row.status = 'pending' and next_status = 'cancelled' and (owns_hotel or owns_ngo) then
    update public.donations set status='cancelled', cancelled_at=now() where id=donation_id returning * into current_row;
  elsif current_row.status = 'accepted' and next_status = 'cancelled' and owns_hotel then
    update public.donations set status='cancelled', cancelled_at=now() where id=donation_id returning * into current_row;
  elsif current_row.status = 'assigned' and next_status = 'cancelled' and owns_hotel then
    update public.donations set status='cancelled', cancelled_at=now() where id=donation_id returning * into current_row;
    delete from public.worker_locations where worker_locations.donation_id = transition_donation_status.donation_id;
  else
    raise exception using errcode = '22023', message = 'invalid_or_unauthorized_transition';
  end if;
  return current_row;
end;
$$;

create or replace function public.registration_hotels()
returns table (id uuid, name text, address text)
language sql stable security definer set search_path = '' as $$
  select h.id, h.name, h.address from public.hotels h order by h.name asc limit 100;
$$;

revoke all on function public.registration_hotels() from public;
grant execute on function public.registration_hotels() to anon, authenticated;
revoke all on function public.respond_to_worker_assignment(uuid, boolean) from public, anon;
grant execute on function public.respond_to_worker_assignment(uuid, boolean) to authenticated;
revoke all on function public.confirm_donation_receipt(uuid) from public, anon;
grant execute on function public.confirm_donation_receipt(uuid) to authenticated;

create policy users_read_linked_workers on public.users for select to authenticated using (
  role = 'worker' and exists (
    select 1 from public.worker_hotel_links l
    join public.hotels h on h.id = l.hotel_id
    where l.worker_id = users.id and h.owner_id = auth.uid()
  )
);
commit;
