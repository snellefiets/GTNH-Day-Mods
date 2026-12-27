package com.snellefiets.daylift.track;

import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * The front in the wall as a number: 0 south, 1 west, 2 north, 3 east. For vertical rails this is exactly what the
 * metadata say. {@link TrackPartType} explains all other values.
 */
public final class RailMeta {

    private static final int FRONT_BITS = 3;
    private static final int HALF_TURN = 2;
    private static final float QUARTER = 90.0F;

    private RailMeta() {}

    public static ForgeDirection front(int meta) {
        return TrackPartType.WALLS.get(meta & FRONT_BITS);
    }

    /** Whatever is not in the wall counts as south. */
    public static int of(ForgeDirection front) {
        return Math.max(0, TrackPartType.WALLS.indexOf(front));
    }

    /** The front points to the player. */
    public static int facingPlayer(Entity player) {
        return MathHelper.floor_double(player.rotationYaw / QUARTER + 0.5) + HALF_TURN & FRONT_BITS;
    }

    /** Does a rail with these metadata run up and down in the wall? */
    public static boolean isVertical(int meta) {
        return TrackPartType.RAIL.validMeta(meta) < TrackPartType.FLOOR;
    }

    /** The front of a rail that runs up and down, UNKNOWN for all others. */
    public static ForgeDirection columnFront(int meta) {
        return isVertical(meta) ? front(meta) : ForgeDirection.UNKNOWN;
    }
}
