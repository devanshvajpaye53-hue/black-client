package com.blackclient.mod.screens;

import com.blackclient.mod.config.ModConfigBridge;
import com.blackclient.mod.modules.Module;
import com.blackclient.mod.modules.ModuleCategory;
import com.blackclient.mod.modules.ModuleManager;
import com.blackclient.mod.modules.settings.BooleanSetting;
import com.blackclient.mod.modules.settings.ModeSetting;
import com.blackclient.mod.modules.settings.NumberSetting;
import com.blackclient.mod.modules.settings.Setting;
import com.blackclient.mod.rendering.AnimationUtil;
import com.blackclient.mod.rendering.ObsidianRenderer;
import com.blackclient.theme.BlackTheme;
import com.blackclient.utilities.BrandInfo;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Original Black Client in-game Mod Menu inspired by clean modern client interfaces.
 * Features: draggable floating window, search bar, 6 category tabs, animated toggle switches,
 * expandable module configuration drawer, quick buttons to HUD Editor & Crosshair Editor,
 * and shared config persistence.
 */
public class BlackModMenuScreen extends Screen {
    private static final int WINDOW_W = 540;
    private static final int WINDOW_H = 330;
    private static final int SIDEBAR_W = 118;
    private static final int HEADER_H = 34;

    private int winX = -1;
    private int winY = -1;
    private boolean draggingWindow = false;
    private int dragOffX = 0;
    private int dragOffY = 0;

    private ModuleCategory activeCategory = null; // null = All
    private Module selectedModule = null;
    private String searchQuery = "";
    private boolean searchFocused = false;
    private double scrollOffset = 0;
    private NumberSetting draggingSlider = null;
    private int sliderX = 0;
    private int sliderW = 1;

    private float openAnim = 0f;
    private final Map<String, Float> toggleAnims = new HashMap<>();

    public BlackModMenuScreen() {
        super(Component.literal(BrandInfo.NAME));
    }

    @Override
    protected void init() {
        if (winX < 0 || winY < 0) {
            winX = (width - WINDOW_W) / 2;
            winY = (height - WINDOW_H) / 2;
        }
        clampWindow();
        openAnim = ModuleManager.get().customAnimations.smoothMenus.get() ? 0.0f : 1.0f;
        for (Module m : ModuleManager.get().all()) {
            toggleAnims.put(m.id, m.isEnabled() ? 1f : 0f);
        }
    }

