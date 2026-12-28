package com.snellefiets.daywaterflows.pump;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;

import org.junit.jupiter.api.Test;

class PumpRuleTest {

    private final PumpRule rule = new PumpRule();

    /** One round over this many partial blocks, none of which yields anything. Also counts who had a turn. */
    private void round(int[] turns, int max) {
        for (int i = 0; i < turns.length; i++) {
            if (rule.takesTurn(max)) {
                turns[i]++;
            }
        }
        rule.tickEnd();
    }

    @Test
    void itEndsAfterTwoRoundsWithoutABucket() {
        assertTrue(rule.switchedOff());
        assertFalse(rule.switchedOff());
    }

    @Test
    void aBucketStartsTheCountAgain() {
        for (int turn = 0; turn < 5; turn++) {
            rule.gotBucket();
            assertTrue(rule.switchedOff());
            assertTrue(rule.switchedOff());
        }
        assertFalse(rule.switchedOff());
    }

    /** Too many for one tick: everyone gets a turn, and then it starts over. */
    @Test
    void everyoneGetsATurn() {
        int[] turns = new int[2500];
        for (int round = 1; round <= 3; round++) {
            round(turns, 1000);
            assertEquals(
                Math.min(round * 1000, 2500),
                Arrays.stream(turns)
                    .sum());
        }
        round(turns, 1000);
        assertEquals(2, turns[0]);
        assertEquals(2, turns[999]);
        assertEquals(1, turns[1000]);
        assertEquals(1, turns[2499]);
    }

    /** As long as not all had their turn, the pump stays on. Afterwards it stops too. */
    @Test
    void withALimitItStillStops() {
        int[] turns = new int[2500];
        int rounds = 0;
        boolean on = true;
        while (on) {
            round(turns, 1000);
            rounds++;
            on = rule.switchedOff() && rule.switchedOff();
            assertTrue(rounds < 10);
        }
        assertEquals(3, rounds);
        assertEquals(
            2500,
            Arrays.stream(turns)
                .sum());
    }

    /** After a bucket everything around has changed, then the search begins at the front. */
    @Test
    void startsOverAfterABucket() {
        int[] turns = new int[2500];
        round(turns, 1000);
        rule.gotBucket();
        rule.tickEnd();
        round(turns, 1000);
        assertEquals(2, turns[0]);
        assertEquals(0, turns[1000]);
    }

    @Test
    void aSmallRoundNeedsNoLimit() {
        int[] turns = new int[1000];
        round(turns, 1000);
        round(turns, 1000);
        assertEquals(
            2000,
            Arrays.stream(turns)
                .sum());
        assertTrue(rule.switchedOff());
        assertFalse(rule.switchedOff());
    }

    private static final boolean IN_PIPE = true;
    private static final boolean IN_LAKE = false;

    @Test
    void getsAPartialBlockThatWasFilledUp() {
        assertTrue(rule.fillUp(() -> true, IN_LAKE, 1));
        assertTrue(rule.switchedOff());
        assertTrue(rule.switchedOff());
    }

    @Test
    void leavesABlockWithTooLittleAroundItStanding() {
        assertFalse(rule.fillUp(() -> false, IN_LAKE, 1));
    }

    /** A no would mean there that the pipe cannot go deeper. */
    @Test
    void mayAlwaysGoOnBelowItsPipe() {
        assertTrue(rule.fillUp(() -> false, IN_PIPE, 0));
    }

    @Test
    void looksAroundOnlySoManyBlocksPerTick() {
        assertFalse(rule.fillUp(() -> false, IN_LAKE, 1));
        assertFalse(rule.fillUp(() -> { throw new AssertionError("It was not this one's turn"); }, IN_LAKE, 1));
    }
}
