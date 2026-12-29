package com.snellefiets.daylib.tickday;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.snellefiets.daylib.api.TickDay;
import com.snellefiets.daylib.tickday.TickDayClock.Due;

class TickDayClockTest {

    private final TickDayClock clock = new TickDayClock();

    /** @return ticks until this is due, everything before has to be nothing */
    private int ticksUntil(Due due) {
        for (int ticks = 1; ticks <= TickDay.LENGTH; ticks++) {
            Due now = clock.tick(true);
            if (now == due) return ticks;
            assertEquals(Due.NOTHING, now);
        }
        throw new AssertionError(due + " never came");
    }

    @Test
    void exactlyOneDayBetweenTwoTickDays() {
        for (int day = 0; day < 3; day++) {
            assertEquals(TickDay.LENGTH - TickDay.WARNING, ticksUntil(Due.WARNING));
            assertEquals(30, clock.secondsLeft());
            assertEquals(TickDay.WARNING, ticksUntil(Due.TICK_DAY));
            clock.restart();
            assertEquals(TickDay.LENGTH, clock.ticksLeft());
        }
    }

    @Test
    void secondsAreRoundedUp() {
        assertEquals(0, TickDayClock.toSeconds(0));
        assertEquals(1, TickDayClock.toSeconds(1));
        assertEquals(1, TickDayClock.toSeconds(20));
        assertEquals(2, TickDayClock.toSeconds(21));
    }

    @Test
    void setTo35SecondsItWarnsAfterFive() {
        clock.set(35 * 20);
        assertEquals(5 * 20, ticksUntil(Due.WARNING));
        assertEquals(30, clock.secondsLeft());
        assertEquals(TickDay.WARNING, ticksUntil(Due.TICK_DAY));
    }

    @Test
    void setTo5SecondsItWarnsAtOnceWithTheRealTime() {
        clock.set(5 * 20);
        assertEquals(1, ticksUntil(Due.WARNING));
        assertEquals(5, clock.secondsLeft());
        assertEquals(99, ticksUntil(Due.TICK_DAY));
    }

    @Test
    void setAfterTheWarningItWarnsAgain() {
        ticksUntil(Due.WARNING);
        clock.set(TickDay.LENGTH);
        assertEquals(TickDay.LENGTH - TickDay.WARNING, ticksUntil(Due.WARNING));
    }

    @Test
    void forcedItComesInTheNextTickWithoutWarning() {
        for (int i = 0; i < 2; i++) {
            clock.force();
            assertEquals(1, ticksUntil(Due.TICK_DAY));
            clock.restart();
            assertEquals(TickDay.LENGTH, clock.ticksLeft());
        }
    }

    @Test
    void waitsUntilThePreviousOneIsFinished() {
        clock.force();
        for (int i = 0; i < 100; i++) assertEquals(Due.NOTHING, clock.tick(false));
        assertEquals(0, clock.ticksLeft());
        assertEquals(Due.TICK_DAY, clock.tick(true));
    }

    @Test
    void loadedItGoesOnWhereItWas() {
        clock.load(12_000);
        assertEquals(12_000 - TickDay.WARNING, ticksUntil(Due.WARNING));
    }

    @Test
    void loadedAfterTheWarningItDoesNotWarnAgain() {
        clock.load(200);
        assertEquals(200, ticksUntil(Due.TICK_DAY));
    }

    @Test
    void nonsenseInTheFileDoesNoHarm() {
        clock.load(-5);
        assertEquals(0, clock.ticksLeft());
        clock.load(1_000_000);
        assertEquals(TickDay.LENGTH, clock.ticksLeft());
    }
}
