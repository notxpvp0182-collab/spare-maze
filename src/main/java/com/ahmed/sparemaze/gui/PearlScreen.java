package com.ahmed.sparemaze.gui;

import com.ahmed.sparemaze.config.ConfigManager;
import com.ahmed.sparemaze.config.PearlConfig;
import com.ahmed.sparemaze.controls.KeybindManager.Action;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class PearlScreen extends BaseSettingsScreen {
    public PearlScreen(Screen parent) {
        super(Text.translatable("screen.sparemaze.pearl"), parent);
    }

    @Override
    protected void buildEntries() {
        PearlConfig cfg = ConfigManager.getConfig().pearl;

        addHeader("Pearl Catching");
        addBooleanToggle("Pearl Catching", () -> cfg.enabled, val -> cfg.enabled = val);
        addBooleanToggle("Catch Pearl Already In Flight", () -> cfg.autoPearlDetection, val -> cfg.autoPearlDetection = val);
        addBooleanToggle("Aim Assistance", () -> cfg.aimAssistance, val -> cfg.aimAssistance = val);
        addBooleanToggle("Actionbar Status Messages", () -> cfg.statusMessages, val -> cfg.statusMessages = val);
        addBooleanToggle("Restore Previous Slot", () -> cfg.restorePreviousSlot, val -> cfg.restorePreviousSlot = val);

        addHeader("Tuning");
        addIntSlider("Catch Timing Sensitivity", 1, 10, () -> cfg.catchTimingSensitivity, val -> cfg.catchTimingSensitivity = val);
        addIntSlider("Prediction Steps", 10, 60, () -> cfg.predictionQuality, val -> cfg.predictionQuality = val);
        addIntSlider("Tracking Range", 16, 96, () -> (int) cfg.maxTrackingRange, val -> cfg.maxTrackingRange = val);
        addIntSlider("Timeout (ticks)", 20, 120, () -> cfg.timeoutTicks, val -> cfg.timeoutTicks = val);

        addHeader("Keybind");
        addKeybindRow(Action.PEARL_CATCHING);
    }
}
