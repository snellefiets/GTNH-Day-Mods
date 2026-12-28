package com.snellefiets.daylib.body;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import org.junit.jupiter.api.Test;

import com.snellefiets.daylib.body.FakePlace.Step;

/** Everything a player carries, all at once. */
class CarriedItemsTest {

    private static final Item SWORD = new Item().setMaxStackSize(1);

    private final FakePlace armor = new FakePlace("armor", sword(), null, sword());
    private final FakePlace broken = new FakePlace("broken", sword(), sword());
    private final FakePlace rings = new FakePlace("rings", sword());

    private static ItemStack sword() {
        return new ItemStack(SWORD);
    }

    private static List<GuardedPlace> guard(Place... places) {
        List<GuardedPlace> guarded = new ArrayList<>();
        for (Place place : places) guarded.add(new GuardedPlace(place, null));
        return guarded;
    }

    @Test
    void aCopyLeavesEverythingWhereItIs() {
        ItemStack first = armor.slots[0];
        List<StoredItem> copy = CarriedItems.copy(guard(armor, rings));
        assertEquals(3, copy.size());
        assertSame(first, armor.slots[0]);
        assertNotSame(first, copy.get(0).stack);
        assertEquals("armor", copy.get(1).place);
        assertEquals(2, copy.get(1).slot);
    }

    @Test
    void cursedThingsAreClearedToo() {
        rings.cursed = true;
        CarriedItems.clear(guard(armor, rings));
        assertNull(rings.slots[0]);
        for (ItemStack stack : armor.slots) assertNull(stack);
    }

    @Test
    void aBrokenPlaceDoesNotProtectTheOthers() {
        for (Step step : Step.values()) {
            FakePlace before = new FakePlace("before", sword());
            FakePlace after = new FakePlace("after", sword());
            broken.failAt(step, 0, new NoSuchMethodError("gone after an update"));
            CarriedItems.clear(guard(before, broken, after));
            assertNull(before.slots[0], step.name());
            assertNull(after.slots[0], step.name());
        }
    }

    @Test
    void everythingReturnsToItsOwnSlot() {
        List<StoredItem> copy = CarriedItems.copy(guard(armor, rings));
        CarriedItems.clear(guard(armor, rings));
        ItemStack[] inventory = new ItemStack[36];
        for (StoredItem item : copy) assertTrue(CarriedItems.putBack(item, guard(armor, rings), inventory));
        assertSame(copy.get(0).stack, armor.slots[0]);
        assertNull(armor.slots[1]);
        assertSame(copy.get(1).stack, armor.slots[2]);
        assertSame(copy.get(2).stack, rings.slots[0]);
        for (ItemStack stack : inventory) assertNull(stack);
    }

    @Test
    void whatFindsItsSlotTakenGoesToTheInventory() {
        List<StoredItem> copy = CarriedItems.copy(guard(rings));
        ItemStack[] inventory = new ItemStack[36];
        assertTrue(CarriedItems.putBack(copy.get(0), guard(rings), inventory));
        assertEquals(1, inventory[0].stackSize);
        ItemStack[] full = new ItemStack[36];
        for (int i = 0; i < full.length; i++) full[i] = sword();
        StoredItem another = new StoredItem("rings", 0, sword());
        assertFalse(CarriedItems.putBack(another, guard(rings), full));
        assertEquals(1, another.stack.stackSize);
    }
}
