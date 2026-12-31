package com.snellefiets.daycraftingstation.storage;

import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;

import com.jaquadro.minecraft.storagedrawers.api.storage.IDrawer;
import com.jaquadro.minecraft.storagedrawers.api.storage.IDrawerGroup;

/** What is in the drawers of Storage Drawers. Only load this class if the block is one of them. */
final class DrawerPiles {

    private DrawerPiles() {}

    /**
     * A compacting drawer has the same material as nuggets, ingots and blocks. Each counts as if all of it was that.
     */
    static void add(TileEntity block, PileList list) {
        IDrawerGroup drawers = (IDrawerGroup) block;
        for (int i = 0; i < drawers.getDrawerCount(); i++) {
            IDrawer drawer = drawers.isDrawerEnabled(i) ? drawers.getDrawer(i) : null;
            ItemStack item = drawer == null ? null : drawer.getStoredItemPrototype();
            if (item == null || item.getItem() == null) continue;
            list.add(drawer, new Pile(item.copy(), drawer.getStoredItemCount()));
        }
    }
}
