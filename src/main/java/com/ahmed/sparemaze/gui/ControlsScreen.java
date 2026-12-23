package com.ahmed.sparemaze.gui;

import com.ahmed.sparemaze.controls.KeybindManager;
import com.ahmed.sparemaze.controls.KeybindManager.Action;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Every Spare Maze keybind in one place. Click a key, then press a key or mouse button. */
public class ControlsScreen extends BaseSettingsScreen {
    public ControlsScreen(Screen parent) {
        super(Text.translatable("screen.sparemaze.controls"), parent);
    }

    @Override
    protected void buildEntries() {
        addHeader("Click a key, then press a key or mouse button (Esc unbinds)");
        for (Action action : Action.values()) {
            addKeybindRow(action);
        }
        addButton(Text.literal("Reset All Keybinds"), btn -> {
            KeybindManager.resetAll();
            this.clearAndInit();
        });
    }
}
