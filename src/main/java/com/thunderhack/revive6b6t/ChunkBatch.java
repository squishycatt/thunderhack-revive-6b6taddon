package com.thunderhack.revive6b6t;

import net.minecraft.world.level.chunk.LevelChunk;
import thunder.hack.features.modules.render.StorageEsp;

import java.util.List;
import java.util.function.Consumer;

/** Processes a few currently loaded chunks per client tick; it never requests a chunk load. */
final class ChunkBatch {
    private List<LevelChunk> chunks = List.of();
    private int index;

    void process(int budget, Consumer<LevelChunk> action) {
        if (chunks.isEmpty() || index >= chunks.size()) {
            chunks = StorageEsp.getLoadedChunks();
            index = 0;
        }
        int end = Math.min(chunks.size(), index + Math.max(1, budget));
        while (index < end) action.accept(chunks.get(index++));
    }

    void reset() {
        chunks = List.of();
        index = 0;
    }
}
