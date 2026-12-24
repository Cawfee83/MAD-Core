package com.cawfee83.mad_core.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.client.ParticleStatus;
import net.minecraft.world.phys.Vec3;

/** Client-only ambient effects. Call from a visible renderer, never from a server ticker.
 * A timer belongs to a visible source, not to individual nozzles. */
public final class WorkerParticles {
    private WorkerParticles(){}
    private static final Budget GLOBAL=new Budget();
    static final class Budget {
        long tick=Long.MIN_VALUE;
        int spent;
        boolean take(long now,int limit){
            if(now!=tick){tick=now;spent=0;}
            if(spent>=limit)return false;
            spent++;
            return true;
        }
    }
    public static final class Source {
        private long next=Long.MIN_VALUE;
        public boolean due(ClientLevel level,int interval){
            long now=level.getGameTime();
            if(now<next&&next-now<=Math.max(1,interval))return false;
            next=now+Math.max(1,interval);
            var mc=Minecraft.getInstance();
            return level==mc.level&&!mc.isPaused()&&mc.options.particles().get()!=ParticleStatus.MINIMAL;
        }
    }
    public static boolean emit(ClientLevel level,ParticleOptions type,Vec3 at,Vec3 velocity,double range){
        var mc=Minecraft.getInstance();
        if(level!=mc.level||mc.isPaused())return false;
        var setting=mc.options.particles().get();
        if(setting==ParticleStatus.MINIMAL)return false;
        var camera=mc.gameRenderer.getMainCamera();
        Vec3 delta=at.subtract(camera.getPosition());
        if(delta.lengthSqr()>range*range||!level.hasChunkAt(BlockPos.containing(at)))return false;
        var look=camera.getLookVector();
        double depth=delta.x*look.x()+delta.y*look.y()+delta.z*look.z();
        if(depth<=0)return false;
        // Clip against the configured view at the actual window aspect ratio.
        var up=camera.getUpVector();
        var left=camera.getLeftVector();
        double vertical=depth*Math.tan(Math.toRadians(mc.options.fov().get()*.5));
        double horizontal=vertical*mc.getWindow().getWidth()/Math.max(1,mc.getWindow().getHeight());
        if(Math.abs(delta.x*up.x()+delta.y*up.y()+delta.z*up.z())>vertical
            ||Math.abs(delta.x*left.x()+delta.y*left.y()+delta.z*left.z())>horizontal)return false;
        if(!GLOBAL.take(level.getGameTime(),setting==ParticleStatus.DECREASED?1:3))return false;
        level.addParticle(type,at.x,at.y,at.z,velocity.x,velocity.y,velocity.z);
        return true;
    }
}
