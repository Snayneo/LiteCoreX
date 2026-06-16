package com.fpsboost.optimization.client;

import com.fpsboost.FPSBoost;
import com.fpsboost.config.FeatureConfig;
import com.fpsboost.optimization.Compatibility;

import java.util.concurrent.ThreadLocalRandom;

public final class ClientParticleLimiter {
    private static int tickCounter;
    private static int particlesThisTick;

    private ClientParticleLimiter() {
    }

    public static void tick() {
        tickCounter++;
        particlesThisTick = 0;
    }

    public static boolean shouldDropParticle() {
        FeatureConfig config = FPSBoost.config().clientOptimization();
        if (!config.enabled()) {
            return false;
        }

        int maxParticles = config.level().maxParticlesPerTick();
        if (particlesThisTick >= maxParticles) {
            return true;
        }

        double chance = config.level().particleDropChance();
        if (Compatibility.otherOptimizerLoaded()) {
            chance *= 0.5D;
        }

        if ((tickCounter & 1) == 0) {
            chance *= 0.75D;
        }

        boolean drop = ThreadLocalRandom.current().nextDouble() < chance;
        if (!drop) {
            particlesThisTick++;
        }
        return drop;
    }
}
