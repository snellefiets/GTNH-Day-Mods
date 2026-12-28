package com.snellefiets.daywaterflows.pipe;

import static com.snellefiets.daywaterflows.pipe.PipeReplica.CREOSOTE;
import static com.snellefiets.daywaterflows.pipe.PipeReplica.EU;
import static com.snellefiets.daywaterflows.pipe.PipeReplica.WATER;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.snellefiets.daylib.api.IPowerUnit;
import com.snellefiets.daylib.api.IdleReason;
import com.snellefiets.daywaterflows.pipe.PipeReplica.Basin;
import com.snellefiets.daywaterflows.pipe.PipeReplica.SteamSupply;
import com.snellefiets.daywaterflows.pipe.PipeReplica.Values;

class IntakeLogicTest {

    private final Values values = new Values();
    private final IntakeLogic logic = new IntakeLogic(values);
    private final Basin source = new Basin(WATER, 100, 100);
    private final SteamSupply steam = new SteamSupply(1000);
    private final List<IPowerUnit> units = new ArrayList<>(Arrays.asList(steam));
    private boolean connected = true;

    private int work() {
        return logic.work(source, units, connected);
    }

    private PipeEndState state() {
        return logic.report(source, units, connected).state;
    }

    @Test
    void oneStepPerUnitAndCycle() {
        assertEquals(1, work());
        assertEquals(125, logic.buffer.liters());
        assertEquals(1000 - EU, steam.eu);
        SteamSupply second = new SteamSupply(1000);
        units.add(second);
        units.add(new SteamSupply(1000));
        units.add(new SteamSupply(1000));
        assertEquals(4, work());
        assertEquals(625, logic.buffer.liters());
        assertEquals(95, source.steps);
        assertEquals(1000 - 2 * EU, steam.eu);
        assertEquals(1000 - EU, second.eu);
    }

    @Test
    void anEmptyUnitDoesNotHoldUpTheOthers() {
        units.add(0, new SteamSupply(EU - 1));
        assertEquals(1, work());
        assertEquals(1000 - EU, steam.eu);
    }

    @Test
    void fullMeansStopWithoutConsumption() {
        for (int i = 0; i < 30; i++) {
            work();
        }
        assertEquals(1000, logic.buffer.liters());
        assertEquals(1000 - 8 * EU, steam.eu);
        assertEquals(PipeEndState.PIPES_FULL, state());
        logic.buffer.remove(124);
        assertEquals(0, work(), "For 124 L no eighth comes");
        logic.buffer.remove(1);
        assertEquals(1, work());
        assertEquals(1000, logic.buffer.liters());
    }

    @Test
    void whatTheSourceDoesNotGiveCostsNothing() {
        source.locked = true;
        assertEquals(0, work());
        assertEquals(1000, steam.eu);
        assertNull(logic.buffer.liquid());
    }

    @Test
    void anotherLiquidWaitsUntilTheTankIsEmpty() {
        work();
        source.liquid = CREOSOTE;
        assertEquals(0, work());
        logic.buffer.remove(125);
        assertEquals(1, work());
        assertEquals(CREOSOTE, logic.buffer.liquid());
    }

    @Test
    void switchedOffEverythingStops() {
        work();
        values.stopped = WATER;
        assertEquals(0, work());
        assertEquals(PipeEndState.OFF, state());
        values.stopped = null;
        values.running = false;
        assertEquals(0, work());
        assertEquals(PipeEndState.OFF, state());
        assertEquals(125, logic.buffer.liters());
    }

    @Test
    void theReasonWhenNothingRuns() {
        assertEquals(PipeEndState.RUNNING, state());
        steam.eu = EU - 1;
        assertEquals(PipeEndState.NO_STEAM, state());
        steam.eu = 0;
        assertEquals(PipeEndState.NO_STEAM, state());
        steam.idleReason = IdleReason.REDSTONE;
        assertEquals(PipeEndState.UNIT_OFF, state());
        steam.idleReason = IdleReason.VENT_BLOCKED;
        assertEquals(PipeEndState.UNIT_OFF, state());
        units.add(new SteamSupply(0));
        assertEquals(PipeEndState.NO_STEAM, state(), "One is on, only steam is missing");
        units.clear();
        assertEquals(PipeEndState.NO_UNIT, state());
        connected = false;
        assertEquals(PipeEndState.NO_PIPE, state());
        source.obstacle = PipeEndState.NOT_LOADED;
        assertEquals(PipeEndState.NOT_LOADED, state());
    }

    @Test
    void emptySource() {
        source.steps = 0;
        assertEquals(0, work());
        assertEquals(PipeEndState.SOURCE_EMPTY, state());
        assertEquals(1000, steam.eu);
    }

    @Test
    void withoutPipeOrBehindAnObstacleNothingIsTakenIn() {
        connected = false;
        assertEquals(0, work());
        connected = true;
        source.obstacle = PipeEndState.NOT_LOADED;
        assertEquals(0, work());
        assertEquals(100, source.steps);
    }

    /** Even if it costs nothing: redstone stops it. */
    @Test
    void freeDoesNotMeanWithoutUnit() {
        values.eu = 0;
        steam.eu = 0;
        assertEquals(1, work());
        steam.idleReason = IdleReason.REDSTONE;
        assertEquals(0, work());
    }

    @Test
    void theSpeedIsTheAverageOfTheLastFourCycles() {
        assertEquals(0, logic.report(source, units, true).litersPerSecond);
        work();
        work();
        assertEquals(62, logic.report(source, units, true).litersPerSecond);
        work();
        work();
        assertEquals(125, logic.report(source, units, true).litersPerSecond);
        source.steps = 0;
        for (int i = 0; i < 3; i++) {
            work();
            assertEquals(PipeEndState.RUNNING, state(), "The display does not flicker");
        }
        work();
        assertEquals(PipeEndState.SOURCE_EMPTY, state());
    }
}
