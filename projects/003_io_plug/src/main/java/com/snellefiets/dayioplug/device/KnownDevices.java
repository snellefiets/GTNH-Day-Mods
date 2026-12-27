package com.snellefiets.dayioplug.device;

import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.fluids.FluidTankInfo;

import cpw.mods.fml.common.Loader;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.metatileentity.implementations.MTEBasicMachine;
import gregtech.api.metatileentity.implementations.MTEBasicTank;
import gregtech.api.metatileentity.implementations.MTEHatchOutputBus;
import gregtech.common.tileentities.machines.outputme.MTEHatchOutputBusME;

/** Everything the plug knows about particular devices of other mods. All others it has to ask. */
final class KnownDevices {

    private static final boolean HAS_ENDER_IO = Loader.isModLoaded("EnderIO");

    /**
     * From Avaritiaddons. Its last slot is only for dropping things in, what goes in there is in another slot
     * afterwards.
     */
    private static final String INFINITY_CHEST = "wanion.avaritiaddons.block.chest.infinity.TileEntityInfinityChest";

    /** Devices from GregTech tell nothing about fluids in the first ticks after loading. */
    private static final int STARTUP_TICKS = 5;

    private static final FluidTankInfo[] NO_TANKS = {};

    private KnownDevices() {}

    /** @return null if the plug has to find out itself what is input and what is output */
    static SlotMap fixedSlots(TileEntity tile, IMetaTileEntity machine, int slotCount) {
        if (machine instanceof MTEBasicMachine m) {
            return SlotMap.fixed(m.getInputSlot(), m.mInputSlotCount, m.getOutputSlot(), m.mOutputItems.length);
        }
        if (INFINITY_CHEST.equals(
            tile.getClass()
                .getName())) {
            return SlotMap.fixed(0, slotCount - 1, 0, slotCount - 1);
        }
        return HAS_ENDER_IO ? EnderSlots.of(tile) : null;
    }

    /** An Output Bus only gives. The one for ME has a slot for the storage cell. */
    static boolean neverAccepts(IMetaTileEntity machine) {
        return machine instanceof MTEHatchOutputBus && !(machine instanceof MTEHatchOutputBusME);
    }

    static boolean isStartingUp(TileEntity tile) {
        return tile instanceof IGregTechTileEntity gregTech && gregTech.getTimer() <= STARTUP_TICKS;
    }

    /** @return the machine if it keeps ingredient and result in separate tanks, otherwise null */
    static MTEBasicTank withSeparateTanks(IMetaTileEntity machine) {
        return machine instanceof MTEBasicTank gregTech && gregTech.isDrainableStackSeparate() ? gregTech : null;
    }

    /** The tank with the result, none if the machine never makes any fluid. */
    static FluidTankInfo[] resultTank(MTEBasicTank machine) {
        if (machine.getCapacity() <= 0 || !makesFluid(machine)) return NO_TANKS;
        return new FluidTankInfo[] { new FluidTankInfo(machine.getDrainableStack(), machine.getCapacity()) };
    }

    private static boolean makesFluid(MTEBasicTank machine) {
        return !(machine instanceof MTEBasicMachine m) || m.getRecipeMap() == null
            || m.getRecipeMap()
                .getFrontend()
                .getUIProperties().maxFluidOutputs > 0;
    }
}
