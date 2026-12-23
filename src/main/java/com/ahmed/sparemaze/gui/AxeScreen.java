package com.ahmed.sparemaze.gui;

import com.ahmed.sparemaze.config.AxeConfig;
import com.ahmed.sparemaze.config.ConfigManager;
import com.ahmed.sparemaze.controls.KeybindManager.Action;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Stun Slam: axe shield break, then mace follow-up. */
public class AxeScreen extends BaseSettingsScreen {
    public AxeScreen(Screen parent) {
        super(Text.translatable("screen.sparemaze.axe"), parent);
    }

    @Override
    protected void buildEntries() {
        AxeConfig cfg = ConfigManager.getConfig().axe;

        addHeader("Stun Slam");
        addBooleanToggle("Stun Slam", () -> cfg.instantSlamEnabled, val -> cfg.instantSlamEnabled = val);
        addBooleanToggle("Shield Detection", () -> cfg.shieldDetection, val -> cfg.shieldDetection = val);
        addBooleanToggle("Mace Hit If No Shield", () -> cfg.fallbackAttackIfNoShield, val -> cfg.fallbackAttackIfNoShield = val);
        addBooleanToggle("Hold Key To Repeat", () -> cfg.holdToRepeat, val -> cfg.holdToRepeat = val);

        addHeader("Action Timing");
        addIntSlider("Max Shield Wait (ticks)", 1, 20, () -> cfg.maxWaitShieldBreakTicks, val -> cfg.maxWaitShieldBreakTicks = val);
        addBooleanToggle("Restore Previous Slot", () -> cfg.restorePreviousSlot, val -> cfg.restorePreviousSlot = val);

        addHeader("Keybind");
        addKeybindRow(Action.AXE_TO_MACE);
    }
}
