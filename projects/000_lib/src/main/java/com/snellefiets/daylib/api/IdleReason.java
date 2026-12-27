package com.snellefiets.daylib.api;

/** Why a power unit gives nothing right now. If several reasons apply, the first one in this order counts. */
public enum IdleReason {
    /** All is well. */
    NONE,
    REDSTONE,
    VENT_BLOCKED,
    EMPTY
}
