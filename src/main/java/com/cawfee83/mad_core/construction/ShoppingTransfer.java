package com.cawfee83.mad_core.construction;

import com.cawfee83.mad_core.MadCore;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import net.neoforged.neoforge.items.wrapper.RangedWrapper;

/** One physical stack per click. Recompute on the server, never trust HUD counts. */
public final class ShoppingTransfer {
    private ShoppingTransfer(){}

    // Multiple Shift-clicks can arrive in one tick, before the highlight clears.
    // Only suppress a repeated request for a row that just became complete.
    private record Recent(int tick,ItemStack paper,ShoppingList.Checklist before){}
    private static final java.util.Map<Player,Recent> recent=
        java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());

    static boolean eligible(Slot slot){
        return slot!=null&&slot.isActive()&&!(slot.container instanceof Inventory)
            &&!(slot.container instanceof CraftingContainer)&&!(slot.container instanceof ResultContainer)
            &&!(slot instanceof ResultSlot)&&slot.hasItem();
    }

    private static RangedWrapper main(Inventory inv){
        return new RangedWrapper(new InvWrapper(inv),0,inv.items.size());
    }

    static int capacity(Player player,ItemStack item,long available,int missing){
        int n=(int)Math.min(available,Math.min(missing,item.getMaxStackSize()));
        if(n<=0)return 0;
        var rest=ItemHandlerHelper.insertItemStacked(main(player.getInventory()),item.copyWithCount(n),true);
        return n-rest.getCount();
    }

    // Negative means pass through. Zero consumes the click without moving anything.
    public static int limit(Player player,ItemStack item,long available){
        var paper=player.getOffhandItem();
        if(!paper.is(MadCore.SHOPPING_LIST.get()))return -1;
        var list=ShoppingList.checklist(player,paper);
        if(list==null)return -1;
        int missing=list.missing(item);
        if(missing<=0){
            var last=recent.get(player);
            return last!=null&&last.tick==player.tickCount&&last.paper==paper
                &&last.before.missing(item)>0?0:-1;
        }
        recent.put(player,new Recent(player.tickCount,paper,list));
        if(player instanceof ServerPlayer sp){
            ShoppingList.refresh(paper,sp.serverLevel());
            var live=ShoppingList.checklist(player,paper);
            if(live==null)return 0;
            missing=Math.min(missing,live.missing(item));
        }
        return capacity(player,item,available,missing);
    }

    public static boolean quickMove(AbstractContainerMenu menu,Player player,int index){
        if(!player.getOffhandItem().is(MadCore.SHOPPING_LIST.get())||menu==player.inventoryMenu
            ||player.containerMenu!=menu||player.isSpectator()||index<0||index>=menu.slots.size())return false;
        var slot=menu.getSlot(index);
        if(!eligible(slot)||!slot.mayPickup(player))return false;
        var item=slot.getItem();
        int n=limit(player,item,item.getCount());
        if(n<0)return false;
        if(n==0)return true;
        // Respect the source's extraction and onTake hooks. Never edit a stack
        // returned by getItem directly (capability slots can return a copy).
        var taken=slot.safeTake(n,Integer.MAX_VALUE,player);
        if(!taken.isEmpty()){
            var rest=ItemHandlerHelper.insertItemStacked(main(player.getInventory()),taken,false);
            // A custom onTake could have filled the space we just simulated.
            if(!rest.isEmpty()&&player instanceof ServerPlayer sp)
                sp.getInventory().placeItemBackInInventory(rest);
        }
        return true;
    }
}
