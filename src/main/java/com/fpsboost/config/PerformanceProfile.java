package com.fpsboost.config;

public enum PerformanceProfile {
    CUSTOM,
    QUALITY,
    BALANCED,
    MAX_FPS;

    public PerformanceProfile next() {
        PerformanceProfile[] values = values();
        return values[(ordinal() + 1) % values.length];
    }
}
