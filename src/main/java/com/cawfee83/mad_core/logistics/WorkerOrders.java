package com.cawfee83.mad_core.logistics;

import java.util.Map;
import java.util.Objects;
import java.util.function.ToIntFunction;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Optional server-side bridge. No world, controller or inventory references are retained. */
public final class WorkerOrders {
    private WorkerOrders(){}
    @FunctionalInterface
    public interface Reviewer {
        void review(BlockEntity worker,String key,ToIntFunction<Item> deficit,ToIntFunction<Item> keep);
    }
    private static volatile Reviewer reviewer;
    public static void install(Reviewer provider){reviewer=Objects.requireNonNull(provider);}

    /**
     * Submit a complete snapshot by primary item on change and during normal worker polls.
     * Omitted lines are resolved. Include local and carried goods, excluding inbox and transit.
     * Skip the call when stock is unknown. Returns false when Logistics is absent or too old.
     */
    public static boolean review(BlockEntity worker,String key,Map<Item,Integer> deficits){
        return review(worker,key,item->deficits.getOrDefault(item,0),null);
    }
    public static boolean cancel(BlockEntity worker,String key){return review(worker,key,Map.of());}

    /** Weighted orders supply points per row and outstanding Keep in physical units per option. */
    public static boolean review(BlockEntity worker,String key,ToIntFunction<Item> deficit,ToIntFunction<Item> keep){
        Reviewer active=reviewer;
        if(active==null||key==null||key.isBlank())return false;
        active.review(worker,key,deficit,keep);
        return true;
    }
}
