-- ============================================================================
-- Acámbaro Go — Fix Supabase Realtime Publication for orders, businesses & menu_items
-- Run this script in Supabase Dashboard -> SQL Editor -> New query -> Run
-- Fixes:
--   "Unable to subscribe to changes with given parameters. Please check
--    Realtime is enabled for the given connect parameters:
--    [event: *, schema: public, table: orders / menu_items]"
-- ============================================================================

-- 1. Ensure SELECT grants match RLS roles (RLS policies remain strictly enforced)
grant select on table public.businesses, public.menu_items to anon, authenticated;
grant select on table public.orders to authenticated;

-- 2. Ensure full row data is replicated on UPDATE/DELETE for Realtime events
alter table public.orders replica identity full;
alter table public.businesses replica identity full;
alter table public.menu_items replica identity full;

-- 3. Idempotently ensure publication exists and includes all live tables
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

-- 4. Verification query (should return businesses, menu_items, and orders)
select schemaname, tablename
from pg_publication_tables
where pubname = 'supabase_realtime'
  and schemaname = 'public'
  and tablename in ('orders', 'businesses', 'menu_items')
order by tablename;
