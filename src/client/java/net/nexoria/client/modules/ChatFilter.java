package net.nexoria.client.modules;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Locale;

import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Humanize;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.UserLists;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

/**
 * Hides spam, words you don't want to see and join/leave messages, and can answer when someone says your name.
 * Words: .filter add <word>. Replies: .autoreply add <text>.
 */
public class ChatFilter extends Module {
	private static ChatFilter instance;

	private final BoolSetting blockRepeats = bool("Block Repeated Messages", true);
	private final NumberSetting repeatWindow = num("Repeat Window (sec)", 10, 2, 120, 1);
	private final NumberSetting repeatsAllowed = num("Repeats Allowed", 1, 1, 5, 1);
	private final BoolSetting blockWords = bool("Block Filter Words", true);
	private final BoolSetting hideJoinLeave = bool("Hide Join/Leave Messages", false);
	private final BoolSetting autoReply = bool("Auto Reply When Mentioned", false);
	private final NumberSetting replyCooldown = num("Reply Cooldown (sec)", 30, 5, 300, 5);
	private final NumberSetting replyDelay = num("Reply Delay (ticks)", 40, 10, 200, 5);

	private final Deque<long[]> recent = new ArrayDeque<>(); // {text hash, time ms}
	private String pendingReply;
	private int replyWait;
	private long lastReplyMs;

	public ChatFilter() {
		super("ChatFilter", "Hides spam and unwanted chat lines; optional auto-reply when someone says your name.", Category.CLIENT);
		instance = this;
		ClientReceiveMessageEvents.ALLOW_CHAT.register((message, signed, sender, params, time) -> allow(message.getString()));
		ClientReceiveMessageEvents.ALLOW_GAME.register((message, overlay) -> overlay || allow(message.getString()));
	}

	private static boolean allow(String text) {
		ChatFilter f = instance;
		if (f == null || !f.isEnabled()) return true;
		return f.check(text);
	}

	private boolean check(String text) {
		String lower = text.toLowerCase(Locale.ROOT);
		if (hideJoinLeave.get() && (lower.contains(" joined the game") || lower.contains(" left the game"))) return false;

		if (blockWords.get()) {
			for (String w : UserLists.get(UserLists.FILTER)) {
				if (!w.isEmpty() && lower.contains(w.toLowerCase(Locale.ROOT))) return false;
			}
		}

		if (blockRepeats.get()) {
			long now = System.currentTimeMillis();
			long window = repeatWindow.getInt() * 1000L;
			recent.removeIf(e -> now - e[1] > window);
			long h = lower.hashCode();
			long same = recent.stream().filter(e -> e[0] == h).count();
			if (same >= repeatsAllowed.getInt()) return false;
			recent.add(new long[] {h, now});
			if (recent.size() > 200) recent.poll();
		}

		if (autoReply.get() && mc.player != null && replyWait <= 0 && pendingReply == null) maybeReply(text, lower);
		return true;
	}

	private void maybeReply(String text, String lower) {
		String me = mc.getUser().getName().toLowerCase(Locale.ROOT);
		if (!lower.contains(me)) return;
		// don't answer your own messages (vanilla shows them as "<you> ...")
		if (lower.startsWith("<" + me + ">") || lower.startsWith(me + ":") || lower.startsWith("[" + me + "]")) return;
		List<String> replies = UserLists.get(UserLists.AUTOREPLY);
		if (replies.isEmpty()) return;
		long now = System.currentTimeMillis();
		if (now - lastReplyMs < replyCooldown.getInt() * 1000L) return;

		pendingReply = replies.get(Humanize.between(0, replies.size() - 1));
		replyWait = replyDelay.getInt() + Humanize.between(0, 20); // a person takes a moment to type
		lastReplyMs = now;
	}

	@Override
	public void onTick() {
		if (pendingReply == null) return;
		if (--replyWait > 0) return;
		String text = pendingReply;
		pendingReply = null;
		if (text.startsWith("/")) mc.player.connection.sendCommand(text.substring(1));
		else mc.player.connection.sendChat(text);
	}

	@Override
	protected void onDisable() {
		pendingReply = null;
		recent.clear();
	}

	@Override
	public void onWorldLeave() {
		pendingReply = null;
		recent.clear();
	}
}
