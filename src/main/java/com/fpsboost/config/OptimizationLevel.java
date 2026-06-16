package com.fpsboost.config;

public enum OptimizationLevel {
    LOW(96.0D, 4, 0.20D, 0.92D, 12000L, 10, 8, 0.80D, 80.0D, 160, 96.0D),
    MEDIUM(64.0D, 8, 0.50D, 0.86D, 9000L, 6, 4, 0.60D, 48.0D, 80, 48.0D),
    HIGH(32.0D, 20, 0.90D, 0.80D, 6000L, 3, 3, 0.50D, 18.0D, 24, 24.0D);

    private final double entityFreezeRadius;
    private final int entityTickCadence;
    private final double particleDropChance;
    private final double memoryCleanupThreshold;
    private final long memoryCleanupCooldownMs;
    private final int targetViewDistance;
    private final int targetSimulationDistance;
    private final double entityDistanceScale;
    private final double entityCullDistance;
    private final int maxParticlesPerTick;
    private final double blockEntityCullDistance;

    OptimizationLevel(double entityFreezeRadius, int entityTickCadence, double particleDropChance,
                      double memoryCleanupThreshold, long memoryCleanupCooldownMs,
                      int targetViewDistance, int targetSimulationDistance,
                      double entityDistanceScale, double entityCullDistance,
                      int maxParticlesPerTick, double blockEntityCullDistance) {
        this.entityFreezeRadius = entityFreezeRadius;
        this.entityTickCadence = entityTickCadence;
        this.particleDropChance = particleDropChance;
        this.memoryCleanupThreshold = memoryCleanupThreshold;
        this.memoryCleanupCooldownMs = memoryCleanupCooldownMs;
        this.targetViewDistance = targetViewDistance;
        this.targetSimulationDistance = targetSimulationDistance;
        this.entityDistanceScale = entityDistanceScale;
        this.entityCullDistance = entityCullDistance;
        this.maxParticlesPerTick = maxParticlesPerTick;
        this.blockEntityCullDistance = blockEntityCullDistance;
    }

    public double entityFreezeRadius() {
        return entityFreezeRadius;
    }

    public int entityTickCadence() {
        return entityTickCadence;
    }

    public double particleDropChance() {
        return particleDropChance;
    }

    public double memoryCleanupThreshold() {
        return memoryCleanupThreshold;
    }

    public long memoryCleanupCooldownMs() {
        return memoryCleanupCooldownMs;
    }

    public int targetViewDistance() {
        return targetViewDistance;
    }

    public int targetSimulationDistance() {
        return targetSimulationDistance;
    }

    public double entityDistanceScale() {
        return entityDistanceScale;
    }

    public double entityCullDistance() {
        return entityCullDistance;
    }

    public int maxParticlesPerTick() {
        return maxParticlesPerTick;
    }

    public double blockEntityCullDistance() {
        return blockEntityCullDistance;
    }

    public OptimizationLevel next() {
        OptimizationLevel[] values = values();
        return values[(ordinal() + 1) % values.length];
    }
}
