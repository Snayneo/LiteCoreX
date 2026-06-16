package com.fpsboost.config;

public final class FeatureConfig {
    private boolean enabled;
    private OptimizationLevel level;

    public FeatureConfig(boolean enabled, OptimizationLevel level) {
        this.enabled = enabled;
        this.level = level;
    }

    public boolean enabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public OptimizationLevel level() {
        return level;
    }

    public void setLevel(OptimizationLevel level) {
        this.level = level;
    }
}
