package com.snellefiets.daydiningtable.window;

import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import com.snellefiets.daydiningtable.food.Menu;

/** A slot of the table that only takes food. */
final class FoodSlot extends Slot {

    FoodSlot(IInventory table, int index, int x, int y) {
        super(table, index, x, y);
    }

    @Override
    public boolean isItemValid(ItemStack stack) {
        return Menu.isFood(stack);
    }
}
