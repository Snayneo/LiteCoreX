package com.fpsboost.config;

import com.fpsboost.FPSBoost;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Properties;

public final class FPSBoostConfig {
    private static final String FILE_NAME = FPSBoost.MOD_ID + ".properties";

    private final Path path;
    private final FeatureConfig chunkOptimization = new FeatureConfig(true, OptimizationLevel.MEDIUM);
    private final FeatureConfig entityOptimization = new FeatureConfig(true, OptimizationLevel.MEDIUM);
    private final FeatureConfig tickOptimization = new FeatureConfig(true, OptimizationLevel.MEDIUM);
    private final FeatureConfig memoryOptimization = new FeatureConfig(true, OptimizationLevel.LOW);
    private final FeatureConfig clientOptimization = new FeatureConfig(true, OptimizationLevel.MEDIUM);
    private final FeatureConfig renderOptimization = new FeatureConfig(true, OptimizationLevel.MEDIUM);
    private final FeatureConfig renderHacks = new FeatureConfig(true, OptimizationLevel.MEDIUM);
    private PerformanceProfile profile = PerformanceProfile.BALANCED;
    private int maxFps = 0;
    private Language language = Language.SYSTEM;

    public enum Language {
        SYSTEM,
        EN,
        RU
    }

    private FPSBoostConfig(Path path) {
        this.path = path;
    }

