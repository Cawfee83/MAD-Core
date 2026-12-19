package com.cawfee83.mad_core.mixin;

import com.cawfee83.mad_core.SurveyRod;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LocalPlayer.class)
public abstract class DowsingRodMovementMixin {
    // Only skip the item-use slowdown branch. Leave both multipliers to other mods.
    @ModifyExpressionValue(method = "aiStep", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;isUsingItem()Z", ordinal = 0))
    private boolean mad_core$applyItemSlowdown(boolean usingItem) {
        LocalPlayer player = (LocalPlayer) (Object) this;
        return usingItem && !(player.getUseItem().getItem() instanceof SurveyRod);
    }
}
