package com.cawfee83.mad_core;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

@Mod(MadCore.MOD_ID)
public final class MadCore {
    public static final String MOD_ID = "mad_core";
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);
    public static final RegistryObject<Item> SPEED_UPGRADE = ITEMS.register("speed_upgrade", () -> new Item(new Item.Properties()));
    public static final DeferredRegister<net.minecraft.world.level.block.Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MOD_ID);
    public static final RegistryObject<net.minecraft.world.level.block.Block> FOUNDATION = BLOCKS.register("corner_foundation", CornerFoundationBlock::new);
    public static final RegistryObject<Item> FOUNDATION_ITEM = ITEMS.register("corner_foundation", () -> new net.minecraft.world.item.BlockItem(FOUNDATION.get(), new Item.Properties()));
    public MadCore() {
        IEventBus bus = net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(bus);
        BLOCKS.register(bus);
    }
    public static double workMultiplier(int upgrades) {
        return 1.0 + .5 * Math.max(0, Math.min(4, upgrades));
    }
}
