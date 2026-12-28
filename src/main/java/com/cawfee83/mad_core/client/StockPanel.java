package com.cawfee83.mad_core.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import static com.cawfee83.mad_core.client.ControllerUi.*;

/** Stock panel anchored in screen coordinates. Hosts own persistence and item semantics. */
public abstract class StockPanel<T> {
    public static final int KEEP_COLUMN=0,GOAL_COLUMN=1,SWITCH_COLUMN=2,UNAVAILABLE=-2;
    public record Entry(int id,ItemStack stack,String label,int local,int warehouse,int total,
                        int keep,int goal,int toggle,String switchLabel,String detail){
        int value(int column){return column==0?keep:column==1?goal:toggle;}
    }
    protected abstract Entry describe(T row);
    protected abstract void change(T row,int column,int value);
    protected boolean locked(T row,int column){return false;}
    protected String message(){return "";}
    protected int messageEnd(){return 286;}
    protected double progress(T row,Entry e){return (double)e.total()/e.goal();}
    protected String noGoal(){return "Unlimited";}
    protected String goalHelp(){return "Below 1 sets Unlimited.";}
    private final int x,y,max;
    private static final int[] EDGE={8,32,69,110,171,238,291};
    private static final String[] HEAD={"Item","Local","Warehouse","Keep","Goal","Progress"};
    private static final int N=5;
    private final Font font=Minecraft.getInstance().font;
    private final EditBox search;
    private final QuantityScroll wheel=new QuantityScroll();
    private List<T> all=List.of(),filtered=List.of();
    private int offset;
    private boolean visible;
    protected StockPanel(int x,int y,int max,Consumer<AbstractWidget> add){
        this.x=x;this.y=y;this.max=max;
        search=new EditBox(font,x+10,y+201,106,16,Component.literal("Find Items"));
        search.setBordered(false);search.setMaxLength(64);search.setSuggestion("Find Items");
        search.setResponder(s->{search.setSuggestion(s.isEmpty()?"Find Items":null);offset=0;filter();});
        search.setVisible(false);add.accept(search);
    }
    public final void rows(List<T> data){all=data;filter();}
    private void filter(){
        String q=search.getValue().trim().toLowerCase(Locale.ROOT);
        filtered=q.isEmpty()?all:all.stream().filter(r->describe(r).label().toLowerCase(Locale.ROOT).contains(q)).toList();
        offset=Math.min(offset,Math.max(0,filtered.size()-N));
        wheel.end();
    }
    public final void show(boolean on){
        visible=on;search.setVisible(on);
        if(!on){search.setFocused(false);wheel.end();}
    }
    private int count(){return Math.min(N,filtered.size()-offset);}
    private int centerY(int i){return y+76+i*26;}
    private int arrowX(int c){return x+EDGE[3+c]+2;}
    private boolean hit(int i,int c,double mx,double my){
        return mx>=arrowX(c)&&mx<arrowX(c)+13&&my>=centerY(i)-11&&my<centerY(i)+11;
    }
    private boolean adjust(double mx,double my,double delta,boolean shift,boolean click){
        for(int i=0;i<count();i++){
            if(Math.abs(my-centerY(i))>11)continue;
            T row=filtered.get(offset+i);Entry e=describe(row);
            if(click&&e.toggle()>=0&&mx>=x+8&&mx<x+32&&Math.abs(my-centerY(i))<10){
                if(!locked(row,2))change(row,2,1-e.toggle());
                return true;
            }
            for(int c=0;c<2;c++)if(e.value(c)!=UNAVAILABLE&&hit(i,c,mx,my)){
                if(locked(row,c))return true;
                long key=((long)e.id()<<2)|c;
                if(click||!wheel.armed(key))wheel.begin(key);
                int old=Math.max(0,e.value(c));
                int next=wheel.adjust(key,true,old,max,click?(my<centerY(i)?1:-1):delta,shift);
                if(next!=old)change(row,c,next);
                return true;
            }
        }
        return false;
    }
    public final boolean beforeClick(double mx,double my,int button,boolean shift){
        return visible&&button==0&&adjust(mx,my,0,shift,true);
    }
    public final boolean scroll(double mx,double my,double delta,boolean shift){
        if(!visible||delta==0||mx<x||mx>=x+300||my<y+44||my>=y+217)return false;
        if(!adjust(mx,my,delta,shift,false))offset=wheel.list(offset,filtered.size(),N,delta);
        return true;
    }
    private void center(GuiGraphics g,String s,int cx,int cy,int w,int color){
        if(font.width(s)>w)s=font.plainSubstrByWidth(s,w-font.width("…"))+"…";
        g.drawString(font,s,cx-font.width(s)/2,cy-4,color,false);
    }
    private void drawHeader(GuiGraphics g){
        g.fill(x+8,y+48,x+291,y+64,0xff211710);
        Dashboard.Icon.HOME.draw(g,x+46,y+51);
        g.renderItem(new ItemStack(net.minecraft.world.item.Items.BARREL),x+82,y+48);
        g.fill(x+137,y+50,x+144,y+57,GOLD);
        g.fill(x+139,y+52,x+142,y+56,0xff211710);
        g.fill(x+135,y+55,x+146,y+62,GOLD);
        g.fill(x+140,y+57,x+141,y+60,INK);
        // Alternating concentric rings, with a solid red center.
        for(int u=-6;u<=6;u++)for(int v=-6;v<=6;v++){
            int d=u*u+v*v;
            if(d<=40)g.fill(x+204+u,y+56+v,x+205+u,y+57+v,
                d<=2||d>=7&&d<=16||d>=26?0xffef493b:0xfffff5df);
        }
        center(g,"%",x+265,y+56,42,GOLD);
    }
    /** Call after the container's translated label pass. */
    public final List<Component> icons(GuiGraphics g,int mx,int my){
        if(!visible)return List.of();
        var tip=new ArrayList<Component>();
        drawHeader(g);
        if(my>=y+48&&my<y+64)for(int c=0;c<6;c++)if(mx>=x+EDGE[c]&&mx<x+EDGE[c+1]){
            tip.add(Component.literal(HEAD[c]));
            if(c==3)tip.add(Component.literal("Protect this quantity across counted storage."));
            if(c==4)tip.add(Component.literal(goalHelp()));
        }
        String hint="";
        for(int i=0;i<count();i++){
            T row=filtered.get(offset+i);Entry e=describe(row);int cy=centerY(i);
            g.fill(x+8,cy-12,x+291,cy+13,i%2==0?0xff352519:0xff2a1d14);
            g.renderItem(e.stack(),x+12,cy-8);
            center(g,""+e.local(),x+50,cy,34,TEXT);
            center(g,""+e.warehouse(),x+90,cy,38,TEXT);
            boolean over=my>=cy-12&&my<cy+13;
            if(over&&mx>=x+8&&mx<x+32){
                tip.add(Component.literal(e.label()).withStyle(net.minecraft.ChatFormatting.YELLOW));
                tip.add(Component.literal("Local "+e.local()+"   Warehouse "+e.warehouse()+"   Total "+e.total()));
                if(!e.detail().isEmpty())tip.add(Component.literal(e.detail()));
                if((long)e.local()+e.warehouse()<e.total())tip.add(Component.literal("Includes carried or network stock."));
            }
            for(int c=0;c<2;c++){
                int v=e.value(c);if(v==UNAVAILABLE)continue;
                int a=arrowX(c)+14,b=x+EDGE[4+c];
                boolean hover=hit(i,c,mx,my),busy=locked(row,c);
                for(int dir=-1;dir<=1;dir+=2)QuantityArrows.draw(g,arrowX(c),cy,dir,8,
                    busy?MUTED:hover&&(my<cy?-1:1)==dir?TEXT:0xff73bdf3);
                String label=v<0?noGoal():""+v;
                center(g,label,(a+b)/2,cy,b-a-1,busy?GOLD:TEXT);
                if(over&&mx>=arrowX(c)&&mx<b)hint=font.width(label)>b-a-1?HEAD[3+c]+" "+label:"Click or scroll 1 | Shift 8";
            }
            if(e.goal()>0){
                double ratio=Math.min(1.0,Math.max(0,progress(row,e)));
                int color=ratio>=1?GREEN:0xffeda247;
                center(g,(int)(100*ratio)+"%",x+265,cy-5,49,color);
                meter(g,x+242,cy+1,45,9,ratio,color);
            }else if(e.goal()!=UNAVAILABLE)center(g,"—",x+265,cy,45,MUTED);
            if(e.toggle()>=0){
                g.fill(x+10,cy+9,x+30,cy+11,e.toggle()==1?GREEN:RED);
                if(over&&mx>=x+8&&mx<x+32)tip.add(Component.literal(e.switchLabel()+(e.toggle()==1?" ON":" OFF")+" • Click icon to toggle"));
            }
        }
        for(int dx:EDGE)g.fill(x+dx,y+48,x+dx+1,y+194,0xff624329);
        if(filtered.size()>N){
            int thumb=Math.max(9,130*N/filtered.size()),top=y+64+(130-thumb)*offset/(filtered.size()-N);
            g.fill(x+291,top,x+294,top+thumb,GOLD);
        }
        String msg=message();
        if(msg.isEmpty()||msg.equals("Saved"))msg=!hint.isEmpty()?hint:filtered.isEmpty()?"No matching items":msg.isEmpty()?"Shift adjusts by 8":msg;
        center(g,msg,x+(124+messageEnd())/2,y+207,messageEnd()-124,msg.equals("Saved")?GREEN:GOLD);
        return tip;
    }
    public final void background(GuiGraphics g){
        if(visible)g.fill(x+8,y+198,x+118,y+214,0xff352519);
    }
}
