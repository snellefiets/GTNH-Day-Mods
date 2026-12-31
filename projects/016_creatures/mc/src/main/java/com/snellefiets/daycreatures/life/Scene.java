package com.snellefiets.daycreatures.life;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/** Everybody who has a say in one round of one {@link Sector}: those that live in it, and all neighbours around. */
final class Scene {

    /** So many sectors around the middle one matter: a new home far away, a player there, and who lives around them. */
    static final int NEIGHBOURS = 3;

    private final Map<Species, List<Individual>> all = new EnumMap<>(Species.class);
    /** Those whose turn it is. */
    final List<Individual> deciding = new ArrayList<>();
    /** The areas whose turn it is. */
    final List<Habitat> growing = new ArrayList<>();
    final SectorMap<Habitat> habitats;
    /** The one that is decided here. */
    private final int round;

    Scene(SectorMap<Habitat> habitats, int round) {
        this.habitats = habitats;
        this.round = round;
    }

    /** @param decides is it its turn? */
    /** It is there, but has nothing to decide in this round. */
    void addSettled(Individual one) {
        boolean decides = false;
        add(one, decides);
    }

    void add(Individual one, boolean decides) {
        all.computeIfAbsent(one.species, species -> new ArrayList<>())
            .add(one);
        one.round = round;
        one.decides = decides;
        if (!decides) return;
        one.vitals.round = round;
        locate(one);
        deciding.add(one);
    }

    /** From here on it is known where it lives. Whoever does not decide is only asked when somebody visits it. */
    void locate(Individual one) {
        one.habitat = habitatFor(one);
    }

    /** In this area it is time for food to grow. */
    void add(Habitat one) {
        one.round = round;
        growing.add(one);
    }

    List<Individual> of(Species species) {
        return all.getOrDefault(species, Collections.emptyList());
    }

    /** Where it looks for food: in the wood next door if it is a squirrel at the edge of a meadow. */
    private Habitat habitatFor(Individual one) {
        Habitat suitable = closest(habitats, one.x, one.z, habitat -> habitat.suits(one.species));
        return suitable != null ? suitable : habitatAt(habitats, one.x, one.z);
    }

    /** The closest area this point belongs to, or {@code null}. */
    static Habitat habitatAt(SectorMap<Habitat> habitats, double x, double z) {
        return closest(habitats, x, z, habitat -> true);
    }

    private static Habitat closest(SectorMap<Habitat> habitats, double x, double z, Predicate<Habitat> counts) {
        Habitat[] closest = new Habitat[1];
        double[] shortest = { Habitat.REACH * Habitat.REACH };
        habitats.around(x, z, Habitat.REACH, habitat -> {
            double distance = habitat.distanceSquared(x, z);
            if (distance > shortest[0] || !counts.test(habitat)) return;
            shortest[0] = distance;
            closest[0] = habitat;
        });
        return closest[0];
    }

    /**
     * Does nobody live too close to this point once everybody is where they want to be?
     *
     * @param but does not count, may be {@code null}
     */
    boolean isFree(Species species, double[] place, Individual but) {
        double spacing = species.habits.spacing;
        for (Individual other : of(species)) {
            double dx = other.nextX() - place[0];
            double dz = other.nextZ() - place[1];
            if (dx * dx + dz * dz >= spacing * spacing || other == but) continue;
            if (other.isAdult() && other.decision != Decision.DIE) return false;
        }
        return true;
    }
}
