// Supabase Edge Function: payment-webhook
// Verifies Mercado Pago or Stripe webhook signatures and activates benefits atomically.
// Deploy: supabase functions deploy payment-webhook --no-verify-jwt
// Required secrets: SUPABASE_URL, SUPABASE_SERVICE_ROLE_KEY,
//   MERCADOPAGO_ACCESS_TOKEN + MERCADOPAGO_WEBHOOK_SECRET (or STRIPE_SECRET_KEY + STRIPE_WEBHOOK_SECRET)

import { serve } from "https://deno.land/std@0.224.0/http/server.ts";
import { createClient } from "https://esm.sh/@supabase/supabase-js@2.49.1";

function timingSafeEqualHex(a: string, b: string): boolean {
  if (a.length !== b.length) return false;
  let diff = 0;
  for (let i = 0; i < a.length; i++) {
    diff |= a.charCodeAt(i) ^ b.charCodeAt(i);
  }
  return diff === 0;
}

async function hmacSha256Hex(secret: string, payload: string): Promise<string> {
  const key = await crypto.subtle.importKey(
    "raw",
    new TextEncoder().encode(secret),
    { name: "HMAC", hash: "SHA-256" },
    false,
    ["sign"],
  );
  const sig = await crypto.subtle.sign("HMAC", key, new TextEncoder().encode(payload));
  return Array.from(new Uint8Array(sig))
    .map((b) => b.toString(16).padStart(2, "0"))
    .join("");
}

serve(async (req) => {
  if (req.method !== "POST") {
    return new Response("Method not allowed", { status: 405 });
  }

  const rawBody = await req.text();
  const supabaseUrl = Deno.env.get("SUPABASE_URL") ?? "";
  const serviceRoleKey = Deno.env.get("SUPABASE_SERVICE_ROLE_KEY") ?? "";
  const admin = createClient(supabaseUrl, serviceRoleKey);

  // Stripe webhook verification
  const stripeSig = req.headers.get("stripe-signature");
  if (stripeSig) {
    const secret = Deno.env.get("STRIPE_WEBHOOK_SECRET");
    if (!secret) return new Response("Missing webhook secret", { status: 500 });
    const parts = Object.fromEntries(stripeSig.split(",").map((kv) => kv.split("=")));
    if (!parts.t || !parts.v1) return new Response("Invalid signature header", { status: 400 });
    const expected = await hmacSha256Hex(secret, `${parts.t}.${rawBody}`);
    if (!timingSafeEqualHex(expected, parts.v1)) {
      return new Response("Signature mismatch", { status: 401 });
    }
    const event = JSON.parse(rawBody);
    if (event.type === "checkout.session.completed") {
      const session = event.data?.object;
      const paymentId = session?.metadata?.payment_id;
      if (paymentId && session?.payment_status === "paid") {
        await admin.rpc("confirm_payment_activation", {
          p_payment_id: paymentId,
          p_provider_ref: String(session.id),
        });
      }
    }
    return new Response(JSON.stringify({ received: true }), { status: 200 });
  }

  // Mercado Pago webhook verification
  const mpSig = req.headers.get("x-signature");
  const mpRequestId = req.headers.get("x-request-id") ?? "";
  const mpSecret = Deno.env.get("MERCADOPAGO_WEBHOOK_SECRET");
  const mpToken = Deno.env.get("MERCADOPAGO_ACCESS_TOKEN");
  if (!mpSig || !mpSecret || !mpToken) {
    return new Response("Webhook verification unavailable", { status: 401 });
  }

  const body = JSON.parse(rawBody || "{}");
  const dataId = String(body?.data?.id ?? "");
  const sigParts = Object.fromEntries(mpSig.split(",").map((kv) => kv.trim().split("=")));
  if (!sigParts.ts || !sigParts.v1 || !dataId) {
    return new Response("Invalid signature", { status: 400 });
  }

  const manifest = `id:${dataId};request-id:${mpRequestId};ts:${sigParts.ts};`;
  const expectedMp = await hmacSha256Hex(mpSecret, manifest);
  if (!timingSafeEqualHex(expectedMp, sigParts.v1)) {
    return new Response("Signature mismatch", { status: 401 });
  }

  // Always verify payment state directly against Mercado Pago API
  const mpCheck = await fetch(`https://api.mercadopago.com/v1/payments/${encodeURIComponent(dataId)}`, {
    headers: { Authorization: `Bearer ${mpToken}` },
  });
  if (!mpCheck.ok) {
    return new Response("Unable to verify payment", { status: 502 });
  }
  const mpPayment = await mpCheck.json();
  if (mpPayment.status === "approved" && mpPayment.external_reference) {
    await admin.rpc("confirm_payment_activation", {
      p_payment_id: mpPayment.external_reference,
      p_provider_ref: String(mpPayment.id),
    });
  }

  return new Response(JSON.stringify({ received: true }), { status: 200 });
});
