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

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

@Mod(MadCore.MOD_ID)
public final class MadCore {
    public static final String MOD_ID = "mad_core";
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, MOD_ID);
    public static final DeferredHolder<Item,Item> SHOPPING_LIST=ITEMS.register("shopping_list",com.cawfee83.mad_core.construction.ShoppingList::new);
    public static final DeferredHolder<Item, Item> SPEED_UPGRADE = ITEMS.register("speed_upgrade", () -> new Item(new Item.Properties()));
    public static final DeferredRegister<net.minecraft.world.level.block.Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, MOD_ID);
    public static final DeferredHolder<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.Block> FOUNDATION = BLOCKS.register("corner_foundation", CornerFoundationBlock::new);
    public static final DeferredHolder<Item, Item> FOUNDATION_ITEM = ITEMS.register("corner_foundation", () -> new net.minecraft.world.item.BlockItem(FOUNDATION.get(), new Item.Properties()));
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
        DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MOD_ID);
    public static final DeferredHolder<Item, Item> NETWORK_DOWSING_ROD = ITEMS.register("network_dowsing_rod", () -> new NetworkDowsingRodItem(new Item.Properties().stacksTo(1)));
    public static DeferredHolder<Block, Block> ENCASED_CABLE;
    public static DeferredHolder<Item, Item> ENCASED_CABLE_ITEM;
    public static DeferredHolder<BlockEntityType<?>, BlockEntityType<EncasedCableEntity>> ENCASED_CABLE_BE;
    private static void registerEncasedCable(){
        ENCASED_CABLE=BLOCKS.register("encased_cable", () -> new EncasedCableBlock());
        ENCASED_CABLE_ITEM=ITEMS.register("encased_cable",()->new BlockItem(ENCASED_CABLE.get(),new Item.Properties()));
        ENCASED_CABLE_BE=BLOCK_ENTITIES.register("encased_cable",()->BlockEntityType.Builder.of(EncasedCableEntity::new,ENCASED_CABLE.get()).build(null));
    }
    public MadCore(IEventBus bus) {
        com.cawfee83.mad_core.construction.Survey.init(bus);
        com.cawfee83.mad_core.audio.WorkerAudio.register(bus);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(ItemHints::append);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(WorkerLadderSounds::afterTick);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(com.cawfee83.mad_core.worker.WorkerCarry::beforeTick);
        MadRecipeBook.register();
        if (net.neoforged.fml.ModList.get().isLoaded("refinedstorage")) {
            registerEncasedCable();
            bus.addListener(RsBridge::registerCapabilities);
        }
        BLOCK_ENTITIES.register(bus);
        WorkerPack.MENUS.register(bus);
        ITEMS.register(bus);
        BLOCKS.register(bus);
    }
    public static double workMultiplier(int upgrades) {
        return 1.0 + .5 * Math.max(0, Math.min(4, upgrades));
    }
}
