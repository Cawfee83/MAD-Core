package com.cawfee83.mad_core.worker;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.PathfinderMob;

/** A single resident owns this transient route. No tickets or saved destinations. */
public final class TownWalk {
    public static final double PACE=.68;
    public static int pauseTicks(RandomSource random){return 200+random.nextInt(401);}
    private BlockPos target,look;
    private boolean returning;
    private int actor;
    private long next,deadline,pauseUntil,nextLook;
    public boolean active(){return target!=null;}
    public void cancel(PathfinderMob mob){
        if(active()&&mob.getId()==actor)mob.getNavigation().stop();
        target=look=null;next=pauseUntil=nextLook=0;returning=false;
    }
    private void stop(PathfinderMob mob,long now){
        cancel(mob);next=now+80;
    }
    public boolean tick(ServerLevel world,PathfinderMob mob,BlockPos home,boolean idle,double speed){
        long now=world.getGameTime();
        if(actor!=mob.getId()){cancel(mob);actor=mob.getId();}
        if(mob.isSleeping()||mob.isPassenger()){cancel(mob);return false;}
        var nav=mob.getNavigation();
        if(!idle&&!returning){
            if(!active())return false;
            nav.stop();pauseUntil=0;
            target=home;returning=true;next=0;deadline=now+300;
        }
        if(active()&&(!world.hasChunkAt(target)||now>=deadline&&pauseUntil==0)){
            stop(mob,now);return false;
        }
        if(returning&&home.closerToCenterThan(mob.position(),4)){
            cancel(mob);return false;
        }
        double pace=returning?Math.max(1.25,speed*1.5):PACE;
        // Some professions write upgraded work speed every tick, even between jobs.
        if(active())nav.setSpeedModifier(pace);
        if(active()&&!returning&&(pauseUntil!=0||target.closerToCenterThan(mob.position(),1.45))){
            if(pauseUntil==0){
                nav.stop();pauseUntil=now+pauseTicks(world.random);
            }
            if(now>=pauseUntil){cancel(mob);return false;}
            if(now>=nextLook){
                nextLook=now+40+world.random.nextInt(41);
                look=target.offset(world.random.nextInt(11)-5,1,world.random.nextInt(11)-5);
            }
            mob.getLookControl().setLookAt(look.getX()+.5,look.getY()+.5,look.getZ()+.5,15,15);
            return true;
        }
        if(now<next)return active();
        if(!active()){
            var center=destination(world,home,mob.blockPosition());
            target=center==null?null:outside(world,center);
            if(target==null){next=now+100;return false;}
            nav.stop();deadline=now+800;
        }
        next=now+40;
        if(nav.isDone()){
            var path=nav.createPath(target,returning?2:0);
            if(path==null||!path.canReach()||(!returning&&!leisureRoute(path,mob.blockPosition(),target))
                    ||!nav.moveTo(path,pace)){
                stop(mob,now);return false;
            }
        }
        return true;
    }
    public static boolean leisureRoute(Path path,BlockPos from,BlockPos to){
        int ceiling=Math.max(from.getY(),to.getY())+2;
        for(int i=0;i<path.getNodeCount();i++)if(path.getNodePos(i).getY()>ceiling)return false;
        return true;
    }
    public static boolean outdoorStop(ServerLevel level,BlockPos center,BlockPos p){
        if(!level.isPositionEntityTicking(p)||!level.getWorldBorder().isWithinBounds(p)
            ||p.getY()>center.getY()+1||p.getY()<center.getY()-5
            ||!level.canSeeSky(p)||!level.getFluidState(p).isEmpty()
            ||!level.getBlockState(p).isAir()||!level.getBlockState(p.above()).isAir())return false;
        var floor=level.getBlockState(p.below());
        if(floor.is(Blocks.DIRT_PATH))return true;
        return floor.isFaceSturdy(level,p.below(),Direction.UP)&&!floor.is(BlockTags.LEAVES)
            &&!floor.is(BlockTags.SLABS)&&!floor.is(BlockTags.STAIRS)&&!floor.is(Blocks.MAGMA_BLOCK)
            &&!floor.is(Blocks.CACTUS)&&!floor.is(Blocks.CAMPFIRE)&&!floor.is(Blocks.SOUL_CAMPFIRE)
            &&!level.getBlockState(p.below(2)).isAir()&&!level.getBlockState(p.below(3)).isAir();
    }
    private static BlockPos outside(ServerLevel world,BlockPos center){
        BlockPos fallback=null;
        for(int i=0;i<24;i++){
            int x=world.random.nextInt(21)-10,z=world.random.nextInt(21)-10;
            if(x*x+z*z<16)continue;
            var column=center.offset(x,0,z);
            if(!world.hasChunkAt(column))continue;
            var p=world.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,column);
            if(!outdoorStop(world,center,p))continue;
            if(world.getBlockState(p.below()).is(Blocks.DIRT_PATH))return p;
            fallback=p;
        }
        return fallback;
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
