package dev.mounthud.mixin;

import dev.mounthud.MountHud;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractBoat.class)
public abstract class AbstractBoatMixin {
	@Inject(method = "clampRotation", at = @At("HEAD"), cancellable = true)
	private void mounthud$unlockBoatYaw(Entity passenger, CallbackInfoReturnable<Float> cir) {
		if (MountHud.config != null && MountHud.config.unlockBoatCamera && passenger instanceof LocalPlayer) {
			passenger.setYBodyRot(((AbstractBoat) (Object) this).getYRot());
			cir.setReturnValue(0.0F);
		}
	}
}
