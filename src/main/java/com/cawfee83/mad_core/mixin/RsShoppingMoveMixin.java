package com.cawfee83.mad_core.mixin;

import com.cawfee83.mad_core.construction.ShoppingTransfer;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.refinedmods.refinedstorage.api.network.node.grid.GridExtractMode;
import com.refinedmods.refinedstorage.api.network.node.grid.GridOperations;
import com.refinedmods.refinedstorage.api.resource.ResourceKey;
import com.refinedmods.refinedstorage.api.storage.InsertableStorage;
import com.refinedmods.refinedstorage.common.api.support.resource.PlatformResourceKey;
import com.refinedmods.refinedstorage.common.support.resource.ItemResource;
import net.neoforged.neoforge.items.wrapper.PlayerMainInvWrapper;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets="com.refinedmods.refinedstorage.neoforge.grid.strategy.ItemGridExtractionStrategy",remap=false)
public abstract class RsShoppingMoveMixin {
    @Shadow @Final private PlayerMainInvWrapper playerInventoryStorage;

    // RS 2.0.9 simulates destination insertion before it commits the withdrawal.
    // Cap both calls, leaving stock, security, energy and rollback to the grid.
    @WrapOperation(method="onExtract",remap=false,require=0,at=@At(value="INVOKE",remap=false,
        target="Lcom/refinedmods/refinedstorage/api/network/node/grid/GridOperations;extract(Lcom/refinedmods/refinedstorage/api/resource/ResourceKey;Lcom/refinedmods/refinedstorage/api/network/node/grid/GridExtractMode;Lcom/refinedmods/refinedstorage/api/storage/InsertableStorage;)Z"))
    private boolean mad_core$shoppingExtract(GridOperations operations,ResourceKey key,GridExtractMode mode,
            InsertableStorage destination,Operation<Boolean> original,
            PlatformResourceKey requested,GridExtractMode requestedMode,boolean cursor){
        if(!cursor&&key instanceof ItemResource item){
            var player=playerInventoryStorage.getInventoryPlayer().player;
            var stack=item.toItemStack();
            int cap=ShoppingTransfer.limit(player,stack,stack.getMaxStackSize());
            if(cap==0)return false;
            if(cap>0){
                InsertableStorage limited=(resource,amount,action,actor)->
                    destination.insert(resource,Math.min(amount,cap),action,actor);
                return original.call(operations,key,mode,limited);
            }
        }
        return original.call(operations,key,mode,destination);
    }
}
