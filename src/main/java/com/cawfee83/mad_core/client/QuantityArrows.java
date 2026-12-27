package com.cawfee83.mad_core.client;

import java.util.function.IntConsumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Stacked quantity controls. Keep help on the label so the value stays visible. */
public final class QuantityArrows extends Button {
    private final IntConsumer change;
    private double remainder;
    public boolean canRaise=true,canLower=true;

    public QuantityArrows(int x,int y,int height,String label,IntConsumer change){
        super(x,y,13,height,Component.literal(label),b->((QuantityArrows)b).step(1),DEFAULT_NARRATION);
        this.change=change;
    }
    public static QuantityArrows beside(EditBox field,int min,int max,boolean blankZero){
        return new QuantityArrows(field.getX()-14,field.getY(),field.getHeight(),field.getMessage().getString(),delta->{
            String raw=field.getValue();
            long current;
            try{current=raw.isEmpty()?0:Long.parseLong(raw);}
            catch(NumberFormatException invalid){return;}
            int value=Math.clamp(current+delta,min,max);
            field.setValue(blankZero&&value==0?"":Integer.toString(value));
        });
    }
    private void step(int direction){
        if(active&&visible&&(direction>0?canRaise:canLower))
            change.accept(direction*(Screen.hasShiftDown()?8:1));
    }
    @Override public void onClick(double x,double y){remainder=0;step(y<getY()+height/2?1:-1);}
    @Override public boolean keyPressed(int key,int scan,int mods){
        if(active&&visible&&(key==265||key==264)){step(key==265?1:-1);return true;}
        return super.keyPressed(key,scan,mods);
    }
    @Override public boolean mouseScrolled(double x,double y,double dx,double dy){
        if(!active||!visible||!isMouseOver(x,y)||dy==0||!Double.isFinite(dy))return false;
        if(remainder*dy<0)remainder=0;
        remainder+=Math.clamp(dy,-8.0,8.0);
        int n=(int)remainder;
        remainder-=n;
        for(int i=0;i<Math.abs(n);i++)step(Integer.signum(n));
        return true;
    }
    @Override protected void renderWidget(GuiGraphics g,int mx,int my,float partial){
        int cy=getY()+height/2;
        boolean over=isMouseOver(mx,my);
        if(!over)remainder=0;
        for(int dir:new int[]{-1,1}){
            boolean enabled=active&&(dir<0?canRaise:canLower);
            int color=!enabled?0xff897d70:over&&(my<cy?-1:1)==dir?0xffeee3d3:0xff73bdf3;
            draw(g,getX(),cy,dir,Math.min(8,(height-1)/2),color);
        }
    }
    public static void draw(GuiGraphics g,int x,int cy,int dir,int reach,int color){
        for(int j=0;j<5;j++){
            int py=cy+dir*(reach-j);
            g.fill(x+6-j,py,x+7+j,py+1,color);
        }
    }
}
