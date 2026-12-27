package com.snellefiets.dayioplug.device;

import java.util.Arrays;

import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;

/** Asks, fills and drains a tank like a pipe would, but on all six sides. The first one that agrees counts. */
final class TankAccess {

    private static final FluidTankInfo[] NO_TANKS = {};

    /** The plug offers this many L as a sample. Some machines refuse a drop of steam. */
    private static final int SAMPLE_LITERS = 1000;

    private final IFluidHandler tank;
    private final CrashGuard guard;

    TankAccess(IFluidHandler tank, CrashGuard guard) {
        this.tank = tank;
        this.guard = guard;
    }

    /** The tanks of the side that reports the most. */
    FluidTankInfo[] tanks() {
        FluidTankInfo[] most = NO_TANKS;
        for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
            FluidTankInfo[] tanks = guard.ask(NO_TANKS, () -> valid(tank.getTankInfo(side)));
            if (tanks.length > most.length) most = tanks;
        }
        return most;
    }

    private static FluidTankInfo[] valid(FluidTankInfo[] reported) {
        if (reported == null) return NO_TANKS;
        return Arrays.stream(reported)
            .filter(info -> info != null && info.capacity > 0)
            .toArray(FluidTankInfo[]::new);
    }

    /** What is in the first tank that holds something, null = all are empty. */
    FluidStack firstContents() {
        for (FluidTankInfo info : tanks()) {
            if (info.fluid != null && info.fluid.amount > 0) return info.fluid;
        }
        return null;
    }

    boolean canInsert(Fluid fluid) {
        return guard.ask(false, () -> fill(new FluidStack(fluid, SAMPLE_LITERS), false) > 0);
    }

    boolean canExtract(FluidStack contents) {
        return guard.ask(false, () -> take(contents, false) != null);
    }

    int fill(FluidStack inflow, boolean doIt) {
        for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
            int taken = tank.fill(side, inflow.copy(), doIt);
            if (taken > 0) return taken;
        }
        return 0;
    }

    /** Some devices can only be asked for an amount, not for a fluid. Hence two questions. */
    FluidStack take(FluidStack wanted, boolean doIt) {
        for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
            FluidStack offer = tank.drain(side, wanted.copy(), false);
            if (isWanted(offer, wanted)) return doIt ? tank.drain(side, wanted.copy(), true) : offer;
            offer = tank.drain(side, wanted.amount, false);
            if (isWanted(offer, wanted)) return doIt ? tank.drain(side, wanted.amount, true) : offer;
        }
        return null;
    }

    private static boolean isWanted(FluidStack offer, FluidStack wanted) {
        return offer != null && offer.amount > 0 && offer.isFluidEqual(wanted);
    }
}
