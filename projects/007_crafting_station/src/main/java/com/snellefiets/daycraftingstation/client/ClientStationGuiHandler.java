package com.snellefiets.daycraftingstation.client;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import org.jetbrains.annotations.Nullable;

import com.snellefiets.daycraftingstation.network.StationOpened;
import com.snellefiets.daycraftingstation.station.StationContainer;
import com.snellefiets.daycraftingstation.station.StationStandIn;
import com.snellefiets.daycraftingstation.storage.StorageMirror;

import cpw.mods.fml.common.network.IGuiHandler;
import tconstruct.tools.gui.CraftingStationGui;
import tconstruct.tools.logic.CraftingStationLogic;

/**
 * Opens the window of the Crafting Station on the client. It stays exactly the one from Tinkers, that is how NEI
 * recognizes it.
 */
public final class ClientStationGuiHandler implements IGuiHandler {

    /** Always comes from the server right before the window. */
    @Nullable
    private StationOpened announced;

    public void receive(StationOpened message) {
        announced = message;
    }

    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        StationOpened opened = announced;
        announced = null;
        if (opened == null || opened.x != x || opened.y != y || opened.z != z) return null;
        if (!(world.getTileEntity(x, y, z) instanceof CraftingStationLogic real)) return null;
        StorageMirror storage = opened.layout == null ? null
            : new StorageMirror(opened.layout, TabBuilder.build(world, x, y, z, player, opened.layout));
        StationStandIn station = new StationStandIn(real, storage, opened.toolStation, opened.clickIntoGrid);
        CraftingStationGui window = new CraftingStationGui(player.inventory, station, world, x, y, z);
        ((StationContainer) window.inventorySlots).connect(
            code -> Minecraft.getMinecraft().playerController.sendEnchantPacket(window.inventorySlots.windowId, code));
        return window;
    }

    /** The server does that for itself. */
    @Override
    public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        return null;
    }
}
