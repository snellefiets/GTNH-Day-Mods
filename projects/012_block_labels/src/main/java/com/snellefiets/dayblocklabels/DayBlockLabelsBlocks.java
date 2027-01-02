package com.snellefiets.dayblocklabels;

import com.snellefiets.dayblocklabels.label.BlockLabel;
import com.snellefiets.dayblocklabels.label.ItemLabel;
import com.snellefiets.dayblocklabels.label.TileLabel;

import cpw.mods.fml.common.registry.GameRegistry;

/** The only block of the mod. Its name is stored in the save and is final after the first time it was played. */
public final class DayBlockLabelsBlocks {

    public static final String BLOCK_LABEL = "block_label";

    public static BlockLabel blockLabel;

    private DayBlockLabelsBlocks() {}

    static void register() {
        blockLabel = new BlockLabel();
        GameRegistry.registerBlock(blockLabel, ItemLabel.class, BLOCK_LABEL);
        GameRegistry.registerTileEntity(TileLabel.class, DayBlockLabels.MOD_ID + ":" + BLOCK_LABEL);
    }
}
