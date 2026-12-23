package com.ahmed.sparemaze.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.math.MathHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Spare Mace keeps all of its data in {@code <game dir>/.Spare Mace/}, split over four files:
 * config.json, keybinds.json, modules.json and settings.json. Missing files are created, corrupt
 * files are moved to *.bak and replaced by defaults. Nothing here touches Disable Hand Swing.
 */
public final class ConfigManager {
    private static final Logger LOGGER = LoggerFactory.getLogger("SpareMace-Config");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static final Path DIR = FabricLoader.getInstance().getGameDir().resolve(".Spare Mace");
    private static final Path GENERAL = DIR.resolve("config.json");
    private static final Path KEYBINDS = DIR.resolve("keybinds.json");
    private static final Path MODULES = DIR.resolve("modules.json");
    private static final Path SETTINGS = DIR.resolve("settings.json");

    private static final Path OLD_DIR_CONFIG = FabricLoader.getInstance().getConfigDir().resolve("sparemaze").resolve("config.json");
    private static final Path OLD_FILE_CONFIG = FabricLoader.getInstance().getConfigDir().resolve("sparemaze.json");

    private static final Map<Path, String> LAST_WRITTEN = new HashMap<>();
    private static SpareMazeConfig config = new SpareMazeConfig();

    private static final class GeneralFile {
        int configVersion = SpareMazeConfig.CURRENT_VERSION;
        boolean masterEnable = true;
        boolean notifications = false;
    }

    private static final class KeybindsFile {
        Map<String, String> keybinds = new LinkedHashMap<>();
    }

    private static final class ModulesFile {
        PearlConfig pearl = new PearlConfig();
        MaceConfig mace = new MaceConfig();
        AxeConfig axe = new AxeConfig();
        SpearConfig spear = new SpearConfig();
    }

    private static final class SettingsFile {
        TargetingConfig targeting = new TargetingConfig();
        boolean debugMode = false;
        boolean stateInformation = false;
    }

    private ConfigManager() {}

    public static SpareMazeConfig getConfig() {
        return config;
    }

    public static Path getConfigDirectory() {
        return DIR;
    }

    public static void load() {
        boolean fresh = !Files.exists(GENERAL) && !Files.exists(MODULES);
        SpareMazeConfig loaded;
        if (fresh) {
            loaded = readLegacy();
            if (loaded == null) {
                loaded = new SpareMazeConfig();
            }
        } else {
            loaded = new SpareMazeConfig();
            GeneralFile general = read(GENERAL, GeneralFile.class, GeneralFile::new);
            KeybindsFile keys = read(KEYBINDS, KeybindsFile.class, KeybindsFile::new);
            ModulesFile modules = read(MODULES, ModulesFile.class, ModulesFile::new);
            SettingsFile settings = read(SETTINGS, SettingsFile.class, SettingsFile::new);
            loaded.configVersion = general.configVersion;
            loaded.masterEnable = general.masterEnable;
            loaded.notifications = general.notifications;
            loaded.keybinds = keys.keybinds;
            loaded.pearl = modules.pearl;
            loaded.mace = modules.mace;
            loaded.axe = modules.axe;
            loaded.spear = modules.spear;
            loaded.targeting = settings.targeting;
            loaded.debugMode = settings.debugMode;
            loaded.stateInformation = settings.stateInformation;
        }
        config = loaded;
        sanitize();
        save();
    }

    public static synchronized void save() {
        try {
            Files.createDirectories(DIR);
            try {
                Files.setAttribute(DIR, "dos:hidden", Boolean.TRUE);
            } catch (Exception ignored) {
                // not Windows, dot-folder is already hidden
            }

            GeneralFile general = new GeneralFile();
            general.configVersion = config.configVersion;
            general.masterEnable = config.masterEnable;
            general.notifications = config.notifications;
            write(GENERAL, general);

            KeybindsFile keys = new KeybindsFile();
            keys.keybinds = config.keybinds;
            write(KEYBINDS, keys);

            ModulesFile modules = new ModulesFile();
            modules.pearl = config.pearl;
            modules.mace = config.mace;
            modules.axe = config.axe;
            modules.spear = config.spear;
            write(MODULES, modules);

            SettingsFile settings = new SettingsFile();
            settings.targeting = config.targeting;
            settings.debugMode = config.debugMode;
            settings.stateInformation = config.stateInformation;
            write(SETTINGS, settings);
        } catch (IOException e) {
            LOGGER.error("Failed to save Spare Mace config", e);
        }
    }

    /** Resets every setting except the user's keybinds. */
    public static void restoreDefaults() {
        Map<String, String> keys = config.keybinds;
        config = new SpareMazeConfig();
        config.keybinds = keys;
        save();
    }

