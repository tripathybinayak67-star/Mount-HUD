package dev.mounthud;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class MountHudConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("mounthud.json");

	public boolean hudEnabled = true;
	public boolean showHorseStats = true;
	public boolean showMountTelemetry = true;
	public boolean showElytraHud = true;
	public int elytraAlertPercent = 10;
	public float elytraAlertVolume = 1.0F;
	public boolean unlockBoatCamera = true;
	public boolean mountFreeLookEnabled = true;
	public double inspectRange = 10.0;

	public static MountHudConfig load() {
		if (Files.exists(FILE)) {
			try {
				MountHudConfig parsed = GSON.fromJson(Files.readString(FILE), MountHudConfig.class);
				if (parsed != null) {
					parsed.clamp();
					return parsed;
				}
			} catch (Exception ignored) {
			}
		}
		MountHudConfig defaults = new MountHudConfig();
		defaults.save();
		return defaults;
	}

	public void save() {
		clamp();
		try {
			Files.createDirectories(FILE.getParent());
			Files.writeString(FILE, GSON.toJson(this));
		} catch (IOException ignored) {
		}
	}

	private void clamp() {
		elytraAlertPercent = Math.max(1, Math.min(50, elytraAlertPercent));
		elytraAlertVolume = Math.max(0.0F, Math.min(2.0F, elytraAlertVolume));
		inspectRange = Math.max(3.0, Math.min(24.0, inspectRange));
	}
}
