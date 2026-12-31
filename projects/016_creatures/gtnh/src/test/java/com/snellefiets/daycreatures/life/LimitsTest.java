package com.snellefiets.daycreatures.life;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.Test;

/** Two hares around a player, and there may be two. */
class LimitsTest {

    private static final double[] PLAYER = { 0, 0 };
    private static final double[] CLOSE_BY = { 40, 0 };
    private static final double[] FAR_AWAY = { 500, 0 };

    private final Individual first = hare(10);
    private final Individual second = hare(20);
    private final List<Individual> both = Arrays.asList(first, second);
    private final Limits limits = new Limits(Collections.singletonList(PLAYER)).most(Species.HARE, 2);

    private static Individual hare(double x) {
        Vitals vitals = Vitals.settler(Species.HARE, 0, new Random(1));
        return new Individual(Species.HARE, vitals, new double[] { x, 0 }, false);
    }

    private boolean hasRoomFor(Individual one) {
        return !limits.isFullFor(one, Species.HARE, CLOSE_BY, both);
    }

    @Test
    void whoIsOnlyRememberedMakesRoomAtOnce() {
        assertFalse(hasRoomFor(null));
        first.decision = Decision.DIE;
        assertTrue(hasRoomFor(null));
        second.moveTo(FAR_AWAY);
        assertEquals(0, Limits.count(both, PLAYER, null));
        assertEquals(2, limits.roomForYoung(hare(30), both));
    }

    /** Everybody can still see them until they have really left. */
    @Test
    void whoWalksAroundTakesUpRoomToTheEnd() {
        first.isSeen = second.isSeen = true;
        first.decision = Decision.DIE;
        second.moveTo(FAR_AWAY);
        assertFalse(hasRoomFor(null));
        assertFalse(hasRoomFor(hare(300)));
        assertEquals(0, limits.roomForYoung(hare(30), both));
    }

    /** Otherwise all of them would die where only a few are too many. */
    @Test
    void whoIsThereAnywayFindsAnotherPlaceAsSoonAsEnoughHaveToGo() {
        Individual third = hare(30);
        first.isSeen = second.isSeen = third.isSeen = true;
        assertFalse(hasRoomFor(third));
        first.decision = Decision.DIE;
        assertTrue(hasRoomFor(third));
    }

    @Test
    void nobodyCountsTwice() {
        first.isSeen = true;
        first.moveTo(CLOSE_BY);
        assertEquals(2, Limits.count(both, PLAYER, null));
        assertEquals(1, Limits.count(both, PLAYER, second));
    }
}
