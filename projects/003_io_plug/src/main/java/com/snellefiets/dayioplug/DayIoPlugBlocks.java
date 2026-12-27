package com.snellefiets.dayioplug;

import com.snellefiets.dayioplug.plug.BlockIoPlug;
import com.snellefiets.dayioplug.plug.TileIoPlug;

import cpw.mods.fml.common.registry.GameRegistry;

/** The one block of the mod. Its name is in the save and is final once a world has been played. */
public final class DayIoPlugBlocks {

    public static final String IOPLUG = "ioplug";

    public static BlockIoPlug ioplug;

    private DayIoPlugBlocks() {}

    static void register() {
        ioplug = new BlockIoPlug();
        GameRegistry.registerBlock(ioplug, IOPLUG);
        GameRegistry.registerTileEntity(TileIoPlug.class, DayIoPlug.MOD_ID + ":" + IOPLUG);
    }
}
