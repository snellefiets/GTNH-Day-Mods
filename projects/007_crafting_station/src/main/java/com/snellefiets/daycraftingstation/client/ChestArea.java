package com.snellefiets.daycraftingstation.client;

import java.awt.Point;
import java.util.HashMap;
import java.util.Map;

import net.minecraft.inventory.Slot;

import tconstruct.tools.gui.ChestSlot;
import tconstruct.tools.gui.CraftingStationGui;

/** The part of the window that shows the chests. */
final class ChestArea {

    private ChestArea() {}

    /**
     * Tinkers puts the whole window back to its first size and place for this. Another mod may have made it higher or
     * moved
     * it, for example to show a backpack in it, and does not notice. So everything outside the chest area stays.
     */
    static void renew(CraftingStationGui window) {
        int top = window.guiTop;
        int height = window.ySize;
        Map<Slot, Point> others = new HashMap<>();
        for (Slot slot : window.inventorySlots.inventorySlots) {
            if (!(slot instanceof ChestSlot)) others.put(slot, new Point(slot.xDisplayPosition, slot.yDisplayPosition));
        }
        window.updateChest();
        window.guiTop = top;
        window.ySize = height;
        others.forEach((slot, place) -> {
            slot.xDisplayPosition = place.x;
            slot.yDisplayPosition = place.y;
        });
    }
}
