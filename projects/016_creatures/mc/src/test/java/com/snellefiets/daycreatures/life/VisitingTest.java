package com.snellefiets.daycreatures.life;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Collections;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.Test;

/** A squirrel visits another one that lives next door, where it is not its turn. */
class VisitingTest {

    private static final int VISITS = 1000;

    private final Random random = new Random(9);

    private Individual squirrel(double x, float fed) {
        Vitals vitals = Vitals.settler(Species.SQUIRREL, 0, random);
        vitals.fed = fed;
        return new Individual(Species.SQUIRREL, vitals, new double[] { x, 0 }, false);
    }

    /** @param left how much of the food where the host lives */
    private int young(float left, float fed) {
        int young = 0;
        for (int i = 0; i < VISITS; i++) {
            SectorMap<Habitat> woods = new SectorMap<>();
            Habitat wood = new Habitat(0, 0, 0, 0);
            wood.trees = 20;
            for (Food food : Food.values()) wood.setLevel(food, left);
            woods.add(0, 0, wood);
            Scene scene = new Scene(woods, 1);
            Individual guest = squirrel(20, 1);
            scene.add(squirrel(0, fed), false);
            scene.add(guest, true);
            Limits limits = new Limits(Collections.emptyList()).most(Species.SQUIRREL, 99);
            List<Individual> surprised = new Visiting(Species.SQUIRREL, scene, limits, random)
                .arrange(Collections.singletonList(guest));
            young += surprised.size();
        }
        return young;
    }

    @Test
    void aWellFedHostHasYoung() {
        assertEquals(VISITS / 5, young(1, 1), VISITS / 5);
    }

    @Test
    void aHungryOneDoesNotEvenIfItIsNotItsTurn() {
        assertEquals(0, young(1, 0.1F));
        assertEquals(0, young(0.1F, 1));
    }
}
