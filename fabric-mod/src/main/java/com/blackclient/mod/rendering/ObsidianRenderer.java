package com.blackclient.mod.rendering;

import com.blackclient.theme.BlackTheme;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/**
 * High-performance obsidian UI drawing primitives built on Minecraft 1.21.11's {@link GuiGraphics}.
 * Uses crisp beveled pixel-aligned rectangles to avoid heavy shader overhead on low-end laptops.
 */
public final class ObsidianRenderer {
    private ObsidianRenderer() {
    }

    /**
     * Draws a matte filled card with subtle 1px bevelled corners (ultra-fast, crisp at all GUI scales).
     */
    public static void drawRoundedPanel(GuiGraphics g, int x, int y, int w, int h, int fillColor, int borderColor) {
        if (w <= 2 || h <= 2) {
            return;
        }
        // Main inner fill (clipped 1px at corners for sleek rounded silhouette)
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, fillColor);
        g.fill(x + 2, y, x + w - 2, y + 1, fillColor);
        g.fill(x + 2, y + h - 1, x + w - 2, y + h, fillColor);
        g.fill(x, y + 2, x + 1, y + h - 2, fillColor);
        g.fill(x + w - 1, y + 2, x + w, y + h - 2, fillColor);

        if ((borderColor >>> 24) > 0) {
            drawRoundedBorder(g, x, y, w, h, borderColor);
        }
    }

    public static void drawRoundedBorder(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.fill(x + 2, y, x + w - 2, y + 1, color);
        g.fill(x + 2, y + h - 1, x + w - 2, y + h, color);
        g.fill(x, y + 2, x + 1, y + h - 2, color);
        g.fill(x + w - 1, y + 2, x + w, y + h - 2, color);
        // Corner bevel pixels
        g.fill(x + 1, y + 1, x + 2, y + 2, color);
        g.fill(x + w - 2, y + 1, x + w - 1, y + 2, color);
        g.fill(x + 1, y + h - 2, x + 2, y + h - 1, color);
        g.fill(x + w - 2, y + h - 2, x + w - 1, y + h - 1, color);
    }

    public static void drawCard(GuiGraphics g, int x, int y, int w, int h, BlackTheme theme, boolean highlighted) {
        int bg = highlighted ? theme.secondary() : theme.card();
        int border = highlighted ? theme.accentHover() : theme.border();
        drawRoundedPanel(g, x, y, w, h, bg, border);
    }

    public static void drawToggleSwitch(GuiGraphics g, int x, int y, int w, int h, float animProgress, BlackTheme theme) {
        int track = AnimationUtil.lerpColor(theme.surface(), theme.accent(), animProgress);
        int border = AnimationUtil.lerpColor(theme.border(), theme.accentHover(), animProgress);
        drawRoundedPanel(g, x, y, w, h, track, border);

        int knobSize = h - 4;
        int knobX = Math.round(x + 2 + (w - knobSize - 4) * animProgress);
        drawRoundedPanel(g, knobX, y + 2, knobSize, knobSize, theme.textPrimary(), 0);
    }

    public static void drawSlider(GuiGraphics g, int x, int y, int w, int h, float ratio, BlackTheme theme) {
        float clamped = Math.max(0f, Math.min(1f, ratio));
        int trackY = y + (h - 4) / 2;
        drawRoundedPanel(g, x, trackY, w, 4, theme.surface(), theme.border());
        int fillW = Math.max(4, Math.round(w * clamped));
        g.fill(x + 1, trackY + 1, x + Math.min(w - 1, fillW), trackY + 3, theme.accentHover());
        int knobX = x + Math.round((w - 6) * clamped);
        drawRoundedPanel(g, knobX, y + (h - 10) / 2, 6, 10, theme.textPrimary(), theme.accent());
    }

    /**
     * Draws a crisp mini geometric Black Client monolith logo mark inside GuiGraphics.
     */
    public static void drawLogoMark(GuiGraphics g, int x, int y, int size, BlackTheme theme) {
        drawRoundedPanel(g, x, y, size, size, theme.background(), theme.accent());
        int cx = x + size / 2;
        int cy = y + size / 2;
        int pad = Math.max(2, size / 5);
        // Left obsidian half
        g.fill(x + pad, y + pad, cx, y + size - pad, 0xFF2B2724);
        // Right dark bronze half
        g.fill(cx, y + pad, x + size - pad, y + size - pad, theme.accentHover());
        // Center cut & ivory core
        int inner = Math.max(2, size / 6);
        g.fill(cx - inner, cy - inner, cx + inner, cy + inner, theme.background());
        int core = Math.max(1, size / 12);
        g.fill(cx - core, cy - inner + 1, cx + core, cy + inner - 1, theme.textPrimary());
    }

    public static void drawCentered(GuiGraphics g, Font font, String text, int cx, int y, int color) {
        g.drawString(font, text, cx - font.width(text) / 2, y, color, false);
    }

    public static void drawClippedText(GuiGraphics g, Font font, String text, int x, int y, int maxWidth, int color) {
        String display = text;
        if (font.width(display) > maxWidth) {
            while (display.length() > 3 && font.width(display + "...") > maxWidth) {
                display = display.substring(0, display.length() - 1);
            }
            display += "...";
        }
        g.drawString(font, display, x, y, color, false);
    }

    public static boolean hovered(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }
}
