package com.snellefiets.daycreatures.life;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.UUID;

import net.minecraft.nbt.NBTTagCompound;

import org.junit.jupiter.api.Test;

import com.snellefiets.daycreatures.mind.Temperament;

class LedgerTest {

    private static final Limits NOBODY = limits(8, Collections.emptyList());

    private final Random random = new Random(1);

    /** Only for squirrels, so that nobody else comes. */
    private static Limits limits(int most, List<double[]> players) {
        return new Limits(players).most(Species.SQUIRREL, most);
    }

    private Remembered animal(int number, double x) {
        Vitals vitals = Vitals.settler(Species.SQUIRREL, number, random);
        vitals.trees = 40;
        Traits traits = new Traits((byte) 2, new Temperament(0.4F, 0.9F));
        return new Remembered(new UUID(7, number), Species.SQUIRREL, traits, vitals).at(x, 5.5, number);
    }

    private void round(Ledger ledger, Decision decision, Remembered one) {
        Individual individual = one.asIndividual();
        individual.decision = decision;
        individual.goalX = one.x + 48;
        individual.goalZ = one.z;
        ledger.apply(one, individual, 1000, random);
    }

    @Test
    void inAndOut() {
        Ledger ledger = new Ledger();
        Remembered one = animal(1, 0);
        ledger.add(one);
        ledger.add(one);
        assertEquals(
            1,
            ledger.animals()
                .size(),
            "never twice");
        assertSame(one, ledger.take(one.id));
        assertNull(ledger.take(one.id));
        assertTrue(
            ledger.animals()
                .isEmpty());
    }

