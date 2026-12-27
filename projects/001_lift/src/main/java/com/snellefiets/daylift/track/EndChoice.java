package com.snellefiets.daylift.track;

import java.util.List;
import java.util.function.Predicate;

import net.minecraftforge.common.util.ForgeDirection;

/** At which of its ends a clicked part goes on when a new one is added. Works without a world. */
public final class EndChoice {

    private EndChoice() {}

    /**
     * @param held        the part that is added
     * @param isConnected is something already attached at this end?
     */
    public static RailEnd of(TrackPart clicked, TrackPartType held, ClickSpot spot, Predicate<RailEnd> isConnected) {
        List<RailEnd> ends = clicked.ends();
        if (clicked.isColumn()) return columnEnd(ends.get(0).face, held);
        RailEnd free = clicked.isEdge() ? freeEnd(ends, isConnected) : null;
        return free == null ? nearest(ends, spot) : free;
    }

    /** A column grows upwards, no matter where you click it. Only what never fits there goes to the bottom. */
    private static RailEnd columnEnd(ForgeDirection front, TrackPartType held) {
        return new RailEnd(front, held == TrackPartType.INNER_EDGE ? ForgeDirection.DOWN : ForgeDirection.UP);
    }

    /**
     * If only one rail is attached to the edge yet, it goes on at the other end. Null if both are free or both are
     * occupied.
     */
    private static RailEnd freeEnd(List<RailEnd> ends, Predicate<RailEnd> isConnected) {
        boolean firstConnected = isConnected.test(ends.get(0));
        boolean secondConnected = isConnected.test(ends.get(1));
        if (firstConnected == secondConnected) return null;
        return ends.get(firstConnected ? 1 : 0);
    }

    /** The end that is closest to the clicked spot. */
    private static RailEnd nearest(List<RailEnd> ends, ClickSpot spot) {
        RailEnd best = null;
        double bestCloseness = Double.NEGATIVE_INFINITY;
        for (RailEnd end : ends) {
            // On the end face it is always the end there, even exactly on the edge
            double closeness = end.direction == spot.side ? 1 : spot.towards(end.direction);
            if (closeness <= bestCloseness) continue;
            best = end;
            bestCloseness = closeness;
        }
        return best;
    }
}
