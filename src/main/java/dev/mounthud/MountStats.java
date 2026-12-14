package dev.mounthud;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class MountStats {
	private static final double SPEED_TO_BPS = 42.15778758471;

	private static double smoothedSpeedBps;
	private static int trackedEntityId = -1;

	public static void tick(Minecraft mc) {
		if (mc.player == null) {
			reset();
			return;
		}

		Entity target = mc.player.getVehicle();
		if (target == null && mc.player.isFallFlying()) {
			target = mc.player;
		}

		if (target == null) {
			reset();
			return;
		}

		double dx = target.getX() - target.xo;
		double dy = target.getY() - target.yo;
		double dz = target.getZ() - target.zo;

		boolean vertical = target instanceof HappyGhast || target == mc.player;
		double tickDist = vertical
				? Math.sqrt(dx * dx + dy * dy + dz * dz)
				: Math.sqrt(dx * dx + dz * dz);
		double rawBps = tickDist * 20.0;

		if (target.getId() != trackedEntityId) {
			trackedEntityId = target.getId();
			smoothedSpeedBps = rawBps;
		} else {
			smoothedSpeedBps = smoothedSpeedBps * 0.7 + rawBps * 0.3;
		}
	}

	public static double getLiveSpeedBps() {
		return smoothedSpeedBps;
	}

	public static double getHorseSpeedBps(AbstractHorse horse) {
		return horse.getAttributeValue(Attributes.MOVEMENT_SPEED) * SPEED_TO_BPS;
	}

	public static double getHorseJumpBlocks(AbstractHorse horse) {
		double vel = horse.getAttributeValue(Attributes.JUMP_STRENGTH);
		double height = 0.0;
		// Mirror vanilla entity vertical tick physics (gravity 0.08, drag 0.98)
		while (vel > 0.0) {
			height += vel;
			vel = (vel - 0.08) * 0.98;
		}
		return height;
	}

	public static Entity findLookedAtMount(Minecraft mc, double range) {
		Entity cam = mc.getCameraEntity();
		if (cam == null || mc.level == null) {
			return null;
		}

		if (isInspectableMount(mc.crosshairPickEntity)) {
			return mc.crosshairPickEntity;
		}

		Vec3 eye = cam.getEyePosition(1.0F);
		Vec3 look = cam.getViewVector(1.0F);
		Vec3 end = eye.add(look.scale(range));

		double maxDistSq = range * range;
		if (mc.hitResult != null && mc.hitResult.getType() == HitResult.Type.BLOCK) {
			maxDistSq = Math.min(maxDistSq, mc.hitResult.getLocation().distanceToSqr(eye));
		}

		AABB box = cam.getBoundingBox().expandTowards(look.scale(range)).inflate(1.0);
		EntityHitResult hit = ProjectileUtil.getEntityHitResult(
				cam,
				eye,
				end,
				box,
				e -> !e.isSpectator() && e.isPickable() && isInspectableMount(e),
				maxDistSq
		);
		return hit != null ? hit.getEntity() : null;
	}

	public static boolean isInspectableMount(Entity entity) {
		return entity instanceof AbstractHorse || entity instanceof HappyGhast;
	}

	public static void reset() {
		smoothedSpeedBps = 0.0;
		trackedEntityId = -1;
	}
}
