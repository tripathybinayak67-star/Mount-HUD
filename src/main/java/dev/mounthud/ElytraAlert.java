package dev.mounthud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class ElytraAlert {
	private static final int REPEAT_INTERVAL_TICKS = 60;

	private static boolean lowNotified;
	private static int repeatCooldown;
	private static int secondBeepDelay = -1;

	public static void tick(Minecraft mc) {
		if (mc.player == null || !MountHud.config.showElytraHud) {
			reset();
			return;
		}

		if (secondBeepDelay > 0) {
			secondBeepDelay--;
		} else if (secondBeepDelay == 0) {
			secondBeepDelay = -1;
			playBeep(mc, 2.0F);
		}

		ItemStack chest = mc.player.getItemBySlot(EquipmentSlot.CHEST);
		if (!chest.is(Items.ELYTRA) || !chest.isDamageableItem()) {
			reset();
			return;
		}

		int max = chest.getMaxDamage();
		int remaining = Math.max(0, max - chest.getDamageValue());
		float pct = (remaining * 100.0F) / max;

		if (pct <= MountHud.config.elytraAlertPercent) {
			if (!lowNotified) {
				lowNotified = true;
				repeatCooldown = REPEAT_INTERVAL_TICKS;
				triggerDoubleBeep(mc);
			} else if (mc.player.isFallFlying()) {
				if (repeatCooldown > 0) {
					repeatCooldown--;
				} else {
					repeatCooldown = REPEAT_INTERVAL_TICKS;
					triggerDoubleBeep(mc);
				}
			}
		} else {
			lowNotified = false;
			repeatCooldown = 0;
		}
	}

	private static void triggerDoubleBeep(Minecraft mc) {
		playBeep(mc, 1.7F);
		secondBeepDelay = 4;
	}

	private static void playBeep(Minecraft mc, float pitch) {
		float vol = MountHud.config.elytraAlertVolume;
		if (vol <= 0.0F) {
			return;
		}
		mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_PLING, pitch, vol));
	}

	public static void reset() {
		lowNotified = false;
		repeatCooldown = 0;
		secondBeepDelay = -1;
	}
}
