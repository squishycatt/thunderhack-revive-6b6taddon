package com.thunderhack.revive6b6t;

import net.minecraft.world.Container;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import thunder.hack.features.modules.Module;
import thunder.hack.setting.Setting;

public final class BaseFinder extends Module {
    private final Setting<Integer> minContainers = new Setting<>("Min containers", 8, 1, 100);
    private final Setting<Integer> chunksPerTick = new Setting<>("Chunks per tick", 4, 1, 16);
    private final ChunkBatch batch = new ChunkBatch();
    private String scanContext;

    public BaseFinder() {
        super("BaseFinder", Category.MISC);
    }

    @Override
    public void onEnable() {
        batch.reset();
        scanContext = null;
    }

    @Override
    public void onUpdate() {
        if (fullNullCheck()) return;
        String context = AddonData.server() + "|" + AddonData.dimension();
        if (!context.equals(scanContext)) {
            scanContext = context;
            batch.reset();
        }
        batch.process(chunksPerTick.getValue(), this::inspect);
    }

    private void inspect(LevelChunk chunk) {
        int containers = 0;
        int occupiedSlots = 0;
        for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
            if (!(blockEntity instanceof Container container)) continue;
            containers++;
            for (int slot = 0; slot < container.getContainerSize(); slot++)
                if (!container.getItem(slot).isEmpty()) occupiedSlots++;
        }
        if (containers < minContainers.getValue()) return;

        int x = chunk.getPos().getMiddleBlockX();
        int z = chunk.getPos().getMiddleBlockZ();
        String dimension = AddonData.dimension();
        String id = dimension + ":" + chunk.getPos().x() + ":" + chunk.getPos().z();
        String record = id + "\t" + dimension + "\t" + x + "\t" + z + "\t" + containers + "\t" + occupiedSlots;
        if (AddonData.appendUnique("bases.tsv", id, record))
            sendMessage("Base candidate: " + dimension + " X=" + x + " Z=" + z + " containers=" + containers + " filled slots=" + occupiedSlots);
    }
}
