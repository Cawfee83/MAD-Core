package com.cawfee83.mad_core.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/** Hand-built heads, baked once per renderer. Parent owns pose and headgear. */
public final class WorkerPortrait {
    private static final ResourceLocation ATLAS=ResourceLocation.fromNamespaceAndPath("mad_core","textures/entity/worker_portraits.png");
    public enum Look { FARMER, FORESTER, ANGLER, KEEPER, RANCHER, SWINE, COMPOSTER, SHEPHERD, MINER, PIP, HAZEL, JASPER, CLOVER }
    private final ModelPart[] parts=new ModelPart[21];

    public WorkerPortrait(Look... looks){
        for(Look look:looks){
            int id=look.ordinal();
            int count=id<9?1:3;
            for(int frame=0;frame<count;frame++){
                int index=id<9?id:9+(id-9)*3+frame;
                var mesh=new MeshDefinition();
                int h=id==8?7:id<9?8:9;
                var cubes=CubeListBuilder.create().texOffs(index%4*32,index/4*18)
                    .addBox(-4,id==8?-5:-h,-4,8,h,8);
                details(cubes,look);
                mesh.getRoot().addOrReplaceChild("portrait",cubes,PartPose.ZERO);
                parts[index]=LayerDefinition.create(mesh,256,256).bakeRoot().getChild("portrait");
            }
        }
    }
    public void draw(Look look,int frame,PoseStack pose,MultiBufferSource out,int light){
        int id=look.ordinal();
        parts[id<9?id:9+(id-9)*3+frame].render(pose,out.getBuffer(RenderType.entityCutoutNoCull(ATLAS)),light,OverlayTexture.NO_OVERLAY);
    }
    private static void box(CubeListBuilder b,int swatch,float x,float y,float z,float w,float h,float d){
        b.texOffs(swatch%4*64,112+swatch/4*16).addBox(x,y,z,w,h,d);
    }
    private static void braid(CubeListBuilder b,int hair,int tie,int side,float y,float z,int length){
        float x=side*3.88f;
        for(int i=0;i<length;i++){
            float offset=(i%2==0?.16f:-.16f)*side;
            box(b,hair,x-1+offset,y+i*1.32f,z,2,1.65f,2);
        }
        float end=y+length*1.32f;
        box(b,tie,x-1.06f,end,z-.08f,2.12f,.87f,2.16f);
        box(b,hair,x-.75f,end+.87f,z+.18f,1.5f,1.25f,1.6f);
    }
    private static void details(CubeListBuilder b,Look look){
        int hair=look.ordinal(),trim=hair+13;
        switch(look){
            case FARMER -> {
                braid(b,hair,trim,1,-5,-2.9f,6);
                box(b,hair,-4.3f,-6,-3.8f,1,4,3);
                box(b,26,3.2f,-6.3f,-4.21f,.8f,1.7f,.55f);
            }
            case FORESTER -> {
                // Lumberjack toque, folded cuff, two low plaits.
                box(b,trim,-4.35f,-9,-4.35f,8.7f,3,8.7f);
                box(b,35,-4.55f,-7.25f,-4.55f,9.1f,1.25f,9.1f);
                box(b,27,-3.3f,-7.1f,-4.65f,1.6f,.9f,.25f);
                for(int side:new int[]{-1,1})braid(b,hair,trim,side,-5.9f,-1,5);
            }
            case ANGLER -> {
                box(b,hair,-3,-6,3.5f,6,5,2.5f);
                box(b,trim,-2.4f,-5,5,4.8f,3,1.5f);
                box(b,hair,-2,-5.6f,6,4,4,2.6f);
                for(int x:new int[]{-4,3})box(b,hair,x-.13f,-6.7f,-3.65f,1.26f,4.4f,2);
                box(b,26,-4.55f,-2.5f,-2.7f,.55f,1.4f,.7f);
            }
            case KEEPER -> {
                box(b,trim,-4.35f,-9,-4.35f,8.7f,2.9f,8.7f);
                box(b,28,-4.4f,-6.5f,-5.5f,8.8f,.55f,2);
                box(b,27,2,-8,-4.6f,1.1f,1.55f,.5f);
                box(b,31,2.2f,-7.4f,-4.9f,1,1,.5f);
                box(b,hair,-2.6f,-.25f,-4.3f,5.2f,1.25f,1.3f);
            }
            case RANCHER -> {
                braid(b,hair,trim,-1,-5.6f,-3.1f,6);
                box(b,hair,3.5f,-6,-2,1,6,5);
                box(b,trim,3.55f,-2.6f,-3,1,1.4f,.65f);
                box(b,26,3.7f,-2.45f,-3.13f,.7f,.7f,.3f);
            }
            case SWINE -> {
                for(int side:new int[]{-1,1}){
                    box(b,hair,side*3.8f-.8f,-6,-2.5f,1.6f,5,6);
                    box(b,hair,side*3.75f-1.25f,-2,1,2.5f,2.6f,3);
                    box(b,trim,side*3.9f-.9f,-2.8f,1.45f,1.8f,1,2);
                }
            }
            case COMPOSTER -> {
                box(b,hair,-3,-6.5f,3.6f,6,5,2);
                box(b,trim,-2.4f,-5.2f,5.35f,4.8f,1.35f,1);
                box(b,hair,-2.1f,-4,5,4.2f,3.5f,2.3f);
                // Sprout tucked in the brim.
                box(b,33,2.6f,-8.4f,-4.78f,.6f,2.1f,.6f);
                box(b,trim,1.35f,-8.6f,-4.72f,1.35f,.95f,.55f);
                box(b,33,3,-9.25f,-4.73f,1.35f,1,.55f);
            }
            case SHEPHERD -> {
                box(b,trim,-4.4f,-9,-4.4f,8.8f,2.8f,8.8f);
                box(b,27,-4.55f,-7.2f,-4.55f,9.1f,1.2f,9.1f);
                box(b,trim,-3.75f,-10,-3.75f,7.5f,1,7.5f);
                box(b,27,-1,-11.5f,-1,2,1.5f,2);
                box(b,hair,-2.25f,-.45f,-4.23f,4.5f,1.6f,1.3f);
            }
            case MINER -> {
                for(int side:new int[]{-1,1})braid(b,hair,trim,side,-2.75f,-4.1f,4);
                box(b,26,-4.55f,.25f,-1.6f,.7f,1.3f,.8f);
            }
            case PIP -> {
                braid(b,hair,trim,1,-5.6f,-2.7f,4);
                box(b,26,-4.4f,-2.5f,-1,.7f,1,.8f);
            }
            case HAZEL -> {
                box(b,hair,-2.7f,-.75f,-4.3f,5.4f,1.6f,1.3f);
                box(b,hair,-1.6f,.85f,-4.1f,3.2f,.7f,1.1f);
            }
            case JASPER -> {
                for(int side:new int[]{-1,1})braid(b,hair,trim,side,-5.6f,.4f,4);
            }
            case CLOVER -> {
                for(int x:new int[]{-4,3})box(b,hair,x-.13f,-6,-3.4f,1.26f,4.25f,1.4f);
                box(b,hair,-2.2f,-2,-4.35f,4.4f,.85f,.58f);
            }
        }
    }
}
