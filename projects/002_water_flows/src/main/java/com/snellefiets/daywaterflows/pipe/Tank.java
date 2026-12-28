package com.snellefiets.daywaterflows.pipe;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidHandler;

import com.snellefiets.daylib.api.WorldLiquid;
import com.snellefiets.daywaterflows.DayWaterFlows;
import com.snellefiets.daywaterflows.flow.FlowingLiquid;
import com.snellefiets.daywaterflows.flow.FlowingLiquids;

/** A tank or a machine of any mod. Always exactly 125 L are moved, never less. */
public final class Tank implements Counterpart {

    private static final int AMOUNT = WorldLiquid.LITERS_PER_STEP;
    /** Devices that have already been in the log. */
    private static final Set<String> REPORTED = new HashSet<>();
    private static final Set<String> REPORTED_WITH_LOSS = new HashSet<>();

    private final IFluidHandler tank;
    private final ForgeDirection side;
    /** Only these are used. */
    private final List<Fluid> allowed;

    /** @param side the side of the tank that faces the opening */
    Tank(IFluidHandler tank, ForgeDirection side, List<Fluid> allowed) {
        this.tank = tank;
        this.side = side;
        this.allowed = allowed;
    }

    /**
     * With everything that is on the list.
     *
     * @param side the side of the tank where something should go in or out
     */
    public static Tank at(IFluidHandler tank, ForgeDirection side) {
        List<Fluid> allowed = new ArrayList<>();
        for (FlowingLiquid liquid : FlowingLiquids.all()) {
            Fluid fluid = FluidRegistry.getFluid(liquid.name);
            if (fluid != null) {
                allowed.add(fluid);
            }
        }
        return new Tank(tank, side, allowed);
    }

    @Override
    public PipeEndState obstacle() {
        return null;
    }

    @Override
    public String offers(String only) {
        for (Fluid fluid : allowed) {
            if (matches(fluid, only) && drain(fluid, AMOUNT, false) == AMOUNT) {
                return fluid.getName();
            }
        }
        return null;
    }

    @Override
    public boolean give(String liquid) {
        Fluid fluid = fluid(liquid);
        if (fluid == null || drain(fluid, AMOUNT, false) != AMOUNT) {
            return false;
        }
        int received = drain(fluid, AMOUNT, true);
        if (received == AMOUNT) {
            return true;
        }
        int returned = fill(fluid, received, true);
        report("gave", received, received - returned);
        return false;
    }

    @Override
    public boolean fits(String only) {
        for (Fluid fluid : allowed) {
            if (matches(fluid, only) && fill(fluid, AMOUNT, false) == AMOUNT) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean accept(String liquid) {
        Fluid fluid = fluid(liquid);
        if (fluid == null || fill(fluid, AMOUNT, false) != AMOUNT) {
            return false;
        }
        int taken = fill(fluid, AMOUNT, true);
        if (taken == AMOUNT) {
            return true;
        }
        int returned = taken > 0 ? drain(fluid, taken, true) : 0;
        report("took", taken, taken - returned);
        return false;
    }

    /** @return this many L come out, 0 also if it is something else */
    private int drain(Fluid fluid, int liters, boolean doDrain) {
        FluidStack taken = tank.drain(side, new FluidStack(fluid, liters), doDrain);
        return taken != null && taken.getFluid() == fluid ? taken.amount : 0;
    }

    private int fill(Fluid fluid, int liters, boolean doFill) {
        return liters <= 0 ? 0 : tank.fill(side, new FluidStack(fluid, liters), doFill);
    }

    private Fluid fluid(String name) {
        for (Fluid fluid : allowed) {
            if (matches(fluid, name)) {
                return fluid;
            }
        }
        return null;
    }

    private static boolean matches(Fluid fluid, String name) {
        return name == null || name.equals(fluid.getName());
    }

    /**
     * It first promised 125 L and then did not keep to it.
     *
     * @param notReturned this many of these liters could not be moved back either
     */
    private void report(String did, int liters, int notReturned) {
        String name = tank.getClass()
            .getName();
        if (notReturned != 0 && REPORTED_WITH_LOSS.add(name)) {
            DayWaterFlows.LOG.warn(
                "{} promised {} L but {} {} L. {} L of it did not come back.",
                name,
                AMOUNT,
                did,
                liters,
                notReturned);
        } else if (notReturned == 0 && REPORTED.add(name)) {
            DayWaterFlows.LOG.warn("{} promised {} L but {} {} L. Nothing was moved.", name, AMOUNT, did, liters);
        }
    }
}
