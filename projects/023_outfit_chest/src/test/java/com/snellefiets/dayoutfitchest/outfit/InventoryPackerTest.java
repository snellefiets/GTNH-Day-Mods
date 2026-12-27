package com.snellefiets.dayoutfitchest.outfit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import org.junit.jupiter.api.Test;

/** What happens to items whose old slot is taken. Nothing may get lost or appear twice. */
class InventoryPackerTest {

    private static final Item STONE = new Item();
    private static final Item PICKAXE = new Item().setMaxStackSize(1);

    private static ItemStack[] full() {
        ItemStack[] inventory = new ItemStack[37];
        for (int slot = 0; slot < 36; slot++) inventory[slot] = new ItemStack(PICKAXE);
        return inventory;
    }

    @Test
    void fillsMatchingStacksFirst() {
        ItemStack[] inventory = new ItemStack[37];
        inventory[5] = new ItemStack(STONE, 60);
        assertTrue(InventoryPacker.pack(new ItemStack(STONE, 10), inventory));
        assertEquals(64, inventory[5].stackSize);
        assertEquals(6, inventory[0].stackSize);
    }

    @Test
    void keepsWhatDoesNotFit() {
        ItemStack[] inventory = full();
        inventory[7] = new ItemStack(STONE, 60);
        ItemStack rest = new ItemStack(STONE, 10);
        assertFalse(InventoryPacker.pack(rest, inventory));
        assertEquals(6, rest.stackSize);
        assertEquals(64, inventory[7].stackSize);
    }

    @Test
    void neverUsesTheOffHand() {
        ItemStack[] inventory = full();
        assertFalse(InventoryPacker.pack(new ItemStack(PICKAXE), inventory));
        assertNull(inventory[36]);
    }
}
