package com.example.endit26;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class Endit26Config {
    public static final int DEFAULT_X = 100;
    public static final int DEFAULT_Y = 49;
    public static final int DEFAULT_Z = 0;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("endit26.json");

    private static ConfigData data = new ConfigData(DEFAULT_X, DEFAULT_Y, DEFAULT_Z);

    private Endit26Config() {
    }

    public static synchronized void load() {
        if (!Files.exists(CONFIG_PATH)) {
            data = new ConfigData(DEFAULT_X, DEFAULT_Y, DEFAULT_Z);
            save();
            return;
        }

        try (Reader reader = Files.newBufferedReader(CONFIG_PATH, StandardCharsets.UTF_8)) {
            ConfigData loaded = GSON.fromJson(reader, ConfigData.class);
            if (loaded != null) {
                data = loaded;
            } else {
                Endit26Mod.LOGGER.warn("Config file {} was empty; falling back to defaults.", CONFIG_PATH);
                data = new ConfigData(DEFAULT_X, DEFAULT_Y, DEFAULT_Z);
                save();
            }
        } catch (IOException | JsonParseException e) {
            Endit26Mod.LOGGER.error("Failed to read {}; using defaults.", CONFIG_PATH, e);
            data = new ConfigData(DEFAULT_X, DEFAULT_Y, DEFAULT_Z);
        }
    }

    public static synchronized void save() {
        try {
            Path parent = CONFIG_PATH.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH, StandardCharsets.UTF_8)) {
                GSON.toJson(data, writer);
            }
        } catch (IOException e) {
            Endit26Mod.LOGGER.error("Failed to save config to {}", CONFIG_PATH, e);
        }
    }

    public static synchronized void set(int x, int y, int z) {
        data = new ConfigData(x, y, z);
        save();
    }

    public static synchronized void reset() {
        data = new ConfigData(DEFAULT_X, DEFAULT_Y, DEFAULT_Z);
        save();
    }

    public static synchronized BlockPos getSpawnPos() {
        return new BlockPos(data.x, data.y, data.z);
    }

    /**
     * Vanilla creates the obsidian End platform one block below the arrival spawn point
     * (default spawn: (100, 49, 0), default platform origin: (100, 48, 0)).
     */
    public static synchronized BlockPos getPlatformPos() {
        return new BlockPos(data.x, data.y - 1, data.z);
    }

    public static Path getConfigPath() {
        return CONFIG_PATH;
    }

    public static final class ConfigData {
        public int x;
        public int y;
        public int z;

        public ConfigData() {
            this(DEFAULT_X, DEFAULT_Y, DEFAULT_Z);
        }

        public ConfigData(int x, int y, int z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }
}
