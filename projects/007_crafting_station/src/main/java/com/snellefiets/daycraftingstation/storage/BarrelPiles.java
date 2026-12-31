package com.snellefiets.daycraftingstation.storage;

import net.minecraft.tileentity.TileEntity;

import mcp.mobius.betterbarrels.common.blocks.IBarrelStorage;
import mcp.mobius.betterbarrels.common.blocks.TileEntityBarrel;

/** What is in a barrel of JABBA. Only load this class if the block is one. */
final class BarrelPiles {

    private BarrelPiles() {}

    static void add(TileEntity block, PileList list) {
        IBarrelStorage storage = ((TileEntityBarrel) block).getStorage();
        if (!storage.hasItem()) return;
        list.add(
            storage,
            new Pile(
                storage.getItem()
                    .copy(),
                storage.getAmount()));
    }
}
