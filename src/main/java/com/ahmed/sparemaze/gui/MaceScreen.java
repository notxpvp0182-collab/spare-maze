package com.ahmed.sparemaze.gui;

import com.ahmed.sparemaze.config.ConfigManager;
import com.ahmed.sparemaze.config.MaceConfig;
import com.ahmed.sparemaze.controls.KeybindManager.Action;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class MaceScreen extends BaseSettingsScreen {
    public MaceScreen(Screen parent) {
        super(Text.translatable("screen.sparemaze.mace"), parent);
    }

    @Override
    protected void buildEntries() {
        MaceConfig cfg = ConfigManager.getConfig().mace;

        addHeader("Modules");
        addBooleanToggle("Sword -> Mace", () -> cfg.swordToMaceEnabled, val -> cfg.swordToMaceEnabled = val);
        addBooleanToggle("Axe -> Mace", () -> cfg.axeToMaceEnabled, val -> cfg.axeToMaceEnabled = val);
        addBooleanToggle("Spear -> Mace", () -> cfg.spearToMaceEnabled, val -> cfg.spearToMaceEnabled = val);

        addHeader("Action Timing");
        addIntSlider("Switch Delay (ticks)", 0, 10, () -> cfg.switchDelayTicks, val -> cfg.switchDelayTicks = val);
        addIntSlider("Restore Delay (ticks)", 1, 20, () -> cfg.restoreDelayTicks, val -> cfg.restoreDelayTicks = val);
        addBooleanToggle("Restore Previous Slot", () -> cfg.restorePreviousSlot, val -> cfg.restorePreviousSlot = val);

        addHeader("Keybinds");
        addKeybindRow(Action.SWORD_TO_MACE);
        addKeybindRow(Action.SPEAR_TO_MACE);
        addHeader("Axe -> Mace shares the Stun Slam key");
        addKeybindRow(Action.AXE_TO_MACE);
    }
}
