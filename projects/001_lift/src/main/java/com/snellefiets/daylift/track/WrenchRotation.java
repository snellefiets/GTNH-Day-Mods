package com.snellefiets.daylift.track;

import net.minecraftforge.common.util.ForgeDirection;

/**
 * What a click with the wrench does. Each side is divided into nine fields: the center makes it the front, the margins
 * set the run direction. Works without a world.
 */
public final class WrenchRotation {

    /** The margin goes this far, like in the grid of GregTech. */
    public static final double MARGIN = 0.25;

    private WrenchRotation() {}

    /**
     * The clicked field.
     *
     * @return the side itself for the center, the direction to the margin or UNKNOWN for a corner
     */
    public static ForgeDirection field(ClickSpot spot) {
        ForgeDirection field = spot.side;
        for (ForgeDirection direction : ForgeDirection.VALID_DIRECTIONS) {
            if (direction == spot.side || direction == spot.side.getOpposite()) continue;
            if (spot.towards(direction) < 0.5 - MARGIN) continue;
            if (field != spot.side) return ForgeDirection.UNKNOWN;
            field = direction;
        }
        return field;
    }

    /** The new metadata of a rail, {@link TrackPartType#NO_META} if it stays as it is. */
    public static int turnedRail(int meta, ForgeDirection side, ForgeDirection field) {
        if (field == ForgeDirection.UNKNOWN) return TrackPartType.NO_META;
        RailEnd oldEnd = TrackPartType.RAIL.ends(meta)
            .get(0);
        ForgeDirection runDirection = field;
        if (field == side) {
            runDirection = oldEnd.direction;
            // It cannot run there. Then it goes on over the edge, across the old front
            if (runDirection == side || runDirection == side.getOpposite()) runDirection = oldEnd.face;
        }
        return turned(TrackPartType.RAIL, meta, new RailEnd(side, runDirection));
    }

    /** The same for a junction. It has no run direction. */
    public static int turnedJunction(int meta, ForgeDirection side, ForgeDirection field) {
        if (field == ForgeDirection.UNKNOWN) return TrackPartType.NO_META;
        ForgeDirection across = side.offsetY == 0 ? ForgeDirection.UP : ForgeDirection.NORTH;
        return turned(TrackPartType.JUNCTION, meta, new RailEnd(side, across));
    }

    /** At the ceiling the rider's head would be in the way, no kind of rail can do that. */
    private static int turned(TrackPartType type, int meta, RailEnd wanted) {
        int newMeta = type.metaWithEnd(wanted);
        return newMeta == type.validMeta(meta) ? TrackPartType.NO_META : newMeta;
    }
}
