package com.snellefiets.daycreatures.life;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

/** Many years of all species together. */
class EcosystemTest {

    private static final int WORLDS = 6;
    private static final int ROUNDS = 200;
    private static final List<double[]> FAR_AWAY = Collections.singletonList(new double[] { 9999, 9999 });

    private static Map<Species, Tally> run(List<double[]> centres, boolean onlyWoods) {
        Map<Species, Tally> tallies = new EnumMap<>(Species.class);
        for (Species species : Species.values()) tallies.put(species, new Tally());
        for (int seed = 0; seed < WORLDS; seed++) {
            Country country = Countries.of(seed, centres);
            if (onlyWoods) country.exploreWoods(Forecast.SIZE);
            else country.explore(Forecast.SIZE);
            for (int day = 0; day < ROUNDS; day++) {
                country.round();
                if (day % Rota.BUNCH != 0) continue;
                Forecast.count(country, tallies);
            }
            assertTrue(Countries.areFarApart(country, Species.SQUIRREL));
        }
        return tallies;
    }

    @Test
    void nobodyDiesOutAndTheLimitsHold() {
        Map<Species, Tally> near = run(Forecast.MIDDLE, false);
        System.out.println("Woods and meadows, everything close by: " + near);
        Map<Species, Tally> far = run(FAR_AWAY, false);
        System.out.println("The same in bundles: " + far);
        for (Species species : Species.values()) {
            Tally tally = near.get(species);
            assertTrue(tally.fewest > 0, species + " died out");
            assertTrue(far.get(species).fewest > 0, species + " died out far away");
            assertEquals(
                1,
                far.get(species)
                    .average() / tally.average(),
                0.25,
                species + " far away");
            assertTrue(
                tally.mostAround <= Countries.limits()
                    .most(species),
                species + " " + tally);
        }
    }

    /** Hunters are rare, but they should not be a legend. */
    @Test
    void mostlyThereIsAFox() {
        Tally fox = run(Forecast.MIDDLE, false).get(Species.FOX);
        double around = fox.averageAround();
        assertTrue(around >= 0.6, "on average " + around);
        assertTrue(fox.mostAround <= 2);
        assertTrue(fox.roundsWithout < fox.rounds * 0.35, fox.roundsWithout + " of " + fox.rounds);
    }

    @Test
    void crowsLiveOnTheDead() {
        double[] crows = new double[2];
        for (int seed = 0; seed < WORLDS; seed++) {
            for (int i = 0; i < 2; i++) {
                Country country = Countries.of(seed, Forecast.MIDDLE);
                if (i == 1) Countries.onlyFor(Species.CROW, country);
                country.explore(Forecast.SIZE);
                for (int day = 0; day < ROUNDS; day++) {
                    country.round();
                    crows[i] += country.count()
                        .get(Species.CROW);
                }
            }
        }
        System.out.println("Crows with others and on their own: " + Arrays.toString(crows));
        assertTrue(crows[0] > 0 && crows[1] < crows[0] * 0.6, Arrays.toString(crows));
    }

    /** Never many of them, and seldom nobody at all. */
    @Test
    void owlsAndCrowsArePartOfIt() {
        Map<Species, Tally> tallies = run(Forecast.MIDDLE, false);
        for (Species species : new Species[] { Species.OWL, Species.CROW }) {
            Tally tally = tallies.get(species);
            assertTrue(tally.averageAround() >= 0.6, species + " " + tally);
            assertTrue(tally.roundsWithout < tally.rounds * 0.4, species + " " + tally);
        }
    }

    /** Two of them are company, but it is no herd without end. */
    @Test
    void deerLiveTogether() {
        int together = 0;
        int all = 0;
        for (int seed = 0; seed < WORLDS; seed++) {
            Country country = Countries.of(seed, Forecast.MIDDLE)
                .explore(Forecast.SIZE);
            for (int day = 0; day < ROUNDS; day++) {
                country.round();
                if (day < ROUNDS / 4 || day % Rota.BUNCH != 0) continue;
                all += country.count()
                    .get(Species.DEER);
                together += Countries.withCompany(country, Species.DEER, 48);
            }
        }
        System.out.println("Deer that are not alone: " + together + " of " + all);
        assertTrue(together > all * 0.6, together + " of " + all);
    }

    @Test
    void inAForestThereAreSomeSquirrelsButNeverMany() {
        Tally squirrels = run(Forecast.MIDDLE, true).get(Species.SQUIRREL);
        System.out.println("Only woods, squirrels: " + squirrels);
        double around = squirrels.averageAround();
        assertTrue(around >= 2 && around <= 4, "on average " + around);
        assertTrue(squirrels.mostAround <= 5);
        assertTrue(squirrels.roundsWithout < squirrels.rounds / 10);
    }
}
