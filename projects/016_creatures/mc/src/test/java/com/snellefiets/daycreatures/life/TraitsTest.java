package com.snellefiets.daycreatures.life;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.api.Test;

import com.snellefiets.daycreatures.mind.Temperament;

class TraitsTest {

    private static final byte BUCK = 1;
    private static final int YOUNG = 1000;

    private final Random random = new Random(8);

    private int withCoat(Species species, byte coat) {
        Traits parent = new Traits(coat, new Temperament(0.5F, 0.5F));
        int same = 0;
        for (int i = 0; i < YOUNG; i++) if (parent.passOn(species, random).coat == coat) same++;
        return same;
    }

    @Test
    void mostHaresLookLikeTheirMother() {
        assertTrue(withCoat(Species.HARE, (byte) 2) > 0.75 * YOUNG);
    }

    /** With deer the coat says whether it is a buck. */
    @Test
    void aBuckHasDaughtersToo() {
        assertEquals(YOUNG * 0.4, withCoat(Species.DEER, BUCK), YOUNG * 0.15);
    }

    @Test
    void someAreAfraidOfTheFoxWithoutBeingItsPrey() {
        assertTrue(Species.FOX.frightens(Species.HARE));
        assertTrue(Species.FOX.frightens(Species.DEER));
        assertEquals(0, Species.FOX.gain(Species.DEER));
        assertFalse(Species.OWL.frightens(Species.DEER));
        assertFalse(Species.DEER.frightens(Species.FOX));
    }
}
