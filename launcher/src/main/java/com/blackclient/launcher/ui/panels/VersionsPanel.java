package com.blackclient.launcher.ui.panels;

import com.blackclient.config.PerformanceProfile;
import com.blackclient.launcher.FabricProfileInfo;
import com.blackclient.launcher.GameVersionInfo;
import com.blackclient.launcher.ui.LauncherContext;
import com.blackclient.launcher.ui.ObsidianComponents;
import com.blackclient.launcher.ui.ObsidianComponents.ObsidianButton;
import com.blackclient.launcher.ui.ObsidianComponents.ObsidianCard;
import com.blackclient.launcher.ui.ObsidianComponents.ObsidianToggle;
import com.blackclient.utilities.BrandInfo;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;

/**
 * Minecraft version catalog and Fabric profile manager fetching live Mojang and Fabric meta feeds.
 */
public class VersionsPanel extends JPanel {
    private final LauncherContext ctx;
    private final Runnable onProfilesUpdated;
    private final JComboBox<GameVersionInfo> mcVersionBox;
    private final JComboBox<String> loaderBox;
    private final JComboBox<PerformanceProfile> perfBox;
    private final JTextField profileNameField;
    private final ObsidianToggle snapshotsToggle;
    private final JLabel statusLabel;
    private final JPanel profilesList;

    public VersionsPanel(LauncherContext ctx, Runnable onProfilesUpdated) {
        this.ctx = ctx;
        this.onProfilesUpdated = onProfilesUpdated;
        setOpaque(false);
        setLayout(new BorderLayout(0, 16));
        setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.add(ObsidianComponents.heading("Versions & Fabric Profiles", ctx::theme));
        titles.add(Box.createVerticalStrut(4));
        titles.add(ObsidianComponents.muted("Create modular Fabric profiles across Minecraft versions with live Mojang & Fabric metadata.", ctx::theme));
        header.add(titles, BorderLayout.WEST);

        ObsidianButton refreshBtn = new ObsidianButton("Refresh Catalog", ObsidianButton.Variant.SECONDARY, ctx::theme);
        refreshBtn.addActionListener(e -> loadCatalog());
        header.add(refreshBtn, BorderLayout.EAST);

        // Creator card
        ObsidianCard creator = new ObsidianCard(ctx::theme, 12, true);
        creator.setLayout(new BorderLayout(0, 12));
        creator.add(ObsidianComponents.sectionTitle("Create Fabric Profile", ctx::theme), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(2, 4, 10, 8));
        form.setOpaque(false);
        profileNameField = ObsidianComponents.textField("PvP 1.21.11", ctx::theme);
        mcVersionBox = ObsidianComponents.comboBox(ctx::theme);
        loaderBox = ObsidianComponents.comboBox(ctx::theme);
        perfBox = ObsidianComponents.comboBox(ctx::theme);
        for (PerformanceProfile p : PerformanceProfile.values()) {
            perfBox.addItem(p);
        }

        form.add(ObsidianComponents.muted("Profile Name", ctx::theme));
        form.add(ObsidianComponents.muted("Minecraft Version", ctx::theme));
        form.add(ObsidianComponents.muted("Fabric Loader", ctx::theme));
        form.add(ObsidianComponents.muted("Performance Preset", ctx::theme));
        form.add(profileNameField);
        form.add(mcVersionBox);
        form.add(loaderBox);
        form.add(perfBox);

        JPanel creatorFooter = new JPanel(new BorderLayout());
        creatorFooter.setOpaque(false);
        JPanel snapWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        snapWrap.setOpaque(false);
        snapshotsToggle = new ObsidianToggle(false, ctx::theme);
        snapshotsToggle.setOnChange(v -> loadCatalog());
        snapWrap.add(snapshotsToggle);
        snapWrap.add(ObsidianComponents.muted("Include snapshots", ctx::theme));

        statusLabel = ObsidianComponents.muted("Ready", ctx::theme);
        statusLabel.setFont(ObsidianComponents.FONT_SMALL);

        ObsidianButton createBtn = new ObsidianButton("Save Profile", ObsidianButton.Variant.PRIMARY, ctx::theme);
        createBtn.addActionListener(e -> createProfile());

        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        rightActions.setOpaque(false);
        rightActions.add(statusLabel);
        rightActions.add(createBtn);

        creatorFooter.add(snapWrap, BorderLayout.WEST);
        creatorFooter.add(rightActions, BorderLayout.EAST);

        creator.add(form, BorderLayout.CENTER);
        creator.add(creatorFooter, BorderLayout.SOUTH);

        // Saved profiles list
        profilesList = new JPanel();
        profilesList.setOpaque(false);
        profilesList.setLayout(new BoxLayout(profilesList, BoxLayout.Y_AXIS));
        ObsidianCard listCard = new ObsidianCard(ctx::theme, 12, false);
        listCard.setLayout(new BorderLayout(0, 10));
        listCard.add(ObsidianComponents.sectionTitle("Saved Profiles", ctx::theme), BorderLayout.NORTH);
        listCard.add(ObsidianComponents.scrollPane(profilesList, ctx::theme), BorderLayout.CENTER);

        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setOpaque(false);
        body.add(creator, BorderLayout.NORTH);
        body.add(listCard, BorderLayout.CENTER);

        add(header, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);

        renderProfiles();
        loadCatalog();
    }

