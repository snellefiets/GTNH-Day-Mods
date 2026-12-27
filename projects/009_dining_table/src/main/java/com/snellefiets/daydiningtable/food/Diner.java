package com.snellefiets.daydiningtable.food;

import java.util.List;

import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;

import org.jetbrains.annotations.Nullable;

/** Whoever eats at the table, as the {@link Meal} sees them. That way a meal can be tested without player and world. */
interface Diner {

    /** In ticks. */
    long time();

    boolean isHungry();

    /** Filled half drumsticks. */
    int hunger();

    List<Dish> menu(IInventory table);

    /** Returns how many ticks the bite takes, 0 or less if a mod forbids it. */
    int startBite(ItemStack bite);

    void playChewingSound(ItemStack bite);

    /** Returns what remains of the bite, such as an empty bowl. */
    @Nullable
    ItemStack swallow(ItemStack bite);

    void takeLeftover(ItemStack leftover);
}
