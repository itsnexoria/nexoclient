package net.nexoria.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import net.minecraft.client.renderer.SectionOcclusionGraph;
import net.minecraft.client.renderer.chunk.SectionMesh;
import net.minecraft.core.Direction;
import net.nexoria.client.modules.Xray;

/**
 * Xray: vanilla "cave culling" skips chunk sections that look sealed off underground. With the terrain hidden
 * those sections hold exactly the ores we want, so while Xray is on every section counts as see-through.
 */
@Mixin(SectionOcclusionGraph.class)
public abstract class SectionOcclusionGraphMixin {
	@Redirect(
		method = "runUpdates",
		at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/chunk/SectionMesh;facesCanSeeEachother(Lnet/minecraft/core/Direction;Lnet/minecraft/core/Direction;)Z"),
		require = 0)
	private boolean nexo$facesCanSeeEachother(SectionMesh mesh, Direction from, Direction to) {
		return Xray.active() || mesh.facesCanSeeEachother(from, to);
	}
}
