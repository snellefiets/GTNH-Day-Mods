package com.snellefiets.dayioplug.device;

import java.util.BitSet;

import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTankInfo;

/** What {@link Findings} may ask a device to learn what is input and what is output. */
interface Questions {

    /** Does the device name its slots itself? null = no, they have to be found out. */
    SlotMap fixedSlots();

    /** Is it certain from the start that no slot accepts anything? */
    boolean neverAccepts();

    /** Slots that the device makes accessible on any side. */
    BitSet reachable();

    ItemStack contents(int slot);

    boolean canInsert(int slot, ItemStack stack);

    boolean canExtract(int slot, ItemStack stack);

    /** Does the device tell anything about fluids yet? */
    boolean answersYet();

    FluidTankInfo[] allTanks();

    /** The tanks something might come out of. Whether it does is what the question is about. */
    FluidTankInfo[] possibleOutputTanks();

    boolean canInsertFluid(Fluid fluid);

    boolean canExtractFluid(FluidStack contents);
}
