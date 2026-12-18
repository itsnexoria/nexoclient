package net.nexoria.client.modules;

import net.nexoria.client.setting.ColorSetting;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.ModeSetting;
import net.nexoria.client.setting.NumberSetting;

/** Holds the HUD + theme options. Its toggle switches the whole HUD on/off. */
public class ClientModule extends Module {
	public static ClientModule INSTANCE;

	public final ModeSetting theme = mode("Theme", "Nexo", "Nexo", "Ocean", "Sunset", "Forest", "Cherry", "Mono", "Rainbow", "Custom");
	public final ColorSetting customAccent = color("Custom Color", 0x8B6BFF);
	public final ModeSetting guiOrder = mode("GUI Module Order", "Default", "Default", "Alphabetical", "Enabled First");
	public final BoolSetting autoProfile = bool("Auto Profile Per Server", false);
	public final ModeSetting listSide = mode("List Side", "Right", "Right", "Left");
	public final BoolSetting watermark = bool("Watermark", true);
	public final BoolSetting arrayList = bool("ArrayList", true);
	public final BoolSetting coords = bool("Coordinates", true);
	public final BoolSetting info = bool("Ping/Speed", true);
	public final BoolSetting fps = bool("FPS", false);
	public final BoolSetting clock = bool("Clock", false);
	public final BoolSetting otherDim = bool("Nether/Overworld Coords", false);
	public final NumberSetting hudOpacity = num("HUD Opacity %", 56, 10, 100, 5);
	public final ModeSetting listSort = mode("List Sort", "Length", "Length", "Alphabetical");
	public final BoolSetting hideRender = bool("Hide Render Modules In List", false);
	public final BoolSetting antiRubberband = bool("Anti-Rubberband", true);
	public final BoolSetting toggleMessages = bool("Toggle Messages", true);

	/** Accent colour used by the "Custom" theme. */
	public int customColor() {
		return customAccent.argb();
	}

	public ClientModule() {
		super("Client", "HUD and theme options.", Category.CLIENT);
		INSTANCE = this;
	}
}
