// Supabase Edge Function: send-push-notification
// Invoked by Supabase Database Webhooks on public.orders INSERT/UPDATE.
// Required secrets: SUPABASE_URL, SUPABASE_SERVICE_ROLE_KEY,
//   PUSH_WEBHOOK_SECRET, FIREBASE_SERVICE_ACCOUNT_JSON

import { serve } from "https://deno.land/std@0.224.0/http/server.ts";
import { createClient } from "https://esm.sh/@supabase/supabase-js@2.49.1";

function constantTimeEq(a: string, b: string): boolean {
  if (a.length !== b.length) return false;
  let diff = 0;
  for (let i = 0; i < a.length; i++) diff |= a.charCodeAt(i) ^ b.charCodeAt(i);
  return diff === 0;
}

async function getFcmAccessToken(sa: { client_email: string; private_key: string }): Promise<string> {
  const header = btoa(JSON.stringify({ alg: "RS256", typ: "JWT" })).replace(/=+$/, "");
  const now = Math.floor(Date.now() / 1000);
  const claim = btoa(JSON.stringify({
    iss: sa.client_email,
    scope: "https://www.googleapis.com/auth/firebase.messaging",
    aud: "https://oauth2.googleapis.com/token",
    iat: now,
    exp: now + 3600,
  })).replace(/=+$/, "");
  const pem = sa.private_key.replace(/-----[^-]+-----/g, "").replace(/\s+/g, "");
  const keyBytes = Uint8Array.from(atob(pem), (c) => c.charCodeAt(0));
  const key = await crypto.subtle.importKey(
    "pkcs8",
    keyBytes,
    { name: "RSASSA-PKCS1-v1_5", hash: "SHA-256" },
    false,
    ["sign"],
  );
  const sig = await crypto.subtle.sign(
    "RSASSA-PKCS1-v1_5",
    key,
    new TextEncoder().encode(`${header}.${claim}`),
  );
  const encodedSig = btoa(String.fromCharCode(...new Uint8Array(sig)))
    .replace(/\+/g, "-")
    .replace(/\//g, "_")
    .replace(/=+$/, "");
  const jwt = `${header}.${claim}.${encodedSig}`;
  const res = await fetch("https://oauth2.googleapis.com/token", {
    method: "POST",
    headers: { "Content-Type": "application/x-www-form-urlencoded" },
    body: new URLSearchParams({
      grant_type: "urn:ietf:params:oauth:grant-type:jwt-bearer",
      assertion: jwt,
    }),
  });
  const data = await res.json();
  return data.access_token;
}

serve(async (req) => {
  const expectedSecret = Deno.env.get("PUSH_WEBHOOK_SECRET") ?? "";
  const providedSecret = req.headers.get("x-webhook-secret") ?? "";
  if (!expectedSecret || !constantTimeEq(expectedSecret, providedSecret)) {
    return new Response("Forbidden", { status: 403 });
  }

  const saJson = Deno.env.get("FIREBASE_SERVICE_ACCOUNT_JSON");
  if (!saJson) {
    return new Response("FCM not configured", { status: 503 });
  }
  const sa = JSON.parse(saJson);
  const accessToken = await getFcmAccessToken(sa);
  const fcmUrl = `https://fcm.googleapis.com/v1/projects/${sa.project_id}/messages:send`;

  const admin = createClient(
    Deno.env.get("SUPABASE_URL") ?? "",
    Deno.env.get("SUPABASE_SERVICE_ROLE_KEY") ?? "",
  );

  const payload = await req.json();
  const type: string = payload.type;
  const record = payload.record;
  const oldRecord = payload.old_record;

  const sendPush = async (token: string, title: string, body: string, silent: boolean, orderId: string) => {
    await fetch(fcmUrl, {
      method: "POST",
      headers: {
        Authorization: `Bearer ${accessToken}`,
        "Content-Type": "application/json",
      },
      body: JSON.stringify({
        message: {
          token,
          data: {
            title,
            body,
            order_id: orderId,
            silent: silent ? "true" : "false",
          },
          android: {
            priority: "high",
            notification: {
              channel_id: silent ? "acambaro_orders_silent" : "acambaro_orders_sound",
            },
          },
        },
      }),
    });
  };

  if (type === "INSERT" && record.business_id) {
    // 1. Notify Business owner about new order (respecting sound toggle)
    const { data: biz } = await admin
      .from("businesses")
      .select("owner_id, name")
      .eq("id", record.business_id)
      .single();
    if (biz?.owner_id) {
      const { data: owner } = await admin
        .from("profiles")
        .select("fcm_token, notifications_sound_enabled")
        .eq("id", biz.owner_id)
        .single();
      if (owner?.fcm_token) {
        await sendPush(
          owner.fcm_token,
          `Nuevo pedido ${record.id}`,
          `${biz.name}: $${record.total} MXN · ${record.items_summary}`,
          owner.notifications_sound_enabled === false,
          record.id,
        );
      }
    }
  }

  if (
    record.rider_id == null &&
    ["PREPARANDO", "LISTO", "BUSCANDO_REPARTIDOR"].includes(record.status) &&
    (type === "INSERT" || oldRecord?.status !== record.status)
  ) {
    // 2. Notify active Riders about new available offer
    const { data: riders } = await admin
      .from("profiles")
      .select("fcm_token")
      .eq("role", "repartidor")
      .not("fcm_token", "is", null)
      .limit(50);
    for (const r of riders ?? []) {
      if (r.fcm_token) {
        await sendPush(
          r.fcm_token,
          record.service_type === "MOTOTAXI" ? "Nuevo viaje de Moto-taxi" : "Nueva oferta disponible",
          `${record.id} · ${record.pickup_address} → ${record.dropoff_address}`,
          false,
          record.id,
        );
      }
    }
  }

  if (type === "UPDATE" && oldRecord?.status !== record.status && record.customer_id) {
    // 3. Notify Customer when order/ride status changes
    const { data: customer } = await admin
      .from("profiles")
      .select("fcm_token")
      .eq("id", record.customer_id)
      .single();
    if (customer?.fcm_token) {
      await sendPush(
        customer.fcm_token,
        `Actualización ${record.id}`,
        `Estado actual: ${record.status}`,
        false,
        record.id,
      );
    }
  }

  return new Response(JSON.stringify({ ok: true }), { status: 200 });
});
