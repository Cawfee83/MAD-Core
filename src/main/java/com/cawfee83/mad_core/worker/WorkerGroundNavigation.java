package com.cawfee83.mad_core.worker;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;

/** Shared ground movement. Specialized workers can extend WorkerNodes and tick. */
public class WorkerGroundNavigation extends GroundPathNavigation {
    public WorkerGroundNavigation(Mob mob, Level world) {
        super(mob, world);
    }

    @Override protected PathFinder createPathFinder(int maxNodes) {
        nodeEvaluator = new WorkerNodes();
        nodeEvaluator.setCanPassDoors(true);
        return new PathFinder(nodeEvaluator, maxNodes);
    }

    // A single snow layer has no collision. The node may be in or above the snow.
    private static double snowFloor(BlockGetter region, BlockPos pos) {
        var state = region.getBlockState(pos);
        int y = pos.getY();
        if (!state.is(Blocks.SNOW)) {
            state = region.getBlockState(pos.below());
            if (!state.is(Blocks.SNOW)) return Double.NaN;
            y--;
        }
        return y + (state.getValue(SnowLayerBlock.LAYERS) - 1) / 8.0;
    }

    public static class WorkerNodes extends WalkNodeEvaluator {
        private BlockGetter region;

        @Override public void prepare(net.minecraft.world.level.PathNavigationRegion region, Mob worker) {
            super.prepare(region, worker);
            this.region = region;
        }

        @Override public void done() {
            super.done();
            region = null;
        }

        @Override public int getNeighbors(Node[] out, Node from) {
            int count = super.getNeighbors(out, from), kept = 0;
            boolean checked = false;
            double bottom = Double.NaN;
            for (int i = 0; i < count; i++) {
                Node next = out[i];
                if (next.y > from.y) {
                    // Read only the pathfinding region. Never load chunks for a snow check.
                    if (!checked) {
                        bottom = snowFloor(region, new BlockPos(from.x, from.y, from.z));
                        checked = true;
                    }
                    double top = snowFloor(region, new BlockPos(next.x, next.y, next.z));
                    if (!Double.isNaN(bottom) || !Double.isNaN(top)) {
                        if (next.x != from.x && next.z != from.z) continue;
                        double rise = (Double.isNaN(top) ? next.y : top)
                            - (Double.isNaN(bottom) ? from.y : bottom);
                        if (rise > 1.2) continue;
                    }
                }
                out[kept++] = next;
            }
            return kept;
        }
    }

    @Override public void tick() {
        super.tick();
        if (level.isClientSide || !mob.onGround() || mob.isSleeping() || mob.isPassenger()
                || path == null || path.isDone()) return;
        var next = path.getNextNodePos();
        var here = mob.blockPosition();
        int dx = next.getX() - here.getX(), dz = next.getZ() - here.getZ();
        if (Math.abs(dx) + Math.abs(dz) != 1 || next.getY() < mob.getY() + .45
                || !level.hasChunkAt(next)) return;
        double landing = snowFloor(level, next);
        if (Double.isNaN(landing)) {
            if (Double.isNaN(snowFloor(level, here))) return;
            landing = next.getY();
        }
        if (landing - mob.getY() < .55) return;
        // Line up before jumping so the worker clears the inside corner.
        double x = here.getX() + .5, z = here.getZ() + .5;
        double offset = dx == 0 ? x - mob.getX() : z - mob.getZ();
        if (Math.abs(offset) > .12) {
            mob.getMoveControl().setWantedPosition(x, mob.getY(), z, Math.min(.75, speedModifier));
        } else {
            mob.getMoveControl().setWantedPosition(x + dx, landing, z + dz, speedModifier);
        }
    }
}
