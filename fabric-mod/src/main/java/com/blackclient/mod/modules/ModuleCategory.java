package com.blackclient.mod.modules;

/**
 * Six core categories displayed in Black Client's in-game Mod Menu.
 */
public enum ModuleCategory {
    COMBAT("Combat", "PvP utilities, crosshair, sprint & hit feedback"),
    VISUALS("Visuals", "Animations, particles, chat, scoreboard & menus"),
    HUD("HUD", "On-screen counters, status widgets & telemetry"),
    PERFORMANCE("Performance", "FPS tuning, render distance & low-end presets"),
    UTILITY("Utility", "Zoom, lighting & quality-of-life tools"),
    CUSTOMIZATION("Customization", "Obsidian themes, accents & HUD styling");

    public final String displayName;
    public final String description;

    ModuleCategory(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }
}
