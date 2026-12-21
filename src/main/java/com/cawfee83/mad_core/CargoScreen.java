package com.cawfee83.mad_core;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

public abstract class CargoScreen<M extends AbstractContainerMenu> extends AbstractContainerScreen<M>{
    protected CargoScreen(M menu,Inventory inv,Component title){
        super(menu,inv,title);
        imageWidth=menu.slots.size()==2?188:244;
        imageHeight=menu.slots.size()==27?142:94;
    }
    protected abstract String activity();
    @Override protected void init(){
        super.init();
        addRenderableWidget(Button.builder(Component.literal("Close"),b->onClose()).bounds(leftPos+imageWidth-54,topPos+6,45,17).build());
    }
    @Override protected void renderBg(GuiGraphics g,float partial,int mx,int my){
        outline(g,leftPos,topPos,imageWidth,imageHeight,6,EDGE,BACK);
        for(var slot:menu.slots)
            outline(g,leftPos+slot.x-3,topPos+slot.y-3,22,22,3,slot.hasItem()?GOLD:LINE,INSET);
    }
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){
        g.drawString(font,title,10,10,GOLD,false);
        g.drawCenteredString(font,activity(),imageWidth/2,29,CYAN);
        g.drawCenteredString(font,"Cargo • View only",imageWidth/2,imageHeight-19,MUTED);
    }
    @Override public void render(GuiGraphics g,int x,int y,float partial){
        super.render(g,x,y,partial);
        renderTooltip(g,x,y);
    }
    static final int EDGE=0xff685443,BACK=0xff211c19,PANEL=0xff2c2521,CARD=0xff352d27,
        INSET=0xff191715,LINE=0xff4d4035,TEXT=0xffeee3d3,MUTED=0xffb7a99b,
        GOLD=0xffd9ad70,CYAN=0xff86d8d5,GREEN=0xff90c99a,RED=0xffdb9187,AMBER=0xffe8bc75;

    static void rounded(GuiGraphics g,int x,int y,int w,int h,int r,int color){
        r=Math.max(0,Math.min(r,Math.min(w,h)/2));
        if(r==0){g.fill(x,y,x+w,y+h,color);return;}
        g.fill(x,y+r,x+w,y+h-r,color);
        for(int i=0;i<r;i++){
            double dy=r-i-.5;
            int inset=Math.max(0,(int)Math.ceil(r-Math.sqrt(r*r-dy*dy)-.5));
            g.fill(x+inset,y+i,x+w-inset,y+i+1,color);
            g.fill(x+inset,y+h-i-1,x+w-inset,y+h-i,color);
        }
    }
    static void outline(GuiGraphics g,int x,int y,int w,int h,int r,int edge,int fill){
        rounded(g,x,y,w,h,r,edge);
        rounded(g,x+1,y+1,w-2,h-2,Math.max(0,r-1),fill);
    }
}
