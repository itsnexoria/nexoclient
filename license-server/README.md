# License server

    cd license-server
    npx wrangler kv namespace create LICENSES     # paste the id into wrangler.toml
    npx wrangler deploy
    npx wrangler secret put ADMIN_TOKEN           # long random string

Then set `License.API_URL` to the Worker URL (no trailing slash) and build the jar you sell.
An empty API_URL means everything is unlocked (your dev builds).

Make, revoke or unbind keys:

    curl -X POST $URL/admin/create -H "Authorization: Bearer $TOKEN" -d '{"tier":"Pro","days":30}'
    curl -X POST $URL/admin/revoke -H "Authorization: Bearer $TOKEN" -d '{"key":"NEXO-..."}'
    curl -X POST $URL/admin/reset  -H "Authorization: Bearer $TOKEN" -d '{"key":"NEXO-..."}'

Free modules are listed in `License.FREE`; everything else is Pro.

Dashboard: open `$URL/admin` and paste your ADMIN_TOKEN.

## Selling it for real

1. **Stripe**: make a Payment Link, set its metadata to `tier=Pro` and `days=30` (or `days=0` for lifetime).
   In the Stripe dashboard add a webhook for `checkout.session.completed` pointing at
   `$URL/webhooks/stripe`, then `npx wrangler secret put STRIPE_WEBHOOK_SECRET` with its signing secret.
2. **Key delivery**: if the buyer supplies `discord_id` in the Checkout metadata (custom field) and you
   set `DISCORD_BOT_TOKEN` (`npx wrangler secret put DISCORD_BOT_TOKEN`), the bot DMs the key automatically.
   Otherwise, look the buyer's email up at `/admin` and send the key yourself.
3. **Discord bot for `/mykey`**: see `discord-bot/` - a slash command so buyers can recover their key.
4. **Auto-update checker**: the client pings `/api/client/version` once per launch; bump `LATEST_VERSION`
   in `wrangler.toml` on each release and players get a nudge in-game.
5. **Obfuscate the release jar**: see `obfuscation.md` in the project root.
