package com.ahmed.sparemaze.targeting;

import com.ahmed.sparemaze.config.ConfigManager;
import com.ahmed.sparemaze.config.TargetingConfig;
import com.ahmed.sparemaze.input.RotationController;
import com.ahmed.sparemaze.util.EntityUtils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.List;

public class TargetManager {
    private final RotationController rotationController;
    private LivingEntity lockedTarget = null;

    public TargetManager(RotationController rotationController) {
        this.rotationController = rotationController;
    }

    /**
     * Order of preference: the entity under the crosshair, then (if enabled) the best eligible entity inside the
     * detection range according to the configured priority. Returns null when nothing qualifies.
     */
    public LivingEntity acquireTarget(MinecraftClient client) {
        lockedTarget = null;
        if (client.player == null || client.world == null) {
            return null;
        }
        TargetingConfig cfg = ConfigManager.getConfig().targeting;
        double max = TargetValidator.maxRange(client);

        if (client.crosshairTarget != null && client.crosshairTarget.getType() == HitResult.Type.ENTITY) {
            Entity hit = ((EntityHitResult) client.crosshairTarget).getEntity();
            if (TargetValidator.isValidCombatTarget(client, hit, max)) {
                lockedTarget = (LivingEntity) hit;
                return lockedTarget;
            }
        }

        LivingEntity aimed = EntityUtils.findCrosshairLivingTarget(client, max);
        if (aimed != null && TargetValidator.isValidCombatTarget(client, aimed, max)) {
            lockedTarget = aimed;
            return lockedTarget;
        }

        if (cfg.autoTargetSelection) {
            lockedTarget = findBest(client, cfg);
        }
        return lockedTarget;
    }

    private LivingEntity findBest(MinecraftClient client, TargetingConfig cfg) {
        double range = TargetValidator.detectionRange(client);
        Vec3d eye = client.player.getEyePos();
        Vec3d look = client.player.getRotationVec(1.0f);
        Box search = client.player.getBoundingBox().expand(range + 1.0);
        List<LivingEntity> candidates = client.world.getEntitiesByClass(
            LivingEntity.class, search, e -> TargetValidator.isEligibleForAuto(client, e, range));

        LivingEntity best = null;
        double bestScore = Double.MAX_VALUE;
        for (LivingEntity candidate : candidates) {
            double distance = TargetValidator.distanceToHitbox(eye, candidate.getBoundingBox());
            double score;
            switch (cfg.priority) {
                case LOWEST_HEALTH -> score = candidate.getHealth() * 100.0 + distance;
                case CLOSEST_TO_CROSSHAIR -> {
                    Vec3d toTarget = candidate.getBoundingBox().getCenter().subtract(eye).normalize();
                    score = -look.dotProduct(toTarget) * 100.0 + distance * 0.01;
                }
                default -> score = distance;
            }
            if (score < bestScore) {
                bestScore = score;
                best = candidate;
            }
        }
        return best;
    }

    public boolean validateLockedTarget(MinecraftClient client) {
        if (lockedTarget == null) {
            return false;
        }
        if (!TargetValidator.isValidCombatTarget(client, lockedTarget, TargetValidator.maxRange(client))) {
            lockedTarget = null;
            return false;
        }
        return true;
    }

    /** Applies the configured rotation behaviour. Returns true if this call took over the camera. */
    public boolean applyRotation(MinecraftClient client, LivingEntity target, int ticks) {
        return rotationController.faceEntity(client, target, ConfigManager.getConfig().targeting.rotation, ticks);
    }

    public void releaseRotation() {
        rotationController.releaseLock();
    }

    public LivingEntity getLockedTarget() {
        return lockedTarget;
    }

    public void clearTarget() {
        this.lockedTarget = null;
    }
}
