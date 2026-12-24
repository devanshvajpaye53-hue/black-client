package com.blackclient.mod.screens;

import com.blackclient.mod.config.ModConfigBridge;
import com.blackclient.mod.hud.HudManager;
import com.blackclient.mod.hud.HudWidget;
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
 * Interactive drag-and-drop HUD Editor with subtle alignment grid, live center guides,
 * scroll-wheel widget scaling, and reset layout control.
 */
public class HudEditorScreen extends Screen {
    private static final int SNAP_TOLERANCE = 6;
    private final Screen parent;
    private HudWidget dragging = null;
    private HudWidget selected = null;
    private int dragOffX = 0;
    private int dragOffY = 0;

    public HudEditorScreen(Screen parent) {
        super(Component.literal("Black Client HUD Editor"));
        this.parent = parent;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float delta) {
        g.fill(0, 0, width, height, 0x6609090B);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        BlackTheme theme = ModConfigBridge.theme();
        renderBackground(g, mx, my, delta);

        // Subtle alignment grid & center snap guides
        int grid = 32;
        int gridCol = BlackTheme.withAlpha(theme.border(), 48);
        for (int x = 0; x < width; x += grid) g.fill(x, 0, x + 1, height, gridCol);
        for (int y = 0; y < height; y += grid) g.fill(0, y, width, y + 1, gridCol);
        g.fill(width / 2, 0, width / 2 + 1, height, BlackTheme.withAlpha(theme.accentHover(), 85));
        g.fill(0, height / 2, width, height / 2 + 1, BlackTheme.withAlpha(theme.accentHover(), 85));

        Minecraft mc = Minecraft.getInstance();
        for (HudWidget widget : HudManager.get().widgets()) {
            if (!widget.isEnabled()) continue;
            widget.render(g, mc, true);

            int x = widget.screenX(width);
            int y = widget.screenY(height);
            int w = (int) Math.round(widget.width() * widget.config().scale);
            int h = (int) Math.round(widget.height() * widget.config().scale);
            boolean hov = widget.hitTest(mx, my, width, height);
            boolean active = (widget == dragging || widget == selected);

            int outline = active ? theme.accentHover() : (hov ? theme.textPrimary() : BlackTheme.withAlpha(theme.border(), 140));
            ObsidianRenderer.drawRoundedBorder(g, x - 1, y - 1, w + 2, h + 2, outline);
        }

        // Floating top toolbar
        int barW = 290;
        int barH = 30;
        int bx = (width - barW) / 2;
        int by = 10;
        ObsidianRenderer.drawRoundedPanel(g, bx, by, barW, barH, theme.surface(), theme.accent());
        g.drawString(font, "HUD Editor  ·  Drag · Scroll to scale", bx + 12, by + 11, theme.textPrimary(), false);

        int resetX = bx + barW - 96;
        ObsidianRenderer.drawRoundedPanel(g, resetX, by + 6, 44, 18,
                ObsidianRenderer.hovered(mx, my, resetX, by + 6, 44, 18) ? theme.secondary() : theme.card(),
                theme.border());
        ObsidianRenderer.drawCentered(g, font, "Reset", resetX + 22, by + 11, theme.textPrimary());

        int doneX = bx + barW - 48;
        ObsidianRenderer.drawRoundedPanel(g, doneX, by + 6, 40, 18,
                ObsidianRenderer.hovered(mx, my, doneX, by + 6, 40, 18) ? theme.accentHover() : theme.accent(),
                theme.accentHover());
        ObsidianRenderer.drawCentered(g, font, "Done", doneX + 20, by + 11, 0xFFF6F0EB);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x();
        double my = event.y();
        int barW = 290;
        int bx = (width - barW) / 2;
        int by = 10;

        if (ObsidianRenderer.hovered(mx, my, bx + barW - 96, by + 6, 44, 18)) {
            ModConfigBridge.config().hudWidgets.clear();
            ModConfigBridge.config().seedDefaultHudPositions();
            ModConfigBridge.save();
            return true;
        }
        if (ObsidianRenderer.hovered(mx, my, bx + barW - 48, by + 6, 40, 18)) {
            onClose();
            return true;
        }

        // Hit-test widgets top-down
        var list = HudManager.get().widgets();
        for (int i = list.size() - 1; i >= 0; i--) {
            HudWidget w = list.get(i);
            if (!w.isEnabled()) continue;
            if (w.hitTest(mx, my, width, height)) {
                dragging = w;
                selected = w;
                dragOffX = (int) mx - w.screenX(width);
                dragOffY = (int) my - w.screenY(height);
                return true;
            }
        }
        selected = null;
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (dragging != null) {
            int nx = (int) event.x() - dragOffX;
            int ny = (int) event.y() - dragOffY;
            int w = (int) Math.round(dragging.width() * dragging.config().scale);
            int h = (int) Math.round(dragging.height() * dragging.config().scale);

            // Snap to screen center lines
            if (Math.abs((nx + w / 2) - width / 2) <= SNAP_TOLERANCE) {
                nx = width / 2 - w / 2;
            }
            if (Math.abs((ny + h / 2) - height / 2) <= SNAP_TOLERANCE) {
                ny = height / 2 - h / 2;
            }
            dragging.setScreenPos(nx, ny, width, height);
            return true;
        }
        return super.mouseDragged(event, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (dragging != null) {
            dragging = null;
            ModConfigBridge.save();
            return true;
        }
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double scrollX, double scrollY) {
        if (selected != null) {
            double next = selected.config().scale + scrollY * 0.05;
            selected.config().scale = Math.max(0.5, Math.min(2.0, Math.round(next * 20.0) / 20.0));
            ModConfigBridge.save();
            return true;
        }
        return super.mouseScrolled(mx, my, scrollX, scrollY);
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
        ModConfigBridge.save();
        Minecraft.getInstance().setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
