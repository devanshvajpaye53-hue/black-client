package com.blackclient.mod.hud.widgets;

import com.blackclient.mod.events.CpsTracker;
import com.blackclient.mod.hud.HudWidget;
import com.blackclient.mod.modules.ModuleManager;
import com.blackclient.mod.rendering.ObsidianRenderer;
import com.blackclient.theme.BlackTheme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Real implementations for all 9 Black Client draggable HUD widgets.
 */
public final class HudWidgets {
    private HudWidgets() {
    }

    public static class FpsWidget extends HudWidget {
        public FpsWidget() {
            super("fps_hud", "FPS Counter", 74, 18);
        }

        @Override
        protected void renderContent(GuiGraphics g, Minecraft mc, BlackTheme theme, boolean preview) {
            String value = mc.getFps() + " FPS";
            this.width = Math.max(66, mc.font.width(value) + 18);
            this.height = 18;
            drawWidgetBackdrop(g, width, height, theme);
            g.drawString(mc.font, String.valueOf(mc.getFps()), 8, 5, theme.textPrimary(), false);
            g.drawString(mc.font, "FPS", 8 + mc.font.width(String.valueOf(mc.getFps())) + 3, 5, theme.accentHover(), false);
        }
    }

    public static class CpsWidget extends HudWidget {
        public CpsWidget() {
            super("cps_hud", "CPS Counter", 78, 18);
        }

        @Override
        protected void renderContent(GuiGraphics g, Minecraft mc, BlackTheme theme, boolean preview) {
            boolean showRmb = ModuleManager.get().cpsHud.showRightClick.get();
            String text = showRmb
                    ? CpsTracker.getLeftCps() + " | " + CpsTracker.getRightCps() + " CPS"
                    : CpsTracker.getLeftCps() + " CPS";
            this.width = Math.max(70, mc.font.width(text) + 16);
            this.height = 18;
            drawWidgetBackdrop(g, width, height, theme);
            g.drawString(mc.font, text, 8, 5, theme.textPrimary(), false);
        }
    }

    public static class PingWidget extends HudWidget {
        public PingWidget() {
            super("ping_hud", "Ping Display", 74, 18);
        }

        @Override
        protected void renderContent(GuiGraphics g, Minecraft mc, BlackTheme theme, boolean preview) {
            int ping = 0;
            if (mc.getConnection() != null && mc.player != null) {
                PlayerInfo info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
                if (info != null) {
                    ping = info.getLatency();
                }
            } else if (preview) {
                ping = 28;
            }
            String num = String.valueOf(ping);
            this.width = Math.max(66, mc.font.width(num + " ms") + 16);
            this.height = 18;
            drawWidgetBackdrop(g, width, height, theme);
            g.drawString(mc.font, num, 8, 5, ping < 80 ? theme.success() : (ping < 160 ? theme.warning() : theme.danger()), false);
            g.drawString(mc.font, "ms", 8 + mc.font.width(num) + 3, 5, theme.textMuted(), false);
        }
    }

    public static class MemoryWidget extends HudWidget {
        public MemoryWidget() {
            super("memory_hud", "Memory Display", 112, 22);
        }

        @Override
        protected void renderContent(GuiGraphics g, Minecraft mc, BlackTheme theme, boolean preview) {
            Runtime rt = Runtime.getRuntime();
            long usedMb = (rt.totalMemory() - rt.freeMemory()) / (1024L * 1024L);
            long maxMb = Math.max(1L, rt.maxMemory() / (1024L * 1024L));
            float pct = Math.min(1f, usedMb / (float) maxMb);

            String label = "MEM " + usedMb + "/" + maxMb + "MB";
            this.width = Math.max(108, mc.font.width(label) + 16);
            this.height = 22;
            drawWidgetBackdrop(g, width, height, theme);
            g.drawString(mc.font, label, 8, 4, theme.textPrimary(), false);
            g.fill(8, 15, width - 8, 18, theme.background());
            g.fill(8, 15, 8 + Math.round((width - 16) * pct), 18, pct > 0.85f ? theme.danger() : theme.accentHover());
        }
    }

    public static class CoordinatesWidget extends HudWidget {
        public CoordinatesWidget() {
            super("coordinates_hud", "Coordinates", 96, 36);
        }

