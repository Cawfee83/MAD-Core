package com.cawfee83.mad_core.inventory;

import com.cawfee83.mad_core.MadCore;
import java.lang.ref.WeakReference;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.event.TickEvent;

/** Visual chest service appointments, separate from live inventory transfers.
 * Uses vanilla lid block events, without fake viewers or trapped-chest signals. */
@EventBusSubscriber(modid=MadCore.MOD_ID)
public final class ChestServiceAnimation {
    private ChestServiceAnimation() {}
    public static final int TRANSFER_DELAY=8;
    private static final int OPEN_TICKS=20;
    private record Half(BlockPos pos, WeakReference<ChestBlockEntity> entity) {}
    private record Visit(List<Half> halves,long closesAt) {}
    private static final Map<ServerLevel,Map<BlockPos,Visit>> ACTIVE=new WeakHashMap<>();

    private static Half half(ServerLevel level,BlockPos p) {
        if(!level.hasChunkAt(p)||!(level.getBlockEntity(p) instanceof ChestBlockEntity chest))return null;
        return new Half(p.immutable(),new WeakReference<>(chest));
    }
    private static boolean same(ServerLevel level,Half h) {
        var chest=h.entity().get();
        return chest!=null && !chest.isRemoved() && level.hasChunkAt(h.pos())
            && level.getBlockEntity(h.pos())==chest;
    }
    private static void event(ServerLevel level,Half h,int count) {
        if(same(level,h))level.blockEvent(h.pos(),level.getBlockState(h.pos()).getBlock(),1,count);
    }
    private static void sound(ServerLevel level,BlockPos p,boolean open){
        level.playSound(null,p,open?SoundEvents.CHEST_OPEN:SoundEvents.CHEST_CLOSE,SoundSource.BLOCKS,.5f,.9f+level.random.nextFloat()*.1f);
    }
    /** Called only after a worker has reached its linked storage. */
    public static boolean open(ServerLevel level,BlockPos pos) {
        Half first=half(level,pos);
        if(first==null)return false;
        var state=level.getBlockState(pos);
        if(!(state.getBlock() instanceof ChestBlock))return false;
        List<Half> halves=new ArrayList<>();
        halves.add(first);
        if(state.getValue(ChestBlock.TYPE)!=ChestType.SINGLE){
            BlockPos partner=pos.relative(ChestBlock.getConnectedDirection(state));
            Half second=half(level,partner);
            if(second==null)return false;
            var other=level.getBlockState(partner);
            if(other.getBlock()!=state.getBlock()||other.getValue(ChestBlock.TYPE)==ChestType.SINGLE
                ||other.getValue(ChestBlock.TYPE)==state.getValue(ChestBlock.TYPE)
                ||other.getValue(ChestBlock.FACING)!=state.getValue(ChestBlock.FACING)
                ||!partner.relative(ChestBlock.getConnectedDirection(other)).equals(pos))return false;
            halves.add(second);
            if(state.getValue(ChestBlock.TYPE)==ChestType.RIGHT)Collections.reverse(halves);
        }
        // Vanilla viewers own the lid if a player already has the chest open.
        if(halves.stream().anyMatch(h->ChestBlockEntity.getOpenCount(level,h.pos())>0))return true;
        BlockPos key=halves.get(0).pos();
        Map<BlockPos,Visit> visits=ACTIVE.computeIfAbsent(level,l->new HashMap<>());
        Visit previous=visits.put(key,new Visit(List.copyOf(halves),level.getGameTime()+OPEN_TICKS));
        if(previous==null||previous.halves().stream().anyMatch(h->!same(level,h))){
            halves.forEach(h->event(level,h,1));
            sound(level,key,true);
        }
        return true;
    }
    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if(event.phase != TickEvent.Phase.END)return;
        if(!(event.level instanceof ServerLevel level))return;
        Map<BlockPos,Visit> visits=ACTIVE.get(level);
        if(visits==null)return;
        for(var iterator=visits.entrySet().iterator();iterator.hasNext();){
            var entry=iterator.next();
            Visit visit=entry.getValue();
            if(level.getGameTime()<visit.closesAt())continue;
            boolean playerOpen=visit.halves().stream().anyMatch(h->same(level,h)&&ChestBlockEntity.getOpenCount(level,h.pos())>0);
            if(!playerOpen){
                boolean existing=visit.halves().stream().anyMatch(h->same(level,h));
                visit.halves().forEach(h->event(level,h,0));
                if(existing&&level.hasChunkAt(entry.getKey()))sound(level,entry.getKey(),false);
            }
            iterator.remove();
        }
        if(visits.isEmpty())ACTIVE.remove(level);
    }
}
