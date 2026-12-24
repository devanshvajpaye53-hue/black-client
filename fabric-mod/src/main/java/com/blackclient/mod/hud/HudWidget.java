package com.blackclient.mod.hud;

import com.blackclient.config.HudWidgetConfig;
import com.blackclient.mod.config.ModConfigBridge;
import com.blackclient.mod.modules.Module;
import com.blackclient.mod.modules.ModuleManager;
import com.blackclient.mod.modules.customization.CustomizationModules;
import com.blackclient.mod.rendering.ObsidianRenderer;
import com.blackclient.theme.BlackTheme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Base class for draggable, scalable obsidian HUD widgets synced with shared config.
 */
public abstract class HudWidget {
    public final String id;
    public final String label;
    protected int width;
    protected int height;

    protected HudWidget(String id, String label, int defaultWidth, int defaultHeight) {
        this.id = id;
        this.label = label;
        this.width = defaultWidth;
        this.height = defaultHeight;
    }

    public HudWidgetConfig config() {
        return ModConfigBridge.config().widget(id);
    }

    public boolean isEnabled() {
        Module m = ModuleManager.get().byId(id);
        return m != null && m.isEnabled();
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    public int screenX(int screenWidth) {
        int raw = (int) Math.round(config().xRatio * screenWidth);
        int scaledW = (int) Math.round(width * config().scale);
        return Math.max(2, Math.min(Math.max(2, screenWidth - scaledW - 2), raw));
    }

    public int screenY(int screenHeight) {
        int raw = (int) Math.round(config().yRatio * screenHeight);
        int scaledH = (int) Math.round(height * config().scale);
        return Math.max(2, Math.min(Math.max(2, screenHeight - scaledH - 2), raw));
    }

    public void setScreenPos(int x, int y, int screenWidth, int screenHeight) {
        HudWidgetConfig cfg = config();
        int scaledW = (int) Math.round(width * cfg.scale);
        int scaledH = (int) Math.round(height * cfg.scale);
        int clampedX = Math.max(2, Math.min(Math.max(2, screenWidth - scaledW - 2), x));
        int clampedY = Math.max(2, Math.min(Math.max(2, screenHeight - scaledH - 2), y));
        cfg.xRatio = screenWidth > 0 ? clampedX / (double) screenWidth : 0.02;
        cfg.yRatio = screenHeight > 0 ? clampedY / (double) screenHeight : 0.02;
    }

    public boolean hitTest(double mx, double my, int screenWidth, int screenHeight) {
        int x = screenX(screenWidth);
        int y = screenY(screenHeight);
        double scale = config().scale;
        return mx >= x && mx <= x + width * scale && my >= y && my <= y + height * scale;
    }

    public void render(GuiGraphics g, Minecraft mc, boolean editorPreview) {
        int screenW = mc.getWindow().getGuiScaledWidth();
        int screenH = mc.getWindow().getGuiScaledHeight();
        int x = screenX(screenW);
        int y = screenY(screenH);
        float scale = (float) Math.max(0.5, Math.min(2.0, config().scale));

        g.pose().pushMatrix();
        g.pose().translate((float) x, (float) y);
        g.pose().scale(scale, scale);
        renderContent(g, mc, ModConfigBridge.theme(), editorPreview);
        g.pose().popMatrix();
    }

    protected void drawWidgetBackdrop(GuiGraphics g, int w, int h, BlackTheme theme) {
        CustomizationModules.HudStyleModule style = ModuleManager.get().hudStyle;
        int alpha = style.isEnabled() ? (int) Math.round(style.bgAlpha.get() * 255.0) : 195;
        boolean border = !style.isEnabled() || style.showBorders.get();
        boolean accentBar = style.isEnabled() && style.accentBar.get();

        int bg = BlackTheme.withAlpha(theme.surface(), alpha);
        int bd = border ? BlackTheme.withAlpha(theme.border(), Math.min(255, alpha + 35)) : 0;
        ObsidianRenderer.drawRoundedPanel(g, 0, 0, w, h, bg, bd);
        if (accentBar) {
            g.fill(1, 3, 3, h - 3, theme.accentHover());
        }
    }

    protected abstract void renderContent(GuiGraphics g, Minecraft mc, BlackTheme theme, boolean editorPreview);
}
