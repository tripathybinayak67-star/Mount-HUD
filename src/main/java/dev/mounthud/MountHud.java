package dev.mounthud;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public final class MountHud implements ClientModInitializer {
	public static final String MOD_ID = "mounthud";

	public static MountHudConfig config;
	public static KeyMapping freeLookKey;
	public static KeyMapping toggleHudKey;

	@Override
	public void onInitializeClient() {
		config = MountHudConfig.load();

		KeyMapping.Category category = KeyMapping.Category.register(
				Identifier.fromNamespaceAndPath(MOD_ID, "general")
		);

		freeLookKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.mounthud.freelook",
				InputConstants.KEY_LALT,
				category
		));

		toggleHudKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.mounthud.toggle_hud",
				InputConstants.KEY_H,
				category
		));

		ClientTickEvents.END_CLIENT_TICK.register(this::onEndTick);

		HudElementRegistry.attachElementAfter(
				VanillaHudElements.CROSSHAIR,
				Identifier.fromNamespaceAndPath(MOD_ID, "overlay"),
				MountHudRenderer::render
		);
	}

	private void onEndTick(Minecraft mc) {
		if (mc.player == null || mc.level == null) {
			FreeLookState.reset();
			ElytraAlert.reset();
			MountStats.reset();
			return;
		}

		while (toggleHudKey.consumeClick()) {
			config.hudEnabled = !config.hudEnabled;
			config.save();
			mc.player.sendOverlayMessage(
					Component.literal("MountHUD " + (config.hudEnabled ? "enabled" : "disabled"))
			);
		}

		FreeLookState.tick(mc);
		ElytraAlert.tick(mc);
		MountStats.tick(mc);
	}
}
