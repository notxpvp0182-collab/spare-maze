package com.ahmed.sparemaze.targeting;

import com.ahmed.sparemaze.config.ConfigManager;
import com.ahmed.sparemaze.config.TargetingConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class TargetValidator {
    private TargetValidator() {}

    /** Largest distance (to the target hitbox) any module may attack from. */
    public static double maxRange(MinecraftClient client) {
        TargetingConfig cfg = ConfigManager.getConfig().targeting;
        double range = cfg.maxTargetingRange;
        if (cfg.clampToServerReach && client.player != null) {
            // The server only accepts hits inside the player's entity interaction range; never assume more.
            range = Math.min(range, client.player.getEntityInteractionRange());
        }
        return range;
    }

    /** Distance used by automatic target search. */
    public static double detectionRange(MinecraftClient client) {
        return Math.min(ConfigManager.getConfig().targeting.detectionRange, maxRange(client));
    }

    /** Shortest distance from a point to a box, which is how the server measures melee reach. */
    public static double distanceToHitbox(Vec3d point, Box box) {
        double dx = Math.max(Math.max(box.minX - point.x, 0.0), point.x - box.maxX);
        double dy = Math.max(Math.max(box.minY - point.y, 0.0), point.y - box.maxY);
        double dz = Math.max(Math.max(box.minZ - point.z, 0.0), point.z - box.maxZ);
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    public static boolean isValidCombatTarget(MinecraftClient client, Entity entity, double range) {
        if (client.player == null || client.world == null || entity == null) {
            return false;
        }
        if (entity == client.player || !entity.isAlive() || entity.isRemoved()) {
            return false;
        }
        if (!(entity instanceof LivingEntity living) || living.isDead() || entity.isSpectator()) {
            return false;
        }
        return distanceToHitbox(client.player.getEyePos(), entity.getBoundingBox()) <= range;
    }

    /** Extra filters that only apply to automatically chosen targets (the crosshair target is always the player's choice). */
    public static boolean isEligibleForAuto(MinecraftClient client, LivingEntity entity, double range) {
        if (!isValidCombatTarget(client, entity, range)) {
            return false;
        }
        TargetingConfig cfg = ConfigManager.getConfig().targeting;
        if (entity instanceof ArmorStandEntity || client.player.isTeammate(entity)) {
            return false;
        }
        if (entity instanceof TameableEntity pet && pet.isTamed() && pet.isOwner(client.player)) {
            return false;
        }
        boolean typeAllowed;
        if (entity instanceof PlayerEntity) {
            typeAllowed = cfg.targetPlayers;
        } else if (entity instanceof Monster) {
            typeAllowed = cfg.targetHostiles;
        } else {
            typeAllowed = cfg.targetPassives;
        }
        if (!typeAllowed) {
            return false;
        }
        return !cfg.requireLineOfSight || client.player.canSee(entity);
    }
}
