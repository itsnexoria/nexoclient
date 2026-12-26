package net.nexoria.client.core;

/** Ranks how well a module name fits what was typed. Lower is better, -1 means no match on the name. */
public final class Search {
	private Search() {}

	public static int rank(String name, String query) {
		String n = name.toLowerCase();
		String q = query.toLowerCase().replace(" ", "");
		if (q.isEmpty() || n.equals(q)) return 0;
		if (n.startsWith(q)) return 1;
		StringBuilder initials = new StringBuilder();
		for (char c : name.toCharArray()) if (Character.isUpperCase(c)) initials.append(Character.toLowerCase(c));
		if (q.length() > 1 && initials.toString().startsWith(q)) return 2; // "ac" = AutoCrystal
		if (n.contains(q)) return 3;
		if (q.length() < 3 || n.charAt(0) != q.charAt(0)) return -1;
		int i = 0;
		for (int k = 0; k < n.length() && i < q.length(); k++) if (n.charAt(k) == q.charAt(i)) i++;
		return i == q.length() ? 4 : -1; // letters in order: "klaura" = KillAura
	}
}
