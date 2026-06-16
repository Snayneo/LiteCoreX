package com.fpsboost.optimization.server;

import com.fpsboost.FPSBoost;
import com.fpsboost.config.FeatureConfig;
import com.fpsboost.optimization.Compatibility;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.TntEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

public final class EntityOptimizationHooks {
    private EntityOptimizationHooks() {
    }

    public static boolean shouldSkipItemTick(ItemEntity entity) {
        return shouldSkipSafely(entity);
    }

    public static boolean shouldSkipExperienceOrbTick(ExperienceOrbEntity entity) {
        return shouldSkipSafely(entity);
    }

    private static boolean shouldSkipSafely(Entity entity) {
        FeatureConfig config = FPSBoost.config().entityOptimization();
        if (!config.enabled() || entity.getWorld().isClient() || entity.hasVehicle() || entity.hasPassengers()) {
            return false;
        }

        if (!(entity.getWorld() instanceof ServerWorld world) || entity instanceof PlayerEntity
                || entity instanceof ProjectileEntity || entity instanceof TntEntity) {
            return false;
        }

        if (world.getPlayers().isEmpty() || isNearAnyPlayer(entity, world)) {
            return false;
        }

        int cadence = Math.max(2, config.level().entityTickCadence() * Compatibility.compatibilityCadenceMultiplier());
        // If chunk generation storm is ongoing or server recently slow, be more aggressive
        if (ServerOptimizationManager.isGenerationStorm()) {
            cadence *= 2;
        }
        if (FPSBoost.config().tickOptimization().enabled() && FPSBoost.config().tickOptimization().level() == com.fpsboost.config.OptimizationLevel.HIGH) {
            cadence *= 2;
        }
        return entity.age % cadence != 0;
    }

    private static boolean isNearAnyPlayer(Entity entity, ServerWorld world) {
        double radius = FPSBoost.config().entityOptimization().level().entityFreezeRadius();
        double radiusSquared = radius * radius;
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (!player.isSpectator() && player.squaredDistanceTo(entity) <= radiusSquared) {
                return true;
            }
        }
        return false;
    }
}
