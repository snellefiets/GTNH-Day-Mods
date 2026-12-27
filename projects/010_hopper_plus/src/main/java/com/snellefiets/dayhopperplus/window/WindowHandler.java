package com.snellefiets.dayhopperplus.window;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import com.snellefiets.dayhopperplus.DayHopperPlus;
import com.snellefiets.dayhopperplus.hopper.TileHopperPlus;

import cpw.mods.fml.common.network.IGuiHandler;

/** The number of the window is the number of slots that is set on the server. */
public final class WindowHandler implements IGuiHandler {

    @Override
    public Object getServerGuiElement(int slots, EntityPlayer player, World world, int x, int y, int z) {
        return world.getTileEntity(x, y, z) instanceof TileHopperPlus hopper
            ? new HopperContainer(player.inventory, hopper, slots)
            : null;
    }

    @Override
    public Object getClientGuiElement(int slots, EntityPlayer player, World world, int x, int y, int z) {
        return world.getTileEntity(x, y, z) instanceof TileHopperPlus hopper
            ? DayHopperPlus.proxy.window(player, hopper, slots)
            : null;
    }
}
