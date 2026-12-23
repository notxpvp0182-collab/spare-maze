package com.ahmed.sparemaze.config;

/** Stun Slam (axe shield break followed by a mace hit). */
public class AxeConfig {
    public boolean instantSlamEnabled = true;
    /** ON: only strike with the axe when the target is blocking. OFF: always run the full combo. */
    public boolean shieldDetection = true;
    /** If the target is not blocking, still hit with the mace. */
    public boolean fallbackAttackIfNoShield = true;
    public boolean restorePreviousSlot = true;
    public boolean holdToRepeat = true;
    /** Max ticks to wait for the shield to drop before the mace hit goes out anyway. */
    public int maxWaitShieldBreakTicks = 3;
}
