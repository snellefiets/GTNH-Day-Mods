package com.snellefiets.daycreatures.life;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Finds a new home for an animal: an area somebody has been to, with what it needs and nobody else too close. */
final class Places {

    /** It compares this many of them and takes the best one. */
    private static final int CHOICE = 4;
    /** Whoever looks for others of its kind asks around more. */
    private static final int HERD_CHOICE = 24;
    /** Living this close to each other they are a herd, in blocks. */
    private static final double HERD = 48;
    /** That is worth more than any food. */
    private static final float COMPANY = 1;

    private final Scene scene;
    private final Limits limits;
    private final Random random;

    Places(Scene scene, Limits limits, Random random) {
        this.scene = scene;
        this.limits = limits;
        this.random = random;
    }

    /** A place with room, in an area that suits it. */
    static final class Place {

        final Habitat habitat;
        final double[] middle;

        private Place(Habitat habitat, double[] middle) {
            this.habitat = habitat;
            this.middle = middle;
        }
    }

    /** Where there is most to eat. {@code null} if there is no room anywhere. */
    Place find(Individual one) {
        List<Habitat> inReach = inReach(one);
        Collections.shuffle(inReach, random);
        Place best = null;
        int left = one.species.habits.herds ? HERD_CHOICE : CHOICE;
        for (Habitat habitat : inReach) {
            Place place = in(habitat, one.species, one);
            if (place == null) continue;
            if (best == null || supply(place, one) > supply(best, one)) best = place;
            if (--left == 0) break;
        }
        return best;
    }

    private float supply(Place place, Individual one) {
        Habits habits = one.species.habits;
        if (habits.scavenges > 0) return Carrion.supply(scene, place.habitat);
        if (!habits.prey.isEmpty()) return Hunting.supply(scene, habits, place.middle);
        float company = habits.herds && hasCompany(place, one) ? COMPANY : 0;
        return place.habitat.supply(habits.food) + company;
    }

    private boolean hasCompany(Place place, Individual one) {
        for (Individual other : scene.of(one.species)) {
            boolean isThere = other != one && other.decision != Decision.DIE;
            if (isThere && Math.hypot(other.nextX() - place.middle[0], other.nextZ() - place.middle[1]) <= HERD) {
                return true;
            }
        }
        return false;
    }

    private List<Habitat> inReach(Individual one) {
        double shortest = one.species.habits.shortestMove;
        double furthest = one.species.habits.furthestMove;
        List<Habitat> inReach = new ArrayList<>();
        scene.habitats.around(one.x, one.z, furthest, habitat -> {
            double distance = one.distanceSquared(habitat.x, habitat.z);
            boolean isClose = distance < shortest * shortest;
            if (!isClose && distance <= furthest * furthest && habitat.suits(one.species)) inReach.add(habitat);
        });
        return inReach;
    }

    /**
     * Somewhere in this area.
     *
     * @param but does not count, may be {@code null}
     * @return {@code null} if there is no room
     */
    Place in(Habitat habitat, Species species, Individual but) {
        double angle = random.nextDouble() * Math.PI * 2;
        double distance = Math.sqrt(random.nextDouble()) * species.habits.strays;
        double[] middle = { habitat.x + Math.cos(angle) * distance, habitat.z + Math.sin(angle) * distance };
        boolean isFull = limits.isFullFor(but, species, middle, scene.of(species));
        return isFull || !scene.isFree(species, middle, but) ? null : new Place(habitat, middle);
    }
}
