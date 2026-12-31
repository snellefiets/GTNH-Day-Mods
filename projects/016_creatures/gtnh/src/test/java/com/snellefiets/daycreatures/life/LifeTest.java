package com.snellefiets.daycreatures.life;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.Random;
import java.util.UUID;

import net.minecraft.nbt.NBTTagCompound;

import org.junit.jupiter.api.Test;

import com.snellefiets.daycreatures.life.Life.Wish;

class LifeTest {

    private final Random random = new Random(1);

    private Vitals adult(int trees) {
        Vitals vitals = Vitals.settler(Species.SQUIRREL, 0, random);
        vitals.trees = trees;
        return vitals;
    }

    private static Individual individual(Vitals vitals, boolean named) {
        return new Individual(Species.SQUIRREL, vitals, new double[] { 0, 0 }, named);
    }

    private static Wish wish(Vitals one, boolean taken) {
        return Life.wish(individual(one, false), taken, false);
    }

    @Test
    void everyWish() {
        Vitals one = adult(20);
        one.stays = 5;
        assertEquals(Wish.STAY, wish(one, false));
        assertEquals(Wish.LEAVE, wish(one, true));
        assertEquals(Wish.STAY, wish(adult(4), false));
        assertEquals(Wish.LEAVE, wish(adult(3), false), "too few trees");
        one.age = one.lifespan;
        assertEquals(Wish.STAY, wish(one, false));
        one.age++;
        assertEquals(Wish.DIE, wish(one, false));
        Vitals child = Vitals.newborn(Species.SQUIRREL, 0, random);
        child.age = 1;
        assertEquals(Wish.STAY, wish(child, true), "it still lives with its parent");
    }

    /** Three rounds of leaving without a place to go to, and it would be dead. */
    @Test
    void anOtterStaysAtALakeInAMeadow() {
        Vitals vitals = Vitals.settler(Species.OTTER, 0, random);
        vitals.trees = 0;
        vitals.stays = 5;
        Individual otter = new Individual(Species.OTTER, vitals, new double[] { 0, 0 }, false);
        otter.habitat = new Habitat(0, 0, 0, 0);
        otter.habitat.grass = 0.8F;
        otter.habitat.water = 0.1F;
        assertEquals(Wish.STAY, Life.wish(otter, false, false));
        otter.habitat.water = 0;
        assertEquals(Wish.LEAVE, Life.wish(otter, false, false));
    }

    @Test
    void afterTwoToFourRoundsItWantsToSeeAnotherWood() {
        boolean[] seen = new boolean[5];
        for (int i = 0; i < 200; i++) {
            Vitals one = adult(20);
            int rounds = 1;
            while (wish(one, false) == Wish.STAY) rounds++;
            seen[rounds] = true;
        }
        assertArrayEquals(new boolean[] { false, false, true, true, true }, seen);
    }

    @Test
    void withYoungItStaysALittleLonger() {
        Vitals one = adult(20);
        one.stays = 1;
        assertEquals(Wish.STAY, Life.wish(individual(one, false), false, true));
        assertEquals(Wish.WANDER, Life.wish(individual(one, false), false, false));
    }

    @Test
    void theThirdTimeInARowWithoutAPlaceIsTheLast() {
        Vitals one = adult(20);
        assertEquals(Decision.STAY, Life.withoutPlace(one, Wish.LEAVE));
        assertEquals(Decision.STAY, Life.withoutPlace(one, Wish.LEAVE));
        one.stays = 9;
        assertEquals(Wish.STAY, wish(one, false), "it had a place in between");
        assertEquals(Decision.STAY, Life.withoutPlace(one, Wish.LEAVE));
        assertEquals(Decision.STAY, Life.withoutPlace(one, Wish.LEAVE));
        assertEquals(Decision.DIE, Life.withoutPlace(one, Wish.LEAVE));
        for (int i = 0; i < 9; i++) assertEquals(Decision.STAY, Life.withoutPlace(one, Wish.WANDER));
    }

