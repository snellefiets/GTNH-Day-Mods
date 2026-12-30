package com.snellefiets.daylib.api.window;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import org.junit.jupiter.api.Test;

import com.snellefiets.daylib.body.FakePlace;
import com.snellefiets.daylib.body.FakePlace.Step;
import com.snellefiets.daylib.body.GuardedPlace;

/** All slots of a player as one inventory. */
class PlayerBodyInventoryTest {

    private static final Item STONE = new Item();

    private final FakePlace bag = new FakePlace("main", stones(10), null);
    private final FakePlace rings = new FakePlace("rings", stones(1));
    private final List<ItemStack> dropped = new ArrayList<>();
    private final BodyInventory body = new PlayerBodyInventory(
        Arrays.asList(new GuardedPlace(bag, null), new GuardedPlace(rings, null)),
        dropped::add);

    private static ItemStack stones(int count) {
        return new ItemStack(STONE, count);
    }

    @Test
    void theSlotsOfAllPlacesFollowEachOther() {
        assertEquals(3, body.getSizeInventory());
        assertEquals(2, body.indexOf("rings", 0));
        assertEquals(-1, body.indexOf("rings", 1));
        assertSame(rings.slots[0], body.getStackInSlot(2));
    }

    @Test
    void takingEverythingEmptiesTheSlot() {
        ItemStack there = bag.slots[0];
        assertSame(there, body.decrStackSize(0, 64));
        assertNull(bag.slots[0]);
    }

    @Test
    void takingAPartLeavesTheRest() {
        assertEquals(4, body.decrStackSize(0, 4).stackSize);
        assertEquals(6, bag.slots[0].stackSize);
        assertTrue(dropped.isEmpty());
    }

    @Test
    void cursedThingsStayOn() {
        rings.cursed = true;
        assertFalse(body.canTakeOff(2));
        assertNull(body.decrStackSize(2, 1));
        assertEquals(1, rings.slots[0].stackSize);
        assertTrue(body.canTakeOff(1));
    }

    @Test
    void puttingIntoAFullSlotReplacesWhatIsThere() {
        ItemStack other = stones(3);
        body.setInventorySlotContents(0, other);
        assertSame(other, bag.slots[0]);
        body.setInventorySlotContents(0, null);
        assertNull(bag.slots[0]);
        assertTrue(dropped.isEmpty());
    }

    @Test
    void whatCannotBePutOnIsDroppedAndNotLost() {
        bag.failAt(Step.BEFORE_SET, 0, new NoSuchMethodError("gone after an update"));
        ItemStack other = stones(3);
        body.setInventorySlotContents(1, other);
        assertEquals(Arrays.asList(other), dropped);
    }

    @Test
    void aFailingPlaceKeepsItsItem() {
        ItemStack there = bag.slots[0];
        bag.failAt(Step.BEFORE_SET, 0, new IllegalStateException("broken on purpose"));
        assertNull(body.decrStackSize(0, 4));
        assertSame(there, bag.slots[0]);
        assertEquals(10, there.stackSize);
    }

    @Test
    void aChangeIsToldToAllPlaces() {
        body.markDirty();
        assertEquals(1, bag.synced);
        assertEquals(1, rings.synced);
    }
}
