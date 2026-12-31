package com.snellefiets.daycreatures.life;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.snellefiets.daycreatures.mind.Weights;

/** How many wild animals of each species there may be around each player. */
public final class Limits {

    private final Map<Species, Integer> most = new EnumMap<>(Species.class);
    /** x and z. */
    final List<double[]> players;
    /** How likely a visit leads to young, 0 to 1. */
    float chanceAfterVisit;
    /** May there be any new ones, born or from elsewhere? */
    boolean newOnes = true;

    public Limits(List<double[]> players) {
        this.players = players;
    }

    public Limits most(Species species, int most) {
        this.most.put(species, most);
        return this;
    }

    public Limits young(float chanceAfterVisit) {
        this.chanceAfterVisit = chanceAfterVisit;
        return this;
    }

    public Limits withoutNewOnes() {
        newOnes = false;
        return this;
    }

    int most(Species species) {
        return most.getOrDefault(species, 0);
    }

    static boolean isAround(double[] player, double x, double z) {
        double dx = player[0] - x;
        double dz = player[1] - z;
        return dx * dx + dz * dz <= Weights.AROUND * Weights.AROUND;
    }

    /**
     * Would one more be too many for a player there?
     *
     * @param one  does not count, may be {@code null}
     * @param kind all of its species
     */
    boolean isFullFor(Individual one, Species species, double[] place, List<Individual> kind) {
        for (double[] player : players) {
            if (!isAround(player, place[0], place[1])) continue;
            // Whoever is around already does not make them any more
            boolean isThere = one != null && isAround(player, one.x, one.z);
            int others = count(kind, player, one) + (isThere ? 0 : leaving(kind, player));
            if (others >= most(species)) return true;
        }
        return false;
    }

    /** How many young there may be at most, right beside this animal. */
    int roomForYoung(Individual parent, List<Individual> kind) {
        int most = most(parent.species);
        double[] home = { parent.x, parent.z };
        int room = most - count(kind, home, null) - leaving(kind, home);
        for (double[] player : players) {
            if (!isAround(player, parent.x, parent.z)) continue;
            room = Math.min(room, most - count(kind, player, null) - leaving(kind, player));
        }
        return Math.max(0, room);
    }

    /**
     * Wild ones around this point once everybody is where they want to be, with the young that are on their way.
     *
     * @param but does not count, may be {@code null}
     */
    static int count(List<Individual> kind, double[] middle, Individual but) {
        int count = 0;
        for (Individual one : kind) {
            if (one == but || !stays(one, middle)) continue;
            if (!one.named) count++;
            count += one.unborn();
        }
        return count;
    }

    /** Wild ones that walk around there and have to go. For a while they still take up room. */
    private static int leaving(List<Individual> kind, double[] middle) {
        int count = 0;
        for (Individual one : kind) {
            boolean isThere = one.isSeen && !one.named && isAround(middle, one.x, one.z);
            if (isThere && !stays(one, middle)) count++;
        }
        return count;
    }

    private static boolean stays(Individual one, double[] middle) {
        return one.decision != Decision.DIE && isAround(middle, one.nextX(), one.nextZ());
    }
}
