// Supabase Edge Function: delete-account
// Required for Google Play Data Safety account deletion compliance.
// Deploy: supabase functions deploy delete-account
// Anonymizes order PII, deletes personal records, and removes user from Supabase Auth.

import { serve } from "https://deno.land/std@0.224.0/http/server.ts";
import { createClient } from "https://esm.sh/@supabase/supabase-js@2.49.1";

serve(async (req) => {
  if (req.method !== "POST") {
    return new Response(JSON.stringify({ error: "Method not allowed" }), { status: 405 });
  }

  const supabaseUrl = Deno.env.get("SUPABASE_URL") ?? "";
  const anonKey = Deno.env.get("SUPABASE_ANON_KEY") ?? "";
  const serviceRoleKey = Deno.env.get("SUPABASE_SERVICE_ROLE_KEY") ?? "";

  const authHeader = req.headers.get("Authorization");
  if (!authHeader?.startsWith("Bearer ")) {
    return new Response(JSON.stringify({ error: "UNAUTHENTICATED" }), { status: 401 });
  }

  const userClient = createClient(supabaseUrl, anonKey, {
    global: { headers: { Authorization: authHeader } },
  });
  const { data: userData, error: userErr } = await userClient.auth.getUser();
  if (userErr || !userData?.user) {
    return new Response(JSON.stringify({ error: "UNAUTHENTICATED" }), { status: 401 });
  }

  const userId = userData.user.id;
  const admin = createClient(supabaseUrl, serviceRoleKey);

  // Anonymize PII on historical orders (preserves fiscal/accounting history without PII)
  await admin
    .from("orders")
    .update({
      pickup_address: "Cuenta eliminada",
      dropoff_address: "Cuenta eliminada",
      notes: "",
      delivery_note: "",
    })
    .eq("customer_id", userId);

  // Remove personal rows
  await admin.from("rider_locations").delete().eq("rider_id", userId);
  await admin.from("coupons").delete().eq("user_id", userId);
  await admin.from("go_plus_subscriptions").delete().eq("user_id", userId);
  await admin.from("profiles").update({
    full_name: "Usuario eliminado",
    phone: "",
    emergency_contact: "",
    fcm_token: null,
    deleted_at: new Date().toISOString(),
  }).eq("id", userId);

  // Delete user from Supabase Auth
  const { error: deleteErr } = await admin.auth.admin.deleteUser(userId);
  if (deleteErr) {
    return new Response(JSON.stringify({ error: deleteErr.message }), { status: 500 });
  }

  return new Response(JSON.stringify({ deleted: true }), {
    headers: { "Content-Type": "application/json" },
  });
});
