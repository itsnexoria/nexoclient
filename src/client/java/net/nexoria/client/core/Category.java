package net.nexoria.client.core;

public enum Category {
	COMBAT("Combat"),
	MOVEMENT("Movement"),
	RENDER("Render"),
	PLAYER("Player"),
	CLIENT("Client"),
	FAVORITES("Favorites");

	public final String label;

	Category(String label) {
		this.label = label;
	}
}
