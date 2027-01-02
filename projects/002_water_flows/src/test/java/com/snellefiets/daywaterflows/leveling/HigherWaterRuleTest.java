package com.snellefiets.daywaterflows.leveling;

import static com.snellefiets.daywaterflows.flow.IRuleWorld.FULL;
import static com.snellefiets.daywaterflows.flow.IRuleWorld.WALL;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.snellefiets.daywaterflows.flow.FlowRules;
import com.snellefiets.daywaterflows.flow.TestWorld;

class HigherWaterRuleTest {

    private static final int RANGE = 64;
    private static final int TICKS_PER_ROUND = 5;
    private static final int TICKS_PER_MINUTE = 20 * 60;

    private final FlowRules flowRules = new FlowRules(2, 4, 8);
    private final HigherWaterRule rule = new HigherWaterRule(flowRules, RANGE, 2);

    @Test
    void fetchesOneStepFromTheEndOfTheRange() {
        TestWorld ditch = gentleDitch(RANGE + 1);
        assertTrue(rule.fetch(ditch, 0, 0, 0));
        assertEquals(7, ditch.actual(0, 0, 0));
        assertEquals(FULL - 1, ditch.actual(RANGE, 0, 0));
    }

    @Test
    void doesNotLookFurtherThanTheRange() {
        assertNothingMoves(gentleDitch(RANGE + 2));
    }

    @Test
    void theFirstOneThatIsClearlyHigherGives() {
        TestWorld ditch = gentleDitch(20);
        ditch.set(5, 0, 0, FULL);
        rule.fetch(ditch, 0, 0, 0);
        assertEquals(FULL - 1, ditch.actual(5, 0, 0));
        assertEquals(FULL, ditch.actual(19, 0, 0));
    }

    /** All sides have the same level, so nothing shows the way. */
    @Test
    void withoutAHigherNeighborItStaysWhereItIs() {
        TestWorld ditch = gentleDitch(10);
        ditch.set(1, 0, 0, 6);
        assertNothingMoves(ditch);
    }

    @Test
    void endsAtWallsDryBlocksDeeperWaterAndLowerWater() {
        int[][] obstacles = { { 0, WALL }, { 0, 0 }, { 1, 1 }, { 0, 5 } };
        for (int[] obstacle : obstacles) {
            TestWorld ditch = gentleDitch(10);
            ditch.set(5, obstacle[0], 0, obstacle[1]);
            assertNothingMoves(ditch);
        }
    }

    @Test
    void rangeZeroSwitchesItOff() {
        TestWorld ditch = gentleDitch(2);
        assertFalse(new HigherWaterRule(flowRules, 0, 2).fetch(ditch, 0, 0, 0));
    }

    /** The neighbor shows the way with 1 step, even if a block only gives from a bigger difference on. */
    @Test
    void aBiggerDifferenceOnlyCountsAtTheEnd() {
        HigherWaterRule careful = new HigherWaterRule(flowRules, RANGE, 3);
        TestWorld ditch = gentleDitch(10);
        assertFalse(careful.fetch(ditch, 0, 0, 0));
        ditch.set(0, 0, 0, 5);
        assertTrue(careful.fetch(ditch, 0, 0, 0));
    }

    @Test
    void calmWaterStaysAsItIs() {
        TestWorld lake = new TestWorld(40, 2, 40);
        for (int x = 0; x < lake.width; x++) {
            for (int z = 0; z < lake.depth; z++) {
                lake.set(x, 0, z, 6 + lake.random(2));
            }
        }
        int[] before = lake.all();
        for (int i = 0; i < 50_000; i++) {
            assertFalse(rule.fetch(lake, lake.random(40), 0, lake.random(40)));
        }
        assertArrayEquals(before, lake.all());
    }

    @Test
    void followsTheDitchAroundCorners() {
        TestWorld ditch = new TestWorld(8, 2, 8);
        ditch.fill(0, 1, WALL);
        for (int i = 0; i < 8; i++) {
            ditch.set(i, 0, 0, 7);
            ditch.set(7, 0, i, 7);
            ditch.set(i, 0, 7, 7);
        }
        ditch.set(0, 0, 0, 6);
        ditch.set(0, 0, 7, FULL);
        assertTrue(rule.fetch(ditch, 0, 0, 0));
        assertEquals(7, ditch.actual(0, 0, 7));
    }

    /**
     * Two ditches as on a played plantation, joined at the far end, each with an outlet in front that gives at most 1
     * step per second. Together with the other rules they are at 7/8 everywhere after 10 minutes.
     */
    @Test
    void theDitchesOfAPlantationFillUpToTheEnd() {
        String[] levels = { "8777777776666777777777666666666", "8777777766666666666666666666666" };
        int length = levels[0].length();
        int last = length - 1;
        TestWorld field = new TestWorld(4, 2, length);
        field.fill(0, 1, WALL);
        for (int z = 0; z < length; z++) {
            field.set(0, 0, z, levels[0].charAt(z) - '0');
            field.set(3, 0, z, levels[1].charAt(z) - '0');
        }
        field.set(1, 0, last, 5);
        field.set(2, 0, last, 5);
        long expected = field.sum();
        LevelingRule levelingRule = new LevelingRule(flowRules, 32, 2);
        int column = 0;
        for (int tick = 1; tick <= 10 * TICKS_PER_MINUTE; tick++) {
            int x = column % 4;
            int z = column / 4;
            column = (column + 1) % (4 * length);
            levelingRule.levelOut(field, x, 0, z);
            rule.fetch(field, x, 0, z);
            if (tick % TICKS_PER_ROUND == 0) {
                field.round(flowRules);
            }
            if (tick % 20 == 0) {
                expected += 2 - field.insert(0, 0, 0, 1) - field.insert(3, 0, 0, 1);
            }
            assertEquals(expected, field.sum());
        }
        for (int z = 0; z < length; z++) {
            assertTrue(field.actual(0, 0, z) >= 7 && field.actual(3, 0, z) >= 7, "block " + z);
        }
        assertTrue(field.actual(1, 0, last) >= 7 && field.actual(2, 0, last) >= 7, "the joint");
    }

    /** 6/8 in front, 8/8 in the last block, 7/8 in between. */
    private static TestWorld gentleDitch(int length) {
        TestWorld ditch = new TestWorld(length, 2, 1);
        ditch.fill(0, 1, 7);
        ditch.set(0, 0, 0, 6);
        ditch.set(length - 1, 0, 0, FULL);
        return ditch;
    }

    private void assertNothingMoves(TestWorld ditch) {
        int[] before = ditch.all();
        for (int i = 0; i < 50; i++) {
            assertFalse(rule.fetch(ditch, 0, 0, 0));
        }
        assertArrayEquals(before, ditch.all());
    }
}
