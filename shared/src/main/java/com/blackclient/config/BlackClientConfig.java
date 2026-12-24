package com.blackclient.config;

import com.blackclient.theme.ThemePreset;
import com.blackclient.utilities.BrandInfo;
import com.blackclient.utilities.PlatformUtil;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Root shared configuration persisted to disk and read by both the Black Client Launcher
 * and the Fabric mod so theme, performance profile, modules, and HUD layouts stay in sync.
 */
public class BlackClientConfig {
    public int schemaVersion = 1;
    public String clientVersion = BrandInfo.VERSION;

    // Theme & visual identity
    public String themePreset = ThemePreset.OBSIDIAN.name();
    public String accentColorHex = ThemePreset.OBSIDIAN.accentHex;
    public boolean animationsEnabled = true;

    // Performance & launcher settings
    public String performanceProfile = PerformanceProfile.BALANCED.name();
    public String minecraftVersion = BrandInfo.TARGET_MC_VERSION;
    public String fabricLoaderVersion = BrandInfo.TARGET_LOADER_VERSION;
    public String selectedProfileName = "Default 1.21.11";
    public String gameDirectory = PlatformUtil.defaultMinecraftDir().toString();
    public String javaExecutable = PlatformUtil.currentJavaExecutable();
    public int allocatedMemoryMb = 4096;
    public int windowWidth = 1280;
    public int windowHeight = 720;
    public boolean fullscreen = false;
    public boolean closeLauncherOnLaunch = false;
    public String customJvmArgs = "";

    // In-game customization
    public int hitColorRgba = 0x80B85440; // warm crimson-bronze hit tint
    public CrosshairConfig crosshair = new CrosshairConfig();
    public Map<String, ModuleConfig> modules = new LinkedHashMap<>();
    public Map<String, HudWidgetConfig> hudWidgets = new LinkedHashMap<>();

    public static BlackClientConfig createDefaults() {
        BlackClientConfig config = new BlackClientConfig();
        config.seedDefaultModules();
        config.seedDefaultHudPositions();
        return config;
    }

    public void seedDefaultModules() {
        // Combat
        modules.putIfAbsent("toggle_sprint", new ModuleConfig(true));
        modules.putIfAbsent("hit_color", new ModuleConfig(true));
        modules.putIfAbsent("custom_crosshair", new ModuleConfig(true));

        // HUD
        modules.putIfAbsent("fps_hud", new ModuleConfig(true));
        modules.putIfAbsent("cps_hud", new ModuleConfig(true));
        modules.putIfAbsent("keystrokes_hud", new ModuleConfig(true));
        modules.putIfAbsent("coordinates_hud", new ModuleConfig(true));
        modules.putIfAbsent("armor_status_hud", new ModuleConfig(true));
        modules.putIfAbsent("potion_effects_hud", new ModuleConfig(true));
        modules.putIfAbsent("ping_hud", new ModuleConfig(false));
        modules.putIfAbsent("inventory_hud", new ModuleConfig(false));
        modules.putIfAbsent("memory_hud", new ModuleConfig(true));

        // Visuals
        modules.putIfAbsent("custom_animations", new ModuleConfig(true));
        modules.putIfAbsent("particle_control", new ModuleConfig(true));
        modules.putIfAbsent("custom_chat", new ModuleConfig(true));
        modules.putIfAbsent("scoreboard", new ModuleConfig(true));
        modules.putIfAbsent("custom_menu_bg", new ModuleConfig(true));

        // Performance
        modules.putIfAbsent("fps_optimizer", new ModuleConfig(true));
        modules.putIfAbsent("render_distance", new ModuleConfig(false));
        modules.putIfAbsent("low_end_preset", new ModuleConfig(false));

        // Utility
        modules.putIfAbsent("zoom", new ModuleConfig(true));
        modules.putIfAbsent("fullbright", new ModuleConfig(false));
        modules.putIfAbsent("time_changer", new ModuleConfig(false));

        // Customization
        modules.putIfAbsent("theme", new ModuleConfig(true));
        modules.putIfAbsent("hud_style", new ModuleConfig(true));
    }

    public void seedDefaultHudPositions() {
        hudWidgets.putIfAbsent("fps_hud", new HudWidgetConfig(0.012, 0.015, 1.0));
        hudWidgets.putIfAbsent("cps_hud", new HudWidgetConfig(0.012, 0.068, 1.0));
        hudWidgets.putIfAbsent("ping_hud", new HudWidgetConfig(0.012, 0.121, 1.0));
        hudWidgets.putIfAbsent("memory_hud", new HudWidgetConfig(0.012, 0.174, 0.95));
        hudWidgets.putIfAbsent("coordinates_hud", new HudWidgetConfig(0.012, 0.227, 0.95));
        hudWidgets.putIfAbsent("keystrokes_hud", new HudWidgetConfig(0.012, 0.71, 1.0));
        hudWidgets.putIfAbsent("armor_status_hud", new HudWidgetConfig(0.84, 0.72, 1.0));
        hudWidgets.putIfAbsent("potion_effects_hud", new HudWidgetConfig(0.82, 0.04, 0.95));
        hudWidgets.putIfAbsent("inventory_hud", new HudWidgetConfig(0.37, 0.78, 0.9));
    }

    public ModuleConfig module(String id) {
        return modules.computeIfAbsent(id, k -> new ModuleConfig(false));
    }

    public HudWidgetConfig widget(String id) {
        return hudWidgets.computeIfAbsent(id, k -> new HudWidgetConfig());
    }
}
