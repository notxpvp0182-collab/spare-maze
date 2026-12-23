package com.ahmed.sparemaze.gui;

import com.ahmed.sparemaze.config.ConfigManager;
import com.ahmed.sparemaze.controls.KeybindManager;
import com.ahmed.sparemaze.controls.KeybindManager.Action;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.util.InputUtil;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Vanilla-styled scrolling settings page built only from stock widgets. Rows are laid out from the
 * current window size, so every GUI scale works. Keybind rows (vanilla Controls style: click, press a
 * key or mouse button, conflicts in red) are available on any screen.
 */
public abstract class BaseSettingsScreen extends Screen {
    protected final Screen parent;
    private final List<Row> rows = new ArrayList<>();
    private final List<KeyRow> keyRows = new ArrayList<>();
    private int scrollOffset = 0;
    private int maxScroll = 0;
    private Action listening = null;

    private static final int HEADER_HEIGHT = 32;
    private static final int FOOTER_HEIGHT = 32;
    private static final int ROW_HEIGHT = 24;
    private static final int MAX_ROW_WIDTH = 310;

    protected BaseSettingsScreen(Text title, Screen parent) {
        super(title);
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.rows.clear();
        this.keyRows.clear();
        buildEntries();

        for (Row row : rows) {
            for (ClickableWidget widget : row.widgets) {
                this.addDrawableChild(widget);
            }
        }
        refreshKeyButtons();
        layoutRows();

        this.addDrawableChild(ButtonWidget.builder(ScreenTexts.DONE, button -> this.close())
            .dimensions(this.width / 2 - 100, this.height - 26, 200, 20)
            .build());
    }

    protected abstract void buildEntries();

    private int rowWidth() {
        return Math.min(MAX_ROW_WIDTH, this.width - 16);
    }

    private void layoutRows() {
        int rowWidth = rowWidth();
        int x0 = (this.width - rowWidth) / 2;
        int top = HEADER_HEIGHT;
        int bottom = this.height - FOOTER_HEIGHT;

        int total = rows.size() * ROW_HEIGHT + 8;
        this.maxScroll = Math.max(0, total - (bottom - top));
        this.scrollOffset = MathHelper.clamp(this.scrollOffset, 0, this.maxScroll);

        for (int i = 0; i < rows.size(); i++) {
            Row row = rows.get(i);
            row.x = x0;
            row.y = top + 4 + i * ROW_HEIGHT - scrollOffset;
            row.width = rowWidth;
            row.visible = row.y >= top && row.y + 20 <= bottom;

            int n = row.widgets.length;
            if (n == 1 && row.label == null) {
                place(row.widgets[0], x0, row.y, rowWidth, row.visible);
            } else if (row.keyRow) {
                int resetWidth = Math.min(50, rowWidth / 5);
                int keyWidth = Math.min(110, rowWidth / 3);
                place(row.widgets[1], x0 + rowWidth - resetWidth, row.y, resetWidth, row.visible);
                place(row.widgets[0], x0 + rowWidth - resetWidth - 4 - keyWidth, row.y, keyWidth, row.visible);
            } else if (row.label != null && n == 1) {
                int controlWidth = Math.min(150, rowWidth / 2);
                place(row.widgets[0], x0 + rowWidth - controlWidth, row.y, controlWidth, row.visible);
            } else if (n == 2) {
                int half = (rowWidth - 10) / 2;
                place(row.widgets[0], x0, row.y, half, row.visible);
                place(row.widgets[1], x0 + half + 10, row.y, half, row.visible);
            }
        }
    }

