package com.ahmed.sparemaze.mace;

import com.ahmed.sparemaze.config.ConfigManager;
import com.ahmed.sparemaze.config.MaceConfig;
import com.ahmed.sparemaze.input.InputManager;
import com.ahmed.sparemaze.input.SlotManager;
import com.ahmed.sparemaze.targeting.TargetManager;
import com.ahmed.sparemaze.util.HotbarUtils;
import com.ahmed.sparemaze.util.ItemUtils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;

/**
 * Shared "switch to the mace, hit the target, switch back" sequence. Sword, axe and spear variants only
 * differ in which item they return to and which config switch enables them.
 */
public abstract class MaceStrikeHandler {
    private final SlotManager slotManager;
    private final TargetManager targetManager;

    private MaceState state = MaceState.IDLE;
    private int stageTicks = 0;
    private LivingEntity target = null;
    private boolean ownsRotation = false;

    protected MaceStrikeHandler(SlotManager slotManager, TargetManager targetManager) {
        this.slotManager = slotManager;
        this.targetManager = targetManager;
    }

    protected abstract boolean isEnabled(MaceConfig cfg);

    protected abstract boolean isSourceItem(ItemStack stack);

    public void execute(MinecraftClient client) {
        MaceConfig cfg = ConfigManager.getConfig().mace;
        if (!isEnabled(cfg) || client.player == null || client.world == null
            || state != MaceState.IDLE || slotManager.isHoldingOverride()) {
            return;
        }

        int maceSlot = HotbarUtils.findItemInHotbar(client, ItemUtils::isMace);
        if (maceSlot == -1) {
            return;
        }

        target = targetManager.acquireTarget(client);
        if (target == null && ConfigManager.getConfig().targeting.requireTarget) {
            return;
        }

        int sourceSlot = HotbarUtils.findItemInHotbar(client, this::isSourceItem);
        slotManager.captureSpecificSlot(sourceSlot != -1 ? sourceSlot : HotbarUtils.getSelectedSlot(client));
        slotManager.switchToSlot(client, maceSlot);
        ownsRotation = targetManager.applyRotation(client, target, cfg.switchDelayTicks + cfg.restoreDelayTicks + 2);

        stageTicks = 0;
        if (cfg.switchDelayTicks <= 0) {
            strike(client);
            state = MaceState.RESTORING;
        } else {
            state = MaceState.SWITCHING;
        }
    }

    public void tick(MinecraftClient client) {
        MaceConfig cfg = ConfigManager.getConfig().mace;
        if (state == MaceState.SWITCHING) {
            if (++stageTicks >= cfg.switchDelayTicks) {
                strike(client);
                state = MaceState.RESTORING;
                stageTicks = 0;
            }
        } else if (state == MaceState.RESTORING) {
            if (++stageTicks >= cfg.restoreDelayTicks) {
                finish(client);
            }
        }
    }

    private void strike(MinecraftClient client) {
        if (target != null && !targetManager.validateLockedTarget(client)) {
            return; // target died or left range during the switch delay: skip the hit, still restore
        }
        InputManager.performLeftClickAttack(client, target);
    }

    private void finish(MinecraftClient client) {
        slotManager.restoreOriginalSlot(client, ConfigManager.getConfig().mace.restorePreviousSlot);
        if (ownsRotation) {
            targetManager.releaseRotation();
        }
        ownsRotation = false;
        target = null;
        targetManager.clearTarget();
        state = MaceState.IDLE;
        stageTicks = 0;
    }

    public void cancel(MinecraftClient client) {
        if (state != MaceState.IDLE) {
            finish(client);
        }
    }

    public MaceState getState() {
        return state;
    }
}
