package com.snellefiets.daylib.tickday;

import net.minecraft.util.IChatComponent;

/** Gets to know what the tasks have done. */
interface ITickDayReport {

    /** @param workNanos the time spent working, without the ticks in between */
    void finished(IChatComponent result, long workNanos);
}
