package com.ahmed.sparemaze.config;

public class SpearConfig {
    public boolean spearLungeEnabled = true;
    public int preferredBaseSlot = 0; // 0 = current slot, 1-9 = fixed hotbar slot
    public int preferredSpearSlot = 0; // 0 = auto detect, 1-9 = fixed hotbar slot
    public boolean automaticSpearDetection = true;
    public boolean requireLungeEnchantment = false;
    public boolean validateConditions = true; // hunger, water, gliding checks
    public boolean restorePreviousSlot = true;
    public boolean holdToRepeat = false;
    public int switchDelayTicks = 0;
    public int restoreDelayTicks = 2;
}
