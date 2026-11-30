package com.example.overlay.config;

import com.example.overlay.module.ModuleManager;
import com.example.overlay.module.OverlayModule;
import com.example.overlay.setting.BoolSetting;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;

/** Speichert Modulzustände und Einstellungen in config/overlay.json. */
public final class ConfigManager {
    private static final Logger LOGGER = LoggerFactory.getLogger("overlay");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("overlay.json");

    private ConfigManager() {
    }

    public static void load(ModuleManager manager) {
        if (!Files.exists(FILE)) {
            return;
        }
        try (Reader reader = Files.newBufferedReader(FILE)) {
            JsonObject root = GSON.fromJson(reader, JsonObject.class);
            if (root == null) {
                return;
            }
            for (OverlayModule module : manager.all()) {
                if (!root.has(module.getName())) {
                    continue;
                }
                JsonObject entry = root.getAsJsonObject(module.getName());
                if (entry.has("enabled")) {
                    module.setEnabledQuietly(entry.get("enabled").getAsBoolean());
                }
                if (entry.has("settings")) {
                    JsonObject settings = entry.getAsJsonObject("settings");
                    for (BoolSetting setting : module.getSettings()) {
                        if (settings.has(setting.getName())) {
                            setting.set(settings.get(setting.getName()).getAsBoolean());
                        }
                    }
                }
            }
        } catch (IOException | RuntimeException e) {
            LOGGER.warn("Could not read {}", FILE, e);
        }
    }

    public static void save(ModuleManager manager) {
        JsonObject root = new JsonObject();
        for (OverlayModule module : manager.all()) {
            JsonObject entry = new JsonObject();
            entry.addProperty("enabled", module.isEnabled());
            JsonObject settings = new JsonObject();
            for (BoolSetting setting : module.getSettings()) {
                settings.addProperty(setting.getName(), setting.get());
            }
            entry.add("settings", settings);
            root.add(module.getName(), entry);
        }
        try {
            Files.writeString(FILE, GSON.toJson(root));
        } catch (IOException e) {
            LOGGER.warn("Could not write {}", FILE, e);
        }
    }
}
