package com.fpsboost.optimization.server;

import com.fpsboost.FPSBoost;
import net.minecraft.server.MinecraftServer;

final class TickOptimizationModule {
    private long tickStartNanos;
    private long lastSlowTickTime;

    void onStartServerTick(MinecraftServer server) {
        if (FPSBoost.config().tickOptimization().enabled()) {
            tickStartNanos = System.nanoTime();
        }
    }

    void onEndServerTick(MinecraftServer server) {
        if (!FPSBoost.config().tickOptimization().enabled()) {
            return;
        }

        long elapsedNanos = System.nanoTime() - tickStartNanos;
        if (elapsedNanos > 50_000_000L) {
            lastSlowTickTime = server.getTicks();
        }
    }

    boolean recentlySlow(MinecraftServer server) {
        return server.getTicks() - lastSlowTickTime < 100;
    }
}
