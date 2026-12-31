package com.snellefiets.daycreatures.bird;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.api.Test;

import com.snellefiets.daycreatures.seat.Seat;

class TroopTest {

    private static final int SECOND = 20;
    private static final int MINUTE = 60 * SECOND;
    private static final Seat PLACE = new Seat(new double[] { 3.5, 64, 7.5 }, Seat.Kind.BUILT, 1);

    private long now = 1;

    private int ticksUntilItWantsToLeave(Troop troop) {
        int ticks = 0;
        while (!troop.wantsToLeave()) {
            troop.tick(now++, true, false);
            ticks++;
        }
        return ticks;
    }

    @Test
    void staysThreeToEightMinutes() {
        for (int seed = 0; seed < 200; seed++) {
            int ticks = ticksUntilItWantsToLeave(Troop.arriving(new Random(seed)));
            assertTrue(ticks >= 3 * MINUTE && ticks <= 8 * MINUTE, ticks + " ticks");
        }
    }

    @Test
    void changesItsPlaceEveryTenToSixtySeconds() {
        Troop troop = Troop.arriving(new Random(1));
        assertTrue(troop.wantsToMove());
        for (int i = 0; i < 100; i++) {
            troop.moveTo(PLACE);
            int ticks = 0;
            for (; !troop.wantsToMove(); ticks++) troop.tick(now++, true, false);
            assertTrue(ticks >= 10 * SECOND && ticks <= 60 * SECOND, ticks + " ticks");
        }
        assertEquals(100, troop.moves());
    }

    @Test
    void severalMembersDoNotMakeTheTimeGoFaster() {
        Troop troop = Troop.arriving(new Random(1));
        for (int i = 0; i < 2 * MINUTE; i++) {
            for (int member = 0; member < 3; member++) troop.tick(now, true, false);
            now++;
        }
        assertFalse(troop.wantsToLeave());
    }

    @Test
    void timeStandsStillAtNight() {
        Troop troop = Troop.resting(new Random(1));
        for (int i = 0; i < 10 * MINUTE; i++) troop.tick(now++, false, false);
        assertFalse(troop.wantsToLeave());
        assertFalse(troop.wantsToMove());
    }

    @Test
    void theOneWithANameStays() {
        Troop troop = Troop.resident(new Random(1));
        for (int i = 0; i < 30 * MINUTE; i++) troop.tick(now++, true, false);
        assertFalse(troop.wantsToLeave());
        troop.leave(new double[] { 1, 0 });
        assertNull(troop.heading());
    }

    @Test
    void onlyTheFirstOneDecidesWhereToFlee() {
        Troop troop = Troop.resting(new Random(1));
        troop.alarm(new double[] { 0, 64, 0 });
        assertEquals(1, troop.alarms());
        assertFalse(troop.hasRefuge());
        troop.fleeTo(PLACE);
        assertTrue(troop.hasRefuge());
        assertEquals(PLACE, troop.place());
        troop.alarm(new double[] { 1, 64, 0 });
        assertFalse(troop.hasRefuge());
    }

    @Test
    void leavesInOneDirection() {
        Troop troop = Troop.resting(new Random(1));
        double[] first = { 1, 0 };
        troop.leave(first);
        troop.leave(new double[] { 0, 1 });
        assertNotNull(troop.heading());
        assertEquals(first, troop.heading());
    }
}
