package com.snellefiets.daycreatures.mind;

import java.util.Random;

/** Picks what to do next: the most pressing need wins, with a little chance. */
public final class Chooser {

    private Chooser() {}

    /** @param canVisit it is day, there was no visit today yet, and there is somebody or something to visit */
    public static Goal choose(Needs needs, Temperament temperament, boolean night, boolean canVisit, Random random) {
        if (needs.fear > Weights.AFRAID) return Goal.FLEE;
        if (night) return Goal.SLEEP;
        Goal best = Goal.EXPLORE;
        float highest = needs.curiosity * Weights.EXPLORE + chance(random);
        float forage = needs.hunger * Weights.FORAGE + chance(random);
        if (forage > highest) {
            best = Goal.FORAGE;
            highest = forage;
        }
        float rest = needs.tiredness * Weights.REST + chance(random);
        if (rest > highest) {
            best = Goal.REST;
            highest = rest;
        }
        if (canVisit) {
            float courage = Weights.SHY_VISIT + (1 - Weights.SHY_VISIT) * temperament.boldness;
            if (needs.curiosity * Weights.EXPLORE * courage + chance(random) > highest) best = Goal.VISIT;
        }
        return best;
    }

    private static float chance(Random random) {
        return (random.nextFloat() * 2 - 1) * Weights.CHANCE;
    }
}
