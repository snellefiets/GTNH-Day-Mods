package com.snellefiets.daycreatures.life;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.Test;

/** Hares and mice: they only need another one in the neighbourhood. */
class LittersTest {

    private final Random random = new Random(5);

    private Individual at(Species species, double x) {
        Vitals vitals = Vitals.settler(species, 0, random);
        vitals.stays = 9;
        vitals.fed = 1;
        return new Individual(species, vitals, new double[] { x, 0 }, false);
    }

    private static SectorMap<Habitat> meadow(float left) {
        SectorMap<Habitat> meadows = new SectorMap<>();
        for (int x = 0; x <= 200; x += 40) {
            Habitat meadow = new Habitat(x, 0, 0, 0);
            meadow.grass = 1;
            for (Food food : Food.values()) meadow.setLevel(food, left);
            meadows.add(x, 0, meadow);
        }
        return meadows;
    }

    /** How many young there are in 1000 rounds that all start the same way. */
    private int young(Species species, double distance, float left, int most) {
        int young = 0;
        for (int i = 0; i < 1000; i++) {
            Scene scene = new Scene(meadow(left), 1);
            List<Individual> all = new ArrayList<>();
            Collections.addAll(all, at(species, 0), at(species, distance));
            for (Individual one : all) scene.add(one, true);
            Generation.decide(scene, new Limits(Collections.emptyList()).most(species, most), random);
            for (Individual one : all) if (one.decision == Decision.YOUNG) young += one.litter;
            assertTrue(Limits.count(all, new double[] { 0, 0 }, null) <= most);
        }
        return young;
    }

    @Test
    void aPairHasYoung() {
        // Two parents, a chance of 40 %, two young on average
        assertEquals(1600, young(Species.HARE, 100, 1, 99), 150);
        // 45 % and three
        assertEquals(2700, young(Species.MOUSE, 30, 1, 99), 250);
    }

    @Test
    void notWhereTheyAreAloneOrFoodIsScarce() {
        assertEquals(0, young(Species.HARE, 140, 1, 99));
        assertEquals(0, young(Species.HARE, 100, 0.5F, 99));
    }

    /** Its young are not born before nobody looks. */
    private Individual expecting(int litter, int dueRound) {
        Individual one = at(Species.HARE, 0);
        one.vitals.due = Decision.YOUNG;
        one.vitals.dueRound = dueRound;
        one.vitals.litter = litter;
        return one;
    }

    private static int inRound(int round, Individual one, boolean decides) {
        new Scene(new SectorMap<>(), round).add(one, decides);
        return Limits.count(Collections.singletonList(one), new double[] { 0, 0 }, null);
    }

    @Test
    void theUnbornCountToo() {
        assertEquals(4, inRound(7, expecting(3, 7), false), "seen from next door");
        assertEquals(4, inRound(8, expecting(3, 7), false), "it is not its turn yet");
        assertEquals(1, inRound(8, expecting(3, 7), true), "too late, now it decides anew");
        assertEquals(2, inRound(7, expecting(1, 7), true), "a guest from next door was faster");
    }

    @Test
    void neverMoreThanTheLimitAllows() {
        assertTrue(young(Species.MOUSE, 30, 1, 5) > 1000);
        assertEquals(0, young(Species.MOUSE, 30, 1, 2));
    }
}
