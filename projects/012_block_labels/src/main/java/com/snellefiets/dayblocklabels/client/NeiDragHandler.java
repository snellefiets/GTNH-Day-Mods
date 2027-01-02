package com.snellefiets.dayblocklabels.client;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;

import codechicken.nei.api.API;
import codechicken.nei.api.INEIGuiHandler;

/** Drag items from NEI's list into a slot. Only use it if NEI is there. */
public final class NeiDragHandler implements INEIGuiHandler {

    private NeiDragHandler() {}

    public static void register() {
        API.registerNEIGuiHandler(new NeiDragHandler());
    }

    /** NEI keeps the item on the mouse as long as none is used up here. That way it can be dropped several times. */
    @Override
    public boolean handleDragNDrop(GuiContainer window, int mouseX, int mouseY, ItemStack dragged, int mouseButton) {
        if (mouseButton != 0 || !(window instanceof LabelWindow labelWindow)) return false;
        int slot = labelWindow.slotAt(mouseX, mouseY);
        if (slot < 0) return false;
        labelWindow.choose(slot, dragged);
        return true;
    }
}
