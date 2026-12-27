package com.snellefiets.dayioplug.device;

import net.minecraft.tileentity.TileEntity;

import crazypants.enderio.machine.AbstractMachineEntity;
import crazypants.enderio.machine.SlotDefinition;
import crazypants.enderio.machine.buffer.TileBuffer;
import crazypants.enderio.machine.invpanel.TileInventoryPanel;
import crazypants.enderio.machine.killera.TileKillerJoe;

/**
 * Machines from EnderIO name their inputs and outputs themselves, just like those from GregTech. Asking helps little
 * with them: an empty output says no to everything. Only loaded with EnderIO.
 */
final class EnderSlots {

    private EnderSlots() {}

    /** null = with this device the plug has to ask after all. */
    static SlotMap of(TileEntity tile) {
        if (!(tile instanceof AbstractMachineEntity machine)) return null;
        SlotDefinition slots = machine.getSlotDefinition();
        int inputs = slots.getNumInputSlots();
        int firstInput = Math.max(0, slots.getMinInputSlot());
        // These two also give back what went in. They just do not name it
        if (tile instanceof TileBuffer buffer && buffer.hasInventory() || tile instanceof TileKillerJoe) {
            return SlotMap.fixed(firstInput, inputs, firstInput, inputs);
        }
        if (tile instanceof TileBuffer) return SlotMap.fixed(0, 0, 0, 0);
        if (slots.getNumOutputSlots() == 0) return null;
        // There the inputs are the crafting grid, nothing gets in from outside
        if (tile instanceof TileInventoryPanel) inputs = 0;
        return SlotMap.fixed(firstInput, inputs, slots.getMinOutputSlot(), slots.getNumOutputSlots());
    }
}
