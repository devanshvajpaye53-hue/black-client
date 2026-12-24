package com.blackclient.launcher.ui.panels;

import com.blackclient.authentication.Account;
import com.blackclient.config.PerformanceProfile;
import com.blackclient.launcher.ChangelogEntry;
import com.blackclient.launcher.FabricProfileInfo;
import com.blackclient.launcher.runtime.ChangelogData;
import com.blackclient.launcher.ui.BrandLogoPainter;
import com.blackclient.launcher.ui.LauncherContext;
import com.blackclient.launcher.ui.ObsidianComponents;
import com.blackclient.launcher.ui.ObsidianComponents.ObsidianButton;
import com.blackclient.launcher.ui.ObsidianComponents.ObsidianCard;
import com.blackclient.launcher.utilities.SystemMonitor;
import com.blackclient.theme.BlackTheme;
import com.blackclient.utilities.BrandInfo;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.nio.file.Path;
import java.util.List;

/**
 * 1Client-inspired obsidian Home Dashboard with quick launch, version/profile selectors,
 * live system telemetry, changelog preview, and live launch console.
 */
public class HomePanel extends JPanel {
    private final LauncherContext ctx;
    private final JComboBox<FabricProfileInfo> profileBox;
    private final JComboBox<String> versionBox;
    private final ObsidianButton launchButton;
    private final JLabel statusLabel;
    private final JProgressBar progressBar;
    private final JLabel accountLabel;
    private final JLabel memValue = new JLabel("--");
    private final JLabel memSub = new JLabel("Detecting...");
    private final JLabel cpuValue = new JLabel("--");
    private final JLabel cpuSub = new JLabel("Detecting...");
    private final JLabel modsValue = new JLabel("--");
    private final JLabel modsSub = new JLabel("Active mods dir");
    private final JLabel profileValue = new JLabel("--");
    private final JLabel profileSub = new JLabel("JVM tuning");
    private final JTextArea consoleArea = new JTextArea();

