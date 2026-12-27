package com.cawfee83.mad_core.client;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import static com.cawfee83.mad_core.client.ControllerUi.*;

/** Opt-in shell. Body coordinates are local, x=10..305, y=56..180. */
public abstract class MadControllerScreen<M extends AbstractContainerMenu> extends AbstractContainerScreen<M> {
    public record Tab(String label,ItemStack icon) {}
    private final List<Control> buttons=new ArrayList<>();
    private final List<Tab> tabs;
    private final int workerTab;
    private final ItemStack emblem;
    private int page;

    protected MadControllerScreen(M menu,Inventory inv,Component title,ItemStack emblem,int workerTab,Tab... pages){
        super(menu,inv,title);
        this.emblem=emblem;
        this.workerTab=workerTab;
        tabs=List.of(pages);
        imageWidth=316;
        imageHeight=222;
    }
    protected abstract boolean powered();
    protected abstract String worker();
    protected abstract String activity();
    protected abstract String badge();
    protected abstract ResourceLocation skin();
    protected abstract LivingEntity resident();
    protected abstract void drawPage(GuiGraphics g,int page,int mx,int my);
    protected void pageChanged(int page){}
    protected final int page(){return page;}
    protected final Control action(int x,int y,int w,String label,ItemStack icon,Runnable run){
        return addRenderableWidget(new Control(leftPos+x,topPos+y,w,label,icon,run));
    }
    private void select(int index){
        page=index;
        for(int i=0;i<buttons.size();i++)buttons.get(i).selected=i==page;
        pageChanged(page);
    }
    @Override protected void init(){
        super.init();
        buttons.clear();
        for(int i=0;i<tabs.size();i++){
            int index=i,x=4+308*i/tabs.size();
            Tab tab=tabs.get(i);
            var button=action(x,27,4+308*(i+1)/tabs.size()-x-1,tab.label(),tab.icon(),()->select(index));
            button.selected=i==page;
            buttons.add(button);
        }
        var portrait=addRenderableWidget(new Button(leftPos+8,topPos+189,26,26,Component.literal("Worker"),
            b->select(workerTab),supplier->supplier.get()){
            @Override protected void renderWidget(GuiGraphics g,int mx,int my,float partial){
                int x=getX(),y=getY();
                box(g,x,y,26,26,isHoveredOrFocused()?GOLD:0xff946639,0xff513218,INK);
                face(g,skin(),x+3,y+3,20);
            }
        });
        portrait.setTooltip(hint("Worker details","Click to open the Worker tab."));
    }

    @Override protected void renderBg(GuiGraphics g,float partial,int mx,int my){
        int x=leftPos,y=topPos;
        g.fill(x-1,y-1,x+317,y+223,INK);
        wood(g,x,y,316,26);
        wood(g,x,y+50,316,133);
        wood(g,x,y+184,316,38);
        g.renderItem(emblem,x+7,y+5);
        line(g,font,title.getString(),x+29,y+9,203,TEXT);
        int color=powered()?GREEN:RED;
        g.fill(x+244,y+10,x+250,y+16,color);
        line(g,font,powered()?"ONLINE":"OFFLINE",x+256,y+9,55,color);
        line(g,font,worker(),x+41,y+192,166,GOLD);
        line(g,font,activity(),x+41,y+204,166,TEXT);
        inset(g,x+212,y+192,96,22);
        g.drawCenteredString(font,font.plainSubstrByWidth(badge(),86),x+260,y+199,powered()?GOLD:RED);
        if(page==workerTab){
            inset(g,x+9,y+58,79,116);
            LivingEntity entity=resident();
            if(entity!=null && entity.isAlive() && !entity.isSleeping()){
                InventoryScreen.renderEntityInInventoryFollowsMouse(g,x+12,y+61,x+85,y+171,54,.0625f,mx,my,entity);
            }else face(g,skin(),x+21,y+89,54);
        }
    }
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){
        drawPage(g,page,mx-leftPos,my-topPos);
    }
}
