package com.ahmed.sparemaze.mace;

import com.ahmed.sparemaze.config.MaceConfig;
import com.ahmed.sparemaze.input.SlotManager;
import com.ahmed.sparemaze.targeting.TargetManager;
import com.ahmed.sparemaze.util.ItemUtils;
import net.minecraft.item.ItemStack;

public class SwordMaceHandler extends MaceStrikeHandler {
    public SwordMaceHandler(SlotManager slotManager, TargetManager targetManager) {
        super(slotManager, targetManager);
    }

    @Override
    protected boolean isEnabled(MaceConfig cfg) {
        return cfg.swordToMaceEnabled;
    }

    @Override
    protected boolean isSourceItem(ItemStack stack) {
        return ItemUtils.isSword(stack);
    }
}
