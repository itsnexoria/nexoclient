import adminPage from "./admin.html";
// Nexo Client license server (Cloudflare Worker + KV binding LICENSES, secret ADMIN_TOKEN)
const json = (data, status = 200) => Response.json(data, { status });

const newKey = () =>
  "NEXO-" + [...crypto.getRandomValues(new Uint8Array(12))]
    .map((b) => b.toString(16).padStart(2, "0")).join("").toUpperCase().match(/.{6}/g).join("-");


async function handleStripe(request, raw, env) {
  // Stripe signs the raw body; re-serializing `body` would not match, so this handler takes it separately.
  const sig = request.headers.get("Stripe-Signature") || "";
  if (!env.STRIPE_WEBHOOK_SECRET) return json({ error: "not_configured" }, 503);
  const text = JSON.stringify(raw);
  const ok = await verifyStripeSignature(text, sig, env.STRIPE_WEBHOOK_SECRET);
  if (!ok) return json({ error: "bad_signature" }, 400);

  if (raw.type !== "checkout.session.completed") return json({ ok: true });
  const session = raw.data.object;
  const email = session.customer_details?.email || "";
  const days = Number(session.metadata?.days || 0); // set this in your Stripe Payment Link / Checkout metadata
  const tier = session.metadata?.tier || "Pro";
  const key = newKey();
  await env.LICENSES.put(key, JSON.stringify({ tier, expires: days ? Date.now() + days * 86400000 : 0, uuid: "", revoked: false, email, discordId: session.metadata?.discord_id || "" }));

  if (env.DISCORD_BOT_TOKEN && session.metadata?.discord_id) {
    await deliverToDiscord(session.metadata.discord_id, key, env.DISCORD_BOT_TOKEN);
  }
  // The dashboard's key list is the fallback: look the buyer's email up at /admin if Discord delivery was not set up.
  return json({ ok: true, key });
}

async function deliverToDiscord(userId, key, token) {
  const dm = await fetch(`https://discord.com/api/v10/users/@me/channels`, {
    method: "POST",
    headers: { Authorization: `Bot ${token}`, "Content-Type": "application/json" },
    body: JSON.stringify({ recipient_id: userId }),
  });
  const channel = await dm.json();
  if (!channel.id) return;
  await fetch(`https://discord.com/api/v10/channels/${channel.id}/messages`, {
    method: "POST",
    headers: { Authorization: `Bot ${token}`, "Content-Type": "application/json" },
    body: JSON.stringify({ content: `Thanks for buying Nexo Client! Your license key:\n\`${key}\`\nPaste it with \`.license ${key}\` in game.` }),
  });
}

async function verifyStripeSignature(payload, header, secret) {
  const parts = Object.fromEntries(header.split(",").map((p) => p.split("=")));
  if (!parts.t || !parts.v1) return false;
  const key = await crypto.subtle.importKey("raw", new TextEncoder().encode(secret), { name: "HMAC", hash: "SHA-256" }, false, ["sign"]);
  const sig = await crypto.subtle.sign("HMAC", key, new TextEncoder().encode(`${parts.t}.${payload}`));
  const hex = [...new Uint8Array(sig)].map((b) => b.toString(16).padStart(2, "0")).join("");
  return hex === parts.v1;
}
export default {
  async fetch(request, env) {
    const path = new URL(request.url).pathname;
    if (request.method === "GET" && path === "/admin") {
      return new Response(adminPage, { headers: { "Content-Type": "text/html; charset=utf-8", "X-Frame-Options": "DENY" } });
    }
    if (request.method !== "POST") return json({ error: "not_found" }, 404);
    const rawText = await request.text();
    const body = (() => { try { return JSON.parse(rawText); } catch { return null; } })();
    if (!body || typeof body !== "object") return json({ error: "bad_request" }, 400);

    if (path === "/api/client/verify") {
      const { key, uuid } = body;
      if (typeof key !== "string" || typeof uuid !== "string" || !uuid || key.length > 64 || uuid.length > 40) {
        return json({ valid: false, reason: "invalid_key" });
      }
      const lic = await env.LICENSES.get(key, "json");
      const fail = (reason) => json({ valid: false, reason });
      if (!lic) return fail("invalid_key");
      if (lic.revoked) return fail("revoked");
      if (lic.expires && Date.now() > lic.expires) return fail("expired");
      if (lic.uuid && lic.uuid !== uuid) return fail("bound_to_other_account");
      if (!lic.uuid) {
        lic.uuid = uuid; // first use locks the key to that Minecraft account
        await env.LICENSES.put(key, JSON.stringify(lic));
      }
      return json({ valid: true, tier: lic.tier, expires: lic.expires, latestVersion: env.LATEST_VERSION || "" });
    }

    if (!env.ADMIN_TOKEN || request.headers.get("Authorization") !== `Bearer ${env.ADMIN_TOKEN}`) {
      return json({ error: "unauthorized" }, 401);
    }
    if (path === "/api/client/version") {
      return json({ version: env.LATEST_VERSION || "" });
    }
    if (path === "/webhooks/stripe") {
      return handleStripe(request, body, env);
    }
    if (path === "/admin/list") {
      const { keys } = await env.LICENSES.list(); // first 1000 keys
      const all = await Promise.all(keys.map(async ({ name }) => ({ key: name, ...(await env.LICENSES.get(name, "json")) })));
      return json({ licenses: all });
    }
    if (path === "/admin/create") {
      const days = Number(body.days) || 0; // 0 = lifetime
      const key = newKey();
      const lic = { tier: String(body.tier || "Pro"), expires: days ? Date.now() + days * 86400000 : 0, uuid: "", revoked: false };
      await env.LICENSES.put(key, JSON.stringify(lic));
      return json({ key, ...lic });
    }
    if (path === "/admin/revoke" || path === "/admin/reset") {
      const lic = await env.LICENSES.get(String(body.key), "json");
      if (!lic) return json({ error: "unknown_key" }, 404);
      if (path === "/admin/revoke") lic.revoked = true;
      else lic.uuid = "";
      await env.LICENSES.put(String(body.key), JSON.stringify(lic));
      return json({ ok: true });
    }
    return json({ error: "not_found" }, 404);
  },
};
