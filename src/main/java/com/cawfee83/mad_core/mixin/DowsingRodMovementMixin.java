package com.cawfee83.mad_core.mixin;

import com.cawfee83.mad_core.SurveyRod;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** One shared movement hook for all MAD surveying items. */
@Mixin(LocalPlayer.class)
public abstract class DowsingRodMovementMixin {
    @ModifyConstant(method="aiStep",constant=@Constant(floatValue=0.2F),require=1)
    private float mad_core$normalSurveyMovement(float original) {
        LocalPlayer player=(LocalPlayer)(Object)this;
        return player.isUsingItem() && player.getUseItem().getItem() instanceof SurveyRod ? 1.0F : original;
    }
}
