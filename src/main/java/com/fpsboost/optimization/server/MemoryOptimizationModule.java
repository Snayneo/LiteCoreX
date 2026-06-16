package com.fpsboost.optimization.server;

import com.fpsboost.FPSBoost;
import com.fpsboost.config.FeatureConfig;
import com.fpsboost.config.OptimizationLevel;
import com.fpsboost.optimization.Compatibility;
import net.minecraft.server.MinecraftServer;

final class MemoryOptimizationModule {
    private long lastCleanupMs;

    void onEndServerTick(MinecraftServer server) {
        FeatureConfig config = FPSBoost.config().memoryOptimization();
        if (!config.enabled()) {
            return;
        }

        long now = System.currentTimeMillis();
        OptimizationLevel level = config.level();
        long cooldown = level.memoryCleanupCooldownMs() * Compatibility.compatibilityCadenceMultiplier();
        if (now - lastCleanupMs < cooldown) {
            return;
        }

        Runtime runtime = Runtime.getRuntime();
        long max = runtime.maxMemory();
        if (max <= 0L) {
            return;
        }

        long used = runtime.totalMemory() - runtime.freeMemory();
        double pressure = (double) used / (double) max;
        if (pressure >= level.memoryCleanupThreshold()) {
            lastCleanupMs = now;
            System.gc();
        }
    }
}
