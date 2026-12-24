package com.blackclient.mod.modules.visuals;

import com.blackclient.mod.modules.Module;
import com.blackclient.mod.modules.ModuleCategory;
import com.blackclient.mod.modules.settings.BooleanSetting;
import com.blackclient.mod.modules.settings.ModeSetting;
import com.blackclient.mod.modules.settings.NumberSetting;

import java.util.List;

/**
 * Contains Black Client's visual modules controlling animations, particles, chat,
 * scoreboard appearance, and obsidian menu backgrounds.
 */
public final class VisualModules {
    private VisualModules() {
    }

    public static class CustomAnimationsModule extends Module {
        public final NumberSetting speed = addSetting(new NumberSetting("speed", "Animation Speed", "UI easing speed multiplier.", 1.0, 0.4, 2.0, 0.1));
        public final BooleanSetting smoothMenus = addSetting(new BooleanSetting("smooth_menus", "Smooth Menus", "Animate opening and toggling inside Black Client screens.", true));

        public CustomAnimationsModule() {
            super("custom_animations", "Custom Animations", "Smooth transitions across client screens and widgets.", ModuleCategory.VISUALS, true);
        }
    }

    public static class ParticleControlModule extends Module {
        public final NumberSetting scale = addSetting(new NumberSetting("scale", "Spawn Rate", "Fraction of world particles allowed to spawn (improves FPS).", 0.75, 0.0, 1.0, 0.05));
        public final BooleanSetting disableExplosions = addSetting(new BooleanSetting("no_explosions", "Reduce Explosions", "Suppress heavy smoke/explosion particle bursts.", false));

        public ParticleControlModule() {
            super("particle_control", "Particle Control", "Customize or throttle particle density for cleaner visuals and FPS.", ModuleCategory.VISUALS, true);
        }
    }

    public static class CustomChatModule extends Module {
        public final BooleanSetting obsidianBackground = addSetting(new BooleanSetting("obsidian_bg", "Obsidian Backdrop", "Use subtle charcoal tint behind chat lines.", true));
        public final BooleanSetting cleanBorder = addSetting(new BooleanSetting("border", "Accent Strip", "Show a thin bronze left accent bar on chat.", true));
        public final NumberSetting opacity = addSetting(new NumberSetting("opacity", "Background Opacity", "Opacity of the custom chat backdrop.", 0.65, 0.1, 0.95, 0.05));

        public CustomChatModule() {
            super("custom_chat", "Custom Chat", "Refined matte obsidian chat appearance.", ModuleCategory.VISUALS, true);
        }
    }

    public static class ScoreboardModule extends Module {
        public final BooleanSetting hideScoreboard = addSetting(new BooleanSetting("hide", "Hide Scoreboard", "Completely hide the sidebar scoreboard.", false));
        public final BooleanSetting hideNumbers = addSetting(new BooleanSetting("hide_numbers", "Hide Red Numbers", "Strip vanilla red score digits for a cleaner look.", true));
        public final BooleanSetting obsidianStyle = addSetting(new BooleanSetting("obsidian_style", "Obsidian Backdrop", "Style scoreboard with matte dark tones.", true));

        public ScoreboardModule() {
            super("scoreboard", "Scoreboard", "Customize or clean up the sidebar scoreboard.", ModuleCategory.VISUALS, true);
        }
    }

    public static class CustomMenuBgModule extends Module {
        public final BooleanSetting animateGrid = addSetting(new BooleanSetting("animate_grid", "Animated Grid", "Subtle drifting obsidian architectural grid on title screen.", true));
        public final ModeSetting style = addSetting(new ModeSetting("style", "Style", "Menu background visual theme.", "Obsidian Grid", List.of("Obsidian Grid", "Static Matte")));

        public CustomMenuBgModule() {
            super("custom_menu_bg", "Menu Background", "Replace title screen backdrop with Black Client obsidian theme.", ModuleCategory.VISUALS, true);
        }
    }
}
