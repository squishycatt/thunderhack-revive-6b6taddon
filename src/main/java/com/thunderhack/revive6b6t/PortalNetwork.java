package com.thunderhack.revive6b6t;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import thunder.hack.features.modules.Module;
import thunder.hack.setting.Setting;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

public final class PortalNetwork extends Module {
    private final Setting<Integer> radius = new Setting<>("Search radius", 4, 1, 8);
    private final Setting<Boolean> announce = new Setting<>("Announce links", true);

    private String dimension;
    private PortalPoint lastPortal;
    private PortalPoint pendingSource;
    private long lastPortalTick;
    private long pendingUntilTick;
    private long nextScanTick;

    public PortalNetwork() {
        super("PortalNetwork", Category.MISC);
    }

    @Override
    public void onEnable() {
        dimension = null;
        lastPortal = null;
        pendingSource = null;
        lastPortalTick = 0;
        pendingUntilTick = 0;
        nextScanTick = 0;
    }

    @Override
    public void onUpdate() {
        if (fullNullCheck()) return;
        String currentDimension = AddonData.dimension();
        long tick = mc.level.getGameTime();

        if (dimension == null) dimension = currentDimension;
        else if (!dimension.equals(currentDimension)) {
            pendingSource = lastPortal != null && tick - lastPortalTick <= 600 ? lastPortal : null;
            pendingUntilTick = tick + 600;
            dimension = currentDimension;
        }
        if (pendingSource != null && tick > pendingUntilTick) pendingSource = null;

        if (tick < nextScanTick) return;
        nextScanTick = tick + 10;
        PortalPoint found = nearestPortal(radius.getValue());
        if (found == null) return;

        lastPortal = found;
        lastPortalTick = tick;
        String portalId = found.dimension + ":" + found.x + ":" + found.y + ":" + found.z;
        AddonData.appendUnique("portals.tsv", portalId,
                portalId + "\t" + found.dimension + "\t" + found.x + "\t" + found.y + "\t" + found.z);

        if (pendingSource != null && !pendingSource.dimension.equals(found.dimension)) {
            String linkId = pendingSource.dimension + ":" + pendingSource.x + ":" + pendingSource.z + "->"
                    + found.dimension + ":" + found.x + ":" + found.z;
            String link = linkId + "\t" + pendingSource.dimension + "\t" + pendingSource.x + "\t" + pendingSource.y + "\t"
                    + pendingSource.z + "\t" + found.dimension + "\t" + found.x + "\t" + found.y + "\t" + found.z;
            if (AddonData.appendUnique("portal-links.tsv", linkId, link) && announce.getValue())
                sendMessage("Portal link recorded: " + pendingSource.dimension + " (" + pendingSource.x + ", " + pendingSource.z + ") -> "
                        + found.dimension + " (" + found.x + ", " + found.z + ")");
            pendingSource = null;
        }
    }

    private PortalPoint nearestPortal(int searchRadius) {
        BlockPos player = mc.player.blockPosition();
        int verticalRadius = Math.min(6, searchRadius + 1);
        BlockPos nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        for (int x = -searchRadius; x <= searchRadius; x++) {
            for (int z = -searchRadius; z <= searchRadius; z++) {
                for (int y = -verticalRadius; y <= verticalRadius; y++) {
                    BlockPos pos = player.offset(x, y, z);
                    if (!mc.level.getBlockState(pos).is(Blocks.NETHER_PORTAL)) continue;
                    double distance = player.distSqr(pos);
                    if (distance < nearestDistance) {
                        nearest = pos.immutable();
                        nearestDistance = distance;
                    }
                }
            }
        }
        if (nearest == null) return null;

        Set<BlockPos> seen = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        queue.add(nearest);
        long xTotal = 0, yTotal = 0, zTotal = 0;
        while (!queue.isEmpty() && seen.size() < 64) {
            BlockPos portal = queue.removeFirst();
            if (!seen.add(portal)) continue;
            xTotal += portal.getX();
            yTotal += portal.getY();
            zTotal += portal.getZ();
            for (Direction direction : Direction.values()) {
                BlockPos adjacent = portal.relative(direction);
                if (!seen.contains(adjacent) && mc.level.getBlockState(adjacent).is(Blocks.NETHER_PORTAL))
                    queue.addLast(adjacent);
            }
        }
        int centerX = (int) Math.round((double) xTotal / seen.size());
        int centerY = (int) Math.round((double) yTotal / seen.size());
        int centerZ = (int) Math.round((double) zTotal / seen.size());
        return new PortalPoint(AddonData.dimension(), centerX, centerY, centerZ);
    }

    private record PortalPoint(String dimension, int x, int y, int z) {}
}
