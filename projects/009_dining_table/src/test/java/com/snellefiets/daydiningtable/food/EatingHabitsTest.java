package com.snellefiets.daydiningtable.food;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

class EatingHabitsTest {

    @Test
    void everyChoiceSurvivesSending() {
        Set<Integer> numbers = new HashSet<>();
        for (Rotation rotation : Rotation.values()) {
            for (Ranking ranking : Ranking.values()) {
                EatingHabits habits = new EatingHabits(rotation, ranking);
                EatingHabits arrived = EatingHabits.fromNumber(habits.toNumber());
                assertEquals(rotation, arrived.rotation);
                assertEquals(ranking, arrived.ranking);
                numbers.add(habits.toNumber());
            }
        }
        assertEquals(6, numbers.size());
    }

    @Test
    void unknownNumbersGiveTheDefault() {
        for (int number : new int[] { -1, 6, 1000 })
            assertEquals(EatingHabits.DEFAULT, EatingHabits.fromNumber(number));
    }

    @Test
    void eachChoiceChangesOnlyItsOwnRow() {
        EatingHabits habits = EatingHabits.DEFAULT.with(Ranking.RANDOM)
            .with(Rotation.REPEAT_EACH);
        assertEquals(new EatingHabits(Rotation.REPEAT_EACH, Ranking.RANDOM), habits);
    }
}
