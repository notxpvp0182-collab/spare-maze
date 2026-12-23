package com.ahmed.sparemaze.gui;

import com.ahmed.sparemaze.SpareMazeClient;
import com.ahmed.sparemaze.config.ConfigManager;
import com.ahmed.sparemaze.config.SpareMazeConfig;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class AdvancedScreen extends BaseSettingsScreen {
    public AdvancedScreen(Screen parent) {
        super(Text.translatable("screen.sparemaze.advanced"), parent);
    }

    @Override
    protected void buildEntries() {
        SpareMazeConfig cfg = ConfigManager.getConfig();

        addHeader("General");
        addBooleanToggle("Notifications", () -> cfg.notifications, val -> cfg.notifications = val);

        addHeader("Diagnostics");
        addBooleanToggle("Debug Mode", () -> cfg.debugMode, val -> cfg.debugMode = val);
        addBooleanToggle("State Information", () -> cfg.stateInformation, val -> cfg.stateInformation = val);

        addHeader("Maintenance");
        addButton(Text.literal("Emergency Reset Of All Module States"), btn -> {
            if (SpareMazeClient.getInstance() != null) {
                SpareMazeClient.getInstance().resetAllSystems(this.client);
            }
        });
        addButton(Text.literal("Restore Default Settings (Keeps Keybinds)"), btn -> {
            ConfigManager.restoreDefaults();
            this.clearAndInit();
        });
    }
}
