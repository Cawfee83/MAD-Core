package com.cawfee83.mad_core.client;

import com.cawfee83.mad_core.MadCore;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;
import net.neoforged.neoforge.client.IArmPoseTransformer;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

@EventBusSubscriber(modid=MadCore.MOD_ID,value=Dist.CLIENT)
public final class DowsingRodVisuals implements IClientItemExtensions {
    private static boolean using(LivingEntity entity,ItemStack stack){
        return entity!=null&&entity.isUsingItem()&&entity.getUsedItemHand()==InteractionHand.MAIN_HAND
            &&entity.getUseItem()==stack;
    }
    @SubscribeEvent public static void setup(FMLClientSetupEvent event){
        event.enqueueWork(()->ItemProperties.register(MadCore.NETWORK_DOWSING_ROD.get(),
            ResourceLocation.fromNamespaceAndPath(MadCore.MOD_ID,"surveying"),(stack,level,entity,seed)->using(entity,stack)?1F:0F));
    }
    @SubscribeEvent
    public static void registerExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(new DowsingRodVisuals(), MadCore.NETWORK_DOWSING_ROD.get());
    }

    public static final class EnumParams {
        public static final EnumProxy<HumanoidModel.ArmPose> SURVEY_POSE = new EnumProxy<>(
            HumanoidModel.ArmPose.class, false, (IArmPoseTransformer) (model, entity, arm) -> {
                var part = arm == HumanoidArm.RIGHT ? model.rightArm : model.leftArm;
                part.xRot = -1.35F + Mth.clamp(model.head.xRot * .35F, -.35F, .35F);
                part.yRot = arm == HumanoidArm.RIGHT ? -.15F : .15F;
                part.zRot = 0F;
            });
    }

    @Override public HumanoidModel.ArmPose getArmPose(LivingEntity entity,InteractionHand hand,ItemStack stack){
        return hand==InteractionHand.MAIN_HAND&&using(entity,stack)?EnumParams.SURVEY_POSE.getValue():null;
    }
    @Override public boolean applyForgeHandTransform(PoseStack pose,LocalPlayer player,HumanoidArm arm,ItemStack stack,
            float partialTick,float equipProcess,float swingProcess){
        if(!using(player,stack))return false;
        float progress=Mth.clamp((player.getTicksUsingItem()+partialTick)/5F,0F,1F);
        progress=progress*progress*(3F-2F*progress);
        float side=arm==HumanoidArm.RIGHT?1F:-1F;
        pose.translate(side*Mth.lerp(progress,.56F,.27F),
            Mth.lerp(progress,-.52F,-.36F)-equipProcess*.6F,
            Mth.lerp(progress,-.72F,-.98F));
        pose.mulPose(Axis.XP.rotationDegrees(-8F*(1F-progress)));
        return true;
    }
}
