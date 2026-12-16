package com.cawfee83.mad_core.inventory;

import net.minecraft.world.phys.AABB;

/** A controller that claims an exclusive, bounded Home Zone for inventory linking. */
public interface InventoryHome {
    AABB inventoryHome();
}
