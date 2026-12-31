package com.snellefiets.daycreatures.life;

import java.util.List;
import java.util.Random;

/** Young of those that live close enough to each other to need no visit. */
final class Litters {

    private final Species species;
    private final List<Individual> all;
    private final Limits limits;
    private final Random random;

    Litters(Species species, Scene scene, Limits limits, Random random) {
        this.species = species;
        this.limits = limits;
        this.random = random;
        all = scene.of(species);
    }

    void arrive(List<Individual> deciding) {
        for (Individual one : deciding) {
            boolean ready = one.decision == Decision.STAY && one.isAdult() && Meals.allowsYoung(one);
            if (!ready || random.nextFloat() >= species.habits.chanceOfYoung || !hasPartner(one)) continue;
            int litter = Math.min(species.habits.litter(random), limits.roomForYoung(one, all));
            if (litter > 0) Meals.bear(one, litter);
        }
    }

    private boolean hasPartner(Individual one) {
        for (Individual other : all) {
            boolean isThere = other != one && other.isAdult() && other.decision != Decision.DIE;
            if (isThere && other.isWithin(species.habits.partner, one)) return true;
        }
        return false;
    }
}
