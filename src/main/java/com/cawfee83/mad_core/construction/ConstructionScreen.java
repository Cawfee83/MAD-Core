package com.cawfee83.mad_core.construction;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import static com.cawfee83.mad_core.construction.ConstructionMenu.*;

public class ConstructionScreen<T extends ConstructionMenu> extends AbstractContainerScreen<T> {
    private static final int GOLD = 0xffe5bd83, GREEN = 0xff91c89e, TEXT = 0xffdfd2bf;
    private Button move, markers, supports, build, paper;

    public ConstructionScreen(T menu, Inventory inv, Component title) {
        super(menu, inv, title);
        imageWidth = 250;
        imageHeight = menu.inventoryY + 82;
    }
    private void send(int action) {
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, action);
    }
    private Button button(String label, int x, int width, int action) {
        return addRenderableWidget(Button.builder(Component.literal(label), b -> send(action))
            .bounds(leftPos + x, topPos + menu.inventoryY - 26, width, 18).build());
    }
    @Override protected void init() {
        super.init();
        addRenderableWidget(Button.builder(Component.literal("Close"), b -> onClose())
            .bounds(leftPos + 204, topPos + 3, 40, 15).build());
        paper=addRenderableWidget(Button.builder(Component.empty(),b->send(ShoppingList.BUTTON))
            .bounds(leftPos+181,topPos+2,20,18).build());
        supports=addRenderableWidget(Button.builder(Component.empty(),b->send(SUPPORTS))
            .bounds(leftPos+7,topPos+menu.inventoryY-62,90,16)
            .tooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal(
                "Optional cyan guides up to "+Survey.SUPPORT_DEPTH+" blocks deep. No extra materials required."))).build());
        addRenderableWidget(ListPosition.button(leftPos+168,topPos+menu.inventoryY-44));
        move = button("Reposition", 7, 73, MOVE);
        markers = button("Obstructions", 83, 116, INDICATORS);
        build = button("Build", 202, 41, BUILD);
    }
    private int x(int i) {
        int columns = Math.min(6, menu.materials.size() - i / 6 * 6);
        return leftPos + 116 + i % 6 * 40 - (columns - 1) * 20;
    }
    private int y(int i) { return topPos + 34 + i / 6 * 36; }
    private int hovered(double mx, double my) {
        for (int i = 0; i < menu.materials.size(); i++)
            if (mx >= x(i) && mx < x(i)+18 && my >= y(i) && my < y(i)+18) return i;
        return -1;
    }
    @Override public boolean mouseClicked(double mx, double my, int button) {
        int i = hovered(mx, my);
        if (i < 0 || button > 1) return super.mouseClicked(mx, my, button);
        send(hasShiftDown() && menu.getCarried().isEmpty() ? TRANSFER+i : DEPOSIT + 2*i + button);
        return true;
    }
    private void slot(GuiGraphics g, int x, int y, boolean done) {
        g.fill(x,y,x+18,y+18,done ? GREEN : 0xff685747);
        g.fill(x+1,y+1,x+17,y+17,done ? 0xff304738 : 0xff332b24);
    }
    @Override protected void renderBg(GuiGraphics g, float partial, int mx, int my) {
        g.fill(leftPos,topPos,leftPos+imageWidth,topPos+imageHeight,0xff715a42);
        g.fill(leftPos+1,topPos+1,leftPos+imageWidth-1,topPos+imageHeight-1,0xff211d19);
        for (var s : menu.slots) if(s.isActive()) slot(g,leftPos+s.x-1,topPos+s.y-1,false);
        for (int i = 0; i < menu.materials.size(); i++) {
            var mat = menu.materials.get(i);
            int x = x(i), y = y(i), n = menu.count(i);
            boolean done = n >= mat.required();
            slot(g,x,y,done);
            g.renderFakeItem(menu.icon(i).isEmpty()?new ItemStack(mat.icon()):menu.icon(i),x+1,y+1);
            if (n == 0) g.fill(x+1,y+1,x+17,y+17,0x88000000);
            g.drawCenteredString(font,n+"/"+mat.required(),x+9,y+21,done ? GREEN : GOLD);
        }
    }
    @Override protected void renderLabels(GuiGraphics g, int mx, int my) {
        float scale=Math.min(1f,169f/Math.max(1,font.width(title)));
        g.pose().pushPose();
        g.pose().translate(8,7,0);
        g.pose().scale(scale,scale,1);
        g.drawString(font,title,0,0,GOLD,false);
        g.pose().popPose();
        String label = switch (menu.status()) {
            case CHECKING -> "Checking site…";
            case CLEAR -> menu.ready() ? "Ready for construction" : "Hover here for missing materials";
            case BLOCKED -> menu.blocked()>0 ? "Obstructions remaining • "+menu.blocked() : "Site unavailable • Check foundations";
            case FOUNDATION -> "Restore the 5×5 foundations";
            case REFUND -> "Remove the returned materials";
        };
        g.drawString(font,label,8,20,menu.ready() ? GREEN : GOLD,false);
        if(supports.visible){
            int n=menu.suggested();
            g.drawString(font,n+(n==1?" block suggested":" blocks suggested"),103,menu.inventoryY-58,0xff59ebf7,false);
        }
        g.drawString(font,"Empty kit • Sneak-use to pick up",8,menu.inventoryY-39,TEXT,false);
    }
    @Override public void render(GuiGraphics g, int mx, int my, float partial) {
        if(ListPosition.editingWorld())return;
        boolean refund = menu.status() == Status.REFUND;
        boolean free = menu.getCarried().isEmpty();
        paper.visible=!refund;
        paper.active=free;
        move.active = free && !refund && menu.status() != Status.FOUNDATION;
        supports.visible=menu.status()==Status.CLEAR||menu.status()==Status.BLOCKED;
        supports.setMessage(Component.literal("Supports: "+(menu.supportsVisible()?"ON":"OFF")));
        markers.active = !refund;
        markers.setMessage(Component.literal("Obstructions: "+(menu.visible()?"ON":"OFF")));
        build.active = free && menu.ready();
        super.render(g,mx,my,partial);
        if(paper.visible){
            g.renderFakeItem(new ItemStack(net.minecraft.world.item.Items.PAPER),paper.getX()+2,paper.getY()+1);
            if(paper.isHovered()){
                g.renderTooltip(font,Component.literal("Create or update shopping list"),mx,my);
                return;
            }
        }
        int i = hovered(mx,my);
        if(!refund&&!menu.ready()&&mx>=leftPos+6&&mx<leftPos+imageWidth-6&&my>=topPos+18&&my<topPos+31){
            var lines=new java.util.ArrayList<Component>();
            lines.add(Component.literal("Still needed for construction").withStyle(net.minecraft.ChatFormatting.YELLOW));
            for(int j=0;j<menu.materials.size();j++){
                var mat=menu.materials.get(j);
                int gap=mat.required()-menu.count(j);
                if(gap>0)lines.add(Component.literal(com.cawfee83.mad_core.worker.SupplyMessage.quantity(gap,mat.name())));
            }
            if(lines.size()>1)g.renderComponentTooltip(font,lines,mx,my);
        }else if (i >= 0) {
            var mat = menu.materials.get(i);
            int left=mat.required()-menu.count(i);
            var lines=new java.util.ArrayList<Component>();
            lines.add(Component.literal(mat.name()).withStyle(net.minecraft.ChatFormatting.YELLOW));
            if(!menu.icon(i).isEmpty()){
                lines.add(menu.icon(i).getHoverName());
                lines.add(Component.literal("Click to take • Right-click for half").withStyle(net.minecraft.ChatFormatting.AQUA));
                lines.add(Component.literal("Shift-click to withdraw this row").withStyle(net.minecraft.ChatFormatting.AQUA));
            }
            if(refund)lines.add(Component.literal(menu.count(i)+" to collect").withStyle(net.minecraft.ChatFormatting.GRAY));
            else if(left<=0)lines.add(Component.literal("Fully supplied").withStyle(net.minecraft.ChatFormatting.GRAY));
            else{
                lines.add(Component.literal("Left-click to deposit • Right-click for one").withStyle(net.minecraft.ChatFormatting.AQUA));
                lines.add(Component.literal(left+" more needed").withStyle(net.minecraft.ChatFormatting.GRAY));
            }
            g.renderComponentTooltip(font,lines,mx,my);
        } else if(markers.isHovered()) g.renderTooltip(font,Component.literal("Show or hide the footprint and blocked spaces"),mx,my);
        else if(move.isHovered()) g.renderTooltip(font,Component.literal("Keep materials • Esc restores the previous plan"),mx,my);
        else renderTooltip(g,mx,my);
    }
}
