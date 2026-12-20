package com.cawfee83.mad_core.construction;

import java.util.List;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;

public class ConstructionMenu extends AbstractContainerMenu {
    public static final int MOVE = 0, CANCEL = 1, BUILD = 2, DEPOSIT = 10;
    public enum Status { CHECKING, CLEAR, BLOCKED, FOUNDATION, REFUND }
    public interface Site {
        boolean valid(Player player);
        ConstructionKit kit();
        Status status();
        void changed();
        void action(int button);
    }
    final List<ConstructionKit.Material> materials;
    final int inventoryY;
    private final Site site;
    private final SimpleContainerData data;

    public ConstructionMenu(MenuType<?> type, int id, Inventory inv, List<ConstructionKit.Material> recipe, Site site) {
        super(type, id);
        this.site = site;
        materials = recipe;
        inventoryY = recipe.size() > 6 ? 146 : 110;
        data = new SimpleContainerData(recipe.size() + 1);
        refresh();
        addDataSlots(data);
        for (int y = 0; y < 4; y++) for (int x = 0; x < 9; x++)
            addSlot(new Slot(inv, y == 3 ? x : 9 + y * 9 + x, 45 + x * 18, inventoryY + (y == 3 ? 58 : y * 18)));
    }
    private void refresh() {
        if (site == null) return;
        data.set(0, site.status().ordinal());
        for (int i = 0; i < materials.size(); i++) data.set(i + 1, site.kit().count(i));
    }
    int count(int i) { return data.get(i + 1); }
    Status status() { return Status.values()[data.get(0)]; }
    boolean ready() {
        if (status() != Status.CLEAR) return false;
        for (int i = 0; i < materials.size(); i++) if (count(i) != materials.get(i).required()) return false;
        return true;
    }
    @Override public boolean stillValid(Player p) { return site == null || site.valid(p); }
    @Override public void broadcastChanges() { refresh(); super.broadcastChanges(); }
    @Override public boolean clickMenuButton(Player p, int button) {
        if (site == null || !site.valid(p)) return false;
        if (button >= DEPOSIT && button < DEPOSIT + 2 * materials.size()) {
            if (site.status() == Status.REFUND) return false;
            if (site.kit().deposit((button - DEPOSIT) / 2, getCarried(), button % 2 == 1) == 0) return false;
            if (getCarried().isEmpty()) setCarried(ItemStack.EMPTY);
            site.changed();
            broadcastChanges();
        } else if (button >= MOVE && button <= BUILD && getCarried().isEmpty()) {
            site.action(button);
        } else return false;
        return true;
    }
    @Override public ItemStack quickMoveStack(Player p, int index) {
        if (site == null || !site.valid(p) || site.status() == Status.REFUND || index < 0 || index >= slots.size())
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
