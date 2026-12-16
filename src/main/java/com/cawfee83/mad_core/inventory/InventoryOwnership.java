package com.cawfee83.mad_core.inventory;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

/** Shared ownership across MAD modules; never load chunks while discovering homes. */
public final class InventoryOwnership {
    private InventoryOwnership() {}

    /** Home zones are at most 17 blocks wide and must contain their controller. */
    public static BlockEntity exclusiveOwner(ServerLevel level, BlockPos pos) {
        BlockEntity found = null;
        int minX = (pos.getX() - 16) >> 4, maxX = (pos.getX() + 16) >> 4;
        int minZ = (pos.getZ() - 16) >> 4, maxZ = (pos.getZ() + 16) >> 4;
        Vec3 center = Vec3.atCenterOf(pos);
        for (int cx = minX; cx <= maxX; cx++) {
            for (int cz = minZ; cz <= maxZ; cz++) {
                var chunk = level.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) continue;
                for (BlockEntity candidate : chunk.getBlockEntities().values()) {
                    if (candidate.isRemoved() || !(candidate instanceof InventoryHome home)
                            || !home.inventoryHome().contains(center)) continue;
                    if (found != null && found != candidate) return null;
                    found = candidate;
                }
            }
        }
        return found;
    }
}
