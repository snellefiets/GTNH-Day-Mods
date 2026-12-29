package com.snellefiets.daywaterflows.flow;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

import com.snellefiets.daywaterflows.config.SwitchConfig;

/** What the mod can do apart from flowing. Each of these can be switched off on its own. */
public enum ExtraFeature {

    PUMP("pump_helper", () -> SwitchConfig.pumpHelper, on -> SwitchConfig.pumpHelper = on),
    PIPE_ENDS("pipe_ends", () -> SwitchConfig.pipes, on -> SwitchConfig.pipes = on),
    MOP_BUCKET("mop_bucket", () -> SwitchConfig.mopBucket, on -> SwitchConfig.mopBucket = on),
    LEAKY_BLOCKS("leaky_blocks", () -> SwitchConfig.leakyBlocks, on -> SwitchConfig.leakyBlocks = on);

    /** This is the name of its row in the menu. */
    public final String name;
    private final BooleanSupplier getter;
    private final Consumer<Boolean> setter;

    ExtraFeature(String name, BooleanSupplier getter, Consumer<Boolean> setter) {
        this.name = name;
        this.getter = getter;
        this.setter = setter;
    }

    /** How its own switch is set. The main switch changes nothing about that. */
    public boolean isSwitchedOn() {
        return getter.getAsBoolean();
    }

    /** Is it working right now? The main switch stops it too. */
    public boolean isRunning() {
        return isSwitchedOn() && !FlowSwitches.isPaused();
    }

    void set(boolean on) {
        setter.accept(on);
    }
}
