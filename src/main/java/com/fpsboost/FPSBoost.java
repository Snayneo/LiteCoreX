package com.fpsboost;

import com.fpsboost.config.FPSBoostConfig;
import com.fpsboost.optimization.Compatibility;
import com.fpsboost.optimization.server.ServerOptimizationManager;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class FPSBoost implements ModInitializer {
    public static final String MOD_ID = "litecorex";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static FPSBoostConfig config;

    @Override
    public void onInitialize() {
        config = FPSBoostConfig.load();
        Compatibility.detect();
        ServerOptimizationManager.register();
        LOGGER.info("LiteCoreX loaded for Minecraft 1.21.1");
    }

    public static FPSBoostConfig config() {
        return config;
    }

    public static void saveConfig() {
        config.save();
    }
}
