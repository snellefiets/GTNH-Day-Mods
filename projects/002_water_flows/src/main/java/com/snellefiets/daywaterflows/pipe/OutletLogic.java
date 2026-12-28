package com.snellefiets.daywaterflows.pipe;

import com.snellefiets.daylib.api.WorldLiquid;

/**
 * Collects what comes out of the pipes and places whole steps in front of the opening. A rest below one step waits in
 * the tank. Does not know Minecraft.
 */
final class OutletLogic {

    private static final int STEP = WorldLiquid.LITERS_PER_STEP;

    final SmallTank buffer = new SmallTank();
    private final Throughput throughput = new Throughput();
    private final IPipeSettings settings;

    OutletLogic(IPipeSettings settings) {
        this.settings = settings;
    }

    /**
     * A pipe wants to give something.
     *
     * @param amount pipes of GregTech also ask with the largest number there is
     * @param doFill with {@code false} nothing changes
     * @return this many L fit
     */
    int fill(String liquid, int amount, boolean doFill) {
        int accepted = settings.isRunning(liquid) ? Math.min(amount, buffer.room(liquid)) : 0;
        if (accepted <= 0) {
            return 0;
        }
        if (doFill) {
            buffer.add(liquid, accepted);
        }
        return accepted;
    }

    /**
     * One cycle.
     *
     * @return this many steps went out, at most as many as fit into the tank
     */
    int work(Counterpart inFront) {
        String liquid = buffer.liquid();
        int placed = 0;
        if (liquid != null && settings.isRunning(liquid) && inFront.obstacle() == null) {
            while (buffer.liters() >= STEP && inFront.accept(liquid)) {
                buffer.remove(STEP);
                placed++;
            }
        }
        throughput.add(placed);
        return placed;
    }

    PipeEndReport report(Counterpart inFront) {
        return new PipeEndReport(state(inFront), throughput.litersPerSecond(settings));
    }

    /** If several apply, the first one counts. */
    private PipeEndState state(Counterpart inFront) {
        String liquid = buffer.liquid();
        if (!settings.isRunning() || liquid != null && !settings.isRunning(liquid)) {
            return PipeEndState.OFF;
        }
        if (inFront.obstacle() != null) {
            return inFront.obstacle();
        }
        if (throughput.sum() > 0) {
            return PipeEndState.RUNNING;
        }
        if (buffer.liters() < STEP) {
            return PipeEndState.WAITING;
        }
        return inFront.fits(liquid) ? PipeEndState.RUNNING : PipeEndState.FULL;
    }
}
