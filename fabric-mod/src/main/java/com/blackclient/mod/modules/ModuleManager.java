package com.blackclient.mod.modules;

import com.blackclient.config.BlackClientConfig;
import com.blackclient.mod.config.ModConfigBridge;
import com.blackclient.mod.modules.combat.CustomCrosshairModule;
import com.blackclient.mod.modules.combat.HitColorModule;
import com.blackclient.mod.modules.combat.ToggleSprintModule;
import com.blackclient.mod.modules.customization.CustomizationModules;
import com.blackclient.mod.modules.hud.HudModules;
import com.blackclient.mod.modules.performance.PerformanceModules;
import com.blackclient.mod.modules.utility.UtilityModules;
import com.blackclient.mod.modules.visuals.VisualModules;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Central registry for all Black Client modules across all 6 categories.
 */
public final class ModuleManager {
    private static final ModuleManager INSTANCE = new ModuleManager();

    private final Map<String, Module> modules = new LinkedHashMap<>();

    // Strongly-typed references for fast hot-path access (mixins / HUD rendering)
    public final ToggleSprintModule toggleSprint = register(new ToggleSprintModule());
    public final HitColorModule hitColor = register(new HitColorModule());
    public final CustomCrosshairModule customCrosshair = register(new CustomCrosshairModule());

    public final VisualModules.CustomAnimationsModule customAnimations = register(new VisualModules.CustomAnimationsModule());
    public final VisualModules.ParticleControlModule particleControl = register(new VisualModules.ParticleControlModule());
    public final VisualModules.CustomChatModule customChat = register(new VisualModules.CustomChatModule());
    public final VisualModules.ScoreboardModule scoreboard = register(new VisualModules.ScoreboardModule());
    public final VisualModules.CustomMenuBgModule customMenuBg = register(new VisualModules.CustomMenuBgModule());

    public final HudModules.FpsHudModule fpsHud = register(new HudModules.FpsHudModule());
    public final HudModules.CpsHudModule cpsHud = register(new HudModules.CpsHudModule());
    public final HudModules.KeystrokesHudModule keystrokesHud = register(new HudModules.KeystrokesHudModule());
    public final HudModules.CoordinatesHudModule coordinatesHud = register(new HudModules.CoordinatesHudModule());
    public final HudModules.ArmorStatusHudModule armorHud = register(new HudModules.ArmorStatusHudModule());
    public final HudModules.PotionEffectsHudModule potionHud = register(new HudModules.PotionEffectsHudModule());
    public final HudModules.PingHudModule pingHud = register(new HudModules.PingHudModule());
    public final HudModules.InventoryHudModule inventoryHud = register(new HudModules.InventoryHudModule());
    public final HudModules.MemoryHudModule memoryHud = register(new HudModules.MemoryHudModule());

    public final PerformanceModules.FpsOptimizerModule fpsOptimizer = register(new PerformanceModules.FpsOptimizerModule());
    public final PerformanceModules.RenderDistanceModule renderDistance = register(new PerformanceModules.RenderDistanceModule());
    public final PerformanceModules.LowEndPresetModule lowEndPreset = register(new PerformanceModules.LowEndPresetModule());

    public final UtilityModules.ZoomModule zoom = register(new UtilityModules.ZoomModule());
    public final UtilityModules.FullbrightModule fullbright = register(new UtilityModules.FullbrightModule());
    public final UtilityModules.TimeChangerModule timeChanger = register(new UtilityModules.TimeChangerModule());

    public final CustomizationModules.ThemeModule theme = register(new CustomizationModules.ThemeModule());
    public final CustomizationModules.HudStyleModule hudStyle = register(new CustomizationModules.HudStyleModule());

    private ModuleManager() {
    }

    public static ModuleManager get() {
        return INSTANCE;
    }

    private <T extends Module> T register(T module) {
        modules.put(module.id, module);
        return module;
    }

    public Module byId(String id) {
        return modules.get(id);
    }

    public List<Module> all() {
        return Collections.unmodifiableList(new ArrayList<>(modules.values()));
    }

    public List<Module> filter(ModuleCategory category, String query) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        List<Module> out = new ArrayList<>();
        for (Module m : modules.values()) {
            if (category != null && m.category != category) continue;
            if (!q.isEmpty()
                    && !m.name.toLowerCase(Locale.ROOT).contains(q)
                    && !m.description.toLowerCase(Locale.ROOT).contains(q)) {
                continue;
            }
            out.add(m);
        }
        return out;
    }

    public void loadAllFromConfig() {
        BlackClientConfig cfg = ModConfigBridge.config();
        for (Module m : modules.values()) {
            m.loadConfig(cfg.module(m.id));
        }
        customCrosshair.syncFromConfig(cfg.crosshair);
    }

    public void saveAllToConfig() {
        BlackClientConfig cfg = ModConfigBridge.config();
        for (Module m : modules.values()) {
            m.saveConfig(cfg.module(m.id));
        }
        customCrosshair.toCrosshairConfig();
        theme.applyToSharedConfig();
        ModConfigBridge.save();
    }

    public void onClientTick() {
        for (Module m : modules.values()) {
            if (m.isEnabled()) {
                m.onClientTick();
            }
        }
    }
}