        @Override
        protected void renderContent(GuiGraphics g, Minecraft mc, BlackTheme theme, boolean preview) {
            int px = mc.player != null ? (int) Math.floor(mc.player.getX()) : 0;
            int py = mc.player != null ? (int) Math.floor(mc.player.getY()) : 64;
            int pz = mc.player != null ? (int) Math.floor(mc.player.getZ()) : 0;
            String facing = mc.player != null ? mc.player.getDirection().getName().toUpperCase() : "NORTH";
            boolean showFacing = ModuleManager.get().coordinatesHud.showFacing.get();

            String l1 = "X " + px;
            String l2 = "Y " + py;
            String l3 = "Z " + pz + (showFacing ? "  " + facing : "");
            int maxW = Math.max(mc.font.width(l1), Math.max(mc.font.width(l2), mc.font.width(l3)));
            this.width = Math.max(82, maxW + 18);
            this.height = 36;
            drawWidgetBackdrop(g, width, height, theme);
            g.drawString(mc.font, l1, 8, 4, theme.textPrimary(), false);
            g.drawString(mc.font, l2, 8, 14, theme.textPrimary(), false);
            g.drawString(mc.font, l3, 8, 24, theme.accentHover(), false);
        }
    }

    public static class KeystrokesWidget extends HudWidget {
        public KeystrokesWidget() {
            super("keystrokes_hud", "Keystrokes", 72, 74);
        }

        @Override
        protected void renderContent(GuiGraphics g, Minecraft mc, BlackTheme theme, boolean preview) {
            boolean showMouse = ModuleManager.get().keystrokesHud.showMouse.get();
            boolean showSpace = ModuleManager.get().keystrokesHud.showSpace.get();
            int h = 44 + (showMouse ? 20 : 0) + (showSpace ? 14 : 0);
            this.width = 70;
            this.height = h;

            boolean wDown = mc.options != null && mc.options.keyUp.isDown();
            boolean aDown = mc.options != null && mc.options.keyLeft.isDown();
            boolean sDown = mc.options != null && mc.options.keyDown.isDown();
            boolean dDown = mc.options != null && mc.options.keyRight.isDown();
            boolean spDown = mc.options != null && mc.options.keyJump.isDown();
            boolean lmbDown = mc.options != null && mc.options.keyAttack.isDown();
            boolean rmbDown = mc.options != null && mc.options.keyUse.isDown();

            drawKey(g, mc, 24, 0, 22, 20, "W", wDown, theme);
            drawKey(g, mc, 0, 22, 22, 20, "A", aDown, theme);
            drawKey(g, mc, 24, 22, 22, 20, "S", sDown, theme);
            drawKey(g, mc, 48, 22, 22, 20, "D", dDown, theme);

            int curY = 44;
            if (showMouse) {
                drawKey(g, mc, 0, curY, 34, 18, "LMB", lmbDown, theme);
                drawKey(g, mc, 36, curY, 34, 18, "RMB", rmbDown, theme);
                curY += 20;
            }
            if (showSpace) {
                drawKey(g, mc, 0, curY, 70, 12, "───", spDown, theme);
            }
        }

        private void drawKey(GuiGraphics g, Minecraft mc, int x, int y, int w, int h, String label, boolean down, BlackTheme theme) {
            int bg = down ? BlackTheme.withAlpha(theme.accent(), 220) : BlackTheme.withAlpha(theme.surface(), 195);
            int bd = down ? theme.accentHover() : theme.border();
            ObsidianRenderer.drawRoundedPanel(g, x, y, w, h, bg, bd);
            int tx = x + (w - mc.font.width(label)) / 2;
            int ty = y + (h - 8) / 2;
            g.drawString(mc.font, label, tx, ty, down ? 0xFFF6F0EB : theme.textPrimary(), false);
        }
    }

    public static class ArmorStatusWidget extends HudWidget {
        private static final EquipmentSlot[] SLOTS = {
                EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
        };
        private static final ItemStack[] PREVIEW_STACKS = {
                new ItemStack(Items.NETHERITE_HELMET),
                new ItemStack(Items.NETHERITE_CHESTPLATE),
                new ItemStack(Items.NETHERITE_LEGGINGS),
                new ItemStack(Items.NETHERITE_BOOTS)
        };

        public ArmorStatusWidget() {
            super("armor_status_hud", "Armor Status", 62, 74);
        }

