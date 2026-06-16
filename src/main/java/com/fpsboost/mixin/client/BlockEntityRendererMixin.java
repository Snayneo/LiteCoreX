package com.fpsboost.mixin.client;

import com.fpsboost.optimization.client.ClientRenderHooks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.block.entity.BlockEntityRenderDispatcher;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockEntityRenderDispatcher.class)
public abstract class BlockEntityRendererMixin {
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void litecorex$skipBlockEntityRender(BlockEntity blockEntity, Frustum frustum, double x, double y, double z, CallbackInfoReturnable<Boolean> info) {
        if (ClientRenderHooks.shouldSkipBlockEntityRender(blockEntity)) {
            info.setReturnValue(false);
        }
    }
}
