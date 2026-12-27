package com.snellefiets.daylift.track;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * Where a part points. That depends on what runs towards it next door. Works without a world, the caller knows the
 * neighbors.
 */
public final class DirectionChoice {

    // A connection counts more than face and run direction together, and the face more than the run direction
    private static final int PER_CONNECTION = 4;
    private static final int SAME_FACE = 2;

    private DirectionChoice() {}

    /**
     * It is newly placed and connects as much as possible.
     *
     * @param runsHere  is there a part at this end that runs exactly there?
     * @param preferred decides a tie: first the face, then the run direction
     */
    public static int whenPlaced(TrackPartType type, Predicate<RailEnd> runsHere, RailEnd preferred) {
        int best = 0;
        int bestScore = -1;
        for (int meta : type.metas()) {
            int score = connected(type, meta, runsHere).size() * PER_CONNECTION;
            if (type.hasFace(meta, preferred.face)) score += SAME_FACE;
            boolean runsAsPreferred = type.ends(meta)
                .contains(preferred);
            if (runsAsPreferred) score++;
            if (score <= bestScore) continue;
            best = meta;
            bestScore = score;
        }
        return best;
    }

    /**
     * Something has changed next to an edge. It only turns if it connects more afterwards than before, and it never
     * lets go of an attached rail. After a rail is removed it stays as it is.
     */
    public static int whenNeighborChanged(TrackPartType type, Predicate<RailEnd> runsHere, int currentMeta) {
        List<RailEnd> attached = connected(type, currentMeta, runsHere);
        int best = currentMeta;
        int most = attached.size();
        for (int meta : type.metas()) {
            List<RailEnd> there = connected(type, meta, runsHere);
            if (there.size() <= most || !there.containsAll(attached)) continue;
            best = meta;
            most = there.size();
        }
        return best;
    }

    private static List<RailEnd> connected(TrackPartType type, int meta, Predicate<RailEnd> runsHere) {
        List<RailEnd> attached = new ArrayList<>();
        for (RailEnd end : type.ends(meta)) if (runsHere.test(end)) attached.add(end);
        return attached;
    }
}
