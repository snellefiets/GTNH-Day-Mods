package com.snellefiets.daycreatures.mind;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.api.Test;

class NeedsTest {

    private static final Temperament MIDDLE = new Temperament(0.5F, 0.5F);

    @Test
    void needsGrowToOneAndNotFurther() {
        Needs needs = new Needs();
        needs.pass(1500, MIDDLE);
        assertEquals(0.5F, needs.curiosity, 0.01F);
        assertEquals(0.25F, needs.hunger, 0.01F);
        for (int i = 0; i < 100; i++) needs.pass(1000, MIDDLE);
        assertEquals(1, needs.hunger);
        assertEquals(1, needs.curiosity);
        assertEquals(1, needs.tiredness);
    }

    @Test
    void frightIsOverAfterAboutEightSeconds() {
        Needs needs = new Needs();
        needs.fear = 1;
        needs.pass(80, MIDDLE);
        assertEquals(0.5F, needs.fear, 0.01F);
        needs.pass(100, MIDDLE);
        assertEquals(0, needs.fear);
    }

    @Test
    void boldAnimalsCalmDownSooner() {
        Needs shy = new Needs();
        Needs bold = new Needs();
        shy.fear = bold.fear = 1;
        shy.pass(60, new Temperament(0.2F, 0.5F));
        bold.pass(60, new Temperament(1, 0.5F));
        assertTrue(bold.fear < shy.fear);
    }

    @Test
    void temperamentStaysInRange() {
        Random random = new Random(1);
        for (int i = 0; i < 1000; i++) {
            Temperament t = Temperament.roll(random);
            assertTrue(t.boldness >= 0.2F && t.boldness <= 1);
            assertTrue(t.curiousness >= 0.2F && t.curiousness <= 1);
        }
        assertEquals(0.2F, new Temperament(-3, 0).boldness);
        assertEquals(1, new Temperament(7, 0).boldness);
    }
}
