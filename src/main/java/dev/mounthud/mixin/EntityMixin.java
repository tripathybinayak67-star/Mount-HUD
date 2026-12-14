package dev.mounthud.mixin;

import dev.mounthud.FreeLookState;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityMixin {
	@Inject(method = "turn", at = @At("HEAD"), cancellable = true)
	private void mounthud$captureFreeLookTurn(double yRotDelta, double xRotDelta, CallbackInfo ci) {
		if ((Object) this instanceof LocalPlayer && FreeLookState.isActive()) {
			FreeLookState.addDelta(yRotDelta, xRotDelta);
			ci.cancel();
		}
	}
}
