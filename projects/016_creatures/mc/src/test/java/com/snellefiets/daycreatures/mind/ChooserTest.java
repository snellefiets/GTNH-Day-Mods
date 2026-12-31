package com.snellefiets.daycreatures.mind;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumMap;
import java.util.Map;
import java.util.Random;

import org.junit.jupiter.api.Test;

class ChooserTest {

    @Test
    void fearComesFirstAndNightSecond() {
        Random random = new Random(2);
        Temperament t = new Temperament(1, 1);
        Needs needs = new Needs();
        needs.hunger = needs.curiosity = needs.tiredness = 1;
        needs.fear = 0.31F;
        for (int i = 0; i < 200; i++) assertEquals(Goal.FLEE, Chooser.choose(needs, t, i % 2 == 0, true, random));
        needs.fear = 0.3F;
        for (int i = 0; i < 200; i++) assertEquals(Goal.SLEEP, Chooser.choose(needs, t, true, true, random));
        for (int i = 0; i < 200; i++) {
            Goal goal = Chooser.choose(needs, t, false, false, random);
            assertTrue(goal != Goal.FLEE && goal != Goal.SLEEP && goal != Goal.VISIT, goal.name());
        }
    }

    /** One hour of play is three days. Counts what an animal does by day, with typical durations. */
    private static Map<Goal, Integer> hour(Temperament t, long seed) {
        Random random = new Random(seed);
        Needs needs = new Needs();
        Map<Goal, Integer> count = new EnumMap<>(Goal.class);
        for (int day = 0; day < 3; day++) {
            boolean visited = false;
            for (int time = 0; time < 12000;) {
                Goal goal = Chooser.choose(needs, t, false, !visited, random);
                count.merge(goal, 1, Integer::sum);
                int ticks = goal == Goal.VISIT ? 1200 : 500;
                needs.pass(ticks, t);
                time += ticks;
                if (goal == Goal.FORAGE) needs.hunger = 0;
                if (goal == Goal.REST) needs.tiredness = 0;
                if (goal == Goal.EXPLORE || goal == Goal.VISIT) needs.curiosity = 0;
                visited |= goal == Goal.VISIT;
            }
            needs.pass(12000, t);
            needs.tiredness = 0;
        }
        return count;
    }

    @Test
    void everythingHappensWithinAnHour() {
        int[] visits = new int[2];
        int complete = 0;
        for (int seed = 0; seed < 200; seed++) {
            Map<Goal, Integer> middle = hour(new Temperament(0.6F, 0.6F), seed);
            assertTrue(middle.getOrDefault(Goal.EXPLORE, 0) >= 12, "only " + middle);
            assertTrue(middle.getOrDefault(Goal.FORAGE, 0) >= 6, "only " + middle);
            assertTrue(middle.getOrDefault(Goal.VISIT, 0) <= 3, "once a day at most: " + middle);
            if (middle.containsKey(Goal.VISIT) && middle.containsKey(Goal.REST)) complete++;
            visits[0] += hour(new Temperament(0.2F, 0.6F), seed).getOrDefault(Goal.VISIT, 0);
            visits[1] += hour(new Temperament(1, 0.6F), seed).getOrDefault(Goal.VISIT, 0);
        }
        assertTrue(complete >= 190, "visit and rest in only " + complete + " of 200 hours");
        assertTrue(visits[1] > visits[0], "bold " + visits[1] + ", shy " + visits[0]);
    }
}