    public HomePanel(LauncherContext ctx, Runnable navigateToVersions, Runnable navigateToAccounts) {
        this.ctx = ctx;
        setOpaque(false);
        setLayout(new BorderLayout(0, 16));
        setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));

        // Top hero launch banner
        ObsidianCard hero = new ObsidianCard(ctx::theme, 16, true) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                BlackTheme t = ctx.theme();
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Subtle bronze corner sheen
                g2.setColor(ObsidianComponents.c(BlackTheme.withAlpha(t.accent(), 26)));
                g2.fill(new RoundRectangle2D.Double(getWidth() - 260, 0, 260, getHeight(), 16, 16));
                BrandLogoPainter.paint(g2, 22, 24, 62, t);
                g2.dispose();
            }
        };
        hero.setLayout(new BorderLayout(16, 12));
        hero.setBorder(BorderFactory.createEmptyBorder(20, 102, 20, 24));

        JPanel heroText = new JPanel();
        heroText.setOpaque(false);
        heroText.setLayout(new BoxLayout(heroText, BoxLayout.Y_AXIS));
        JLabel title = new JLabel(BrandInfo.NAME + "  " + BrandInfo.VERSION);
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(ObsidianComponents.c(ctx.theme().textPrimary()));
        JLabel tagline = ObsidianComponents.muted(BrandInfo.TAGLINE + "  ·  Minecraft " + ctx.configManager.get().minecraftVersion, ctx::theme);
        accountLabel = ObsidianComponents.muted("", ctx::theme);
        heroText.add(title);
        heroText.add(Box.createVerticalStrut(4));
        heroText.add(tagline);
        heroText.add(Box.createVerticalStrut(8));
        heroText.add(accountLabel);

        // Quick controls row
        JPanel selectorRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        selectorRow.setOpaque(false);
        profileBox = ObsidianComponents.comboBox(ctx::theme);
        profileBox.setPreferredSize(new Dimension(250, 34));
        versionBox = ObsidianComponents.comboBox(ctx::theme);
        versionBox.setPreferredSize(new Dimension(118, 34));
        versionBox.addItem("1.21.11");
        versionBox.addItem("1.21.10");
        versionBox.addItem("1.21.8");
        versionBox.addItem("1.21.4");
        versionBox.addItem("1.21.1");
        versionBox.setSelectedItem(ctx.configManager.get().minecraftVersion);

        profileBox.addActionListener(e -> {
            Object selected = profileBox.getSelectedItem();
            if (selected instanceof FabricProfileInfo info) {
                var cfg = ctx.configManager.get();
                cfg.selectedProfileName = info.name;
                cfg.minecraftVersion = info.minecraftVersion;
                cfg.fabricLoaderVersion = info.fabricLoaderVersion;
                cfg.performanceProfile = info.performanceProfile;
                cfg.allocatedMemoryMb = info.memoryMb;
                versionBox.setSelectedItem(info.minecraftVersion);
                ctx.configManager.save();
                refreshStats();
            }
        });
        versionBox.addActionListener(e -> {
            Object selected = versionBox.getSelectedItem();
            if (selected instanceof String v) {
                ctx.configManager.get().minecraftVersion = v;
                ctx.configManager.save();
                tagline.setText(BrandInfo.TAGLINE + "  ·  Minecraft " + v);
            }
        });

        ObsidianButton manageProfilesBtn = new ObsidianButton("Profiles", ObsidianButton.Variant.SECONDARY, ctx::theme);
        manageProfilesBtn.addActionListener(e -> navigateToVersions.run());
        ObsidianButton switchAccBtn = new ObsidianButton("Accounts", ObsidianButton.Variant.SECONDARY, ctx::theme);
        switchAccBtn.addActionListener(e -> navigateToAccounts.run());

        selectorRow.add(profileBox);
        selectorRow.add(versionBox);
        selectorRow.add(manageProfilesBtn);
        selectorRow.add(switchAccBtn);

        launchButton = new ObsidianButton("LAUNCH MINECRAFT", ObsidianButton.Variant.PRIMARY, ctx::theme);
        launchButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        launchButton.setPreferredSize(new Dimension(210, 52));
        launchButton.addActionListener(e -> ctx.launchGame());

        JPanel heroRight = new JPanel(new BorderLayout(0, 8));
        heroRight.setOpaque(false);
        heroRight.add(launchButton, BorderLayout.CENTER);

        hero.add(heroText, BorderLayout.CENTER);
        hero.add(heroRight, BorderLayout.EAST);
        hero.add(selectorRow, BorderLayout.SOUTH);

        // Progress strip
        JPanel statusStrip = new JPanel(new BorderLayout(12, 4));
        statusStrip.setOpaque(false);
        statusLabel = ObsidianComponents.muted(ctx.launchStatus(), ctx::theme);
        statusLabel.setFont(ObsidianComponents.FONT_SMALL);
        progressBar = new JProgressBar(0, 100);
        progressBar.setPreferredSize(new Dimension(0, 6));
        progressBar.setBorderPainted(false);
        progressBar.setBackground(ObsidianComponents.c(ctx.theme().surface()));
        progressBar.setForeground(ObsidianComponents.c(ctx.theme().accentHover()));
        statusStrip.add(statusLabel, BorderLayout.NORTH);
        statusStrip.add(progressBar, BorderLayout.CENTER);

        JPanel topStack = new JPanel(new BorderLayout(0, 10));
        topStack.setOpaque(false);
        topStack.add(hero, BorderLayout.CENTER);
        topStack.add(statusStrip, BorderLayout.SOUTH);

        // Stats grid
        JPanel statsGrid = new JPanel(new GridLayout(1, 4, 12, 0));
        statsGrid.setOpaque(false);
        statsGrid.add(ObsidianComponents.statCard("Memory", memValue, memSub, ctx::theme));
        statsGrid.add(ObsidianComponents.statCard("CPU", cpuValue, cpuSub, ctx::theme));
        statsGrid.add(ObsidianComponents.statCard("Mods", modsValue, modsSub, ctx::theme));
        statsGrid.add(ObsidianComponents.statCard("Performance", profileValue, profileSub, ctx::theme));

        // Bottom split: changelog summary + live console
        JPanel lowerSplit = new JPanel(new GridLayout(1, 2, 14, 0));
        lowerSplit.setOpaque(false);

        ObsidianCard changelogCard = new ObsidianCard(ctx::theme, 12, false);
        changelogCard.setLayout(new BorderLayout(0, 10));
        changelogCard.add(ObsidianComponents.sectionTitle("Latest Release Notes", ctx::theme), BorderLayout.NORTH);
        JPanel notesBody = new JPanel();
        notesBody.setOpaque(false);
        notesBody.setLayout(new BoxLayout(notesBody, BoxLayout.Y_AXIS));
        List<ChangelogEntry> entries = ChangelogData.entries();
        if (!entries.isEmpty()) {
            ChangelogEntry latest = entries.get(0);
            JLabel head = new JLabel("v" + latest.version() + "  —  " + latest.title());
            head.setFont(ObsidianComponents.FONT_MEDIUM);
            head.setForeground(ObsidianComponents.c(ctx.theme().accentHover()));
            notesBody.add(head);
            notesBody.add(Box.createVerticalStrut(6));
            for (int i = 0; i < Math.min(5, latest.highlights().size()); i++) {
                JLabel item = new JLabel("•  " + latest.highlights().get(i));
                item.setFont(ObsidianComponents.FONT_SMALL);
                item.setForeground(ObsidianComponents.c(ctx.theme().textMuted()));
                notesBody.add(item);
                notesBody.add(Box.createVerticalStrut(4));
            }
        }
        changelogCard.add(ObsidianComponents.scrollPane(notesBody, ctx::theme), BorderLayout.CENTER);

        ObsidianCard consoleCard = new ObsidianCard(ctx::theme, 12, false);
        consoleCard.setLayout(new BorderLayout(0, 8));
        JPanel consoleHeader = new JPanel(new BorderLayout());
        consoleHeader.setOpaque(false);
        consoleHeader.add(ObsidianComponents.sectionTitle("Live Console", ctx::theme), BorderLayout.WEST);
        ObsidianButton clearLogBtn = new ObsidianButton("Clear", ObsidianButton.Variant.GHOST, ctx::theme);
        clearLogBtn.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
        clearLogBtn.addActionListener(e -> consoleArea.setText(""));
        consoleHeader.add(clearLogBtn, BorderLayout.EAST);

        consoleArea.setEditable(false);
        consoleArea.setFont(ObsidianComponents.FONT_MONO);
        consoleArea.setBackground(ObsidianComponents.c(ctx.theme().background()));
        consoleArea.setForeground(ObsidianComponents.c(ctx.theme().textMuted()));
        consoleArea.setLineWrap(true);
        consoleArea.setWrapStyleWord(true);
        consoleArea.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        consoleArea.setText("[Black Client] Launcher initialized. Ready for Minecraft " + ctx.configManager.get().minecraftVersion + ".\n");
        JScrollPane consoleScroll = ObsidianComponents.scrollPane(consoleArea, ctx::theme);
        consoleCard.add(consoleHeader, BorderLayout.NORTH);
        consoleCard.add(consoleScroll, BorderLayout.CENTER);

        lowerSplit.add(changelogCard);
        lowerSplit.add(consoleCard);

        JPanel centerStack = new JPanel(new BorderLayout(0, 14));
        centerStack.setOpaque(false);
        centerStack.add(statsGrid, BorderLayout.NORTH);
        centerStack.add(lowerSplit, BorderLayout.CENTER);

        add(topStack, BorderLayout.NORTH);
        add(centerStack, BorderLayout.CENTER);

        ctx.addLogListener(line -> {
            consoleArea.append(line + "\n");
            consoleArea.setCaretPosition(consoleArea.getDocument().getLength());
        });
        ctx.addStateListener(this::syncLaunchState);

        refreshProfiles();
        refreshStats();
        syncLaunchState();

        // Lightweight 2-second hardware refresh
        Timer telemetryTimer = new Timer(2000, e -> {
            if (isShowing()) {
                refreshStats();
            }
        });
        telemetryTimer.start();
    }

    public void refreshProfiles() {
        profileBox.removeAllItems();
        String activeName = ctx.configManager.get().selectedProfileName;
        for (FabricProfileInfo p : ctx.profileStore.all()) {
            profileBox.addItem(p);
            if (p.name.equalsIgnoreCase(activeName)) {
                profileBox.setSelectedItem(p);
            }
        }
    }

    public void refreshStats() {
        var cfg = ctx.configManager.get();
        SystemMonitor.Snapshot snap = SystemMonitor.sample(Path.of(cfg.gameDirectory));
        memValue.setText(cfg.allocatedMemoryMb + " MB");
        memSub.setText(snap.totalPhysicalMb() > 0
                ? String.format("System: %.0f%% used of %d GB", snap.memoryUsedPercent(), snap.totalPhysicalMb() / 1024)
                : "JVM Heap: " + snap.jvmUsedMb() + "/" + snap.jvmMaxMb() + " MB");

        cpuValue.setText(snap.systemLoadPercent() >= 0
                ? String.format("%.0f%%", snap.systemLoadPercent())
                : snap.cpuCores() + " Cores");
        cpuSub.setText(snap.cpuCores() + " threads · Java " + snap.javaVersion());

        int modCount = ctx.modManager.scanMods(Path.of(cfg.gameDirectory)).size();
        modsValue.setText(String.valueOf(modCount));
        modsSub.setText(modCount == 1 ? "1 mod installed" : modCount + " mods installed");

        PerformanceProfile perf = PerformanceProfile.fromName(cfg.performanceProfile);
        profileValue.setText(perf.displayName);
        profileSub.setText("RD " + perf.recommendedRenderDistance + " · " + (int) (perf.particleScale * 100) + "% particles");

        Account acc = ctx.accountStore.activeAccount().orElse(null);
        accountLabel.setText(acc != null
                ? "Active Account: " + acc.username + " (" + acc.type.displayName + ")"
                : "No account selected — open Accounts to sign in");
    }

    private void syncLaunchState() {
        statusLabel.setText(ctx.launchStatus());
        progressBar.setValue((int) Math.round(ctx.launchProgress() * 100.0));
        if (ctx.isLaunching()) {
            launchButton.setEnabled(false);
            launchButton.setText("LAUNCHING...");
        } else if (ctx.isGameRunning()) {
            launchButton.setEnabled(false);
            launchButton.setText("MINECRAFT RUNNING");
        } else {
            launchButton.setEnabled(true);
            launchButton.setText("LAUNCH MINECRAFT");
        }
        refreshStats();
    }
}
