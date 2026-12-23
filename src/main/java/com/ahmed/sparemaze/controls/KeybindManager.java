package com.ahmed.sparemaze.controls;

import com.ahmed.sparemaze.axe.AxeManager;
import com.ahmed.sparemaze.config.ConfigManager;
import com.ahmed.sparemaze.mace.MaceManager;
import com.ahmed.sparemaze.pearl.PearlCatchingManager;
import com.ahmed.sparemaze.spear.SpearManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

import java.util.EnumMap;
import java.util.Map;

/**
 * Spare Mace keybinds are completely separate from Minecraft's Controls screen. Keys are stored in
 * .Spare Mace/keybinds.json and polled straight from GLFW once per rendered frame, so no vanilla
 * or third-party KeyBinding is ever registered, replaced or swallowed by this mod.
 */
public final class KeybindManager {
    public enum Action {
        PEARL_CATCHING("pearl_catching", "Pearl Catching"),
        SWORD_TO_MACE("sword_mace", "Sword -> Mace"),
        AXE_TO_MACE("axe_mace", "Stun Slam (Axe -> Mace)"),
        SPEAR_TO_MACE("spear_mace", "Spear -> Mace"),
        SPEAR_LUNGE("spear_lunge", "Spear Lunge");

        public final String id;
        public final String label;

        Action(String id, String label) {
            this.id = id;
            this.label = label;
        }
    }

    private static final Action[] ACTIONS = Action.values();
    private static final Map<Action, InputUtil.Key> KEYS = new EnumMap<>(Action.class);
    private static final boolean[] DOWN = new boolean[ACTIONS.length];
    private static final boolean[] PENDING = new boolean[ACTIONS.length];

    private KeybindManager() {}

    public static void load() {
        for (Action action : ACTIONS) {
            KEYS.put(action, readSavedKey(action));
        }
    }

    private static InputUtil.Key readSavedKey(Action action) {
        String saved = ConfigManager.getConfig().keybinds.get(action.id);
        if (saved != null) {
            try {
                return InputUtil.fromTranslationKey(saved);
            } catch (Exception ignored) {
                // invalid entry -> unbound
            }
        }
        return InputUtil.UNKNOWN_KEY;
    }

    public static InputUtil.Key getKey(Action action) {
        InputUtil.Key key = KEYS.get(action);
        return key != null ? key : InputUtil.UNKNOWN_KEY;
    }

    public static boolean isBound(Action action) {
        return !getKey(action).equals(InputUtil.UNKNOWN_KEY);
    }

    public static void setKey(Action action, InputUtil.Key key) {
        KEYS.put(action, key);
        if (key.equals(InputUtil.UNKNOWN_KEY)) {
            ConfigManager.getConfig().keybinds.remove(action.id);
        } else {
            ConfigManager.getConfig().keybinds.put(action.id, key.getTranslationKey());
        }
        PENDING[action.ordinal()] = false;
        ConfigManager.save();
    }

    public static void resetKey(Action action) {
        setKey(action, InputUtil.UNKNOWN_KEY);
    }

    public static void resetAll() {
        for (Action action : ACTIONS) {
            KEYS.put(action, InputUtil.UNKNOWN_KEY);
            PENDING[action.ordinal()] = false;
        }
        ConfigManager.getConfig().keybinds.clear();
        ConfigManager.save();
    }

    /** True if another Spare Mace action or any vanilla / other-mod keybind uses the same key. */
    public static boolean hasConflict(MinecraftClient client, Action action) {
        if (!isBound(action)) {
            return false;
        }
        InputUtil.Key key = getKey(action);
        for (Action other : ACTIONS) {
            if (other != action && key.equals(getKey(other))) {
                return true;
            }
        }
        if (client != null && client.options != null) {
            String translation = key.getTranslationKey();
            for (KeyBinding binding : client.options.allKeys) {
                if (!binding.isUnbound() && translation.equals(binding.getBoundKeyTranslationKey())) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Called once per rendered frame so short taps are never missed between two game ticks. */
    public static void pollFrame(MinecraftClient client) {
        if (client.getWindow() == null) {
            return;
        }
        long handle = client.getWindow().getHandle();
        boolean active = client.currentScreen == null
            && client.player != null
            && GLFW.glfwGetWindowAttrib(handle, GLFW.GLFW_FOCUSED) == GLFW.GLFW_TRUE;

        for (Action action : ACTIONS) {
            int i = action.ordinal();
            InputUtil.Key key = getKey(action);
            boolean now = isDown(handle, key);
            if (now && !DOWN[i] && active) {
                PENDING[i] = true;
            }
            if (!active) {
                PENDING[i] = false;
            }
            DOWN[i] = now;
        }
    }

    private static boolean isDown(long handle, InputUtil.Key key) {
        InputUtil.Type type = key.getCategory();
        int code = key.getCode();
        if (type == InputUtil.Type.MOUSE) {
            return GLFW.glfwGetMouseButton(handle, code) == GLFW.GLFW_PRESS;
        }
        if (type == InputUtil.Type.KEYSYM && code != GLFW.GLFW_KEY_UNKNOWN) {
            return GLFW.glfwGetKey(handle, code) == GLFW.GLFW_PRESS;
        }
        return false;
    }

    private static boolean consume(Action action) {
        int i = action.ordinal();
        boolean pressed = PENDING[i];
        PENDING[i] = false;
        return pressed;
    }

    private static boolean isHeld(Action action) {
        return DOWN[action.ordinal()];
    }

    public static void clearState() {
        for (int i = 0; i < ACTIONS.length; i++) {
            PENDING[i] = false;
        }
    }

    public static void handleInput(
        MinecraftClient client,
        PearlCatchingManager pearlManager,
        MaceManager maceManager,
        AxeManager axeManager,
        SpearManager spearManager
    ) {
        if (client.currentScreen != null) {
            return;
        }
        var cfg = ConfigManager.getConfig();

        if (consume(Action.PEARL_CATCHING)) {
            pearlManager.trigger(client);
        }
        if (consume(Action.SWORD_TO_MACE)) {
            maceManager.triggerSwordToMace(client);
        }
        if (consume(Action.AXE_TO_MACE)) {
            axeManager.triggerInstantSlamOrAxeMace(client, maceManager);
        } else if (isHeld(Action.AXE_TO_MACE) && cfg.axe.instantSlamEnabled && cfg.axe.holdToRepeat) {
            axeManager.onHoldKey(client, maceManager);
        }
        if (consume(Action.SPEAR_TO_MACE)) {
            maceManager.triggerSpearToMace(client);
        }
        if (consume(Action.SPEAR_LUNGE)) {
            spearManager.triggerLunge(client);
        } else if (isHeld(Action.SPEAR_LUNGE) && cfg.spear.holdToRepeat) {
            spearManager.triggerLunge(client);
        }
    }
}
