package com.cawfee83.mad_core.navigation;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

/** The front of the lower post points toward the envelope side of the mailbox. */
public final class MailboxAccess {
    private MailboxAccess() {}
    public enum Step { ROUTE, ALIGNING, READY }

    public static BlockPos front(Level level,BlockPos post){
        if(!level.hasChunkAt(post))return null;
        var state=level.getBlockState(post);
        var facing=BlockStateProperties.HORIZONTAL_FACING;
        if(!state.hasProperty(facing))return null;
        var front=post.relative(state.getValue(facing));
        if(!level.hasChunkAt(front))return null;
        for(int dy=0;dy>=-1;dy--){
            var feet=front.offset(0,dy,0);
            if(!level.getFluidState(feet).isEmpty()||!level.getFluidState(feet.above()).isEmpty())continue;
            var ground=level.getBlockState(feet);
            if(ground.is(Blocks.SNOW)){
                // Navigation targets an integer block. Center on the nearest Y
                // to the actual surface so align() can still reach the envelope.
                var shape=ground.getCollisionShape(level,feet);
                double height=shape.isEmpty()?0:shape.max(Direction.Axis.Y);
                if(!level.getBlockState(feet.above()).getCollisionShape(level,feet.above()).isEmpty())continue;
                if(height>0&&(!level.getFluidState(feet.above(2)).isEmpty()
                    ||!level.getBlockState(feet.above(2)).getCollisionShape(level,feet.above(2)).isEmpty()))continue;
                if(height>0)return height>.5?feet.above():feet;
                // One layer has no collision. Validate the support below it.
            }else if(!ground.getCollisionShape(level,feet).isEmpty()
                ||!level.getBlockState(feet.above()).getCollisionShape(level,feet.above()).isEmpty())continue;
            var floor=level.getBlockState(feet.below()).getCollisionShape(level,feet.below());
            if(!floor.isEmpty()&&floor.max(Direction.Axis.Y)>=.5&&floor.max(Direction.Axis.Y)<=1)return feet;
        }
        return null;
    }
    public static boolean centered(double dx,double dy,double dz){
        return Math.abs(dy)<=.55&&dx*dx+dz*dz<=.24*.24;
    }
    public static float yaw(double dx,double dz){
        return (float)Math.toDegrees(Math.atan2(dz,dx))-90f;
    }
    private static void face(PathfinderMob worker,BlockPos post){
        var slot=Vec3.atCenterOf(post.above());
        float angle=yaw(slot.x-worker.getX(),slot.z-worker.getZ());
        worker.setYRot(angle);
        worker.yBodyRot=angle;
        worker.setYHeadRot(angle);
        worker.getLookControl().setLookAt(slot.x,slot.y,slot.z,60,60);
    }

    /** Recheck during every interaction tick. Only steer inside the front tile. */
    public static Step align(PathfinderMob worker,BlockPos post,BlockPos front,double speed){
        var center=Vec3.atBottomCenterOf(front);
        double dx=center.x-worker.getX(),dy=center.y-worker.getY(),dz=center.z-worker.getZ();
        if(Math.abs(dx)>=.5||Math.abs(dz)>=.5||Math.abs(dy)>.55)return Step.ROUTE;
        worker.getNavigation().stop();
        if(!worker.onGround()||!centered(dx,dy,dz)){
            worker.getMoveControl().setWantedPosition(center.x,worker.getY(),center.z,Math.min(speed,.55));
            return Step.ALIGNING;
        }
        worker.getMoveControl().setWantedPosition(worker.getX(),worker.getY(),worker.getZ(),0);
        face(worker,post);
        return Step.READY;
    }
}
