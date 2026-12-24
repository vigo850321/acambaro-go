// Supabase Edge Function: create-payment-intent
// Deploy: supabase functions deploy create-payment-intent
// Required server-side secrets (NEVER stored in the Android app):
//   SUPABASE_URL, SUPABASE_ANON_KEY, SUPABASE_SERVICE_ROLE_KEY
//   PAYMENT_PROVIDER=mercadopago | stripe
//   MERCADOPAGO_ACCESS_TOKEN (for Mexico Checkout Pro)
//   STRIPE_SECRET_KEY (optional alternative)
//   PAYMENT_RETURN_URL=https://acambarogo.mx/pago-completado

import { serve } from "https://deno.land/std@0.224.0/http/server.ts";
import { createClient } from "https://esm.sh/@supabase/supabase-js@2.49.1";

interface CreatePaymentBody {
  target_type: "ORDER" | "GO_PLUS_MENSUAL" | "GO_PLUS_ANUAL" | "BOOST_PACKAGE";
  target_id: string;
}

serve(async (req) => {
  if (req.method !== "POST") {
    return new Response(JSON.stringify({ error: "Method not allowed" }), { status: 405 });
  }

  const supabaseUrl = Deno.env.get("SUPABASE_URL") ?? "";
  const anonKey = Deno.env.get("SUPABASE_ANON_KEY") ?? "";
  const serviceRoleKey = Deno.env.get("SUPABASE_SERVICE_ROLE_KEY") ?? "";
  const provider = (Deno.env.get("PAYMENT_PROVIDER") ?? "mercadopago").toLowerCase();
  const returnUrl = Deno.env.get("PAYMENT_RETURN_URL") ?? "https://acambarogo.mx/pago";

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

  const body = (await req.json().catch(() => null)) as CreatePaymentBody | null;
  if (!body || !body.target_type || !body.target_id) {
    return new Response(JSON.stringify({ error: "INVALID_REQUEST" }), { status: 400 });
  }

  const admin = createClient(supabaseUrl, serviceRoleKey);
  let amountMxn = 0;
  let description = "Acámbaro Go";

  if (body.target_type === "ORDER") {
    const { data: order } = await admin
      .from("orders")
      .select("id, total, customer_id")
      .eq("id", body.target_id)
      .single();
    if (!order || order.customer_id !== userData.user.id) {
      return new Response(JSON.stringify({ error: "ORDER_NOT_FOUND" }), { status: 404 });
    }
    amountMxn = Number(order.total);
    description = `Pedido Acámbaro Go ${order.id}`;
  } else if (body.target_type === "GO_PLUS_MENSUAL") {
    amountMxn = 59.0;
    description = "Membresía Acámbaro Go Plus (Mensual)";
  } else if (body.target_type === "GO_PLUS_ANUAL") {
    amountMxn = 590.0;
    description = "Membresía Acámbaro Go Plus (Anual)";
  } else if (body.target_type === "BOOST_PACKAGE") {
    const { data: pkg } = await admin
      .from("boost_packages")
      .select("id, name, price_mxn")
      .eq("id", body.target_id)
      .eq("is_active", true)
      .single();
    if (!pkg) {
      return new Response(JSON.stringify({ error: "PACKAGE_NOT_FOUND" }), { status: 404 });
    }
    amountMxn = Number(pkg.price_mxn);
    description = pkg.name;
  } else {
    return new Response(JSON.stringify({ error: "INVALID_TARGET_TYPE" }), { status: 400 });
  }

  const { data: paymentRow, error: insertErr } = await admin
    .from("payments")
    .insert({
      user_id: userData.user.id,
      target_type: body.target_type,
      target_id: body.target_id,
      provider,
      amount_mxn: amountMxn,
      currency: "MXN",
      status: "pending",
    })
    .select()
    .single();

  if (insertErr || !paymentRow) {
    return new Response(JSON.stringify({ error: "PAYMENT_RECORD_FAILED" }), { status: 500 });
  }

  const webhookUrl = `${supabaseUrl}/functions/v1/payment-webhook`;
  let checkoutUrl = "";
  let providerRef = "";

  if (provider === "mercadopago") {
    const mpToken = Deno.env.get("MERCADOPAGO_ACCESS_TOKEN");
    if (!mpToken) {
      return new Response(JSON.stringify({ error: "PAYMENT_PROVIDER_NOT_CONFIGURED" }), { status: 503 });
    }
    const mpRes = await fetch("https://api.mercadopago.com/checkout/preferences", {
      method: "POST",
      headers: {
        Authorization: `Bearer ${mpToken}`,
        "Content-Type": "application/json",
      },
      body: JSON.stringify({
        external_reference: paymentRow.id,
        items: [{ title: description, quantity: 1, unit_price: amountMxn, currency_id: "MXN" }],
        notification_url: webhookUrl,
        back_urls: { success: returnUrl, pending: returnUrl, failure: returnUrl },
        auto_return: "approved",
      }),
    });
    if (!mpRes.ok) {
      return new Response(JSON.stringify({ error: "MERCADOPAGO_ERROR" }), { status: 502 });
    }
    const mpData = await mpRes.json();
    checkoutUrl = mpData.init_point ?? "";
    providerRef = String(mpData.id ?? "");
  } else {
    const stripeKey = Deno.env.get("STRIPE_SECRET_KEY");
    if (!stripeKey) {
      return new Response(JSON.stringify({ error: "PAYMENT_PROVIDER_NOT_CONFIGURED" }), { status: 503 });
    }
    const params = new URLSearchParams({
      mode: "payment",
      success_url: `${returnUrl}?status=success&payment_id=${paymentRow.id}`,
      cancel_url: `${returnUrl}?status=cancel&payment_id=${paymentRow.id}`,
      "line_items[0][quantity]": "1",
      "line_items[0][price_data][currency]": "mxn",
      "line_items[0][price_data][unit_amount]": String(Math.round(amountMxn * 100)),
      "line_items[0][price_data][product_data][name]": description,
      "metadata[payment_id]": paymentRow.id,
    });
    const stRes = await fetch("https://api.stripe.com/v1/checkout/sessions", {
      method: "POST",
      headers: {
        Authorization: `Bearer ${stripeKey}`,
        "Content-Type": "application/x-www-form-urlencoded",
      },
      body: params,
    });
    if (!stRes.ok) {
      return new Response(JSON.stringify({ error: "STRIPE_ERROR" }), { status: 502 });
    }
    const stData = await stRes.json();
    checkoutUrl = stData.url ?? "";
    providerRef = String(stData.id ?? "");
  }

  await admin
    .from("payments")
    .update({ provider_ref: providerRef, checkout_url: checkoutUrl })
    .eq("id", paymentRow.id);

  return new Response(
    JSON.stringify({
      payment_id: paymentRow.id,
      checkout_url: checkoutUrl,
      provider,
      amount_mxn: amountMxn,
      status: "pending",
    }),
    { headers: { "Content-Type": "application/json" } },
  );
});
