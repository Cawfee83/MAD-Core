package com.cawfee83.mad_core.worker;

import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/** One handle per worker task. Renew on each server tick. Never persist a disabled mob. */
public final class WorkerCarry {
    private record Grip(UUID owner,long until) {}
    private static final WeakHashMap<Mob,Grip> held=new WeakHashMap<>();
    private Mob cargo;
    private Grip grip;
    private long start;

    private static boolean free(Mob mob){
        return mob.isAlive()&&!mob.isPassenger()&&!mob.isVehicle()&&!mob.isLeashed();
    }

    public static void beforeTick(EntityTickEvent.Pre event){
        if(!(event.getEntity() instanceof Mob mob)||!(mob.level() instanceof ServerLevel level)||held.isEmpty())return;
        Grip g=held.get(mob);
        if(g==null)return;
        if(g.until>=level.getGameTime()&&free(mob)&&level.getEntity(g.owner) instanceof Mob worker
            &&worker.isAlive()&&worker.distanceToSqr(mob)<6.25)event.setCanceled(true);
        else held.remove(mob);
    }

    public long started(){return start;}
    public void release(){
        if(cargo!=null&&held.get(cargo)==grip)held.remove(cargo);
        cargo=null;
        grip=null;
    }

    public boolean hold(ServerLevel level,Mob worker,Mob target,double reach,double height){
        long now=level.getGameTime();
        if(cargo!=null&&(target!=cargo||held.get(cargo)!=grip||!grip.owner.equals(worker.getUUID())||now>grip.until))release();
        if(worker==target||worker.level()!=level||target.level()!=level||!worker.isAlive()||!free(target)
            ||worker.distanceToSqr(target)>(cargo==null?2.56:6.25)
            ||cargo==null&&(held.containsKey(target)||!worker.hasLineOfSight(target))){
            release();
            return false;
        }
        if(cargo==null){
            start=now;
            target.getNavigation().stop();
        }
        double angle=Math.toRadians(worker.yBodyRot);
        Vec3 center=worker.position().add(0,height,0);
        Vec3 pos=center.add(-Math.sin(angle)*reach,0,Math.cos(angle)*reach);
        if(blocked(level,target,pos)){
            pos=center;
            if(blocked(level,target,pos)){release();return false;}
        }
        cargo=target;
        grip=new Grip(worker.getUUID(),now+2);
        held.put(target,grip);
        target.setDeltaMovement(Vec3.ZERO);
        target.fallDistance=0;
        target.setPos(pos.x,pos.y,pos.z);
        target.setYRot(worker.yBodyRot);
        target.yBodyRot=worker.yBodyRot;
        target.setYHeadRot(worker.yBodyRot);
        return true;
    }

    private static boolean blocked(ServerLevel level,Mob mob,Vec3 pos){
        return level.getBlockCollisions(mob,mob.getBoundingBox().move(pos.subtract(mob.position()))).iterator().hasNext();
    }

    public static float burst(float age,int delay,int period,int duration){
        if(age<delay||period<=0||duration<=0)return 0;
        float t=(age-delay)%period;
        return t>=duration?0:(float)Math.sin(Math.PI*t/duration);
    }
}
