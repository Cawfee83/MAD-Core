package com.cawfee83.mad_core;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(MadCore.MOD_ID)
public final class MadCore {
    public static final String MOD_ID = "mad_core";
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, MOD_ID);
    public static final DeferredHolder<Item, Item> SPEED_UPGRADE = ITEMS.register("speed_upgrade", () -> new Item(new Item.Properties()));
    public static final DeferredRegister<net.minecraft.world.level.block.Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, MOD_ID);
    public static final DeferredHolder<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.Block> FOUNDATION = BLOCKS.register("corner_foundation", CornerFoundationBlock::new);
    public static final DeferredHolder<Item, Item> FOUNDATION_ITEM = ITEMS.register("corner_foundation", () -> new net.minecraft.world.item.BlockItem(FOUNDATION.get(), new Item.Properties()));
    public MadCore(IEventBus bus) {
        ITEMS.register(bus);
        BLOCKS.register(bus);
    }
    public static double workMultiplier(int upgrades) {
        return 1.0 + .5 * Math.max(0, Math.min(4, upgrades));
    }
}
