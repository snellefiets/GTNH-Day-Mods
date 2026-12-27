package com.snellefiets.daytoolstation.repair;

import net.minecraft.item.ItemStack;

import org.jetbrains.annotations.Nullable;

import tconstruct.library.modifier.IModifyable;
import tconstruct.tools.inventory.ToolStationContainer;

/** What lies in an open station. */
public final class StationContent {

    /** In the slots of the window. The material comes after it, three stacks in the Tool Station, four in the Forge. */
    private static final int TOOL = 0;
    private static final int FIRST_MATERIAL = 1;

    private StationContent() {}

    /** null = there is none that could be repaired. */
    @Nullable
    public static ItemStack tool(ToolStationContainer station) {
        ItemStack tool = station.slots[TOOL].getStack();
        return tool != null && tool.getItem() instanceof IModifyable ? tool : null;
    }

    public static ItemStack[] material(ToolStationContainer station) {
        ItemStack[] material = new ItemStack[station.slots.length - FIRST_MATERIAL];
        for (int i = 0; i < material.length; i++) material[i] = station.slots[FIRST_MATERIAL + i].getStack();
        return material;
    }
}
