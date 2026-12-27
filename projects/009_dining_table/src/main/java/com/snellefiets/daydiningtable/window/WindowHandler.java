package com.snellefiets.daydiningtable.window;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import com.snellefiets.daydiningtable.DayDiningTable;
import com.snellefiets.daydiningtable.table.TileDiningTable;

import cpw.mods.fml.common.network.IGuiHandler;

/** The mod has only one window, so its number does not matter. */
public final class WindowHandler implements IGuiHandler {

    @Override
    public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        return world.getTileEntity(x, y, z) instanceof TileDiningTable table ? new TableContainer(player, table) : null;
    }

    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        return world.getTileEntity(x, y, z) instanceof TileDiningTable table
            ? DayDiningTable.proxy.createWindow(player, table)
            : null;
    }
}
