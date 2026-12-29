package com.snellefiets.daywaterflows.gaps;

import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import gregtech.api.GregTechAPI;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.metatileentity.MetaPipeEntity;

/** Pipes, cables and frames of GregTech have gaps on every side without a cover. Machines have none. */
final class GregTechGaps {

    /** In the order of {@link com.snellefiets.daywaterflows.flow.Sides}. */
    private static final ForgeDirection[] SIDES = { ForgeDirection.WEST, ForgeDirection.EAST, ForgeDirection.NORTH,
        ForgeDirection.SOUTH, ForgeDirection.DOWN, ForgeDirection.UP };
    /** The thickest pipes fill their block. */
    private static final float FULL_THICKNESS = 1;

    private GregTechGaps() {}

    static boolean knows(Block block) {
        return block == GregTechAPI.sBlockMachines || block == GregTechAPI.sBlockFrames;
    }

    static boolean isOpen(World world, int x, int y, int z, int side) {
        TileEntity tile = world.getTileEntity(x, y, z);
        if (!(tile instanceof IGregTechTileEntity)) {
            // A frame only becomes a machine when it gets a cover
            return world.getBlock(x, y, z) == GregTechAPI.sBlockFrames;
        }
        IGregTechTileEntity machine = (IGregTechTileEntity) tile;
        return machine.getMetaTileEntity() instanceof MetaPipeEntity pipe
            && pipe.getCollisionThickness() < FULL_THICKNESS
            && !machine.hasCoverAtSide(SIDES[side]);
    }
}
