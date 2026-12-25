package com.cawfee83.mad_core.construction;

import com.cawfee83.mad_core.MadCore;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;

@EventBusSubscriber(modid=MadCore.MOD_ID,value=Dist.CLIENT)
public final class ShoppingHud {
    private static ShoppingList.Checklist list;
    private static int tick=-1;
    private static ItemStack held=ItemStack.EMPTY;

    @SubscribeEvent public static void world(RenderGuiEvent.Post e){
        if(Minecraft.getInstance().screen==null)draw(e.getGuiGraphics(),null);
    }
    // Screens draw their own background over the world HUD. Draw only once,
    // in the margin beside the container, even when the player opens storage.
    @SubscribeEvent public static void storage(ScreenEvent.Render.Post e){
        if(e.getScreen() instanceof AbstractContainerScreen<?> screen)
            draw(e.getGuiGraphics(),screen);
    }
    private static void draw(GuiGraphics g,AbstractContainerScreen<?> screen){
        var mc=Minecraft.getInstance();
        var player=mc.player;
        if(player==null||mc.options.hideGui)return;
        var stack=player.getOffhandItem();
        if(!stack.is(MadCore.SHOPPING_LIST.get())){
            held=ItemStack.EMPTY;list=null;return;
        }
        if(held!=stack||tick!=player.tickCount){
            held=stack;tick=player.tickCount;
            list=ShoppingList.checklist(player,stack);
        }
        if(list==null)return;
        var font=mc.font;
        int width=Math.max(124,font.width(list.project())+16);
        for(var row:list.rows())
            width=Math.max(width,35+font.width(row.name())+Math.max(font.width("deposited"),font.width(row.amount())));
        int height=25+12*list.rows().size();
        int margin=screen==null?6:3;
        float scale=Math.min(1f,(g.guiHeight()-2f*margin)/height);
        if(screen!=null){
            // Keep the right margin free for JEI. Fit beside the menu or above
            // it, whichever leaves more space for the checklist.
            int side=screen.getGuiLeft();
            int top=screen.getGuiTop();
            for(var child:screen.children()){
                if(child instanceof RecipeBookComponent book&&book.isVisible()){
                    // Vanilla centers the 147 x 166 book on narrow screens
                    // and shifts it left by 86 on wide screens. Include tabs.
                    int bookLeft=(g.guiWidth()-147)/2-(g.guiWidth()>=379?86:0);
                    side=Math.min(side,bookLeft-30);
                    top=Math.min(top,(g.guiHeight()-166)/2);
                    break;
                }
            }
            float fit=Math.max((side-2f*margin)/width,(top-2f*margin)/height);
            // Very wide modded menus can leave neither margin usable.
            scale=Math.min(scale,Math.max(0.45f,fit));
        }
        float left=screen==null?g.guiWidth()-margin-width*scale:margin;
        var pose=g.pose();
        pose.pushPose();
        try{
            pose.translate(left,margin,0);
            pose.scale(scale,scale,1);
            g.fill(0,0,width,height,0xc79c7950);
            g.fill(1,1,width-1,height-1,0xee211b16);
            g.fill(2,2,width-2,17,0xeb443325);
            g.drawString(font,list.project(),7,5,0xffefd096,false);
            int y=21;
            for(var row:list.rows()){
                int color=row.ready()?0xff99d6a3:0xffd2c5b7;
                if(row.ready())g.drawString(font,"✓",6,y,color,false);
                else g.renderOutline(7,y+1,6,6,0xffb5a697);
                g.drawString(font,row.name(),18,y,color,false);
                g.drawString(font,row.amount(),width-7-font.width(row.amount()),y,color,false);
                y+=12;
            }
        }finally{pose.popPose();}
    }
}
