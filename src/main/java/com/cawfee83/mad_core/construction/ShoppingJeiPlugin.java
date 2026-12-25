package com.cawfee83.mad_core.construction;

import com.cawfee83.mad_core.MadCore;
import java.util.List;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.handlers.IGlobalGuiHandler;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.resources.ResourceLocation;

/** Loaded by JEI only. Reserve the offhand checklist in the bookmark sidebar. */
@JeiPlugin
public final class ShoppingJeiPlugin implements IModPlugin {
    @Override public ResourceLocation getPluginUid(){
        return ResourceLocation.fromNamespaceAndPath(MadCore.MOD_ID,"shopping_list");
    }

    @Override public void registerGuiHandlers(IGuiHandlerRegistration registration){
        registration.addGlobalGuiHandler(new IGlobalGuiHandler(){
            @Override public List<Rect2i> getGuiExtraAreas(){
                return ShoppingHud.occupiedArea();
            }
        });
    }
}
