package com.fpsboost.optimization.client;

import com.fpsboost.FPSBoost;
import com.fpsboost.config.FeatureConfig;
import com.fpsboost.config.OptimizationLevel;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.entity.BlockEntity;

public final class ClientRenderHooks {
    private ClientRenderHooks() {
    }

    public static boolean shouldSkipEntityRender(Entity entity) {
        FeatureConfig config = FPSBoost.config().renderOptimization();
        if (!config.enabled() || entity instanceof PlayerEntity || entity.isGlowing()) {
            return false;
        }

        MinecraftClient client = MinecraftClient.getInstance();
        Entity camera = client.cameraEntity;
        if (camera == null || entity == camera) {
            return false;
        }

        OptimizationLevel level = config.level();
        double distanceSquared = camera.squaredDistanceTo(entity);
        double cullDistance = level.entityCullDistance();
        if (entity instanceof ItemEntity || entity instanceof ExperienceOrbEntity) {
            return distanceSquared > cullDistance * cullDistance;
        }

        if (level == OptimizationLevel.HIGH) {
            double farEntityDistance = cullDistance * 1.5D; // Агрессивнее
            if (distanceSquared > farEntityDistance * farEntityDistance) {
                return true;
            }

            Vec3d cameraPos = camera.getCameraPosVec(1.0F);
            Vec3d toEntity = entity.getPos().subtract(cameraPos).normalize();
            Vec3d look = camera.getRotationVec(1.0F).normalize();
            return distanceSquared > 16.0D * 16.0D && look.dotProduct(toEntity) < -0.1D; // Более жесткая отсечка
        } else if (level == OptimizationLevel.MEDIUM) {
            double farEntityDistance = cullDistance * 2.5D;
            if (distanceSquared > farEntityDistance * farEntityDistance) {
                return true;
            }
        }

        return false;
    }

    public static boolean shouldSkipBlockEntityRender(BlockEntity blockEntity) {
        FeatureConfig config = FPSBoost.config().renderHacks();
        if (!config.enabled()) {
            return false;
        }

        MinecraftClient client = MinecraftClient.getInstance();
        Entity camera = client.cameraEntity;
        if (camera == null) return false;

        Vec3d cameraPos = camera.getCameraPosVec(1.0F);
        Vec3d bePos = new Vec3d(blockEntity.getPos().getX() + 0.5, blockEntity.getPos().getY() + 0.5, blockEntity.getPos().getZ() + 0.5);
        double distSq = cameraPos.squaredDistanceTo(bePos);
        double cull = config.level().blockEntityCullDistance();
        return distSq > cull * cull;
    }
}
