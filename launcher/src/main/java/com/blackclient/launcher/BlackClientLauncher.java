package com.blackclient.launcher;

import com.blackclient.launcher.ui.LauncherContext;
import com.blackclient.launcher.ui.LauncherFrame;
import com.blackclient.utilities.BrandInfo;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Entry point for the standalone Black Client Desktop Launcher.
 */
public final class BlackClientLauncher {
    private BlackClientLauncher() {
    }

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        if (args.length > 0 && "--version".equals(args[0])) {
            System.out.println(BrandInfo.NAME + " Launcher v" + BrandInfo.VERSION + " (target MC " + BrandInfo.TARGET_MC_VERSION + ")");
            return;
        }

        SwingUtilities.invokeLater(() -> {
            LauncherContext context = new LauncherContext();
            LauncherFrame frame = new LauncherFrame(context);
            frame.setVisible(true);
        });
    }
}
