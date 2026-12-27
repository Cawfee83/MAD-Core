package com.cawfee83.mad_core.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import static com.cawfee83.mad_core.client.ControllerUi.*;

/** Native scale controller widgets. All art is drawn on the GUI pixel grid. */
public final class Dashboard {
    private Dashboard(){}
    public enum Icon {
        COW("b.......b","bbwwwwwbb",".wkkwwwk.",".wkwwwkk.",".wkwkwkw.",".wwwwwww.",".wpppppw.",".pkpppkp.",".ppppppp."),
        HOME("....o....","...ooo...","..ooooo..",".ooooooo.","oooowwooo",".wwwwwww.",".wwbbbww.",".wwbbbww.",".wwbbbww."),
        FENCE(".........",".w..w..w.",".w..w..w.","wwwwwwwww",".w..w..w.","wwwwwwwww",".w..w..w.",".w..w..w.","........."),
        STOCK("...yyy...","..yoyyy..",".yyoyyyy.","yyyoyyyyy","oyyyyyyyo","yyyoyyyyy","oyyyyyyyo","yyyoyyyyy","bbbbbbbbb"),
        GEAR("...ss...","s..ss..s","ssssssss",".ss..ss.","sss..sss","ssssssss","s..ss..s","...ss..."),
        PERSON("..bbbbb..",".bbbbbbb.",".booooob.",".bokokob.","..ooooo..","...ooo...",".ggggggg.","ggggggggg","ggggggggg"),
        SCAN("..wwwww..",".wwwwwww.","wwwkkkwww","wwkkkkkww","wwkkwkkww","wwkkkkkww","wwwkkkwww",".wwwwwww.","..wwwww.."),
        PEN(".......s.","......sss",".....aas.","....aaa..","...aaa...","..aaa....",".aaa.....",".wa......","k........"),
        EYE(".........",".........","..yyyyy..",".yykkkyy.","yykkwkkyy",".yykkkyy.","..yyyyy..",".........","........."),
        RUN(".....gg..",".....gg..","..ggg....",".g.gg....","g..gg.gg.","..gg.gg..",".g..gg...","g....g...","....gg...");
        private final String[] rows;
        Icon(String... rows){this.rows=rows;}
        public void draw(GuiGraphics g,int x,int y){
            for(int j=0;j<rows.length;j++){
                String row=rows[j];
                for(int i=0;i<row.length();){
                    char c=row.charAt(i);int end=i+1;
                    while(end<row.length()&&row.charAt(end)==c)end++;
                    int color=switch(c){
                        case 's'->0xffbcb6ac; case 'w'->0xfff7f2df; case 'b'->0xffac743d;
                        case 'o'->0xffef9850; case 'y'->GOLD; case 'k'->INK; case 'a'->0xff5697eb;
                        case 'p'->0xffd9aaa0; case 'g'->GREEN; default->0;
                    };
                    if(color!=0)g.fill(x+i,y+j,x+end,y+j+1,color);
                    i=end;
                }
            }
        }
    }
    public static void segments(GuiGraphics g,int x,int y,int n,int count,int pitch){
        for(int i=0;i<count;i++){
            int a=x+pitch*i;
            box(g,a,y,pitch-2,11,0xffad946b,0xff594023,i<n?0xff479528:0xff302820);
        }
    }
    public static void heading(GuiGraphics g,Font f,Icon icon,String title,boolean on,int width){
        wood(g,0,0,width,22);
        g.pose().pushPose();
        g.pose().translate(6,3,0);
        g.pose().scale(1.75f,1.75f,1);
        icon.draw(g,0,0);
        g.pose().popPose();
        g.pose().pushPose();
        g.pose().translate(27,6,0);
        g.pose().scale(1.25f,1.25f,1);
        line(g,f,title,0,0,(width-98)*4/5,TEXT);
        g.pose().popPose();
        int c=on?GREEN:RED;
        g.fill(width-59,8,width-53,14,c);
        line(g,f,on?"ONLINE":"OFFLINE",width-48,7,45,c);
    }
    public static final class Key extends Button {
        private final Icon icon;
        private final boolean tab;
        public Key(int x,int y,int width,int height,String label,Icon icon,boolean tab,Runnable run){
            super(x,y,width,height,Component.literal(label),b->run.run(),DEFAULT_NARRATION);
            this.icon=icon;this.tab=tab;
        }
        @Override protected void renderWidget(GuiGraphics g,int mx,int my,float partial){
            int x=getX(),y=getY(),mid=y+(height-8)/2;
            Font f=Minecraft.getInstance().font;
            String s=getMessage().getString();
            boolean selected=tab&&!active,hot=active&&isHoveredOrFocused();
            boolean enable=s.equals("Enable"),disable=s.equals("Disable");
            int edge=hot?GOLD:selected?0xffffac48:enable?GREEN:disable?RED:0xff887660;
            int bg=selected?0xffe77a18:enable?0xff214812:disable?0xff721d13:hot?0xff594933:tab?0xff30271e:0xff453c32;
            int fg=selected?INK:!active?MUTED:enable?GREEN:disable?RED:TEXT;
            box(g,x,y,width,height,edge,0xff291a11,bg);
            int colon=s.indexOf(": ");
            if(colon>=0&&(s.endsWith(": ON")||s.endsWith(": OFF"))){
                boolean on=s.endsWith(": ON");
                String label=s.substring(0,colon);
                if(f.width(label)>width-27){
                    g.pose().pushPose();
                    g.pose().translate(x+4,mid+1,0);
                    g.pose().scale(.8f,.8f,1);
                    line(g,f,label,0,0,(width-27)*5/4,TEXT);
                    g.pose().popPose();
                }else line(g,f,label,x+4,mid,width-27,TEXT);
                String value=on?"ON":"OFF";
                line(g,f,value,x+width-5-f.width(value),mid,20,on?GREEN:MUTED);
                return;
            }
            int pad=icon==null?0:12;
            int left=x+Math.max(2,(width-f.width(s)-pad)/2);
            if(icon!=null)icon.draw(g,left,mid-1);
            line(g,f,s,left+pad,mid,x+width-left-pad-2,fg);
        }
    }
}
