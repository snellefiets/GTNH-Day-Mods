package com.snellefiets.daycreatures.life;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.api.Test;

import com.snellefiets.daycreatures.life.Life.Wish;

class MealsTest {

    private final Random random = new Random(2);

    private static Habitat meadow(float grass) {
        Habitat meadow = new Habitat(0, 0, 0, 0);
        meadow.grass = grass;
        return meadow;
    }

    private Individual hare(Habitat habitat, boolean named) {
        Vitals vitals = Vitals.settler(Species.HARE, 0, random);
        vitals.stays = 99;
        Individual hare = new Individual(Species.HARE, vitals, new double[] { 0, 0 }, named);
        hare.habitat = habitat;
        return hare;
    }

    /** How many rounds it takes until they want to go somewhere else. */
    private int rounds(int count) {
        Habitat meadow = meadow(1);
        Individual[] hares = new Individual[count];
        for (int i = 0; i < count; i++) hares[i] = hare(meadow, false);
        int rounds = 0;
        while (Life.wish(hares[0], false, false) == Wish.STAY) {
            Meals.grow(meadow);
            for (Individual hare : hares) Meals.eat(hare);
            rounds++;
        }
        assertEquals(Wish.WANDER, Life.wish(hares[0], false, false));
        return rounds;
    }

    @Test
    void theMoreThereAreTheSoonerTheyHaveToGo() {
        int one = rounds(1);
        int three = rounds(3);
        int eight = rounds(8);
        assertTrue(one > 8, "one after " + one);
        assertTrue(three > 2 && three < one, "three after " + three);
        assertTrue(eight <= 3 && eight <= three, "eight after " + eight);
    }

    @Test
    void whoStaysWhereNothingIsLeftStarves() {
        Habitat meadow = meadow(1);
        meadow.setLevel(Food.GRASS, 0);
        Individual hare = hare(meadow, false);
        int rounds = 0;
        while (Life.wish(hare, false, false) != Wish.DIE) {
            Meals.eat(hare);
            rounds++;
        }
        assertEquals(3, rounds);
    }

    @Test
    void itGrowsAgainAfterEverythingWasEatenUp() {
        Habitat meadow = meadow(1);
        meadow.setLevel(Food.GRASS, 0);
        int rounds = 0;
        while (meadow.level(Food.GRASS) < 0.6F) {
            Meals.grow(meadow);
            rounds++;
        }
        assertTrue(rounds > 5 && rounds < 25, rounds + " rounds");
    }

    @Test
    void oneWithANameNeverStarves() {
        Individual hare = hare(meadow(0), true);
        for (int i = 0; i < 50; i++) Meals.eat(hare);
        assertFalse(Meals.isHungry(hare));
        assertEquals(Wish.STAY, Life.wish(hare, true, false));
    }

    @Test
    void whereNobodyHasCountedTheGrassItStays() {
        Individual hare = hare(null, false);
        for (int i = 0; i < 50; i++) Meals.eat(hare);
        assertEquals(Wish.STAY, Life.wish(hare, false, false));
    }

    @Test
    void whereItIsNoMeadowAnyMoreItLeaves() {
        assertEquals(Wish.LEAVE, Life.wish(hare(meadow(0.1F), false), false, false));
        assertEquals(Wish.STAY, Life.wish(hare(meadow(0.9F), false), false, false));
    }
}
