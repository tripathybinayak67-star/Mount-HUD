package dev.mounthud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class MountHudRenderer {
	private static final int BG_COLOR = 0x9010141A;
	private static final int BORDER_COLOR = 0x55FFFFFF;
	private static final int TEXT_MAIN = 0xFFF2F5F8;
	private static final int TEXT_MUTED = 0xFFAAB4C0;
	private static final int COLOR_GREAT = 0xFF55FF88;
	private static final int COLOR_GOOD = 0xFFFFE066;
	private static final int COLOR_WARN = 0xFFFF9944;
	private static final int COLOR_CRIT = 0xFFFF4D4D;

	public static void render(GuiGraphicsExtractor graphics) {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		if (player == null || !MountHud.config.hudEnabled) {
			return;
		}

		Font font = mc.font;
		int w = graphics.guiWidth();
		int h = graphics.guiHeight();

		if (MountHud.config.showElytraHud) {
			renderElytraBadge(graphics, font, player, w, h);
		}

		Entity vehicle = player.getVehicle();
		if (vehicle != null && MountHud.config.showMountTelemetry) {
			renderRidingPanel(graphics, font, vehicle, w, h);
		} else if (vehicle == null && MountHud.config.showHorseStats) {
			Entity target = MountStats.findLookedAtMount(mc, MountHud.config.inspectRange);
			if (target instanceof AbstractHorse horse) {
				renderHorseInspectCard(graphics, font, horse, w, h);
			} else if (target instanceof HappyGhast ghast) {
				renderGhastInspectCard(graphics, font, ghast, w, h);
			}
		}
	}

	private static void renderElytraBadge(GuiGraphicsExtractor graphics, Font font, LocalPlayer player, int w, int h) {
		ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
		if (!chest.is(Items.ELYTRA) || !chest.isDamageableItem()) {
			return;
		}

		int max = chest.getMaxDamage();
		int remaining = Math.max(0, max - chest.getDamageValue());
		float pct = (remaining * 100.0F) / max;
		int pctInt = Math.round(pct);

		int color;
		if (pct <= MountHud.config.elytraAlertPercent) {
			boolean pulse = (System.currentTimeMillis() / 260L) % 2 == 0;
			color = pulse ? COLOR_CRIT : 0xFFFFB3B3;
		} else if (pct <= 25.0F) {
			color = COLOR_WARN;
		} else if (pct <= 50.0F) {
			color = COLOR_GOOD;
		} else {
			color = COLOR_GREAT;
		}

		String label = pctInt + "% (" + remaining + ")";
		int x = w / 2 + 12;
		int y = h / 2 - 4;
		int textW = font.width(label);

		graphics.fill(x - 3, y - 2, x + textW + 3, y + 11, BG_COLOR);
		graphics.text(font, label, x, y, color, true);

		int barX = x - 1;
		int barY = y + 9;
		int barW = textW + 2;
		int filled = Math.max(0, Math.min(barW, Math.round(barW * (remaining / (float) max))));
		graphics.fill(barX, barY, barX + barW, barY + 1, 0x66000000);
		graphics.fill(barX, barY, barX + filled, barY + 1, color);
	}

	private static void renderHorseInspectCard(GuiGraphicsExtractor graphics, Font font, AbstractHorse horse, int w, int h) {
		double speedBps = MountStats.getHorseSpeedBps(horse);
		double jumpBlocks = MountStats.getHorseJumpBlocks(horse);
		double hearts = horse.getMaxHealth() * 0.5;

		String title = horse.getDisplayName().getString();
		String tag = horse.isTamed() ? "Tamed" : "Untamed";

		List<HudLine> lines = new ArrayList<>(4);
		lines.add(new HudLine(title + " [" + tag + "]", horse.isTamed() ? COLOR_GREAT : TEXT_MAIN));
		lines.add(new HudLine(
				String.format(Locale.ROOT, "Speed: %.2f b/s", speedBps),
				rateRange(speedBps, 4.74, 14.23)
		));
		lines.add(new HudLine(
				String.format(Locale.ROOT, "Jump:  %.2f b", jumpBlocks),
				rateRange(jumpBlocks, 1.08, 5.29)
		));
		lines.add(new HudLine(
				String.format(Locale.ROOT, "HP:    %.1f \u2665", hearts),
				rateRange(hearts, 7.5, 15.0)
		));

		drawCard(graphics, font, lines, w / 2, h / 2 + 18);
	}

	private static void renderGhastInspectCard(GuiGraphicsExtractor graphics, Font font, HappyGhast ghast, int w, int h) {
		boolean harnessed = !ghast.getItemBySlot(EquipmentSlot.BODY).isEmpty();
		int riders = ghast.getPassengers().size();
		double hearts = ghast.getHealth() * 0.5;
		double maxHearts = ghast.getMaxHealth() * 0.5;

		List<HudLine> lines = new ArrayList<>(3);
		lines.add(new HudLine(
				ghast.getDisplayName().getString() + (harnessed ? " [Harnessed]" : " [No Harness]"),
				harnessed ? COLOR_GREAT : TEXT_MUTED
		));
		lines.add(new HudLine(
				String.format(Locale.ROOT, "Riders: %d/4  |  HP: %.0f/%.0f \u2665", riders, hearts, maxHearts),
				TEXT_MAIN
		));

		drawCard(graphics, font, lines, w / 2, h / 2 + 18);
	}

	private static void renderRidingPanel(GuiGraphicsExtractor graphics, Font font, Entity vehicle, int w, int h) {
		double liveBps = MountStats.getLiveSpeedBps();
		List<HudLine> lines = new ArrayList<>(4);

		if (vehicle instanceof AbstractHorse horse) {
			double maxBps = MountStats.getHorseSpeedBps(horse);
			double jumpBlocks = MountStats.getHorseJumpBlocks(horse);
			lines.add(new HudLine(
					String.format(Locale.ROOT, "%.1f / %.2f b/s", liveBps, maxBps),
					TEXT_MAIN
			));
			lines.add(new HudLine(
					String.format(Locale.ROOT, "Jump: %.2f b  |  HP: %.0f/%.0f", jumpBlocks, horse.getHealth() * 0.5, horse.getMaxHealth() * 0.5),
					TEXT_MUTED
			));
		} else if (vehicle instanceof HappyGhast ghast) {
			lines.add(new HudLine(
					String.format(Locale.ROOT, "Happy Ghast  %.1f b/s", liveBps),
					TEXT_MAIN
			));
			lines.add(new HudLine(
					String.format(Locale.ROOT, "Y: %d  |  Riders: %d/4", Math.round(ghast.getY()), ghast.getPassengers().size()),
					TEXT_MUTED
			));
		} else if (vehicle instanceof AbstractBoat) {
			lines.add(new HudLine(
					String.format(Locale.ROOT, "Boat  %.1f b/s", liveBps),
					TEXT_MAIN
			));
			if (MountHud.config.unlockBoatCamera) {
				lines.add(new HudLine("360\u00B0 Look Unlocked", COLOR_GREAT));
			}
		} else {
			lines.add(new HudLine(
					String.format(Locale.ROOT, "%s  %.1f b/s", vehicle.getDisplayName().getString(), liveBps),
					TEXT_MAIN
			));
		}

		if (FreeLookState.isActive()) {
			lines.add(new HudLine("FREE LOOK", COLOR_GOOD));
		}

		drawCard(graphics, font, lines, w / 2, h - 72);
	}

	private static void drawCard(GuiGraphicsExtractor graphics, Font font, List<HudLine> lines, int centerX, int topY) {
		int maxW = 0;
		for (HudLine line : lines) {
			maxW = Math.max(maxW, font.width(line.text));
		}

		int padX = 6;
		int padY = 4;
		int lineH = 10;
		int boxW = maxW + padX * 2;
		int boxH = lines.size() * lineH + padY * 2 - 2;
		int left = centerX - boxW / 2;

		graphics.fill(left, topY, left + boxW, topY + boxH, BG_COLOR);
		graphics.fill(left, topY, left + boxW, topY + 1, BORDER_COLOR);

		int y = topY + padY;
		for (HudLine line : lines) {
			graphics.text(font, line.text, left + padX, y, line.color, true);
			y += lineH;
		}
	}

	private static int rateRange(double value, double min, double max) {
		double t = (value - min) / (max - min);
		if (t >= 0.78) {
			return COLOR_GREAT;
		}
		if (t >= 0.50) {
			return COLOR_GOOD;
		}
		if (t >= 0.25) {
			return COLOR_WARN;
		}
		return COLOR_CRIT;
	}

	private record HudLine(String text, int color) {
	}
}
