package com.snellefiets.daycreatures.nut;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.Test;

class NutsTest {

    private static final int ROUNDS = 500;

    private final Random random = new Random(3);
    private final Nuts nuts = new Nuts();

    private Nut bury(int x) {
        Nut nut = new Nut(x, 64, 0, new Seedling("minecraft:oak_sapling"));
        nuts.bury(nut);
        return nut;
    }

    /** As soon as there is room somebody buries another one. */
    @Test
    void aTreeEveryFewHours() {
        nuts.reach(0, random);
        int trees = 0;
        int worlds = 20;
        for (int round = 1; round <= ROUNDS * worlds; round++) {
            while (nuts.hasRoom(0, 0)) bury(0);
            assertTrue(
                nuts.all()
                    .size() <= Nuts.MOST_IN_AREA);
            nuts.reach(round, random);
            for (Nut nut : nuts.sprouting()) {
                nuts.remove(nut);
                trees++;
            }
        }
        assertEquals(10, trees * 100.0 / (ROUNDS * worlds), 1.5);
    }

    @Test
    void onlyOneFindsIt() {
        Nut nut = bury(3);
        assertTrue(nuts.remove(nut));
        assertFalse(nuts.remove(nut));
    }

    @Test
    void anotherAreaHasRoomOfItsOwn() {
        bury(0);
        bury(5);
        assertFalse(nuts.hasRoom(10, 0));
        assertTrue(nuts.hasRoom(60, 0));
    }

    @Test
    void oneFindsTheClosestThatDoesNotSproutYet() {
        Nut sprouting = bury(1);
        sprouting.sprouts = true;
        Nut near = bury(8);
        bury(20);
        assertSame(near, nuts.closest(0, 0));
        assertNull(nuts.closest(200, 0));
    }

    @Test
    void whereNobodyEverComesASproutingOneRotsToo() {
        nuts.reach(0, random);
        for (int i = 0; i < 200; i++) bury(i * 100);
        for (int round = 1; round <= 40; round++) nuts.reach(round, random);
        assertEquals(
            0,
            nuts.all()
                .size());
    }

    @Test
    void anOldOneThatSproutsStillWaitsAWhile() {
        nuts.reach(0, random);
        for (int i = 0; i < 900; i++) bury(i * 100);
        for (int round = 1; round <= 11; round++) nuts.reach(round, random);
        List<Nut> before = nuts.sprouting();
        nuts.reach(12, random);
        for (Nut nut : nuts.sprouting()) if (!before.contains(nut)) assertEquals(0, nut.age);
        assertTrue(
            nuts.sprouting()
                .size() > before.size());
    }

    @Test
    void afterAWhileNoneIsLeft() {
        nuts.reach(0, random);
        for (int i = 0; i < 200; i++) bury(i * 100);
        for (int round = 1; round <= 13; round++) nuts.reach(round, random);
        assertEquals(
            nuts.sprouting()
                .size(),
            nuts.all()
                .size());
        assertEquals(
            33,
            nuts.sprouting()
                .size(),
            15);
    }

    /** The first round a world knows of is not one that has passed. */
    @Test
    void nothingHappensTwiceInARound() {
        for (int i = 0; i < 50; i++) bury(i * 100);
        assertTrue(nuts.reach(700, random));
        assertEquals(
            50,
            nuts.all()
                .size());
        assertFalse(nuts.reach(700, random));
    }
}