    private void clampWindow() {
        winX = Math.max(8, Math.min(Math.max(8, width - WINDOW_W - 8), winX));
        winY = Math.max(8, Math.min(Math.max(8, height - WINDOW_H - 8), winY));
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float delta) {
        g.fill(0, 0, width, height, 0x8808080A);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        BlackTheme theme = ModConfigBridge.theme();
        float speed = 0.22f * ModuleManager.get().customAnimations.speed.get().floatValue();
        openAnim = AnimationUtil.approach(openAnim, 1f, speed);

        renderBackground(g, mx, my, delta);

        // Soft drop frame + scale entrance
        float scale = 0.94f + 0.06f * AnimationUtil.easeOutCubic(openAnim);
        int cx = winX + WINDOW_W / 2;
        int cy = winY + WINDOW_H / 2;
        g.pose().pushMatrix();
        g.pose().translate((float) cx, (float) cy);
        g.pose().scale(scale, scale);
        g.pose().translate((float) -cx, (float) -cy);

        // Main window container
        ObsidianRenderer.drawRoundedPanel(g, winX, winY, WINDOW_W, WINDOW_H, theme.background(), theme.border());
        // Header bar (draggable)
        ObsidianRenderer.drawRoundedPanel(g, winX, winY, WINDOW_W, HEADER_H, theme.surface(), theme.border());
        ObsidianRenderer.drawLogoMark(g, winX + 10, winY + 8, 18, theme);
        g.drawString(font, BrandInfo.NAME, winX + 34, winY + 13, theme.textPrimary(), false);
        g.drawString(font, "v" + BrandInfo.VERSION, winX + 34 + font.width(BrandInfo.NAME) + 6, winY + 13, theme.textMuted(), false);

        // Search bar in header
        int searchX = winX + 150;
        int searchY = winY + 8;
        int searchW = 165;
        int searchH = 18;
        ObsidianRenderer.drawRoundedPanel(g, searchX, searchY, searchW, searchH, theme.background(),
                searchFocused ? theme.accentHover() : theme.border());
        String sDisplay = searchQuery.isEmpty() && !searchFocused ? "Search modules..." : searchQuery + (searchFocused && (System.currentTimeMillis() / 500) % 2 == 0 ? "_" : "");
        ObsidianRenderer.drawClippedText(g, font, sDisplay, searchX + 6, searchY + 5, searchW - 12,
                searchQuery.isEmpty() && !searchFocused ? theme.textMuted() : theme.textPrimary());

        // Header quick actions: HUD Editor + Crosshair + Close
        int hudBtnX = winX + WINDOW_W - 188;
        ObsidianRenderer.drawRoundedPanel(g, hudBtnX, winY + 8, 76, 18,
                ObsidianRenderer.hovered(mx, my, hudBtnX, winY + 8, 76, 18) ? theme.secondary() : theme.card(),
                theme.accent());
        ObsidianRenderer.drawCentered(g, font, "HUD Editor", hudBtnX + 38, winY + 13, theme.textPrimary());

        int xhairBtnX = winX + WINDOW_W - 106;
        ObsidianRenderer.drawRoundedPanel(g, xhairBtnX, winY + 8, 72, 18,
                ObsidianRenderer.hovered(mx, my, xhairBtnX, winY + 8, 72, 18) ? theme.secondary() : theme.card(),
                theme.border());
        ObsidianRenderer.drawCentered(g, font, "Crosshair", xhairBtnX + 36, winY + 13, theme.textPrimary());

        int closeBtnX = winX + WINDOW_W - 26;
        ObsidianRenderer.drawRoundedPanel(g, closeBtnX, winY + 8, 18, 18,
                ObsidianRenderer.hovered(mx, my, closeBtnX, winY + 8, 18, 18) ? 0xFF6B312F : theme.card(),
                theme.border());
        ObsidianRenderer.drawCentered(g, font, "×", closeBtnX + 9, winY + 13, theme.textPrimary());

        // Left category sidebar
        int bodyY = winY + HEADER_H;
        int bodyH = WINDOW_H - HEADER_H;
        g.fill(winX + 1, bodyY, winX + SIDEBAR_W, winY + WINDOW_H - 1, theme.surface());
        g.fill(winX + SIDEBAR_W, bodyY, winX + SIDEBAR_W + 1, winY + WINDOW_H - 1, theme.border());

        drawCategoryButton(g, mx, my, winX + 8, bodyY + 10, SIDEBAR_W - 16, 22, "All Modules", null, theme);
        ModuleCategory[] cats = ModuleCategory.values();
        for (int i = 0; i < cats.length; i++) {
            drawCategoryButton(g, mx, my, winX + 8, bodyY + 38 + i * 26, SIDEBAR_W - 16, 22, cats[i].displayName, cats[i], theme);
        }

        // Bottom hint inside sidebar
        g.drawString(font, "RSHIFT: Menu", winX + 12, winY + WINDOW_H - 26, theme.textMuted(), false);
        g.drawString(font, "H: HUD Editor", winX + 12, winY + WINDOW_H - 14, theme.textMuted(), false);

        // Main content area: either Module Grid or Module Settings Drawer
        int contentX = winX + SIDEBAR_W + 12;
        int contentW = WINDOW_W - SIDEBAR_W - 24;
        int contentY = bodyY + 10;
        int contentH = bodyH - 20;

        if (selectedModule != null) {
            renderModuleSettings(g, mx, my, contentX, contentY, contentW, contentH, selectedModule, theme);
        } else {
            renderModuleGrid(g, mx, my, contentX, contentY, contentW, contentH, theme, speed);
        }

        g.pose().popMatrix();
    }

