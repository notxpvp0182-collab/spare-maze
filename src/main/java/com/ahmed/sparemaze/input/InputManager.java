package com.ahmed.sparemaze.input;

import com.ahmed.sparemaze.mixin.MinecraftClientAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;

public final class InputManager {
    private InputManager() {}

    public static void performLeftClickAttack(MinecraftClient client, Entity explicitTarget) {
        if (client.player == null || client.interactionManager == null) {
            return;
        }
        if (explicitTarget != null && explicitTarget.isAlive()) {
            client.interactionManager.attackEntity(client.player, explicitTarget);
            client.player.swingHand(Hand.MAIN_HAND);
        } else {
            ((MinecraftClientAccessor) client).invokeDoAttack();
        }
    }

    public static boolean performSpearLungeJab(MinecraftClient client) {
        if (client.player == null || client.interactionManager == null) {
            return false;
        }

        // Aiming at a block would start mining it instead of lunging, so present the click as a miss.
        HitResult originalHit = client.crosshairTarget;
        if (originalHit != null && originalHit.getType() == HitResult.Type.BLOCK) {
            BlockHitResult bhr = (BlockHitResult) originalHit;
            client.crosshairTarget = BlockHitResult.createMissed(bhr.getPos(), bhr.getSide(), bhr.getBlockPos());
        }

        boolean attacked;
        try {
            attacked = ((MinecraftClientAccessor) client).invokeDoAttack();
        } finally {
            client.crosshairTarget = originalHit;
        }
        return attacked;
    }

    public static void performUseItem(MinecraftClient client) {
        if (client.player == null || client.interactionManager == null) {
            return;
        }
        ((MinecraftClientAccessor) client).invokeDoItemUse();
    }
}
