package com.cawfee83.mad_core.client;

import com.cawfee83.mad_core.MadCore;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraftforge.eventbus.api.EventPriority;
import org.lwjgl.opengl.GL11;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraft.core.Registry;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalDouble;

@EventBusSubscriber(modid=MadCore.MOD_ID,value=Dist.CLIENT)
public final class NetworkDowsingRod {
    private static final int RADIUS=10;
    private static final double RADIUS_SQ=RADIUS*RADIUS;
    private static final int SCAN_INTERVAL=4;
    private static final MultiBufferSource.BufferSource OVERLAY=MultiBufferSource.immediate(new BufferBuilder(4096));
    private record Color(float r,float g,float b){}
    private record Mark(BlockPos pos,Color color,List<AABB> boxes){}
    private static final Color CABLE=new Color(.22F,.92F,1F);
    private static final Color IMPORTER=new Color(.28F,1F,.48F);
    private static final Color EXPORTER=new Color(1F,.55F,.18F);
    private static final Color STORAGE=new Color(.75F,.42F,1F);
    private static final Color DEVICE=new Color(.78F,.86F,1F);
    private static final Color AGRICULTURE=new Color(.55F,1F,.22F);
    private static final Color MINING=new Color(1F,.83F,.22F);
    private static List<Mark> marks=List.of();
    private static ClientLevel world;
    private static int cooldown;
    private NetworkDowsingRod(){}

