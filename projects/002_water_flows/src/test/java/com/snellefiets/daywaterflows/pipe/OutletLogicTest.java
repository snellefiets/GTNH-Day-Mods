package com.snellefiets.daywaterflows.pipe;

import static com.snellefiets.daywaterflows.pipe.PipeReplica.CREOSOTE;
import static com.snellefiets.daywaterflows.pipe.PipeReplica.WATER;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

import com.snellefiets.daywaterflows.pipe.PipeReplica.Basin;
import com.snellefiets.daywaterflows.pipe.PipeReplica.Values;

class OutletLogicTest {

    private final Values values = new Values();
    private final OutletLogic logic = new OutletLogic(values);
    private final Basin target = new Basin(null, 0, 100);

    private PipeEndState state() {
        return logic.report(target).state;
    }

    @Test
    void onlyWholeSteps() {
        assertEquals(124, logic.fill(WATER, 124, true));
        assertEquals(0, logic.work(target));
        assertEquals(PipeEndState.WAITING, state());
        assertEquals(1, logic.fill(WATER, 1, true));
        assertEquals(1, logic.work(target));
        assertEquals(1, target.steps);
        assertNull(logic.buffer.liquid());
    }

    /** This is how GregTech asks for the free room. */
    @Test
    void theLargestNumberDoesNotOverflow() {
        assertEquals(1000, logic.fill(WATER, Integer.MAX_VALUE, false));
        assertEquals(0, logic.buffer.liters());
        logic.fill(WATER, 700, true);
        assertEquals(300, logic.fill(WATER, Integer.MAX_VALUE, false));
        assertEquals(300, logic.fill(WATER, Integer.MAX_VALUE, true));
        assertEquals(0, logic.fill(WATER, 1, true));
        assertEquals(8, logic.work(target));
    }

    @Test
    void fullItStopsAndGoesOnByItself() {
        target.room = 1;
        logic.fill(WATER, 1000, true);
        assertEquals(1, logic.work(target));
        assertEquals(0, logic.work(target));
        for (int i = 0; i < 3; i++) {
            logic.work(target);
        }
        assertEquals(PipeEndState.FULL, state());
        assertEquals(875, logic.buffer.liters());
        target.room = 100;
        assertEquals(PipeEndState.RUNNING, state());
        assertEquals(7, logic.work(target));
    }

    @Test
    void onlyOneLiquidAtATime() {
        logic.fill(WATER, 100, true);
        assertEquals(0, logic.fill(CREOSOTE, 100, true));
        logic.buffer.remove(100);
        assertEquals(100, logic.fill(CREOSOTE, 100, true));
    }

    @Test
    void switchedOffItTakesAndGivesNothing() {
        logic.fill(WATER, 500, true);
        values.stopped = WATER;
        assertEquals(0, logic.fill(WATER, 100, true));
        assertEquals(0, logic.work(target));
        assertEquals(PipeEndState.OFF, state());
        assertEquals(500, logic.buffer.liters());
        values.stopped = null;
        assertEquals(4, logic.work(target));
    }

    @Test
    void anObstacleComesFirst() {
        logic.fill(WATER, 500, true);
        target.obstacle = PipeEndState.NOT_POSSIBLE;
        assertEquals(0, logic.work(target));
        assertEquals(PipeEndState.NOT_POSSIBLE, state());
    }

    @Test
    void whatIsNotAcceptedOutsideStaysInTheTank() {
        logic.fill(WATER, 500, true);
        target.locked = true;
        assertEquals(0, logic.work(target));
        assertEquals(500, logic.buffer.liters());
    }
}
