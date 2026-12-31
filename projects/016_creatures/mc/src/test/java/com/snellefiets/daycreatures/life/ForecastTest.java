package com.snellefiets.daycreatures.life;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.Map;

import org.junit.jupiter.api.Test;

/** What the forecast says depends on the numbers it is made with, and on nothing else. */
class ForecastTest {

    private static final int ROUNDS = 30;

    private static String forecast(Limits limits) {
        Map<Species, Tally> result = Forecast.run(1, ROUNDS, limits);
        assertEquals(ROUNDS, result.get(Species.DEER).rounds);
        return result.toString();
    }

    @Test
    void theSameNumbersGiveTheSameAnswer() {
        assertEquals(forecast(Countries.limits()), forecast(Countries.limits()));
    }

    @Test
    void otherNumbersGiveAnotherAnswer() {
        assertNotEquals(
            forecast(Countries.limits()),
            forecast(
                Countries.limits()
                    .most(Species.MOUSE, 2)));
    }
}
