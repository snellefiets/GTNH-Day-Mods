package com.snellefiets.daylift.track;

import java.util.List;

import net.minecraftforge.common.util.ForgeDirection;

/** What is at a spot of the track. */
public final class TrackPart {

    private final TrackPartType type;
    private final int meta;
    public final boolean hasButton;

    public TrackPart(TrackPartType type, int meta, boolean hasButton) {
        this.type = type;
        this.meta = meta;
        this.hasButton = hasButton;
    }

    public List<RailEnd> ends() {
        return type.ends(meta);
    }

    boolean hasEnd(RailEnd end) {
        return ends().contains(end);
    }

    /** Where the track that comes in at this end runs out again. */
    RailEnd otherEnd(RailEnd end) {
        return type.otherEnd(meta, end);
    }

    /** Can a platform stand in front of this side? An inner edge is hidden, that never works there. */
    public boolean hasStopPoint(ForgeDirection face) {
        return !isInnerEdge() && type.hasFace(meta, face);
    }

    /** Does the platform stop here by itself after letting go? */
    boolean snaps() {
        return hasButton || isJunction();
    }

    boolean isJunction() {
        return type == TrackPartType.JUNCTION;
    }

    /** A rail that runs up and down. */
    boolean isColumn() {
        return type == TrackPartType.RAIL && RailMeta.isVertical(meta);
    }

    boolean isEdge() {
        return isInnerEdge() || isOuterEdge();
    }

    boolean isInnerEdge() {
        return type == TrackPartType.INNER_EDGE;
    }

    boolean isOuterEdge() {
        return type == TrackPartType.OUTER_EDGE;
    }
}
