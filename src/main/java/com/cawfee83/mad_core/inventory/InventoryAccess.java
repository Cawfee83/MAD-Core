package com.cawfee83.mad_core.inventory;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/** Low-level server inventory access. Callers must establish ownership and logical inventory identity. */
public final class InventoryAccess {
    private InventoryAccess() {}

    /** Resolve live, unsided capability without loading a chunk. Do not retain across ticks. */
    public static Optional<IItemHandler> resolve(ServerLevel level, BlockPos pos) {
        if (!level.hasChunkAt(pos)) return Optional.empty();
        return Optional.ofNullable(level.getCapability(Capabilities.ItemHandler.BLOCK, pos, null));
    }

    /** Returns the unaccepted remainder; never modifies the caller's input stack. */
    public static ItemStack insert(IItemHandler handler, ItemStack stack, boolean simulate) {
        return ItemHandlerHelper.insertItemStacked(handler, stack.copy(), simulate);
    }
}
