package com.blackclient.launcher.ui.panels;

import com.blackclient.launcher.ChangelogEntry;
import com.blackclient.launcher.runtime.ChangelogData;
import com.blackclient.launcher.ui.LauncherContext;
import com.blackclient.launcher.ui.ObsidianComponents;
import com.blackclient.launcher.ui.ObsidianComponents.ObsidianCard;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;

/**
 * Release notes and announcements panel for Black Client.
 */
public class ChangelogPanel extends JPanel {
    public ChangelogPanel(LauncherContext ctx) {
        setOpaque(false);
        setLayout(new BorderLayout(0, 14));
        setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.add(ObsidianComponents.heading("Changelog & Announcements", ctx::theme));
        header.add(Box.createVerticalStrut(4));
        header.add(ObsidianComponents.muted("Stay updated on Black Client releases, modules, and Fabric compatibility.", ctx::theme));

        JPanel feed = new JPanel();
        feed.setOpaque(false);
        feed.setLayout(new BoxLayout(feed, BoxLayout.Y_AXIS));

        for (ChangelogEntry entry : ChangelogData.entries()) {
            ObsidianCard card = new ObsidianCard(ctx::theme, 12, true);
            card.setLayout(new BorderLayout(0, 10));
            card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 320));

            JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
            top.setOpaque(false);
            top.add(ObsidianComponents.badge(entry.tag(), ObsidianComponents.c(ctx.theme().accent()), ObsidianComponents.c(0xFFF6F0EB)));
            JLabel ver = ObsidianComponents.sectionTitle("v" + entry.version() + "  —  " + entry.title(), ctx::theme);
            JLabel date = ObsidianComponents.muted(entry.date(), ctx::theme);
            date.setFont(ObsidianComponents.FONT_SMALL);
            top.add(ver);
            top.add(date);

            JPanel list = new JPanel();
            list.setOpaque(false);
            list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
            for (String item : entry.highlights()) {
                JLabel line = ObsidianComponents.muted("•   " + item, ctx::theme);
                line.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 0));
                list.add(line);
            }

            card.add(top, BorderLayout.NORTH);
            card.add(list, BorderLayout.CENTER);
            feed.add(card);
            feed.add(Box.createVerticalStrut(12));
        }

        add(header, BorderLayout.NORTH);
        add(ObsidianComponents.scrollPane(feed, ctx::theme), BorderLayout.CENTER);
    }
}
