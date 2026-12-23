package com.ahmed.disablehandswing;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** Stored in .minecraft/config/disable-hand-swing.json. Shares nothing with Spare Mace. */
public final class DisableHandSwingConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger("DisableHandSwing");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("disable-hand-swing.json");

    private static final class Data {
        boolean enabled = true;
    }

    private static volatile boolean enabled = true;

    private DisableHandSwingConfig() {}

    public static boolean isEnabled() {
        return enabled;
    }

    public static void setEnabled(boolean value) {
        enabled = value;
        save();
    }

    public static void load() {
        Data data = new Data();
        if (Files.exists(PATH)) {
            try (Reader reader = Files.newBufferedReader(PATH, StandardCharsets.UTF_8)) {
                Data read = GSON.fromJson(reader, Data.class);
                if (read != null) {
                    data = read;
                }
            } catch (Exception e) {
                LOGGER.error("Could not read disable-hand-swing.json, using defaults", e);
                try {
                    Files.move(PATH, PATH.resolveSibling("disable-hand-swing.json.bak"), StandardCopyOption.REPLACE_EXISTING);
                } catch (IOException ignored) {
                    // best effort
                }
            }
        }
        enabled = data.enabled;
        save();
    }

    private static synchronized void save() {
        Data data = new Data();
        data.enabled = enabled;
        try {
            Files.createDirectories(PATH.getParent());
            Path tmp = PATH.resolveSibling("disable-hand-swing.json.tmp");
            Files.writeString(tmp, GSON.toJson(data), StandardCharsets.UTF_8);
            Files.move(tmp, PATH, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            LOGGER.error("Could not save disable-hand-swing.json", e);
        }
    }
}
