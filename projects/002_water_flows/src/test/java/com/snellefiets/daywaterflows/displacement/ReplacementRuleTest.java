package com.snellefiets.daywaterflows.displacement;

import static com.snellefiets.daywaterflows.flow.IRuleWorld.FULL;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.snellefiets.daywaterflows.displacement.ReplacementRule.NewBlock;

class ReplacementRuleTest {

    private static final int NOTHING_AFTER = 0;

    private final Changer changer = new Changer();

    /** Does whatever a test wants and remembers what went into its tank. */
    private static final class Changer implements ReplacementRule.IChanger {

        boolean onlyNeedsRoom;
        boolean hasTank;
        boolean isExempt;
        int tank;

        @Override
        public boolean onlyNeedsRoom() {
            return onlyNeedsRoom;
        }

        @Override
        public boolean collects(int steps) {
            tank += hasTank ? steps : 0;
            return hasTank;
        }

        @Override
        public boolean isExempt() {
            return isExempt;
        }
    }

    private static int displaced(int before, NewBlock newBlock) {
        return ReplacementRule.displaced(before, newBlock, NOTHING_AFTER);
    }

    @Test
    void aStoneDisplacesEverything() {
        for (int before = 1; before <= FULL; before++) {
            assertEquals(before, displaced(before, NewBlock.OTHER));
            assertFalse(ReplacementRule.isTaken(before, NewBlock.OTHER, changer));
        }
    }

    @Test
    void whoeverTakesAFullBlockHasIt() {
        assertTrue(ReplacementRule.isTaken(FULL, NewBlock.AIR, changer));
    }

    /** A bucket never takes a partial block, so it was only cleared away. */
    @Test
    void aPartialBlockThatIsClearedAwayGivesWay() {
        for (int before = 1; before < FULL; before++) {
            assertEquals(before, displaced(before, NewBlock.AIR));
            assertFalse(ReplacementRule.isTaken(before, NewBlock.AIR, changer));
        }
    }

    @Test
    void whoeverOnlyNeedsTheRoomDoesNotTakeAFullBlock() {
        changer.onlyNeedsRoom = true;
        assertFalse(ReplacementRule.isTaken(FULL, NewBlock.AIR, changer));
    }

    @Test
    void aPartialBlockIsGoneOnceItIsInATank() {
        changer.hasTank = true;
        assertTrue(ReplacementRule.isTaken(3, NewBlock.AIR, changer));
        assertEquals(3, changer.tank);
    }

    /** It fills them in itself, so otherwise it would get them twice. */
    @Test
    void aFullBlockNeverGoesIntoTheTankHere() {
        changer.hasTank = true;
        assertTrue(ReplacementRule.isTaken(FULL, NewBlock.AIR, changer));
        assertEquals(0, changer.tank);
    }

    @Test
    void nothingGoesIntoATankIfTheBlockIsNotEmpty() {
        changer.hasTank = true;
        assertFalse(ReplacementRule.isTaken(3, NewBlock.OTHER, changer));
        assertEquals(0, changer.tank);
    }

    @Test
    void whoeverIsExemptMayDeleteLiquid() {
        changer.isExempt = true;
        assertTrue(ReplacementRule.isTaken(5, NewBlock.OTHER, changer));
    }

    /** Thawing gives a full block back, but for less it would be too much. */
    @Test
    void onlyAFullBlockMayFreeze() {
        assertEquals(0, displaced(FULL, NewBlock.FROZEN));
        assertEquals(5, displaced(5, NewBlock.FROZEN));
    }

    @Test
    void fireEvaporatesIt() {
        assertEquals(0, displaced(FULL, NewBlock.FIRE));
        assertEquals(2, displaced(2, NewBlock.OTHER));
    }

    @Test
    void aFullBlockOfTheSameLiquidBringsItsOwnSteps() {
        assertEquals(3, ReplacementRule.displaced(3, NewBlock.SAME_LIQUID, FULL));
        assertEquals(0, ReplacementRule.displaced(FULL, NewBlock.SAME_LIQUID, FULL));
    }

    @Test
    void aLowerLevelDisplacesTheDifference() {
        assertEquals(6, ReplacementRule.displaced(FULL, NewBlock.SAME_LIQUID, 2));
        assertEquals(0, ReplacementRule.displaced(2, NewBlock.SAME_LIQUID, 5));
    }
}
