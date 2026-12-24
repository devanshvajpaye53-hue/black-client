package com.blackclient.mod.config;

import com.blackclient.config.BlackClientConfig;
import com.blackclient.config.ConfigManager;
import com.blackclient.theme.BlackTheme;
import com.blackclient.utilities.PlatformUtil;

import java.nio.file.Path;

/**
 * Connects the Fabric mod directly to the shared {@link ConfigManager}
 * ({@code ~/.blackclient/config.json}) so launcher & in-game settings stay synced.
 */
public final class ModConfigBridge {
    private static final ConfigManager MANAGER;

    static {
        String override = System.getProperty("blackclient.config.dir");
        Path dir = (override != null && !override.isBlank())
                ? Path.of(override)
                : PlatformUtil.blackClientDir();
        MANAGER = new ConfigManager(dir);
    }

    private ModConfigBridge() {
    }

    public static ConfigManager manager() {
        return MANAGER;
    }

    public static BlackClientConfig config() {
        return MANAGER.get();
    }

    public static BlackTheme theme() {
        return MANAGER.activeTheme();
    }

    public static void load() {
        MANAGER.load();
    }

    public static void save() {
        MANAGER.save();
    }
}
