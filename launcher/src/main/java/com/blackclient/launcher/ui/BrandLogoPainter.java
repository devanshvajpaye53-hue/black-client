package com.blackclient.launcher.ui;

import com.blackclient.theme.BlackTheme;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

/**
 * Vector-drawn original Black Client obsidian monolith emblem.
 * Scales crisply at any DPI without external asset blurring.
 */
public final class BrandLogoPainter {
    private BrandLogoPainter() {
    }

    public static void paint(Graphics2D g2, int x, int y, int size, BlackTheme theme) {
        Graphics2D g = (Graphics2D) g2.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.translate(x, y);
        double s = size / 256.0;
        g.scale(s, s);

        // Outer matte obsidian badge
        g.setPaint(new GradientPaint(0, 0, new Color(0x1B1B20), 256, 256, new Color(0x0B0B0D)));
        g.fill(new RoundRectangle2D.Double(12, 12, 232, 232, 56, 56));
        g.setColor(new Color(theme.border(), true));
        g.setStroke(new BasicStroke(6f));
        g.draw(new RoundRectangle2D.Double(12, 12, 232, 232, 56, 56));

        // Inner bronze hairline frame
        g.setColor(new Color(BlackTheme.withAlpha(theme.accent(), 105), true));
        g.setStroke(new BasicStroke(3f));
        g.draw(new RoundRectangle2D.Double(28, 28, 200, 200, 42, 42));

        // Left obsidian facet
        Polygon left = new Polygon(new int[]{128, 64, 64, 128}, new int[]{42, 88, 168, 214}, 4);
        g.setPaint(new GradientPaint(64, 42, new Color(0x322E2B), 128, 214, new Color(0x141211)));
        g.fill(left);

        // Right dark bronze facet
        Polygon right = new Polygon(new int[]{128, 192, 192, 128}, new int[]{42, 88, 168, 214}, 4);
        g.setPaint(new GradientPaint(
                128, 42, new Color(theme.accentHover(), true),
                192, 214, new Color(darken(theme.accent(), 0.35f), true)
        ));
        g.fill(right);

        // Cut diamond negative space
        Polygon cut = new Polygon(new int[]{128, 162, 128, 94}, new int[]{80, 128, 176, 128}, 4);
        g.setColor(new Color(theme.background(), true));
        g.fill(cut);
        g.setColor(new Color(BlackTheme.withAlpha(theme.accent(), 130), true));
        g.setStroke(new BasicStroke(2.5f));
        g.draw(cut);

        // Luminous ivory core shard
        Polygon core = new Polygon(new int[]{128, 144, 128, 112}, new int[]{96, 128, 160, 128}, 4);
        g.setPaint(new GradientPaint(128, 96, new Color(0xF0ECE6), 128, 160, new Color(0xB0A89E)));
        g.fill(core);

        g.dispose();
    }

    private static int darken(int argb, float amount) {
        int a = (argb >>> 24) & 0xFF;
        int r = Math.max(0, Math.round(((argb >>> 16) & 0xFF) * (1f - amount)));
        int g = Math.max(0, Math.round(((argb >>> 8) & 0xFF) * (1f - amount)));
        int b = Math.max(0, Math.round((argb & 0xFF) * (1f - amount)));
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
}