    private void drawCategoryButton(GuiGraphics g, int mx, int my, int x, int y, int w, int h,
                                    String label, ModuleCategory cat, BlackTheme theme) {
        boolean active = (activeCategory == cat && selectedModule == null);
        boolean hov = ObsidianRenderer.hovered(mx, my, x, y, w, h);
        if (active) {
            ObsidianRenderer.drawRoundedPanel(g, x, y, w, h, theme.secondary(), theme.border());
            g.fill(x + 1, y + 4, x + 3, y + h - 4, theme.accentHover());
        } else if (hov) {
            ObsidianRenderer.drawRoundedPanel(g, x, y, w, h, theme.card(), 0);
        }
        g.drawString(font, label, x + 10, y + 7, active ? theme.textPrimary() : (hov ? theme.textPrimary() : theme.textMuted()), false);
    }

    private void renderModuleGrid(GuiGraphics g, int mx, int my, int x, int y, int w, int h, BlackTheme theme, float animSpeed) {
        List<Module> list = ModuleManager.get().filter(activeCategory, searchQuery);
        int cols = 2;
        int gap = 8;
        int cardW = (w - gap) / cols;
        int cardH = 48;

        int rows = (list.size() + cols - 1) / cols;
        int maxScroll = Math.max(0, rows * (cardH + gap) - h);
        scrollOffset = Math.max(0, Math.min(maxScroll, scrollOffset));

        g.enableScissor(x, y, x + w, y + h);
        for (int i = 0; i < list.size(); i++) {
            Module mod = list.get(i);
            int col = i % cols;
            int row = i / cols;
            int cx = x + col * (cardW + gap);
            int cy = y + row * (cardH + gap) - (int) scrollOffset;
            if (cy + cardH < y || cy > y + h) continue;

            boolean hov = ObsidianRenderer.hovered(mx, my, cx, cy, cardW, cardH);
            ObsidianRenderer.drawCard(g, cx, cy, cardW, cardH, theme, hov);
            if (mod.isEnabled()) {
                g.fill(cx + 1, cy + 5, cx + 3, cy + cardH - 5, theme.accentHover());
            }

            ObsidianRenderer.drawClippedText(g, font, mod.name, cx + 9, cy + 8, cardW - 48, theme.textPrimary());
            ObsidianRenderer.drawClippedText(g, font, mod.description, cx + 9, cy + 22, cardW - 18, theme.textMuted());

            float anim = toggleAnims.getOrDefault(mod.id, mod.isEnabled() ? 1f : 0f);
            anim = AnimationUtil.approach(anim, mod.isEnabled() ? 1f : 0f, animSpeed);
            toggleAnims.put(mod.id, anim);
            ObsidianRenderer.drawToggleSwitch(g, cx + cardW - 36, cy + 8, 28, 13, anim, theme);

            if (!mod.settings().isEmpty()) {
                g.drawString(font, "⚙ Options", cx + 9, cy + 35, theme.accentHover(), false);
            }
        }
        g.disableScissor();

        if (list.isEmpty()) {
            ObsidianRenderer.drawCentered(g, font, "No modules match your search.", x + w / 2, y + h / 2 - 4, theme.textMuted());
        }
    }

