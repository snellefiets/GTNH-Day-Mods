package com.snellefiets.daycreatures.life;

import java.util.Collections;
import java.util.List;

import com.snellefiets.daycreatures.mind.Weights;

/** Countries for tests, with the limits of an untouched config, and what to look for in them. */
final class Countries {

    private Countries() {}

    static Country of(int seed, List<double[]> centres) {
        return new Country(seed, centres, limits());
    }

    static Limits limits() {
        return new Limits(Collections.singletonList(Country.MIDDLE)).young(0.35F)
            .most(Species.SQUIRREL, 5)
            .most(Species.HARE, 8)
            .most(Species.MOUSE, 16)
            .most(Species.HEDGEHOG, 2)
            .most(Species.DEER, 4)
            .most(Species.OTTER, 2)
            .most(Species.FOX, 2)
            .most(Species.OWL, 2)
            .most(Species.CROW, 3);
    }

    /** All others stay away. */
    static Country onlyFor(Species species, Country country) {
        for (Species other : Species.values()) if (other != species) country.limits.most(other, 0);
        return country;
    }

    /** How many of them live this close to another one. */
    static int withCompany(Country country, Species species, double distance) {
        int count = 0;
        for (Remembered one : country.ledger.animals()) {
            if (one.species != species) continue;
            for (Remembered other : country.ledger.animals()) {
                boolean isClose = Math.hypot(one.x - other.x, one.z - other.z) <= distance;
                if (other == one || other.species != species || !isClose) continue;
                count++;
                break;
            }
        }
        return count;
    }

    private static boolean isGrownUp(Remembered one) {
        return one.vitals.age > Weights.ADULT;
    }

    /** Is there no pair of grown up animals of this species that live too close to each other? */
    static boolean areFarApart(Country country, Species species) {
        for (Remembered a : country.ledger.animals()) for (Remembered b : country.ledger.animals()) {
            boolean counts = a != b && a.species == species && b.species == species;
            // Somebody may have moved in beside one that has just grown up. That is settled in the next round
            if (!counts || !isGrownUp(a) || !isGrownUp(b)) continue;
            // Those without a place try again in the next round
            if (a.vitals.crowded > 0 || b.vitals.crowded > 0) continue;
            if (Math.hypot(a.x - b.x, a.z - b.z) < Weights.SPACING) return false;
        }
        return true;
    }
}
