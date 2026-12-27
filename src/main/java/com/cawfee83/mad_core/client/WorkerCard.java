package com.cawfee83.mad_core.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import com.cawfee83.mad_core.client.WorkerPortrait.Look;

/** Local screen coordinates. Supply live activity from the menu, never scan the world here. */
public final class WorkerCard {
    private static final ResourceLocation ATLAS = ResourceLocation.fromNamespaceAndPath(
        "mad_core","textures/entity/worker_portraits.png");
    private WorkerCard() {}

    public static void draw(GuiGraphics g, Font font, int x, int y, int w, int h,
                            Look look, String name, String activity, int color) {
        // Same cube layout and neutral courier frame as WorkerPortrait.
        int id = look.ordinal();
        int index = id < 9 ? id : 9 + (id - 9) * 3;
        int height = look == Look.MINER ? 7 : id < 9 ? 8 : 9;
        int size = background(g,x,y,w,h);
        g.blit(ATLAS,x+4,y+(h-size)/2,size,size,index%4*32+8f,index/4*18+8f,8,height,256,256);
        labels(g,font,x,y,w,h,size,name,activity,color);
    }

    /** Standard 64px skin with its outer layer. Leave action buttons to the caller. */
    public static void skin(GuiGraphics g, Font font, int x, int y, int w, int h,
                            ResourceLocation texture, String name, String activity, int color) {
        int size = background(g,x,y,w,h);
        for (int u=8; u<=40; u+=32)
            g.blit(texture,x+4,y+(h-size)/2,size,size,(float)u,8f,8,8,64,64);
        labels(g,font,x,y,w,h,size,name,activity,color);
    }

    private static int background(GuiGraphics g,int x,int y,int w,int h) {
        int c=0xff352d27;
        g.fill(x+3,y,x+w-3,y+h,c);
        g.fill(x+1,y+1,x+w-1,y+h-1,c);
        g.fill(x,y+3,x+w,y+h-3,c);
        return Math.min(36,h-4);
    }

    private static void labels(GuiGraphics g,Font font,int x,int y,int w,int h,int size,
                               String name,String activity,int color) {
        int left=x+size+10, width=w-size-15;
        int gap=h>=38?16:10;
        int top=y+(h-gap-8)/2;
        g.drawString(font,fit(font,name,width),left,top,0xffd9ad70,false);
        g.drawString(font,fit(font,activity,width),left,top+gap,color,false);
    }

    private static String fit(Font font,String value,int width) {
        return font.width(value)<=width ? value :
            font.plainSubstrByWidth(value,Math.max(0,width-font.width("…")))+"…";
    }
}
