package com.cawfee83.mad_core;

import java.util.List;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

interface RsAccess {
    void attach();
    void detach();
    void invalidate();
    void tick();
    boolean powered();
    boolean allowed(Player player);
    List<BlockEntity> peers();
    InteractionResult modify(Player player, Runnable action);
    ItemStack extract(ItemStack stack, int count, boolean simulate);
    ItemStack insert(ItemStack stack);
    ItemStack simulateInsert(ItemStack stack);
    int count(ItemStack stack);
}
