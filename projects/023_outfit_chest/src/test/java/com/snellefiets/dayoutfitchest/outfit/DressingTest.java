package com.snellefiets.dayoutfitchest.outfit;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import org.junit.jupiter.api.Test;

import com.snellefiets.daylib.body.GuardedPlace;
import com.snellefiets.daylib.body.Place;
import com.snellefiets.daylib.body.StoredItem;
import com.snellefiets.dayoutfitchest.outfit.FakePlace.Step;

/** Undressing and dressing. Whatever another mod does, every item exists exactly once afterwards. */
class DressingTest {

    private static final Item SWORD = new Item().setMaxStackSize(1);

    private final Outfit outfit = new Outfit();
    private final ItemStack[] inventory = new ItemStack[36];

    private static ItemStack sword() {
        return new ItemStack(SWORD);
    }

    private static ItemStack[] swords(int count) {
        ItemStack[] stacks = new ItemStack[count];
        for (int i = 0; i < count; i++) stacks[i] = sword();
        return stacks;
    }

    private Dressing dressing(Place... places) {
        List<GuardedPlace> guarded = new ArrayList<>();
        for (Place place : places) guarded.add(new GuardedPlace(place, null));
        return new Dressing(outfit, guarded);
    }

    private static void collect(List<ItemStack> all, ItemStack... stacks) {
        for (ItemStack stack : stacks) if (stack != null) all.add(stack);
    }

    /** Compares the stacks themselves, a copy would be a second one. */
    private void assertEveryItemOnce(ItemStack[] before, FakePlace... places) {
        List<ItemStack> now = new ArrayList<>();
        for (FakePlace place : places) collect(now, place.slots);
        collect(now, inventory);
        for (StoredItem item : outfit.items()) now.add(item.stack);
        assertEquals(before.length, now.size());
        for (ItemStack stack : before) {
            assertEquals(
                1,
                now.stream()
                    .filter(other -> other == stack)
                    .count());
        }
    }

    private static List<Throwable> failures() {
        return Arrays.asList(new IllegalStateException("broken"), new NoSuchMethodError("gone after an update"));
    }

    @Test
    void everythingReturnsToItsOwnSlot() {
        ItemStack[] worn = { sword(), null, sword() };
        FakePlace armor = new FakePlace("armor", worn.clone());
        FakePlace rings = new FakePlace("rings", null, sword());
        ItemStack ring = rings.slots[1];
        dressing(armor, rings).store();
        assertArrayEquals(new ItemStack[3], armor.slots);
        assertEquals(
            3,
            outfit.items()
                .size());
        assertTrue(dressing(armor, rings).take(inventory));
        for (int slot = 0; slot < worn.length; slot++) assertSame(worn[slot], armor.slots[slot]);
        assertSame(ring, rings.slots[1]);
    }

    /** Its two buttons exclude each other, but a second player may click at the same time. */
    @Test
    void chestWithAnOutfitTakesNoSecondOne() {
        ItemStack[] all = swords(3);
        FakePlace armor = new FakePlace("armor", all[0], null);
        dressing(armor).store();
        armor.slots[0] = all[1];
        armor.slots[1] = all[2];
        dressing(armor).store();
        assertSame(all[1], armor.slots[0]);
        assertSame(all[2], armor.slots[1]);
        assertEveryItemOnce(all, armor);
    }

    @Test
    void aLeftoverKeepsTheChestClosedUntilItIsGone() {
        FakePlace armor = new FakePlace("armor", sword());
        dressing(armor).store();
        ItemStack other = armor.slots[0] = sword();
        ItemStack[] full = swords(36);
        assertFalse(dressing(armor).take(full));
        dressing(armor).store();
        assertSame(other, armor.slots[0]);
        full[5] = null;
        assertTrue(dressing(armor).take(full));
        dressing(armor).store();
        assertNull(armor.slots[0]);
    }

    /** Up to version 0.1.2 a chest took a second outfit, the newer one is at the front. */
    @Test
    void twoOutfitsOfAnOldWorldBothComeOut() {
        ItemStack newer = sword();
        outfit.add(new StoredItem("armor", 0, newer));
        outfit.add(new StoredItem("armor", 0, sword()));
        FakePlace armor = new FakePlace("armor", (ItemStack) null);
        assertTrue(dressing(armor).take(inventory));
        assertSame(newer, armor.slots[0]);
        assertEquals(1, inventory[0].stackSize);
        assertTrue(outfit.isEmpty());
    }

    @Test
    void takenSlotStaysAndTheItemGoesToTheInventory() {
        FakePlace armor = new FakePlace("armor", sword());
        ItemStack old = armor.slots[0];
        dressing(armor).store();
        ItemStack other = armor.slots[0] = sword();
        assertTrue(dressing(armor).take(inventory));
        assertSame(other, armor.slots[0]);
        assertEquals(1, inventory[0].stackSize);
        assertEquals(0, old.stackSize);
    }