    private static void place(ClickableWidget widget, int x, int y, int width, boolean visible) {
        widget.setX(x);
        widget.setY(y);
        widget.setWidth(width);
        widget.visible = visible;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (this.maxScroll > 0) {
            this.scrollOffset = MathHelper.clamp(this.scrollOffset - (int) (verticalAmount * 16), 0, this.maxScroll);
            layoutRows();
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    // ---- row builders -------------------------------------------------------------------------------------

    protected void addHeader(String text) {
        this.rows.add(new Row(Text.literal(text).formatted(Formatting.YELLOW), null, false));
    }

    protected void addButton(Text label, ButtonWidget.PressAction action) {
        ButtonWidget button = ButtonWidget.builder(label, action).dimensions(0, 0, 150, 20).build();
        this.rows.add(new Row(null, null, false, button));
    }

    protected void addPairButtons(Text leftLabel, ButtonWidget.PressAction leftAction, Text rightLabel, ButtonWidget.PressAction rightAction) {
        ButtonWidget left = ButtonWidget.builder(leftLabel, leftAction).dimensions(0, 0, 150, 20).build();
        ButtonWidget right = ButtonWidget.builder(rightLabel, rightAction).dimensions(0, 0, 150, 20).build();
        this.rows.add(new Row(null, null, false, left, right));
    }

    protected void addBooleanToggle(String label, Supplier<Boolean> getter, Consumer<Boolean> setter) {
        ButtonWidget toggle = ButtonWidget.builder(toggleText(label, getter.get()), btn -> {
            boolean next = !getter.get();
            setter.accept(next);
            ConfigManager.save();
            btn.setMessage(toggleText(label, next));
        }).dimensions(0, 0, 150, 20).build();
        this.rows.add(new Row(null, null, false, toggle));
    }

    protected <T> void addCycle(String label, T[] values, Supplier<T> getter, Consumer<T> setter, Function<T, String> namer) {
        ButtonWidget button = ButtonWidget.builder(Text.literal(label + ": " + namer.apply(getter.get())), btn -> {
            T current = getter.get();
            int index = 0;
            for (int i = 0; i < values.length; i++) {
                if (values[i] == current) {
                    index = i;
                    break;
                }
            }
            T next = values[(index + 1) % values.length];
            setter.accept(next);
            ConfigManager.save();
            btn.setMessage(Text.literal(label + ": " + namer.apply(next)));
        }).dimensions(0, 0, 150, 20).build();
        this.rows.add(new Row(null, null, false, button));
    }

    protected void addIntSlider(String label, int min, int max, Supplier<Integer> getter, Consumer<Integer> setter) {
        double initial = MathHelper.clamp((double) (getter.get() - min) / (double) (max - min), 0.0, 1.0);
        SliderWidget slider = new SliderWidget(0, 0, 150, 20, Text.literal(label + ": " + getter.get()), initial) {
            @Override
            protected void updateMessage() {
                this.setMessage(Text.literal(label + ": " + valueOf()));
            }

            @Override
            protected void applyValue() {
                setter.accept(valueOf());
                ConfigManager.save();
            }

            private int valueOf() {
                return min + (int) Math.round(this.value * (max - min));
            }
        };
        this.rows.add(new Row(null, null, false, slider));
    }

    protected void addDoubleSlider(String label, double min, double max, double step, Supplier<Double> getter, Consumer<Double> setter) {
        double initial = MathHelper.clamp((getter.get() - min) / (max - min), 0.0, 1.0);
        SliderWidget slider = new SliderWidget(0, 0, 150, 20, Text.literal(label + ": " + String.format("%.1f", getter.get())), initial) {
            @Override
            protected void updateMessage() {
                this.setMessage(Text.literal(label + ": " + String.format("%.1f", valueOf())));
            }

            @Override
            protected void applyValue() {
                setter.accept(valueOf());
                ConfigManager.save();
            }

            private double valueOf() {
                double raw = min + this.value * (max - min);
                return MathHelper.clamp(Math.round(raw / step) * step, min, max);
            }
        };
        this.rows.add(new Row(null, null, false, slider));
    }

    protected void addKeybindRow(Action action) {
        ButtonWidget keyButton = ButtonWidget.builder(Text.empty(), btn -> {
            this.listening = action;
            refreshKeyButtons();
        }).dimensions(0, 0, 100, 20).build();
        ButtonWidget resetButton = ButtonWidget.builder(Text.literal("Reset"), btn -> {
            this.listening = null;
            KeybindManager.resetKey(action);
            refreshKeyButtons();
        }).dimensions(0, 0, 50, 20).build();
        Row row = new Row(null, Text.literal(action.label), true, keyButton, resetButton);
        this.rows.add(row);
        this.keyRows.add(new KeyRow(action, keyButton, resetButton));
    }

    // ---- keybind listening --------------------------------------------------------------------------------

    private void refreshKeyButtons() {
        for (KeyRow row : keyRows) {
            row.key.setMessage(keyText(row.action));
            row.reset.active = KeybindManager.isBound(row.action);
        }
    }

    private Text keyText(Action action) {
        Text keyName = KeybindManager.getKey(action).getLocalizedText();
        if (this.listening == action) {
            return Text.literal("> ").formatted(Formatting.YELLOW)
                .append(keyName.copy().formatted(Formatting.WHITE, Formatting.UNDERLINE))
                .append(Text.literal(" <").formatted(Formatting.YELLOW));
        }
        if (KeybindManager.hasConflict(this.client, action)) {
            return Text.literal("[ ").formatted(Formatting.RED)
                .append(keyName.copy().formatted(Formatting.RED))
                .append(Text.literal(" ]").formatted(Formatting.RED));
        }
        return keyName.copy();
    }

    private void finishListening(InputUtil.Key key) {
        Action action = this.listening;
        this.listening = null;
        KeybindManager.setKey(action, key);
        refreshKeyButtons();
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (this.listening != null) {
            finishListening(input.key() == GLFW.GLFW_KEY_ESCAPE
                ? InputUtil.UNKNOWN_KEY
                : InputUtil.Type.KEYSYM.createFromCode(input.key()));
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (this.listening != null) {
            finishListening(InputUtil.Type.MOUSE.createFromCode(click.button()));
            return true;
        }
        return super.mouseClicked(click, doubled);
    }

    // ---- rendering ----------------------------------------------------------------------------------------

    private static Text toggleText(String label, boolean enabled) {
        MutableText state = Text.literal(enabled ? "ON" : "OFF").formatted(enabled ? Formatting.GREEN : Formatting.RED);
        return Text.literal(label + ": ").append(state);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 12, 0xFFFFFFFF);

        for (Row row : rows) {
            if (!row.visible) {
                continue;
            }
            if (row.header != null) {
                context.drawCenteredTextWithShadow(this.textRenderer, row.header, this.width / 2, row.y + 6, 0xFFFFFFFF);
            } else if (row.label != null) {
                context.drawTextWithShadow(this.textRenderer, row.label, row.x, row.y + 6, 0xFFFFFFFF);
            }
        }

        context.fill(0, HEADER_HEIGHT - 2, this.width, HEADER_HEIGHT - 1, 0x55FFFFFF);
        context.fill(0, this.height - FOOTER_HEIGHT + 1, this.width, this.height - FOOTER_HEIGHT + 2, 0x55FFFFFF);

        if (maxScroll > 0) {
            int trackTop = HEADER_HEIGHT;
            int trackHeight = this.height - FOOTER_HEIGHT - HEADER_HEIGHT;
            int barHeight = Math.max(16, trackHeight * trackHeight / (trackHeight + maxScroll));
            int barY = trackTop + (trackHeight - barHeight) * scrollOffset / maxScroll;
            context.fill(this.width - 6, trackTop, this.width - 3, trackTop + trackHeight, 0x55000000);
            context.fill(this.width - 6, barY, this.width - 3, barY + barHeight, 0xFFC0C0C0);
        }
    }

    @Override
    public void close() {
        ConfigManager.save();
        if (this.client != null) {
            this.client.setScreen(this.parent);
        }
    }

    private static final class Row {
        final Text header;
        final Text label;
        final boolean keyRow;
        final ClickableWidget[] widgets;
        int x;
        int y;
        int width;
        boolean visible;

        Row(Text header, Text label, boolean keyRow, ClickableWidget... widgets) {
            this.header = header;
            this.label = label;
            this.keyRow = keyRow;
            this.widgets = widgets;
        }
    }

    private record KeyRow(Action action, ButtonWidget key, ButtonWidget reset) {}
}
