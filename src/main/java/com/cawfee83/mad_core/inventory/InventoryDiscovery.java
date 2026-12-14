package com.cawfee83.mad_core.inventory;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * Loaded-only inventory discovery. A consumer must supply a position policy
 * that excludes unrelated inventories and ambiguous controller ownership.
 * Links retain positions only, never capability instances.
 */
public final class InventoryDiscovery {
    private InventoryDiscovery() {}

    public record Link(BlockPos primary, BlockPos secondary) {
        public boolean contains(BlockPos pos) {
            return primary.equals(pos) || pos.equals(secondary);
        }
    }

    private static boolean allowed(ServerLevel level, AABB area,
                                   Predicate<BlockPos> policy, BlockPos pos) {
        return level.hasChunkAt(pos) && area.contains(Vec3.atCenterOf(pos))
                && policy.test(pos);
    }

    private static Optional<Link> identify(ServerLevel level, BlockPos pos,
                                          AABB area, Predicate<BlockPos> policy) {
        if (!allowed(level, area, policy, pos)) return Optional.empty();
        var state = level.getBlockState(pos);
        if (state.getBlock() instanceof ChestBlock
                && state.getValue(ChestBlock.TYPE) != ChestType.SINGLE) {
            BlockPos partner = pos.relative(ChestBlock.getConnectedDirection(state));
            if (!allowed(level, area, policy, partner)) return Optional.empty();
            var other = level.getBlockState(partner);
            if (other.getBlock() != state.getBlock()
                    || other.getValue(ChestBlock.TYPE) == ChestType.SINGLE
                    || other.getValue(ChestBlock.TYPE) == state.getValue(ChestBlock.TYPE)
                    || other.getValue(ChestBlock.FACING) != state.getValue(ChestBlock.FACING)
                    || !partner.relative(ChestBlock.getConnectedDirection(other)).equals(pos)) {
                return Optional.empty();
            }
            BlockPos first = state.getValue(ChestBlock.TYPE) == ChestType.LEFT ? pos : partner;
            BlockPos second = first.equals(pos) ? partner : pos;
            return Optional.of(new Link(first.immutable(), second.immutable()));
        }
        return Optional.of(new Link(pos.immutable(), null));
    }

    /** Resolve again before every transfer; rejects changed or unloaded chest pairs. */
    public static Optional<IItemHandler> resolve(ServerLevel level, Link link,
                                                  AABB area, Predicate<BlockPos> policy) {
        if (!identify(level, link.primary(), area, policy).filter(link::equals).isPresent()) {
            return Optional.empty();
        }
        var handler = InventoryAccess.resolve(level, link.primary());
        // Do not silently count or transfer only half of a vanilla double chest.
        if (link.secondary() != null) return handler.filter(h -> h.getSlots() == 54);
        return handler.filter(h -> h.getSlots() > 0);
    }

    /** Scan loaded block entities in a bounded area; nearest logical units first. */
    public static List<Link> discover(ServerLevel level, AABB area, BlockPos origin,
                                      int limit, Predicate<BlockPos> policy) {
        if (limit <= 0) return List.of();
        int minX = (int)Math.floor(area.minX);
        int minZ = (int)Math.floor(area.minZ);
        int maxX = (int)Math.ceil(area.maxX) - 1;
        int maxZ = (int)Math.ceil(area.maxZ) - 1;
        Set<Link> unique = new HashSet<>();
        for (int cx = minX >> 4; cx <= maxX >> 4; cx++) {
            for (int cz = minZ >> 4; cz <= maxZ >> 4; cz++) {
                var chunk = level.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) continue;
                for (var entity : chunk.getBlockEntities().values()) {
                    if (entity.isRemoved()) continue;
                    identify(level, entity.getBlockPos(), area, policy)
                        .filter(link -> resolve(level, link, area, policy).isPresent())
                        .ifPresent(unique::add);
                }
            }
        }
        List<Link> result = new ArrayList<>(unique);
        result.sort(Comparator.<Link>comparingDouble(link -> Math.min(
                        link.primary().distSqr(origin), link.secondary() == null
                        ? Double.POSITIVE_INFINITY : link.secondary().distSqr(origin)))
                .thenComparingInt(link -> link.primary().getX())
                .thenComparingInt(link -> link.primary().getY())
                .thenComparingInt(link -> link.primary().getZ()));
        return List.copyOf(result.subList(0, Math.min(limit, result.size())));
    }
}
