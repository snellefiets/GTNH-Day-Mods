package com.snellefiets.daycraftingstation.station;

import java.util.Map;
import java.util.TreeMap;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/** Counts what there is of every item. Gold counts in nuggets, because the games turn it into other forms. */
final class ItemCounter {

    private final Map<String, Integer> counts = new TreeMap<>();

    /** Without what comes to zero. */
    Map<String, Integer> result() {
        counts.values()
            .removeIf(amount -> amount == 0);
        return counts;
    }

    void addAll(IInventory inventory) {
        for (int i = 0; i < inventory.getSizeInventory(); i++) add(inventory.getStackInSlot(i));
    }

    void addBarrel(TestBarrel barrel) {
        for (int i = 0; i < barrel.type.length; i++) {
            // Asking for the stack makes the barrel settle what the station has changed
            barrel.getStackInSlot(i);
            if (barrel.type[i] != null) add(barrel.type[i], barrel.amount[i]);
        }
    }

    /** Only here full buckets may be stacked. */
    void addCraftingGrid(IInventory station) {
        for (int i = 1; i < station.getSizeInventory(); i++) {
            ItemStack stack = station.getStackInSlot(i);
            boolean allowedPile = LiquidContainers.isPile(stack) && stack.stackSize <= LiquidContainers.MOST_PER_SLOT;
            if (allowedPile) add(stack, stack.stackSize);
            else add(stack);
        }
    }

    void add(ItemStack stack) {
        if (stack == null) return;
        if (stack.stackSize <= 0) throw new AssertionError("a stack without contents: " + Stacks.text(stack));
        if (stack.stackSize > stack.getMaxStackSize()) {
            throw new AssertionError("stack too large: " + Stacks.text(stack));
        }
        add(stack, stack.stackSize);
    }

    private void add(ItemStack stack, int amount) {
        int gold = gold(stack);
        if (gold > 0) counts.merge("gold", gold * amount, Integer::sum);
        else counts.merge(Stacks.name(stack), amount, Integer::sum);
    }

    void add(Map<String, Integer> others) {
        others.forEach((what, amount) -> counts.merge(what, amount, Integer::sum));
    }

    /** This many nuggets are in it, 0 = no gold. */
    static int gold(ItemStack stack) {
        if (stack == null) return 0;
        if (stack.getItem() == Items.gold_nugget) return 1;
        if (stack.getItem() == Items.gold_ingot) return 9;
        return stack.getItem() == Item.getItemFromBlock(Blocks.gold_block) ? 81 : 0;
    }
}
