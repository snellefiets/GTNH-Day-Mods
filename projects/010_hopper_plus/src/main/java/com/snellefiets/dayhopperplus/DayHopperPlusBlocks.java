package com.snellefiets.dayhopperplus;

import net.minecraft.block.Block;

import com.snellefiets.dayhopperplus.hopper.BlockHopperPlus;
import com.snellefiets.dayhopperplus.hopper.TileHopperPlus;

import cpw.mods.fml.common.registry.GameRegistry;

/** The only block of the mod. Its name is part of the save and final once a world has been played. */
public final class DayHopperPlusBlocks {

    public static final String HOPPER_PLUS = "hopper_plus";

    public static Block hopperPlus;

    private DayHopperPlusBlocks() {}

    static void register() {
        hopperPlus = new BlockHopperPlus();
        GameRegistry.registerBlock(hopperPlus, HOPPER_PLUS);
        GameRegistry.registerTileEntity(TileHopperPlus.class, DayHopperPlus.MOD_ID + ":" + HOPPER_PLUS);
    }
}
