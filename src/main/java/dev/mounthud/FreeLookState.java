package dev.mounthud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

public final class FreeLookState {
	private static boolean active;
	private static float yaw;
	private static float pitch;

	public static boolean isActive() {
		return active;
	}

	public static float getYaw() {
		return yaw;
	}

	public static float getPitch() {
		return pitch;
	}

	public static void tick(Minecraft mc) {
		LocalPlayer player = mc.player;
		if (player == null || !MountHud.config.mountFreeLookEnabled || mc.gui.screen() != null) {
			active = false;
			return;
		}

		boolean shouldBeActive = player.isPassenger() && MountHud.freeLookKey.isDown();
		if (shouldBeActive && !active) {
			yaw = player.getYRot();
			pitch = player.getXRot();
		}
		active = shouldBeActive;
	}

	public static void addDelta(double yawDelta, double pitchDelta) {
		yaw += (float) yawDelta * 0.15F;
		pitch = Math.clamp(pitch + (float) pitchDelta * 0.15F, -90.0F, 90.0F);
	}

	public static void reset() {
		active = false;
	}
}
