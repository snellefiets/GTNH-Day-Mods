package com.snellefiets.dayioplug.pipe;

import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidHandler;

import com.snellefiets.dayioplug.plug.TileIoPlug;

import gregtech.api.metatileentity.implementations.MTEFluidPipe;

/** As with items: the plug pushes into pipes from GregTech, all others get the contents themselves. */
public final class FluidOutput {

    private FluidOutput() {}

    /** As much as fits into the pipe. That is enough for one second of full flow. */
    public static void push(TileIoPlug plug) {
        ForgeDirection hole = plug.hole();
        ForgeDirection pipeSide = hole.getOpposite();
        MTEFluidPipe pipe = PipeGuard.fluidPipe(plug, hole);
        if (pipe == null || !pipe.isConnectedAtSide(pipeSide)) return;
        IFluidHandler target = pipe.getBaseMetaTileEntity();
        FluidStack offer = plug.drain(hole, Integer.MAX_VALUE, false);
        int fits = offer == null ? 0 : target.fill(pipeSide, offer, false);
        if (fits <= 0) return;
        FluidStack taken = plug.drain(hole, fits, true);
        if (taken != null) target.fill(pipeSide, taken, true);
    }
}
