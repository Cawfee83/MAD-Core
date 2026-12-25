package com.cawfee83.mad_core.construction;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.ScreenEvent;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import static com.cawfee83.mad_core.construction.ShoppingHud.Panel;

/** Coordinates are fractions of the free space so changes in GUI scale, window
 * size or checklist length keep edge and centre placements on screen. */
public final class ListPosition extends Screen {
    private static final Path FILE=FMLPaths.CONFIGDIR.get().resolve("mad-shopping-hud.properties");
    static final Anchor game=new Anchor(true),inventory=new Anchor(false);
    static {
        var props=new Properties();
        if(Files.exists(FILE)){
            try(var in=Files.newInputStream(FILE)){
                props.load(in);
                game.load(props);inventory.load(props);
            }catch(IOException|IllegalArgumentException ignored){}
        }else{
            try{
                int old=Integer.parseInt(Files.readString(FILE.resolveSibling("mad-shopping-corner.txt")).trim());
                if(old>=0&&old<=3){game.u=old==1||old==2?0:1;game.v=old>=2?1:0;}
            }catch(IOException|NumberFormatException ignored){}
        }
    }
    static final class Anchor {
        final String key;
        final double initial;
        double u,v;
        boolean pinned;
        Anchor(boolean world){key=world?"game":"inventory";initial=u=world?1:0;}
        static double bound(double n){return Double.isFinite(n)?Math.clamp(n,0,1):0;}
        int x(Panel p,int w){return p.margin()+(int)Math.round(u*Math.max(0,w-p.w()-2*p.margin()));}
        int y(Panel p,int h){return p.margin()+(int)Math.round(v*Math.max(0,h-p.h()-2*p.margin()));}
        void move(Panel p,int w,int h,double left,double top){
            if(pinned)return;
            int dx=w-p.w()-2*p.margin(),dy=h-p.h()-2*p.margin();
            if(dx>0)u=bound((left-p.margin())/dx);
            if(dy>0)v=bound((top-p.margin())/dy);
        }
        void load(Properties props){
            try{
                u=bound(Double.parseDouble(props.getProperty(key+".x",Double.toString(initial))));
                v=bound(Double.parseDouble(props.getProperty(key+".y","0")));
                pinned=Boolean.parseBoolean(props.getProperty(key+".pinned"));
            }catch(NumberFormatException ignored){u=initial;v=0;}
        }
        void write(Properties props){
            props.setProperty(key+".x",Double.toString(u));
            props.setProperty(key+".y",Double.toString(v));
            props.setProperty(key+".pinned",Boolean.toString(pinned));
        }
    }
    private static void save(){
        var props=new Properties();
        game.write(props);inventory.write(props);
        try(var out=Files.newOutputStream(FILE)){props.store(out,"MAD shopping list positions");}
        catch(IOException e){
            var player=Minecraft.getInstance().player;
            if(player!=null)player.displayClientMessage(Component.literal("Could not save shopping list position"),false);
        }
    }
    private static final class Drag {
        Anchor active;
        double dx,dy;
        boolean click(Screen s,Panel p,Anchor a,double x,double y,int button){
            dx=x-a.x(p,s.width);dy=y-a.y(p,s.height);
            if(button>1||dx<0||dx>=p.w()||dy<0||dy>=18*p.scale())return false;
            if(button==0&&dx>=p.w()-20*p.scale()){a.pinned=!a.pinned;save();}
            else if(!a.pinned){
                if(button==1){a.u=a.initial;a.v=0;save();}
                else active=a;
            }
            return true;
        }
        boolean move(Screen s,Panel p,double x,double y){
            if(active==null)return false;
            if(p!=null)active.move(p,s.width,s.height,x-dx,y-dy);
            return true;
        }
        boolean finish(){
            if(active==null)return false;
            active=null;save();return true;
        }
    }
    private static final Drag direct=new Drag();
    static void press(ScreenEvent.MouseButtonPressed.Pre e){
        if(e.getScreen() instanceof AbstractContainerScreen<?> s && s.getMenu().getCarried().isEmpty()){
            Panel p=ShoppingHud.inventoryPanel(s);
            if(p!=null&&direct.click(s,p,inventory,e.getMouseX(),e.getMouseY(),e.getButton()))e.setCanceled(true);
        }
    }
    static void drag(ScreenEvent.MouseDragged.Pre e){
        if(direct.active!=null&&e.getScreen() instanceof AbstractContainerScreen<?> s
            &&direct.move(s,ShoppingHud.inventoryPanel(s),e.getMouseX(),e.getMouseY()))e.setCanceled(true);
    }
    static void release(ScreenEvent.MouseButtonReleased.Pre e){
        if(e.getButton()==0&&direct.finish())e.setCanceled(true);
    }
    static void stop(){direct.finish();}
    public static Button button(int x,int y){
        return Button.builder(Component.literal("HUD Position"),b->Minecraft.getInstance().pushGuiLayer(new ListPosition()))
            .bounds(x,y,74,16).tooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal(
                "Move and pin the shopping list separately for gameplay and inventory."))).build();
    }
    public static boolean editingWorld(){
        return Minecraft.getInstance().screen instanceof ListPosition editor&&editor.mode==game;
    }
    private final Drag drag=new Drag();
    private Anchor mode=game;
    private final ShoppingList.Checklist sample=new ShoppingList.Checklist("Shopping list",BlockPos.ZERO,List.of(
        row("Any logs","12/48",36),row("Any planks","64/64",0),row("Glass","4/16",12),
        row("Stone bricks","8/24",16),row("Barrels","1/2",1),row("Any wool","3/3",0)));
    private static ShoppingList.Row row(String label,String amount,int n){return new ShoppingList.Row(label,amount,n,s->false);}
    private ListPosition(){super(Component.literal("HUD Position"));}
    private Panel panel(){
        return ShoppingHud.layout(sample,mode==inventory?parent:null,width,height);
    }
    private final AbstractContainerScreen<?> parent=(AbstractContainerScreen<?>)Minecraft.getInstance().screen;
    private Button toggle,done;
    @Override protected void init(){
        toggle=addRenderableWidget(Button.builder(Component.empty(),b->{
            drag.finish();mode=mode==game?inventory:game;
        }).bounds(width/2-105,5,150,18).build());
        done=addRenderableWidget(Button.builder(Component.literal("Done"),b->onClose()).bounds(width/2+49,5,56,18).build());
    }
    @Override public void render(GuiGraphics g,int mx,int my,float partial){
        Panel p=panel();
        int y=mode.y(p,height)<height/2?height-24:6;
        toggle.setY(y);done.setY(y);
        toggle.setMessage(Component.literal(mode==game?"Gameplay → Inventory":"Inventory → Gameplay"));
        g.fill(0,0,width,height,0x57000000);
        toggle.render(g,mx,my,partial);done.render(g,mx,my,partial);
        int hint=y==6?28:y-13;
        g.drawCenteredString(font,mode==game?"Gameplay HUD":"Inventory HUD",width/2,hint,0xffefd096);
        g.drawCenteredString(font,mode.pinned?"Pinned • Click the tack to unlock":"Drag title • Right-click resets • Tack locks",
            width/2,hint+(y==6?11:-11),0xffffffff);
        ShoppingHud.renderList(g,sample,p,mode,true);
    }
    @Override public boolean mouseClicked(double x,double y,int b){
        return drag.click(this,panel(),mode,x,y,b)||super.mouseClicked(x,y,b);
    }
    @Override public boolean mouseDragged(double x,double y,int b,double dx,double dy){
        return drag.move(this,panel(),x,y)||super.mouseDragged(x,y,b,dx,dy);
    }
    @Override public boolean mouseReleased(double x,double y,int b){
        return drag.finish()||super.mouseReleased(x,y,b);
    }
    @Override public boolean isPauseScreen(){return false;}
    @Override public void onClose(){drag.finish();minecraft.popGuiLayer();}
}
