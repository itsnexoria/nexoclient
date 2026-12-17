package net.nexoria.client.modules;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.Renderable;
import net.nexoria.client.gui.Draw;
import net.nexoria.client.gui.Projector;
import net.nexoria.client.gui.Theme;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

/** Draws where your arrow, pearl or thrown item will land, and turns red if it would hit someone. */
public class Trajectories extends Module implements Renderable {
	private final BoolSetting bow = bool("Bow", true);
	private final BoolSetting showUndrawn = bool("Bow When Not Drawing", false);
	private final BoolSetting crossbow = bool("Crossbow", true);
	private final BoolSetting trident = bool("Trident", true);
	private final BoolSetting pearls = bool("Ender Pearls", true);
	private final BoolSetting throwables = bool("Snowballs/Eggs/XP", true);
	private final BoolSetting potions = bool("Potions", true);
	private final BoolSetting detectHits = bool("Detect Entity Hits", true);
	private final BoolSetting landing = bool("Landing Marker", true);
	private final NumberSetting maxTicks = num("Max Flight Ticks", 120, 20, 300, 10);
	private final NumberSetting width = num("Line Width", 2, 1, 4, 1);

	private final double[] a = new double[3];
	private final double[] b = new double[3];
	private final double[] rect = new double[4];

	public Trajectories() {
		super("Trajectories", "Shows the flight path of bows, pearls and throwables before you let go.", Category.RENDER);
	}

	/** {speed, gravity} for what you're holding, or null when nothing should be drawn. */
	private double[] config(LocalPlayer p) {
		for (ItemStack s : new ItemStack[] {p.getMainHandItem(), p.getOffhandItem()}) {
			if (s.is(Items.BOW) && bow.get()) {
				if (p.isUsingItem() && p.getUseItem() == s) {
					float t = p.getTicksUsingItem() / 20f;
					float power = Math.min(1f, (t * t + t * 2f) / 3f);
					return new double[] {power * 3.0, 0.05};
				}
				if (showUndrawn.get()) return new double[] {3.0, 0.05};
			} else if (s.is(Items.CROSSBOW) && crossbow.get() && CrossbowItem.isCharged(s)) {
				return new double[] {3.15, 0.05};
			} else if (s.is(Items.TRIDENT) && trident.get() && p.isUsingItem() && p.getUseItem() == s) {
				return new double[] {2.5, 0.05};
			} else if (s.is(Items.ENDER_PEARL) && pearls.get()) {
				return new double[] {1.5, 0.03};
			} else if ((s.is(Items.SNOWBALL) || s.is(Items.EGG)) && throwables.get()) {
				return new double[] {1.5, 0.03};
			} else if (s.is(Items.EXPERIENCE_BOTTLE) && throwables.get()) {
				return new double[] {0.7, 0.07};
			} else if ((s.is(Items.SPLASH_POTION) || s.is(Items.LINGERING_POTION)) && potions.get()) {
				return new double[] {0.5, 0.05};
			}
		}
		return null;
	}

	@Override
	public void render2D(GuiGraphics g, float pt) {
		LocalPlayer p = mc.player;
		double[] cfg = config(p);
		if (cfg == null) return;
		double speed = cfg[0];
		double gravity = cfg[1];

		Vec3 look = p.getViewVector(pt);
		Vec3 pos = p.getEyePosition(pt).subtract(0, 0.1, 0);
		Vec3 pm = p.getDeltaMovement();
		Vec3 vel = look.scale(speed).add(pm.x, p.onGround() ? 0 : pm.y, pm.z); // shots inherit your own motion

		List<Entity> targets = new ArrayList<>();
		if (detectHits.get()) {
			for (Entity e : mc.level.getEntities(p, p.getBoundingBox().inflate(80), x -> x instanceof LivingEntity && x.isAlive())) targets.add(e);
		}

		List<Vec3> pts = new ArrayList<>();
		pts.add(pos);
		Vec3 end = null;
		boolean hitEntity = false;
		for (int i = 0; i < maxTicks.getInt(); i++) {
			Vec3 next = pos.add(vel);
			BlockHitResult br = mc.level.clip(new ClipContext(pos, next, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
			boolean blockHit = br.getType() != HitResult.Type.MISS;
			Vec3 segEnd = blockHit ? br.getLocation() : next;
			for (Entity e : targets) {
				Optional<Vec3> c = e.getBoundingBox().inflate(0.3).clip(pos, segEnd);
				if (c.isPresent()) {
					segEnd = c.get();
					hitEntity = true;
					break;
				}
			}
			pts.add(segEnd);
			if (blockHit || hitEntity) {
				end = segEnd;
				break;
			}
			pos = next;
			vel = vel.scale(0.99).subtract(0, gravity, 0);
		}

		int color = hitEntity ? 0xFFFF4455 : Theme.accent();
		for (int i = 1; i < pts.size(); i++) {
			Vec3 p0 = pts.get(i - 1);
			Vec3 p1 = pts.get(i);
			if (Projector.project(p0.x, p0.y, p0.z, a) && Projector.project(p1.x, p1.y, p1.z, b)) {
				Draw.line(g, (float) a[0], (float) a[1], (float) b[0], (float) b[1], color, width.getInt());
			}
		}
		if (landing.get() && end != null && Projector.projectBox(new AABB(end.x - 0.25, end.y - 0.25, end.z - 0.25, end.x + 0.25, end.y + 0.25, end.z + 0.25), rect)) {
			Draw.outline(g, (int) rect[0], (int) rect[1], (int) rect[2], (int) rect[3], color);
		}
	}
}
