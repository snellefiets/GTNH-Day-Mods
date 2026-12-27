package com.snellefiets.dayioplug.device;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.snellefiets.dayioplug.DayIoPlugConfig;

import gregtech.api.GregTechAPI;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;

/**
 * Finds the furnaces whose wall contains the brick behind a plug. It searches the surroundings only once. If something
 * changes in the wall, the plug needs a new search.
 */
public final class FurnaceFinder {

    /** The controller can be at most this far away from the brick. */
    private static final int SIDEWAYS = 2;
    private static final int LOWER = 2;
    private static final int HIGHER = 1;

    private static final Comparator<int[]> BY_POSITION = Comparator.<int[]>comparingInt(center -> center[0])
        .thenComparingInt(center -> center[2])
        .thenComparingInt(center -> center[1]);

    private final World world;
    private final int plugX;
    private final int plugY;
    private final int plugZ;
    private final int x;
    private final int y;
    private final int z;

    /** All furnaces nearby, null = not searched yet. */
    private List<FurnaceDevice> nearby;

    /** @param back the brick is on this side of the plug */
    public FurnaceFinder(World world, int plugX, int plugY, int plugZ, ForgeDirection back) {
        this.world = world;
        this.plugX = plugX;
        this.plugY = plugY;
        this.plugZ = plugZ;
        x = plugX + back.offsetX;
        y = plugY + back.offsetY;
        z = plugZ + back.offsetZ;
    }

    /** Unfinished ones too, from west to east, then from north to south, then from bottom to top. */
    public List<FurnaceDevice> furnaces() {
        if (!world.blockExists(x, y, z) || !isFurnaceBlock(world.getBlock(x, y, z), world.getBlockMetadata(x, y, z))) {
            return Collections.emptyList();
        }
        if (nearby == null) nearby = find();
        nearby.forEach(FurnaceDevice::lookUpController);
        List<FurnaceDevice> furnaces = new ArrayList<>(nearby);
        furnaces.removeIf(furnace -> !furnace.hasBrick());
        furnaces.sort(Comparator.comparing(FurnaceDevice::center, BY_POSITION));
        // If a chunk is still missing, the controller may be there
        if (!world.checkChunksExist(x - SIDEWAYS, y, z - SIDEWAYS, x + SIDEWAYS, y, z + SIDEWAYS)) nearby = null;
        return furnaces;
    }

    /** Saves the search for everything that cannot belong to a furnace anyway. */
    private static boolean isFurnaceBlock(Block block, int meta) {
        if (block == GregTechAPI.sBlockMachines) return true;
        for (FurnacePlan plan : FurnacePlan.values()) {
            if (plan.isBrick(block, meta)) return true;
        }
        return false;
    }

    private List<FurnaceDevice> find() {
        List<FurnaceDevice> found = new ArrayList<>();
        for (int furnaceX = x - SIDEWAYS; furnaceX <= x + SIDEWAYS; furnaceX++) {
            for (int furnaceZ = z - SIDEWAYS; furnaceZ <= z + SIDEWAYS; furnaceZ++) {
                if (!world.blockExists(furnaceX, y, furnaceZ)) continue;
                for (int furnaceY = y - LOWER; furnaceY <= y + HIGHER; furnaceY++) {
                    FurnaceDevice furnace = furnaceAt(furnaceX, furnaceY, furnaceZ);
                    if (furnace != null) found.add(furnace);
                }
            }
        }
        return found;
    }

    private FurnaceDevice furnaceAt(int furnaceX, int furnaceY, int furnaceZ) {
        if (world.getBlock(furnaceX, furnaceY, furnaceZ) != GregTechAPI.sBlockMachines
            || !(world.getTileEntity(furnaceX, furnaceY, furnaceZ) instanceof IGregTechTileEntity tile)) {
            return null;
        }
        FurnacePlan plan = FurnacePlan.of(tile.getMetaTileEntity());
        if (plan == null || plan == FurnacePlan.BLAST_FURNACE && !DayIoPlugConfig.BrickedBlastFurnace.connectable) {
            return null;
        }
        int[] position = { furnaceX - plugX, furnaceY - plugY, furnaceZ - plugZ };
        return new FurnaceDevice(tile, plan, position, x, y, z);
    }
}
