package com.snellefiets.daylib.body;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import org.junit.jupiter.api.Test;

import com.snellefiets.daylib.body.FakePlace.Step;

class GuardedPlaceTest {

    private final FakePlace rings = new FakePlace("rings", null, null);
    private final GuardedPlace guarded = new GuardedPlace(rings, null);
    private final ItemStack ring = new ItemStack(new Item());

    @Test
    void aSlotThatIsThereAsksItsMod() {
        assertTrue(guarded.accepts(1, ring));
        assertEquals(Place.FULL_STACK, guarded.stackLimit(1));
    }

    @Test
    void aMissingSlotTakesNothing() {
        assertFalse(guarded.accepts(-1, ring));
        assertFalse(guarded.accepts(2, ring));
        assertFalse(guarded.accepts(0, null));
        assertEquals(Place.ONE_ITEM, guarded.stackLimit(2));
    }

    @Test
    void aFailingModSaysNo() {
        rings.failAt(Step.ACCEPTS, 0, new NoSuchMethodError("gone after an update"));
        assertFalse(guarded.accepts(0, ring));
    }
}
