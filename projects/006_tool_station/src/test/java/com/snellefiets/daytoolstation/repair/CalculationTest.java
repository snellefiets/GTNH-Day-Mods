package com.snellefiets.daytoolstation.repair;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.snellefiets.daytoolstation.repair.Calculation.LastIngot;

/** Iron pickaxe with durability 688, one ingot restores 80. */
class CalculationTest {

    private static final int DURABILITY = 688;
    private static final int NO_LIMIT = Integer.MAX_VALUE;
    private static final LastIngot WHOLE = LastIngot.STAYS_IN_THE_SLOT;
    private static final LastIngot PARTIAL = LastIngot.IS_USED_IN_PART;

    /** A fixed gain per slot. */
    private static final class Pickaxe implements Calculation.Workpiece {

        private final int[] gain;
        private int missing;
        private int repairsLeft = NO_LIMIT;

        Pickaxe(int missing, int... gain) {
            this.missing = missing;
            this.gain = gain;
        }

        Pickaxe withLimit(int repairs) {
            repairsLeft = repairs;
            return this;
        }

        @Override
        public boolean accepts(int slot) {
            return repairsLeft > 0;
        }

        @Override
        public int missing() {
            return missing;
        }

        @Override
        public int gain(int slot) {
            return gain[slot];
        }

        @Override
        public void consume(int slot) {
            missing = Math.max(0, missing - gain[slot]);
            repairsLeft--;
        }

        int durability() {
            return DURABILITY - missing;
        }
    }

    private static int[] slots(int... amounts) {
        return amounts;
    }

    @Test
    void wholeIngotsLeavesLessThanOneToRepair() {
        Pickaxe pickaxe = new Pickaxe(540, 80);
        assertArrayEquals(slots(6), Calculation.count(pickaxe, slots(16), WHOLE));
        assertEquals(628, pickaxe.durability());
    }

    @Test
    void fullGoesAllTheWay() {
        Pickaxe pickaxe = new Pickaxe(540, 80);
        assertArrayEquals(slots(7), Calculation.count(pickaxe, slots(16), PARTIAL));
        assertEquals(688, pickaxe.durability());
    }

    @Test
    void noneIsWorthItForSeventy() {
        assertArrayEquals(slots(0), Calculation.count(new Pickaxe(70, 80), slots(16), WHOLE));
        assertArrayEquals(slots(1), Calculation.count(new Pickaxe(70, 80), slots(16), PARTIAL));
    }

    @Test
    void anExactFitIsTaken() {
        Pickaxe pickaxe = new Pickaxe(160, 80);
        assertArrayEquals(slots(2), Calculation.count(pickaxe, slots(16), WHOLE));
        assertEquals(688, pickaxe.durability());
    }

    @Test
    void tooFewIngotsAreAllTaken() {
        assertArrayEquals(slots(3), Calculation.count(new Pickaxe(540, 80), slots(3), WHOLE));
        assertArrayEquals(slots(3), Calculation.count(new Pickaxe(540, 80), slots(3), PARTIAL));
    }

    @Test
    void theFirstSlotIsEmptiedFirst() {
        assertArrayEquals(slots(4, 0, 3), Calculation.count(new Pickaxe(540, 80, 80, 80), slots(4, 0, 9), PARTIAL));
    }

    @Test
    void somethingSmallerInTheNextSlotStillFits() {
        assertArrayEquals(slots(1, 2), Calculation.count(new Pickaxe(120, 80, 20), slots(5, 5), WHOLE));
    }

    @Test
    void anIntactToolCostsNothing() {
        assertArrayEquals(slots(0), Calculation.count(new Pickaxe(0, 80), slots(16), PARTIAL));
    }

    @Test
    void nothingMoreWithoutAGain() {
        assertArrayEquals(slots(0, 7), Calculation.count(new Pickaxe(540, 0, 80), slots(64, 64), PARTIAL));
    }

    @Test
    void neverMoreThanTheRuleStillAllows() {
        assertArrayEquals(slots(3), Calculation.count(new Pickaxe(540, 80).withLimit(3), slots(16), WHOLE));
        assertArrayEquals(slots(3), Calculation.count(new Pickaxe(540, 80).withLimit(3), slots(16), PARTIAL));
    }

    @Test
    void theLimitAppliesToAllSlotsTogether() {
        Pickaxe pickaxe = new Pickaxe(540, 80, 80).withLimit(3);
        assertArrayEquals(slots(2, 1), Calculation.count(pickaxe, slots(2, 9), PARTIAL));
    }

    @Test
    void anEmptySlotIsLeftOutOfTheConsumption() {
        assertArrayEquals(slots(4, 3), Calculation.perFilledSlot(slots(4, 0, 3), slot -> slot != 1));
    }

    @Test
    void aFilledSlotThatCostsNothingKeepsItsPlace() {
        assertArrayEquals(slots(0, 7), Calculation.perFilledSlot(slots(0, 7, 0), slot -> slot != 2));
    }
}
