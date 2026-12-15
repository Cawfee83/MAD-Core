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
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = TABS.register(MOD_ID, () ->
        CreativeModeTab.builder().title(Component.translatable("itemGroup.mad_core"))
            .icon(() -> new ItemStack(SPEED_UPGRADE.get()))
            .displayItems((parameters, output) -> output.accept(SPEED_UPGRADE.get())).build());
    public MadCore(IEventBus bus) {
        ITEMS.register(bus);
        TABS.register(bus);
    }
    public static double workMultiplier(int upgrades) {
        return 1.0 + .5 * Math.max(0, Math.min(4, upgrades));
    }
}
