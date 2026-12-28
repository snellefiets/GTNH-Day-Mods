package com.snellefiets.daywaterflows.pipe;

/** Switches and numbers from the config. */
interface IPipeSettings {

    /** Are intake and outlet working at all right now? */
    boolean isRunning();

    /** And with this liquid? */
    boolean isRunning(String liquid);

    long euPerStep();

    /** At one step per cycle. */
    int litersPerSecond();
}
