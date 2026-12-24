package com.blackclient.config;

import com.blackclient.theme.BlackTheme;
import com.blackclient.theme.ThemePreset;
import com.blackclient.utilities.FileUtil;
import com.blackclient.utilities.JsonUtil;
import com.blackclient.utilities.LoggerUtil;
import com.blackclient.utilities.PlatformUtil;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.stream.Stream;

/**
 * Manages loading, saving, exporting, and importing named Black Client configurations.
 * Default location: {@code ~/.blackclient/config.json}, shared by both the launcher and the mod.
 */
public class ConfigManager {
    private static final String LOG_TAG = "Config";
    private final Path configDir;
    private final Path activeConfigFile;
    private final Path profilesDir;
    private final List<Consumer<BlackClientConfig>> listeners = new CopyOnWriteArrayList<>();

    private volatile BlackClientConfig current;

    public ConfigManager() {
        this(PlatformUtil.blackClientDir());
    }

    public ConfigManager(Path configDir) {
        this.configDir = configDir;
        this.activeConfigFile = configDir.resolve("config.json");
        this.profilesDir = configDir.resolve("configs");
        this.current = BlackClientConfig.createDefaults();
    }

    public Path configDir() {
        return configDir;
    }

    public Path activeConfigFile() {
        return activeConfigFile;
    }

    public Path profilesDir() {
        return profilesDir;
    }

    public BlackClientConfig get() {
        return current;
    }

    public BlackTheme activeTheme() {
        ThemePreset preset = ThemePreset.fromName(current.themePreset);
        return new BlackTheme(preset, current.accentColorHex);
    }

    public void addListener(Consumer<BlackClientConfig> listener) {
        listeners.add(listener);
    }

    public void load() {
        try {
            FileUtil.ensureDir(configDir);
            FileUtil.ensureDir(profilesDir);
            if (!Files.exists(activeConfigFile)) {
                current = BlackClientConfig.createDefaults();
                save();
                return;
            }
            String json = FileUtil.readString(activeConfigFile);
            BlackClientConfig loaded = JsonUtil.fromJson(json, BlackClientConfig.class);
            if (loaded == null) {
                throw new IOException("Parsed configuration was null");
            }
            if (loaded.crosshair == null) {
                loaded.crosshair = new CrosshairConfig();
            }
            if (loaded.modules == null) {
                loaded.modules = new java.util.LinkedHashMap<>();
            }
            if (loaded.hudWidgets == null) {
                loaded.hudWidgets = new java.util.LinkedHashMap<>();
            }
            loaded.seedDefaultModules();
            loaded.seedDefaultHudPositions();
            current = loaded;
            notifyListeners();
            LoggerUtil.info(LOG_TAG, "Loaded configuration from " + activeConfigFile);
        } catch (Exception ex) {
            LoggerUtil.error(LOG_TAG, "Failed to load config, falling back to defaults", ex);
            current = BlackClientConfig.createDefaults();
            save();
        }
    }

    public void save() {
        try {
            String json = JsonUtil.toJson(current);
            FileUtil.writeStringAtomic(activeConfigFile, json);
            notifyListeners();
        } catch (IOException ex) {
            LoggerUtil.error(LOG_TAG, "Failed to save configuration to " + activeConfigFile, ex);
        }
    }

    public void saveNamedConfig(String name) throws IOException {
        String safe = sanitizeName(name);
        FileUtil.ensureDir(profilesDir);
        Path target = profilesDir.resolve(safe + ".json");
        FileUtil.writeStringAtomic(target, JsonUtil.toJson(current));
        LoggerUtil.info(LOG_TAG, "Saved named config '" + safe + "'");
    }

    public boolean loadNamedConfig(String name) throws IOException {
        String safe = sanitizeName(name);
        Path target = profilesDir.resolve(safe + ".json");
        if (!Files.exists(target)) {
            return false;
        }
        BlackClientConfig loaded = JsonUtil.fromJson(FileUtil.readString(target), BlackClientConfig.class);
        if (loaded == null) {
            return false;
        }
        loaded.seedDefaultModules();
        loaded.seedDefaultHudPositions();
        current = loaded;
        save();
        LoggerUtil.info(LOG_TAG, "Loaded named config '" + safe + "'");
        return true;
    }

    public List<String> listNamedConfigs() {
        List<String> names = new ArrayList<>();
        if (!Files.exists(profilesDir)) {
            return names;
        }
        try (Stream<Path> stream = Files.list(profilesDir)) {
            stream.filter(p -> p.toString().endsWith(".json"))
                    .map(p -> p.getFileName().toString())
                    .map(s -> s.substring(0, s.length() - 5))
                    .sorted()
                    .forEach(names::add);
        } catch (IOException ex) {
            LoggerUtil.error(LOG_TAG, "Failed listing named configs", ex);
        }
        return names;
    }

    public void applyPerformanceProfile(PerformanceProfile profile) {
        current.performanceProfile = profile.name();
        current.allocatedMemoryMb = profile.recommendedMemoryMb;
        current.animationsEnabled = profile.smoothAnimations;
        current.module("particle_control").set("scale", profile.particleScale);
        current.module("render_distance").set("distance", (double) profile.recommendedRenderDistance);
        current.module("low_end_preset").enabled = (profile == PerformanceProfile.LOW_END_LAPTOP);
        save();
    }

    private void notifyListeners() {
        BlackClientConfig snapshot = current;
        for (Consumer<BlackClientConfig> listener : listeners) {
            try {
                listener.accept(snapshot);
            } catch (Exception ex) {
                LoggerUtil.error(LOG_TAG, "Config listener failed", ex);
            }
        }
    }

    private String sanitizeName(String raw) {
        if (raw == null || raw.isBlank()) {
            return "default";
        }
        String sanitized = raw.trim().replaceAll("[^a-zA-Z0-9._-]", "_");
        return sanitized.isBlank() ? "default" : sanitized;
    }
}
