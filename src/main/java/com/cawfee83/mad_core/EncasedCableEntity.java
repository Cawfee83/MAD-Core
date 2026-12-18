package com.cawfee83.mad_core;

import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Passive RS network member. */
public final class EncasedCableEntity extends BlockEntity {
    private RsAccess rs;
    private boolean detached,refresh=true;
    public EncasedCableEntity(BlockPos p,BlockState s){super(MadCore.ENCASED_CABLE_BE.get(),p,s);}
    RsAccess rs(){if(rs==null&&level!=null&&!detached)rs=RsBridge.create(this);return rs;}
    @Override public void onLoad(){super.onLoad();detached=false;refresh=true;if(rs()!=null)rs.attach();}
    void refreshConnections(){refresh=true;}
    void tick(){
        if(!(level instanceof ServerLevel l)||detached||rs()==null)return;
        rs.tick();
        long now=l.getGameTime(),offset=worldPosition.asLong()^(worldPosition.asLong()>>>32);
        boolean checkShape=refresh||Math.floorMod(now+offset,40L)==0;
        boolean checkPower=checkShape||Math.floorMod(now+offset,10L)==0;
        if(!checkPower)return;
        BlockState old=getBlockState(),next=old;
        if(checkShape){refresh=false;next=EncasedCableBlock.connected(next,l,worldPosition);}
        next=next.setValue(EncasedCableBlock.POWERED,rs.powered());
        if(next!=old)l.setBlock(worldPosition,next,2);
    }
    void detach(){
        if(detached)return;
        detached=true; // Prevent graph invalidation from recreating a removed node.
        if(rs!=null)rs.detach();
    }
    @Override public void setRemoved(){
        super.setRemoved();
        detach();
    }
}
