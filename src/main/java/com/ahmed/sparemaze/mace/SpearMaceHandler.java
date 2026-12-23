package com.ahmed.sparemaze.mace;

import com.ahmed.sparemaze.config.MaceConfig;
import com.ahmed.sparemaze.input.SlotManager;
import com.ahmed.sparemaze.targeting.TargetManager;
import com.ahmed.sparemaze.util.ItemUtils;
import net.minecraft.item.ItemStack;

public class SpearMaceHandler extends MaceStrikeHandler {
    public SpearMaceHandler(SlotManager slotManager, TargetManager targetManager) {
        super(slotManager, targetManager);
    }

    @Override
    protected boolean isEnabled(MaceConfig cfg) {
        return cfg.spearToMaceEnabled;
    }

    @Override
    protected boolean isSourceItem(ItemStack stack) {
        return ItemUtils.isSpear(stack);
    }
}
