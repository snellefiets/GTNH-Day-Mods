package com.snellefiets.daycreatures.life;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.api.Test;

import com.snellefiets.daycreatures.mind.Weights;

/** What a fox does where nobody sees it. */
class HuntingTest {

    private static final int HUNTS = 400;

    private final Random random = new Random(8);
    private final Scene scene = new Scene(new SectorMap<>(), 1);

    private Individual add(Species species, double x, boolean named) {
        Vitals vitals = Vitals.settler(species, 0, random);
        vitals.fed = 0.5F;
        vitals.age = vitals.lifespan / 2;
        Individual one = new Individual(species, vitals, new double[] { x, 0 }, named);
        scene.add(one, false);
        return one;
    }

    /** How often it is caught if it is the only one around. */
    private int caught(Individual prey) {
        int caught = 0;
        Individual fox = add(Species.FOX, 0, false);
        for (int i = 0; i < HUNTS; i++) {
            prey.decision = Decision.STAY;
            if (new Hunting(scene, random).hunt(fox) == prey) caught++;
        }
        return caught;
    }

    @Test
    void whomItCatchesDiesAndFeedsIt() {
        Individual fox = add(Species.FOX, 0, false);
        for (int i = 0; i < 40; i++) add(Species.MOUSE, i, false);
        float before = fox.vitals.fed;
        Individual prey = null;
        for (int i = 0; i < 20 && prey == null; i++) prey = new Hunting(scene, random).hunt(fox);
        assertNotNull(prey);
        assertEquals(Decision.DIE, prey.decision);
        assertEquals(before + Species.FOX.gain(Species.MOUSE), fox.vitals.fed, 0.001);
    }

    @Test
    void mostHaresGetAway() {
        int caught = caught(add(Species.HARE, 10, false));
        assertTrue(caught > HUNTS * 0.15 && caught < HUNTS * 0.35, caught + " of " + HUNTS);
    }

    @Test
    void theWeakOnesAreCaughtFirst() {
        Individual starving = add(Species.HARE, 10, false);
        starving.vitals.fed = 0.1F;
        int weak = caught(starving);
        assertTrue(weak > HUNTS * 0.32, weak + " of " + HUNTS);
    }

    @Test
    void nobodyIsCaughtByDiceInFrontOfAPlayer() {
        Individual seen = add(Species.HARE, 10, false);
        seen.isSeen = true;
        assertEquals(0, caught(seen));
    }

    @Test
    void namedOnesAndThoseFarAwayAreSafe() {
        assertEquals(0, caught(add(Species.HARE, 10, true)));
        assertEquals(0, caught(add(Species.MOUSE, Weights.AROUND + 5, false)));
    }

    @Test
    void foxesDoNotHuntEachOther() {
        add(Species.FOX, 5, false);
        assertNull(new Hunting(scene, random).hunt(add(Species.FOX, 0, false)));
    }

    @Test
    void aFullOneDoesNotHunt() {
        Individual fox = add(Species.FOX, 0, false);
        fox.vitals.fed = 0.9F;
        assertFalse(Hunting.isHungry(fox));
        fox.vitals.fed = 0.4F;
        assertTrue(Hunting.isHungry(fox));
    }
}
