package com.blackclient.mod.modules.combat;

import com.blackclient.config.CrosshairConfig;
import com.blackclient.mod.config.ModConfigBridge;
import com.blackclient.mod.modules.Module;
import com.blackclient.mod.modules.ModuleCategory;
import com.blackclient.mod.modules.settings.BooleanSetting;
import com.blackclient.mod.modules.settings.ModeSetting;
import com.blackclient.mod.modules.settings.NumberSetting;

import java.util.List;

/**
 * Replaces the vanilla crosshair with Black Client's customizable vector crosshair.
 */
public class CustomCrosshairModule extends Module {
    public final ModeSetting style = addSetting(new ModeSetting(
            "style", "Style", "Crosshair geometry preset.",
            "CROSS", List.of("CROSS", "DOT", "CIRCLE", "T_SHAPE", "CROSS_DOT")
    ));
    public final NumberSetting size = addSetting(new NumberSetting("size", "Arm Size", "Length of crosshair arms.", 5.0, 1.0, 14.0, 1.0));
    public final NumberSetting gap = addSetting(new NumberSetting("gap", "Center Gap", "Spacing around center pixel.", 3.0, 0.0, 10.0, 1.0));
    public final NumberSetting thickness = addSetting(new NumberSetting("thickness", "Thickness", "Stroke width of lines.", 1.5, 1.0, 4.0, 0.5));
    public final BooleanSetting outline = addSetting(new BooleanSetting("outline", "Outline", "Draw dark contrast border.", true));
    public final BooleanSetting highlightTarget = addSetting(new BooleanSetting("target_color", "Target Highlight", "Tint crosshair when aiming at an entity.", true));
    public final BooleanSetting dynamicGap = addSetting(new BooleanSetting("dynamic_gap", "Dynamic Gap", "Expand crosshair slightly during attack swing.", false));

    public CustomCrosshairModule() {
        super("custom_crosshair", "Custom Crosshair", "Customizable PvP vector crosshair & live editor.", ModuleCategory.COMBAT, true);
    }

    public CrosshairConfig toCrosshairConfig() {
        CrosshairConfig cfg = ModConfigBridge.config().crosshair;
        cfg.style = style.get();
        cfg.size = size.get();
        cfg.gap = gap.get();
        cfg.thickness = thickness.get();
        cfg.outline = outline.get();
        cfg.highlightTarget = highlightTarget.get();
        cfg.dynamicGap = dynamicGap.get();
        return cfg;
    }

    public void syncFromConfig(CrosshairConfig cfg) {
        style.set(cfg.style);
        size.set(cfg.size);
        gap.set(cfg.gap);
        thickness.set(cfg.thickness);
        outline.set(cfg.outline);
        highlightTarget.set(cfg.highlightTarget);
        dynamicGap.set(cfg.dynamicGap);
    }
}
