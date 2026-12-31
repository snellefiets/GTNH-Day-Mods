package com.snellefiets.daycreatures.life;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.snellefiets.daycreatures.life.Places.Place;

/** Animals that come from outside the known world: the first ones of an area, and now and then somebody new. */
final class Newcomers {

    private final Ledger ledger;
    private final Scene scene;
    private final Limits limits;
    private final Random random;
    private final Places places;

    Newcomers(Ledger ledger, Scene scene, Limits limits, Random random) {
        this.ledger = ledger;
        this.scene = scene;
        this.limits = limits;
        this.random = random;
        places = new Places(scene, limits, random);
    }

    /** Somebody comes to where hardly anybody is left. */
    void come(long now) {
        for (Species species : Species.values()) {
            List<Habitat> suitable = new ArrayList<>(scene.growing);
            suitable.removeIf(habitat -> !habitat.suits(species));
            if (!mayCome(species) || suitable.isEmpty()) continue;
            if (random.nextFloat() >= species.habits.chanceOfNewcomer) continue;
            Habitat habitat = suitable.get(random.nextInt(suitable.size()));
            int atOnce = species.habits.herds ? 2 : 1;
            for (int i = 0; i < atOnce; i++) {
                Place place = places.in(habitat, species, null);
                if (place != null && !hasEnough(species, place)) settle(species, place, now);
            }
        }
    }

    private boolean mayCome(Species species) {
        return limits.newOnes && limits.most(species) > 0;
    }

    private boolean hasEnough(Species species, Place place) {
        int there = 0;
        for (Individual one : scene.of(species)) {
            boolean counts = one.decision != Decision.DIE && Limits.isAround(place.middle, one.nextX(), one.nextZ());
            if (counts && ++there >= species.habits.enough) return true;
        }
        return false;
    }

    /** Somebody looks at this area. If nobody has been around here before, there may already be animals. */
    void first(Habitat habitat, long now) {
        for (Species species : Species.values()) {
            if (!mayCome(species) || !habitat.suits(species) || habitat.found(species) != null) continue;
            habitat.setFound(species, now);
            if (!ledger.isNewLand(habitat, species)) continue;
            if (species.habits.keepsApart()) habitat.first = true;
            if (random.nextFloat() >= species.habits.chanceOfSettlers) continue;
            for (int i = 0; i < species.habits.settlers; i++) {
                Place place = places.in(habitat, species, null);
                if (place != null) settle(species, place, now);
            }
        }
    }

    private void settle(Species species, Place place, long now) {
        Remembered one = ledger.settler(species, place, now, random);
        scene.addSettled(one.asIndividual());
    }
}
