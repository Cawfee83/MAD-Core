package com.cawfee83.mad_core;

import java.util.function.BooleanSupplier;
import java.util.function.IntFunction;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Server-owned, live copies only. No player inventory or editable slots. */
public final class WorkerPack extends AbstractContainerMenu {
    static final DeferredRegister<MenuType<?>> MENUS=DeferredRegister.create(Registries.MENU,MadCore.MOD_ID);
    static final Supplier<MenuType<WorkerPack>> SMALL=register("worker_pack",9);
    static final Supplier<MenuType<WorkerPack>> LARGE=register("large_worker_pack",27);
    private static Supplier<MenuType<WorkerPack>> register(String name,int size){
        return MENUS.register(name,()->IMenuTypeExtension.<WorkerPack>create(
            (id,inv,buf)->new WorkerPack(id,size,()->true,null)));
    }
    private final BooleanSupplier valid;
    private final IntFunction<ItemStack> source;
    private final SimpleContainer view;

    public static void open(Player player,BooleanSupplier valid,String title,int size,IntFunction<ItemStack> source){
        if(!valid.getAsBoolean()||(size!=9&&size!=27))return;
        player.openMenu(new SimpleMenuProvider((id,inv,p)->new WorkerPack(id,size,valid,source),
            Component.literal(title.replace(" Inventory",""))));
    }
    private WorkerPack(int id,int size,BooleanSupplier valid,IntFunction<ItemStack> source){
        super((size==27?LARGE:SMALL).get(),id);
        this.valid=valid;
        this.source=source;
        view=new SimpleContainer(size);
        for(int i=0;i<size;i++)addSlot(new Slot(view,i,18+24*(i%9),48+24*(i/9)){
            @Override public boolean mayPickup(Player p){return false;}
            @Override public boolean mayPlace(ItemStack stack){return false;}
        });
        refresh();
    }
    private void refresh(){
        if(source==null||!valid.getAsBoolean())return;
        for(int i=0;i<view.getContainerSize();i++){
            var item=source.apply(i);
            if(!ItemStack.matches(view.getItem(i),item))view.setItem(i,item.copy());
        }
    }
    @Override public boolean stillValid(Player player){return valid.getAsBoolean();}
    @Override public void broadcastChanges(){refresh();super.broadcastChanges();}
    @Override public void clicked(int slot,int button,ClickType type,Player player){}
    @Override public ItemStack quickMoveStack(Player player,int slot){return ItemStack.EMPTY;}
}
