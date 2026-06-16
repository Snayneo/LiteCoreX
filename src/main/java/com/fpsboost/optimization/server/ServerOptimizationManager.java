package com.fpsboost.optimization.server;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

public final class ServerOptimizationManager {
    private static final ChunkOptimizationModule CHUNK_MODULE = new ChunkOptimizationModule();
    private static final TickOptimizationModule TICK_MODULE = new TickOptimizationModule();
    private static final MemoryOptimizationModule MEMORY_MODULE = new MemoryOptimizationModule();

    private ServerOptimizationManager() {
    }

    public static void register() {
        ServerChunkEvents.CHUNK_LOAD.register(CHUNK_MODULE::onChunkLoad);
        ServerChunkEvents.CHUNK_UNLOAD.register(CHUNK_MODULE::onChunkUnload);

        ServerTickEvents.START_SERVER_TICK.register(TICK_MODULE::onStartServerTick);
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            TICK_MODULE.onEndServerTick(server);
            MEMORY_MODULE.onEndServerTick(server);

            // Process pending chunk bookkeeping at a limited rate to avoid spikes
            int limit = CHUNK_MODULE.isGenerationStorm() ? 2 : 40;
            for (net.minecraft.server.world.ServerWorld world : server.getWorlds()) {
                CHUNK_MODULE.processPending(world, limit);
            }
        });
    }

    public static boolean isGenerationStorm() {
        return CHUNK_MODULE.isGenerationStorm();
    }
}
