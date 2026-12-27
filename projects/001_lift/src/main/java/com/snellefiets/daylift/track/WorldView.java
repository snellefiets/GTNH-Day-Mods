package com.snellefiets.daylift.track;

import net.minecraft.world.World;

import com.snellefiets.daylib.api.IPowerUnit;

import gregtech.api.util.GTUtility;

/** What is in the world at a spot, as far as a track cares about it. */
public final class WorldView {

    private WorldView() {}

    public static boolean isLoaded(World world, BlockPos pos) {
        return world.blockExists(pos.x, pos.y, pos.z);
    }

    /** Null if there is no part or nothing is loaded. */
    public static TrackPart partAt(World world, BlockPos pos) {
        return isLoaded(world, pos) && world.getBlock(pos.x, pos.y, pos.z) instanceof ITrackBlock block
            ? block.trackPart(world.getBlockMetadata(pos.x, pos.y, pos.z))
            : null;
    }

    /** Does the part that this end points to run exactly towards this spot? */
    public static boolean isConnected(World world, BlockPos pos, RailEnd end) {
        TrackPart neighbor = partAt(world, pos.plus(end.direction));
        return neighbor != null && neighbor.hasEnd(end.counterpart());
    }

    /** Null if there is none or nothing is loaded. */
    public static IPowerUnit powerUnitAt(World world, BlockPos pos) {
        return isLoaded(world, pos) && world.getTileEntity(pos.x, pos.y, pos.z) instanceof IPowerUnit unit ? unit
            : null;
    }

    /** Without a collision box, so also with water or a torch. What is not loaded counts as free. */
    public static boolean isFree(World world, BlockPos pos) {
        return !isLoaded(world, pos) || !GTUtility.hasBlockHitBox(world, pos.x, pos.y, pos.z);
    }
}
