package com.snellefiets.daycreatures.seat;

import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.fluids.FluidStack;

import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.metatileentity.implementations.MTECable;
import gregtech.api.metatileentity.implementations.MTEFluidPipe;

/** Cables and pipes of GregTech. Only loaded if GregTech is there. */
final class GregTechPipes {

    /** GregTech hurts everybody who touches a pipe with something hotter or colder inside, in Kelvin. */
    private static final int HOT = 320;
    private static final int COLD = 260;

    private GregTechPipes() {}

    static boolean hurts(TileEntity tile) {
        if (!(tile instanceof IGregTechTileEntity)) return false;
        IMetaTileEntity inside = ((IGregTechTileEntity) tile).getMetaTileEntity();
        if (inside instanceof MTECable) return ((MTECable) inside).mCanShock;
        return inside instanceof MTEFluidPipe && burns((MTEFluidPipe) inside);
    }

    private static boolean burns(MTEFluidPipe pipe) {
        for (FluidStack fluid : pipe.mFluids) {
            if (fluid == null) continue;
            int temperature = fluid.getFluid()
                .getTemperature(fluid);
            if (temperature > HOT || temperature < COLD) return true;
        }
        return false;
    }
}
