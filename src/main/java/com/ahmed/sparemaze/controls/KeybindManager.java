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
 * Spare Maze keybinds live only inside the mod's own settings screen. They are deliberately not
 * registered with the vanilla Controls screen; the chosen keys are stored in the mod config.
 */
public final class KeybindManager {
    public enum Action {
        PEARL_CATCHING("pearl_catching", "Pearl Catching"),
        SWORD_TO_MACE("sword_mace", "Sword -> Mace"),
        AXE_TO_MACE("axe_mace", "Axe -> Mace (Instant Slam)"),
        SPEAR_TO_MACE("spear_mace", "Spear -> Mace"),
        SPEAR_LUNGE("spear_lunge", "Spear Lunge");

        public final String id;
        public final String label;

        Action(String id, String label) {
            this.id = id;
            this.label = label;
        }
    }

    private static final Map<Action, KeyBinding> BINDINGS = new EnumMap<>(Action.class);

    private KeybindManager() {}

    public static void register() {
        for (Action action : Action.values()) {
            KeyBinding binding = new KeyBinding(
                "key.sparemaze." + action.id,
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_UNKNOWN,
                KeybindCategory.MAIN_CATEGORY
            );
            binding.setBoundKey(loadKey(action));
            BINDINGS.put(action, binding);
        }
        KeyBinding.updateKeysByCode();
    }

    private static InputUtil.Key loadKey(Action action) {
        String saved = ConfigManager.getConfig().keybinds.get(action.id);
        if (saved != null) {
            try {
                return InputUtil.fromTranslationKey(saved);
            } catch (Exception ignored) {
                // fall through to unbound
            }
        }
        return InputUtil.UNKNOWN_KEY;
    }

    public static KeyBinding get(Action action) {
        return BINDINGS.get(action);
    }

    public static void setKey(Action action, InputUtil.Key key) {
        KeyBinding binding = BINDINGS.get(action);
        if (binding == null) {
            return;
        }
        binding.setBoundKey(key);
        KeyBinding.updateKeysByCode();
        ConfigManager.getConfig().keybinds.put(action.id, key.getTranslationKey());
        ConfigManager.save();
    }

    public static void resetAll() {
        for (Action action : Action.values()) {
            KeyBinding binding = BINDINGS.get(action);
            if (binding != null) {
                binding.setBoundKey(InputUtil.UNKNOWN_KEY);
            }
        }
        KeyBinding.updateKeysByCode();
        ConfigManager.getConfig().keybinds.clear();
        ConfigManager.save();
    }

    /** True if another Spare Maze action or a vanilla/other mod keybind uses the same key. */
    public static boolean hasConflict(MinecraftClient client, Action action) {
        KeyBinding self = BINDINGS.get(action);
        if (self == null || self.isUnbound()) {
            return false;
        }
        String key = self.getBoundKeyTranslationKey();
        for (Action other : Action.values()) {
            KeyBinding binding = BINDINGS.get(other);
            if (other != action && binding != null && !binding.isUnbound()
                && key.equals(binding.getBoundKeyTranslationKey())) {
                return true;
            }
        }
        if (client != null && client.options != null) {
            for (KeyBinding other : client.options.allKeys) {
                if (other != self && !other.isUnbound() && key.equals(other.getBoundKeyTranslationKey())) {
                    return true;
                }
            }
        }
        return false;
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

        KeyBinding pearl = BINDINGS.get(Action.PEARL_CATCHING);
        KeyBinding sword = BINDINGS.get(Action.SWORD_TO_MACE);
        KeyBinding axe = BINDINGS.get(Action.AXE_TO_MACE);
        KeyBinding spearMace = BINDINGS.get(Action.SPEAR_TO_MACE);
        KeyBinding lunge = BINDINGS.get(Action.SPEAR_LUNGE);

        while (pearl.wasPressed()) {
            pearlManager.trigger(client);
        }

        while (sword.wasPressed()) {
            maceManager.triggerSwordToMace(client);
        }

        while (axe.wasPressed()) {
            triggerAxeOrInstantSlam(client, maceManager, axeManager);
        }
        if (axe.isPressed() && ConfigManager.getConfig().axe.instantSlamEnabled) {
            axeManager.onHoldKey(client, maceManager);
        }

        while (spearMace.wasPressed()) {
            maceManager.triggerSpearToMace(client);
        }

        while (lunge.wasPressed()) {
            spearManager.triggerLunge(client);
        }
    }

    private static void triggerAxeOrInstantSlam(MinecraftClient client, MaceManager maceManager, AxeManager axeManager) {
        if (ConfigManager.getConfig().axe.instantSlamEnabled) {
            axeManager.triggerInstantSlamOrAxeMace(client, maceManager);
        } else {
            maceManager.triggerAxeToMace(client);
        }
    }
}
