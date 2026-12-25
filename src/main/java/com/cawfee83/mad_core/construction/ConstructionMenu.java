package com.cawfee83.mad_core.construction;

import java.util.List;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;

public class ConstructionMenu extends AbstractContainerMenu {
    public static final int MOVE = 0, INDICATORS = 1, BUILD = 2, SUPPORTS = 3, DEPOSIT = 10, TRANSFER = 40;
    public enum Status { CHECKING, CLEAR, BLOCKED, FOUNDATION, REFUND }
    public interface Site {
        boolean valid(Player player);
        ConstructionKit kit();
        Status status();
        Survey survey();
        String projectName();
        default boolean supportsVisible(){return !survey().source.getPersistentData().getBoolean("HideSiteSupports");}
        default boolean visible() { return !survey().source.getPersistentData().getBoolean("HideSiteMarkers"); }
        void changed();
        void action(int button);
    }
    final List<ConstructionKit.Material> materials;
    final int inventoryY;
    private final Site site;
    private final Player viewer;
    private final net.minecraft.world.SimpleContainer icons;
    private final SimpleContainerData data;

    public ConstructionMenu(MenuType<?> type, int id, Inventory inv, List<ConstructionKit.Material> recipe, Site site) {
        super(type, id);
        this.site = site;
        viewer=inv.player;
        materials = recipe;
        inventoryY = recipe.size() > 6 ? 158 : 128;
        data = new SimpleContainerData(recipe.size() + 6);
        icons = new net.minecraft.world.SimpleContainer(recipe.size());
        if (site != null) Survey.watch((net.minecraft.server.level.ServerPlayer)inv.player,site);
        refresh();
        addDataSlots(data);
        for (int y = 0; y < 4; y++) for (int x = 0; x < 9; x++)
            addSlot(new Slot(inv, y == 3 ? x : 9 + y * 9 + x, 45 + x * 18, inventoryY + (y == 3 ? 58 : y * 18)));
        // Read-only mirrors for vanilla slot synchronization. Only button actions mutate kit contents.
        for(int i=0;i<recipe.size();i++) addSlot(new Slot(icons,i,-1000,-1000){
            @Override public boolean mayPlace(ItemStack stack){return false;}
            @Override public boolean mayPickup(Player player){return false;}
            @Override public boolean isActive(){return false;}
        });
    }
    ItemStack icon(int i){return icons.getItem(i);}
    boolean visible(){return data.get(materials.size()+1)!=0;}
    boolean supportsVisible(){return data.get(materials.size()+4)!=0;}
    int suggested(){return data.get(materials.size()+5);}
    int blocked(){return data.get(materials.size()+2);}
    private void refresh() {
        if (site == null || !site.valid(viewer)) return;
        data.set(0, site.status().ordinal());
        data.set(materials.size()+4,site.supportsVisible()?1:0);
        data.set(materials.size()+5,site.survey().suggested);
        data.set(materials.size()+3,viewer.isCreative()?1:0);
        data.set(materials.size()+1,site.visible()?1:0);
        data.set(materials.size()+2,site.survey().blocked.size());
        for (int i = 0; i < materials.size(); i++) {
            data.set(i + 1, site.kit().count(i));
            icons.setItem(i,site.kit().top(i));
        }
    }
    int count(int i) { return data.get(i + 1); }
    Status status() { return Status.values()[data.get(0)]; }
    boolean ready() {
        if (status() != Status.CLEAR) return false;
        if(data.get(materials.size()+3)!=0)return true;
        for (int i = 0; i < materials.size(); i++) if (count(i) != materials.get(i).required()) return false;
        return true;
    }
    @Override public boolean stillValid(Player p) { return site == null || site.valid(p); }
    @Override public void broadcastChanges() { refresh(); super.broadcastChanges(); }
    @Override public boolean clickMenuButton(Player p, int button) {
        if (site == null || !site.valid(p)) return false;
        if(button==ShoppingList.BUTTON){
            if(!getCarried().isEmpty()||site.status()==Status.REFUND)return false;
            return ShoppingList.issue((net.minecraft.server.level.ServerPlayer)p,site.survey().source,site.projectName());
        }
        if ((button == INDICATORS || button == SUPPORTS) && site.status()!=Status.REFUND) {
            var source=site.survey().source;
            if(button==SUPPORTS)source.getPersistentData().putBoolean("HideSiteSupports",site.supportsVisible());
            else source.getPersistentData().putBoolean("HideSiteMarkers",site.visible());
            source.setChanged();
            Survey.update((net.minecraft.server.level.ServerPlayer)p,site);
        } else if (button >= TRANSFER && button < TRANSFER + materials.size()) {
            if (!getCarried().isEmpty() || !site.kit().transfer(button-TRANSFER,p.getInventory())) return false;
            site.changed();
        } else if (button >= DEPOSIT && button < DEPOSIT + 2 * materials.size()) {
            int row=(button-DEPOSIT)/2;
            boolean right=button%2==1;
            if(getCarried().isEmpty()) {
                var taken=site.kit().take(row,right);
                if(taken.isEmpty())return false;
                setCarried(taken);
            } else {
                if(site.status()==Status.REFUND||site.kit().deposit(row,getCarried(),right)==0)return false;
                if(getCarried().isEmpty())setCarried(ItemStack.EMPTY);
            }
            site.changed();
        } else if ((button == MOVE || button == BUILD) && getCarried().isEmpty()) {
            site.action(button);
            return true;
        } else return false;
        broadcastChanges();
        return true;
    }
    @Override public ItemStack quickMoveStack(Player p, int index) {
        if (site == null || !site.valid(p) || site.status() == Status.REFUND || index < 0 || index >= 36)
            return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        var from = slot.getItem();
        for (int i = 0; i < materials.size(); i++) {
            if (site.kit().deposit(i, from, false) > 0) {
                if (from.isEmpty()) slot.set(ItemStack.EMPTY);
                slot.setChanged();
                site.changed();
                broadcastChanges();
                break;
            }
        }
        return ItemStack.EMPTY;
    }
}
