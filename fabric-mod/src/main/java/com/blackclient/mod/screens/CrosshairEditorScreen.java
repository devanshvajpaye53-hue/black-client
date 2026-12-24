package com.blackclient.mod.screens;

import com.blackclient.config.CrosshairConfig;
import com.blackclient.mod.config.ModConfigBridge;
import com.blackclient.mod.modules.ModuleManager;
import com.blackclient.mod.rendering.CrosshairRenderer;
import com.blackclient.mod.rendering.ObsidianRenderer;
import com.blackclient.theme.BlackTheme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/**
 * Interactive live preview Crosshair Editor synced directly with the shared {@link CrosshairConfig}.
 */
public class CrosshairEditorScreen extends Screen {
    private static final String[] COLORS = {"#ECEAE6", "#C76B4C", "#5FA36F", "#E6B85C", "#8ECAE6", "#E05A5A"};
    private final Screen parent;

    private int panelX, panelY;
    private static final int PW = 380;
    private static final int PH = 260;

    public CrosshairEditorScreen(Screen parent) {
        super(Component.literal("Crosshair Editor"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        panelX = (width - PW) / 2;
        panelY = (height - PH) / 2;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float delta) {
        g.fill(0, 0, width, height, 0x8808080A);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        BlackTheme theme = ModConfigBridge.theme();
        CrosshairConfig cfg = ModConfigBridge.config().crosshair;
        renderBackground(g, mx, my, delta);

        ObsidianRenderer.drawRoundedPanel(g, panelX, panelY, PW, PH, theme.background(), theme.border());
        ObsidianRenderer.drawRoundedPanel(g, panelX, panelY, PW, 30, theme.surface(), theme.border());
        g.drawString(font, "Custom Crosshair Editor", panelX + 12, panelY + 11, theme.textPrimary(), false);

        ObsidianRenderer.drawRoundedPanel(g, panelX + PW - 54, panelY + 6, 46, 18, theme.accent(), theme.accentHover());
        ObsidianRenderer.drawCentered(g, font, "Done", panelX + PW - 31, panelY + 11, 0xFFF6F0EB);

        // Live preview canvas
        int prevX = panelX + 14;
        int prevY = panelY + 42;
        int prevW = 140;
        int prevH = 140;
        ObsidianRenderer.drawRoundedPanel(g, prevX, prevY, prevW, prevH, 0xFF1F2421, theme.border());
        // Simulated crosshair horizon + entity box
        g.fill(prevX + 2, prevY + prevH / 2, prevX + prevW - 2, prevY + prevH - 2, 0xFF1A1E1B);
        CrosshairRenderer.render(g, prevX + prevW / 2, prevY + prevH / 2, cfg, false, 0f);
        ObsidianRenderer.drawCentered(g, font, "LIVE PREVIEW", prevX + prevW / 2, prevY + prevH - 14, theme.textMuted());

        // Right controls
        int cx = prevX + prevW + 16;
        int cw = PW - prevW - 44;
        int cy = prevY;

        drawActionRow(g, cx, cy, cw, "Style", cfg.style, theme);
        drawStepperRow(g, cx, cy + 28, cw, "Size", String.valueOf((int) cfg.size), theme);
        drawStepperRow(g, cx, cy + 56, cw, "Gap", String.valueOf((int) cfg.gap), theme);
        drawStepperRow(g, cx, cy + 84, cw, "Thickness", String.format("%.1f", cfg.thickness), theme);
        drawActionRow(g, cx, cy + 112, cw, "Outline", cfg.outline ? "ON" : "OFF", theme);
        drawActionRow(g, cx, cy + 140, cw, "Target Color", cfg.highlightTarget ? "ON" : "OFF", theme);

        // Color swatches
        g.drawString(font, "Color", prevX, prevY + prevH + 14, theme.textMuted(), false);
        for (int i = 0; i < COLORS.length; i++) {
            int sx = prevX + 46 + i * 28;
            int sy = prevY + prevH + 10;
            int col = BlackTheme.parseHexArgb(COLORS[i], 0xFFECEAE6);
            boolean active = COLORS[i].equalsIgnoreCase(cfg.colorHex);
            ObsidianRenderer.drawRoundedPanel(g, sx, sy, 22, 18, col, active ? theme.textPrimary() : theme.border());
        }

        // Dynamic gap toggle
        int dy = prevY + prevH + 38;
        ObsidianRenderer.drawRoundedPanel(g, prevX, dy, PW - 28, 22, theme.card(), theme.border());
        g.drawString(font, "Dynamic Attack Gap", prevX + 10, dy + 7, theme.textPrimary(), false);
        ObsidianRenderer.drawToggleSwitch(g, prevX + PW - 68, dy + 4, 30, 14, cfg.dynamicGap ? 1f : 0f, theme);
    }

    private void drawActionRow(GuiGraphics g, int x, int y, int w, String label, String value, BlackTheme theme) {
        g.drawString(font, label, x, y + 6, theme.textMuted(), false);
        ObsidianRenderer.drawRoundedPanel(g, x + w - 84, y, 84, 20, theme.card(), theme.accent());
        ObsidianRenderer.drawCentered(g, font, value, x + w - 42, y + 6, theme.textPrimary());
    }

    private void drawStepperRow(GuiGraphics g, int x, int y, int w, String label, String value, BlackTheme theme) {
        g.drawString(font, label, x, y + 6, theme.textMuted(), false);
        ObsidianRenderer.drawRoundedPanel(g, x + w - 84, y, 22, 20, theme.card(), theme.border());
        ObsidianRenderer.drawCentered(g, font, "-", x + w - 73, y + 6, theme.textPrimary());
        ObsidianRenderer.drawCentered(g, font, value, x + w - 42, y + 6, theme.accentHover());
        ObsidianRenderer.drawRoundedPanel(g, x + w - 22, y, 22, 20, theme.card(), theme.border());
        ObsidianRenderer.drawCentered(g, font, "+", x + w - 11, y + 6, theme.textPrimary());
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x();
        double my = event.y();
        CrosshairConfig cfg = ModConfigBridge.config().crosshair;

        if (ObsidianRenderer.hovered(mx, my, panelX + PW - 54, panelY + 6, 46, 18)) {
            onClose();
            return true;
        }

        int prevX = panelX + 14;
        int prevY = panelY + 42;
        int prevW = 140;
        int prevH = 140;
        int cx = prevX + prevW + 16;
        int cw = PW - prevW - 44;

        // Style cycle
        if (ObsidianRenderer.hovered(mx, my, cx + cw - 84, prevY, 84, 20)) {
            CrosshairConfig.Style[] all = CrosshairConfig.Style.values();
            cfg.style = all[(cfg.resolvedStyle().ordinal() + 1) % all.length].name();
            save();
            return true;
        }
        // Size -/+
        if (ObsidianRenderer.hovered(mx, my, cx + cw - 84, prevY + 28, 22, 20)) {
            cfg.size = Math.max(1, cfg.size - 1);
            save();
            return true;
        }
        if (ObsidianRenderer.hovered(mx, my, cx + cw - 22, prevY + 28, 22, 20)) {
            cfg.size = Math.min(14, cfg.size + 1);
            save();
            return true;
        }
        // Gap -/+
        if (ObsidianRenderer.hovered(mx, my, cx + cw - 84, prevY + 56, 22, 20)) {
            cfg.gap = Math.max(0, cfg.gap - 1);
            save();
            return true;
        }
        if (ObsidianRenderer.hovered(mx, my, cx + cw - 22, prevY + 56, 22, 20)) {
            cfg.gap = Math.min(10, cfg.gap + 1);
            save();
            return true;
        }
        // Thickness -/+
        if (ObsidianRenderer.hovered(mx, my, cx + cw - 84, prevY + 84, 22, 20)) {
            cfg.thickness = Math.max(1.0, cfg.thickness - 0.5);
            save();
            return true;
        }
        if (ObsidianRenderer.hovered(mx, my, cx + cw - 22, prevY + 84, 22, 20)) {
            cfg.thickness = Math.min(4.0, cfg.thickness + 0.5);
            save();
            return true;
        }
        // Outline toggle
        if (ObsidianRenderer.hovered(mx, my, cx + cw - 84, prevY + 112, 84, 20)) {
            cfg.outline = !cfg.outline;
            save();
            return true;
        }
        // Target color toggle
        if (ObsidianRenderer.hovered(mx, my, cx + cw - 84, prevY + 140, 84, 20)) {
            cfg.highlightTarget = !cfg.highlightTarget;
            save();
            return true;
        }
        // Swatches
        for (int i = 0; i < COLORS.length; i++) {
            int sx = prevX + 46 + i * 28;
            int sy = prevY + prevH + 10;
            if (ObsidianRenderer.hovered(mx, my, sx, sy, 22, 18)) {
                cfg.colorHex = COLORS[i];
                save();
                return true;
            }
        }
        // Dynamic gap
        if (ObsidianRenderer.hovered(mx, my, prevX, prevY + prevH + 38, PW - 28, 22)) {
            cfg.dynamicGap = !cfg.dynamicGap;
            save();
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    private void save() {
        ModuleManager.get().customCrosshair.syncFromConfig(ModConfigBridge.config().crosshair);
        ModConfigBridge.save();
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == GLFW.GLFW_KEY_ESCAPE) {
            onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void onClose() {
        save();
        Minecraft.getInstance().setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