    @Test
    void whatFitsNowhereStaysInTheChest() {
        FakePlace armor = new FakePlace("armor", sword());
        dressing(armor).store();
        armor.slots[0] = sword();
        assertFalse(dressing(armor).take(swords(36)));
        assertEquals(
            "armor",
            outfit.items()
                .get(0).place);
        assertEquals(
            1,
            outfit.items()
                .get(0).stack.stackSize);
    }

    @Test
    void itemOfAMissingModGoesToTheInventory() {
        dressing(new FakePlace("gone", sword())).store();
        assertTrue(dressing().take(inventory));
        assertEquals(1, inventory[0].stackSize);
    }

    @Test
    void itemOfASlotThatNoLongerExistsGoesToTheInventory() {
        dressing(new FakePlace("armor", swords(3))).store();
        FakePlace smaller = new FakePlace("armor", new ItemStack[2]);
        assertTrue(dressing(smaller).take(inventory));
        assertEquals(1, inventory[0].stackSize);
        assertNull(inventory[1]);
    }

    @Test
    void cursedItemStaysOn() {
        FakePlace rings = new FakePlace("rings", sword());
        rings.cursed = true;
        dressing(rings).store();
        assertTrue(
            outfit.items()
                .isEmpty());
        assertEquals(1, rings.slots[0].stackSize);
    }

    @Test
    void failureWhileStoringCostsNothing() {
        for (Step step : Step.values()) {
            for (Throwable failure : failures()) {
                outfit.removeAll();
                ItemStack[] all = swords(7);
                FakePlace main = new FakePlace("main", all[0], all[1]);
                FakePlace broken = new FakePlace("broken", all[2], all[3], all[4]);
                FakePlace armor = new FakePlace("armor", all[5], all[6]);
                broken.failAt(step, 1, failure);
                dressing(main, broken, armor).store();
                assertEveryItemOnce(all, main, broken, armor);
                assertArrayEquals(new ItemStack[2], main.slots);
                assertArrayEquals(new ItemStack[2], armor.slots);
            }
        }
    }

    @Test
    void failureWhileTakingDoublesNothing() {
        for (Step step : Step.values()) {
            for (Throwable failure : failures()) {
                outfit.removeAll();
                ItemStack[] all = swords(7);
                FakePlace main = new FakePlace("main", all[0], all[1]);
                FakePlace broken = new FakePlace("broken", all[2], all[3], all[4]);
                FakePlace armor = new FakePlace("armor", all[5], all[6]);
                dressing(main, broken, armor).store();
                broken.failAt(step, 1, failure);
                assertTrue(dressing(main, broken, armor).take(inventory));
                int swords = 0;
                for (ItemStack[] slots : Arrays.asList(main.slots, broken.slots, armor.slots, inventory)) {
                    for (ItemStack stack : slots) if (stack != null) swords += stack.stackSize;
                }
                assertEquals(all.length, swords, step + " " + failure);
                assertSame(all[0], main.slots[0]);
                assertSame(all[6], armor.slots[1]);
                Arrays.fill(inventory, null);
            }
        }
    }

    /** The slot has the last word, not the failure: some items only fail once they are already in their slot. */
    @Test
    void lateFailureStillCountsAsAChange() {
        ItemStack ring = sword();
        FakePlace rings = new FakePlace("rings", ring);
        rings.failAt(Step.AFTER_SET, 0, new IllegalStateException("late"));
        dressing(rings).store();
        assertSame(
            ring,
            outfit.items()
                .get(0).stack);
        assertTrue(dressing(rings).take(inventory));
        assertSame(ring, rings.slots[0]);
        assertEquals(1, ring.stackSize);
        assertNull(inventory[0]);
    }

    /** Not every error can be caught. What has already changed sides must be on exactly one of them even then. */
    @Test
    void interruptionLeavesBothSidesCorrect() {
        ItemStack[] all = swords(5);
        FakePlace main = new FakePlace("main", all[0], all[1]);
        FakePlace broken = new FakePlace("broken", all[2], all[3], all[4]);
        broken.failAt(Step.BEFORE_SET, 1, new StackOverflowError());
        assertThrows(StackOverflowError.class, () -> dressing(main, broken).store());
        assertEquals(
            3,
            outfit.items()
                .size());
        assertEveryItemOnce(all, main, broken);
        assertThrows(StackOverflowError.class, () -> {
            broken.failingFrom = 0;
            dressing(main, broken).take(inventory);
        });
        assertEveryItemOnce(all, main, broken);
        assertEquals(
            1,
            outfit.items()
                .size());
    }

    @Test
    void failureWhileSyncingStaysInside() {
        FakePlace broken = new FakePlace("broken");
        broken.failAt(Step.SYNC, 0, new NoClassDefFoundError("gone"));
        assertDoesNotThrow(() -> new GuardedPlace(broken, null).sync());
    }

    @Test
    void itemsCannotBeChangedFromOutside() {
        assertThrows(
            UnsupportedOperationException.class,
            () -> outfit.items()
                .addAll(Collections.emptyList()));
        dressing(new FakePlace("armor", sword())).store();
        assertThrows(
            UnsupportedOperationException.class,
            () -> outfit.items()
                .clear());
    }
}
