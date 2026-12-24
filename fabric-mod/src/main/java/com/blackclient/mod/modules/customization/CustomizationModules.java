package com.blackclient.mod.modules.customization;

import com.blackclient.mod.config.ModConfigBridge;
import com.blackclient.mod.modules.Module;
import com.blackclient.mod.modules.ModuleCategory;
import com.blackclient.mod.modules.settings.BooleanSetting;
import com.blackclient.mod.modules.settings.ModeSetting;
import com.blackclient.mod.modules.settings.NumberSetting;
import com.blackclient.theme.ThemePreset;

import java.util.List;

/**
 * Customization modules synced directly with the launcher's shared obsidian theme config.
 */
public final class CustomizationModules {
    private CustomizationModules() {
    }

    public static class ThemeModule extends Module {
        public final ModeSetting preset = addSetting(new ModeSetting(
                "preset", "Theme Preset", "Obsidian palette applied to menus & HUD.",
                ThemePreset.OBSIDIAN.name(),
                List.of("OBSIDIAN", "SMOKED_BRONZE", "CARBON_ASH", "VOID_ESPRESSO")
        ));
        public final ModeSetting accent = addSetting(new ModeSetting(
                "accent", "Accent Color", "Secondary bronze/brown accent color.",
                "#6B4C35",
                List.of("#6B4C35", "#9B6B43", "#7D6B5D", "#5C3D2E", "#8A5244", "#64726A")
        ));

        public ThemeModule() {
            super("theme", "Obsidian Theme", "Customize the global Black Client theme and accent color.", ModuleCategory.CUSTOMIZATION, true);
        }

        public void applyToSharedConfig() {
            ModConfigBridge.config().themePreset = preset.get();
            ModConfigBridge.config().accentColorHex = accent.get();
            ModConfigBridge.save();
        }
    }

    public static class HudStyleModule extends Module {
        public final NumberSetting bgAlpha = addSetting(new NumberSetting("bg_alpha", "HUD Opacity", "Background opacity for on-screen widgets.", 0.78, 0.0, 1.0, 0.05));
        public final BooleanSetting showBorders = addSetting(new BooleanSetting("borders", "Subtle Borders", "Draw hairline grey borders around HUD cards.", true));
        public final BooleanSetting accentBar = addSetting(new BooleanSetting("accent_bar", "Accent Indicator", "Show a thin bronze bar on active HUD widgets.", true));

        public HudStyleModule() {
            super("hud_style", "HUD Style", "Adjust global opacity, borders, and obsidian card styling.", ModuleCategory.CUSTOMIZATION, true);
        }
    }
}
