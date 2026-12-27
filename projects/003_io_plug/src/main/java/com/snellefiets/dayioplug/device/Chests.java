package com.snellefiets.dayioplug.device;

import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryLargeChest;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * Two chests next to each other are one device with 54 slots. Minecraft does not hand out this inventory if a solid
 * block or a cat is on top, so the plug looks for the other half itself.
 */
final class Chests {

    private static final ForgeDirection[] AROUND = { ForgeDirection.WEST, ForgeDirection.EAST, ForgeDirection.NORTH,
        ForgeDirection.SOUTH };

    private Chests() {}

    /** The other half, null = there is none, or it is not loaded. */
    static TileEntityChest partner(TileEntityChest chest) {
        World world = chest.getWorldObj();
        for (ForgeDirection side : AROUND) {
            int x = chest.xCoord + side.offsetX;
            int z = chest.zCoord + side.offsetZ;
            if (world.blockExists(x, chest.yCoord, z) && world.getBlock(x, chest.yCoord, z) == chest.getBlockType()
                && world.getTileEntity(x, chest.yCoord, z) instanceof TileEntityChest other) {
                return other;
            }
        }
        return null;
    }

    /** Is a neighboring place in a chunk that is not loaded? The other half could be there. */
    static boolean neighborMissing(TileEntityChest chest) {
        for (ForgeDirection side : AROUND) {
            if (!chest.getWorldObj()
                .blockExists(chest.xCoord + side.offsetX, chest.yCoord, chest.zCoord + side.offsetZ)) {
                return true;
            }
        }
        return false;
    }

    /** Order as in the chest window: the half in the west or north comes first. */
    static IInventory combine(TileEntityChest chest, TileEntityChest partner) {
        boolean partnerFirst = partner.xCoord < chest.xCoord || partner.zCoord < chest.zCoord;
        return partnerFirst ? new InventoryLargeChest("", partner, chest) : new InventoryLargeChest("", chest, partner);
    }
}
