package com.blackclient.mod.modules.combat;

import com.blackclient.mod.modules.Module;
import com.blackclient.mod.modules.ModuleCategory;
import com.blackclient.mod.modules.settings.ModeSetting;
import com.blackclient.mod.modules.settings.NumberSetting;
import com.blackclient.mod.utilities.ColorUtil;

import java.util.List;

/**
 * Customizes the entity hurt-flash tint color applied by {@code LivingEntityRendererMixin}.
 */
public class HitColorModule extends Module {
    public final ModeSetting colorPreset = addSetting(new ModeSetting(
            "preset",
            "Hit Tint",
            "Color preset applied when entities take damage.",
            "Crimson Bronze",
            List.of("Crimson Bronze", "Obsidian Glow", "Amber", "Ice White", "Emerald", "Vanilla Red")
    ));
    public final NumberSetting intensity = addSetting(new NumberSetting(
            "intensity",
            "Tint Opacity",
            "Strength of the custom hit overlay tint.",
            0.55, 0.1, 1.0, 0.05
    ));

    public HitColorModule() {
        super("hit_color", "Hit Color", "Customize the color flash when hitting entities.", ModuleCategory.COMBAT, true);
    }

    public int resolvedTintArgb() {
        int rgb = switch (colorPreset.get()) {
            case "Obsidian Glow" -> 0x8A6447;
            case "Amber" -> 0xD98A36;
            case "Ice White" -> 0xE8EEF5;
            case "Emerald" -> 0x52B788;
            case "Vanilla Red" -> 0xE04040;
            default -> 0xB85440;
        };
        int alpha = Math.max(25, Math.min(255, (int) Math.round(intensity.get() * 255.0)));
        return ColorUtil.withAlpha(0xFF000000 | rgb, alpha);
    }
}
