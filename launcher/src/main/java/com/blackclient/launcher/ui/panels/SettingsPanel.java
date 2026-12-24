package com.blackclient.launcher.ui.panels;

import com.blackclient.launcher.ui.LauncherContext;
import com.blackclient.launcher.ui.ObsidianComponents;
import com.blackclient.launcher.ui.ObsidianComponents.ObsidianButton;
import com.blackclient.launcher.ui.ObsidianComponents.ObsidianCard;
import com.blackclient.launcher.ui.ObsidianComponents.ObsidianToggle;
import com.blackclient.theme.BlackTheme;
import com.blackclient.theme.ThemePreset;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Shared settings panel controlling launcher behavior, Java runtime, theme presets,
 * accent colors, and named configuration save/load synced with the Fabric mod.
 */
public class SettingsPanel extends JPanel {
    private static final String[] ACCENT_SWATCHES = {
            "#6B4C35", // Obsidian Brown (Default)
            "#9B6B43", // Smoked Bronze
            "#7D6B5D", // Warm Ash
            "#5C3D2E", // Espresso
            "#8A5244", // Rust Clay
            "#64726A"  // Slate Moss
    };

    private final LauncherContext ctx;
    private final JLabel statusLabel;

    public SettingsPanel(LauncherContext ctx) {
        this.ctx = ctx;
        setOpaque(false);
        setLayout(new BorderLayout(0, 14));
        setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));

        var cfg = ctx.configManager.get();

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.add(ObsidianComponents.heading("Settings & Customization", ctx::theme));
        header.add(Box.createVerticalStrut(4));
        header.add(ObsidianComponents.muted("Shared configuration saved to " + ctx.configManager.activeConfigFile(), ctx::theme));

        JPanel stack = new JPanel();
        stack.setOpaque(false);
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));

        // Theme & Accent card
        ObsidianCard themeCard = new ObsidianCard(ctx::theme, 12, true);
        themeCard.setLayout(new BorderLayout(0, 12));
        themeCard.add(ObsidianComponents.sectionTitle("Theme & Accent", ctx::theme), BorderLayout.NORTH);

        JPanel themeRow = new JPanel(new GridLayout(1, 2, 16, 0));
        themeRow.setOpaque(false);
        JComboBox<ThemePreset> presetBox = ObsidianComponents.comboBox(ctx::theme);
        for (ThemePreset preset : ThemePreset.values()) {
            presetBox.addItem(preset);
        }
        presetBox.setSelectedItem(ThemePreset.fromName(cfg.themePreset));
        presetBox.addActionListener(e -> {
            ThemePreset selected = (ThemePreset) presetBox.getSelectedItem();
            if (selected != null) {
                cfg.themePreset = selected.name();
                cfg.accentColorHex = selected.accentHex;
                ctx.configManager.save();
                ctx.notifyThemeChanged();
            }
        });

        JPanel swatchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        swatchPanel.setOpaque(false);
        for (String hex : ACCENT_SWATCHES) {
            JPanel swatch = new JPanel();
            swatch.setPreferredSize(new Dimension(28, 28));
            swatch.setBackground(new Color(BlackTheme.parseHexArgb(hex, 0xFF6B4C35), true));
            swatch.setBorder(BorderFactory.createLineBorder(ObsidianComponents.c(ctx.theme().border()), 2));
            swatch.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            swatch.setToolTipText("Accent " + hex);
            swatch.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    cfg.accentColorHex = hex;
                    ctx.configManager.save();
                    ctx.notifyThemeChanged();
                }
            });
            swatchPanel.add(swatch);
        }

        JPanel leftTheme = new JPanel(new BorderLayout(0, 6));
        leftTheme.setOpaque(false);
        leftTheme.add(ObsidianComponents.muted("Obsidian Theme Preset", ctx::theme), BorderLayout.NORTH);
        leftTheme.add(presetBox, BorderLayout.CENTER);

        JPanel rightTheme = new JPanel(new BorderLayout(0, 6));
        rightTheme.setOpaque(false);
        rightTheme.add(ObsidianComponents.muted("Accent Color", ctx::theme), BorderLayout.NORTH);
        rightTheme.add(swatchPanel, BorderLayout.CENTER);

        themeRow.add(leftTheme);
        themeRow.add(rightTheme);
        themeCard.add(themeRow, BorderLayout.CENTER);

        // Runtime card
        ObsidianCard runtimeCard = new ObsidianCard(ctx::theme, 12, true);
        runtimeCard.setLayout(new GridLayout(4, 2, 12, 10));
        JTextField gameDirField = ObsidianComponents.textField(cfg.gameDirectory, ctx::theme);
        JTextField javaField = ObsidianComponents.textField(cfg.javaExecutable, ctx::theme);
        JTextField resWField = ObsidianComponents.textField(String.valueOf(cfg.windowWidth), ctx::theme);
        JTextField resHField = ObsidianComponents.textField(String.valueOf(cfg.windowHeight), ctx::theme);
        JTextField jvmArgsField = ObsidianComponents.textField(cfg.customJvmArgs, ctx::theme);

        runtimeCard.add(ObsidianComponents.muted("Game Directory", ctx::theme));
        runtimeCard.add(gameDirField);
        runtimeCard.add(ObsidianComponents.muted("Java Executable", ctx::theme));
        runtimeCard.add(javaField);
        JPanel resRow = new JPanel(new GridLayout(1, 2, 8, 0));
        resRow.setOpaque(false);
        resRow.add(resWField);
        resRow.add(resHField);
        runtimeCard.add(ObsidianComponents.muted("Window Width × Height", ctx::theme));
        runtimeCard.add(resRow);
        runtimeCard.add(ObsidianComponents.muted("Extra JVM Arguments", ctx::theme));
        runtimeCard.add(jvmArgsField);

        // Toggles card
        ObsidianCard togglesCard = new ObsidianCard(ctx::theme, 12, false);
        togglesCard.setLayout(new GridLayout(1, 3, 12, 0));
        ObsidianToggle animToggle = new ObsidianToggle(cfg.animationsEnabled, ctx::theme);
        animToggle.setOnChange(v -> { cfg.animationsEnabled = v; ctx.configManager.save(); });
        ObsidianToggle fullToggle = new ObsidianToggle(cfg.fullscreen, ctx::theme);
        fullToggle.setOnChange(v -> { cfg.fullscreen = v; ctx.configManager.save(); });
        ObsidianToggle closeToggle = new ObsidianToggle(cfg.closeLauncherOnLaunch, ctx::theme);
        closeToggle.setOnChange(v -> { cfg.closeLauncherOnLaunch = v; ctx.configManager.save(); });
        togglesCard.add(toggleRow("Smooth Animations", animToggle));
        togglesCard.add(toggleRow("Launch Fullscreen", fullToggle));
        togglesCard.add(toggleRow("Close on Launch", closeToggle));

        // Named Config save/load card
        ObsidianCard configCard = new ObsidianCard(ctx::theme, 12, true);
        configCard.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 4));
        JTextField cfgNameField = ObsidianComponents.textField("tournament", ctx::theme);
        cfgNameField.setPreferredSize(new Dimension(160, 34));
        JComboBox<String> savedBox = ObsidianComponents.comboBox(ctx::theme);
        savedBox.setPreferredSize(new Dimension(170, 34));
        Runnable reloadNames = () -> {
            savedBox.removeAllItems();
            for (String n : ctx.configManager.listNamedConfigs()) {
                savedBox.addItem(n);
            }
        };
        reloadNames.run();

        statusLabel = ObsidianComponents.muted("All changes sync automatically with the Fabric mod.", ctx::theme);
        statusLabel.setFont(ObsidianComponents.FONT_SMALL);

        ObsidianButton saveCfgBtn = new ObsidianButton("Save Preset", ObsidianButton.Variant.PRIMARY, ctx::theme);
        saveCfgBtn.addActionListener(e -> {
            try {
                ctx.configManager.saveNamedConfig(cfgNameField.getText());
                reloadNames.run();
                statusLabel.setText("Saved config preset '" + cfgNameField.getText().trim() + "'");
            } catch (Exception ex) {
                statusLabel.setText("Save failed: " + ex.getMessage());
            }
        });
        ObsidianButton loadCfgBtn = new ObsidianButton("Load Preset", ObsidianButton.Variant.SECONDARY, ctx::theme);
        loadCfgBtn.addActionListener(e -> {
            String sel = (String) savedBox.getSelectedItem();
            if (sel == null) return;
            try {
                ctx.configManager.loadNamedConfig(sel);
                ctx.notifyThemeChanged();
                statusLabel.setText("Loaded config preset '" + sel + "'");
            } catch (Exception ex) {
                statusLabel.setText("Load failed: " + ex.getMessage());
            }
        });

        configCard.add(ObsidianComponents.muted("Config Name:", ctx::theme));
        configCard.add(cfgNameField);
        configCard.add(saveCfgBtn);
        configCard.add(savedBox);
        configCard.add(loadCfgBtn);

        ObsidianButton saveRuntimeBtn = new ObsidianButton("Save Runtime Settings", ObsidianButton.Variant.PRIMARY, ctx::theme);
        saveRuntimeBtn.addActionListener(e -> {
            cfg.gameDirectory = gameDirField.getText().trim();
            cfg.javaExecutable = javaField.getText().trim();
            cfg.customJvmArgs = jvmArgsField.getText().trim();
            try { cfg.windowWidth = Math.max(640, Integer.parseInt(resWField.getText().trim())); } catch (NumberFormatException ignored) {}
            try { cfg.windowHeight = Math.max(480, Integer.parseInt(resHField.getText().trim())); } catch (NumberFormatException ignored) {}
            ctx.configManager.save();
            statusLabel.setText("Runtime settings saved to shared config.");
        });

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.add(statusLabel, BorderLayout.WEST);
        footer.add(saveRuntimeBtn, BorderLayout.EAST);

        stack.add(themeCard);
        stack.add(Box.createVerticalStrut(12));
        stack.add(runtimeCard);
        stack.add(Box.createVerticalStrut(12));
        stack.add(togglesCard);
        stack.add(Box.createVerticalStrut(12));
        stack.add(configCard);
        stack.add(Box.createVerticalStrut(12));
        stack.add(footer);

        add(header, BorderLayout.NORTH);
        add(ObsidianComponents.scrollPane(stack, ctx::theme), BorderLayout.CENTER);
    }

    private JPanel toggleRow(String label, ObsidianToggle toggle) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        p.setOpaque(false);
        p.add(toggle);
        p.add(ObsidianComponents.muted(label, ctx::theme));
        return p;
    }
}
