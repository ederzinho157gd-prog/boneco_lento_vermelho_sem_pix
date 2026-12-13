create table if not exists public.license_admins (
  user_id uuid primary key references auth.users(id) on delete cascade,
  created_at timestamptz not null default now()
);

create table if not exists public.licenses (
  id uuid primary key default gen_random_uuid(),
  key_hash text not null unique,
  customer_name text not null default '',
  duration_days integer not null check (duration_days between 1 and 3650),
  created_at timestamptz not null default now(),
  activated_at timestamptz,
  activated_device_hash text,
  expires_at timestamptz,
  last_validated_at timestamptz,
  revoked_at timestamptz,
  constraint license_activation_pair check (
    (activated_at is null and activated_device_hash is null and expires_at is null)
    or (activated_at is not null and activated_device_hash is not null and expires_at is not null)
  )
);

alter table public.license_admins enable row level security;
alter table public.licenses enable row level security;

create or replace function public.activate_license(p_key_hash text, p_device_hash text)
returns table (valid boolean, reason text, valid_until timestamptz, customer_name text)
language plpgsql
security definer
set search_path = public
as $$
declare
  license_row public.licenses%rowtype;
begin
  update public.licenses as l
     set activated_at = coalesce(l.activated_at, now()),
         activated_device_hash = coalesce(l.activated_device_hash, p_device_hash),
         expires_at = coalesce(l.expires_at, now() + make_interval(days => l.duration_days)),
         last_validated_at = now()
   where l.key_hash = p_key_hash
     and l.revoked_at is null
     and (l.activated_device_hash is null or l.activated_device_hash = p_device_hash)
     and (l.expires_at is null or l.expires_at > now())
  returning l.* into license_row;

  if found then
    return query select true, 'ok'::text, license_row.expires_at, license_row.customer_name;
    return;
  end if;

  select * into license_row from public.licenses l where l.key_hash = p_key_hash;
  if not found then
    return query select false, 'invalid_key'::text, null::timestamptz, null::text;
  elsif license_row.revoked_at is not null then
    return query select false, 'revoked'::text, license_row.expires_at, license_row.customer_name;
  elsif license_row.expires_at is not null and license_row.expires_at <= now() then
    return query select false, 'expired'::text, license_row.expires_at, license_row.customer_name;
  elsif license_row.activated_device_hash is not null and license_row.activated_device_hash <> p_device_hash then
    return query select false, 'already_used'::text, license_row.expires_at, license_row.customer_name;
  else
    return query select false, 'invalid_key'::text, null::timestamptz, null::text;
  end if;
end;
$$;

revoke all on function public.activate_license(text, text) from public, anon, authenticated;
grant execute on function public.activate_license(text, text) to service_role;
