package com.fpsboost.mixin;

import com.fpsboost.optimization.server.EntityOptimizationHooks;
import net.minecraft.entity.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin {
    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void litecorex$skipFarItemTick(CallbackInfo info) {
        if (EntityOptimizationHooks.shouldSkipItemTick((ItemEntity) (Object) this)) {
            info.cancel();
        }
    }
}
