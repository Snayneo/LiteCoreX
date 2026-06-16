package com.fpsboost.optimization.server;

import com.fpsboost.FPSBoost;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.WorldChunk;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

final class ChunkOptimizationModule {
    private final Map<ChunkKey, Long> loadedChunks = new ConcurrentHashMap<>();
    private final java.util.ArrayDeque<Long> recentLoads = new java.util.ArrayDeque<>();
    private volatile boolean generationStorm;
    private static final int STORM_THRESHOLD = 20; // loads per second
    private final java.util.ArrayDeque<ChunkKey> pendingChunks = new java.util.ArrayDeque<>();

    void onChunkLoad(ServerWorld world, WorldChunk chunk) {
        if (!FPSBoost.config().chunkOptimization().enabled()) {
            return;
        }

        ChunkKey key = ChunkKey.of(world, chunk.getPos());
        long now = System.currentTimeMillis();
        recentLoads.addLast(now);
        // remove older than 1s
        while (!recentLoads.isEmpty() && now - recentLoads.getFirst() > 1000L) {
            recentLoads.removeFirst();
        }
        if (recentLoads.size() >= STORM_THRESHOLD) {
            generationStorm = true;
        }

        // If we are in a generation storm, defer heavier processing of this chunk
        if (generationStorm) {
            pendingChunks.addLast(key);
            return;
        }

        loadedChunks.put(key, world.getTime());
    }

    void onChunkUnload(ServerWorld world, WorldChunk chunk) {
        loadedChunks.remove(ChunkKey.of(world, chunk.getPos()));
    }

    int trackedChunkCount() {
        return loadedChunks.size();
    }

    private record ChunkKey(String world, long pos) {
        static ChunkKey of(ServerWorld world, ChunkPos pos) {
            return new ChunkKey(world.getRegistryKey().getValue().toString(), pos.toLong());
        }
    }

    boolean isGenerationStorm() {
        if (generationStorm) {
            // decay storm flag over time
            long now = System.currentTimeMillis();
            if (!recentLoads.isEmpty() && now - recentLoads.getLast() > 2000L) {
                generationStorm = false;
            }
        }
        return generationStorm;
    }

    int pendingChunkCount() {
        return pendingChunks.size();
    }

    void processPending(ServerWorld world, int maxPerTick) {
        int processed = 0;
        while (processed < maxPerTick && !pendingChunks.isEmpty()) {
            ChunkKey key = pendingChunks.removeFirst();
            loadedChunks.put(key, world.getTime());
            processed++;
        }
        // If pending drained, try to clear generation storm
        if (pendingChunks.isEmpty()) {
            generationStorm = false;
        }
    }
}
