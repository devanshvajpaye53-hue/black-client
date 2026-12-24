package com.blackclient.mod.modules.utility;

import com.blackclient.mod.modules.Module;
import com.blackclient.mod.modules.ModuleCategory;
import com.blackclient.mod.modules.settings.BooleanSetting;
import com.blackclient.mod.modules.settings.NumberSetting;
import net.minecraft.client.Minecraft;

/**
 * Utility & quality-of-life client modules (Zoom, Fullbright, Time Changer).
 */
public final class UtilityModules {
    private UtilityModules() {
    }

    public static class ZoomModule extends Module {
        public final NumberSetting factor = addSetting(new NumberSetting("factor", "Zoom Factor", "Camera magnification multiplier when holding Zoom key (C).", 3.0, 1.5, 8.0, 0.25));
        public final BooleanSetting smoothScroll = addSetting(new BooleanSetting("scroll", "Scroll Adjust", "Adjust zoom magnification dynamically with mouse wheel.", true));

        private volatile boolean activeZoom = false;
        private volatile double dynamicMultiplier = 1.0;

        public ZoomModule() {
            super("zoom", "Zoom", "Hold C (configurable) for smooth optical zoom with scroll wheel.", ModuleCategory.UTILITY, true);
        }

        public void setZooming(boolean zooming) {
            if (!zooming && activeZoom) {
                dynamicMultiplier = 1.0;
            }
            this.activeZoom = zooming;
        }

        public boolean isZooming() {
            return isEnabled() && activeZoom;
        }

        public void onScroll(double delta) {
            if (isZooming() && smoothScroll.get()) {
                dynamicMultiplier = Math.max(0.6, Math.min(3.5, dynamicMultiplier + delta * 0.25));
            }
        }

        public float applyFov(float vanillaFov) {
            if (!isZooming()) return vanillaFov;
            double totalDiv = Math.max(1.2, factor.get() * dynamicMultiplier);
            return (float) (vanillaFov / totalDiv);
        }
    }

    public static class FullbrightModule extends Module {
        private double previousGamma = 1.0;

        public FullbrightModule() {
            super("fullbright", "Fullbright", "Boost brightness cleanly for caves and dark arenas.", ModuleCategory.UTILITY, false);
        }

        @Override
        protected void onEnable() {
            Minecraft mc = Minecraft.getInstance();
            if (mc.options != null) {
                previousGamma = mc.options.gamma().get();
                mc.options.gamma().set(1.0);
            }
        }

        @Override
        protected void onDisable() {
            Minecraft mc = Minecraft.getInstance();
            if (mc.options != null) {
                mc.options.gamma().set(previousGamma);
            }
        }
    }

    public static class TimeChangerModule extends Module {
        public final NumberSetting timeOfDay = addSetting(new NumberSetting("time", "Client Time", "Fixed world time (6000=noon, 18000=midnight).", 6000.0, 0.0, 24000.0, 500.0));

        public TimeChangerModule() {
            super("time_changer", "Time Changer", "Override client-side sky time preference.", ModuleCategory.UTILITY, false);
        }
    }
}
