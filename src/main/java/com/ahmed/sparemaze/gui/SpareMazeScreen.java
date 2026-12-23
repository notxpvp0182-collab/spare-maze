package com.ahmed.sparemaze.gui;

import com.ahmed.sparemaze.config.ConfigManager;
import com.ahmed.sparemaze.config.SpareMazeConfig;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Main Spare Maze hub. Opened from Mod Menu or with /sp and /sparemace. */
public class SpareMazeScreen extends BaseSettingsScreen {
    public SpareMazeScreen(Screen parent) {
        super(Text.translatable("screen.sparemaze.title"), parent);
    }

    @Override
    protected void buildEntries() {
        SpareMazeConfig cfg = ConfigManager.getConfig();

        addBooleanToggle("Spare Maze", () -> cfg.masterEnable, val -> cfg.masterEnable = val);

        addHeader("Combat Modules");
        addPairButtons(Text.literal("Mace Switching..."), btn -> this.client.setScreen(new MaceScreen(this)),
            Text.literal("Stun Slam..."), btn -> this.client.setScreen(new AxeScreen(this)));
        addPairButtons(Text.literal("Spear Lunge..."), btn -> this.client.setScreen(new SpearScreen(this)),
            Text.literal("Pearl Catching..."), btn -> this.client.setScreen(new PearlScreen(this)));

        addHeader("Targeting & Controls");
        addPairButtons(Text.literal("Targeting..."), btn -> this.client.setScreen(new TargetingScreen(this)),
            Text.literal("Keybinds..."), btn -> this.client.setScreen(new ControlsScreen(this)));

        addHeader("General");
        addButton(Text.literal("General & Advanced..."), btn -> this.client.setScreen(new AdvancedScreen(this)));
    }
}
