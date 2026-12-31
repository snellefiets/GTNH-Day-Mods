package com.snellefiets.daycreatures.mind;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.snellefiets.daycreatures.mind.Journey.Purpose;

class JourneyTest {

    private static Journey journey(Purpose purpose) {
        return new Journey(purpose, new double[] { 0, 0 }, new double[] { 48, 0 });
    }

    @Test
    void isOverCloseToTheGoal() {
        Journey journey = journey(Purpose.MOVE);
        assertFalse(journey.over(30, 0));
        assertTrue(journey.over(40, 0));
    }

    @Test
    void isOverAfterFiveMinutesUnderWay() {
        Journey journey = journey(Purpose.MOVE);
        journey.pass(5 * 60 * 20);
        assertFalse(journey.over(0, 0));
        journey.pass(1);
        assertTrue(journey.over(0, 0));
    }

    @Test
    void whoMovedDoesNotGoBack() {
        Journey journey = journey(Purpose.MOVE);
        assertTrue(journey.leadsBack(40, 0, 20, 0));
        assertFalse(journey.leadsBack(40, 0, 33, 0));
        assertFalse(journey.leadsBack(40, 0, 60, 0));
    }

    @Test
    void whoNeverGotAwayMayGoAnywhere() {
        assertFalse(journey(Purpose.MOVE).leadsBack(10, 0, 5, 0));
    }

    @Test
    void onlyWhoMovedStaysAway() {
        assertFalse(journey(Purpose.VISIT).leadsBack(40, 0, 5, 0));
        assertFalse(journey(Purpose.RETURN).leadsBack(40, 0, 5, 0));
    }
}
