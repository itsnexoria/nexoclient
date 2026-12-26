// Minimal Discord bot: /mykey looks up the key bound to the caller's Discord account (set by Stripe metadata).
// Run with `node bot.mjs` (Node 20+, package.json: {"type":"module"}).
import { Client, GatewayIntentBits, REST, Routes, SlashCommandBuilder } from "discord.js";

const TOKEN = process.env.DISCORD_BOT_TOKEN;
const APP_ID = process.env.DISCORD_APP_ID;
const LICENSE_URL = process.env.LICENSE_URL; // your Worker URL, no trailing slash
const ADMIN_TOKEN = process.env.LICENSE_ADMIN_TOKEN;

const commands = [
	new SlashCommandBuilder().setName("mykey").setDescription("Show the license key tied to your Discord account"),
].map((c) => c.toJSON());

await new REST({ version: "10" }).setToken(TOKEN).put(Routes.applicationCommands(APP_ID), { body: commands });

const client = new Client({ intents: [GatewayIntentBits.Guilds] });

client.on("interactionCreate", async (interaction) => {
	if (!interaction.isChatInputCommand() || interaction.commandName !== "mykey") return;
	const res = await fetch(`${LICENSE_URL}/admin/list`, { method: "POST", headers: { Authorization: `Bearer ${ADMIN_TOKEN}` } });
	const { licenses } = await res.json();
	const mine = licenses.find((l) => l.discordId === interaction.user.id);
	await interaction.reply({
		content: mine ? `Your key: \`${mine.key}\`` : "No key is linked to your Discord account yet. Buy one, or ask in support.",
		ephemeral: true,
	});
});

client.login(TOKEN);
