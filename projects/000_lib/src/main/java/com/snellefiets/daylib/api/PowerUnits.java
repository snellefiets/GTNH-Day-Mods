package com.snellefiets.daylib.api;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/** Finds the power units that supply a device. */
public final class PowerUnits {

    private PowerUnits() {}

    /**
     * Every power unit that touches this block, no matter which of its sides does. Looks at the 6 neighbours only and
     * loads no chunks.
     */
    public static List<IPowerUnit> touching(World world, int x, int y, int z) {
        List<IPowerUnit> found = new ArrayList<>();
        for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
            int nx = x + side.offsetX;
            int ny = y + side.offsetY;
            int nz = z + side.offsetZ;
            if (world.blockExists(nx, ny, nz) && world.getTileEntity(nx, ny, nz) instanceof IPowerUnit unit) {
                found.add(unit);
            }
        }
        return found;
    }
}
