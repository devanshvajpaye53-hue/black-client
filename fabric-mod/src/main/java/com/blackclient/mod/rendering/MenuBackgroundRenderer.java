package com.blackclient.mod.rendering;

import com.blackclient.theme.BlackTheme;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Renders Black Client's subtle animated matte obsidian background for Title & Mod Menu screens.
 * Uses only lightweight filled rectangles so low-end laptops keep full frame rates.
 */
public final class MenuBackgroundRenderer {
    private MenuBackgroundRenderer() {
    }

    public static void render(GuiGraphics g, int width, int height, BlackTheme theme, boolean animate) {
        // Matte obsidian base gradient
        g.fillGradient(0, 0, width, height, theme.background(), BlackTheme.withAlpha(0xFF060608, 255));

        // Subtle geometric architectural grid
        int spacing = 48;
        int gridColor = BlackTheme.withAlpha(theme.border(), 32);
        double offset = animate ? ((System.currentTimeMillis() % 12000L) / 12000.0) * spacing : 0.0;
        for (int x = (int) offset - spacing; x < width + spacing; x += spacing) {
            g.fill(x, 0, x + 1, height, gridColor);
        }
        for (int y = 0; y < height; y += spacing) {
            g.fill(0, y, width, y + 1, gridColor);
        }

        // Warm dark brown atmospheric corner vignette band
        int glowColor = BlackTheme.withAlpha(theme.accent(), 26);
        int barH = Math.max(90, height / 4);
        g.fillGradient(0, 0, width, barH, glowColor, 0x00000000);
        g.fillGradient(0, height - barH, width, height, 0x00000000, BlackTheme.withAlpha(theme.secondary(), 45));
    }
}
