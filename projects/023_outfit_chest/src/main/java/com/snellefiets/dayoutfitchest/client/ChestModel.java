package com.snellefiets.dayoutfitchest.client;

import net.minecraftforge.common.util.ForgeDirection;

import com.gtnewhorizon.gtnhlib.blockstate.properties.DirectionBlockProperty;
import com.gtnewhorizon.gtnhlib.blockstate.registry.BlockPropertyRegistry;
import com.gtnewhorizon.gtnhlib.client.model.loading.ModelRegistry;
import com.snellefiets.dayoutfitchest.DayOutfitChest;
import com.snellefiets.dayoutfitchest.DayOutfitChestBlocks;

/** Tells GTNHLib where the chest points. blockstates/outfit_chest.json assigns the model to it. */
public final class ChestModel {

    /** This much of the metadata says something about the direction. */
    private static final int DIRECTION_MASK = 7;

    private ChestModel() {}

    /** In preInit, GTNHLib looks for models after that. The block has to be registered already. */
    public static void register() {
        ModelRegistry.registerModid(DayOutfitChest.MOD_ID);
        // In the inventory you see top, south and east, that is why the front is in the south there
        BlockPropertyRegistry.registerBlockItemProperty(
            DayOutfitChestBlocks.outfitChest,
            DirectionBlockProperty.facing(DIRECTION_MASK, ForgeDirection::ordinal, ForgeDirection::getOrientation),
            ForgeDirection.SOUTH);
    }
}
