package com.snellefiets.dayoutfitchest.window;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import com.snellefiets.dayoutfitchest.DayOutfitChest;
import com.snellefiets.dayoutfitchest.chest.TileOutfitChest;

import cpw.mods.fml.common.network.IGuiHandler;

/** The mod has only one window, so its number does not matter. */
public final class WindowHandler implements IGuiHandler {

    @Override
    public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        return world.getTileEntity(x, y, z) instanceof TileOutfitChest chest ? new OutfitContainer(player, chest)
            : null;
    }

    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        return world.getTileEntity(x, y, z) instanceof TileOutfitChest chest
            ? DayOutfitChest.proxy.window(player, chest)
            : null;
    }
}
