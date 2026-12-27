package com.snellefiets.daydiningtable.client;

import net.minecraftforge.common.util.ForgeDirection;

import com.gtnewhorizon.gtnhlib.blockstate.properties.DirectionBlockProperty;
import com.gtnewhorizon.gtnhlib.blockstate.registry.BlockPropertyRegistry;
import com.gtnewhorizon.gtnhlib.client.model.loading.ModelRegistry;
import com.snellefiets.daydiningtable.DayDiningTable;
import com.snellefiets.daydiningtable.DayDiningTableBlocks;
import com.snellefiets.daydiningtable.table.BlockDiningTable;

/** Tells GTNHLib where the table points. blockstates/dining_table.json assigns the model to it. */
public final class TableModel {

    /** This much of the metadata says something about the direction. */
    private static final int DIRECTION_MASK = 7;

    private TableModel() {}

    /** In preInit, GTNHLib looks for models after that. The block has to be registered already. */
    public static void register() {
        ModelRegistry.registerModid(DayDiningTable.MOD_ID);
        // In the inventory you see top, south and east, that is why the latch is in the south there
        BlockPropertyRegistry.registerBlockItemProperty(
            DayDiningTableBlocks.diningTable,
            DirectionBlockProperty.facing(DIRECTION_MASK, ForgeDirection::ordinal, BlockDiningTable::frontSide),
            ForgeDirection.SOUTH);
    }
}
