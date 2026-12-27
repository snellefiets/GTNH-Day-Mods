package com.snellefiets.dayioplug.device;

import net.minecraft.block.Block;
import net.minecraftforge.common.util.ForgeDirection;

import gregtech.api.GregTechAPI;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.common.tileentities.machines.multi.MTEBrickedBlastFurnace;
import gregtech.common.tileentities.machines.multi.MTECokeOven;

/**
 * The two furnaces from GregTech that are made of nothing but bricks on the outside. Both are 3 wide and 3 deep, the
 * controller is at the front in the middle. All heights count from there.
 */
enum FurnacePlan {

    BLAST_FURNACE(2, 2, 3, 3),
    COKE_OVEN(1, 0, 1, 1);

    /** In both, the floor is one row lower. */
    private static final int FLOOR = -1;

    private final int ceiling;
    /** From the height of the controller up to here the middle is hollow. */
    private final int hollowUpTo;
    /** The slots for the ingredients come first, then those for the result. */
    final int inputs;
    final int outputs;

    FurnacePlan(int ceiling, int hollowUpTo, int inputs, int outputs) {
        this.ceiling = ceiling;
        this.hollowUpTo = hollowUpTo;
        this.inputs = inputs;
        this.outputs = outputs;
    }

    /** null = neither of the two furnaces. */
    static FurnacePlan of(IMetaTileEntity machine) {
        if (machine instanceof MTEBrickedBlastFurnace) return BLAST_FURNACE;
        return machine instanceof MTECokeOven ? COKE_OVEN : null;
    }

    /** The wall is made of this brick. */
    boolean isBrick(Block block, int meta) {
        return this == BLAST_FURNACE ? block == GregTechAPI.sBlockCasings4 && meta == 15
            : block == GregTechAPI.sBlockCasings12 && meta == 0;
    }

    /**
     * Does this place belong to the furnace, as wall or as controller?
     *
     * @param front the controller faces this way
     * @param dx    measured from the controller, the same for dy and dz
     */
    boolean contains(ForgeDirection front, int dx, int dy, int dz) {
        int depth = -(dx * front.offsetX + dz * front.offsetZ);
        int sideways = dx * front.offsetZ - dz * front.offsetX;
        if (depth < 0 || depth > 2 || Math.abs(sideways) > 1 || dy < FLOOR || dy > ceiling) return false;
        boolean center = sideways == 0 && depth == 1;
        return !center || dy < 0 || dy > hollowUpTo;
    }
}
