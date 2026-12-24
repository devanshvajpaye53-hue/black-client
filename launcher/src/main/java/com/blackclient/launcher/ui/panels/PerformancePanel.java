package com.blackclient.launcher.ui.panels;

import com.blackclient.config.PerformanceProfile;
import com.blackclient.launcher.ui.LauncherContext;
import com.blackclient.launcher.ui.ObsidianComponents;
import com.blackclient.launcher.ui.ObsidianComponents.ObsidianButton;
import com.blackclient.launcher.ui.ObsidianComponents.ObsidianCard;
import com.blackclient.launcher.utilities.SystemMonitor;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.JTextArea;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.nio.file.Path;

/**
 * Performance tuning panel displaying live hardware telemetry, configurable
 * JVM/render performance profiles, RAM allocation slider, and exact GC flags.
 */
public class PerformancePanel extends JPanel {
    private final LauncherContext ctx;
    private final JLabel cpuVal = new JLabel("--");
    private final JLabel cpuSub = new JLabel("Cores");
    private final JLabel ramVal = new JLabel("--");
    private final JLabel ramSub = new JLabel("System RAM");
    private final JLabel diskVal = new JLabel("--");
    private final JLabel diskSub = new JLabel("Free space");
    private final JLabel jvmVal = new JLabel("--");
    private final JLabel jvmSub = new JLabel("Launcher heap");
    private final JLabel ramSliderLabel = new JLabel();
    private final JTextArea flagsArea = new JTextArea();

