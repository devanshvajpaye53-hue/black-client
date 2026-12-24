package com.blackclient.mod.mixin;

import com.blackclient.mod.events.CpsTracker;
import com.blackclient.mod.modules.ModuleManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Tracks accurate LMB/RMB CPS clicks and routes scroll deltas to the Zoom module while zooming.
 */
@Mixin(MouseHandler.class)
public class MouseHandlerMixin {
    @Inject(method = "onButton", at = @At("HEAD"))
    private void blackclient$onMouseButton(long window, MouseButtonInfo buttonInfo, int action, CallbackInfo ci) {
        if (action != GLFW.GLFW_PRESS) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen != null) {
            return;
        }
        if (buttonInfo.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            CpsTracker.recordLeftClick();
        } else if (buttonInfo.button() == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
            CpsTracker.recordRightClick();
        }
    }

    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
    private void blackclient$onMouseScroll(long window, double xOffset, double yOffset, CallbackInfo ci) {
        if (ModuleManager.get().zoom.isZooming() && ModuleManager.get().zoom.smoothScroll.get()) {
            ModuleManager.get().zoom.onScroll(yOffset);
            ci.cancel();
        }
    }
}
