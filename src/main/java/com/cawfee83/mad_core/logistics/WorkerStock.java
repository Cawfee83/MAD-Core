package com.cawfee83.mad_core.logistics;

import java.lang.reflect.Method;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntity;

/** One server-side snapshot per workplace. Counts confer no inventory access. */
public final class WorkerStock {
    private static Method lookup(){
        try{
            return Class.forName("com.cawfee83.logistics.WorkerMail").getMethod(
                "warehouseStock",BlockEntity.class,UUID.class,Set.class);
        }catch(ReflectiveOperationException|LinkageError missing){return null;}
    }
    private static final Method READ=lookup();
    private final BlockEntity worker;
    private final Supplier<UUID> owner;
    private final Supplier<Set<BlockPos>> localStorage;
    private UUID cachedOwner;
    private long sampled=Long.MIN_VALUE;
    private Map<Item,Integer> racks=Map.of();

    public WorkerStock(BlockEntity worker,Supplier<UUID> owner,Supplier<Set<BlockPos>> localStorage){
        this.worker=worker;
        this.owner=owner;
        this.localStorage=localStorage;
    }

    @SuppressWarnings("unchecked")
    public int warehouse(Item item,boolean fresh){
        if(READ==null||worker.isRemoved()||!(worker.getLevel() instanceof ServerLevel level))return 0;
        long now=level.getGameTime();
        var id=owner.get();
        if(fresh||sampled==Long.MIN_VALUE||now<sampled||now-sampled>=10||!Objects.equals(id,cachedOwner)){
            cachedOwner=id;
            sampled=now;
            try{
                racks=(Map<Item,Integer>)READ.invoke(null,worker,id,localStorage.get());
            }catch(ReflectiveOperationException|LinkageError unavailable){racks=Map.of();}
        }
        return racks.getOrDefault(item,0);
    }
    public int warehouse(Item item){return warehouse(item,false);}
    public int total(Item item,long onSite){
        return (int)Math.min(Integer.MAX_VALUE,Math.clamp(onSite,0L,(long)Integer.MAX_VALUE)+warehouse(item));
    }
    // Only the portion of a global Keep missing from the racks binds local stock.
    public int localKeep(Item item,int keep){
        return keep<=0?0:Math.max(0,keep-warehouse(item));
    }
}
