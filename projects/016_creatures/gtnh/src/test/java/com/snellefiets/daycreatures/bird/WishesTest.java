package com.snellefiets.daycreatures.bird;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.api.Test;

import com.snellefiets.daycreatures.mind.Goal;
import com.snellefiets.daycreatures.seat.Seat;

class WishesTest {

    private static final int MOVES_EVERY = 35 * 20;
    private static final int MINUTE = 60 * 20;
    private static final int BIRDS = 500;
    private static final Seat FENCE = new Seat(new double[] { 0, 65, 0 }, Seat.Kind.BUILT, 1);
    private static final Seat MEADOW = new Seat(new double[] { 0, 64, 0 }, Seat.Kind.GROUND, 0);

    private static Seat goalOf(Goal goal) {
        return goal == Goal.FORAGE ? MEADOW : FENCE;
    }

    @Test
    void everyBirdComesToSomebodyWhoStandsStill() {
        for (int seed = 0; seed < BIRDS; seed++) {
            Random random = new Random(seed);
            Wishes wishes = new Wishes(new Nature(random), random);
            int now = 0;
            Goal goal;
            do {
                now += MOVES_EVERY;
                wishes.pass(MOVES_EVERY);
                goal = wishes.choose(now, false, true);
                wishes.fulfil(goalOf(goal));
            } while (goal != Goal.VISIT && now < 10 * MINUTE);
            assertTrue(now <= 4 * MINUTE, "bird " + seed + " came after " + now + " ticks");
        }
    }

    @Test
    void leavesHimAloneForAMinute() {
        Random random = new Random(1);
        Wishes wishes = new Wishes(new Nature(random), random);
        long last = -MINUTE;
        for (int now = 0; now < 1000 * MINUTE; now += MINUTE / 4) {
            wishes.pass(MINUTE / 4);
            Goal goal = wishes.choose(now, false, true);
            wishes.fulfil(goalOf(goal));
            if (goal != Goal.VISIT) continue;
            assertTrue(now - last >= MINUTE, "again after " + (now - last) + " ticks");
            last = now;
        }
    }

    @Test
    void visitsNobodyIfThereIsNobody() {
        Random random = new Random(1);
        Wishes wishes = new Wishes(new Nature(random), random);
        for (int now = 0; now < 100 * MINUTE; now += MINUTE) {
            wishes.pass(MINUTE);
            assertNotEquals(Goal.VISIT, wishes.choose(now, false, false));
        }
    }
}
