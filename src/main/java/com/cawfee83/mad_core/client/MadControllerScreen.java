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

/** Opt-in shell. Body coordinates are local to the 300 by 246 controller. */
public abstract class MadControllerScreen<M extends AbstractContainerMenu> extends AbstractContainerScreen<M> {
    public record Tab(String label,ItemStack icon) {}
    private final List<Dashboard.Key> buttons=new ArrayList<>();
    private final List<Tab> tabs;
    private final int workerTab;
    private final ItemStack emblem;
    private int page;

    protected MadControllerScreen(M menu,Inventory inv,Component title,ItemStack emblem,int workerTab,Tab... pages){
        super(menu,inv,title);
        this.emblem=emblem;
        this.workerTab=workerTab;
        tabs=List.of(pages);
        imageWidth=300;
        imageHeight=246;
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
        for(int i=0;i<buttons.size();i++)buttons.get(i).active=i!=page;
        pageChanged(page);
    }
    @Override protected void init(){
        super.init();
        buttons.clear();
        for(int i=0;i<tabs.size();i++){
            int index=i;
            var button=addRenderableWidget(Dashboard.tab(leftPos,topPos,i,tabs.size(),tabs.get(i).label(),()->select(index)));
            button.active=i!=page;
            buttons.add(button);
        }
        var portrait=addRenderableWidget(new Button(leftPos+7,topPos+222,179,20,Component.literal("Worker"),
            b->select(workerTab),supplier->supplier.get()){
            @Override protected void renderWidget(GuiGraphics g,int mx,int my,float partial){
            }
        });
        portrait.setTooltip(hint("Worker details","Click to open the Worker tab."));
    }

    @Override protected void renderBg(GuiGraphics g,float partial,int mx,int my){
        int x=leftPos,y=topPos;
        g.fill(x-1,y-1,x+301,y+247,INK);
        Dashboard.frame(g,x,y,300,246);
        g.pose().pushPose();g.pose().translate(x,y,0);
        Dashboard.heading(g,font,Dashboard.Icon.HOME,title.getString(),powered(),300);
        if(page==0)Dashboard.overview(g,0,0);
        Dashboard.footer(g,font,222,worker(),badge());
        g.pose().popPose();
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