        @Override
        protected void renderContent(GuiGraphics g, Minecraft mc, BlackTheme theme, boolean preview) {
            List<ItemStack> items = new ArrayList<>();
            if (mc.player != null) {
                for (EquipmentSlot slot : SLOTS) {
                    ItemStack stack = mc.player.getItemBySlot(slot);
                    if (!stack.isEmpty()) {
                        items.add(stack);
                    }
                }
            }
            if (items.isEmpty() && preview) {
                items.addAll(List.of(PREVIEW_STACKS));
            }
            if (items.isEmpty()) {
                return;
            }
            boolean showPct = ModuleManager.get().armorHud.showPercent.get();
            this.width = showPct ? 58 : 24;
            this.height = items.size() * 18 + 6;
            drawWidgetBackdrop(g, width, height, theme);

            for (int i = 0; i < items.size(); i++) {
                ItemStack st = items.get(i);
                int iy = 3 + i * 18;
                g.renderItem(st, 5, iy);
                if (showPct && st.isDamageableItem()) {
                    int max = Math.max(1, st.getMaxDamage());
                    int pct = Math.max(0, Math.round(((max - st.getDamageValue()) * 100f) / max));
                    int col = pct > 50 ? theme.textPrimary() : (pct > 25 ? theme.warning() : theme.danger());
                    g.drawString(mc.font, pct + "%", 25, iy + 5, col, false);
                } else if (showPct) {
                    g.drawString(mc.font, "100%", 25, iy + 5, theme.textMuted(), false);
                }
            }
        }
    }

    public static class PotionEffectsWidget extends HudWidget {
        public PotionEffectsWidget() {
            super("potion_effects_hud", "Potion Effects", 112, 38);
        }

        @Override
        protected void renderContent(GuiGraphics g, Minecraft mc, BlackTheme theme, boolean preview) {
            List<String> lines = new ArrayList<>();
            if (mc.player != null) {
                Collection<MobEffectInstance> effects = mc.player.getActiveEffects();
                for (MobEffectInstance eff : effects) {
                    String name = eff.getEffect().value().getDisplayName().getString();
                    String amp = eff.getAmplifier() > 0 ? " " + (eff.getAmplifier() + 1) : "";
                    String dur = eff.isInfiniteDuration() ? "∞" : formatDuration(eff.getDuration());
                    lines.add(name + amp + "  " + dur);
                }
            }
            if (lines.isEmpty() && preview) {
                lines.add("Speed 2  01:45");
                lines.add("Strength  00:52");
            }
            if (lines.isEmpty()) {
                return;
            }
            int maxW = 90;
            for (String l : lines) {
                maxW = Math.max(maxW, mc.font.width(l));
            }
            this.width = maxW + 18;
            this.height = lines.size() * 12 + 8;
            drawWidgetBackdrop(g, width, height, theme);
            for (int i = 0; i < lines.size(); i++) {
                g.drawString(mc.font, lines.get(i), 8, 5 + i * 12, theme.textPrimary(), false);
            }
        }

        private String formatDuration(int ticks) {
            int sec = Math.max(0, ticks / 20);
            return String.format("%02d:%02d", sec / 60, sec % 60);
        }
    }

    public static class InventoryWidget extends HudWidget {
        public InventoryWidget() {
            super("inventory_hud", "Inventory HUD", 168, 60);
        }

        @Override
        protected void renderContent(GuiGraphics g, Minecraft mc, BlackTheme theme, boolean preview) {
            this.width = 168;
            this.height = 60;
            drawWidgetBackdrop(g, width, height, theme);
            if (mc.player == null) {
                ObsidianRenderer.drawCentered(g, mc.font, "Inventory Preview", width / 2, 26, theme.textMuted());
                return;
            }
            for (int row = 0; row < 3; row++) {
                for (int col = 0; col < 9; col++) {
                    int slotIdx = 9 + row * 9 + col;
                    int sx = 5 + col * 18;
                    int sy = 5 + row * 18;
                    g.fill(sx, sy, sx + 16, sy + 16, BlackTheme.withAlpha(theme.background(), 145));
                    ItemStack st = mc.player.getInventory().getItem(slotIdx);
                    if (!st.isEmpty()) {
                        g.renderItem(st, sx, sy);
                        g.renderItemDecorations(mc.font, st, sx, sy);
                    }
                }
            }
        }
    }
}
