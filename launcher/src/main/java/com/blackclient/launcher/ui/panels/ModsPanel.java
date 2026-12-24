package com.blackclient.launcher.ui.panels;

import com.blackclient.launcher.ModEntry;
import com.blackclient.launcher.ui.LauncherContext;
import com.blackclient.launcher.ui.ObsidianComponents;
import com.blackclient.launcher.ui.ObsidianComponents.ObsidianButton;
import com.blackclient.launcher.ui.ObsidianComponents.ObsidianCard;
import com.blackclient.launcher.ui.ObsidianComponents.ObsidianToggle;
import com.blackclient.utilities.FileUtil;
import com.blackclient.utilities.LoggerUtil;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

/**
 * Real local Fabric Mod Manager scanning {@code <gameDir>/mods} and reading {@code fabric.mod.json}.
 */
public class ModsPanel extends JPanel {
    private final LauncherContext ctx;
    private final JTextField searchField;
    private final JPanel listContainer;
    private final JLabel statusLabel;
    private List<ModEntry> cachedMods = List.of();

    public ModsPanel(LauncherContext ctx) {
        this.ctx = ctx;
        setOpaque(false);
        setLayout(new BorderLayout(0, 14));
        setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.add(ObsidianComponents.heading("Mod Manager", ctx::theme));
        titles.add(Box.createVerticalStrut(4));
        titles.add(ObsidianComponents.muted("Inspect, toggle, import, or remove Fabric mods directly inside your mods folder.", ctx::theme));
        header.add(titles, BorderLayout.WEST);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        toolbar.setOpaque(false);
        ObsidianButton addBtn = new ObsidianButton("+ Add Mod JAR", ObsidianButton.Variant.PRIMARY, ctx::theme);
        addBtn.addActionListener(e -> importModJar());
        ObsidianButton openBtn = new ObsidianButton("Open Folder", ObsidianButton.Variant.SECONDARY, ctx::theme);
        openBtn.addActionListener(e -> openModsFolder());
        ObsidianButton refreshBtn = new ObsidianButton("Rescan", ObsidianButton.Variant.SECONDARY, ctx::theme);
        refreshBtn.addActionListener(e -> refreshMods());
        toolbar.add(addBtn);
        toolbar.add(openBtn);
        toolbar.add(refreshBtn);
        header.add(toolbar, BorderLayout.EAST);

        JPanel searchRow = new JPanel(new BorderLayout(12, 0));
        searchRow.setOpaque(false);
        searchField = ObsidianComponents.textField("", ctx::theme);
        searchField.putClientProperty("JTextField.placeholderText", "Search mods...");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { renderList(); }
            public void removeUpdate(DocumentEvent e) { renderList(); }
            public void changedUpdate(DocumentEvent e) { renderList(); }
        });
        statusLabel = ObsidianComponents.muted("Scanning mods...", ctx::theme);
        statusLabel.setFont(ObsidianComponents.FONT_SMALL);
        searchRow.add(searchField, BorderLayout.CENTER);
        searchRow.add(statusLabel, BorderLayout.EAST);

        listContainer = new JPanel();
        listContainer.setOpaque(false);
        listContainer.setLayout(new BoxLayout(listContainer, BoxLayout.Y_AXIS));

        ObsidianCard listCard = new ObsidianCard(ctx::theme, 12, false);
        listCard.setLayout(new BorderLayout());
        listCard.add(ObsidianComponents.scrollPane(listContainer, ctx::theme), BorderLayout.CENTER);

        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setOpaque(false);
        top.add(header, BorderLayout.NORTH);
        top.add(searchRow, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);
        add(listCard, BorderLayout.CENTER);

        refreshMods();
    }

    public void refreshMods() {
        Path gameDir = Path.of(ctx.configManager.get().gameDirectory);
        cachedMods = ctx.modManager.scanMods(gameDir);
        renderList();
    }

    private void renderList() {
        listContainer.removeAll();
        String query = searchField.getText().trim().toLowerCase(Locale.ROOT);
        int shown = 0;
        for (ModEntry mod : cachedMods) {
            if (!query.isEmpty()
                    && !mod.name().toLowerCase(Locale.ROOT).contains(query)
                    && !mod.id().toLowerCase(Locale.ROOT).contains(query)
                    && !mod.description().toLowerCase(Locale.ROOT).contains(query)) {
                continue;
            }
            shown++;
            ObsidianCard card = new ObsidianCard(ctx::theme, 10, true);
            card.setLayout(new BorderLayout(12, 0));
            card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));
            card.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

            JPanel info = new JPanel();
            info.setOpaque(false);
            info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
            JLabel title = new JLabel(mod.name() + "  v" + mod.version() + "   [" + mod.id() + "]");
            title.setFont(ObsidianComponents.FONT_MEDIUM);
            title.setForeground(ObsidianComponents.c(mod.enabled() ? ctx.theme().textPrimary() : ctx.theme().textMuted()));
            String descText = mod.description();
            if (descText.length() > 110) descText = descText.substring(0, 107) + "...";
            JLabel desc = ObsidianComponents.muted(descText, ctx::theme);
            desc.setFont(ObsidianComponents.FONT_SMALL);
            info.add(title);
            info.add(Box.createVerticalStrut(4));
            info.add(desc);

            JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            actions.setOpaque(false);
            ObsidianToggle toggle = new ObsidianToggle(mod.enabled(), ctx::theme);
            toggle.setOnChange(enabled -> {
                try {
                    ctx.modManager.toggleMod(mod);
                    refreshMods();
                } catch (Exception ex) {
                    statusLabel.setText("Toggle failed: " + ex.getMessage());
                    LoggerUtil.error("Mods", "Toggle failed", ex);
                }
            });
            ObsidianButton deleteBtn = new ObsidianButton("Remove", ObsidianButton.Variant.DANGER, ctx::theme);
            deleteBtn.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
            deleteBtn.addActionListener(e -> {
                try {
                    ctx.modManager.deleteMod(mod);
                    refreshMods();
                } catch (Exception ex) {
                    statusLabel.setText("Remove failed: " + ex.getMessage());
                }
            });
            actions.add(toggle);
            actions.add(deleteBtn);

            card.add(info, BorderLayout.CENTER);
            card.add(actions, BorderLayout.EAST);
            listContainer.add(card);
            listContainer.add(Box.createVerticalStrut(8));
        }

        if (shown == 0) {
            JLabel empty = ObsidianComponents.muted(
                    cachedMods.isEmpty()
                            ? "No mods found in " + ctx.modManager.modsDir(Path.of(ctx.configManager.get().gameDirectory)) + ". Click '+ Add Mod JAR' to install one."
                            : "No mods match '" + searchField.getText() + "'.",
                    ctx::theme
            );
            empty.setBorder(BorderFactory.createEmptyBorder(24, 16, 24, 16));
            listContainer.add(empty);
        }
        statusLabel.setText(shown + " / " + cachedMods.size() + " mods shown");
        listContainer.revalidate();
        listContainer.repaint();
    }

    private void importModJar() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Select Fabric Mod JAR");
        chooser.setFileFilter(new FileNameExtensionFilter("JAR files (*.jar)", "jar"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                Path jar = chooser.getSelectedFile().toPath();
                ctx.modManager.installModJar(Path.of(ctx.configManager.get().gameDirectory), jar);
                statusLabel.setText("Installed " + jar.getFileName());
                refreshMods();
            } catch (Exception ex) {
                statusLabel.setText("Install failed: " + ex.getMessage());
            }
        }
    }

    private void openModsFolder() {
        try {
            Path dir = ctx.modManager.modsDir(Path.of(ctx.configManager.get().gameDirectory));
            FileUtil.ensureDir(dir);
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(dir.toFile());
            } else {
                statusLabel.setText(dir.toString());
            }
        } catch (Exception ex) {
            statusLabel.setText("Could not open folder: " + ex.getMessage());
        }
    }
}
