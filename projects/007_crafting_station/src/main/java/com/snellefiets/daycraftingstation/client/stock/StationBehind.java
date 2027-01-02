package com.snellefiets.daycraftingstation.client.stock;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraftforge.client.event.GuiScreenEvent;

import com.snellefiets.daycraftingstation.station.StationContainer;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * Minecraft takes a recipe for the open window and then drops what the server says about the station behind it. The
 * amounts would stand still, although the station is still open on the server.
 */
public final class StationBehind {

    @SubscribeEvent
    public void onOpened(GuiScreenEvent.InitGuiEvent.Post event) {
        GuiContainer source = SourceWindow.of(event.gui);
        if (source == null || source == event.gui || !(source.inventorySlots instanceof StationContainer)) return;
        Minecraft.getMinecraft().thePlayer.openContainer = source.inventorySlots;
    }
}
