package com.blackclient.mod.mixin;

import com.blackclient.mod.modules.ModuleManager;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Throttles particle creation according to Black Client's Particle Control module to boost FPS.
 */
@Mixin(ParticleEngine.class)
public class ParticleEngineMixin {
    @Inject(method = "createParticle", at = @At("HEAD"), cancellable = true)
    private void blackclient$throttleParticles(ParticleOptions options, double x, double y, double z,
                                               double xd, double yd, double zd,
                                               CallbackInfoReturnable<Particle> cir) {
        var mod = ModuleManager.get().particleControl;
        if (!mod.isEnabled()) {
            return;
        }
        if (mod.disableExplosions.get()
                && (options.getType() == ParticleTypes.EXPLOSION || options.getType() == ParticleTypes.EXPLOSION_EMITTER)) {
            cir.setReturnValue(null);
            return;
        }
        double rate = mod.scale.get();
        if (rate <= 0.0) {
            cir.setReturnValue(null);
        } else if (rate < 1.0 && ThreadLocalRandom.current().nextDouble() > rate) {
            cir.setReturnValue(null);
        }
    }
}