    private static <T> T read(Path path, Class<T> type, Supplier<T> defaults) {
        if (!Files.exists(path)) {
            return defaults.get();
        }
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            T value = GSON.fromJson(reader, type);
            return value != null ? value : defaults.get();
        } catch (Exception e) {
            LOGGER.error("Could not read {}, moving it to .bak and using defaults", path.getFileName(), e);
            try {
                Files.move(path, path.resolveSibling(path.getFileName() + ".bak"), StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException ignored) {
                // best effort
            }
            return defaults.get();
        }
    }

    private static void write(Path path, Object value) throws IOException {
        String json = GSON.toJson(value);
        if (json.equals(LAST_WRITTEN.get(path)) && Files.exists(path)) {
            return;
        }
        Path tmp = path.resolveSibling(path.getFileName() + ".tmp");
        Files.writeString(tmp, json, StandardCharsets.UTF_8);
        try {
            Files.move(tmp, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(tmp, path, StandardCopyOption.REPLACE_EXISTING);
        }
        LAST_WRITTEN.put(path, json);
    }

    /** Imports settings written by earlier Spare Maze versions (config/sparemaze/config.json or config/sparemaze.json). */
    private static SpareMazeConfig readLegacy() {
        Path source = Files.exists(OLD_DIR_CONFIG) ? OLD_DIR_CONFIG : (Files.exists(OLD_FILE_CONFIG) ? OLD_FILE_CONFIG : null);
        if (source == null) {
            return null;
        }
        try (Reader reader = Files.newBufferedReader(source, StandardCharsets.UTF_8)) {
            SpareMazeConfig old = GSON.fromJson(reader, SpareMazeConfig.class);
            if (old != null) {
                old.configVersion = Math.min(old.configVersion, 2);
                LOGGER.info("Imported settings from {}", source);
            }
            return old;
        } catch (Exception e) {
            LOGGER.warn("Ignoring unreadable legacy config {}", source, e);
            return null;
        }
    }

    private static void sanitize() {
        SpareMazeConfig c = config;
        if (c.pearl == null) c.pearl = new PearlConfig();
        if (c.mace == null) c.mace = new MaceConfig();
        if (c.axe == null) c.axe = new AxeConfig();
        if (c.spear == null) c.spear = new SpearConfig();
        if (c.targeting == null) c.targeting = new TargetingConfig();
        if (c.keybinds == null) c.keybinds = new LinkedHashMap<>();
        if (c.targeting.priority == null) c.targeting.priority = TargetingConfig.Priority.CLOSEST;
        if (c.targeting.rotation == null) c.targeting.rotation = TargetingConfig.RotationBehavior.OFF;

        if (c.configVersion < 2) {
            if (c.spear.preferredBaseSlot == 1) c.spear.preferredBaseSlot = 0;
        }
        if (c.configVersion < 3) {
            // v3 wires up settings that earlier versions ignored; use the behaviour those versions really had.
            c.axe.fallbackAttackIfNoShield = true;
            c.axe.maxWaitShieldBreakTicks = 3;
        }
        c.configVersion = SpareMazeConfig.CURRENT_VERSION;

        TargetingConfig t = c.targeting;
        t.detectionRange = MathHelper.clamp(t.detectionRange, 1.0, 8.0);
        t.maxTargetingRange = MathHelper.clamp(t.maxTargetingRange, 1.0, 8.0);
        c.mace.switchDelayTicks = MathHelper.clamp(c.mace.switchDelayTicks, 0, 10);
        c.mace.restoreDelayTicks = MathHelper.clamp(c.mace.restoreDelayTicks, 1, 20);
        c.axe.maxWaitShieldBreakTicks = MathHelper.clamp(c.axe.maxWaitShieldBreakTicks, 1, 20);
        c.spear.preferredBaseSlot = MathHelper.clamp(c.spear.preferredBaseSlot, 0, 9);
        c.spear.preferredSpearSlot = MathHelper.clamp(c.spear.preferredSpearSlot, 0, 9);
        c.spear.switchDelayTicks = MathHelper.clamp(c.spear.switchDelayTicks, 0, 10);
        c.spear.restoreDelayTicks = MathHelper.clamp(c.spear.restoreDelayTicks, 1, 20);
        c.pearl.catchTimingSensitivity = MathHelper.clamp(c.pearl.catchTimingSensitivity, 1, 10);
        c.pearl.predictionQuality = MathHelper.clamp(c.pearl.predictionQuality, 10, 60);
        c.pearl.timeoutTicks = MathHelper.clamp(c.pearl.timeoutTicks, 20, 120);
        c.pearl.maxTrackingRange = MathHelper.clamp(c.pearl.maxTrackingRange, 16.0, 96.0);
    }
}