    @Test
    void theOneWithANameNeitherLeavesNorDies() {
        Vitals one = adult(0);
        one.age = 1000;
        for (int i = 0; i < 9; i++) assertEquals(Wish.STAY, Life.wish(individual(one, true), true, false));
    }

    @Test
    void namedOnesGrowUpButDoNotAge() {
        Vitals child = Vitals.newborn(Species.SQUIRREL, 0, random);
        child.pass(1, true);
        assertEquals(1, child.growth());
        child.pass(30, true);
        assertEquals(2, child.age);
        Vitals old = adult(0);
        old.age = 9;
        old.pass(5, true);
        assertEquals(9, old.age);
        old.pass(5, false);
        assertEquals(14, old.age);
    }

    private static Individual decided(Vitals one, Decision decision) {
        Individual decided = individual(one, false);
        decided.decision = decision;
        return decided;
    }

    @Test
    void aNameSavesItFromADeathThatIsAlreadyDecided() {
        Vitals one = adult(20);
        one.expect(decided(one, Decision.DIE), 4);
        assertEquals(Decision.DIE, one.due);
        one.spare();
        assertEquals(Decision.STAY, one.due);
    }

    @Test
    void theYoungOfOneThatGetsANameStillCome() {
        Vitals one = adult(20);
        Individual decided = individual(one, false);
        decided.bears(2);
        one.expect(decided, 4);
        one.spare();
        assertEquals(Decision.YOUNG, one.due);
        assertEquals(2, one.litter);
        assertEquals(4, one.dueDay);
    }

    @Test
    void withoutANameNothingTakesTheDeathBack() {
        Vitals one = adult(20);
        one.expect(decided(one, Decision.DIE), 4);
        one.expect(decided(one, Decision.STAY), 5);
        assertEquals(Decision.DIE, one.due);
    }

    @Test
    void whoeverLeavesDoesNotWaitForAnything() {
        Vitals one = adult(20);
        for (Decision leaves : new Decision[] { Decision.MOVE_ON, Decision.SEEK }) {
            one.due = Decision.YOUNG;
            one.expect(decided(one, leaves), 4);
            assertEquals(Decision.STAY, one.due);
        }
    }

    /** Saved worlds store the position. */
    @Test
    void decisionsStayInTheirOrder() {
        assertEquals("[STAY, MOVE_ON, SEEK, YOUNG, DIE]", Arrays.toString(Decision.values()));
    }

    @Test
    void savedAndLoaded() {
        Vitals one = adult(17);
        one.age = 5;
        one.crowded = 2;
        one.stays = 3;
        one.arrived = 123456789012L;
        one.round = 7;
        one.due = Decision.YOUNG;
        one.dueDay = 3;
        one.parent = new UUID(1, 2);
        one.fed = 0.25F;
        one.litter = 3;
        NBTTagCompound tag = new NBTTagCompound();
        one.write(tag);
        Vitals other = Vitals.read(tag, Species.SQUIRREL, 0, random);
        assertEquals(5, other.age);
        assertEquals(one.lifespan, other.lifespan);
        assertEquals(2, other.crowded);
        assertEquals(3, other.stays);
        assertEquals(one.arrived, other.arrived);
        assertEquals(17, other.trees);
        assertEquals(7, other.round);
        assertEquals(Decision.YOUNG, other.due);
        assertEquals(3, other.dueDay);
        assertEquals(one.parent, other.parent);
        assertEquals(0.25F, other.fed);
        assertEquals(3, other.litter);
    }

    @Test
    void animalsFromBeforeGetAnAge() {
        boolean different = false;
        int first = Vitals.read(new NBTTagCompound(), Species.SQUIRREL, 5, random).age;
        for (int i = 0; i < 200; i++) {
            Vitals one = Vitals.read(new NBTTagCompound(), Species.SQUIRREL, 5, random);
            assertTrue(one.age >= 2 && one.age < one.lifespan);
            assertTrue(one.lifespan >= 12 && one.lifespan <= 24);
            assertTrue(one.stays >= 2 && one.stays <= 4);
            assertFalse(one.isNewborn());
            assertEquals(0.7F, one.fed);
            different |= one.age != first;
        }
        assertTrue(different);
    }
}
