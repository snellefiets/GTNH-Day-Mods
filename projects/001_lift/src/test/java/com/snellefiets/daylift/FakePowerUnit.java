package com.snellefiets.daylift;

import net.minecraft.util.ChunkCoordinates;

import com.snellefiets.daylib.api.IPowerUnit;
import com.snellefiets.daylib.api.IdleReason;
import com.snellefiets.daylib.api.PowerUnitTier;

/** A power unit without a world. It has this much and never gets anything new by itself. */
public final class FakePowerUnit implements IPowerUnit {

    private long eu;

    public FakePowerUnit(long eu) {
        this.eu = eu;
    }

    public void fill(long added) {
        eu += added;
    }

    @Override
    public long availableEU() {
        return eu;
    }

    @Override
    public boolean drawEU(long amount) {
        if (eu < amount) return false;
        eu -= amount;
        return true;
    }

    @Override
    public PowerUnitTier tier() {
        return PowerUnitTier.STEAM;
    }

    @Override
    public IdleReason idleReason() {
        return eu > 0 ? IdleReason.NONE : IdleReason.EMPTY;
    }

    @Override
    public ChunkCoordinates ventPos() {
        return new ChunkCoordinates();
    }
}
