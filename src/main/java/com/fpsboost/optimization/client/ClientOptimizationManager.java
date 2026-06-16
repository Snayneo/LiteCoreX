package com.fpsboost.optimization.client;

import com.fpsboost.FPSBoost;
import com.fpsboost.config.FeatureConfig;
import com.fpsboost.config.OptimizationLevel;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GraphicsMode;
import net.minecraft.client.option.ParticlesMode;

public final class ClientOptimizationManager {
    private static OptimizationLevel appliedClientLevel;
    private static OptimizationLevel appliedRenderLevel;
    private static int appliedMaxFps;

    private ClientOptimizationManager() {
    }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(ClientOptimizationManager::onEndClientTick);
    }

    private static void onEndClientTick(MinecraftClient client) {
        if (client.world == null) {
            appliedClientLevel = null;
            appliedRenderLevel = null;
            appliedMaxFps = 0;
            return;
        }

        FeatureConfig clientConfig = FPSBoost.config().clientOptimization();
        FeatureConfig renderConfig = FPSBoost.config().renderOptimization();

        ClientParticleLimiter.tick();

        if (clientConfig.enabled()) {
            applyClientOptions(client, clientConfig.level());
        } else {
            appliedClientLevel = null;
        }

        if (renderConfig.enabled()) {
            applyRenderOptions(client, renderConfig.level());
        } else {
            appliedRenderLevel = null;
        }

        applyMaxFpsLimit(client, FPSBoost.config().maxFps());
    }

    public static void forceApplyVanillaOptions(MinecraftClient client) {
        if (client == null || client.world == null) {
            return;
        }

        FeatureConfig clientConfig = FPSBoost.config().clientOptimization();
        FeatureConfig renderConfig = FPSBoost.config().renderOptimization();

        if (clientConfig.enabled()) {
            appliedClientLevel = null;
            applyClientOptions(client, clientConfig.level());
        }

        if (renderConfig.enabled()) {
            appliedRenderLevel = null;
            applyRenderOptions(client, renderConfig.level());
        }

        applyMaxFpsLimit(client, FPSBoost.config().maxFps());
    }

    private static void applyClientOptions(MinecraftClient client, OptimizationLevel level) {
        if (appliedClientLevel == level) {
            return;
        }

        appliedClientLevel = level;
        client.options.getViewDistance().setValue(Math.min(client.options.getViewDistance().getValue(), level.targetViewDistance()));
        client.options.getSimulationDistance().setValue(Math.min(client.options.getSimulationDistance().getValue(), level.targetSimulationDistance()));
        client.options.getEntityDistanceScaling().setValue(Math.min(client.options.getEntityDistanceScaling().getValue(), level.entityDistanceScale()));

        if (level == OptimizationLevel.HIGH) {
            client.options.getGraphicsMode().setValue(GraphicsMode.FAST);
            client.options.getCloudRenderMode().setValue(CloudRenderMode.OFF);
            client.options.getParticles().setValue(ParticlesMode.MINIMAL);
            client.options.getEntityShadows().setValue(false);
            client.options.getBiomeBlendRadius().setValue(0);
            // Use AoMode enum if available, or fallback to integer/string if not accessible
            // client.options.getAo().setValue(net.minecraft.client.option.AoMode.OFF);
        } else if (level == OptimizationLevel.MEDIUM) {
            client.options.getCloudRenderMode().setValue(CloudRenderMode.FAST);
            client.options.getParticles().setValue(ParticlesMode.DECREASED);
            client.options.getEntityShadows().setValue(false);
            // client.options.getAo().setValue(net.minecraft.client.option.AoMode.MIN);
        } else {
            // client.options.getAo().setValue(net.minecraft.client.option.AoMode.MAX);
        }

        client.options.write();
    }

    private static void applyRenderOptions(MinecraftClient client, OptimizationLevel level) {
        if (appliedRenderLevel == level) {
            return;
        }

        appliedRenderLevel = level;
        try {
            // Disable smooth lighting (Ao) when high performance requested
            Object aoOption = null;
            try {
                aoOption = client.options.getClass().getMethod("getAo").invoke(client.options);
            } catch (ReflectiveOperationException ignored) {
            }

            if (aoOption != null) {
                try {
                    Class<?> aoEnum = Class.forName("net.minecraft.client.option.AoMode");
                    Object off = Enum.valueOf((Class<Enum>) aoEnum, "OFF");
                    aoOption.getClass().getMethod("setValue", aoEnum).invoke(aoOption, off);
                } catch (ReflectiveOperationException ignored) {
                }
            }

            // Reduce level-of-detail related settings where possible
            if (level == OptimizationLevel.HIGH) {
                // biome blend radius -> 0
                try {
                    client.options.getClass().getMethod("getBiomeBlendRadius").invoke(client.options)
                            .getClass().getMethod("setValue", int.class).invoke(client.options.getClass().getMethod("getBiomeBlendRadius").invoke(client.options), 0);
                } catch (ReflectiveOperationException ignored) {
                }

                // Try to set mipmap level to 0 (coarser textures) if option exists
                try {
                    Object mip = client.options.getClass().getMethod("getMipmapLevel").invoke(client.options);
                    if (mip != null) {
                        mip.getClass().getMethod("setValue", int.class).invoke(mip, 0);
                    }
                } catch (ReflectiveOperationException ignored) {
                }
            }

            client.options.write();
        } catch (Exception ignored) {
        }
    }

    private static void applyMaxFpsLimit(MinecraftClient client, int maxFps) {
        if (maxFps == appliedMaxFps) {
            return;
        }

        appliedMaxFps = maxFps;
        if (maxFps <= 0) {
            return;
        }

        try {
            Object option = client.options.getClass().getMethod("getMaxFps").invoke(client.options);
            if (option != null) {
                option.getClass().getMethod("setValue", int.class).invoke(option, maxFps);
                client.options.write();
            }
        } catch (ReflectiveOperationException ignored) {
        }
    }
}
