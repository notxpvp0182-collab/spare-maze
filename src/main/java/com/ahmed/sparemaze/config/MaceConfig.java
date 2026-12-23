package com.ahmed.sparemaze.config;

public class MaceConfig {
    public boolean swordToMaceEnabled = true;
    public boolean axeToMaceEnabled = true;
    public boolean spearToMaceEnabled = true;
    public boolean restorePreviousSlot = true;
    /** Ticks between selecting the mace and attacking (0 = same tick). */
    public int switchDelayTicks = 0;
    /** Ticks after the attack before the previous slot is restored. */
    public int restoreDelayTicks = 2;
}
