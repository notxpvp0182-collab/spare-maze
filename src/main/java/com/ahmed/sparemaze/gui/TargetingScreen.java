package com.ahmed.sparemaze.gui;

import com.ahmed.sparemaze.config.ConfigManager;
import com.ahmed.sparemaze.config.TargetingConfig;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class TargetingScreen extends BaseSettingsScreen {
    public TargetingScreen(Screen parent) {
        super(Text.translatable("screen.sparemaze.targeting"), parent);
    }

    @Override
    protected void buildEntries() {
        TargetingConfig cfg = ConfigManager.getConfig().targeting;

        addHeader("Range");
        addDoubleSlider("Detection Range", 1.0, 8.0, 0.5, () -> cfg.detectionRange, val -> cfg.detectionRange = val);
        addDoubleSlider("Max Targeting Range", 1.0, 8.0, 0.5, () -> cfg.maxTargetingRange, val -> cfg.maxTargetingRange = val);
        addBooleanToggle("Limit To Server Reach", () -> cfg.clampToServerReach, val -> cfg.clampToServerReach = val);

        addHeader("Target Selection");
        addBooleanToggle("Automatic Target Selection", () -> cfg.autoTargetSelection, val -> cfg.autoTargetSelection = val);
        addBooleanToggle("Target Players", () -> cfg.targetPlayers, val -> cfg.targetPlayers = val);
        addBooleanToggle("Target Hostile Mobs", () -> cfg.targetHostiles, val -> cfg.targetHostiles = val);
        addBooleanToggle("Target Passive Mobs", () -> cfg.targetPassives, val -> cfg.targetPassives = val);
        addBooleanToggle("Require Line Of Sight", () -> cfg.requireLineOfSight, val -> cfg.requireLineOfSight = val);
        addBooleanToggle("Require A Target", () -> cfg.requireTarget, val -> cfg.requireTarget = val);
        addCycle("Priority", TargetingConfig.Priority.values(), () -> cfg.priority, val -> cfg.priority = val, p -> p.label);

        addHeader("Rotation");
        addCycle("Rotation", TargetingConfig.RotationBehavior.values(), () -> cfg.rotation, val -> cfg.rotation = val, r -> r.label);
    }
}
