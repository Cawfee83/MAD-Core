package com.cawfee83.mad_core.construction;

import com.cawfee83.mad_core.MadCore;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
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
    @SubscribeEvent public static void press(ScreenEvent.MouseButtonPressed.Pre e){ListPosition.press(e);}
    @SubscribeEvent public static void drag(ScreenEvent.MouseDragged.Pre e){ListPosition.drag(e);}
    @SubscribeEvent public static void release(ScreenEvent.MouseButtonReleased.Pre e){ListPosition.release(e);}
    @SubscribeEvent public static void closing(ScreenEvent.Closing e){ListPosition.stop();}
    private static ShoppingList.Checklist list;
    private static int tick=-1;
    private static ItemStack held=ItemStack.EMPTY;

    @SubscribeEvent public static void world(RenderGuiEvent.Post e){
        if(Minecraft.getInstance().screen==null)draw(e.getGuiGraphics(),null);
    }
    // Screens draw their own background over the world HUD. Draw only once,
    // in the margin beside the container, even when the player opens storage.
    @SubscribeEvent public static void storage(ScreenEvent.Render.Post e){
        if(e.getScreen()==Minecraft.getInstance().screen&&e.getScreen() instanceof AbstractContainerScreen<?> screen)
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
    public static Component transferHint(ItemStack stack,long stock,int missing){
        int n=ShoppingTransfer.capacity(Minecraft.getInstance().player,stack,stock,missing);
        return n>0?Component.literal("Shift-click to take "+n).withStyle(ChatFormatting.AQUA)
            :Component.literal("Inventory full").withStyle(ChatFormatting.RED);
    }
    // NeoForge has translated the foreground pose to the menu's top-left.
    @SubscribeEvent public static void slots(ContainerScreenEvent.Render.Foreground e){
        var screen=e.getContainerScreen();
        if(!storageMenu(screen))return;
        var checklist=current();
        if(checklist==null)return;
        for(var slot:screen.getMenu().slots){
            if(ShoppingTransfer.eligible(slot)&&checklist.missing(slot.getItem())>0&&slot.mayPickup(Minecraft.getInstance().player))
                mark(e.getGuiGraphics(),slot.x,slot.y);
        }
    }
    @SubscribeEvent public static void tooltip(ItemTooltipEvent e){
        var mc=Minecraft.getInstance();
        if(mc.player==null||e.getEntity()!=mc.player||!(mc.screen instanceof AbstractContainerScreen<?> screen)
            ||!storageMenu(screen)||current()==null)return;
        var slot=screen.getSlotUnderMouse();
        // Never append to a recipe browser's independent tooltip.
        if(!ShoppingTransfer.eligible(slot)||!ItemStack.isSameItemSameComponents(slot.getItem(),e.getItemStack()))return;
        int count=missing(e.getItemStack());
        if(count>0&&slot.mayPickup(mc.player)){
            e.getToolTip().add(hint(count));
            e.getToolTip().add(transferHint(slot.getItem(),slot.getItem().getCount(),count));
        }
    }
    record Panel(int width,int height,int margin,float scale){
        int w(){return (int)Math.ceil(width*scale);}
        int h(){return (int)Math.ceil(height*scale);}
    }
    static Panel inventoryPanel(AbstractContainerScreen<?> screen){
        var list=current();
        return list==null?null:layout(list,screen,screen.width,screen.height);
    }
    static java.util.List<Rect2i> occupiedArea(){
        if(!(Minecraft.getInstance().screen instanceof AbstractContainerScreen<?> screen))return java.util.List.of();
        Panel p=inventoryPanel(screen);
        if(p==null)return java.util.List.of();
        var pos=ListPosition.inventory;
        int m=p.margin;
        return java.util.List.of(new Rect2i(pos.x(p,screen.width)-m,pos.y(p,screen.height)-m,p.w()+2*m,p.h()+2*m));
    }
    static Panel layout(ShoppingList.Checklist list,AbstractContainerScreen<?> screen,int guiWidth,int guiHeight){
        var font=Minecraft.getInstance().font;
        int width=Math.max(124,font.width(list.project())+29);
        for(var row:list.rows())
            width=Math.max(width,35+font.width(row.name())+Math.max(font.width("deposited"),font.width(row.amount())));
        int height=25+12*list.rows().size();
        int margin=screen==null?6:3;
        float scale=Math.min(1f,Math.min((guiWidth-2f*margin)/width,(guiHeight-2f*margin)/height));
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
        renderList(g,list,panel,screen==null?ListPosition.game:ListPosition.inventory,screen!=null);
    }
    static void renderList(GuiGraphics g,ShoppingList.Checklist list,Panel panel,ListPosition.Anchor pos,boolean editable){
        int width=panel.width,height=panel.height;
        var font=Minecraft.getInstance().font;
        int top=pos.y(panel,g.guiHeight()),left=pos.x(panel,g.guiWidth());
        var pose=g.pose();
        pose.pushPose();
        try{
            pose.translate(left,top,0);
            pose.scale(panel.scale,panel.scale,1);
            g.fill(0,0,width,height,0xc79c7950);
            g.fill(1,1,width-1,height-1,0xee211b16);
            g.fill(2,2,width-2,17,0xeb443325);
            g.drawString(font,list.project(),7,5,0xffefd096,false);
            if(editable){
                int x=width-11,c=pos.pinned?0xffffc156:0xffc8b9a2;
                g.fill(x-3,5,x+4,7,c);
                g.fill(x-2,7,x+3,10,c);
                g.fill(x-4,10,x+5,11,c);
                g.fill(x,11,x+1,15,0xffeee7d9);
            }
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
