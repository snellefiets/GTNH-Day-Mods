package com.snellefiets.daycraftingstation.client;

import net.minecraftforge.client.event.GuiScreenEvent;

import com.snellefiets.daycraftingstation.station.StationContainer;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import tconstruct.tools.gui.CraftingStationGui;

/** If something lands in a free slot, this appends the slot to the list before the next frame is drawn. */
public final class NewlyFilledSlots {

    @SubscribeEvent
    public void beforeDrawing(GuiScreenEvent.DrawScreenEvent.Pre event) {
        if (!(event.gui instanceof CraftingStationGui window)) return;
        if (!(window.inventorySlots instanceof StationContainer container)) return;
        if (container.showNewlyFilled()) ChestArea.renew(window);
    }
}
