package com.snellefiets.dayioplug.device;

import net.minecraft.inventory.IInventory;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.world.World;
import net.minecraftforge.fluids.IFluidHandler;

import com.snellefiets.dayioplug.plug.TileIoPlug;

import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;

/** Finds the device right behind the back of a plug. Never loads a chunk. */
public final class DeviceFinder {

    private DeviceFinder() {}

    /**
     * @param lastType the device type the plug has remembered
     * @return null if there is no inventory and no tank, or if that is not certain
     */
    public static Device find(World world, int x, int y, int z, String lastType) {
        if (!world.blockExists(x, y, z)) return null;
        TileEntity tile = world.getTileEntity(x, y, z);
        if (tile == null || tile.isInvalid() || tile instanceof TileIoPlug) return null;
        if (!(tile instanceof IInventory) && !(tile instanceof IFluidHandler)) return null;

        if (tile instanceof TileEntityChest chest) return chest(chest, lastType);
        IMetaTileEntity machine = null;
        if (tile instanceof IGregTechTileEntity gregTech) {
            machine = gregTech.getMetaTileEntity();
            // Is only just being placed
            if (machine == null) return null;
            // From outside no slot could be reached. The FurnaceFinder finds the right way in
            if (FurnacePlan.of(machine) != null) return null;
        }
        return new NeighborDevice(tile, null, machine);
    }

    private static Device chest(TileEntityChest chest, String lastType) {
        TileEntityChest partner = Chests.partner(chest);
        // If it was a double chest last time and the other half is not loaded, the plug waits for it
        if (partner == null && Chests.neighborMissing(chest)
            && lastType.equals(NeighborDevice.type(chest, null, 2 * chest.getSizeInventory()))) {
            return null;
        }
        return new NeighborDevice(chest, partner, null);
    }
}
