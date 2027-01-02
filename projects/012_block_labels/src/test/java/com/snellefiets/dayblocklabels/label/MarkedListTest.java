package com.snellefiets.dayblocklabels.label;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.ChunkPosition;

import org.junit.jupiter.api.Test;

import com.snellefiets.dayblocklabels.api.Marked;

class MarkedListTest {

    private static final ChunkPosition CHEST = new ChunkPosition(15, 64, -3);
    private static final ChunkPosition OTHER_HALF = new ChunkPosition(16, 64, -3);

    private final MarkedList list = new MarkedList("test");

    private static Marked named(String name, ChunkPosition... places) {
        return InscriptionFinder.merged(
            Arrays.asList(places),
            Arrays.asList(
                new InscriptionBuilder().name(name)
                    .textLabels("Storage")
                    .tags("armor")
                    .build()));
    }

    @Test
    void whatIsWrittenComesBack() {
        list.put(named("Armor Chest", CHEST, OTHER_HALF));
        list.put(named("Tree Farm", new ChunkPosition(-200, 5, 7)));
        NBTTagCompound nbt = new NBTTagCompound();
        list.writeToNBT(nbt);

        MarkedList read = new MarkedList("test");
        read.readFromNBT(nbt);
        assertEquals(
            2,
            read.all()
                .size());
        for (int i = 0; i < 2; i++) {
            Marked before = list.all()
                .get(i);
            Marked after = read.all()
                .get(i);
            assertEquals(before.places(), after.places());
            assertEquals(before.name(), after.name());
            assertEquals(before.labels(), after.labels());
            assertEquals(before.tags(), after.tags());
        }
        assertEquals(
            "Armor Chest",
            read.at(OTHER_HALF)
                .name());
    }

    @Test
    void renamedOneHasTheNewNameOnly() {
        list.put(named("Old", CHEST));
        long before = list.version();
        list.put(named("New", CHEST));
        assertTrue(list.version() > before);
        assertEquals(
            1,
            list.all()
                .size());
        assertEquals(
            "New",
            list.all()
                .get(0)
                .name());
    }

    @Test
    void sameAgainIsNoChange() {
        list.put(named("Armor Chest", CHEST, OTHER_HALF));
        long before = list.version();
        list.put(named("Armor Chest", CHEST, OTHER_HALF));
        assertEquals(before, list.version());
    }

    @Test
    void removedDoubleChestLeavesNothing() {
        list.put(named("Armor Chest", CHEST, OTHER_HALF));
        long before = list.version();
        list.remove(OTHER_HALF);
        assertTrue(list.version() > before);
        assertTrue(
            list.all()
                .isEmpty());
        assertNull(list.at(CHEST));
        assertTrue(
            list.placesIn(0, -1)
                .isEmpty());
        assertTrue(
            list.placesIn(1, -1)
                .isEmpty());
    }

    @Test
    void placesAreFoundByTheirChunk() {
        list.put(named("Armor Chest", CHEST, OTHER_HALF));
        assertTrue(
            list.placesIn(0, -1)
                .contains(CHEST));
        assertTrue(
            list.placesIn(1, -1)
                .contains(OTHER_HALF));
    }

    @Test
    void chestThatBecomesSingleForgetsItsOtherHalf() {
        list.put(named("Armor Chest", CHEST, OTHER_HALF));
        list.put(named("Armor Chest", CHEST));
        assertNull(list.at(OTHER_HALF));
        assertEquals(
            1,
            list.all()
                .size());
    }

    @Test
    void severalLabelsOnOneBlockAreOneEntry() {
        List<Inscription> two = Arrays.asList(
            new InscriptionBuilder().name("Iron")
                .textLabels("Storage")
                .build(),
            new InscriptionBuilder().name("Ore")
                .textLabels("storage", "iron")
                .tags("metal")
                .build());
        Marked marked = InscriptionFinder.merged(Arrays.asList(CHEST), two);
        assertEquals("Iron", marked.name());
        assertEquals(Arrays.asList("Storage", "Ore"), marked.labels());
        assertEquals(Arrays.asList("metal"), marked.tags());
    }

    @Test
    void blockThatCannotBeReadKeepsWhatWasLastSeen() {
        list.put(named("Armor Chest", CHEST));
        list.waiting.add(CHEST);
        list.catchUp(block -> false, block -> null);
        assertEquals(
            "Armor Chest",
            list.at(CHEST)
                .name());
        list.catchUp(block -> true, block -> null);
        assertNull(list.at(CHEST));
        assertTrue(list.waiting.isEmpty());
    }

    @Test
    void halfThatStaysIsReadAfterTheOtherIsGone() {
        list.put(named("Armor Chest", CHEST, OTHER_HALF));
        list.waiting.add(CHEST);
        list.catchUp(block -> true, block -> block.equals(CHEST) ? null : named("Armor Chest", OTHER_HALF));
        assertNull(list.at(CHEST));
        assertEquals(
            Arrays.asList(OTHER_HALF),
            list.at(OTHER_HALF)
                .places());
    }

    @Test
    void blockPushedOutByANewPairIsReadAgain() {
        ChunkPosition third = new ChunkPosition(17, 64, -3);
        list.put(named("Armor Chest", CHEST, OTHER_HALF));
        list.waiting.add(third);
        list.catchUp(
            block -> true,
            block -> block.equals(CHEST) ? named("Armor Chest", CHEST) : named("Ore Chest", OTHER_HALF, third));
        assertEquals(
            "Armor Chest",
            list.at(CHEST)
                .name());
        assertEquals(
            "Ore Chest",
            list.at(third)
                .name());
    }

    /** Only commands or other mods can put them like that. */
    @Test
    void catchingUpEndsWithThreeChestsInARow() {
        ChunkPosition third = new ChunkPosition(17, 64, -3);
        list.put(named("Armor Chest", CHEST, OTHER_HALF));
        list.waiting.add(third);
        list.catchUp(
            block -> true,
            block -> block.equals(CHEST) ? named("Armor Chest", CHEST, OTHER_HALF)
                : named("Ore Chest", OTHER_HALF, third));
        assertTrue(list.waiting.isEmpty());
    }
}
