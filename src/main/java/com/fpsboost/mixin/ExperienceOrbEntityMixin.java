package com.fpsboost.mixin;

import com.fpsboost.optimization.server.EntityOptimizationHooks;
import net.minecraft.entity.ExperienceOrbEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ExperienceOrbEntity.class)
public abstract class ExperienceOrbEntityMixin {
    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void litecorex$skipFarExperienceOrbTick(CallbackInfo info) {
        if (EntityOptimizationHooks.shouldSkipExperienceOrbTick((ExperienceOrbEntity) (Object) this)) {
            info.cancel();
        }
    }
}
