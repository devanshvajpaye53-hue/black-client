package com.blackclient.mod.mixin;

import com.blackclient.mod.modules.ModuleManager;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Applies Black Client's customizable hit flash color tint when an entity is hurt.
 */
@Mixin(LivingEntityRenderer.class)
public class LivingEntityRendererMixin {
    @Inject(method = "getModelTint", at = @At("RETURN"), cancellable = true)
    private void blackclient$applyHitColor(LivingEntityRenderState state, CallbackInfoReturnable<Integer> cir) {
        if (state.hasRedOverlay && ModuleManager.get().hitColor.isEnabled()) {
            cir.setReturnValue(ModuleManager.get().hitColor.resolvedTintArgb());
        }
    }
}
