package dev.mounthud.mixin;

import dev.mounthud.FreeLookState;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Camera.class)
public abstract class CameraMixin {
	@Redirect(
			method = "alignWithEntity",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getViewYRot(F)F")
	)
	private float mounthud$redirectCameraYaw(Entity entity, float partialTick) {
		return FreeLookState.isActive() ? FreeLookState.getYaw() : entity.getViewYRot(partialTick);
	}

	@Redirect(
			method = "alignWithEntity",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getViewXRot(F)F")
	)
	private float mounthud$redirectCameraPitch(Entity entity, float partialTick) {
		return FreeLookState.isActive() ? FreeLookState.getPitch() : entity.getViewXRot(partialTick);
	}
}
