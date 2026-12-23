package com.ahmed.disablehandswing;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/** The one and only setting: enable / disable. */
public class DisableHandSwingScreen extends Screen {
    private final Screen parent;

    public DisableHandSwingScreen(Screen parent) {
        super(Text.literal("Disable Hand Swing"));
        this.parent = parent;
    }

    private static Text label() {
        boolean on = DisableHandSwingConfig.isEnabled();
        return Text.literal("Disable Hand Swing: ")
            .append(Text.literal(on ? "ON" : "OFF").formatted(on ? Formatting.GREEN : Formatting.RED));
    }

    @Override
    protected void init() {
        this.addDrawableChild(ButtonWidget.builder(label(), button -> {
            DisableHandSwingConfig.setEnabled(!DisableHandSwingConfig.isEnabled());
            button.setMessage(label());
        }).dimensions(this.width / 2 - 100, this.height / 2 - 10, 200, 20).build());

        this.addDrawableChild(ButtonWidget.builder(ScreenTexts.DONE, button -> this.close())
            .dimensions(this.width / 2 - 100, this.height - 27, 200, 20)
            .build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 20, 0xFFFFFFFF);
    }

    @Override
    public void close() {
        if (this.client != null) {
            this.client.setScreen(this.parent);
        }
    }
}
