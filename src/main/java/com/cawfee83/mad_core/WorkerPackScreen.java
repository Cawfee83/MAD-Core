package com.cawfee83.mad_core;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid=MadCore.MOD_ID,bus=EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class WorkerPackScreen extends CargoScreen<WorkerPack>{
    @SubscribeEvent
    public static void register(RegisterMenuScreensEvent event){
        event.register(WorkerPack.SMALL.get(),WorkerPackScreen::new);
        event.register(WorkerPack.LARGE.get(),WorkerPackScreen::new);
    }
    private WorkerPackScreen(WorkerPack menu,Inventory inv,Component title){super(menu,inv,title);}
    @Override protected String activity(){
        int count=0;
        for(var slot:menu.slots)if(slot.hasItem())count++;
        return count+" / "+menu.slots.size()+" slots used";
    }
}
