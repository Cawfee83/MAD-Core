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

    /** Cow Barn overview. Draw behind the widgets, then draw labels in local coordinates. */
    public static void overview(GuiGraphics g,int x,int y){
        inset(g,x+5,y+46,165,125);
        inset(g,x+172,y+46,123,125);
        inset(g,x+5,y+173,290,39);
    }
    public static void job(GuiGraphics g,Font f,String status,int color){
        line(g,f,"JOB STATUS",12,180,270,GOLD);
        line(g,f,status,12,195,277,color);
    }
    public static void stat(GuiGraphics g,Font f,int row,String label,Object value,int color){
        String s=String.valueOf(value);
        int y=53+14*row,w=Math.min(83,f.width(s));
        line(g,f,label,179,y,104-w,TEXT);
        line(g,f,s,287-w,y,w,color);
    }
    public static void progress(GuiGraphics g,double fraction,int color){
        meter(g,178,136,111,9,Math.max(0,Math.min(1,fraction)),color);
    }
    public enum Icon {
        TREE("....g....","...ggg...","..ggggg..","...ggg...","..ggggg..",".ggggggg.","....b....","....b....","...bbb..."),
        CROP("......yy.","...y.yy..","..yybyy..","..yyby...","...byyy..","..b.gg...","gbgg.....",".b.......","b........"),
        FISH(".........","..aaaa..a",".awaaaaaa","aakaaaaa.","aaaaaaa..",".aaaaaaa.","..aaaa..a",".........","........."),
        PICK("..sssss..",".....sss.",".....bss.","....b..s.","...b...s.","..b....s.",".b.......","b........","........."),
        CRATE("bbbbbbbbb","byyyyyyyb","bbbyyybbb","bybbybbyb","byybbbyyb","bybbybbyb","bbbyyybbb","byyyyyyyb","bbbbbbbbb"),
        SHEEP(".wwwwwww.","wwwwwwwww","wwbbbbbbw","wbbbbbbbw","wkwwbwwkw","wbbbbbbbw",".wpppppw.","..wpppw..","...www..."),
        PIG("pp.....pp","ppppppppp","ppppppppp","pwkpppkwp","ppppppppp","ppbbbbbpp","ppbkbkbpp","ppbbbbbpp","ppppppppp"),
        HEN("..ooo....",".wwwwwww.",".wwwwwww.",".wkwwwkw.",".wwyyyww.",".wyyyyyw.",".wwwwwww.","...ooo...","...ooo..."),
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
    public static void frame(GuiGraphics g,int x,int y,int w,int h){
        g.fill(x,y,x+w,y+h,INK);
        wood(g,x,y+44,w,h-73);
        wood(g,x,y+h-28,w,28);
    }
    public static void footer(GuiGraphics g,Font font,int y,String worker,String badge){
        inset(g,7,y,179,20);
        Icon.PERSON.draw(g,13,y+5);
        line(g,font,worker,28,y+6,152,TEXT);
        box(g,190,y,103,20,0xff528239,0xff24391d,0xff1d3616);
        Icon.RUN.draw(g,196,y+5);
        line(g,font,badge,211,y+6,78,GREEN);
    }
    public static Icon symbol(String label){
        return switch(label){
            case "Overview","Edit Home Zone"->Icon.HOME;
            case "Zones"->Icon.FENCE;case "Levels"->Icon.PICK;case "Advanced"->Icon.SCAN;
            case "Stock","Stats"->Icon.STOCK;
            case "Upgrades","Adv.","Remove Speed Upgrade"->Icon.GEAR;
            case "Worker","Couriers"->Icon.PERSON;
            case "Storage","Supplies"->Icon.CRATE;
            case "Colors","Edit Work Zone"->Icon.PEN;
            case "Show Zones"->Icon.EYE;
            case "Scan Pen","Survey"->Icon.SCAN;
            default->null;
        };
    }
    public static Key tab(int x,int y,int i,int count,String label,Runnable run){
        if(count==7){
            Key key=new Key(x+4+i*42,y+23,41,20,label,symbol(label),true,run);
            key.iconOnly=true;
            key.setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal(label)));
            return key;
        }
        int[] edges=switch(count){
            case 2->new int[]{4,151,297};
            case 3->new int[]{4,102,200,297};
            case 4->new int[]{4,78,151,224,297};
            case 5->new int[]{4,68,121,173,239,297};
            case 6->new int[]{4,58,104,147,201,249,297};
            default->throw new IllegalArgumentException("Expected 2 to 7 tabs");
        };
        return new Key(x+edges[i],y+23,edges[i+1]-edges[i]-1,20,label,symbol(label),true,run);
    }
    public static void preview(GuiGraphics g,int x,int y,int mx,int my,int id){
        inset(g,x+8,y+54,79,118);
        var client=Minecraft.getInstance();
        if(client.level!=null&&id!=0&&client.level.getEntity(id) instanceof net.minecraft.world.entity.LivingEntity entity&&entity.isAlive()&&!entity.isSleeping()){
            net.minecraft.client.gui.screens.inventory.InventoryScreen.renderEntityInInventoryFollowsMouse(
                g,x+11,y+57,x+84,y+169,46,.0625f,mx,my,entity);
        }else line(g,client.font,id==0?"Off duty":"Away / rest",x+14,y+109,68,MUTED);
    }
    public static void worker(GuiGraphics g,Font f,WorkerPortrait.Look look,String name,String activity,String job,net.minecraft.world.item.Item icon){
        var level=Minecraft.getInstance().level;
        long time=level==null?0:level.getDayTime()%24000;
        int shift=time<12200?0:time<15000?1:2;
        line(g,f,"DAILY SCHEDULE",99,61,185,ORANGE);
        g.pose().pushPose();g.pose().translate(-10,0,0);
        var items=new net.minecraft.world.item.Item[]{icon,net.minecraft.world.item.Items.BOOK,net.minecraft.world.item.Items.RED_BED};
        String[] times={"06:00","18:12","21:00"},tasks={job,"Rest at home","Sleep"};
        for(int i=0;i<3;i++)scheduleRow(g,f,new net.minecraft.world.item.ItemStack(items[i]),i,times[i],tasks[i],shift);
        g.pose().popPose();
        int start=shift==0?0:shift==1?12200:15000;
        meter(g,89,161,205,9,(time-start)/(double)((shift==0?12200:shift==1?15000:24000)-start),ORANGE);
        line(g,f,activity,9,180,281,TEXT);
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
        private final boolean tab; private boolean iconOnly;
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
            if(iconOnly&&icon!=null){icon.draw(g,x+width/2-4,mid);return;}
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
            int pad=icon==null||tab&&f.width(s)+16>width?0:12;
            if(tab&&f.width(s)+pad+4>width){
                float scale=Math.min(1f,(width-pad-4f)/Math.max(1,f.width(s)));
                if(pad>0)icon.draw(g,x+2,mid-1);
                g.pose().pushPose();g.pose().translate(x+pad+2,mid+(1-scale)*4,0);
                g.pose().scale(scale,scale,1);g.drawString(f,s,0,0,fg,false);g.pose().popPose();return;
            }
            int left=x+Math.max(2,(width-f.width(s)-pad)/2);
            if(pad>0)icon.draw(g,left,mid-1);
            line(g,f,s,left+pad,mid,x+width-left-pad-2,fg);
        }
    }
}