    private void renderModuleSettings(GuiGraphics g, int mx, int my, int x, int y, int w, int h, Module mod, BlackTheme theme) {
        // Back button + title
        ObsidianRenderer.drawRoundedPanel(g, x, y, 52, 18, theme.card(), theme.border());
        ObsidianRenderer.drawCentered(g, font, "< Back", x + 26, y + 5, theme.textPrimary());
        g.drawString(font, mod.name, x + 62, y + 5, theme.textPrimary(), false);

        float anim = toggleAnims.getOrDefault(mod.id, mod.isEnabled() ? 1f : 0f);
        anim = AnimationUtil.approach(anim, mod.isEnabled() ? 1f : 0f, 0.25f);
        toggleAnims.put(mod.id, anim);
        ObsidianRenderer.drawToggleSwitch(g, x + w - 34, y + 2, 32, 14, anim, theme);

        g.drawString(font, mod.description, x, y + 26, theme.textMuted(), false);
        g.fill(x, y + 40, x + w, y + 41, theme.border());

        int sy = y + 50;
        for (Setting<?> setting : mod.settings()) {
            ObsidianRenderer.drawRoundedPanel(g, x, sy, w, 30, theme.card(), theme.border());
            g.drawString(font, setting.name, x + 10, sy + 6, theme.textPrimary(), false);
            ObsidianRenderer.drawClippedText(g, font, setting.description, x + 10, sy + 17, w - 165, theme.textMuted());

            if (setting instanceof BooleanSetting bs) {
                ObsidianRenderer.drawToggleSwitch(g, x + w - 40, sy + 8, 30, 14, bs.get() ? 1f : 0f, theme);
            } else if (setting instanceof NumberSetting ns) {
                String valText = ns.step >= 1.0 ? String.valueOf(ns.intValue()) : String.format("%.2f", ns.get());
                g.drawString(font, valText, x + w - 146, sy + 10, theme.accentHover(), false);
                int sx = x + w - 112;
                int sw = 100;
                ObsidianRenderer.drawSlider(g, sx, sy + 9, sw, 12, ns.normalized(), theme);
            } else if (setting instanceof ModeSetting ms) {
                int bw = 112;
                int bx = x + w - bw - 10;
                ObsidianRenderer.drawRoundedPanel(g, bx, sy + 6, bw, 18, theme.secondary(), theme.accent());
                ObsidianRenderer.drawCentered(g, font, ms.get(), bx + bw / 2, sy + 11, theme.textPrimary());
            }
            sy += 36;
            if (sy + 30 > y + h) break;
        }

        if (mod.settings().isEmpty()) {
            g.drawString(font, "This module has no extra parameters. Toggle it above.", x + 4, sy + 8, theme.textMuted(), false);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x();
        double my = event.y();
        if (event.button() != 0) return super.mouseClicked(event, doubleClick);

        // Close button
        if (ObsidianRenderer.hovered(mx, my, winX + WINDOW_W - 26, winY + 8, 18, 18)) {
            onClose();
            return true;
        }
        // HUD Editor shortcut button
        if (ObsidianRenderer.hovered(mx, my, winX + WINDOW_W - 188, winY + 8, 76, 18)) {
            Minecraft.getInstance().setScreen(new HudEditorScreen(this));
            return true;
        }
        // Crosshair Editor shortcut button
        if (ObsidianRenderer.hovered(mx, my, winX + WINDOW_W - 106, winY + 8, 72, 18)) {
            Minecraft.getInstance().setScreen(new CrosshairEditorScreen(this));
            return true;
        }
        // Search box focus
        if (ObsidianRenderer.hovered(mx, my, winX + 150, winY + 8, 165, 18)) {
            searchFocused = true;
            selectedModule = null;
            return true;
        } else {
            searchFocused = false;
        }
        // Header dragging
        if (ObsidianRenderer.hovered(mx, my, winX, winY, WINDOW_W, HEADER_H)) {
            draggingWindow = true;
            dragOffX = (int) mx - winX;
            dragOffY = (int) my - winY;
            return true;
        }

        // Sidebar category clicks
        int bodyY = winY + HEADER_H;
        if (ObsidianRenderer.hovered(mx, my, winX + 8, bodyY + 10, SIDEBAR_W - 16, 22)) {
            activeCategory = null;
            selectedModule = null;
            scrollOffset = 0;
            return true;
        }
        ModuleCategory[] cats = ModuleCategory.values();
        for (int i = 0; i < cats.length; i++) {
            if (ObsidianRenderer.hovered(mx, my, winX + 8, bodyY + 38 + i * 26, SIDEBAR_W - 16, 22)) {
                activeCategory = cats[i];
                selectedModule = null;
                scrollOffset = 0;
                return true;
            }
        }

        int contentX = winX + SIDEBAR_W + 12;
        int contentW = WINDOW_W - SIDEBAR_W - 24;
        int contentY = bodyY + 10;

        if (selectedModule != null) {
            // Back button
            if (ObsidianRenderer.hovered(mx, my, contentX, contentY, 52, 18)) {
                selectedModule = null;
                return true;
            }
            // Top enable switch
            if (ObsidianRenderer.hovered(mx, my, contentX + contentW - 38, contentY, 38, 18)) {
                selectedModule.toggle();
                ModuleManager.get().saveAllToConfig();
                return true;
            }
            // Settings clicks
            int sy = contentY + 50;
            for (Setting<?> setting : selectedModule.settings()) {
                if (setting instanceof BooleanSetting bs && ObsidianRenderer.hovered(mx, my, contentX + contentW - 44, sy + 4, 38, 22)) {
                    bs.toggle();
                    ModuleManager.get().saveAllToConfig();
                    return true;
                }
                if (setting instanceof NumberSetting ns) {
                    int sx = contentX + contentW - 112;
                    int sw = 100;
                    if (ObsidianRenderer.hovered(mx, my, sx - 4, sy + 4, sw + 8, 22)) {
                        draggingSlider = ns;
                        sliderX = sx;
                        sliderW = sw;
                        ns.setNormalized((float) ((mx - sx) / sw));
                        ModuleManager.get().saveAllToConfig();
                        return true;
                    }
                }
                if (setting instanceof ModeSetting ms) {
                    int bw = 112;
                    int bx = contentX + contentW - bw - 10;
                    if (ObsidianRenderer.hovered(mx, my, bx, sy + 6, bw, 18)) {
                        ms.cycle();
                        ModuleManager.get().saveAllToConfig();
                        return true;
                    }
                }
                sy += 36;
            }
            return true;
        }

        // Module grid clicks
        List<Module> list = ModuleManager.get().filter(activeCategory, searchQuery);
        int cols = 2;
        int gap = 8;
        int cardW = (contentW - gap) / cols;
        int cardH = 48;
        int contentH = WINDOW_H - HEADER_H - 20;

        for (int i = 0; i < list.size(); i++) {
            Module mod = list.get(i);
            int cx = contentX + (i % cols) * (cardW + gap);
            int cy = contentY + (i / cols) * (cardH + gap) - (int) scrollOffset;
            if (cy + cardH < contentY || cy > contentY + contentH) continue;
            if (ObsidianRenderer.hovered(mx, my, cx, cy, cardW, cardH)) {
                // Click on toggle switch area -> toggle, otherwise open settings if any
                if (ObsidianRenderer.hovered(mx, my, cx + cardW - 40, cy + 4, 36, 22) || mod.settings().isEmpty()) {
                    mod.toggle();
                    ModuleManager.get().saveAllToConfig();
                } else {
                    selectedModule = mod;
                }
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (draggingWindow) {
            winX = (int) event.x() - dragOffX;
            winY = (int) event.y() - dragOffY;
            clampWindow();
            return true;
        }
        if (draggingSlider != null) {
            draggingSlider.setNormalized((float) ((event.x() - sliderX) / sliderW));
            return true;
        }
        return super.mouseDragged(event, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (draggingSlider != null) {
            draggingSlider = null;
            ModuleManager.get().saveAllToConfig();
            return true;
        }
        draggingWindow = false;
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double scrollX, double scrollY) {
        if (selectedModule == null) {
            scrollOffset -= scrollY * 18.0;
            return true;
        }
        return super.mouseScrolled(mx, my, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int key = event.key();
        if (key == GLFW.GLFW_KEY_ESCAPE) {
            if (selectedModule != null) {
                selectedModule = null;
                return true;
            }
            onClose();
            return true;
        }
        if (searchFocused) {
            if (key == GLFW.GLFW_KEY_BACKSPACE && !searchQuery.isEmpty()) {
                searchQuery = searchQuery.substring(0, searchQuery.length() - 1);
                scrollOffset = 0;
                return true;
            }
            return true;
        }
        if (key == GLFW.GLFW_KEY_H) {
            Minecraft.getInstance().setScreen(new HudEditorScreen(this));
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (searchFocused && event.isAllowedChatCharacter()) {
            searchQuery += event.codepointAsString();
            scrollOffset = 0;
            return true;
        }
        return super.charTyped(event);
    }

    @Override
    public void onClose() {
        ModuleManager.get().saveAllToConfig();
        super.onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
