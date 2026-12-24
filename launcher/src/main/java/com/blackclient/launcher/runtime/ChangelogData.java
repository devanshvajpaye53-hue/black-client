package com.blackclient.launcher.runtime;

import com.blackclient.launcher.ChangelogEntry;

import java.util.List;

/**
 * Curated release notes and announcements for Black Client.
 */
public final class ChangelogData {
    private ChangelogData() {
    }

    public static List<ChangelogEntry> entries() {
        return List.of(
                new ChangelogEntry(
                        "1.0.0",
                        "2026-12-24",
                        "RELEASE",
                        "Black Client Initial Obsidian Release",
                        List.of(
                                "Original matte obsidian & dark bronze UI shared across Launcher and In-Game Mod Menu.",
                                "Full Minecraft 1.21.11 + Fabric Loader 0.20.1 support with Java 21 toolchain.",
                                "Shared configuration system synced via ~/.blackclient/config.json.",
                                "Real Microsoft OAuth 2.0 Device Code authentication chain.",
                                "Live Mod Manager reading fabric.mod.json metadata with instant enable/disable.",
                                "Complete PvP & HUD module suite: Custom Crosshair, CPS, Keystrokes, Armor, Potions, Coords, FPS, Ping, Inventory, Memory, Toggle Sprint, Hit Color.",
                                "Interactive drag-and-drop HUD Editor with alignment guides and snap grid.",
                                "Performance profiles (Low-End Laptop, Ultra FPS, Balanced, Quality) with tailored G1GC flags."
                        )
                ),
                new ChangelogEntry(
                        "0.9.0",
                        "2026-12-10",
                        "BETA",
                        "Shared Core & Rendering Engine",
                        List.of(
                                "Unified BlackTheme palette resolver for Swing and Minecraft GuiGraphics.",
                                "Atomic config writes to guard against corrupted profiles on abrupt exit.",
                                "Smooth animation curves and low-overhead background rendering."
                        )
                )
        );
    }
}
