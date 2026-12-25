package com.cawfee83.mad_core.construction;

import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import com.mojang.blaze3d.systems.RenderSystem;

@EventBusSubscriber(modid="mad_core",value=Dist.CLIENT)
public final class SiteOverlay {
    private static final Map<BlockPos,Survey.Markers> sites=new HashMap<>();
    private static final Set<BlockPos> moving=new HashSet<>();
    public static void preview(BlockPos root,boolean on){
        if(root==null)return;
        if(on)moving.add(root);else moving.remove(root);
    }
    @SubscribeEvent public static void unload(net.neoforged.neoforge.event.level.LevelEvent.Unload e){
        if(e.getLevel() instanceof net.minecraft.client.multiplayer.ClientLevel){sites.clear();moving.clear();}
    }
    static void receive(Survey.Markers packet){
        if(packet.low()==null)sites.remove(packet.root());else sites.put(packet.root(),packet);
    }
    @SubscribeEvent public static void render(RenderLevelStageEvent event){
        if(sites.isEmpty()||event.getStage()!=RenderLevelStageEvent.Stage.AFTER_PARTICLES)return;
        var mc=Minecraft.getInstance();
        if(mc.level==null||mc.player==null)return;
        var pose=event.getPoseStack();
        var eye=event.getCamera().getPosition();
        var buffers=mc.renderBuffers().bufferSource();
        var type=RenderType.lines();
        buffers.endBatch(type);
        pose.pushPose();
        try{
            pose.translate(-eye.x,-eye.y,-eye.z);
            var nearby=sites.values().stream().filter(s->!moving.contains(s.root())
                &&s.root().closerToCenterThan(eye,64)&&mc.level.getBlockEntity(s.root())!=null).toList();
            var fill=RenderType.debugFilledBox();
            var faces=buffers.getBuffer(fill);
            for(var site:nearby)for(var column:site.gaps()){
                var p=column.top();
                LevelRenderer.addChainedFilledBoxVertices(pose,faces,(double)p.getX(),p.getY()+1-column.depth(),p.getZ(),
                    p.getX()+1,p.getY()+1,p.getZ()+1,.02f,.85f,1f,.2f);
            }
            buffers.endBatch(fill);
            var lines=buffers.getBuffer(type);
            for(var site:nearby)for(var column:site.gaps()){
                for(int i=0;i<column.depth();i++)
                    LevelRenderer.renderLineBox(pose,lines,new AABB(column.top().below(i)).deflate(.008),.08f,.94f,1f,.85f);
            }
            buffers.endBatch(type);
            lines=buffers.getBuffer(type);
            for(var site:nearby){
                if(!site.outline())continue;
                var a=site.low();var b=site.high();
                LevelRenderer.renderLineBox(pose,lines,new AABB(a.getX(),a.getY()+.03,a.getZ(),b.getX()+1,a.getY()+.06,b.getZ()+1),1f,.77f,.38f,.55f);
                for(var p:site.blocks())LevelRenderer.renderLineBox(pose,lines,new AABB(p).inflate(.01),1f,.12f,.08f,.9f);
            }
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            buffers.endBatch(type);
        }finally{
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
            pose.popPose();
        }
    }
}
