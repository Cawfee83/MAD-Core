package com.cawfee83.mad_core;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

final class WorkerLadderSounds {
    // One step at the middle of each rung block in either direction.
    static boolean crossed(double from,double to){
        double dy=Math.abs(to-from);
        return dy>.001 && dy<=.5 && Math.floor(from+.5)!=Math.floor(to+.5);
    }

    static void afterTick(EntityTickEvent.Post event){
        if(!(event.getEntity() instanceof PathfinderMob worker) || !worker.level().isClientSide
                || !worker.isSilent() || worker.isPassenger() || worker.tickCount<2
                || !crossed(worker.yo,worker.getY()))return;
        // Audible workers already get vanilla steps. Keep optional modules independent.
        var id=BuiltInRegistries.ENTITY_TYPE.getKey(worker.getType());
        boolean mad=switch(id.getNamespace()){
            case "mad_farming" -> id.getPath().equals("farmhand") || id.getPath().equals("fisherman");
            case "mad_mining" -> id.getPath().equals("miner");
            case "mad_logistics" -> id.getPath().equals("courier");
            default -> false;
        };
        var level=worker.level();
        if(mad && level.getBlockState(worker.blockPosition()).is(Blocks.LADDER))
            level.playLocalSound(worker.getX(),worker.getY(),worker.getZ(),SoundEvents.LADDER_STEP,
                SoundSource.NEUTRAL,.16f,worker.getY()>worker.yo?1.04f:.96f,false);
    }
}
