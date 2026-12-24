package com.blackclient.config;

import com.blackclient.authentication.Account;
import com.blackclient.authentication.AccountStore;
import com.blackclient.authentication.AccountType;
import com.blackclient.theme.BlackTheme;
import com.blackclient.theme.ThemePreset;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class SharedCoreTest {
    @Test
    void configSavesLoadsAndAppliesPerformanceProfile(@TempDir Path tempDir) throws Exception {
        ConfigManager mgr = new ConfigManager(tempDir);
        mgr.load();
        assertEquals(ThemePreset.OBSIDIAN.name(), mgr.get().themePreset);
        assertTrue(mgr.get().modules.containsKey("fps_hud"));
        assertTrue(mgr.get().hudWidgets.containsKey("keystrokes_hud"));

        mgr.applyPerformanceProfile(PerformanceProfile.LOW_END_LAPTOP);
        mgr.saveNamedConfig("pvp-laptop");

        ConfigManager reloaded = new ConfigManager(tempDir);
        reloaded.load();
        assertEquals(2048, reloaded.get().allocatedMemoryMb);
        assertEquals("LOW_END_LAPTOP", reloaded.get().performanceProfile);
        assertTrue(reloaded.get().module("low_end_preset").enabled);
        assertTrue(reloaded.listNamedConfigs().contains("pvp-laptop"));

        assertTrue(reloaded.loadNamedConfig("pvp-laptop"));
    }

    @Test
    void themeResolvesOverridesSafely() {
        BlackTheme theme = new BlackTheme(ThemePreset.SMOKED_BRONZE, "#8A5244");
        assertEquals(0xFF8A5244, theme.accent());
        assertEquals(0x808A5244, BlackTheme.withAlpha(theme.accent(), 0x80));
        assertEquals("#8A5244", BlackTheme.toHexRgb(theme.accent()));
    }

    @Test
    void accountStoreManagesProfiles(@TempDir Path tempDir) {
        AccountStore store = new AccountStore(tempDir.resolve("accounts.json"));
        store.load();
        Account offline = Account.createOffline("ObsidianPlayer");
        assertEquals(AccountType.OFFLINE, offline.type);
        assertFalse(offline.isExpired());
        assertEquals(36, offline.formattedUuid().length());

        store.addOrUpdate(offline);
        store.setActive(offline);

        AccountStore reloaded = new AccountStore(tempDir.resolve("accounts.json"));
        reloaded.load();
        assertTrue(reloaded.activeAccount().isPresent());
        assertEquals("ObsidianPlayer", reloaded.activeAccount().get().username);
    }
}
