package com.cawfee83.mad_core;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
interface RsAccess {
    void attach(); void detach(); void invalidate();
    boolean powered(); boolean allowed(Player player);
    java.util.List<net.minecraft.world.level.block.entity.BlockEntity> peers();
    InteractionResult modify(Player player,Runnable action);
    ItemStack extract(ItemStack stack,int count,boolean simulate);
    ItemStack insert(ItemStack stack);
    ItemStack simulateInsert(ItemStack stack);
    int count(ItemStack stack);
    <T> LazyOptional<T> capability(Capability<T> cap,Direction side);
}