    @Test
    void whatBecomesOfThem() {
        Ledger ledger = new Ledger();
        ledger.round = 9;
        List<Remembered> all = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            all.add(animal(i, i * 100));
            ledger.add(all.get(i));
        }
        Decision[] decisions = { Decision.STAY, Decision.MOVE_ON, Decision.SEEK, Decision.YOUNG, Decision.DIE };
        for (int i = 0; i < 5; i++) round(ledger, decisions[i], all.get(i));
        assertEquals(
            5,
            ledger.animals()
                .size(),
            "one is dead, one is new");
        assertEquals(148, all.get(1).x, "it moved");
        assertEquals(1000, all.get(1).vitals.arrived);
        assertEquals(200, all.get(2).x, "a visitor comes home again");
        assertEquals(2, all.get(2).vitals.arrived);
        Remembered young = null;
        for (Remembered one : ledger.animals()) if (one.vitals.isNewborn()) young = one;
        assertNotNull(young);
        assertEquals(300, young.x);
        assertEquals(all.get(3).id, young.vitals.parent);
        assertEquals(0.4, young.traits.temperament.boldness, 0.151);
    }

    @Test
    void savedAndLoaded() {
        LedgerData data = new LedgerData("test");
        data.ledger.round = 12;
        data.ledger.add(animal(1, 3.25));
        data.ledger.add(animal(2, -900));
        Habitat lake = new Habitat(100, -50, 33, 77);
        lake.water = 0.4F;
        lake.setLevel(Food.FISH, 0.3F);
        lake.setFound(Species.OTTER, 55);
        data.ledger.add(lake);
        NBTTagCompound tag = new NBTTagCompound();
        data.writeToNBT(tag);
        LedgerData loaded = new LedgerData("test");
        loaded.readFromNBT(tag);
        assertEquals(12, loaded.ledger.round);
        assertEquals(
            2,
            loaded.ledger.animals()
                .size());
        Remembered one = loaded.ledger.take(new UUID(7, 1));
        assertEquals(3.25, one.x);
        assertEquals(5.5, one.z);
        assertEquals(2, one.traits.coat);
        assertEquals(0.4F, one.traits.temperament.boldness);
        assertEquals(0.9F, one.traits.temperament.curiousness);
        assertEquals(1, one.seen);
        assertEquals(40, one.vitals.trees);
        Habitat wood = loaded.ledger.habitatAt(120, -60);
        assertEquals(33, wood.trees);
        assertEquals(77, wood.seen);
        assertEquals(0.4F, wood.water);
        assertEquals(0.3F, wood.level(Food.FISH));
        assertEquals(55, wood.found(Species.OTTER));
        assertNull(loaded.ledger.habitatAt(140, -50));
    }

    @Test
    void theLongestUnseenIsForgottenFirst() {
        Ledger ledger = new Ledger();
        for (int i = Ledger.MOST_ANIMALS + 20; i > 0; i--) ledger.add(animal(i, i));
        assertEquals(
            Ledger.MOST_ANIMALS,
            ledger.animals()
                .size());
        assertNull(ledger.take(new UUID(7, 20)));
        assertNotNull(ledger.take(new UUID(7, 21)));
        for (int i = 0; i < Ledger.MOST_HABITATS + 5; i++) ledger.add(new Habitat(i * 100, 0, 1, i));
        assertNull(ledger.habitatAt(400, 0));
        assertNotNull(ledger.habitatAt(500, 0));
    }

    @Test
    void whoWasForgottenAMomentAgoDoesNotComeBack() {
        Ledger ledger = new Ledger();
        Remembered oldest = animal(1, 5000);
        Remembered parent = animal(2, 0);
        ledger.add(oldest);
        ledger.add(parent);
        for (int i = 3; i <= Ledger.MOST_ANIMALS; i++) ledger.add(animal(i, i));
        round(ledger, Decision.YOUNG, parent);
        round(ledger, Decision.MOVE_ON, oldest);
        assertNull(ledger.take(oldest.id));
        ledger.around(oldest.x, oldest.z, 10, one -> assertTrue(one != oldest, "a ghost"));
    }

    /** The areas around the middle, with squirrels that live along the x axis. */
    private Scene scene(Ledger ledger, double... places) {
        ledger.areas()
            .sectors()
            .forEach(entry -> { for (Habitat one : entry.getValue()) one.round = 0; });
        Scene scene = new Census(ledger, Collections.emptyList()).scene(new Sector(0, 0), 1);
        for (double x : places) {
            Vitals vitals = Vitals.settler(Species.SQUIRREL, 1, random);
            scene.add(new Individual(Species.SQUIRREL, vitals, new double[] { x, 0 }, false), false);
        }
        return scene;
    }

    /** How often somebody comes in nine thousand rounds that all start the same way. */
    private int newcomers(Ledger ledger, Limits limits, double... places) {
        int came = 0;
        for (int i = 0; i < 9000; i++) {
            new Newcomers(ledger, scene(ledger, places), limits, random).come(5);
            came += ledger.animals()
                .size();
            for (Remembered one : new ArrayList<>(ledger.animals())) ledger.take(one.id);
        }
        return came;
    }

    @Test
    void nowAndThenSomebodyComesToWhereHardlyAnybodyIsLeft() {
        Ledger ledger = new Ledger();
        for (int x = 0; x < 4; x++) ledger.add(new Habitat(x * 32, 0, 40, 1));
        assertEquals(1000, newcomers(ledger, NOBODY), 120, "many woods in one place do not make it more likely");
        assertEquals(500, newcomers(ledger, NOBODY, 0), 90, "two of the four are too close to that one");
    }

    @Test
    void twoAreEnough() {
        Ledger ledger = new Ledger();
        ledger.add(new Habitat(0, 0, 40, 1));
        assertEquals(1000, newcomers(ledger, NOBODY, -70), 120);
        assertEquals(0, newcomers(ledger, NOBODY, -70, 70));
    }

    @Test
    void nobodyComesTooCloseOrToAWoodWithoutTrees() {
        Ledger ledger = new Ledger();
        ledger.add(new Habitat(0, 0, 40, 1));
        ledger.add(new Habitat(100, 0, 3, 1));
        assertEquals(0, newcomers(ledger, NOBODY, 50));
    }

    @Test
    void nobodyComesWhereItWouldBeTooMuchForAPlayer() {
        Ledger ledger = new Ledger();
        ledger.add(new Habitat(100, 0, 40, 1));
        Limits player = limits(2, Collections.singletonList(new double[] { 0, 0 }));
        // On the other side of the player, too far away from the wood to count there
        assertEquals(0, newcomers(ledger, player, -100, -30));
        assertEquals(1000, newcomers(ledger, player, -100), 120);
    }

    @Test
    void theNewcomerIsRemembered() {
        Ledger ledger = new Ledger();
        ledger.add(new Habitat(7, 9, 40, 1));
        while (ledger.animals()
            .isEmpty()) new Newcomers(ledger, scene(ledger), NOBODY, random).come(5);
        Remembered one = ledger.animals()
            .iterator()
            .next();
        assertEquals(7, one.x, 0.001);
        assertEquals(9, one.z, 0.001);
        assertEquals(40, one.vitals.trees);
        assertEquals(Species.SQUIRREL, one.species);
    }

    private static Habitat found(int x, long time) {
        Habitat habitat = new Habitat(x, 0, 40, time);
        habitat.setFound(Species.SQUIRREL, time);
        return habitat;
    }

    private static boolean isNewLand(Ledger ledger, Habitat habitat) {
        return ledger.isNewLand(habitat, Species.SQUIRREL);
    }

    @Test
    void onlyTheFirstWoodOfAnAreaIsInhabited() {
        Ledger ledger = new Ledger();
        Habitat first = found(0, 1);
        assertTrue(isNewLand(ledger, first));
        first.first = true;
        ledger.add(first);
        Habitat next = found(40, 1);
        assertFalse(isNewLand(ledger, next), "even if the animal of the first one is dead");
        ledger.add(next);
        assertTrue(isNewLand(ledger, found(70, 1)), "the one in between does not count");
    }

    @Test
    void aWoodThatWasOnlyOverlookedIsNoNewLand() {
        Ledger ledger = new Ledger();
        ledger.add(found(0, 100));
        assertTrue(isNewLand(ledger, found(40, 100 + Ledger.EXPLORING_TICKS)));
        assertFalse(isNewLand(ledger, found(40, 101 + Ledger.EXPLORING_TICKS)));
        assertTrue(isNewLand(ledger, found(64, 101 + Ledger.EXPLORING_TICKS)), "far enough away");
        ledger.add(new Habitat(300, 0, 40, 100));
        assertTrue(isNewLand(ledger, found(330, 101 + Ledger.EXPLORING_TICKS)), "nobody looked for them there");
    }

    /** From version 0.4.0: no species, no hunger, no grass. */
    @Test
    void aWorldFromBeforeStillLoads() {
        LedgerData data = new LedgerData("test");
        data.ledger.add(animal(1, 3.25));
        data.ledger.add(new Habitat(100, -50, 33, 77));
        NBTTagCompound tag = new NBTTagCompound();
        data.writeToNBT(tag);
        NBTTagCompound animal = tag.getTagList("Animals", 10)
            .getCompoundTagAt(0);
        for (String key : new String[] { "Kind", "Fed", "Litter" }) animal.removeTag(key);
        NBTTagCompound wood = tag.getTagList("Woods", 10)
            .getCompoundTagAt(0);
        for (String key : new String[] { "Round", "Grass", "Nuts", "GrassFood", "Seeds", "Water", "Fish" })
            wood.removeTag(key);
        LedgerData loaded = new LedgerData("test");
        loaded.readFromNBT(tag);
        Remembered one = loaded.ledger.take(new UUID(7, 1));
        assertEquals(Species.SQUIRREL, one.species);
        assertEquals(0.7F, one.vitals.fed);
        Habitat habitat = loaded.ledger.habitatAt(100, -50);
        assertEquals(Habitat.UNKNOWN, habitat.grass);
        assertEquals(Habitat.UNKNOWN, habitat.water);
        assertEquals(1, habitat.level(Food.NUTS));
    }
}
