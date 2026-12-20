package net.nexoria.client.modules;

import java.util.List;

import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.UserLists;
import net.nexoria.client.setting.ModeSetting;

/** Fills in and closes the sign editor for you, so placing signs is instant. Text: .sign <line1> | <line2> | ... */
public class AutoSign extends Module {
	private static AutoSign instance;
	private static String[] last;

	private final ModeSetting mode = mode("Text", "From .sign", "From .sign", "Repeat Last Sign");

	public AutoSign() {
		super("AutoSign", "Writes the text for you when a sign editor opens. Set it with .sign, or repeat your last sign.", Category.PLAYER);
		instance = this;
	}

	/** Called by the sign editor hook: what to write, or null to leave the editor alone. */
	public static String[] text() {
		AutoSign a = instance;
		if (a == null || !a.isEnabled()) return null;
		if (a.mode.is("Repeat Last Sign")) return last;
		List<String> lines = UserLists.get(UserLists.SIGN);
		if (lines.size() < 4) return null;
		return lines.toArray(new String[0]);
	}

	/** Called by the sign editor hook whenever you finish editing a sign. */
	public static void remember(String[] messages) {
		if (messages != null && messages.length >= 4) last = messages.clone();
	}
}
