package com.blackclient.launcher.ui;

import com.blackclient.authentication.Account;
import com.blackclient.authentication.AccountStore;
import com.blackclient.authentication.MicrosoftAuthService;
import com.blackclient.config.ConfigManager;
import com.blackclient.launcher.runtime.GameProcessLauncher;
import com.blackclient.launcher.runtime.MinecraftInstaller;
import com.blackclient.launcher.runtime.ModManagerService;
import com.blackclient.launcher.runtime.ProfileStore;
import com.blackclient.launcher.runtime.VersionCatalogService;
import com.blackclient.theme.BlackTheme;
import com.blackclient.utilities.LoggerUtil;

import javax.swing.SwingUtilities;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

/**
 * Shared application context connecting all launcher panels to real services.
 */
public class LauncherContext {
    public final ConfigManager configManager = new ConfigManager();
    public final AccountStore accountStore = new AccountStore();
    public final ProfileStore profileStore = new ProfileStore();
    public final VersionCatalogService versionCatalog = new VersionCatalogService();
    public final ModManagerService modManager = new ModManagerService();
    public final MinecraftInstaller installer = new MinecraftInstaller();
    public final GameProcessLauncher gameLauncher = new GameProcessLauncher();
    public final MicrosoftAuthService authService = new MicrosoftAuthService();

    public final ExecutorService executor = Executors.newCachedThreadPool(r -> {
        Thread t = new Thread(r, "BlackClient-Worker");
        t.setDaemon(true);
        return t;
    });

    private final List<Runnable> themeListeners = new CopyOnWriteArrayList<>();
    private final List<Consumer<String>> logListeners = new CopyOnWriteArrayList<>();
    private final List<Runnable> stateListeners = new CopyOnWriteArrayList<>();
    private volatile boolean launching = false;
    private volatile Process activeGameProcess = null;
    private volatile String launchStatus = "Idle — Ready to launch";
    private volatile double launchProgress = 0.0;

    public LauncherContext() {
        configManager.load();
        accountStore.load();
        profileStore.load();
        LoggerUtil.setSink(this::emitLog);
    }

    public BlackTheme theme() {
        return configManager.activeTheme();
    }

    public void addThemeListener(Runnable r) {
        themeListeners.add(r);
    }

    public void notifyThemeChanged() {
        SwingUtilities.invokeLater(() -> {
            for (Runnable r : themeListeners) r.run();
        });
    }

    public void addLogListener(Consumer<String> listener) {
        logListeners.add(listener);
    }

    public void emitLog(String line) {
        SwingUtilities.invokeLater(() -> {
            for (Consumer<String> l : logListeners) l.accept(line);
        });
    }

    public void addStateListener(Runnable r) {
        stateListeners.add(r);
    }

    public void notifyStateChanged() {
        SwingUtilities.invokeLater(() -> {
            for (Runnable r : stateListeners) r.run();
        });
    }

    public boolean isLaunching() {
        return launching;
    }

    public boolean isGameRunning() {
        return activeGameProcess != null && activeGameProcess.isAlive();
    }

    public String launchStatus() {
        return launchStatus;
    }

    public double launchProgress() {
        return launchProgress;
    }

    public void launchGame() {
        if (launching || isGameRunning()) {
            return;
        }
        Account account = accountStore.activeAccount().orElse(null);
        if (account == null) {
            launchStatus = "Please add or select an account in Accounts before launching.";
            emitLog("[Black Client] Launch aborted: no active account selected.");
            notifyStateChanged();
            return;
        }

        launching = true;
        launchProgress = 0.02;
        launchStatus = "Preparing launch...";
        notifyStateChanged();

        executor.submit(() -> {
            try {
                // Refresh expired Microsoft token automatically
                Account active = account;
                if (active.isExpired()) {
                    launchStatus = "Refreshing Microsoft session...";
                    notifyStateChanged();
                    active = authService.refresh(accountStore.microsoftClientId(), active);
                    accountStore.addOrUpdate(active);
                }

                var cfg = configManager.get();
                Path gameDir = Path.of(cfg.gameDirectory);
                var installed = installer.ensureInstalled(
                        gameDir,
                        cfg.minecraftVersion,
                        cfg.fabricLoaderVersion,
                        (msg, pct) -> {
                            launchStatus = msg;
                            launchProgress = pct;
                            emitLog("[Installer] " + msg);
                            notifyStateChanged();
                        }
                );

                launchStatus = "Starting Minecraft " + cfg.minecraftVersion + "...";
                notifyStateChanged();

                activeGameProcess = gameLauncher.launch(
                        cfg,
                        active,
                        installed,
                        this::emitLog,
                        exitCode -> {
                            activeGameProcess = null;
                            launchStatus = "Minecraft exited (code " + exitCode + ")";
                            launchProgress = 0.0;
                            emitLog("[Black Client] " + launchStatus);
                            notifyStateChanged();
                        }
                );

                launchStatus = "Running — MC " + cfg.minecraftVersion + " / Fabric " + cfg.fabricLoaderVersion;
                launchProgress = 1.0;
                if (cfg.closeLauncherOnLaunch) {
                    emitLog("[Black Client] Close-on-launch enabled.");
                }
            } catch (Exception ex) {
                launchStatus = "Launch failed: " + ex.getMessage();
                launchProgress = 0.0;
                LoggerUtil.error("Launcher", "Launch failed", ex);
            } finally {
                launching = false;
                notifyStateChanged();
            }
        });
    }
}
