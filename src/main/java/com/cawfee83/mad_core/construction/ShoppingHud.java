package com.cawfee83.mad_core.construction;

import com.cawfee83.mad_core.MadCore;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.neoforged.neoforge.client.event.ContainerScreenEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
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
    private static ShoppingList.Checklist current(){
        var mc=Minecraft.getInstance();
        var player=mc.player;
        if(player==null||mc.options.hideGui)return null;
        var stack=player.getOffhandItem();
        if(!stack.is(MadCore.SHOPPING_LIST.get())){
            held=ItemStack.EMPTY;list=null;return null;
        }
        if(held!=stack||tick!=player.tickCount){
            held=stack;tick=player.tickCount;
            list=ShoppingList.checklist(player,stack);
        }
        return list;
    }
    public static int missing(ItemStack stack){
        var checklist=current();
        return checklist==null?0:checklist.missing(stack);
    }
    public static Component hint(int count){
        return Component.literal("Shopping List — "+count+" more needed").withStyle(ChatFormatting.GOLD);
    }
    public static void mark(GuiGraphics g,int x,int y){
        g.fill(x,y,x+16,y+16,0x35ffca45);
        g.renderOutline(x-1,y-1,18,18,0xffefb943);
    }
    private static boolean storageMenu(AbstractContainerScreen<?> screen){
        return !(screen instanceof InventoryScreen||screen instanceof CreativeModeInventoryScreen);
    }
    private static boolean eligible(Slot slot){
        return slot!=null&&slot.isActive()&&!(slot.container instanceof Inventory)
            &&!(slot.container instanceof CraftingContainer)&&!(slot.container instanceof ResultContainer)
            &&!(slot instanceof ResultSlot)&&slot.hasItem();
    }
    // NeoForge has translated the foreground pose to the menu's top-left.
    @SubscribeEvent public static void slots(ContainerScreenEvent.Render.Foreground e){
        var screen=e.getContainerScreen();
        if(!storageMenu(screen))return;
        var checklist=current();
        if(checklist==null)return;
        for(var slot:screen.getMenu().slots){
            if(eligible(slot)&&checklist.missing(slot.getItem())>0&&slot.mayPickup(Minecraft.getInstance().player))
                mark(e.getGuiGraphics(),slot.x,slot.y);
        }
    }
    @SubscribeEvent public static void tooltip(ItemTooltipEvent e){
        var mc=Minecraft.getInstance();
        if(mc.player==null||e.getEntity()!=mc.player||!(mc.screen instanceof AbstractContainerScreen<?> screen)
            ||!storageMenu(screen)||current()==null)return;
        var slot=screen.getSlotUnderMouse();
        // Never append to a recipe browser's independent tooltip.
        if(!eligible(slot)||!ItemStack.isSameItemSameComponents(slot.getItem(),e.getItemStack()))return;
        int count=missing(e.getItemStack());
        if(count>0&&slot.mayPickup(mc.player))e.getToolTip().add(hint(count));
    }
    private record Panel(int width,int height,int margin,float scale){}

    // The HUD and JEI must agree before the first frame, including after resizing.
    static java.util.List<Rect2i> occupiedArea(){
        var mc=Minecraft.getInstance();
        if(!(mc.screen instanceof AbstractContainerScreen<?> screen))return java.util.List.of();
        var checklist=current();
        if(checklist==null)return java.util.List.of();
        var panel=layout(checklist,screen,screen.width,screen.height);
        int pad=2*panel.margin;
        return java.util.List.of(new Rect2i(0,0,
            (int)Math.ceil(panel.width*panel.scale)+pad,
            (int)Math.ceil(panel.height*panel.scale)+pad));
    }
    private static Panel layout(ShoppingList.Checklist list,AbstractContainerScreen<?> screen,int guiWidth,int guiHeight){
        var font=Minecraft.getInstance().font;
        int width=Math.max(124,font.width(list.project())+16);
        for(var row:list.rows())
            width=Math.max(width,35+font.width(row.name())+Math.max(font.width("deposited"),font.width(row.amount())));
        int height=25+12*list.rows().size();
        int margin=screen==null?6:3;
        float scale=Math.min(1f,(guiHeight-2f*margin)/height);
        if(screen!=null){
            // Keep the right margin free for JEI. Fit beside the menu or above
            // it, whichever leaves more space for the checklist.
            int side=screen.getGuiLeft();
            int top=screen.getGuiTop();
            for(var child:screen.children()){
                if(child instanceof RecipeBookComponent book&&book.isVisible()){
                    // Vanilla centers the 147 x 166 book on narrow screens
                    // and shifts it left by 86 on wide screens. Include tabs.
                    int bookLeft=(guiWidth-147)/2-(guiWidth>=379?86:0);
                    side=Math.min(side,bookLeft-30);
                    top=Math.min(top,(guiHeight-166)/2);
                    break;
                }
            }
            float fit=Math.max((side-2f*margin)/width,(top-2f*margin)/height);
            // Very wide modded menus can leave neither margin usable.
            scale=Math.min(scale,Math.max(0.45f,fit));
        }
        return new Panel(width,height,margin,scale);
    }
    private static void draw(GuiGraphics g,AbstractContainerScreen<?> screen){
        var list=current();
        if(list==null)return;
        var panel=layout(list,screen,g.guiWidth(),g.guiHeight());
        int width=panel.width,height=panel.height,margin=panel.margin;
        float scale=panel.scale;
        var font=Minecraft.getInstance().font;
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
