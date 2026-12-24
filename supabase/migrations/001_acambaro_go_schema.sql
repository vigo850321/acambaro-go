-- ============================================================================
-- Acámbaro Go — Supabase Postgres Schema, RLS Policies, RPCs, Realtime & Storage
-- Apply in Supabase SQL Editor (Dashboard -> SQL Editor -> Run)
-- ============================================================================

create extension if not exists "pgcrypto";

-- ----------------------------------------------------------------------------
-- 1. PROFILES (linked to auth.users)
-- ----------------------------------------------------------------------------
create table if not exists public.profiles (
    id uuid primary key references auth.users(id) on delete cascade,
    role text not null default 'cliente' check (role in ('cliente', 'local', 'repartidor')),
    full_name text not null default '',
    phone text not null default '',
    emergency_contact text not null default '',
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

create or replace function public.handle_new_user()
returns trigger
language plpgsql
security definer
set search_path = public
as $$
begin
    insert into public.profiles (id, role, full_name, phone)
    values (
        new.id,
        coalesce(
            case when new.raw_user_meta_data ->> 'role' in ('cliente', 'local', 'repartidor')
                 then new.raw_user_meta_data ->> 'role'
                 else 'cliente'
            end,
            'cliente'
        ),
        coalesce(new.raw_user_meta_data ->> 'full_name', new.raw_user_meta_data ->> 'name', ''),
        coalesce(new.phone, '')
    )
    on conflict (id) do nothing;
    return new;
end;
$$;

drop trigger if exists on_auth_user_created on auth.users;
create trigger on_auth_user_created
    after insert on auth.users
    for each row execute function public.handle_new_user();

create or replace function public.current_user_role()
returns text
language sql
stable
security definer
set search_path = public
as $$
    select role from public.profiles where id = auth.uid();
$$;

-- ----------------------------------------------------------------------------
-- 2. BUSINESSES & MENU ITEMS
-- ----------------------------------------------------------------------------
create table if not exists public.businesses (
    id text primary key,
    owner_id uuid references public.profiles(id) on delete set null,
    name text not null,
    category_key text not null check (category_key in ('antojitos', 'panaderia', 'abarrotes', 'farmacia', 'comida')),
    address text not null,
    description text not null default '',
    rating numeric(3,2) not null default 5.00 check (rating between 0 and 5),
    review_count integer not null default 0 check (review_count >= 0),
    hours_label text not null default '',
    kitchen_note text not null default '',
    eta_label text not null default '20–30 min',
    zone_label text not null default 'Envío Zona 1: $25 MXN',
    zone_fee numeric(10,2) not null default 25.00 check (zone_fee >= 0),
    min_order numeric(10,2) not null default 60.00 check (min_order >= 0),
    image_url text not null default '',
    is_boosted boolean not null default false,
    is_open boolean not null default true,
    paused_until timestamptz,
    kitchen_load text not null default 'normal' check (kitchen_load in ('normal', 'lleno', 'saturado')),
    search_keywords text not null default '',
    updated_at timestamptz not null default now()
);

create index if not exists idx_businesses_owner on public.businesses(owner_id);
create index if not exists idx_businesses_category on public.businesses(category_key);

create table if not exists public.menu_items (
    id text primary key,
    business_id text not null references public.businesses(id) on delete cascade,
    name text not null,
    description text not null default '',
    short_note text not null default '',
    category text not null default 'Tacos y Antojitos',
    prep_time text not null default '10–15 min',
    price numeric(10,2) not null check (price >= 0),
    image_url text not null default '',
    available boolean not null default true,
    featured boolean not null default false,
    featured_label text not null default 'Destacado',
    updated_at timestamptz not null default now()
);

create index if not exists idx_menu_items_business on public.menu_items(business_id);

-- ----------------------------------------------------------------------------
-- 3. COUPONS (Rasca y Gana) & GO PLUS SUBSCRIPTIONS
-- ----------------------------------------------------------------------------
create table if not exists public.coupons (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null references public.profiles(id) on delete cascade,
    code text not null,
    title text not null,
    subtitle text not null default '',
    discount_amount numeric(10,2) not null check (discount_amount > 0),
    min_order numeric(10,2) not null default 0 check (min_order >= 0),
    applies_to_shipping boolean not null default false,
    allowed_zone integer check (allowed_zone is null or allowed_zone between 1 and 3),
    required_business_id text references public.businesses(id) on delete set null,
    is_bakery boolean not null default false,
    used boolean not null default false,
    used_order_id text,
    source text not null default 'scratch',
    expires_at timestamptz not null default (now() + interval '30 days'),
    created_at timestamptz not null default now()
);

create index if not exists idx_coupons_user on public.coupons(user_id, used);

create table if not exists public.go_plus_subscriptions (
    user_id uuid primary key references public.profiles(id) on delete cascade,
    is_active boolean not null default false,
    plan text not null default 'mensual' check (plan in ('mensual', 'anual')),
    payment_method text not null default 'SPEI',
    free_deliveries_total integer not null default 4 check (free_deliveries_total = 4),
    free_deliveries_remaining integer not null default 4 check (free_deliveries_remaining between 0 and 4),
    monthly_savings numeric(10,2) not null default 0 check (monthly_savings >= 0),
    week_reset_at timestamptz not null default (now() + interval '7 days'),
    renewal_date timestamptz not null default (now() + interval '30 days'),
    updated_at timestamptz not null default now()
);

-- ----------------------------------------------------------------------------
-- 4. ORDERS & ORDER ITEMS
-- ----------------------------------------------------------------------------
create table if not exists public.orders (
    id text primary key,
    customer_id uuid not null references public.profiles(id) on delete restrict,
    business_id text references public.businesses(id) on delete set null,
    rider_id uuid references public.profiles(id) on delete set null,
    service_type text not null check (service_type in ('ORDER', 'MANDADO', 'MOTOTAXI')),
    status text not null default 'RECIBIDO' check (
        status in (
            'RECIBIDO',
            'PREPARANDO',
            'LISTO',
            'BUSCANDO_REPARTIDOR',
            'REPARTIDOR',
            'EN_CAMINO',
            'ENTREGADO',
            'COMPLETADO',
            'CANCELADO'
        )
    ),
    delivery_zone integer not null default 1 check (delivery_zone between 1 and 3),
    pickup_address text not null default '',
    dropoff_address text not null default '',
    items_summary text not null default '',
    notes text not null default '',
    payment_method text not null default 'EFECTIVO' check (payment_method in ('EFECTIVO', 'SPEI')),
    subtotal numeric(10,2) not null default 0 check (subtotal >= 0),
    delivery_fee numeric(10,2) not null default 0 check (delivery_fee >= 0),
    service_fee numeric(10,2) not null default 0 check (service_fee >= 0),
    discount_amount numeric(10,2) not null default 0 check (discount_amount >= 0),
    total numeric(10,2) not null default 0 check (total >= 0),
    coupon_id uuid references public.coupons(id) on delete set null,
    delivery_pin text not null check (delivery_pin ~ '^[0-9]{4}$'),
    evidence_image_url text,
    delivery_note text not null default '',
    prep_minutes integer not null default 15 check (prep_minutes between 5 and 120),
    rating integer check (rating is null or rating between 1 and 5),
    tip_amount numeric(10,2) not null default 0 check (tip_amount >= 0),
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

create index if not exists idx_orders_customer on public.orders(customer_id, created_at desc);
create index if not exists idx_orders_business on public.orders(business_id, status);
create index if not exists idx_orders_rider on public.orders(rider_id, status);
create index if not exists idx_orders_open_offers on public.orders(status) where rider_id is null;

create table if not exists public.order_items (
    id uuid primary key default gen_random_uuid(),
    order_id text not null references public.orders(id) on delete cascade,
    menu_item_id text references public.menu_items(id) on delete set null,
    name text not null,
    unit_price numeric(10,2) not null check (unit_price >= 0),
    quantity integer not null check (quantity > 0)
);

create index if not exists idx_order_items_order on public.order_items(order_id);

-- ----------------------------------------------------------------------------
-- 5. UPDATED_AT TRIGGER
-- ----------------------------------------------------------------------------
create or replace function public.touch_updated_at()
returns trigger
language plpgsql
as $$
begin
    new.updated_at = now();
    return new;
end;
$$;

drop trigger if exists trg_profiles_updated on public.profiles;
create trigger trg_profiles_updated before update on public.profiles
    for each row execute function public.touch_updated_at();

drop trigger if exists trg_businesses_updated on public.businesses;
create trigger trg_businesses_updated before update on public.businesses
    for each row execute function public.touch_updated_at();

drop trigger if exists trg_menu_items_updated on public.menu_items;
create trigger trg_menu_items_updated before update on public.menu_items
    for each row execute function public.touch_updated_at();

drop trigger if exists trg_orders_updated on public.orders;
create trigger trg_orders_updated before update on public.orders
    for each row execute function public.touch_updated_at();

-- ----------------------------------------------------------------------------
-- 6. ROW LEVEL SECURITY (RLS)
-- ----------------------------------------------------------------------------
alter table public.profiles enable row level security;
alter table public.businesses enable row level security;
alter table public.menu_items enable row level security;
alter table public.coupons enable row level security;
alter table public.go_plus_subscriptions enable row level security;
alter table public.orders enable row level security;
alter table public.order_items enable row level security;

-- profiles: users read/update only their own row (role escalation blocked)
drop policy if exists "profiles_select_own" on public.profiles;
create policy "profiles_select_own" on public.profiles
    for select to authenticated
    using (id = auth.uid());

drop policy if exists "profiles_update_own" on public.profiles;
create policy "profiles_update_own" on public.profiles
    for update to authenticated
    using (id = auth.uid())
    with check (id = auth.uid() and role = (select p.role from public.profiles p where p.id = auth.uid()));

-- businesses: public catalog read; owner edits only their business
drop policy if exists "businesses_select_all" on public.businesses;
create policy "businesses_select_all" on public.businesses
    for select to authenticated, anon
    using (true);

drop policy if exists "businesses_update_owner" on public.businesses;
create policy "businesses_update_owner" on public.businesses
    for update to authenticated
    using (owner_id = auth.uid() and public.current_user_role() = 'local')
    with check (owner_id = auth.uid() and public.current_user_role() = 'local');

-- menu_items: public read; owner manages only items of their business
drop policy if exists "menu_items_select_all" on public.menu_items;
create policy "menu_items_select_all" on public.menu_items
    for select to authenticated, anon
    using (true);

drop policy if exists "menu_items_manage_owner" on public.menu_items;
create policy "menu_items_manage_owner" on public.menu_items
    for all to authenticated
    using (
        exists (
            select 1 from public.businesses b
            where b.id = menu_items.business_id
              and b.owner_id = auth.uid()
              and public.current_user_role() = 'local'
        )
    )
    with check (
        exists (
            select 1 from public.businesses b
            where b.id = menu_items.business_id
              and b.owner_id = auth.uid()
              and public.current_user_role() = 'local'
        )
    );

-- coupons: strictly per user; mutations only via SECURITY DEFINER RPCs
drop policy if exists "coupons_select_own" on public.coupons;
create policy "coupons_select_own" on public.coupons
    for select to authenticated
    using (user_id = auth.uid());

-- go_plus_subscriptions: strictly per user; mutations via RPC
drop policy if exists "go_plus_select_own" on public.go_plus_subscriptions;
create policy "go_plus_select_own" on public.go_plus_subscriptions
    for select to authenticated
    using (user_id = auth.uid());

-- orders:
--  * cliente sees only their own orders (creates via RPC)
--  * local sees/updates only orders assigned to their owned business
--  * repartidor sees open unassigned offers AND their own assigned orders
drop policy if exists "orders_select_cliente" on public.orders;
create policy "orders_select_cliente" on public.orders
    for select to authenticated
    using (customer_id = auth.uid());

drop policy if exists "orders_select_local" on public.orders;
create policy "orders_select_local" on public.orders
    for select to authenticated
    using (
        public.current_user_role() = 'local'
        and exists (
            select 1 from public.businesses b
            where b.id = orders.business_id and b.owner_id = auth.uid()
        )
    );

drop policy if exists "orders_update_local" on public.orders;
create policy "orders_update_local" on public.orders
    for update to authenticated
    using (
        public.current_user_role() = 'local'
        and exists (
            select 1 from public.businesses b
            where b.id = orders.business_id and b.owner_id = auth.uid()
        )
    )
    with check (
        status in ('RECIBIDO', 'PREPARANDO', 'LISTO', 'REPARTIDOR', 'EN_CAMINO', 'CANCELADO')
    );

drop policy if exists "orders_select_rider" on public.orders;
create policy "orders_select_rider" on public.orders
    for select to authenticated
    using (
        public.current_user_role() = 'repartidor'
        and (
            rider_id = auth.uid()
            or (rider_id is null and status in ('PREPARANDO', 'LISTO', 'BUSCANDO_REPARTIDOR'))
        )
    );

drop policy if exists "orders_update_customer_review" on public.orders;
create policy "orders_update_customer_review" on public.orders
    for update to authenticated
    using (customer_id = auth.uid() and status in ('ENTREGADO', 'COMPLETADO'))
    with check (
        customer_id = auth.uid()
        and status in ('ENTREGADO', 'COMPLETADO')
        and (rating is null or rating between 1 and 5)
    );

-- order_items: inherits visibility from orders
drop policy if exists "order_items_select" on public.order_items;
create policy "order_items_select" on public.order_items
    for select to authenticated
    using (
        exists (select 1 from public.orders o where o.id = order_items.order_id)
    );

-- ----------------------------------------------------------------------------
-- 7. CRITICAL BUSINESS LOGIC RPCs (atomic server-side validation)
-- ----------------------------------------------------------------------------

-- 7.1 Place food order: validates prices, coupon, Go Plus cap (4/week, >= $120, Zone != 3), generates 4-digit PIN
create or replace function public.place_food_order(
    p_business_id text,
    p_items jsonb, -- array of { "menu_item_id": "...", "quantity": 2 }
    p_delivery_zone integer,
    p_dropoff_address text,
    p_payment_method text,
    p_notes text default '',
    p_coupon_id uuid default null
)
returns jsonb
language plpgsql
security definer
set search_path = public
as $$
declare
    v_user_id uuid := auth.uid();
    v_biz record;
    v_item jsonb;
    v_menu record;
    v_qty integer;
    v_subtotal numeric(10,2) := 0;
    v_shipping_base numeric(10,2);
    v_shipping_fee numeric(10,2);
    v_service_fee numeric(10,2) := 5.00;
    v_coupon_shipping_discount numeric(10,2) := 0;
    v_coupon_subtotal_discount numeric(10,2) := 0;
    v_used_coupon_id uuid := null;
    v_used_go_plus_free boolean := false;
    v_total numeric(10,2);
    v_pin text;
    v_order_id text;
    v_summary text := '';
    v_go_plus record;
    v_coupon record;
    v_items_list jsonb := '[]'::jsonb;
begin
    if v_user_id is null then
        raise exception 'UNAUTHENTICATED';
    end if;

    if p_delivery_zone not between 1 and 3 then
        raise exception 'INVALID_ZONE';
    end if;

    if p_payment_method not in ('EFECTIVO', 'SPEI', 'TARJETA') then
        raise exception 'INVALID_PAYMENT_METHOD';
    end if;

    if p_items is null or jsonb_typeof(p_items) <> 'array' or jsonb_array_length(p_items) = 0 then
        raise exception 'EMPTY_CART';
    end if;

    select * into v_biz from public.businesses where id = p_business_id;
    if not found then
        raise exception 'BUSINESS_NOT_FOUND';
    end if;

    if not v_biz.is_open or (v_biz.paused_until is not null and v_biz.paused_until > now()) then
        raise exception 'BUSINESS_PAUSED';
    end if;

    -- Compute subtotal strictly from authoritative menu_items prices
    for v_item in select * from jsonb_array_elements(p_items) loop
        v_qty := coalesce((v_item ->> 'quantity')::integer, 0);
        if v_qty <= 0 then
            raise exception 'INVALID_QUANTITY';
        end if;
        select * into v_menu
        from public.menu_items
        where id = (v_item ->> 'menu_item_id')
          and business_id = p_business_id;
        if not found or not v_menu.available then
            raise exception 'ITEM_UNAVAILABLE';
        end if;
        v_subtotal := v_subtotal + (v_menu.price * v_qty);
        v_summary := case when v_summary = '' then '' else v_summary || ', ' end || v_qty || 'x ' || v_menu.name;
        v_items_list := v_items_list || jsonb_build_object(
            'menu_item_id', v_menu.id,
            'name', v_menu.name,
            'unit_price', v_menu.price,
            'quantity', v_qty
        );
    end loop;

    v_shipping_base := case p_delivery_zone
        when 1 then 25.00
        when 2 then 30.00
        else 35.00
    end;
    v_shipping_fee := v_shipping_base;

    -- Lock & enforce Go Plus weekly cap (4 free deliveries, min $120, Zone != 3)
    select * into v_go_plus
    from public.go_plus_subscriptions
    where user_id = v_user_id
    for update;

    if found and v_go_plus.is_active then
        if v_go_plus.week_reset_at <= now() then
            update public.go_plus_subscriptions
            set free_deliveries_remaining = 4,
                week_reset_at = now() + interval '7 days'
            where user_id = v_user_id
            returning * into v_go_plus;
        end if;

        v_service_fee := 0.00;
        if v_go_plus.free_deliveries_remaining > 0 and p_delivery_zone <> 3 and v_subtotal >= 120.00 then
            v_shipping_fee := 0.00;
            v_used_go_plus_free := true;
        end if;
    end if;

    -- Lock & validate coupon atomically
    if p_coupon_id is not null then
        select * into v_coupon
        from public.coupons
        where id = p_coupon_id and user_id = v_user_id
        for update;

        if found
           and not v_coupon.used
           and v_coupon.expires_at > now()
           and v_subtotal >= v_coupon.min_order
           and (v_coupon.allowed_zone is null or v_coupon.allowed_zone = p_delivery_zone)
           and (v_coupon.required_business_id is null or v_coupon.required_business_id = p_business_id)
        then
            if v_coupon.applies_to_shipping then
                if v_shipping_fee > 0 then
                    v_coupon_shipping_discount := least(v_coupon.discount_amount, v_shipping_fee);
                    v_shipping_fee := v_shipping_fee - v_coupon_shipping_discount;
                    v_used_coupon_id := v_coupon.id;
                end if;
            else
                v_coupon_subtotal_discount := least(v_coupon.discount_amount, v_subtotal);
                v_used_coupon_id := v_coupon.id;
            end if;
        end if;
    end if;

    v_total := greatest(v_subtotal - v_coupon_subtotal_discount, 0) + v_shipping_fee + v_service_fee;
    v_pin := lpad((floor(random() * 9000) + 1000)::text, 4, '0');
    v_order_id := '#AG-' || lpad((floor(random() * 90000) + 10000)::text, 5, '0');

    insert into public.orders (
        id, customer_id, business_id, service_type, status, delivery_zone,
        pickup_address, dropoff_address, items_summary, notes, payment_method,
        subtotal, delivery_fee, service_fee, discount_amount, total,
        coupon_id, delivery_pin, prep_minutes
    ) values (
        v_order_id, v_user_id, p_business_id, 'ORDER', 'RECIBIDO', p_delivery_zone,
        v_biz.address, coalesce(p_dropoff_address, ''), v_summary, coalesce(p_notes, ''), p_payment_method,
        v_subtotal, v_shipping_fee, v_service_fee,
        (v_coupon_shipping_discount + v_coupon_subtotal_discount), v_total,
        v_used_coupon_id, v_pin,
        case v_biz.kitchen_load when 'saturado' then 35 when 'lleno' then 25 else 15 end
    );

    for v_item in select * from jsonb_array_elements(v_items_list) loop
        insert into public.order_items (order_id, menu_item_id, name, unit_price, quantity)
        values (
            v_order_id,
            v_item ->> 'menu_item_id',
            v_item ->> 'name',
            (v_item ->> 'unit_price')::numeric,
            (v_item ->> 'quantity')::integer
        );
    end loop;

    if v_used_coupon_id is not null then
        update public.coupons
        set used = true, used_order_id = v_order_id
        where id = v_used_coupon_id;
    end if;

    if v_used_go_plus_free then
        update public.go_plus_subscriptions
        set free_deliveries_remaining = greatest(free_deliveries_remaining - 1, 0),
            monthly_savings = monthly_savings + v_shipping_base + 5.00,
            updated_at = now()
        where user_id = v_user_id;
    end if;

    return jsonb_build_object(
        'order_id', v_order_id,
        'delivery_pin', v_pin,
        'total', v_total,
        'delivery_fee', v_shipping_fee,
        'service_fee', v_service_fee,
        'discount_amount', v_coupon_shipping_discount + v_coupon_subtotal_discount,
        'used_coupon_id', v_used_coupon_id,
        'used_go_plus_free', v_used_go_plus_free
    );
end;
$$;

-- 7.2 Place Mandado or Moto-taxi order with server-generated PIN
create or replace function public.place_service_order(
    p_service_type text,
    p_delivery_zone integer,
    p_pickup_address text,
    p_dropoff_address text,
    p_items_summary text,
    p_payment_method text,
    p_extra_stops integer default 0
)
returns jsonb
language plpgsql
security definer
set search_path = public
as $$
declare
    v_user_id uuid := auth.uid();
    v_prefix text;
    v_order_id text;
    v_pin text;
    v_base numeric(10,2);
    v_service_fee numeric(10,2) := 5.00;
    v_total numeric(10,2);
begin
    if v_user_id is null then
        raise exception 'UNAUTHENTICATED';
    end if;
    if p_service_type not in ('MANDADO', 'MOTOTAXI') then
        raise exception 'INVALID_SERVICE_TYPE';
    end if;
    if p_delivery_zone not between 1 and 3 then
        raise exception 'INVALID_ZONE';
    end if;

    v_prefix := case when p_service_type = 'MOTOTAXI' then '#MT-' else '#MN-' end;
    v_order_id := v_prefix || lpad((floor(random() * 90000) + 10000)::text, 5, '0');
    v_pin := lpad((floor(random() * 9000) + 1000)::text, 4, '0');

    v_base := case p_delivery_zone
        when 1 then 25.00
        when 2 then 30.00
        else 35.00
    end;

    if p_service_type = 'MANDADO' then
        v_total := v_base + 5.00 + (greatest(least(p_extra_stops, 4), 0) * 10.00) + v_service_fee;
    else
        v_total := v_base + v_service_fee;
    end if;

    insert into public.orders (
        id, customer_id, service_type, status, delivery_zone,
        pickup_address, dropoff_address, items_summary, payment_method,
        subtotal, delivery_fee, service_fee, discount_amount, total, delivery_pin
    ) values (
        v_order_id, v_user_id, p_service_type, 'BUSCANDO_REPARTIDOR', p_delivery_zone,
        coalesce(p_pickup_address, ''), coalesce(p_dropoff_address, ''),
        coalesce(p_items_summary, ''),
        case when p_payment_method in ('EFECTIVO', 'SPEI') then p_payment_method else 'EFECTIVO' end,
        v_base, 0, v_service_fee, 0, v_total, v_pin
    );

    return jsonb_build_object(
        'order_id', v_order_id,
        'delivery_pin', v_pin,
        'total', v_total
    );
end;
$$;

-- 7.3 Atomic rider claim (prevents two riders from accepting the same order)
create or replace function public.claim_order(p_order_id text)
returns jsonb
language plpgsql
security definer
set search_path = public
as $$
declare
    v_user_id uuid := auth.uid();
    v_order record;
begin
    if v_user_id is null then
        raise exception 'UNAUTHENTICATED';
    end if;
    if public.current_user_role() <> 'repartidor' then
        raise exception 'FORBIDDEN_ROLE';
    end if;

    update public.orders
    set rider_id = v_user_id,
        status = 'REPARTIDOR',
        updated_at = now()
    where id = p_order_id
      and rider_id is null
      and status in ('PREPARANDO', 'LISTO', 'BUSCANDO_REPARTIDOR')
    returning * into v_order;

    if not found then
        raise exception 'ORDER_ALREADY_CLAIMED';
    end if;

    return jsonb_build_object(
        'order_id', v_order.id,
        'service_type', v_order.service_type,
        'status', v_order.status,
        'rider_id', v_order.rider_id
    );
end;
$$;

-- 7.4 Validate 4-digit PIN (and evidence photo for deliveries) before completing order
create or replace function public.complete_order_with_pin(
    p_order_id text,
    p_pin text,
    p_evidence_url text default null,
    p_delivery_note text default ''
)
returns jsonb
language plpgsql
security definer
set search_path = public
as $$
declare
    v_user_id uuid := auth.uid();
    v_order record;
    v_final_status text;
begin
    if v_user_id is null then
        raise exception 'UNAUTHENTICATED';
    end if;

    select * into v_order
    from public.orders
    where id = p_order_id and rider_id = v_user_id
    for update;

    if not found then
        raise exception 'ORDER_NOT_ASSIGNED';
    end if;

    if v_order.delivery_pin <> trim(coalesce(p_pin, '')) then
        raise exception 'INVALID_PIN';
    end if;

    if v_order.service_type in ('ORDER', 'MANDADO') and coalesce(trim(p_evidence_url), '') = '' then
        raise exception 'EVIDENCE_PHOTO_REQUIRED';
    end if;

    v_final_status := case when v_order.service_type = 'MOTOTAXI' then 'COMPLETADO' else 'ENTREGADO' end;

    update public.orders
    set status = v_final_status,
        evidence_image_url = coalesce(nullif(trim(p_evidence_url), ''), evidence_image_url),
        delivery_note = coalesce(p_delivery_note, delivery_note),
        updated_at = now()
    where id = p_order_id;

    return jsonb_build_object('order_id', p_order_id, 'status', v_final_status);
end;
$$;

-- 7.5 Daily Rasca y Gana coupon reveal
create or replace function public.reveal_scratch_coupon()
returns public.coupons
language plpgsql
security definer
set search_path = public
as $$
declare
    v_user_id uuid := auth.uid();
    v_existing public.coupons;
    v_created public.coupons;
begin
    if v_user_id is null then
        raise exception 'UNAUTHENTICATED';
    end if;

    select * into v_existing
    from public.coupons
    where user_id = v_user_id
      and source = 'scratch'
      and created_at >= date_trunc('day', now())
    limit 1;

    if found then
        return v_existing;
    end if;

    insert into public.coupons (
        user_id, code, title, subtitle, discount_amount, min_order,
        applies_to_shipping, allowed_zone, source, expires_at
    ) values (
        v_user_id, 'ACAMBARO25', 'Premio: $25 MXN de envío',
        'Válido en Zona 1 Centro · Código: ACAMBARO25',
        25.00, 0.00, true, 1, 'scratch', now() + interval '15 days'
    )
    returning * into v_created;

    return v_created;
end;
$$;

-- 7.6 Go Plus activation / pause
create or replace function public.activate_go_plus(
    p_plan text,
    p_payment_method text default 'SPEI'
)
returns public.go_plus_subscriptions
language plpgsql
security definer
set search_path = public
as $$
declare
    v_user_id uuid := auth.uid();
    v_sub public.go_plus_subscriptions;
    v_interval interval;
begin
    if v_user_id is null then
        raise exception 'UNAUTHENTICATED';
    end if;
    if p_plan not in ('mensual', 'anual') then
        raise exception 'INVALID_PLAN';
    end if;
    v_interval := case when p_plan = 'anual' then interval '365 days' else interval '30 days' end;

    insert into public.go_plus_subscriptions (
        user_id, is_active, plan, payment_method, free_deliveries_total,
        free_deliveries_remaining, week_reset_at, renewal_date, updated_at
    ) values (
        v_user_id, true, p_plan, coalesce(p_payment_method, 'SPEI'),
        4, 4, now() + interval '7 days', now() + v_interval, now()
    )
    on conflict (user_id) do update set
        is_active = true,
        plan = excluded.plan,
        payment_method = excluded.payment_method,
        free_deliveries_remaining = case
            when not go_plus_subscriptions.is_active or go_plus_subscriptions.week_reset_at <= now()
            then 4
            else go_plus_subscriptions.free_deliveries_remaining
        end,
        renewal_date = now() + v_interval,
        updated_at = now()
    returning * into v_sub;

    return v_sub;
end;
$$;

create or replace function public.pause_go_plus()
returns public.go_plus_subscriptions
language plpgsql
security definer
set search_path = public
as $$
declare
    v_user_id uuid := auth.uid();
    v_sub public.go_plus_subscriptions;
begin
    if v_user_id is null then
        raise exception 'UNAUTHENTICATED';
    end if;

    update public.go_plus_subscriptions
    set is_active = false, updated_at = now()
    where user_id = v_user_id
    returning * into v_sub;

    return v_sub;
end;
$$;

-- ----------------------------------------------------------------------------
-- 8. REALTIME PUBLICATION
-- ----------------------------------------------------------------------------
grant select on table public.businesses, public.menu_items to anon, authenticated;
grant select on table public.orders to authenticated;

alter table public.orders replica identity full;
alter table public.businesses replica identity full;
alter table public.menu_items replica identity full;

do $$
begin
    if not exists (select 1 from pg_publication where pubname = 'supabase_realtime') then
        create publication supabase_realtime;
    end if;
    if not exists (
        select 1 from pg_publication_tables
        where pubname = 'supabase_realtime' and schemaname = 'public' and tablename = 'orders'
    ) then
        alter publication supabase_realtime add table public.orders;
    end if;
    if not exists (
        select 1 from pg_publication_tables
        where pubname = 'supabase_realtime' and schemaname = 'public' and tablename = 'businesses'
    ) then
        alter publication supabase_realtime add table public.businesses;
    end if;
    if not exists (
        select 1 from pg_publication_tables
        where pubname = 'supabase_realtime' and schemaname = 'public' and tablename = 'menu_items'
    ) then
        alter publication supabase_realtime add table public.menu_items;
    end if;
end $$;

-- ----------------------------------------------------------------------------
-- 9. STORAGE BUCKETS & POLICIES (delivery-evidence, menu-images)
-- ----------------------------------------------------------------------------
insert into storage.buckets (id, name, public, file_size_limit, allowed_mime_types)
values
    ('delivery-evidence', 'delivery-evidence', true, 5242880, array['image/jpeg', 'image/png', 'image/webp']),
    ('menu-images', 'menu-images', true, 5242880, array['image/jpeg', 'image/png', 'image/webp'])
on conflict (id) do nothing;

drop policy if exists "menu_images_public_read" on storage.objects;
create policy "menu_images_public_read" on storage.objects
    for select to public
    using (bucket_id = 'menu-images');

drop policy if exists "menu_images_owner_upload" on storage.objects;
create policy "menu_images_owner_upload" on storage.objects
    for insert to authenticated
    with check (
        bucket_id = 'menu-images'
        and public.current_user_role() = 'local'
        and (storage.foldername(name))[1] = auth.uid()::text
    );

drop policy if exists "delivery_evidence_auth_read" on storage.objects;
create policy "delivery_evidence_auth_read" on storage.objects
    for select to authenticated
    using (bucket_id = 'delivery-evidence');

drop policy if exists "delivery_evidence_rider_upload" on storage.objects;
create policy "delivery_evidence_rider_upload" on storage.objects
    for insert to authenticated
    with check (
        bucket_id = 'delivery-evidence'
        and public.current_user_role() = 'repartidor'
        and (storage.foldername(name))[1] = auth.uid()::text
    );

-- ----------------------------------------------------------------------------
-- 10. SEED DATA (Acámbaro Go Catalog)
-- ----------------------------------------------------------------------------
insert into public.businesses (
    id, name, category_key, address, description, rating, review_count,
    hours_label, kitchen_note, eta_label, zone_label, zone_fee, min_order,
    image_url, is_boosted, is_open, kitchen_load, search_keywords
) values
    (
        'biz_portal', 'Taquería El Portal', 'antojitos',
        'Portal Sámano #18, Zona 1 Centro',
        'Tacos al pastor, gringas y aguas frescas · Mismo precio que en el local',
        4.9, 148, 'Abierto 13:00–23:30',
        'Cocina con pedidos presenciales · Prep. 15–20 min',
        '20–30 min', 'Envío Zona 1: $25 MXN', 25.00, 80.00,
        'local:tacos_pastor', true, true, 'normal',
        'taqueria el portal tacos pastor gringas aguas comida antojitos'
    ),
    (
        'biz_espiga', 'Panadería La Espiga', 'panaderia',
        'Av. 1ro de Mayo #64, Zona 1 Centro',
        'Pan Grande de Acámbaro, conchas y bolillos recién horneados',
        4.8, 212, 'Abierto 07:00–21:00',
        'Horneado continuo · Prep. 10–15 min',
        '15–25 min', 'Envío Zona 1: $25 MXN', 25.00, 60.00,
        'local:pan_acambaro', false, true, 'normal',
        'panaderia la espiga pan grande acambaro conchas bolillos'
    ),
    (
        'biz_lupita', 'Fonda Doña Lupita', 'antojitos',
        'Calle Morelos #112, Zona 2 Cercanas',
        'Enchiladas, comida corrida casera y pozole',
        4.9, 96, 'Abierto 09:00–18:30',
        'Cocina concurrida · Prep. 20–25 min',
        '25–35 min (cocina concurrida)', 'Envío Zona 2: $30 MXN', 30.00, 80.00,
        'local:pozole_fonda', false, true, 'lleno',
        'fonda dona lupita enchiladas comida corrida pozole jamaica'
    )
on conflict (id) do nothing;

insert into public.menu_items (
    id, business_id, name, description, short_note, category, prep_time, price, image_url, available, featured
) values
    ('item_tacos_5', 'biz_portal', 'Orden de 5 Tacos al Pastor', 'Con piña, cilantro, cebolla y salsa roja', 'Con piña y salsa roja', 'Tacos y Antojitos', '10–15 min', 85.00, 'local:tacos_pastor', true, true),
    ('item_gringa', 'biz_portal', 'Gringa de Pastor', 'Tortilla de harina grande con queso Oaxaca', 'Queso Oaxaca', 'Tacos y Antojitos', '10–15 min', 55.00, 'local:pozole_fonda', true, false),
    ('item_volcan', 'biz_portal', 'Volcán de Bistec', 'Tostada dorada con queso fundido y bistec', 'Tostada dorada', 'Tacos y Antojitos', '10–15 min', 45.00, 'local:tacos_pastor', false, false),
    ('item_pan_grande', 'biz_espiga', 'Pan Grande Tradicional', 'Pan Grande de Acámbaro recién horneado con ajonjolí', 'Recién horneado', 'Panadería', '10–15 min', 38.00, 'local:pan_acambaro', true, true),
    ('item_conchas', 'biz_espiga', 'Paquete de 4 Conchas', 'Vainilla y chocolate calientitas del horno', 'Vainilla y chocolate', 'Panadería', '10–15 min', 40.00, 'local:pan_acambaro', true, false),
    ('item_bolillo', 'biz_espiga', 'Bolillo Calientito (6 pzas)', 'Crujiente por fuera, suave por dentro', '6 piezas', 'Panadería', 'Listo al momento', 24.00, 'local:pan_acambaro', true, false),
    ('item_corrida', 'biz_lupita', 'Comida Corrida del Día', 'Sopa casera, arroz, guisado, frijoles y tortillas a mano', 'Menú casero completo', 'Comida Corrida', '15–25 min', 95.00, 'local:pozole_fonda', true, false),
    ('item_pozole', 'biz_lupita', 'Pozole Rojo Tradicional', 'Con maciza, lechuga, rábano, orégano y tostadas', 'Estilo Guanajuato', 'Comida Corrida', '15–25 min', 90.00, 'local:pozole_fonda', true, false),
    ('item_jamaica', 'biz_lupita', 'Agua de Jamaica (1 Litro)', 'Natural y bien fría', '1 litro natural', 'Bebidas', 'Listo al momento', 35.00, 'local:pozole_fonda', true, false)
on conflict (id) do nothing;
