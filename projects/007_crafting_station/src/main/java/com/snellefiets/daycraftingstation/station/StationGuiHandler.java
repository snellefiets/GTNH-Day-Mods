package com.snellefiets.daycraftingstation.station;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.snellefiets.daycraftingstation.network.BulkContents;
import com.snellefiets.daycraftingstation.network.Network;
import com.snellefiets.daycraftingstation.network.StationOpened;
import com.snellefiets.daycraftingstation.storage.CombinedStorage;
import com.snellefiets.daycraftingstation.storage.ConnectedChests;

import cpw.mods.fml.common.network.IGuiHandler;
import tconstruct.tools.logic.CraftingStationLogic;
import tconstruct.tools.logic.ToolStationLogic;
import tconstruct.util.config.PHConstruct;

/** Opens the Crafting Station on the server, instead of Tinkers. */
public final class StationGuiHandler implements IGuiHandler {

    /** Tinkers opens the Crafting Station under this number, as a block and as a slab. */
    public static final int CRAFTING_STATION = 11;

    @Override
    public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        if (!(world.getTileEntity(x, y, z) instanceof CraftingStationLogic real)) return null;
        ConnectedChests storage = ConnectedChests.find(world, x, y, z, player);
        boolean toolStation = isToolStationAdjacent(world, x, y, z);
        boolean clickIntoGrid = PHConstruct.craftingStationShiftClickToGrid;
        // Has to arrive before the window, the client builds the window from it
        if (player instanceof EntityPlayerMP playerMP) {
            CombinedStorage.Layout layout = storage == null ? null : storage.layout;
            Network.CHANNEL.sendTo(new StationOpened(x, y, z, toolStation, clickIntoGrid, layout), playerMP);
            if (storage != null) {
                storage.reportBulkContents(piles -> Network.CHANNEL.sendTo(new BulkContents(piles), playerMP));
            }
        }
        return new StationStandIn(real, storage, toolStation, clickIntoGrid)
            .getGuiContainer(player.inventory, world, x, y, z);
    }

    /** Then the window shows the stats of the tool on the right, as with Tinkers. */
    private static boolean isToolStationAdjacent(World world, int x, int y, int z) {
        for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
            TileEntity neighbor = world.getTileEntity(x + side.offsetX, y + side.offsetY, z + side.offsetZ);
            if (neighbor instanceof ToolStationLogic) return true;
        }
        return false;
    }

    /** The client does that for itself. */
    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        return null;
    }
}
