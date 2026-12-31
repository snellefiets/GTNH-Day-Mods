package com.snellefiets.daycreatures.bird;

import java.util.Random;

import com.snellefiets.daycreatures.mind.Chooser;
import com.snellefiets.daycreatures.mind.Goal;
import com.snellefiets.daycreatures.mind.Needs;
import com.snellefiets.daycreatures.seat.Seat;

/** What a bird feels like doing next. */
final class Wishes {

    // In ticks
    private static final int VISIT_EVERY = 60 * 20;
    /** After this time even the shyest one has a look at a human who stands still. */
    private static final int LONGEST_WITHOUT_VISIT = 3 * 60 * 20;
    private static final long NEVER = Long.MIN_VALUE;

    private final Nature nature;
    private final Random random;
    private final Needs needs = new Needs();
    private Goal goal = Goal.EXPLORE;
    private long lastVisit = NEVER;

    Wishes(Nature nature, Random random) {
        this.nature = nature;
        this.random = random;
        needs.hunger = random.nextFloat();
    }

    void pass(int ticks) {
        needs.pass(ticks, nature.temperament());
    }

    /**
     * @param now     the time of the world in ticks
     * @param hasHost whether there is somebody to visit
     */
    Goal choose(long now, boolean isNight, boolean hasHost) {
        if (lastVisit == NEVER) lastVisit = now - VISIT_EVERY;
        long without = now - lastVisit;
        boolean canVisit = hasHost && without >= VISIT_EVERY;
        boolean mustVisit = canVisit && !isNight && without >= LONGEST_WITHOUT_VISIT;
        goal = mustVisit ? Goal.VISIT : Chooser.choose(needs, nature.temperament(), isNight, canVisit, random);
        if (goal == Goal.VISIT) lastVisit = now;
        return goal;
    }

    /** It has got where it wanted to go. */
    void fulfil(Seat seat) {
        if (seat.kind == Seat.Kind.GROUND) {
            needs.hunger = 0;
        } else {
            needs.curiosity = 0;
        }
        if (goal == Goal.REST) needs.tiredness = 0;
    }
}
