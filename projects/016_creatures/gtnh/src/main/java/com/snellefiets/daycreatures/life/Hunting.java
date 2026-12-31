package com.snellefiets.daycreatures.life;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import com.snellefiets.daycreatures.mind.Weights;

/**
 * One round of hunting where nobody is there to see it. Whoever walks around in front of a player is only hunted for
 * real.
 */
final class Hunting {

    /** In one round. */
    private static final int TRIES = 5;
    /** So many have to be around for each try. The fewer there are, the harder they are to find. */
    private static final int FOR_ONE_TRY = 3;
    /** So much easier it is to catch a young or a starving one. */
    private static final float WEAK = 1.6F;
    private static final float STARVING = 0.3F;

    private final Scene scene;
    private final Random random;

    Hunting(Scene scene, Random random) {
        this.scene = scene;
        this.random = random;
    }

    /** Would this one hunt at all? */
    static boolean isHungry(Individual hunter) {
        return !hunter.named && hunter.vitals.fed < Weights.SATED;
    }

    /** @return whom it caught, {@code null} if it had no luck */
    Individual hunt(Individual hunter) {
        List<Individual> prey = around(hunter);
        Collections.shuffle(prey, random);
        int tries = Math.min(TRIES, (prey.size() + FOR_ONE_TRY - 1) / FOR_ONE_TRY);
        for (Individual one : prey.subList(0, tries)) {
            Prey kind = hunter.species.habits.prey(one.species);
            boolean isWeak = !one.isAdult() || one.vitals.fed < STARVING;
            if (random.nextFloat() >= kind.chance * (isWeak ? WEAK : 1)) continue;
            one.decision = Decision.DIE;
            hunter.vitals.feed(kind.fills);
            Carrion.leave(scene, one, Carrion.LEFTOVERS);
            return one;
        }
        return null;
    }

    private List<Individual> around(Individual hunter) {
        List<Individual> around = new ArrayList<>();
        for (Prey kind : hunter.species.habits.prey) {
            for (Individual one : scene.of(kind.species)) {
                boolean isThere = one.decision != Decision.DIE && one.isWithin(Weights.AROUND, hunter);
                if (isThere && !one.named && !one.isSeen) around.add(one);
            }
        }
        return around;
    }

    /** How much there is to hunt around this place. */
    static float supply(Scene scene, Habits habits, double[] place) {
        float supply = 0;
        for (Prey kind : habits.prey) {
            supply += Limits.count(scene.of(kind.species), place, null) * kind.worth();
        }
        return supply;
    }
}
