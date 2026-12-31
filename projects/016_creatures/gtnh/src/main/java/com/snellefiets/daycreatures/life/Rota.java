package com.snellefiets.daycreatures.life;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Decides which part of the world is calculated next. Around the players and their beds every round counts. All other
 * parts wait until some rounds have piled up, and the one that was left alone for the longest time comes first.
 */
final class Rota {

    /** From a player or a bed, in blocks. */
    static final double NEAR = 192;
    /** So many rounds pile up far away before somebody looks after them. */
    static final int BUNCH = 4;

    /** The last round each part has seen. */
    private final Map<Sector, Integer> reached = new HashMap<>();

    /** Something lives or grows there that has seen this round. The one that lags behind the most counts. */
    void note(Sector sector, int round) {
        reached.merge(sector, round, Math::min);
    }

    /**
     * @param round   the current one
     * @param centres of what counts as near, as x and z
     * @return all parts whose turn it is, the most urgent one first
     */
    List<Sector> due(int round, List<double[]> centres) {
        List<Sector> near = new ArrayList<>();
        List<Sector> far = new ArrayList<>();
        reached.forEach((sector, last) -> {
            if (isNear(sector, centres)) {
                if (last < round) near.add(sector);
            } else if (round - last >= BUNCH) {
                far.add(sector);
            }
        });
        near.sort((a, b) -> Double.compare(distance(a, centres), distance(b, centres)));
        far.sort((a, b) -> Integer.compare(reached.get(a), reached.get(b)));
        near.addAll(far);
        return near;
    }

    private static boolean isNear(Sector sector, List<double[]> centres) {
        return distance(sector, centres) <= NEAR;
    }

    private static double distance(Sector sector, List<double[]> centres) {
        double shortest = Double.MAX_VALUE;
        for (double[] centre : centres) shortest = Math.min(shortest, sector.distance(centre[0], centre[1]));
        return shortest;
    }
}
