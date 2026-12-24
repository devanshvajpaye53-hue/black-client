package com.blackclient.mod.mixin;

import com.blackclient.mod.modules.ModuleManager;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Applies smooth optical zoom FOV magnification when the Zoom module is active.
 */
@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void blackclient$applyZoomFov(Camera camera, float partialTicks, boolean useFOVSetting, CallbackInfoReturnable<Float> cir) {
        if (ModuleManager.get().zoom.isZooming()) {
            cir.setReturnValue(ModuleManager.get().zoom.applyFov(cir.getReturnValue()));
        }
    }
}