    private void loadCatalog() {
        statusLabel.setText("Fetching Mojang & Fabric versions...");
        boolean snaps = snapshotsToggle.isSelected();
        ctx.executor.submit(() -> {
            List<GameVersionInfo> versions = ctx.versionCatalog.fetchMinecraftVersions(snaps);
            List<String> loaders = ctx.versionCatalog.fetchFabricLoaders();
            SwingUtilities.invokeLater(() -> {
                mcVersionBox.removeAllItems();
                for (GameVersionInfo v : versions) {
                    mcVersionBox.addItem(v);
                    if (BrandInfo.TARGET_MC_VERSION.equals(v.id())) {
                        mcVersionBox.setSelectedItem(v);
                    }
                }
                loaderBox.removeAllItems();
                for (String l : loaders) {
                    loaderBox.addItem(l);
                    if (BrandInfo.TARGET_LOADER_VERSION.equals(l)) {
                        loaderBox.setSelectedItem(l);
                    }
                }
                statusLabel.setText("Loaded " + versions.size() + " MC versions, " + loaders.size() + " Fabric builds");
            });
        });
    }

    private void createProfile() {
        String name = profileNameField.getText().trim();
        if (name.isEmpty()) {
            statusLabel.setText("Enter a profile name first.");
            return;
        }
        GameVersionInfo mc = (GameVersionInfo) mcVersionBox.getSelectedItem();
        String loader = (String) loaderBox.getSelectedItem();
        PerformanceProfile perf = (PerformanceProfile) perfBox.getSelectedItem();
        if (mc == null || loader == null || perf == null) {
            statusLabel.setText("Wait for version catalog to finish loading.");
            return;
        }
        FabricProfileInfo info = new FabricProfileInfo(name, mc.id(), loader, perf.name(), perf.recommendedMemoryMb);
        ctx.profileStore.addOrReplace(info);
        statusLabel.setText("Saved profile '" + name + "'");
        renderProfiles();
        onProfilesUpdated.run();
    }

    private void renderProfiles() {
        profilesList.removeAll();
        String active = ctx.configManager.get().selectedProfileName;
        for (FabricProfileInfo p : ctx.profileStore.all()) {
            ObsidianCard row = new ObsidianCard(ctx::theme, 10, true);
            row.setLayout(new BorderLayout(12, 0));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));
            row.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

            JPanel info = new JPanel();
            info.setOpaque(false);
            info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
            JLabel title = new JLabel(p.name + (p.name.equalsIgnoreCase(active) ? "   [ACTIVE]" : ""));
            title.setFont(ObsidianComponents.FONT_MEDIUM);
            title.setForeground(ObsidianComponents.c(p.name.equalsIgnoreCase(active)
                    ? ctx.theme().accentHover()
                    : ctx.theme().textPrimary()));
            JLabel meta = ObsidianComponents.muted("Minecraft " + p.minecraftVersion + "  ·  Fabric " + p.fabricLoaderVersion
                    + "  ·  " + PerformanceProfile.fromName(p.performanceProfile).displayName + "  ·  " + p.memoryMb + " MB", ctx::theme);
            meta.setFont(ObsidianComponents.FONT_SMALL);
            info.add(title);
            info.add(Box.createVerticalStrut(3));
            info.add(meta);

            JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            actions.setOpaque(false);
            ObsidianButton useBtn = new ObsidianButton("Select", ObsidianButton.Variant.PRIMARY, ctx::theme);
            useBtn.addActionListener(e -> {
                var cfg = ctx.configManager.get();
                cfg.selectedProfileName = p.name;
                cfg.minecraftVersion = p.minecraftVersion;
                cfg.fabricLoaderVersion = p.fabricLoaderVersion;
                cfg.performanceProfile = p.performanceProfile;
                cfg.allocatedMemoryMb = p.memoryMb;
                ctx.configManager.save();
                statusLabel.setText("Activated '" + p.name + "'");
                renderProfiles();
                onProfilesUpdated.run();
            });
            ObsidianButton delBtn = new ObsidianButton("Delete", ObsidianButton.Variant.DANGER, ctx::theme);
            delBtn.setEnabled(ctx.profileStore.all().size() > 1);
            delBtn.addActionListener(e -> {
                ctx.profileStore.remove(p.name);
                renderProfiles();
                onProfilesUpdated.run();
            });
            actions.add(useBtn);
            actions.add(delBtn);

            row.add(info, BorderLayout.CENTER);
            row.add(actions, BorderLayout.EAST);
            profilesList.add(row);
            profilesList.add(Box.createVerticalStrut(8));
        }
        profilesList.revalidate();
        profilesList.repaint();
    }
}
