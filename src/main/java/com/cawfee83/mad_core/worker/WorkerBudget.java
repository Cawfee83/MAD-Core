package com.cawfee83.mad_core.worker;

import java.util.LinkedHashMap;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

/** Shared admission control for work discovery and route batches.
 * Deferred requests never count as route failures or advance retry timers.
 * Active movement, action progress, cargo commits and safety checks
 * remain outside the budget. No world or entity references in the values. */
public final class WorkerBudget {
    private WorkerBudget(){}
    // Separate low-priority patrol searches from productive routes.
    private static final int PATROLS=2;
    private static final int SCANS=4,ROUTES=3,LURES=24;
    private static final WeakHashMap<ServerLevel,Tick> LEVELS=new WeakHashMap<>();
    static final class Bucket {
        int used;
        // Preserve priority for controllers denied on a preceding tick.
        // Entries expire if the controller no longer requests work.
        final LinkedHashMap<Long,Long> waiting=new LinkedHashMap<>();
        void begin(long now){used=0;waiting.values().removeIf(t->now-t>2||t>now);}
        boolean admit(long key,long now,int limit){
            int remaining=limit-used;
            int ahead=0;
            // Only the first remaining entries can possibly be served.
            // Bound the walk even when hundreds of buildings queue together.
            for(long queued:waiting.keySet()){
                if(queued==key||ahead>=remaining)break;
                ahead++;
            }
            if(remaining<=ahead){
                waiting.put(key,now);return false;
            }
            waiting.remove(key);used++;return true;
        }
    }
    private static final class Tick {
        long time=Long.MIN_VALUE;
        final Bucket scans=new Bucket(),routes=new Bucket(),patrols=new Bucket();
        int lures;
    }
    private static Tick tick(ServerLevel l){
        Tick t=LEVELS.computeIfAbsent(l,ignored->new Tick());
        long now=l.getGameTime();
        if(t.time!=now){t.time=now;t.scans.begin(now);t.routes.begin(now);t.patrols.begin(now);t.lures=0;}
        return t;
    }
    public static boolean patrol(ServerLevel l,int entityId){
        Tick t=tick(l);return t.patrols.admit(entityId,t.time,PATROLS);
    }
    public static boolean scan(ServerLevel l,BlockPos p){Tick t=tick(l);return t.scans.admit(p.asLong(),t.time,SCANS);}
    public static boolean route(ServerLevel l,BlockPos p){Tick t=tick(l);return t.routes.admit(p.asLong(),t.time,ROUTES);}
    public static boolean lure(ServerLevel l){Tick t=tick(l);if(t.lures>=LURES)return false;t.lures++;return true;}
    public static long stagger(BlockPos p,int period){
        return Math.floorMod((long)p.getX()*73428767L+(long)p.getY()*912931L+(long)p.getZ()*19349663L,period);
    }
}
