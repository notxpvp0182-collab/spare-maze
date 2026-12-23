package com.ahmed.sparemaze.gui;

import com.ahmed.sparemaze.config.ConfigManager;
import com.ahmed.sparemaze.config.SpearConfig;
import com.ahmed.sparemaze.controls.KeybindManager.Action;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class SpearScreen extends BaseSettingsScreen {
    public SpearScreen(Screen parent) {
        super(Text.translatable("screen.sparemaze.spear"), parent);
    }

    @Override
    protected void buildEntries() {
        SpearConfig cfg = ConfigManager.getConfig().spear;

        addHeader("Spear Lunge");
        addBooleanToggle("Spear Lunge", () -> cfg.spearLungeEnabled, val -> cfg.spearLungeEnabled = val);
        addBooleanToggle("Check Vanilla Conditions", () -> cfg.validateConditions, val -> cfg.validateConditions = val);
        addBooleanToggle("Hold Key To Repeat", () -> cfg.holdToRepeat, val -> cfg.holdToRepeat = val);

        addHeader("Spear Selection");
        addBooleanToggle("Automatic Spear Detection", () -> cfg.automaticSpearDetection, val -> cfg.automaticSpearDetection = val);
        addBooleanToggle("Require Lunge Enchantment", () -> cfg.requireLungeEnchantment, val -> cfg.requireLungeEnchantment = val);
        addIntSlider("Spear Slot (0 = Auto)", 0, 9, () -> cfg.preferredSpearSlot, val -> cfg.preferredSpearSlot = val);
        addIntSlider("Return Slot (0 = Current)", 0, 9, () -> cfg.preferredBaseSlot, val -> cfg.preferredBaseSlot = val);

        addHeader("Action Timing");
        addIntSlider("Switch Delay (ticks)", 0, 10, () -> cfg.switchDelayTicks, val -> cfg.switchDelayTicks = val);
        addIntSlider("Restore Delay (ticks)", 1, 20, () -> cfg.restoreDelayTicks, val -> cfg.restoreDelayTicks = val);
        addBooleanToggle("Restore Selected Slot", () -> cfg.restorePreviousSlot, val -> cfg.restorePreviousSlot = val);

        addHeader("Keybind");
        addKeybindRow(Action.SPEAR_LUNGE);
    }
}
