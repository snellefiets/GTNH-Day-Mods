package com.snellefiets.daywaterflows.leveling;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class RunnerBudgetTest {

    private static final int OF_PLAYER = 81;

    private final RunnerBudget budget = new RunnerBudget();

    @Test
    void oneSinglePlayerGetsExactlyTheirColumns() {
        assertEquals(5 * ColumnRunner.WET, budget.next(5, OF_PLAYER, OF_PLAYER));
    }

    @Test
    void twoPlayersFarApartGetTwiceAsMuch() {
        assertEquals(2 * 5 * ColumnRunner.WET, budget.next(5, 2 * OF_PLAYER, OF_PLAYER));
    }

    /** With only a few chunks one pass is worth less than one step of the effort. */
    @Test
    void nothingIsLostWhenDividing() {
        int sum = 0;
        for (int i = 0; i < OF_PLAYER; i++) {
            int effort = budget.next(1, 1, OF_PLAYER);
            assertTrue(effort <= 1);
            sum += effort;
        }
        assertEquals(ColumnRunner.WET, sum);
    }

    @Test
    void everyPlayerGetsADryColumn() {
        assertEquals(1, RunnerBudget.dry(1, OF_PLAYER));
        assertEquals(1, RunnerBudget.dry(OF_PLAYER, OF_PLAYER));
        assertEquals(2, RunnerBudget.dry(OF_PLAYER + 1, OF_PLAYER));
    }
}