    public PerformancePanel(LauncherContext ctx) {
        this.ctx = ctx;
        setOpaque(false);
        setLayout(new BorderLayout(0, 14));
        setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.add(ObsidianComponents.heading("Performance & JVM Tuning", ctx::theme));
        header.add(Box.createVerticalStrut(4));
        header.add(ObsidianComponents.muted("Choose a hardware profile and allocate memory for optimal frame pacing on any laptop or desktop.", ctx::theme));

        JPanel metrics = new JPanel(new GridLayout(1, 4, 12, 0));
        metrics.setOpaque(false);
        metrics.add(ObsidianComponents.statCard("CPU Usage", cpuVal, cpuSub, ctx::theme));
        metrics.add(ObsidianComponents.statCard("System RAM", ramVal, ramSub, ctx::theme));
        metrics.add(ObsidianComponents.statCard("Disk Free", diskVal, diskSub, ctx::theme));
        metrics.add(ObsidianComponents.statCard("JVM Heap", jvmVal, jvmSub, ctx::theme));

        // Profile cards grid
        JPanel profileGrid = new JPanel(new GridLayout(2, 2, 12, 12));
        profileGrid.setOpaque(false);
        for (PerformanceProfile p : PerformanceProfile.values()) {
            ObsidianCard card = new ObsidianCard(ctx::theme, 12, true);
            card.setLayout(new BorderLayout(0, 8));
            JPanel head = new JPanel(new BorderLayout());
            head.setOpaque(false);
            JLabel title = ObsidianComponents.sectionTitle(p.displayName, ctx::theme);
            JLabel rec = ObsidianComponents.muted(p.recommendedMemoryMb + " MB · RD " + p.recommendedRenderDistance, ctx::theme);
            rec.setFont(ObsidianComponents.FONT_SMALL);
            head.add(title, BorderLayout.WEST);
            head.add(rec, BorderLayout.EAST);

            JLabel desc = ObsidianComponents.muted("<html>" + p.description + "</html>", ctx::theme);
            desc.setFont(ObsidianComponents.FONT_SMALL);

            ObsidianButton applyBtn = new ObsidianButton("Apply " + p.displayName, ObsidianButton.Variant.SECONDARY, ctx::theme);
            applyBtn.addActionListener(e -> {
                ctx.configManager.applyPerformanceProfile(p);
                updateFlags();
                ctx.notifyStateChanged();
            });

            card.add(head, BorderLayout.NORTH);
            card.add(desc, BorderLayout.CENTER);
            card.add(applyBtn, BorderLayout.SOUTH);
            profileGrid.add(card);
        }

        // Memory + Flags card
        ObsidianCard tuningCard = new ObsidianCard(ctx::theme, 12, false);
        tuningCard.setLayout(new BorderLayout(0, 10));
        JPanel memTop = new JPanel(new BorderLayout());
        memTop.setOpaque(false);
        memTop.add(ObsidianComponents.sectionTitle("Memory Allocation", ctx::theme), BorderLayout.WEST);
        ramSliderLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        ramSliderLabel.setForeground(ObsidianComponents.c(ctx.theme().accentHover()));
        memTop.add(ramSliderLabel, BorderLayout.EAST);

        int maxRec = Math.max(4096, Math.min(16384, SystemMonitor.recommendedMaxMemoryMb() * 2));
        JSlider slider = new JSlider(1024, maxRec, Math.min(maxRec, Math.max(1024, ctx.configManager.get().allocatedMemoryMb)));
        slider.setOpaque(false);
        slider.setMajorTickSpacing(1024);
        slider.setSnapToTicks(true);
        slider.addChangeListener(e -> {
            int mb = slider.getValue();
            ramSliderLabel.setText(mb + " MB (" + String.format("%.1f GB", mb / 1024.0) + ")");
            if (!slider.getValueIsAdjusting()) {
                ctx.configManager.get().allocatedMemoryMb = mb;
                ctx.configManager.save();
                ctx.notifyStateChanged();
            }
        });
        ramSliderLabel.setText(slider.getValue() + " MB (" + String.format("%.1f GB", slider.getValue() / 1024.0) + ")");

        flagsArea.setEditable(false);
        flagsArea.setFont(ObsidianComponents.FONT_MONO);
        flagsArea.setBackground(ObsidianComponents.c(ctx.theme().background()));
        flagsArea.setForeground(ObsidianComponents.c(ctx.theme().textMuted()));
        flagsArea.setLineWrap(true);
        flagsArea.setWrapStyleWord(true);
        flagsArea.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        flagsArea.setRows(3);

        tuningCard.add(memTop, BorderLayout.NORTH);
        tuningCard.add(slider, BorderLayout.CENTER);
        tuningCard.add(flagsArea, BorderLayout.SOUTH);

        JPanel center = new JPanel(new BorderLayout(0, 14));
        center.setOpaque(false);
        center.add(metrics, BorderLayout.NORTH);
        center.add(profileGrid, BorderLayout.CENTER);
        center.add(tuningCard, BorderLayout.SOUTH);

        add(header, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);

        updateFlags();
        sampleMetrics();
        new Timer(1500, e -> {
            if (isShowing()) sampleMetrics();
        }).start();
    }

    private void updateFlags() {
        PerformanceProfile p = PerformanceProfile.fromName(ctx.configManager.get().performanceProfile);
        flagsArea.setText("Active Profile: " + p.displayName + "\nJVM Flags: " + String.join(" ", p.jvmFlags));
    }

    private void sampleMetrics() {
        SystemMonitor.Snapshot s = SystemMonitor.sample(Path.of(ctx.configManager.get().gameDirectory));
        cpuVal.setText(s.systemLoadPercent() >= 0 ? String.format("%.1f%%", s.systemLoadPercent()) : s.cpuCores() + " Cores");
        cpuSub.setText(s.osName());
        if (s.totalPhysicalMb() > 0) {
            long used = s.totalPhysicalMb() - s.freePhysicalMb();
            ramVal.setText(String.format("%.1f / %.1f GB", used / 1024.0, s.totalPhysicalMb() / 1024.0));
            ramSub.setText(String.format("%.0f%% utilized", s.memoryUsedPercent()));
        } else {
            ramVal.setText("N/A");
        }
        diskVal.setText(s.freeDiskGb() + " GB");
        diskSub.setText("Available on game drive");
        jvmVal.setText(s.jvmUsedMb() + " MB");
        jvmSub.setText("Max launcher heap: " + s.jvmMaxMb() + " MB");
    }
}
