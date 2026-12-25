package com.cawfee83.mad_core.mixin;

import com.cawfee83.mad_core.construction.ShoppingHud;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.refinedmods.refinedstorage.common.api.grid.view.GridResource;
import com.refinedmods.refinedstorage.common.grid.screen.AbstractGridScreen;
import com.refinedmods.refinedstorage.common.grid.view.ItemGridResource;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// RS 2.0.9 draws virtual cells outside the ordinary container slot list.
// Use its own filtered, scrolled and clipped positions. No RS dependency at startup.
@Pseudo
@Mixin(targets="com.refinedmods.refinedstorage.common.grid.screen.AbstractGridScreen",remap=false)
public abstract class RsShoppingMixin {
    @Unique private int mad_core$needed(GridResource resource){
        if(!(resource instanceof ItemGridResource item))return 0;
        int missing=ShoppingHud.missing(item.getItemStack());
        if(missing==0)return 0;
        var menu=((AbstractGridScreen<?>)(Object)this).getMenu();
        return menu.isActive()&&resource.getAmount(menu.getRepository())>0?missing:0;
    }

    @Inject(method="renderResourceWithAmount",at=@At("TAIL"),require=0,remap=false)
    private void mad_core$highlight(GuiGraphics graphics,int x,int y,GridResource resource,CallbackInfo ci){
        if(mad_core$needed(resource)>0)ShoppingHud.mark(graphics,x,y);
    }

    @ModifyExpressionValue(method="renderHoveredResourceTooltip",require=0,remap=false,
        at=@At(value="INVOKE",target="Lcom/refinedmods/refinedstorage/common/api/grid/view/GridResource;getTooltip()Ljava/util/List;",remap=false))
    private List<Component> mad_core$tooltip(List<Component> original,GuiGraphics graphics,int x,int y,GridResource resource){
        int count=mad_core$needed(resource);
        if(count==0)return original;
        var lines=new ArrayList<>(original);
        lines.add(ShoppingHud.hint(count));
        var menu=((AbstractGridScreen<?>)(Object)this).getMenu();
        lines.add(ShoppingHud.transferHint(((ItemGridResource)resource).getItemStack(),
            resource.getAmount(menu.getRepository()),count));
        return lines;
    }
}
