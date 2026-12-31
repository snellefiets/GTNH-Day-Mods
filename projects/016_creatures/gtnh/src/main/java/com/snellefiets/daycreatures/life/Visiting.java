package com.snellefiets.daycreatures.life;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import com.snellefiets.daycreatures.mind.Weights;

/** Who goes to see whom in this round. Always two, never more. Only then there may be young. */
final class Visiting {

    private final Species species;
    private final Scene scene;
    private final List<Individual> all;
    private final Limits limits;
    private final Random random;
    /** Those that neither have a guest nor are one. */
    private final List<Individual> alone = new ArrayList<>();

    Visiting(Species species, Scene scene, Limits limits, Random random) {
        this.species = species;
        this.scene = scene;
        this.limits = limits;
        this.random = random;
        all = scene.of(species);
    }

    /**
     * @param deciding whose turn it is. The others may still get a guest
     * @return who has young although it was not their turn
     */
    List<Individual> arrange(List<Individual> deciding) {
        for (Individual one : all) if (isAlone(one)) alone.add(one);
        List<Individual> guests = new ArrayList<>(deciding);
        Collections.shuffle(guests, random);
        List<Individual> surprised = new ArrayList<>();
        for (Individual guest : guests) {
            if (guest.named || random.nextFloat() >= Weights.SOCIABLE || !alone.contains(guest)) continue;
            Individual host = nearest(guest);
            if (host == null) continue;
            meet(guest, host);
            if (host.decision == Decision.YOUNG && !deciding.contains(host)) surprised.add(host);
        }
        return surprised;
    }

    private void meet(Individual guest, Individual host) {
        alone.remove(guest);
        alone.remove(host);
        guest.decision = Decision.SEEK;
        guest.goalX = host.x;
        guest.goalZ = host.z;
        guest.vitals.met = host.vitals.met = guest.vitals.round;
        if (random.nextFloat() >= limits.chanceAfterVisit) return;
        scene.locate(host);
        if (!Meals.allowsYoung(host) || limits.roomForYoung(host, all) <= 0) return;
        Meals.bear(host, 1);
    }

    private boolean isAlone(Individual one) {
        // It may have been visited from next door, even before its own turn
        boolean metSomebody = one.vitals.met != Vitals.NEVER && one.vitals.met >= one.vitals.round;
        return one.decision == Decision.STAY && one.isAdult() && !metSomebody && !hasCompany(one);
    }

    /** Somebody lives with it, for example its young. */
    private boolean hasCompany(Individual one) {
        for (Individual other : all) if (other != one && other.isWithin(Weights.WITH_YOUNG, one)) return true;
        return false;
    }

    private Individual nearest(Individual guest) {
        Individual nearest = null;
        double shortest = species.habits.partner * species.habits.partner;
        for (Individual host : alone) {
            double distance = host.distanceSquared(guest.x, guest.z);
            if (host == guest || distance > shortest) continue;
            shortest = distance;
            nearest = host;
        }
        return nearest;
    }
}
