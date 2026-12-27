package com.snellefiets.daylift.track;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import net.minecraftforge.common.util.ForgeDirection;

/** Which ends a part of the track has. Works without a world. The metadata are part of the save and final. */
public enum TrackPartType {

    /**
     * The rail, with and without a button. 0 to 3 vertical in the wall, 4 and 5 in the floor, north-south and
     * east-west. 12 to 15 horizontal in the wall. 8 to 11 counts like 0 to 3, this is how a lit button was saved up to
     * version 0.2.2.
     */
    RAIL(0, 1, 2, 3, 4, 5, 12, 13, 14, 15) {

        @Override
        List<RailEnd> computeEnds(int meta) {
            if (meta >= HORIZONTAL) {
                ForgeDirection wall = WALLS.get(meta - HORIZONTAL);
                return both(wall, wall.getRotation(ForgeDirection.UP));
            }
            if (meta < FLOOR) return both(WALLS.get(meta), ForgeDirection.UP);
            return both(ForgeDirection.UP, meta == FLOOR ? ForgeDirection.NORTH : ForgeDirection.EAST);
        }
    },
    /** 0 to 3 in the wall, 4 in the floor. It has ends on all four sides. */
    JUNCTION(0, 1, 2, 3, 4) {

        @Override
        List<RailEnd> computeEnds(int meta) {
            ForgeDirection face = meta == FLOOR ? ForgeDirection.UP : WALLS.get(meta);
            List<RailEnd> all = new ArrayList<>();
            for (ForgeDirection runDirection : ForgeDirection.VALID_DIRECTIONS) {
                boolean isAcross = runDirection != face && runDirection != face.getOpposite();
                if (isAcross) all.add(new RailEnd(face, runDirection));
            }
            return all;
        }
    },
    /**
     * Sits on the outside of an edge, the track runs away from the edge. 0 to 3 from wall to wall: the wall with this
     * number and the next one. 4 to 7 from the wall into the floor.
     */
    OUTER_EDGE(0, 1, 2, 3, 4, 5, 6, 7) {

        @Override
        List<RailEnd> computeEnds(int meta) {
            ForgeDirection wall = wall(meta);
            ForgeDirection other = otherFace(meta);
            return Arrays.asList(new RailEnd(wall, other.getOpposite()), new RailEnd(other, wall.getOpposite()));
        }
    },
    /** Sits on the inside of the angle, the track runs out of it. The same numbers as for the outer edge. */
    INNER_EDGE(0, 1, 2, 3, 4, 5, 6, 7) {

        @Override
        List<RailEnd> computeEnds(int meta) {
            ForgeDirection wall = wall(meta);
            ForgeDirection other = otherFace(meta);
            return Arrays.asList(new RailEnd(wall, other), new RailEnd(other, wall));
        }
    };

    /** The fronts in the wall, in the order of the metadata. */
    public static final List<ForgeDirection> WALLS = Collections.unmodifiableList(
        Arrays.asList(ForgeDirection.SOUTH, ForgeDirection.WEST, ForgeDirection.NORTH, ForgeDirection.EAST));
    /** From this value on a part lies in the floor. */
    public static final int FLOOR = 4;
    /** From this value on a rail in the wall runs horizontally. */
    public static final int HORIZONTAL = 12;
    /** There are no metadata for what was asked. */
    public static final int NO_META = -1;
    private static final int META_COUNT = 16;
    /** Without the top bit. */
    private static final int LOWER_BITS = 7;

    static {
        for (TrackPartType type : values()) {
            for (int meta = 0; meta < META_COUNT; meta++) {
                type.ends.add(Collections.unmodifiableList(type.computeEnds(type.validMeta(meta))));
            }
        }
    }

    /** All assigned metadata. */
    private final List<Integer> metas;
    /** All ends per metadata value. */
    private final List<List<RailEnd>> ends = new ArrayList<>();

    TrackPartType(Integer... metas) {
        this.metas = Collections.unmodifiableList(Arrays.asList(metas));
    }

    abstract List<RailEnd> computeEnds(int meta);

    private static List<RailEnd> both(ForgeDirection face, ForgeDirection runDirection) {
        return Arrays.asList(new RailEnd(face, runDirection), new RailEnd(face, runDirection.getOpposite()));
    }

    private static ForgeDirection wall(int meta) {
        return WALLS.get(meta % WALLS.size());
    }

    private static ForgeDirection otherFace(int meta) {
        return meta >= FLOOR ? ForgeDirection.UP : wall(meta + 1);
    }

    /** Unassigned values come from an older version or from another mod. */
    public int validMeta(int meta) {
        if (metas.contains(meta)) return meta;
        return metas.contains(meta & LOWER_BITS) ? meta & LOWER_BITS : 0;
    }

    public List<Integer> metas() {
        return metas;
    }

    public List<RailEnd> ends(int meta) {
        return ends.get(meta & META_COUNT - 1);
    }

    /** Is there a scaffold on this side of the block? */
    public boolean hasFace(int meta, ForgeDirection side) {
        for (RailEnd end : ends(meta)) if (end.face == side) return true;
        return false;
    }

    /**
     * The metadata with which it has this end, or {@link #NO_META} if it cannot have it. There is never more than one
     * possibility.
     */
    public int metaWithEnd(RailEnd end) {
        for (int meta : metas) if (ends(meta).contains(end)) return meta;
        return NO_META;
    }

    /** Where the track that comes in at this end runs out again. */
    public RailEnd otherEnd(int meta, RailEnd end) {
        for (RailEnd other : ends(meta)) {
            // At the junction it goes straight on, all others only have two ends
            if (this == JUNCTION ? other.equals(end.counterpart()) : !other.equals(end)) return other;
        }
        return end;
    }
}
