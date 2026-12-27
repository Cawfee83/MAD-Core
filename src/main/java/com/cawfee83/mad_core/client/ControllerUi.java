package com.cawfee83.mad_core.client;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** Pixel units at the player's selected GUI scale. */
public final class ControllerUi {
    private ControllerUi() {}
    public static final int TEXT=0xffffeed3, GOLD=0xffffbe50, MUTED=0xffc6af94,
        GREEN=0xff94e35b, RED=0xffff8468, ORANGE=0xfffb8626, INK=0xff150e09;
    private static final ResourceLocation WOOD=ResourceLocation.fromNamespaceAndPath("mad_core","textures/gui/walnut.png");

    public static void box(GuiGraphics g,int x,int y,int w,int h,int hi,int lo,int fill){
        g.fill(x,y,x+w,y+h,INK);
        g.fill(x+1,y+1,x+w-1,y+h-1,lo);
        g.fill(x+1,y+1,x+w-2,y+h-2,hi);
        g.fill(x+2,y+2,x+w-2,y+h-2,fill);
    }
    public static void wood(GuiGraphics g,int x,int y,int w,int h){
        box(g,x,y,w,h,0xffa67740,0xff674324,INK);
        g.blit(WOOD,x+2,y+2,w-4,h-4,0f,0f,w-4,h-4,320,256);
    }
    public static void inset(GuiGraphics g,int x,int y,int w,int h){
        box(g,x,y,w,h,0xff412c1a,0xff72502c,0xff21160e);
    }
    public static void meter(GuiGraphics g,int x,int y,int w,int h,double fraction,int color){
        inset(g,x,y,w,h);
        int pixels=(int)Math.round((w-6)*Math.clamp(fraction,0,1));
        if(pixels>0)g.fill(x+3,y+3,x+3+pixels,y+h-3,color);
    }
    public static void line(GuiGraphics g,Font f,String s,int x,int y,int width,int color){
        if(f.width(s)>width)s=f.plainSubstrByWidth(s,Math.max(0,width-f.width("…")))+"…";
        g.drawString(f,s,x,y,color,false);
    }
    public static void face(GuiGraphics g,ResourceLocation skin,int x,int y,int size){
        for(int u=8;u<=40;u+=32)g.blit(skin,x,y,size,size,(float)u,8f,8,8,64,64);
    }
    /** Three schedule slots alongside the worker portrait. */
    public static void scheduleRow(GuiGraphics g,Font font,ItemStack icon,int i,String time,String name,int shift){
        int y=79+27*i;
        inset(g,98,y,207,25);
        if(i==shift)g.fill(100,y+2,103,y+23,ORANGE);
        g.renderItem(icon,108,y+4);
        line(g,font,time,131,y+8,39,i==shift?GOLD:MUTED);
        line(g,font,name,175,y+8,124,i==shift?GOLD:TEXT);
    }
    public static Tooltip hint(String purpose,String action){
        return Tooltip.create(Component.literal(purpose).withStyle(ChatFormatting.YELLOW)
            .append(Component.literal("\n"+action).withStyle(ChatFormatting.AQUA)));
    }
    public static class Control extends Button {
        private final ItemStack icon;
        public boolean selected;
        public Control(int x,int y,int w,String label,ItemStack icon,Runnable action){
            super(x,y,w,22,Component.literal(label),b->action.run(),DEFAULT_NARRATION);
            this.icon=icon;
        }
        @Override protected void renderWidget(GuiGraphics g,int mx,int my,float partial){
            int x=getX(),y=getY();
            boolean hot=active&&isHoveredOrFocused();
            box(g,x,y,width,height,selected?0xffffbd5d:hot?GOLD:0xff897865,
                selected?0xff993908:0xff302319,selected?0xffeb7519:hot?0xff655447:0xff473d33);
            var f=Minecraft.getInstance().font;
            String s=getMessage().getString();
            int pad=icon.isEmpty()?0:20;
            int start=x+Math.max(4,(width-pad-f.width(s))/2);
            if(pad!=0)g.renderItem(icon,start,y+3);
            line(g,f,s,start+pad,y+7,x+width-start-pad-3,selected?INK:active?TEXT:MUTED);
        }
    }
}