    private static boolean active(Minecraft mc){
        return mc.level!=null&&mc.player!=null&&mc.screen==null&&mc.player.isUsingItem()&&mc.player.getUsedItemHand()==net.minecraft.world.InteractionHand.MAIN_HAND
            &&mc.player.getUseItem().getItem() instanceof com.cawfee83.mad_core.SurveyRod
            &&mc.player.getMainHandItem().getItem() instanceof com.cawfee83.mad_core.SurveyRod;
    }
    private static void clear(){marks=List.of();world=null;cooldown=0;}
    private static Color color(BlockState state){
        ResourceLocation id=Registry.BLOCK.getKey(state.getBlock());
        if(id==null)return null;
        String p=id.getPath();
        String ns=id.getNamespace();
        if(p.equals("encased_cable")&&(ns.equals(MadCore.MOD_ID)||ns.equals("refinedagriculture")||ns.equals("mad_farming")||ns.equals("mad_mining")))return CABLE;
        if(id.getNamespace().equals("refinedstorage")){
            for (DyeColor dye : DyeColor.values()) {
                String prefix = dye.getName() + "_";
                if (p.startsWith(prefix)) {
                    p = p.substring(prefix.length());
                    break;
                }
            }
            if(p.equals("cable")||p.endsWith("_cable"))return CABLE;
            if(p.equals("importer"))return IMPORTER;
            if(p.equals("exporter"))return EXPORTER;
            if(p.equals("external_storage"))return STORAGE;
            // Recognize other RS devices by registry path, not by network membership.
            if(p.equals("controller")||p.endsWith("_controller")||p.equals("relay")
                ||p.equals("constructor")||p.equals("destructor")||p.equals("interface")
                ||p.equals("fluid_interface")||p.equals("item_interface")||p.equals("disk_interface")||p.equals("disk_drive")||p.equals("network_transmitter")
                ||p.equals("network_receiver")||p.equals("wireless_transmitter")
                ||p.equals("autocrafter")||p.equals("autocrafter_manager")||p.equals("autocrafting_monitor")
                ||p.equals("detector")||p.equals("reader")||p.equals("writer")
                ||p.equals("grid")||p.endsWith("_grid")||p.equals("storage_monitor")
                ||p.equals("security_manager")||p.equals("storage")||p.endsWith("_storage")
                ||p.endsWith("_storage_block"))return DEVICE;
        }
        if(ns.equals("mad_mining")&&p.equals("mining_controller"))return MINING;
        if(ns.equals("refinedagriculture")||ns.equals("mad_farming")){
            return switch(p){
                case "husbandry_controller","husbandry_barn","pigsty","chicken_coop","dairy_barn",
                     "farmstead","forestry_lodge","fishing_lodge","agriculture_terminal" -> AGRICULTURE;
                default -> null;
            };
        }
        return null;
    }
    @SubscribeEvent public static void tick(ClientTickEvent event){if(event.phase!=net.minecraftforge.event.TickEvent.Phase.END)return;
        Minecraft mc=Minecraft.getInstance();
        if(!active(mc)){clear();return;}
        if(world!=mc.level){clear();world=mc.level;}
        if(cooldown>0){cooldown--;return;}
        cooldown=SCAN_INTERVAL-1;
        Vec3 origin=mc.player.position();
        BlockPos center=mc.player.blockPosition();
        List<Mark> found=new ArrayList<>();
        for(BlockPos p:BlockPos.betweenClosed(center.offset(-RADIUS,-RADIUS,-RADIUS),center.offset(RADIUS,RADIUS,RADIUS))){
            if(origin.distanceToSqr(Vec3.atCenterOf(p))>RADIUS_SQ||!mc.level.hasChunkAt(p))continue;
            BlockState state=mc.level.getBlockState(p);
            if(state.isAir())continue;
            Color c=color(state);
            if(c==null)continue;
            BlockPos pos=p.immutable();
            VoxelShape shape=state.getShape(mc.level,pos);
            List<AABB> boxes=shape.isEmpty()?List.of(new AABB(pos)):shape.toAabbs().stream()
                .map(b->b.move(pos.getX(),pos.getY(),pos.getZ())).toList();
            found.add(new Mark(pos,c,boxes));
        }
        marks=List.copyOf(found);
    }
    private abstract static class RodLines extends RenderType {
        private RodLines(){super("mad_core_rod_unused",DefaultVertexFormat.POSITION_COLOR_NORMAL,VertexFormat.Mode.LINES,256,false,false,()->{},()->{});}
        private static final RenderType TYPE=create("mad_core_dowsing_rod",DefaultVertexFormat.POSITION_COLOR_NORMAL,VertexFormat.Mode.LINES,256,false,true,
            CompositeState.builder().setShaderState(RENDERTYPE_LINES_SHADER)
                .setLineState(new LineStateShard(OptionalDouble.of(2.0)))
                .setTransparencyState(TRANSLUCENT_TRANSPARENCY).setDepthTestState(NO_DEPTH_TEST)
                .setCullState(NO_CULL).setWriteMaskState(COLOR_WRITE).createCompositeState(false));
    }
    private static boolean visible(Minecraft mc,Mark m){
        return mc.player.distanceToSqr(Vec3.atCenterOf(m.pos()))<=RADIUS_SQ&&mc.level.hasChunkAt(m.pos())
            &&m.color().equals(color(mc.level.getBlockState(m.pos())));
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void render(RenderLevelStageEvent event){
        if(event.getStage()!=RenderLevelStageEvent.Stage.AFTER_PARTICLES)return;
        Minecraft mc=Minecraft.getInstance();
        if(!active(mc)||world!=mc.level||marks.isEmpty())return;
        PoseStack pose=event.getPoseStack();
        Vec3 camera=event.getCamera().getPosition();
        var buffers=OVERLAY;
        pose.pushPose();
        try{
            // AFTER_LEVEL fires after the world renderer restores the model-view matrix.

            pose.translate(-camera.x,-camera.y,-camera.z);
            var out=buffers.getBuffer(RodLines.TYPE);
            for(Mark m:marks){
                if(!visible(mc,m))continue;
                Color c=m.color();
                for(AABB b:m.boxes())LevelRenderer.renderLineBox(pose,out,b.inflate(.012),c.r(),c.g(),c.b(),.95F);
            }
        }finally{
            pose.popPose();
            // Flush only our own vertices, after world rendering. NO_DEPTH_TEST
            // alone can inherit a previously enabled depth test on this version.
            boolean depthEnabled=GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
            boolean depthWrite=GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK);
            try{
                RenderSystem.disableDepthTest();
                RenderSystem.depthMask(false);
                buffers.endBatch(RodLines.TYPE);
            }finally{
                RenderSystem.depthMask(depthWrite);
                if(depthEnabled)RenderSystem.enableDepthTest();else RenderSystem.disableDepthTest();
            }
        }
    }
    @SubscribeEvent public static void hud(RenderGuiEvent.Post event){
        Minecraft mc=Minecraft.getInstance();
        if(!active(mc)||world!=mc.level||mc.options.hideGui)return;
        Mark nearest=null;
        double best=Double.POSITIVE_INFINITY;
        int count=0;
        for(Mark m:marks){
            if(!visible(mc,m))continue;
            count++;
            if(!m.color().equals(CABLE))continue;
            double dist=mc.player.distanceToSqr(Vec3.atCenterOf(m.pos()));
            if(dist<best){best=dist;nearest=m;}
        }
        String label;
        if(nearest==null)label=count==0?"No network blocks within "+RADIUS+" blocks":count+" network blocks nearby | No cable";
        else {
            int dy=nearest.pos().getY()-mc.player.blockPosition().getY();
            String depth=dy==0?"same level":Math.abs(dy)+(Math.abs(dy)==1?" block ":" blocks ")+(dy<0?"below":"above");
            label="Nearest cable: "+String.format(java.util.Locale.ROOT,"%.1f",Math.sqrt(best))+" blocks | "+depth;
        }
        int cx=mc.getWindow().getGuiScaledWidth()/2,y=mc.getWindow().getGuiScaledHeight()-67;
        int w=mc.font.width(label);
        PoseStack gui=event.getPoseStack();
        net.minecraft.client.gui.GuiComponent.fill(gui,cx-w/2-5,y-3,cx+w/2+5,y+11,0xb0182328);
        mc.font.drawShadow(gui,label,cx-w/2,y,0xffa2ebf2);
    }
}
