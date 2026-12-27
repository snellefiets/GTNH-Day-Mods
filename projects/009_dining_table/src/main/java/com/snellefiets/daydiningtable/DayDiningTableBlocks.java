package com.snellefiets.daydiningtable;

import net.minecraft.block.Block;

import com.snellefiets.daydiningtable.table.BlockDiningTable;
import com.snellefiets.daydiningtable.table.TileDiningTable;

import cpw.mods.fml.common.registry.GameRegistry;

/** The only block of the mod. Its name is part of the save and final once a world has been played. */
public final class DayDiningTableBlocks {

    public static final String DINING_TABLE = "dining_table";

    public static Block diningTable;

    private DayDiningTableBlocks() {}

    static void register() {
        diningTable = new BlockDiningTable();
        GameRegistry.registerBlock(diningTable, DINING_TABLE);
        GameRegistry.registerTileEntity(TileDiningTable.class, DayDiningTable.MOD_ID + ":" + DINING_TABLE);
    }
}