    public static FPSBoostConfig load() {
        FPSBoostConfig config = new FPSBoostConfig(FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME));
        config.read();
        config.save();
        return config;
    }

    public FeatureConfig chunkOptimization() {
        return chunkOptimization;
    }

    public FeatureConfig entityOptimization() {
        return entityOptimization;
    }

    public FeatureConfig tickOptimization() {
        return tickOptimization;
    }

    public FeatureConfig memoryOptimization() {
        return memoryOptimization;
    }

    public FeatureConfig clientOptimization() {
        return clientOptimization;
    }

    public FeatureConfig renderOptimization() {
        return renderOptimization;
    }

    public FeatureConfig renderHacks() {
        return renderHacks;
    }

    public PerformanceProfile profile() {
        return profile;
    }

    public Language language() {
        return language;
    }

    public void setLanguage(Language language) {
        this.language = language == null ? Language.SYSTEM : language;
    }

    public int maxFps() {
        return maxFps;
    }

    public void setProfile(PerformanceProfile profile) {
        this.profile = profile;
        if (profile != PerformanceProfile.CUSTOM) {
            applyProfile(profile);
        }
    }

    public void setMaxFps(int maxFps) {
        this.maxFps = Math.max(0, maxFps);
    }

    public void applyProfile(PerformanceProfile profile) {
        switch (profile) {
            case QUALITY -> {
                chunkOptimization.setEnabled(true);
                chunkOptimization.setLevel(OptimizationLevel.LOW);
                entityOptimization.setEnabled(true);
                entityOptimization.setLevel(OptimizationLevel.LOW);
                tickOptimization.setEnabled(true);
                tickOptimization.setLevel(OptimizationLevel.LOW);
                memoryOptimization.setEnabled(true);
                memoryOptimization.setLevel(OptimizationLevel.LOW);
                clientOptimization.setEnabled(true);
                clientOptimization.setLevel(OptimizationLevel.LOW);
                renderOptimization.setEnabled(true);
                renderOptimization.setLevel(OptimizationLevel.LOW);
                maxFps = 0; // Unlimited for quality
            }
            case BALANCED -> {
                chunkOptimization.setEnabled(true);
                chunkOptimization.setLevel(OptimizationLevel.MEDIUM);
                entityOptimization.setEnabled(true);
                entityOptimization.setLevel(OptimizationLevel.MEDIUM);
                tickOptimization.setEnabled(true);
                tickOptimization.setLevel(OptimizationLevel.MEDIUM);
                memoryOptimization.setEnabled(true);
                memoryOptimization.setLevel(OptimizationLevel.MEDIUM);
                clientOptimization.setEnabled(true);
                clientOptimization.setLevel(OptimizationLevel.MEDIUM);
                renderOptimization.setEnabled(true);
                renderOptimization.setLevel(OptimizationLevel.MEDIUM);
                maxFps = 144;
            }
            case MAX_FPS -> {
                chunkOptimization.setEnabled(true);
                chunkOptimization.setLevel(OptimizationLevel.HIGH); // Most aggressive
                entityOptimization.setEnabled(true);
                entityOptimization.setLevel(OptimizationLevel.HIGH);
                tickOptimization.setEnabled(true);
                tickOptimization.setLevel(OptimizationLevel.HIGH);
                memoryOptimization.setEnabled(true);
                memoryOptimization.setLevel(OptimizationLevel.HIGH);
                clientOptimization.setEnabled(true);
                clientOptimization.setLevel(OptimizationLevel.HIGH);
                renderOptimization.setEnabled(true);
                renderOptimization.setLevel(OptimizationLevel.HIGH);
                renderHacks.setEnabled(true);
                renderHacks.setLevel(OptimizationLevel.HIGH);
                maxFps = 60;
            }
            case CUSTOM -> {
                // keep current manual settings
            }
        }
        this.profile = profile;
    }

    public void applyMaxFpsPreset() {
        setProfile(PerformanceProfile.MAX_FPS);
    }

    private void read() {
        if (!Files.exists(path)) {
            return;
        }

        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(path)) {
            properties.load(input);
            readFeature(properties, "chunk", chunkOptimization);
            readFeature(properties, "entity", entityOptimization);
            readFeature(properties, "tick", tickOptimization);
            readFeature(properties, "memory", memoryOptimization);
            readFeature(properties, "client", clientOptimization);
            readFeature(properties, "render", renderOptimization);
            readFeature(properties, "render_hacks", renderHacks);
            profile = readProfile(properties.getProperty("profile"), profile);
            language = readLanguage(properties.getProperty("language"), language);
            maxFps = readMaxFps(properties.getProperty("max_fps"), maxFps);
            if (profile != PerformanceProfile.CUSTOM) {
                applyProfile(profile);
            }
        } catch (IOException exception) {
            FPSBoost.LOGGER.warn("Could not read LiteCoreX config, defaults will be used", exception);
        }
    }

    public void save() {
        Properties properties = new Properties();
        writeFeature(properties, "chunk", chunkOptimization);
        writeFeature(properties, "entity", entityOptimization);
        writeFeature(properties, "tick", tickOptimization);
        writeFeature(properties, "memory", memoryOptimization);
        writeFeature(properties, "client", clientOptimization);
        writeFeature(properties, "render", renderOptimization);
        writeFeature(properties, "render_hacks", renderHacks);
        properties.setProperty("language", language.name());
        properties.setProperty("profile", profile.name());
        properties.setProperty("max_fps", Integer.toString(maxFps));

        try {
            Files.createDirectories(path.getParent());
            try (OutputStream output = Files.newOutputStream(path)) {
                properties.store(output, "LiteCoreX configuration");
            }
        } catch (IOException exception) {
            FPSBoost.LOGGER.warn("Could not save LiteCoreX config", exception);
        }
    }

    private static void readFeature(Properties properties, String key, FeatureConfig feature) {
        feature.setEnabled(Boolean.parseBoolean(properties.getProperty(key + ".enabled", Boolean.toString(feature.enabled()))));
        feature.setLevel(readLevel(properties.getProperty(key + ".level"), feature.level()));
    }

    private static void writeFeature(Properties properties, String key, FeatureConfig feature) {
        properties.setProperty(key + ".enabled", Boolean.toString(feature.enabled()));
        properties.setProperty(key + ".level", feature.level().name().toLowerCase(Locale.ROOT));
    }

    private static OptimizationLevel readLevel(String value, OptimizationLevel fallback) {
        if (value == null) {
            return fallback;
        }

        try {
            return OptimizationLevel.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            return fallback;
        }
    }

    private static PerformanceProfile readProfile(String value, PerformanceProfile fallback) {
        if (value == null) {
            return fallback;
        }

        try {
            return PerformanceProfile.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            return fallback;
        }
    }

    private static Language readLanguage(String value, Language fallback) {
        if (value == null) return fallback;
        try {
            return Language.valueOf(value.trim().toUpperCase(java.util.Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            return fallback;
        }
    }

    private static int readMaxFps(String value, int fallback) {
        if (value == null) {
            return fallback;
        }

        try {
            return Math.max(0, Integer.parseInt(value.trim()));
        } catch (NumberFormatException exception) {
            return fallback;
        }
    }
}
