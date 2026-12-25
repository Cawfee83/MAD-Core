package com.cawfee83.mad_core.construction;

import java.util.*;
import java.util.function.*;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.*;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.*;

/** Server-owned contributions. Never reconstruct a refund from recipe examples. */
public final class ConstructionKit {
    public record Material(String name, Item icon, int required, Predicate<ItemStack> accepts) {
        public Material {
            if (required < 1 || required > 32767) throw new IllegalArgumentException(name);
        }
        public Material(String name, Item item, int required) {
            this(name, item, required, stack -> stack.is(item));
        }
    }
    private record Entry(int row, ItemStack stack) {}
    private final List<Entry> entries = new ArrayList<>();
    public final List<Material> recipe;

    public ConstructionKit(List<Material> recipe) {
        this.recipe = List.copyOf(recipe);
        if (recipe.isEmpty() || recipe.size() > 12) throw new IllegalArgumentException("Expected 1–12 materials");
    }
    public boolean empty() { return entries.isEmpty(); }
    public int count(int row) {
        int n = 0;
        for (var e : entries) if (e.row == row) n += e.stack.getCount();
        return n;
    }
    public boolean complete() {
        for (int i = 0; i < recipe.size(); i++) if (count(i) != recipe.get(i).required) return false;
        for (var e : entries) if (e.row < 0 || e.row >= recipe.size() || !recipe.get(e.row).accepts.test(e.stack)) return false;
        return true;
    }
    public int deposit(int row, ItemStack from, boolean single) {
        var material = recipe.get(row);
        if (from.isEmpty() || !material.accepts.test(from)) return 0;
        int n = Math.min(material.required - count(row), single ? 1 : from.getCount());
        if (n <= 0) return 0;
        entries.add(new Entry(row, from.split(n)));
        return n;
    }
    // A recipe row may hold several variants. Expose one actual stack at a time.
    public ItemStack top(int row) {
        ItemStack result = ItemStack.EMPTY;
        for (var e : entries.reversed()) if (e.row == row) {
            if (result.isEmpty()) result = e.stack.copy();
            else if (ItemStack.isSameItemSameComponents(result, e.stack))
                result.grow(Math.min(e.stack.getCount(), result.getMaxStackSize() - result.getCount()));
            if (result.getCount() >= result.getMaxStackSize()) break;
        }
        return result;
    }
    public ItemStack take(int row, boolean half) {
        var result = top(row);
        if (result.isEmpty()) return result;
        if (half) result.setCount((result.getCount()+1)/2);
        int left = result.getCount();
        for (var e : entries.reversed()) if (e.row == row && ItemStack.isSameItemSameComponents(e.stack,result)) {
            int n = Math.min(left,e.stack.getCount());
            e.stack.shrink(n);
            left -= n;
            if (left == 0) break;
        }
        entries.removeIf(e -> e.stack.isEmpty());
        return result;
    }
    public boolean transfer(int row, Inventory inv) {
        int before = count(row);
        collect(inv,row);
        return before != count(row);
    }
    // Inventory.add can discard overflow for Creative players. Only transfer what fits.
    public void collect(Inventory inv) { collect(inv,-1); }
    private void collect(Inventory inv,int row) {
        for (var e : entries) {
            if (row >= 0 && e.row != row) continue;
            var from = e.stack;
            for (int pass = 0; pass < 2 && !from.isEmpty(); pass++) {
                for (int i = 0; i < inv.items.size() && !from.isEmpty(); i++) {
                    var to = inv.items.get(i);
                    if (pass == 0 && !to.isEmpty() && ItemStack.isSameItemSameComponents(to, from)) {
                        int n = Math.min(from.getCount(), to.getMaxStackSize() - to.getCount());
                        if (n > 0) { to.grow(n); from.shrink(n); }
                    } else if (pass == 1 && to.isEmpty()) {
                        inv.setItem(i, from.split(from.getMaxStackSize()));
                    }
                }
            }
        }
        entries.removeIf(e -> e.stack.isEmpty());
        inv.setChanged();
    }
    /** Call once after the building has been removed. Vanilla splits stacks and drops overflow by the player. */
    public void refundBuilding(Inventory inventory,ItemStack controller) {
        inventory.placeItemBackInInventory(controller);
        inventory.placeItemBackInInventory(new ItemStack(com.cawfee83.mad_core.MadCore.FOUNDATION_ITEM.get(),3));
        drain(inventory::placeItemBackInInventory);
    }

    public void drain(Consumer<ItemStack> drop) {
        while (!entries.isEmpty()) drop.accept(entries.removeLast().stack);
    }
    public ListTag save(HolderLookup.Provider registries) {
        var list = new ListTag();
        for (var e : entries) {
            var tag = new CompoundTag();
            tag.putInt("Row", e.row);
            tag.put("Stack", e.stack.save(registries));
            list.add(tag);
        }
        return list;
    }
    public void load(ListTag list, HolderLookup.Provider registries) {
        entries.clear();
        for (int i = 0; i < list.size(); i++) {
            var tag = list.getCompound(i);
            var stack = ItemStack.parseOptional(registries, tag.getCompound("Stack"));
            if (!stack.isEmpty()) entries.add(new Entry(tag.getInt("Row"), stack));
        }
    }
}
