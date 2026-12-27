package com.snellefiets.daylib.api;

import net.minecraft.util.ChunkCoordinates;

/**
 * A power source that a device draws energy from. Everything is counted in EU, no matter what the unit runs on. The
 * device decides how much is used.
 * <p>
 * Only ask on the server. {@link PowerUnits} tells which units touch a block. A device may hold on to a unit: once that
 * is gone or no longer loaded, it simply gives nothing any more.
 */
public interface IPowerUnit {

    /** How much can be drawn right now. 0 if {@link #idleReason()} names a reason. */
    long availableEU();

    /** Gives the whole amount or nothing at all. On {@code false} the level stays the same. */
    boolean drawEU(long amount);

    PowerUnitTier tier();

    IdleReason idleReason();

    /** The block in front of the vent. It has to be free, otherwise the reason is VENT_BLOCKED. */
    ChunkCoordinates ventPos();
}
