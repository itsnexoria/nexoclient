package net.nexoria.client.core;

import org.lwjgl.glfw.GLFW;

public final class KeyUtil {
	/** Returned by parse() when the text is not a known key. */
	public static final int INVALID = -2;

	private KeyUtil() {}

	/** "g" -> G key, "f5" -> F5, "rshift" -> right shift, "none" -> -1. */
	public static int parse(String s) {
		s = s.toLowerCase();
		if (s.equals("none") || s.equals("-") || s.equals("unbind")) return -1;
		if (s.length() == 1) {
			char c = s.charAt(0);
			if (c >= 'a' && c <= 'z') return GLFW.GLFW_KEY_A + (c - 'a');
			if (c >= '0' && c <= '9') return GLFW.GLFW_KEY_0 + (c - '0');
		}
		if (s.matches("f([1-9]|1[0-2])")) return GLFW.GLFW_KEY_F1 + Integer.parseInt(s.substring(1)) - 1;
		switch (s) {
			case "rshift": return GLFW.GLFW_KEY_RIGHT_SHIFT;
			case "lshift": return GLFW.GLFW_KEY_LEFT_SHIFT;
			case "rctrl": return GLFW.GLFW_KEY_RIGHT_CONTROL;
			case "lctrl": return GLFW.GLFW_KEY_LEFT_CONTROL;
			case "ralt": return GLFW.GLFW_KEY_RIGHT_ALT;
			case "lalt": return GLFW.GLFW_KEY_LEFT_ALT;
			case "space": return GLFW.GLFW_KEY_SPACE;
			case "tab": return GLFW.GLFW_KEY_TAB;
			case "end": return GLFW.GLFW_KEY_END;
			case "home": return GLFW.GLFW_KEY_HOME;
			case "insert": return GLFW.GLFW_KEY_INSERT;
			case "delete": return GLFW.GLFW_KEY_DELETE;
			case "up": return GLFW.GLFW_KEY_UP;
			case "down": return GLFW.GLFW_KEY_DOWN;
			case "left": return GLFW.GLFW_KEY_LEFT;
			case "right": return GLFW.GLFW_KEY_RIGHT;
			default: return INVALID;
		}
	}

	/** Readable name for a GLFW key code. */
	public static String name(int key) {
		String n = GLFW.glfwGetKeyName(key, 0);
		return n != null ? n.toUpperCase() : "KEY " + key;
	}
}
