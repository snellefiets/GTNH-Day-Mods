package com.snellefiets.daylib.player;

import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;

import com.snellefiets.daylib.api.Stage;

import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.metatileentity.implementations.MTEBasicGenerator;
import gregtech.api.metatileentity.implementations.MTEBasicMachine;
import gregtech.api.metatileentity.implementations.MTEBasicMachineBronze;
import gregtech.common.blocks.ItemMachines;
import gregtech.common.tileentities.boilers.MTEBoiler;

/** What the machines of GregTech say about how far a player has come. */
final class GregTechStages {

    private GregTechStages() {}

    static Stage of(ItemStack stack) {
        return stack != null && stack.getItem() instanceof ItemMachines ? of(ItemMachines.getMetaTileEntity(stack))
            : Stage.STONE;
    }

    static Stage of(TileEntity tile) {
        return tile instanceof IGregTechTileEntity machine ? of(machine.getMetaTileEntity()) : Stage.STONE;
    }

    /** Cables, chests and hulls do not count, they can be found as loot too. */
    private static Stage of(IMetaTileEntity machine) {
        // GregTech counts the steam machines as tier 1 and 2, so they have to be recognized by their kind
        if (machine instanceof MTEBoiler || machine instanceof MTEBasicMachineBronze) return Stage.STEAM;
        if (machine instanceof MTEBasicMachine basic) return Stage.ofTier(basic.mTier);
        if (machine instanceof MTEBasicGenerator generator) return Stage.ofTier(generator.mTier);
        return Stage.STONE;
    }
}
