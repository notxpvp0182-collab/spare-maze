package com.ahmed.sparemaze.axe;

import com.ahmed.sparemaze.config.AxeConfig;
import com.ahmed.sparemaze.config.ConfigManager;
import com.ahmed.sparemaze.input.SlotManager;
import com.ahmed.sparemaze.mace.MaceManager;
import com.ahmed.sparemaze.targeting.TargetManager;
import com.ahmed.sparemaze.util.HotbarUtils;
import com.ahmed.sparemaze.util.ItemUtils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;

/** Stun Slam: axe hit to knock the shield down, then the mace follow-up, then back to the previous slot. */
public class InstantSlamManager {
    private final SlotManager slotManager;
    private final TargetManager targetManager;
    private final ShieldBreakHandler breakHandler = new ShieldBreakHandler();

    private InstantSlamState state = InstantSlamState.IDLE;
    private int stageTicks = 0;
    private int cachedMaceSlot = -1;
    private boolean ownsRotation = false;

    public InstantSlamManager(SlotManager slotManager, TargetManager targetManager) {
        this.slotManager = slotManager;
        this.targetManager = targetManager;
    }

    public void triggerOrFallbackAxeMace(MinecraftClient client, MaceManager maceManager) {
        AxeConfig cfg = ConfigManager.getConfig().axe;
        if (client.player == null || client.world == null) {
            return;
        }
        if (!cfg.instantSlamEnabled) {
            maceManager.triggerAxeToMace(client);
            return;
        }
        if (state != InstantSlamState.IDLE || slotManager.isHoldingOverride()) {
            return;
        }

        int axeSlot = HotbarUtils.findItemInHotbar(client, ItemUtils::isAxe);
        int maceSlot = HotbarUtils.findItemInHotbar(client, ItemUtils::isMace);
        if (maceSlot == -1) {
            return;
        }

        LivingEntity target = targetManager.acquireTarget(client);
        boolean shieldUp = target != null && (!cfg.shieldDetection || ShieldDetector.isActivelyBlockingWithShield(target));

        if (axeSlot == -1 || !shieldUp) {
            if (cfg.fallbackAttackIfNoShield || axeSlot == -1) {
                maceManager.triggerAxeToMace(client);
            } else {
                targetManager.clearTarget();
            }
            return;
        }

        int restoreDelay = ConfigManager.getConfig().mace.restoreDelayTicks;
        this.cachedMaceSlot = maceSlot;
        slotManager.captureSpecificSlot(axeSlot);
        ownsRotation = targetManager.applyRotation(client, target, cfg.maxWaitShieldBreakTicks + restoreDelay + 2);

        state = InstantSlamState.WAITING_SHIELD_BREAK;
        if (!breakHandler.performAxeShieldStrike(client, slotManager, axeSlot, target)) {
            cancel(client);
            return;
        }
        stageTicks = 0;
    }

    public void tick(MinecraftClient client) {
        if (state == InstantSlamState.IDLE) {
            return;
        }

        AxeConfig cfg = ConfigManager.getConfig().axe;
        stageTicks++;

        if (state == InstantSlamState.WAITING_SHIELD_BREAK) {
            if (!targetManager.validateLockedTarget(client)) {
                cancel(client);
                return;
            }
            LivingEntity target = targetManager.getLockedTarget();
            boolean shieldDown = ShieldDetector.hasShieldBrokenOrDropped(target);
            if (stageTicks >= 1 && (shieldDown || stageTicks >= cfg.maxWaitShieldBreakTicks)) {
                breakHandler.performMaceFollowup(client, slotManager, cachedMaceSlot, target);
                state = InstantSlamState.RESTORING;
                stageTicks = 0;
            }
        } else if (state == InstantSlamState.RESTORING) {
            if (stageTicks >= ConfigManager.getConfig().mace.restoreDelayTicks) {
                cancel(client);
            }
        }
    }

    public void cancel(MinecraftClient client) {
        if (state != InstantSlamState.IDLE) {
            slotManager.restoreOriginalSlot(client, ConfigManager.getConfig().axe.restorePreviousSlot);
        }
        if (ownsRotation) {
            targetManager.releaseRotation();
        }
        ownsRotation = false;
        targetManager.clearTarget();
        state = InstantSlamState.IDLE;
        stageTicks = 0;
        cachedMaceSlot = -1;
    }

    public InstantSlamState getState() {
        return state;
    }
}
