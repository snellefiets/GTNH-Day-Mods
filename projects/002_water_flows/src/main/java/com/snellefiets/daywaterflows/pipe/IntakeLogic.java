package com.snellefiets.daywaterflows.pipe;

import java.util.List;

import com.snellefiets.daylib.api.IPowerUnit;
import com.snellefiets.daylib.api.IdleReason;
import com.snellefiets.daylib.api.WorldLiquid;

/** Takes steps into the tank of the intake and lets the units pay for them. Does not know Minecraft. */
final class IntakeLogic {

    private static final int STEP = WorldLiquid.LITERS_PER_STEP;

    final SmallTank buffer = new SmallTank();
    private final Throughput throughput = new Throughput();
    private final IPipeSettings settings;

    IntakeLogic(IPipeSettings settings) {
        this.settings = settings;
    }

    /**
     * One cycle.
     *
     * @param connected is there a pipe anywhere that accepts something?
     * @return this many steps came in
     */
    int work(Counterpart inFront, List<IPowerUnit> units, boolean connected) {
        int taken = connected && settings.isRunning() && inFront.obstacle() == null ? takeIn(inFront, units) : 0;
        throughput.add(taken);
        return taken;
    }

    /** One step per unit. It is only paid once the step is really there. */
    private int takeIn(Counterpart inFront, List<IPowerUnit> units) {
        int taken = 0;
        for (IPowerUnit unit : units) {
            if (!canPay(unit)) {
                continue;
            }
            String liquid = inFront.offers(buffer.liquid());
            if (liquid == null || !settings.isRunning(liquid) || buffer.room(liquid) < STEP || !inFront.give(liquid)) {
                break;
            }
            unit.drawEU(settings.euPerStep());
            buffer.add(liquid, STEP);
            taken++;
        }
        return taken;
    }

    PipeEndReport report(Counterpart inFront, List<IPowerUnit> units, boolean connected) {
        return new PipeEndReport(state(inFront, units, connected), throughput.litersPerSecond(settings));
    }

    /** If several apply, the first one counts. */
    private PipeEndState state(Counterpart inFront, List<IPowerUnit> units, boolean connected) {
        PipeEndState obstacle = inFront.obstacle();
        String offer = obstacle == null ? inFront.offers(buffer.liquid()) : null;
        String liquid = buffer.liquid() == null ? offer : buffer.liquid();
        if (!settings.isRunning() || liquid != null && !settings.isRunning(liquid)) {
            return PipeEndState.OFF;
        }
        if (obstacle != null) {
            return obstacle;
        }
        if (!connected) {
            return PipeEndState.NO_PIPE;
        }
        if (units.isEmpty()) {
            return PipeEndState.NO_UNIT;
        }
        if (throughput.sum() > 0) {
            return PipeEndState.RUNNING;
        }
        if (liquid != null && buffer.room(liquid) < STEP) {
            return PipeEndState.PIPES_FULL;
        }
        PipeEndState powerProblem = powerProblem(units);
        if (powerProblem != null) {
            return powerProblem;
        }
        return offer == null ? PipeEndState.SOURCE_EMPTY : PipeEndState.RUNNING;
    }

    /** At least one must have enough for a step. */
    private PipeEndState powerProblem(List<IPowerUnit> units) {
        boolean allOff = true;
        for (IPowerUnit unit : units) {
            if (canPay(unit)) {
                return null;
            }
            allOff &= !isOn(unit);
        }
        return allOff ? PipeEndState.UNIT_OFF : PipeEndState.NO_STEAM;
    }

    private boolean canPay(IPowerUnit unit) {
        return isOn(unit) && unit.availableEU() >= settings.euPerStep();
    }

    /** A unit without steam still counts as switched on. */
    private static boolean isOn(IPowerUnit unit) {
        IdleReason idleReason = unit.idleReason();
        return idleReason != IdleReason.REDSTONE && idleReason != IdleReason.VENT_BLOCKED;
    }
}
