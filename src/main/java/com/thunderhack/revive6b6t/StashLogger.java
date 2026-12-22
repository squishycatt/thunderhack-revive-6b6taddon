package com.thunderhack.revive6b6t;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import thunder.hack.features.modules.Module;
import thunder.hack.setting.Setting;

import java.util.HashMap;
import java.util.Map;
import java.util.StringJoiner;
import java.util.TreeMap;

public final class StashLogger extends Module {
    private final Setting<Integer> minContainers = new Setting<>("Min containers", 5, 1, 100);
    private final Setting<Integer> chunksPerTick = new Setting<>("Chunks per tick", 3, 1, 16);
    private final ChunkBatch batch = new ChunkBatch();
    private final Map<String, String> fingerprints = new HashMap<>();
    private String scanContext;

    public StashLogger() {
        super("StashLogger6b6t", Category.MISC);
    }

    @Override public void onEnable() { batch.reset(); scanContext = null; }
    @Override public void onDisable() { fingerprints.clear(); batch.reset(); scanContext = null; }

    @Override
    public void onUpdate() {
        if (fullNullCheck()) return;
        String context = AddonData.server() + "|" + AddonData.dimension();
        if (!context.equals(scanContext)) {
            scanContext = context;
            fingerprints.clear();
            batch.reset();
        }
        batch.process(chunksPerTick.getValue(), this::inspect);
    }

    private void inspect(LevelChunk chunk) {
        int containers = 0;
        int occupiedSlots = 0;
        Map<String, Integer> items = new TreeMap<>();
        for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
            if (!(blockEntity instanceof Container container)) continue;
            containers++;
            for (int slot = 0; slot < container.getContainerSize(); slot++) {
                ItemStack stack = container.getItem(slot);
                if (stack.isEmpty()) continue;
                occupiedSlots++;
                String itemId = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
                items.merge(itemId, stack.getCount(), Integer::sum);
            }
        }
        if (containers < minContainers.getValue()) return;

        String dimension = AddonData.dimension();
        String id = dimension + ":" + chunk.getPos().x() + ":" + chunk.getPos().z();
        String fingerprint = containers + "/" + occupiedSlots + "/" + items;
        if (fingerprint.equals(fingerprints.put(id, fingerprint))) return;

        StringJoiner summary = new StringJoiner(",");
        items.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .limit(40)
                .forEach(entry -> summary.add(entry.getKey() + "=" + entry.getValue()));
        int x = chunk.getPos().getMiddleBlockX();
        int z = chunk.getPos().getMiddleBlockZ();
        String record = System.currentTimeMillis() + "\t" + dimension + "\t" + x + "\t" + z + "\t"
                + containers + "\t" + occupiedSlots + "\t" + summary;
        AddonData.append("stashes.tsv", record);
        sendMessage("Stash updated: " + dimension + " X=" + x + " Z=" + z + " containers=" + containers + " slots=" + occupiedSlots);
    }
}
