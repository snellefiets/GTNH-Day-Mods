package com.snellefiets.daywaterflows.flow;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class StepsTest {

    @Test
    void movesOnlyWhatIsThereAndFits() {
        assertEquals(2, Steps.moving(5, 3, 2));
        assertEquals(1, Steps.moving(1, 3, 2));
        assertEquals(1, Steps.moving(5, 7, 2));
        assertEquals(0, Steps.moving(5, 8, 2));
    }

    @Test
    void nothingMovesThroughAWall() {
        assertEquals(0, Steps.moving(5, IRuleWorld.WALL, 2));
        assertEquals(0, Steps.moving(IRuleWorld.WALL, 3, 2));
        assertEquals(0, Steps.fitting(IRuleWorld.WALL, 8));
    }

    @Test
    void fillsUpToTheTop() {
        assertEquals(8, Steps.fitting(0, 20));
        assertEquals(3, Steps.fitting(5, 8));
        assertEquals(1, Steps.fitting(5, 1));
        assertEquals(0, Steps.fitting(8, 1));
    }
}
