package com.thunderhack.revive6b6t;

import meteordevelopment.orbit.EventHandler;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import thunder.hack.events.impl.EventDeath;
import thunder.hack.features.modules.Module;
import thunder.hack.setting.Setting;

import java.util.StringJoiner;

public final class DeathCache extends Module {
    private final Setting<Boolean> notify = new Setting<>("Notify on death", true);
    private final Setting<Boolean> includeInventory = new Setting<>("Save inventory", true);

    private String inventorySnapshot = "";
    private boolean deathRecorded;
    private long tick;

    public DeathCache() {
        super("DeathCache", Category.PLAYER);
    }

    @Override
    public void onEnable() {
        inventorySnapshot = "";
        deathRecorded = false;
        tick = 0;
    }

    @Override
    public void onUpdate() {
        if (fullNullCheck()) return;
        tick++;
        if (mc.player.isDeadOrDying()) return;
        deathRecorded = false;
        if (includeInventory.getValue() && tick % 5 == 0) inventorySnapshot = snapshot(mc.player);
    }

    @EventHandler
    public void onDeath(EventDeath event) {
        if (event.getPlayer() != mc.player || deathRecorded) return;
        deathRecorded = true;

        Vec3 position = event.getPlayer().position();
        String dimension = AddonData.dimension();
        if (includeInventory.getValue() && inventorySnapshot.isEmpty()) inventorySnapshot = snapshot(event.getPlayer());

        String record = System.currentTimeMillis() + "\t" + dimension + "\t" + position.x + "\t" + position.y + "\t" + position.z
                + "\t" + AddonData.field(inventorySnapshot);
        AddonData.appendLimited("deaths.tsv", record, 100);
        if (notify.getValue())
            sendMessage("Death cache saved: " + dimension + " X=" + (int) position.x + " Y=" + (int) position.y + " Z=" + (int) position.z);
    }

    private String snapshot(Player player) {
        StringJoiner items = new StringJoiner(",");
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (stack.isEmpty()) continue;
            items.add(BuiltInRegistries.ITEM.getKey(stack.getItem()) + "x" + stack.getCount());
        }
        return items.toString();
    }
}
