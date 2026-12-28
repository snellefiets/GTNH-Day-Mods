package com.snellefiets.daywaterflows.pipe;

import com.snellefiets.daylib.api.WorldLiquid;
import com.snellefiets.daywaterflows.config.PipeConfig;
import com.snellefiets.daywaterflows.flow.ExtraFeature;
import com.snellefiets.daywaterflows.flow.FlowSwitches;
import com.snellefiets.daywaterflows.flow.FlowingLiquid;
import com.snellefiets.daywaterflows.flow.FlowingLiquids;

/** Just as it is in the config right now. */
final class PipeSettings implements IPipeSettings {

    static final PipeSettings CURRENT = new PipeSettings();
    /** This many L of steam are 1 EU, as everywhere in GregTech. */
    private static final int LITERS_PER_EU = 2;
    private static final int TICKS_PER_SECOND = 20;

    private PipeSettings() {}

    @Override
    public boolean isRunning() {
        return ExtraFeature.PIPE_ENDS.isRunning();
    }

    @Override
    public boolean isRunning(String name) {
        FlowingLiquid liquid = FlowingLiquids.of(name);
        return isRunning() && liquid != null && FlowSwitches.isSwitchedOn(liquid);
    }

    /** Rounded up. There is no half EU. */
    @Override
    public long euPerStep() {
        return euFor(PipeConfig.steamPerStep);
    }

    static long euFor(int litersOfSteam) {
        return (litersOfSteam + LITERS_PER_EU - 1) / LITERS_PER_EU;
    }

    @Override
    public int litersPerSecond() {
        return WorldLiquid.LITERS_PER_STEP * TICKS_PER_SECOND / PipeConfig.ticksPerStep;
    }
}
