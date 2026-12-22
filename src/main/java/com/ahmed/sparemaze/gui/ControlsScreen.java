package com.ahmed.sparemaze.gui;

import com.ahmed.sparemaze.controls.KeybindManager;
import com.ahmed.sparemaze.controls.KeybindManager.Action;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.lwjgl.glfw.GLFW;

public class ControlsScreen extends BaseSettingsScreen {
    private Action listening = null;

    public ControlsScreen(Screen parent) {
        super(Text.translatable("screen.sparemaze.controls"), parent);
    }

    @Override
    protected void buildEntries() {
        for (Action action : Action.values()) {
            addFullWidthButton(buildLabel(action), btn -> {
                this.listening = action;
                this.clearAndInit();
            });
        }
        addFullWidthButton(Text.literal("Reset All Keybinds"), btn -> {
            this.listening = null;
            KeybindManager.resetAll();
            this.clearAndInit();
        });
    }

    private Text buildLabel(Action action) {
        MutableText label = Text.literal(action.label + ": ");
        Text keyText = KeybindManager.get(action).getBoundKeyLocalizedText();

        if (this.listening == action) {
            return label.append(Text.literal("> ").formatted(Formatting.YELLOW))
                .append(keyText.copy().formatted(Formatting.WHITE, Formatting.UNDERLINE))
                .append(Text.literal(" <").formatted(Formatting.YELLOW));
        }
        if (KeybindManager.hasConflict(this.client, action)) {
            return label.append(Text.literal("[ ").formatted(Formatting.RED))
                .append(keyText.copy().formatted(Formatting.RED))
                .append(Text.literal(" ]").formatted(Formatting.RED));
        }
        return label.append(keyText);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (this.listening != null) {
            Action action = this.listening;
            this.listening = null;
            if (input.key() == GLFW.GLFW_KEY_ESCAPE) {
                KeybindManager.setKey(action, InputUtil.UNKNOWN_KEY);
            } else {
                KeybindManager.setKey(action, InputUtil.Type.KEYSYM.createFromCode(input.key()));
            }
            this.clearAndInit();
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (this.listening != null) {
            Action action = this.listening;
            this.listening = null;
            KeybindManager.setKey(action, InputUtil.Type.MOUSE.createFromCode(click.button()));
            this.clearAndInit();
            return true;
        }
        return super.mouseClicked(click, doubled);
    }
}
