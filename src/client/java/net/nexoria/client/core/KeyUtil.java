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
			case "pageup": case "pgup": return GLFW.GLFW_KEY_PAGE_UP;
			case "pagedown": case "pgdn": return GLFW.GLFW_KEY_PAGE_DOWN;
			case "enter": case "return": return GLFW.GLFW_KEY_ENTER;
			case "backspace": return GLFW.GLFW_KEY_BACKSPACE;
			case "capslock": case "caps": return GLFW.GLFW_KEY_CAPS_LOCK;
			case "comma": return GLFW.GLFW_KEY_COMMA;
			case "period": return GLFW.GLFW_KEY_PERIOD;
			case "slash": return GLFW.GLFW_KEY_SLASH;
			case "backslash": return GLFW.GLFW_KEY_BACKSLASH;
			case "semicolon": return GLFW.GLFW_KEY_SEMICOLON;
			case "apostrophe": return GLFW.GLFW_KEY_APOSTROPHE;
			case "lbracket": return GLFW.GLFW_KEY_LEFT_BRACKET;
			case "rbracket": return GLFW.GLFW_KEY_RIGHT_BRACKET;
			case "minus": return GLFW.GLFW_KEY_MINUS;
			case "equals": return GLFW.GLFW_KEY_EQUAL;
			case "grave": case "tilde": return GLFW.GLFW_KEY_GRAVE_ACCENT;
			case "numpad0": return GLFW.GLFW_KEY_KP_0;
			case "numpad1": return GLFW.GLFW_KEY_KP_1;
			case "numpad2": return GLFW.GLFW_KEY_KP_2;
			case "numpad3": return GLFW.GLFW_KEY_KP_3;
			case "numpad4": return GLFW.GLFW_KEY_KP_4;
			case "numpad5": return GLFW.GLFW_KEY_KP_5;
			case "numpad6": return GLFW.GLFW_KEY_KP_6;
			case "numpad7": return GLFW.GLFW_KEY_KP_7;
			case "numpad8": return GLFW.GLFW_KEY_KP_8;
			case "numpad9": return GLFW.GLFW_KEY_KP_9;
			default: return INVALID;
		}
	}

	/** Readable name for a GLFW key code. */
	public static String name(int key) {
		String n = GLFW.glfwGetKeyName(key, 0);
		return n != null ? n.toUpperCase() : "KEY " + key;
	}
}
