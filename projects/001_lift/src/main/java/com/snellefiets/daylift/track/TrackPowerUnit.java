package com.snellefiets.daylift.track;

import com.snellefiets.daylib.api.IPowerUnit;
import com.snellefiets.daylib.api.IdleReason;

/** A power unit at the track. While its chunk is not loaded, the last state applies. */
public final class TrackPowerUnit {

    public final BlockPos pos;
    public final IdleReason idleReason;
    /** The block in front of its vent if something stands there, otherwise null. */
    public final BlockPos blockedVent;
    /** Null while its chunk is not loaded. */
    public final IPowerUnit unit;

    public TrackPowerUnit(BlockPos pos, IdleReason idleReason, BlockPos blockedVent, IPowerUnit unit) {
        this.pos = pos;
        this.idleReason = idleReason;
        this.blockedVent = blockedVent;
        this.unit = unit;
    }

    /** An empty one counts too: the structure is right, only steam is missing. */
    public boolean canDeliver() {
        return idleReason == IdleReason.NONE || idleReason == IdleReason.EMPTY;
    }
}
