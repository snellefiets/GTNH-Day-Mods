package com.snellefiets.daylib.tickbreak;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.snellefiets.daylib.api.Tickbreak;
import com.snellefiets.daylib.tickbreak.TickbreakClock.Due;

class TickbreakClockTest {

    private final TickbreakClock clock = new TickbreakClock();

    /** @return ticks until this is due, everything before has to be nothing */
    private int ticksUntil(Due due) {
        for (int ticks = 1; ticks <= Tickbreak.LENGTH; ticks++) {
            Due now = clock.tick(true);
            if (now == due) return ticks;
            assertEquals(Due.NOTHING, now);
        }
        throw new AssertionError(due + " never came");
    }

    @Test
    void exactlyOneDayBetweenTwoTickbreaks() {
        for (int day = 0; day < 3; day++) {
            assertEquals(Tickbreak.LENGTH - Tickbreak.WARNING, ticksUntil(Due.WARNING));
            assertEquals(30, clock.secondsLeft());
            assertEquals(Tickbreak.WARNING, ticksUntil(Due.TICKBREAK));
            clock.restart();
            assertEquals(Tickbreak.LENGTH, clock.ticksLeft());
        }
    }

    @Test
    void secondsAreRoundedUp() {
        assertEquals(0, TickbreakClock.toSeconds(0));
        assertEquals(1, TickbreakClock.toSeconds(1));
        assertEquals(1, TickbreakClock.toSeconds(20));
        assertEquals(2, TickbreakClock.toSeconds(21));
    }

    @Test
    void setTo35SecondsItWarnsAfterFive() {
        clock.set(35 * 20);
        assertEquals(5 * 20, ticksUntil(Due.WARNING));
        assertEquals(30, clock.secondsLeft());
        assertEquals(Tickbreak.WARNING, ticksUntil(Due.TICKBREAK));
    }

    @Test
    void setTo5SecondsItWarnsAtOnceWithTheRealTime() {
        clock.set(5 * 20);
        assertEquals(1, ticksUntil(Due.WARNING));
        assertEquals(5, clock.secondsLeft());
        assertEquals(99, ticksUntil(Due.TICKBREAK));
    }

    @Test
    void setAfterTheWarningItWarnsAgain() {
        ticksUntil(Due.WARNING);
        clock.setAnnounced(true);
        clock.set(Tickbreak.LENGTH);
        assertFalse(clock.isAnnounced());
        assertEquals(Tickbreak.LENGTH - Tickbreak.WARNING, ticksUntil(Due.WARNING));
    }

    @Test
    void forcedItComesInTheNextTickWithoutWarning() {
        for (int i = 0; i < 2; i++) {
            clock.force();
            assertTrue(clock.isForced());
            assertEquals(1, ticksUntil(Due.TICKBREAK));
            clock.restart();
            assertFalse(clock.isForced());
        }
    }

    @Test
    void waitsForPlayersWhoAreStillLoading() {
        clock.force();
        for (int i = 0; i < 100; i++) assertEquals(Due.NOTHING, clock.tick(false));
        assertEquals(0, clock.ticksLeft());
        assertEquals(Due.TICKBREAK, clock.tick(true));
    }

    @Test
    void savedAndLoadedItGoesOnWhereItWas() {
        clock.load(12_000, false);
        assertEquals(12_000 - Tickbreak.WARNING, ticksUntil(Due.WARNING));

        TickbreakClock shortlyBefore = new TickbreakClock();
        shortlyBefore.load(200, true);
        assertTrue(shortlyBefore.isAnnounced());
        for (int i = 1; i < 200; i++) assertEquals(Due.NOTHING, shortlyBefore.tick(true));
        assertEquals(Due.TICKBREAK, shortlyBefore.tick(true));
    }

    @Test
    void nonsenseInTheFileDoesNoHarm() {
        clock.load(-5, false);
        assertEquals(0, clock.ticksLeft());
        clock.load(1_000_000, false);
        assertEquals(Tickbreak.LENGTH, clock.ticksLeft());
    }
}
