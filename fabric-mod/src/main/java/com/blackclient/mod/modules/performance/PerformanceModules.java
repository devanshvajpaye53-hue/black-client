package com.blackclient.mod.modules.performance;

import com.blackclient.config.PerformanceProfile;
import com.blackclient.mod.config.ModConfigBridge;
import com.blackclient.mod.modules.Module;
import com.blackclient.mod.modules.ModuleCategory;
import com.blackclient.mod.modules.settings.BooleanSetting;
import com.blackclient.mod.modules.settings.NumberSetting;
import net.minecraft.client.Minecraft;

/**
 * Real performance optimization modules that directly adjust Minecraft options
 * and apply Black Client's shared hardware profiles.
 */
public final class PerformanceModules {
    private PerformanceModules() {
    }

    public static class FpsOptimizerModule extends Module {
        public final BooleanSetting disableEntityShadows = addSetting(new BooleanSetting("no_shadows", "Disable Entity Shadows", "Turn off soft blob shadows beneath entities.", false));
        public final BooleanSetting disableBobbing = addSetting(new BooleanSetting("no_bobbing", "Disable View Bobbing", "Keep camera steady for PvP clarity and lower motion.", false));
        public final BooleanSetting reducedParticles = addSetting(new BooleanSetting("trim_particles", "Fast Particle Mode", "Throttle heavy particle bursts during combat.", true));

        public FpsOptimizerModule() {
            super("fps_optimizer", "FPS Optimizer", "Lightweight visual trims to keep frame pacing steady.", ModuleCategory.PERFORMANCE, true);
        }

        @Override
        protected void onEnable() {
            applyOptions();
        }

        public void applyOptions() {
            Minecraft mc = Minecraft.getInstance();
            if (mc.options == null) return;
            if (disableEntityShadows.get()) {
                mc.options.entityShadows().set(false);
            }
            if (disableBobbing.get()) {
                mc.options.bobView().set(false);
            }
        }
    }

    public static class RenderDistanceModule extends Module {
        public final NumberSetting distance = addSetting(new NumberSetting("distance", "Render Distance", "Target chunk render distance when enabled.", 8.0, 2.0, 24.0, 1.0));
        private int previousDistance = -1;

        public RenderDistanceModule() {
            super("render_distance", "Render Distance", "Quickly override chunk render distance for FPS control.", ModuleCategory.PERFORMANCE, false);
        }

        @Override
        protected void onEnable() {
            Minecraft mc = Minecraft.getInstance();
            if (mc.options == null) return;
            previousDistance = mc.options.renderDistance().get();
            mc.options.renderDistance().set(distance.intValue());
        }

        @Override
        protected void onDisable() {
            Minecraft mc = Minecraft.getInstance();
            if (mc.options != null && previousDistance > 0) {
                mc.options.renderDistance().set(previousDistance);
            }
        }

        @Override
        public void onClientTick() {
            if (!isEnabled()) return;
            Minecraft mc = Minecraft.getInstance();
            if (mc.options != null && mc.options.renderDistance().get() != distance.intValue()) {
                mc.options.renderDistance().set(distance.intValue());
            }
        }
    }

    public static class LowEndPresetModule extends Module {
        public LowEndPresetModule() {
            super("low_end_preset", "Low-End Laptop Mode", "Apply low-RAM, low-particle, 6-chunk render distance profile.", ModuleCategory.PERFORMANCE, false);
        }

        @Override
        protected void onEnable() {
            ModConfigBridge.manager().applyPerformanceProfile(PerformanceProfile.LOW_END_LAPTOP);
            Minecraft mc = Minecraft.getInstance();
            if (mc.options != null) {
                mc.options.renderDistance().set(6);
                mc.options.entityShadows().set(false);
            }
        }
    }
}
