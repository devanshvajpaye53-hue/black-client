package com.blackclient.mod.mixin;

import com.blackclient.mod.modules.ModuleManager;
import com.blackclient.mod.rendering.CrosshairRenderer;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.scores.Objective;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Replaces the vanilla crosshair with Black Client's custom crosshair and respects scoreboard visibility.
 */
@Mixin(Gui.class)
public class GuiMixin {
    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void blackclient$renderCustomCrosshair(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        if (!ModuleManager.get().customCrosshair.isEnabled()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || !mc.options.getCameraType().isFirstPerson()) {
            return;
        }
        int cx = graphics.guiWidth() / 2;
        int cy = graphics.guiHeight() / 2;
        boolean targetingEntity = mc.hitResult instanceof EntityHitResult;
        float swing = mc.player != null ? mc.player.getAttackAnim(deltaTracker.getGameTimeDeltaPartialTick(true)) : 0f;
        CrosshairRenderer.render(
                graphics,
                cx,
                cy,
                ModuleManager.get().customCrosshair.toCrosshairConfig(),
                targetingEntity,
                swing
        );
        ci.cancel();
    }

    @Inject(method = "displayScoreboardSidebar", at = @At("HEAD"), cancellable = true)
    private void blackclient$hideScoreboard(GuiGraphics graphics, Objective objective, CallbackInfo ci) {
        if (ModuleManager.get().scoreboard.isEnabled() && ModuleManager.get().scoreboard.hideScoreboard.get()) {
            ci.cancel();
        }
    }
}
