package com.blackclient.mod.rendering;

import com.blackclient.config.CrosshairConfig;
import com.blackclient.mod.utilities.ColorUtil;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Renders Black Client's customizable vector crosshair (cross, dot, circle, T-shape, cross+dot)
 * with outline, dynamic gap, and target-highlight color support.
 */
public final class CrosshairRenderer {
    private CrosshairRenderer() {
    }

    public static void render(GuiGraphics g, int cx, int cy, CrosshairConfig cfg, boolean targetingEntity, float swingOffset) {
        int size = Math.max(1, (int) Math.round(cfg.size));
        int gap = Math.max(0, (int) Math.round(cfg.gap + (cfg.dynamicGap ? swingOffset * 4f : 0f)));
        int thickness = Math.max(1, (int) Math.round(cfg.thickness));
        int halfThick = thickness / 2;
        int outline = cfg.outline ? Math.max(1, (int) Math.round(cfg.outlineThickness)) : 0;

        int color = targetingEntity && cfg.highlightTarget
                ? ColorUtil.parseHex(cfg.targetColorHex, 0xFFC76B4C)
                : ColorUtil.parseHex(cfg.colorHex, 0xFFECEAE6);
        int outlineColor = 0xE009090B;

        CrosshairConfig.Style style = cfg.resolvedStyle();
        switch (style) {
            case DOT -> drawOutlinedRect(g, cx - halfThick, cy - halfThick, cx - halfThick + thickness, cy - halfThick + thickness, color, outlineColor, outline);
            case CIRCLE -> drawCircle(g, cx, cy, Math.max(2, gap + size / 2), color, outlineColor, outline);
            case T_SHAPE -> {
                drawArm(g, cx - gap - size, cy - halfThick, cx - gap, cy - halfThick + thickness, color, outlineColor, outline); // left
                drawArm(g, cx + gap, cy - halfThick, cx + gap + size, cy - halfThick + thickness, color, outlineColor, outline); // right
                drawArm(g, cx - halfThick, cy + gap, cx - halfThick + thickness, cy + gap + size, color, outlineColor, outline); // bottom
            }
            case CROSS_DOT -> {
                drawCrossArms(g, cx, cy, size, gap, thickness, halfThick, color, outlineColor, outline);
                drawOutlinedRect(g, cx - halfThick, cy - halfThick, cx - halfThick + thickness, cy - halfThick + thickness, color, outlineColor, outline);
            }
            default -> drawCrossArms(g, cx, cy, size, gap, thickness, halfThick, color, outlineColor, outline);
        }
    }

    private static void drawCrossArms(GuiGraphics g, int cx, int cy, int size, int gap, int thickness, int halfThick,
                                      int color, int outlineColor, int outline) {
        drawArm(g, cx - gap - size, cy - halfThick, cx - gap, cy - halfThick + thickness, color, outlineColor, outline); // left
        drawArm(g, cx + gap, cy - halfThick, cx + gap + size, cy - halfThick + thickness, color, outlineColor, outline); // right
        drawArm(g, cx - halfThick, cy - gap - size, cx - halfThick + thickness, cy - gap, color, outlineColor, outline); // top
        drawArm(g, cx - halfThick, cy + gap, cx - halfThick + thickness, cy + gap + size, color, outlineColor, outline); // bottom
    }

    private static void drawArm(GuiGraphics g, int x1, int y1, int x2, int y2, int color, int outlineColor, int outline) {
        drawOutlinedRect(g, x1, y1, x2, y2, color, outlineColor, outline);
    }

    private static void drawOutlinedRect(GuiGraphics g, int x1, int y1, int x2, int y2, int color, int outlineColor, int outline) {
        if (outline > 0) {
            g.fill(x1 - outline, y1 - outline, x2 + outline, y2 + outline, outlineColor);
        }
        g.fill(x1, y1, x2, y2, color);
    }

    private static void drawCircle(GuiGraphics g, int cx, int cy, int radius, int color, int outlineColor, int outline) {
        int steps = Math.max(16, radius * 6);
        for (int i = 0; i < steps; i++) {
            double angle = (Math.PI * 2.0 * i) / steps;
            int px = cx + (int) Math.round(Math.cos(angle) * radius);
            int py = cy + (int) Math.round(Math.sin(angle) * radius);
            if (outline > 0) {
                g.fill(px - outline, py - outline, px + 1 + outline, py + 1 + outline, outlineColor);
            }
            g.fill(px, py, px + 1, py + 1, color);
        }
    }
}
