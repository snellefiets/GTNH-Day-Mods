package com.snellefiets.dayioplug.device;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.BitSet;
import java.util.function.IntFunction;

import org.junit.jupiter.api.Test;

/** The answers are written as the device gives them in the pack. */
class SlotMapTest {

    private static final BitSet NONE = slots();

    @Test
    void furnace() {
        SlotMap furnace = SlotMap.classify(slots(0, 1, 2), slots(0, 1), slots(0, 1, 2), false);
        check(furnace, list(0, 1), list(2));
    }

    @Test
    void chestWorksInBothDirections() {
        BitSet all = new BitSet();
        all.set(0, 27);
        SlotMap chest = SlotMap.classify(all, all, all, false);
        assertEquals(27, chest.count(Mode.INPUT));
        assertEquals(27, chest.count(Mode.OUTPUT));
        assertEquals(26, chest.slot(Mode.OUTPUT, 27));
    }

    @Test
    void brewingStandNamesNoOutput() {
        BitSet all = slots(0, 1, 2, 3);
        check(SlotMap.classify(all, all, all, false), list(0, 1, 2, 3), list(0, 1, 2, 3));
    }

    @Test
    void outputBusAcceptsNothing() {
        BitSet all = slots(0, 1, 2, 3);
        check(SlotMap.classify(all, NONE, all, false), list(), list(0, 1, 2, 3));
    }

    @Test
    void betterBarrelHasOneInputAndOneOutput() {
        check(SlotMap.classify(slots(0, 1), slots(0), slots(1), false), list(0), list(1));
    }

    /** GregTech blocks the two slots for buckets for pipes. */
    @Test
    void coalBoilerShowsOnlyFuelAndAsh() {
        check(SlotMap.classify(slots(0, 1, 2, 3), slots(2), slots(3), false), list(2), list(3));
    }

    /** As long as the outputs are empty, they say no to everything. */
    @Test
    void emptyMachineFromEnderIo() {
        check(SlotMap.classify(slots(0, 1, 2, 3, 4, 5), slots(0, 1), NONE, false), list(0, 1), list(2, 3, 4, 5));
    }

    /** If there is something in one output, all keep their number. */
    @Test
    void filledMachineFromEnderIo() {
        check(SlotMap.classify(slots(0, 1, 2, 3, 4, 5), slots(0, 1), slots(3), true), list(0, 1), list(2, 3, 4, 5));
    }

    /**
     * If every slot accepts something and only gives out its contents, each one is also an output. Not only the full
     * one.
     */
    @Test
    void storageThatAnswersOnlyByContents() {
        BitSet all = slots(0, 1, 2);
        check(SlotMap.classify(all, all, slots(1), true), list(0, 1, 2), list(0, 1, 2));
    }

    @Test
    void lockedChestOffersNothing() {
        check(SlotMap.classify(slots(0, 1, 2), NONE, NONE, false), list(), list());
    }

    @Test
    void machineWithFixedSlots() {
        check(SlotMap.fixed(5, 2, 7, 4), list(5, 6), list(7, 8, 9, 10));
        check(SlotMap.fixed(5, 0, 5, 1), list(), list(5));
    }

    @Test
    void chestIsStorage() {
        BitSet all = new BitSet();
        all.set(0, 27);
        assertTrue(isStorage(all, all, all, slot -> "everything"));
    }

    /** Full slots there only accept more of the same, that says nothing about the rest. */
    @Test
    void inputBusIsStorageEvenWithContents() {
        BitSet all = slots(0, 1, 2, 3);
        assertTrue(isStorage(all, all, all, slot -> slot == 2 ? null : "everything"));
        assertTrue(isStorage(all, all, all, slot -> null));
    }

    /** There the same number stands for every slot: the first item that was not one of the common samples. */
    @Test
    void beeChestIsStorage() {
        BitSet all = new BitSet();
        all.set(0, 125);
        assertTrue(isStorage(all, all, all, slot -> 4711));
        assertFalse(isStorage(all, all, all, slot -> slot == 124 ? 4712 : 4711));
    }

    @Test
    void furnaceIsNoStorage() {
        assertFalse(isStorage(slots(0, 1, 2), slots(0, 1), slots(0, 1, 2), slot -> "everything"));
    }

    /** Only bottles fit in at the bottom, only ingredients at the top. */
    @Test
    void brewingStandIsNoStorage() {
        BitSet all = slots(0, 1, 2, 3);
        assertFalse(isStorage(all, all, all, slot -> slot < 3 ? "bottles" : "ingredients"));
    }

    @Test
    void betterBarrelIsNoStorage() {
        assertFalse(isStorage(slots(0, 1), slots(0), slots(1), slot -> "everything"));
    }

    /** Nobody needs "All" for a single slot. */
    @Test
    void oneSlotIsNoStorage() {
        assertFalse(isStorage(slots(0), slots(0), slots(0), slot -> "everything"));
        assertFalse(isStorage(NONE, NONE, NONE, slot -> "everything"));
    }

    private static boolean isStorage(BitSet reachable, BitSet insertable, BitSet extractable,
        IntFunction<Object> acceptedItems) {
        return SlotMap.classify(reachable, insertable, extractable, false)
            .isStorage(acceptedItems);
    }

    @Test
    void numbersAndSlotsMatch() {
        SlotMap map = SlotMap.fixed(5, 2, 7, 1);
        assertEquals(5, map.slot(Mode.INPUT, 1));
        assertEquals(2, map.number(Mode.INPUT, 6));
        assertEquals(-1, map.slot(Mode.INPUT, 0));
        assertEquals(-1, map.slot(Mode.INPUT, 3));
        assertEquals(0, map.number(Mode.OUTPUT, 5));
    }

    private static void check(SlotMap map, int[] input, int[] output) {
        assertArrayEquals(input, numbers(map, Mode.INPUT), "Input");
        assertArrayEquals(output, numbers(map, Mode.OUTPUT), "Output");
    }

    private static int[] numbers(SlotMap map, Mode mode) {
        int[] slots = new int[map.count(mode)];
        for (int i = 0; i < slots.length; i++) slots[i] = map.slot(mode, i + 1);
        return slots;
    }

    private static int[] list(int... slots) {
        return slots;
    }

    private static BitSet slots(int... slots) {
        BitSet set = new BitSet();
        for (int slot : slots) set.set(slot);
        return set;
    }
}
