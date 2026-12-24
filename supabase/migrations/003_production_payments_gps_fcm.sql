-- ============================================================================
-- Acámbaro Go — Migration 003: Payments, Boost Packages, Live Rider GPS, FCM & Account Deletion
-- Run in Supabase Dashboard -> SQL Editor -> Run (after 001 and 002)
-- ============================================================================

-- 1. Extend profiles with FCM token, business sound preference & soft-delete marker
alter table public.profiles
    add column if not exists fcm_token text,
    add column if not exists notifications_sound_enabled boolean not null default true,
    add column if not exists deleted_at timestamptz;

create index if not exists idx_profiles_role_fcm on public.profiles(role) where fcm_token is not null;

-- 2. Extend orders with payment tracking & coordinates
alter table public.orders
    add column if not exists payment_status text not null default 'PENDIENTE'
        check (payment_status in ('PENDIENTE', 'PAGADO', 'FALLIDO', 'REEMBOLSADO')),
    add column if not exists payment_id uuid,
    add column if not exists pickup_lat double precision,
    add column if not exists pickup_lng double precision,
    add column if not exists dropoff_lat double precision,
    add column if not exists dropoff_lng double precision;

-- Allow TARJETA payment method in orders
alter table public.orders drop constraint if exists orders_payment_method_check;
alter table public.orders add constraint orders_payment_method_check
    check (payment_method in ('EFECTIVO', 'SPEI', 'TARJETA'));

-- 3. Boost / Membership packages for businesses (authoritative server-side pricing)
create table if not exists public.boost_packages (
    id text primary key,
    name text not null,
    description text not null default '',
    duration_days integer not null check (duration_days > 0),
    price_mxn numeric(10,2) not null check (price_mxn > 0),
    is_active boolean not null default true
);

insert into public.boost_packages (id, name, description, duration_days, price_mxn) values
    ('impulso_semanal', 'Impulso Local (7 días)', 'Prioridad en Inicio y etiqueta destacado durante 7 días', 7, 99.00),
    ('impulso_mensual', 'Membresía Socio Go (30 días)', 'Posicionamiento preferente + soporte prioritario + estadísticas', 30, 299.00)
on conflict (id) do nothing;

alter table public.boost_packages enable row level security;
drop policy if exists "boost_packages_select_all" on public.boost_packages;
create policy "boost_packages_select_all" on public.boost_packages
    for select to authenticated, anon using (is_active = true);

-- 4. Business subscriptions / boost activation history
create table if not exists public.business_subscriptions (
    id uuid primary key default gen_random_uuid(),
    business_id text not null references public.businesses(id) on delete cascade,
    package_id text not null references public.boost_packages(id),
    active_until timestamptz not null,
    payment_id uuid,
    created_at timestamptz not null default now()
);

alter table public.business_subscriptions enable row level security;
drop policy if exists "biz_subs_select_owner" on public.business_subscriptions;
create policy "biz_subs_select_owner" on public.business_subscriptions
    for select to authenticated
    using (exists (
        select 1 from public.businesses b
        where b.id = business_subscriptions.business_id and b.owner_id = auth.uid()
    ));

-- 5. Payments table (Mercado Pago / Stripe — strictly mutated by webhook Edge Function)
create table if not exists public.payments (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null references public.profiles(id) on delete cascade,
    target_type text not null check (target_type in ('ORDER', 'GO_PLUS_MENSUAL', 'GO_PLUS_ANUAL', 'BOOST_PACKAGE')),
    target_id text not null,
    provider text not null check (provider in ('mercadopago', 'stripe')),
    provider_ref text,
    checkout_url text,
    amount_mxn numeric(10,2) not null check (amount_mxn > 0),
    currency text not null default 'MXN',
    status text not null default 'pending' check (status in ('pending', 'paid', 'failed', 'refunded')),
    created_at timestamptz not null default now(),
    paid_at timestamptz
);

create index if not exists idx_payments_user on public.payments(user_id, created_at desc);
create index if not exists idx_payments_provider_ref on public.payments(provider, provider_ref);

alter table public.payments enable row level security;
drop policy if exists "payments_select_own" on public.payments;
create policy "payments_select_own" on public.payments
    for select to authenticated
    using (user_id = auth.uid());

-- 6. Server-side atomic activation RPC (ONLY callable by service_role / webhook Edge Function)
create or replace function public.confirm_payment_activation(
    p_payment_id uuid,
    p_provider_ref text
)
returns jsonb
language plpgsql
security definer
set search_path = public
as $$
declare
    v_pay record;
    v_pkg record;
    v_interval interval;
