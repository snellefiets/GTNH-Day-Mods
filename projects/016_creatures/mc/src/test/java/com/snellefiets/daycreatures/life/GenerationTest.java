package com.snellefiets.daycreatures.life;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.Test;

/** Squirrels: each lives alone, and only a visit leads to young. */
class GenerationTest {

    private static final int MOST = 5;
    private static final List<double[]> NOWHERE = Collections.emptyList();
    private static final List<double[]> MIDDLE = Collections.singletonList(new double[] { 0, 0 });
    private static final Limits FREE = limits(MOST, 0, NOWHERE);

    private final Random random = new Random(3);
    private int round;

    private static Limits limits(int most, float chance, List<double[]> players) {
        return new Limits(players).most(Species.SQUIRREL, most)
            .young(chance);
    }

    private Individual at(double x, long arrived) {
        Vitals vitals = Vitals.settler(Species.SQUIRREL, arrived, random);
        vitals.trees = 40;
        vitals.stays = 9;
        return new Individual(Species.SQUIRREL, vitals, new double[] { x, 0 }, false);
    }

    private static List<Individual> list(Individual... all) {
        List<Individual> list = new ArrayList<>();
        Collections.addAll(list, all);
        return list;
    }

    /** Woods along the x axis. */
    private static SectorMap<Habitat> woods(int... places) {
        SectorMap<Habitat> woods = new SectorMap<>();
        for (int x : places) woods.add(x, 0, new Habitat(x, 0, 40, 0));
        return woods;
    }

    private void decide(List<Individual> all, SectorMap<Habitat> woods, Limits limits) {
        Scene scene = new Scene(woods, ++round);
        for (Individual one : all) {
            one.decision = Decision.STAY;
            scene.add(one, true);
        }
        Generation.decide(scene, limits, random);
    }

    @Test
    void whoCameLastMovesOn() {
        Individual first = at(0, 1);
        Individual last = at(63, 2);
        decide(list(last, first), woods(0, 100, 150), FREE);
        assertEquals(Decision.MOVE_ON, last.decision);
        assertEquals(150, last.goalX, 0.001, "100 is too close to its old home");
        assertTrue(first.decision != Decision.MOVE_ON);
        assertEquals(40, last.vitals.trees);
    }

    @Test
    void itEatsInTheWoodAndNotOnTheMeadowNextToIt() {
        SectorMap<Habitat> areas = woods(25);
        Habitat meadow = new Habitat(-5, 0, 0, 0);
        meadow.grass = 1;
        areas.add(-5, 0, meadow);
        Scene scene = new Scene(areas, 1);
        Individual squirrel = at(0, 1);
        scene.add(squirrel, true);
        assertEquals(25, squirrel.habitat.x);
        Vitals vitals = Vitals.settler(Species.HARE, 0, random);
        Individual hare = new Individual(Species.HARE, vitals, new double[] { 0, 0 }, false);
        scene.add(hare, true);
        assertEquals(-5, hare.habitat.x);
    }

    @Test
    void sixtyFourBlocksAreFarEnough() {
        Individual last = at(64, 2);
        decide(list(at(0, 1), last), woods(0, 150), FREE);
        assertTrue(last.decision != Decision.MOVE_ON);
    }

    @Test
    void whoStayedLongEnoughWanders() {
        Individual one = at(0, 1);
        one.vitals.stays = 1;
        decide(list(one), woods(0, 63, 100, 129), FREE);
        assertEquals(Decision.MOVE_ON, one.decision);
        assertEquals(100, one.goalX, 0.001, "neither too close nor too far");
        assertTrue(one.vitals.stays >= 2);
    }

    @Test
    void itGoesWhereMostGrows() {
        SectorMap<Habitat> woods = woods(-90, 0, 80);
        Habitat best = new Habitat(100, 0, 40, 0);
        woods.add(100, 0, best);
        woods.around(0, 0, 100, wood -> { if (wood != best) wood.setLevel(Food.NUTS, 0.6F); });
        Individual one = at(0, 1);
        one.vitals.stays = 1;
        decide(list(one), woods, FREE);
        assertEquals(100, one.goalX, 0.001);
    }

    @Test
    void neverIntoAWoodOfSomebodyElse() {
        for (int i = 0; i < 50; i++) {
            Individual a = at(0, 1);
            Individual b = at(200, 2);
            a.vitals.stays = 1;
            b.vitals.stays = 1;
            decide(list(a, b), woods(100, 110), FREE);
            assertTrue(a.decision != Decision.MOVE_ON || b.decision != Decision.MOVE_ON, "both to the same place");
            assertTrue(a.decision == Decision.MOVE_ON || b.decision == Decision.MOVE_ON);
        }
    }

