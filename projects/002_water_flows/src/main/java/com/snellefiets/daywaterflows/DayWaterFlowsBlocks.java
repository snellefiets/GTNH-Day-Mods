package com.snellefiets.daywaterflows;

import net.minecraft.tileentity.TileEntity;

import com.snellefiets.daywaterflows.pipe.BlockPipeEnd;
import com.snellefiets.daywaterflows.pipe.ItemPipeEnd;
import com.snellefiets.daywaterflows.pipe.TileWaterIntake;
import com.snellefiets.daywaterflows.pipe.TileWaterOutlet;

import cpw.mods.fml.common.registry.GameRegistry;

/** All blocks of the mod. The names are in the saved world and are final after the first time playing. */
public final class DayWaterFlowsBlocks {

    public static final String INTAKE = "water_intake";
    public static final String OUTLET = "water_outlet";

    public static BlockPipeEnd intake;
    public static BlockPipeEnd outlet;

    private DayWaterFlowsBlocks() {}

    static void register() {
        intake = block(new BlockPipeEnd(INTAKE, TileWaterIntake::new), INTAKE);
        outlet = block(new BlockPipeEnd(OUTLET, TileWaterOutlet::new), OUTLET);
        tile(TileWaterIntake.class, INTAKE);
        tile(TileWaterOutlet.class, OUTLET);
    }

    private static BlockPipeEnd block(BlockPipeEnd block, String name) {
        GameRegistry.registerBlock(block, ItemPipeEnd.class, name);
        return block;
    }

    private static void tile(Class<? extends TileEntity> type, String name) {
        GameRegistry.registerTileEntity(type, DayWaterFlows.MOD_ID + ":" + name);
    }
}
