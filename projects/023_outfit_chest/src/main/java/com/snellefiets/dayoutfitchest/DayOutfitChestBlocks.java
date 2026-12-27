package com.snellefiets.dayoutfitchest;

import net.minecraft.block.Block;

import com.snellefiets.dayoutfitchest.chest.BlockOutfitChest;
import com.snellefiets.dayoutfitchest.chest.TileOutfitChest;

import cpw.mods.fml.common.registry.GameRegistry;

/** The only block of the mod. Its name is part of the save and final once a world has been played. */
public final class DayOutfitChestBlocks {

    public static final String OUTFIT_CHEST = "outfit_chest";
    public static final String NAME = "tile." + DayOutfitChest.MOD_ID + "." + OUTFIT_CHEST + ".name";

    public static Block outfitChest;

    private DayOutfitChestBlocks() {}

    static void register() {
        outfitChest = new BlockOutfitChest();
        GameRegistry.registerBlock(outfitChest, OUTFIT_CHEST);
        GameRegistry.registerTileEntity(TileOutfitChest.class, DayOutfitChest.MOD_ID + ":" + OUTFIT_CHEST);
    }
}
