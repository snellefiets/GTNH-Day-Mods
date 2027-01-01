package com.snellefiets.dayblocklabels.window;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import com.snellefiets.dayblocklabels.DayBlockLabels;
import com.snellefiets.dayblocklabels.label.TileLabel;

import cpw.mods.fml.common.network.IGuiHandler;

/** The number of the window is the side of the label. */
public final class WindowHandler implements IGuiHandler {

    @Override
    public Object getServerGuiElement(int side, EntityPlayer player, World world, int x, int y, int z) {
        return container(side, player, world, x, y, z);
    }

    @Override
    public Object getClientGuiElement(int side, EntityPlayer player, World world, int x, int y, int z) {
        LabelContainer container = container(side, player, world, x, y, z);
        return container == null ? null : DayBlockLabels.proxy.window(container);
    }

    private static LabelContainer container(int side, EntityPlayer player, World world, int x, int y, int z) {
        return world.getTileEntity(x, y, z) instanceof TileLabel tile && tile.label(side) != null
            ? new LabelContainer(player.inventory, tile, side)
            : null;
    }
}
