package com.blackclient.mod.hud;

import com.blackclient.mod.hud.widgets.HudWidgets;
import com.blackclient.mod.modules.ModuleManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Registers and renders all Black Client draggable HUD widgets.
 */
public final class HudManager {
    private static final HudManager INSTANCE = new HudManager();
    private final List<HudWidget> widgets = new ArrayList<>();

    private HudManager() {
        widgets.add(new HudWidgets.FpsWidget());
        widgets.add(new HudWidgets.CpsWidget());
        widgets.add(new HudWidgets.PingWidget());
        widgets.add(new HudWidgets.MemoryWidget());
        widgets.add(new HudWidgets.CoordinatesWidget());
        widgets.add(new HudWidgets.KeystrokesWidget());
        widgets.add(new HudWidgets.ArmorStatusWidget());
        widgets.add(new HudWidgets.PotionEffectsWidget());
        widgets.add(new HudWidgets.InventoryWidget());
    }

    public static HudManager get() {
        return INSTANCE;
    }

    public List<HudWidget> widgets() {
        return Collections.unmodifiableList(widgets);
    }

    public void renderAll(GuiGraphics g, Minecraft mc) {
        if (mc.options.hideGui) {
            return;
        }
        // Subtle [Sprint] pill when Toggle Sprint is active and moving
        if (ModuleManager.get().toggleSprint.isEnabled()
                && ModuleManager.get().toggleSprint.showStatus.get()
                && mc.player != null && mc.player.isSprinting()) {
            String sprint = "[Sprinting]";
            int sw = mc.getWindow().getGuiScaledWidth();
            int sh = mc.getWindow().getGuiScaledHeight();
            g.drawString(mc.font, sprint, sw - mc.font.width(sprint) - 8, sh - 16, 0xFFECEAE6, true);
        }

        for (HudWidget widget : widgets) {
            if (widget.isEnabled()) {
                widget.render(g, mc, false);
            }
        }
    }
}
