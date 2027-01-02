package com.snellefiets.dayblocklabels.client;

import net.minecraft.tileentity.TileEntity;

import cpw.mods.ironchest.TileEntityIronChest;

/** Only use it if Iron Chests is there. */
final class IronChestLid {

    private IronChestLid() {}

    static boolean isOpen(TileEntity te) {
        return te instanceof TileEntityIronChest chest && (chest.lidAngle > 0 || chest.prevLidAngle > 0);
    }
}
