package com.blackclient.mod.modules.hud;

import com.blackclient.mod.modules.Module;
import com.blackclient.mod.modules.ModuleCategory;
import com.blackclient.mod.modules.settings.BooleanSetting;

/**
 * Toggleable HUD module wrappers paired 1:1 with draggable widgets inside {@code HudManager}.
 */
public final class HudModules {
    private HudModules() {
    }

    public static class FpsHudModule extends Module {
        public FpsHudModule() {
            super("fps_hud", "FPS Counter", "Display live frames per second.", ModuleCategory.HUD, true);
        }
    }

    public static class CpsHudModule extends Module {
        public final BooleanSetting showRightClick = addSetting(new BooleanSetting("show_rmb", "Show RMB CPS", "Include right-click CPS next to left-click CPS.", true));

        public CpsHudModule() {
            super("cps_hud", "CPS Counter", "Display rolling left/right clicks per second.", ModuleCategory.HUD, true);
        }
    }

    public static class KeystrokesHudModule extends Module {
        public final BooleanSetting showMouse = addSetting(new BooleanSetting("show_mouse", "Show LMB/RMB", "Display mouse buttons beneath WASD.", true));
        public final BooleanSetting showSpace = addSetting(new BooleanSetting("show_space", "Show Spacebar", "Display spacebar indicator.", true));

        public KeystrokesHudModule() {
            super("keystrokes_hud", "Keystrokes", "Display live WASD, mouse clicks, and spacebar presses.", ModuleCategory.HUD, true);
        }
    }

    public static class CoordinatesHudModule extends Module {
        public final BooleanSetting showFacing = addSetting(new BooleanSetting("show_facing", "Show Facing", "Include cardinal compass direction.", true));

        public CoordinatesHudModule() {
            super("coordinates_hud", "Coordinates", "Display player X, Y, Z position and direction.", ModuleCategory.HUD, true);
        }
    }

    public static class ArmorStatusHudModule extends Module {
        public final BooleanSetting showPercent = addSetting(new BooleanSetting("show_pct", "Durability %", "Show remaining durability percentage.", true));

        public ArmorStatusHudModule() {
            super("armor_status_hud", "Armor Status", "Display equipped armor pieces and durability.", ModuleCategory.HUD, true);
        }
    }

    public static class PotionEffectsHudModule extends Module {
        public PotionEffectsHudModule() {
            super("potion_effects_hud", "Potion Effects", "Display active status effects and durations.", ModuleCategory.HUD, true);
        }
    }

    public static class PingHudModule extends Module {
        public PingHudModule() {
            super("ping_hud", "Ping Display", "Display current server latency in milliseconds.", ModuleCategory.HUD, false);
        }
    }

    public static class InventoryHudModule extends Module {
        public InventoryHudModule() {
            super("inventory_hud", "Inventory HUD", "Compact on-screen preview of main inventory slots.", ModuleCategory.HUD, false);
        }
    }

    public static class MemoryHudModule extends Module {
        public MemoryHudModule() {
            super("memory_hud", "Memory Display", "Display live JVM RAM usage and heap allocation bar.", ModuleCategory.HUD, true);
        }
    }
}
