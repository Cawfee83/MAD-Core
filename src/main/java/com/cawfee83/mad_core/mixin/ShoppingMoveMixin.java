package com.cawfee83.mad_core.mixin;

import com.cawfee83.mad_core.construction.ShoppingTransfer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerMenu.class)
public abstract class ShoppingMoveMixin {
    // Run on both sides of the normal predicted container click, before
    // vanilla can loop over a refilling slot and take a second stack.
    @Inject(method="clicked",at=@At("HEAD"),cancellable=true)
    private void mad_core$shoppingMove(int index,int button,ClickType type,Player player,CallbackInfo ci){
        if(type==ClickType.QUICK_MOVE&&(button==0||button==1)
            &&ShoppingTransfer.quickMove((AbstractContainerMenu)(Object)this,player,index))ci.cancel();
    }
}
