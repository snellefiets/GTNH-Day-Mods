package com.snellefiets.daylift.api;

import net.minecraft.world.ChunkPosition;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.snellefiets.daylift.track.BlockPos;
import com.snellefiets.daylift.track.StopPoint;

/** A button of a lift that a platform can be sent to. It shows one moment, ask again for news. */
public final class LiftStop {

    final World world;
    /** The rail with the button. */
    public final ChunkPosition rail;
    /** The button is on this side of the rail, and the platform stops in front of it. */
    public final ForgeDirection face;
    /** The same for all stops of one lift, so they can be told apart from those of another. */
    public final ChunkPosition lift;
    /** A platform stood here when the question was asked. */
    public final boolean platformHere;

    LiftStop(World world, StopPoint button, ChunkPosition lift, boolean platformHere) {
        this.world = world;
        rail = position(button.rail);
        face = button.face;
        this.lift = lift;
        this.platformHere = platformHere;
    }

    static ChunkPosition position(BlockPos pos) {
        return new ChunkPosition(pos.x, pos.y, pos.z);
    }

    @Override
    public String toString() {
        return "Stop " + rail + " " + face + (platformHere ? " with platform" : "");
    }
}
