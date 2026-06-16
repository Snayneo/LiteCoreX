package com.fpsboost.mixin.client;

import com.fpsboost.optimization.client.ClientParticleLimiter;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ParticleManager.class)
public abstract class ParticleManagerMixin {
    @Inject(method = "addParticle(Lnet/minecraft/client/particle/Particle;)V", at = @At("HEAD"), cancellable = true)
    private void litecorex$limitParticles(Particle particle, CallbackInfo info) {
        if (ClientParticleLimiter.shouldDropParticle()) {
            info.cancel();
        }
    }
}