begin
    select * into v_pay from public.payments where id = p_payment_id for update;
    if not found then
        raise exception 'PAYMENT_NOT_FOUND';
    end if;

    -- Idempotency check
    if v_pay.status = 'paid' then
        return jsonb_build_object('status', 'already_paid', 'payment_id', p_payment_id);
    end if;

    update public.payments
    set status = 'paid',
        provider_ref = coalesce(p_provider_ref, provider_ref),
        paid_at = now()
    where id = p_payment_id;

    if v_pay.target_type = 'ORDER' then
        update public.orders
        set payment_status = 'PAGADO',
            payment_id = p_payment_id,
            updated_at = now()
        where id = v_pay.target_id and customer_id = v_pay.user_id;

    elsif v_pay.target_type in ('GO_PLUS_MENSUAL', 'GO_PLUS_ANUAL') then
        v_interval := case when v_pay.target_type = 'GO_PLUS_ANUAL' then interval '365 days' else interval '30 days' end;
        insert into public.go_plus_subscriptions (
            user_id, is_active, plan, payment_method, free_deliveries_total,
            free_deliveries_remaining, week_reset_at, renewal_date, updated_at
        ) values (
            v_pay.user_id, true,
            case when v_pay.target_type = 'GO_PLUS_ANUAL' then 'anual' else 'mensual' end,
            upper(v_pay.provider), 4, 4, now() + interval '7 days', now() + v_interval, now()
        )
        on conflict (user_id) do update set
            is_active = true,
            plan = excluded.plan,
            payment_method = excluded.payment_method,
            free_deliveries_remaining = case
                when not go_plus_subscriptions.is_active or go_plus_subscriptions.week_reset_at <= now()
                then 4 else go_plus_subscriptions.free_deliveries_remaining
            end,
            renewal_date = now() + v_interval,
            updated_at = now();

    elsif v_pay.target_type = 'BOOST_PACKAGE' then
        select * into v_pkg from public.boost_packages where id = v_pay.target_id;
        if found then
            insert into public.business_subscriptions (business_id, package_id, active_until, payment_id)
            select b.id, v_pkg.id, now() + make_interval(days => v_pkg.duration_days), p_payment_id
            from public.businesses b
            where b.owner_id = v_pay.user_id
            limit 1;

            update public.businesses
            set is_boosted = true, updated_at = now()
            where owner_id = v_pay.user_id;
        end if;
    end if;

    return jsonb_build_object('status', 'activated', 'payment_id', p_payment_id, 'target_type', v_pay.target_type);
end;
$$;

revoke execute on function public.confirm_payment_activation(uuid, text) from public, anon, authenticated;

-- 7. Live rider/driver GPS coordinates table
create table if not exists public.rider_locations (
    rider_id uuid primary key references public.profiles(id) on delete cascade,
    active_order_id text references public.orders(id) on delete set null,
    lat double precision not null check (lat between -90 and 90),
    lng double precision not null check (lng between -180 and 180),
    heading real not null default 0,
    is_online boolean not null default true,
    updated_at timestamptz not null default now()
);

alter table public.rider_locations enable row level security;

drop policy if exists "rider_locations_upsert_own" on public.rider_locations;
create policy "rider_locations_upsert_own" on public.rider_locations
    for all to authenticated
    using (rider_id = auth.uid() and public.current_user_role() = 'repartidor')
    with check (rider_id = auth.uid() and public.current_user_role() = 'repartidor');

drop policy if exists "rider_locations_select_order_parties" on public.rider_locations;
create policy "rider_locations_select_order_parties" on public.rider_locations
    for select to authenticated
    using (
        rider_id = auth.uid()
        or exists (
            select 1 from public.orders o
            where o.rider_id = rider_locations.rider_id
              and o.status in ('REPARTIDOR', 'EN_CAMINO')
              and (
                  o.customer_id = auth.uid()
                  or exists (
                      select 1 from public.businesses b
                      where b.id = o.business_id and b.owner_id = auth.uid()
                  )
              )
        )
    );

grant select on table public.rider_locations to authenticated;
alter table public.rider_locations replica identity full;

do $$
begin
    if not exists (
        select 1 from pg_publication_tables
        where pubname = 'supabase_realtime' and schemaname = 'public' and tablename = 'rider_locations'
    ) then
        alter publication supabase_realtime add table public.rider_locations;
    end if;
end $$;