    @Test
    void nobodyComesInWhereItIsFull() {
        List<Individual> all = new ArrayList<>();
        for (int i = 0; i < MOST; i++) all.add(at(-100 + i, i));
        for (Individual one : all) one.vitals.age = 0;
        Individual outside = at(200, 9);
        outside.vitals.stays = 1;
        all.add(outside);
        decide(all, woods(100), limits(MOST, 0, MIDDLE));
        assertEquals(Decision.STAY, outside.decision);
        decide(all, woods(100), limits(MOST + 1, 0, MIDDLE));
        assertEquals(Decision.MOVE_ON, outside.decision);
    }

    @Test
    void aGuestComesHomeAndTheHostMayHaveYoung() {
        int visits = 0;
        for (int i = 0; i < 1000; i++) {
            Individual a = at(0, 1);
            Individual b = at(100, 2);
            decide(list(a, b), woods(), limits(MOST, 1, NOWHERE));
            Individual guest = a.decision == Decision.SEEK ? a : b;
            Individual host = guest == a ? b : a;
            if (guest.decision != Decision.SEEK) continue;
            visits++;
            assertEquals(Decision.YOUNG, host.decision);
            assertEquals(host.x, guest.goalX);
            assertEquals(guest.x, guest.nextX(), "it still lives where it did");
        }
        // Each of the two may want to: one minus a quarter
        assertEquals(750, visits, 60);
    }

    @Test
    void neverThreeTogether() {
        for (int i = 0; i < 200; i++) {
            List<Individual> all = list(at(0, 1), at(70, 2), at(140, 3), at(210, 4), at(280, 5));
            Individual child = at(0, 6);
            child.vitals.age = 0;
            all.add(child);
            decide(all, woods(), FREE);
            for (Individual host : all) {
                int guests = 0;
                for (Individual guest : all) {
                    if (guest.decision == Decision.SEEK && guest.goalX == host.x) guests++;
                }
                assertTrue(guests <= 1);
                if (guests == 1) assertTrue(host.decision != Decision.SEEK && host.x != 0, "it has a young one");
            }
        }
    }

    /** The one next door is calculated later. It must not have two guests because of that. */
    @Test
    void neverTwiceInOneRound() {
        for (int i = 0; i < 200; i++) {
            Individual a = at(0, 1);
            Individual b = at(100, 2);
            Individual c = at(200, 3);
            c.vitals.round = 0;
            Scene here = new Scene(woods(), 1);
            here.add(a, true);
            here.add(b, false);
            Generation.decide(here, FREE, random);
            boolean met = a.decision == Decision.SEEK;
            a.decision = Decision.STAY;
            Scene there = new Scene(woods(), 1);
            there.add(a, false);
            there.add(b, true);
            there.add(c, true);
            Generation.decide(there, FREE, random);
            if (!met) continue;
            assertEquals(Decision.STAY, b.decision);
            assertEquals(Decision.STAY, c.decision);
        }
    }

    @Test
    void tooFarAwayForAVisit() {
        for (int i = 0; i < 50; i++) {
            Individual a = at(0, 1);
            Individual b = at(193, 2);
            decide(list(a, b), woods(), FREE);
            assertEquals(Decision.STAY, a.decision);
            assertEquals(Decision.STAY, b.decision);
        }
    }

    @Test
    void neverMoreYoungThanTheLimitAllows() {
        for (int i = 0; i < 100; i++) {
            List<Individual> all = list(at(-120, 1), at(-50, 2), at(20, 3), at(90, 4));
            decide(all, woods(), limits(MOST, 1, MIDDLE));
            assertTrue(Limits.count(all, new double[] { 0, 0 }, null) <= MOST);
        }
    }

    /** Eight from an old world in one place, and the limit is five. */
    @Test
    void anOldWorldSortsItselfOut() {
        for (int seed = 0; seed < 20; seed++) {
            Country country = Countries.of(seed, MIDDLE)
                .exploreWoods(420);
            country.limits.young(0);
            for (Remembered one : new ArrayList<>(country.ledger.animals())) country.ledger.take(one.id);
            for (int i = 0; i < 8; i++) {
                Places.Place place = new Places(new Scene(woods(), 0), FREE, random)
                    .in(new Habitat(i * 4, i * 3, 40, i), Species.SQUIRREL, null);
                country.ledger.settler(Species.SQUIRREL, place, i, random);
            }
            for (int i = 0; i < 6; i++) country.round();
            int left = country.around(Species.SQUIRREL, Country.MIDDLE);
            assertTrue(left <= MOST, left + " are left, seed " + seed);
            assertTrue(Countries.areFarApart(country, Species.SQUIRREL), "seed " + seed);
        }
    }
}
