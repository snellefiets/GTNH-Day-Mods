package com.snellefiets.daylib.api.window;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import org.junit.jupiter.api.Test;

import com.snellefiets.daylib.body.PlaceIds;

class BodyContainerTest {

    private static final class Window extends BodyContainer {

        Window(BodyInventory body) {
            addBodySlots(body, BodyPart::grid);
        }

        @Override
        public boolean canInteractWith(EntityPlayer player) {
            return true;
        }
    }

    private final BodyInventory body = BodyInventory.mirror(slots());
    private final Window window = new Window(body);

    private static List<BodySlotId> slots() {
        List<BodySlotId> slots = new ArrayList<>();
        slots.add(new BodySlotId(PlaceIds.MAIN, 9));
        slots.add(new BodySlotId(PlaceIds.TINKERS, PlaceIds.TINKERS_KNAPSACK_SLOT));
        slots.add(new BodySlotId(PlaceIds.KNAPSACK, 0));
        return slots;
    }

    @Test
    void aSlotIsAtItsPlaceInItsPart() {
        BodySlot slot = window.bodySlot(BodyPart.INVENTORY, 0);
        assertEquals(BodyPart.INVENTORY, slot.part());
        assertEquals(0, slot.partIndex());
        assertEquals(BodyPart.INVENTORY.grid().x, slot.xDisplayPosition);
        assertEquals(BodyPart.INVENTORY.grid().y, slot.yDisplayPosition);
        assertNull(window.bodySlot(BodyPart.INVENTORY, 1));
        assertNull(window.bodySlot(BodyPart.ARMOR, 0));
        assertTrue(window.has(BodyPart.KNAPSACK));
        assertFalse(window.has(BodyPart.OFF_HAND));
    }

    @Test
    void theSlotsInTheKnapsackShowOnlyWhenThereIsSomething() {
        BodySlot knapsack = window.bodySlot(BodyPart.KNAPSACK, 0);
        BodySlot inside = window.bodySlot(BodyPart.KNAPSACK, 1);
        assertTrue(knapsack.isVisible());
        assertFalse(inside.isVisible());
        knapsack.putStack(new ItemStack(new Item()));
        assertTrue(inside.isVisible());
        knapsack.putStack(null);
        inside.putStack(new ItemStack(new Item()));
        assertTrue(inside.isVisible());
    }

    @Test
    void shiftClickMovesNothing() {
        assertNull(window.transferStackInSlot(null, 0));
    }
}
