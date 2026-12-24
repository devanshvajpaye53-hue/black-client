package com.blackclient.launcher.ui;

import com.blackclient.launcher.ui.ObsidianComponents.NavButton;
import com.blackclient.launcher.ui.panels.AccountsPanel;
import com.blackclient.launcher.ui.panels.ChangelogPanel;
import com.blackclient.launcher.ui.panels.HomePanel;
import com.blackclient.launcher.ui.panels.ModsPanel;
import com.blackclient.launcher.ui.panels.PerformancePanel;
import com.blackclient.launcher.ui.panels.SettingsPanel;
import com.blackclient.launcher.ui.panels.VersionsPanel;
import com.blackclient.theme.BlackTheme;
import com.blackclient.utilities.BrandInfo;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Main obsidian-themed desktop window for the Black Client Launcher.
 */
public class LauncherFrame extends JFrame {
    private final LauncherContext ctx;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentArea = new JPanel(cardLayout);
    private final Map<String, NavButton> navButtons = new LinkedHashMap<>();

    public LauncherFrame(LauncherContext ctx) {
        this.ctx = ctx;
        setTitle(BrandInfo.DISPLAY_NAME + " — Launcher v" + BrandInfo.VERSION);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1060, 680));
        setSize(1160, 740);
        setLocationRelativeTo(null);
        loadWindowIcon();

        JPanel root = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(ObsidianComponents.c(ctx.theme().background()));
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };

        // Left sidebar
        JPanel sidebar = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                BlackTheme t = ctx.theme();
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(ObsidianComponents.c(t.surface()));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(ObsidianComponents.c(t.border()));
                g2.drawLine(getWidth() - 1, 0, getWidth() - 1, getHeight());
                g2.dispose();
            }
        };
        sidebar.setPreferredSize(new Dimension(224, 0));
        sidebar.setOpaque(false);

        // Brand header inside sidebar
        JPanel brandBox = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                BrandLogoPainter.paint(g2, 18, 18, 36, ctx.theme());
                g2.dispose();
            }
        };
        brandBox.setOpaque(false);
        brandBox.setPreferredSize(new Dimension(224, 76));
        brandBox.setLayout(new BoxLayout(brandBox, BoxLayout.Y_AXIS));
        brandBox.setBorder(BorderFactory.createEmptyBorder(20, 64, 14, 12));
        JLabel brandName = new JLabel(BrandInfo.NAME);
        brandName.setFont(new Font("SansSerif", Font.BOLD, 14));
        brandName.setForeground(ObsidianComponents.c(ctx.theme().textPrimary()));
        JLabel brandVer = ObsidianComponents.muted("v" + BrandInfo.VERSION + " · Fabric", ctx::theme);
        brandVer.setFont(ObsidianComponents.FONT_SMALL);
        brandBox.add(brandName);
        brandBox.add(brandVer);

        // Navigation buttons
        JPanel navList = new JPanel();
        navList.setOpaque(false);
        navList.setLayout(new BoxLayout(navList, BoxLayout.Y_AXIS));
        navList.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        addNav(navList, "home", "Home", "home");
        addNav(navList, "versions", "Versions", "versions");
        addNav(navList, "mods", "Mod Manager", "mods");
        addNav(navList, "accounts", "Accounts", "accounts");
        addNav(navList, "performance", "Performance", "perf");
        addNav(navList, "changelog", "Changelog", "changelog");
        navList.add(Box.createVerticalGlue());
        addNav(navList, "settings", "Settings", "settings");

        JPanel sidebarFooter = new JPanel();
        sidebarFooter.setOpaque(false);
        sidebarFooter.setBorder(BorderFactory.createEmptyBorder(10, 18, 16, 16));
        sidebarFooter.setLayout(new BoxLayout(sidebarFooter, BoxLayout.Y_AXIS));
        JLabel mcTarget = ObsidianComponents.muted("Target: MC " + BrandInfo.TARGET_MC_VERSION, ctx::theme);
        mcTarget.setFont(ObsidianComponents.FONT_SMALL);
        sidebarFooter.add(mcTarget);

        sidebar.add(brandBox, BorderLayout.NORTH);
        sidebar.add(navList, BorderLayout.CENTER);
        sidebar.add(sidebarFooter, BorderLayout.SOUTH);

        // Main panels
        contentArea.setOpaque(false);
        HomePanel homePanel = new HomePanel(ctx, () -> navigate("versions"), () -> navigate("accounts"));
        VersionsPanel versionsPanel = new VersionsPanel(ctx, homePanel::refreshProfiles);
        ModsPanel modsPanel = new ModsPanel(ctx);
        AccountsPanel accountsPanel = new AccountsPanel(ctx);
        PerformancePanel perfPanel = new PerformancePanel(ctx);
        ChangelogPanel changelogPanel = new ChangelogPanel(ctx);
        SettingsPanel settingsPanel = new SettingsPanel(ctx);

        contentArea.add(homePanel, "home");
        contentArea.add(versionsPanel, "versions");
        contentArea.add(modsPanel, "mods");
        contentArea.add(accountsPanel, "accounts");
        contentArea.add(perfPanel, "performance");
        contentArea.add(changelogPanel, "changelog");
        contentArea.add(settingsPanel, "settings");

        root.add(sidebar, BorderLayout.WEST);
        root.add(contentArea, BorderLayout.CENTER);
        setContentPane(root);

        ctx.addThemeListener(root::repaint);
        navigate("home");
    }

    private void addNav(JPanel container, String id, String title, String icon) {
        NavButton btn = new NavButton(title, icon, ctx::theme);
        btn.addActionListener(e -> navigate(id));
        navButtons.put(id, btn);
        container.add(btn);
        container.add(Box.createVerticalStrut(4));
    }

    public void navigate(String id) {
        cardLayout.show(contentArea, id);
        navButtons.forEach((k, b) -> b.setActive(k.equals(id)));
    }

    private void loadWindowIcon() {
        try (InputStream in = getClass().getResourceAsStream("/assets/blackclient/icons/icon_128.png")) {
            if (in != null) {
                BufferedImage img = ImageIO.read(in);
                setIconImage(img);
            }
        } catch (Exception ignored) {
        }
    }
}
