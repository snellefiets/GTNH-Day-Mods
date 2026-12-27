package com.snellefiets.daylift.track;

import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;

import com.snellefiets.daylib.api.IPowerUnit;
import com.snellefiets.daylib.api.IdleReason;

/** What the lift saw last at a spot: a part of the track, a power unit or neither. */
final class Sighting {

    static final Sighting NOTHING = new Sighting(null, null, null);

    final TrackPart part;
    /** Why the power unit here gives nothing, null if there is no unit at all. */
    final IdleReason idleReason;
    /** The block in front of its vent if something stands there, otherwise null. */
    final BlockPos blockedVent;

    private Sighting(TrackPart part, IdleReason idleReason, BlockPos blockedVent) {
        this.part = part;
        this.idleReason = idleReason;
        this.blockedVent = blockedVent;
    }

    static Sighting ofPart(TrackPart part) {
        return new Sighting(part, null, null);
    }

    static Sighting ofPowerUnit(IdleReason idleReason, BlockPos blockedVent) {
        return new Sighting(null, idleReason, blockedVent);
    }

    /** The spot has to be loaded. */
    static Sighting at(World world, BlockPos pos) {
        TrackPart part = WorldView.partAt(world, pos);
        if (part != null) return ofPart(part);
        IPowerUnit unit = WorldView.powerUnitAt(world, pos);
        if (unit == null) return NOTHING;
        ChunkCoordinates vent = unit.ventPos();
        BlockPos inFront = new BlockPos(vent.posX, vent.posY, vent.posZ);
        // With a redstone signal the unit only names that one, even if the vent is blocked too
        boolean isBlocked = unit.idleReason() == IdleReason.VENT_BLOCKED || !WorldView.isFree(world, inFront);
        return ofPowerUnit(unit.idleReason(), isBlocked ? inFront : null);
    }
}
