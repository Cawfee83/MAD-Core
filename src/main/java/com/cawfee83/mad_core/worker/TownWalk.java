package com.cawfee83.mad_core.worker;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.PathfinderMob;

/** A single resident owns this transient route. No tickets or saved destinations. */
public final class TownWalk {
    private BlockPos target;
    private boolean returning;
    private int actor;
    private long next,deadline;
    public boolean active(){return target!=null;}
    public void cancel(PathfinderMob mob){
        if(active()&&mob.getId()==actor)mob.getNavigation().stop();
        target=null;next=0;returning=false;
    }
    public boolean tick(ServerLevel world,PathfinderMob mob,BlockPos home,boolean idle,double speed){
        long now=world.getGameTime();
        if(actor!=mob.getId()){cancel(mob);actor=mob.getId();}
        if(mob.isSleeping()||mob.isPassenger()){cancel(mob);return false;}
        if(!idle&&!returning){
            if(!active())return false;
            mob.getNavigation().stop();
            target=home;returning=true;next=0;deadline=now+300;
        }
        if(returning&&(home.closerToCenterThan(mob.position(),4)||now>=deadline)){
            cancel(mob);return false;
        }
        if(!returning&&active()&&(now>=deadline||target.closerToCenterThan(mob.position(),3)||!world.hasChunkAt(target))){
            cancel(mob);next=now+80+world.random.nextInt(120);return false;
        }
        if(now<next)return active();
        if(!active()){
            target=destination(world,home,mob.blockPosition());
            if(target==null){next=now+160;return false;}
            deadline=now+600;
        }
        next=now+40;
        if(mob.getNavigation().isDone()){
            var path=mob.getNavigation().createPath(target,2);
            if(path==null||!path.canReach()||!mob.getNavigation().moveTo(path,returning?Math.max(1.25,speed*1.5):Math.min(0.85,speed))){
                cancel(mob);next=now+120;return false;
            }
        }
        return true;
    }
    private static BlockPos destination(ServerLevel world,BlockPos home,BlockPos from){
        boolean away=!home.closerThan(from,6);
        if(away&&world.random.nextInt(3)==0)return home;
        BlockPos pick=null;int n=0;
        for(int x=-3;x<=3;x++)for(int z=-3;z<=3;z++){
            var chunk=world.getChunkSource().getChunkNow((home.getX()>>4)+x,(home.getZ()>>4)+z);
            if(chunk==null)continue;
            for(var e:chunk.getBlockEntities().values()){
                var p=e.getBlockPos();
                if(e.isRemoved()||p.equals(home)||!p.closerThan(home,48)||p.closerThan(from,5)||!p.closerThan(from,48))continue;
                var key=BuiltInRegistries.BLOCK.getKey(e.getBlockState().getBlock());
                boolean workplace=e instanceof com.cawfee83.mad_core.inventory.InventoryHome
                    ||key.getNamespace().equals("mad_logistics")&&(key.getPath().equals("warehouse")||key.getPath().equals("warehouse_controller"))
                    ||key.getNamespace().equals("mad_guardians")&&key.getPath().contains("controller");
                if(workplace&&world.random.nextInt(++n)==0)pick=p;
            }
        }
        return pick==null&&away?home:pick;
    }
}
