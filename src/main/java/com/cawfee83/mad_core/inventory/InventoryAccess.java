package com.cawfee83.mad_core.inventory;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;

/** Low-level server inventory access. Callers must establish ownership and logical inventory identity. */
public final class InventoryAccess {
    private InventoryAccess() {}

    /** Resolve live, unsided capability without loading a chunk. Do not retain across ticks. */
    public static Optional<IItemHandler> resolve(ServerLevel level, BlockPos pos) {
        if (!level.hasChunkAt(pos)) return Optional.empty();
        var entity = level.getBlockEntity(pos);
        return entity == null ? Optional.empty() : entity.getCapability(ForgeCapabilities.ITEM_HANDLER).resolve();
    }

    /** Returns the unaccepted remainder; never modifies the caller's input stack. */
    public static ItemStack insert(IItemHandler handler, ItemStack stack, boolean simulate) {
        return ItemHandlerHelper.insertItemStacked(handler, stack.copy(), simulate);
    }
}
