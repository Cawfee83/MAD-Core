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

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

@Mod(MadCore.MOD_ID)
public final class MadCore {
    public static final String MOD_ID = "mad_core";
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);
    public static final RegistryObject<Item> SPEED_UPGRADE = ITEMS.register("speed_upgrade", () -> new Item(new Item.Properties()));
    public static final DeferredRegister<net.minecraft.world.level.block.Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MOD_ID);
    public static final RegistryObject<net.minecraft.world.level.block.Block> FOUNDATION = BLOCKS.register("corner_foundation", CornerFoundationBlock::new);
    public static final RegistryObject<Item> FOUNDATION_ITEM = ITEMS.register("corner_foundation", () -> new net.minecraft.world.item.BlockItem(FOUNDATION.get(), new Item.Properties()));
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
        DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, MOD_ID);
    public static final RegistryObject<Item> NETWORK_DOWSING_ROD = ITEMS.register("network_dowsing_rod", () -> new NetworkDowsingRodItem(new Item.Properties().stacksTo(1)));
    public static RegistryObject<Block> ENCASED_CABLE;
    public static RegistryObject<Item> ENCASED_CABLE_ITEM;
    public static RegistryObject<BlockEntityType<EncasedCableEntity>> ENCASED_CABLE_BE;
    private static void registerEncasedCable(){
        ENCASED_CABLE=BLOCKS.register("encased_cable", () -> new EncasedCableBlock());
        ENCASED_CABLE_ITEM=ITEMS.register("encased_cable",()->new BlockItem(ENCASED_CABLE.get(),new Item.Properties()));
        ENCASED_CABLE_BE=BLOCK_ENTITIES.register("encased_cable",()->BlockEntityType.Builder.of(EncasedCableEntity::new,ENCASED_CABLE.get()).build(null));
    }
    public MadCore() {
        IEventBus bus = net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext.get().getModEventBus();
        if (net.minecraftforge.fml.ModList.get().isLoaded("refinedstorage")) {
            registerEncasedCable();
            bus.addListener((net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent event) -> event.enqueueWork(RsBridge::register));
        }
        BLOCK_ENTITIES.register(bus);
        ITEMS.register(bus);
        BLOCKS.register(bus);
    }
    public static double workMultiplier(int upgrades) {
        return 1.0 + .5 * Math.max(0, Math.min(4, upgrades));
    }
}
