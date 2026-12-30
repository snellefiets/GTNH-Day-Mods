package com.snellefiets.daydiningtable.food;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/** Eats what the test tells it to. Every food gives one point unless told otherwise. */
final class FakeDiner implements Diner {

    static final int BITE_TICKS = 32;

    long now = 100;
    int hunger;
    int chewingSounds;
    Item forbidden;
    /** After so many bites a food gives one point less. */
    int bitesUntilTired = Integer.MAX_VALUE;
    /** What AppleCore promises. */
    final Map<Item, Integer> points = new HashMap<>();
    /** Food that breaks the promise. */
    final List<Item> withoutEffect = new ArrayList<>();
    final Map<Item, ItemStack> leftovers = new HashMap<>();
    final List<ItemStack> taken = new ArrayList<>();
    final List<Item> swallowed = new ArrayList<>();

    @Override
    public long time() {
        return now;
    }

    @Override
    public boolean isHungry() {
        return hunger < Chooser.FULL;
    }

    @Override
    public int hunger() {
        return hunger;
    }

    @Override
    public List<Dish> menu(IInventory table) {
        List<Dish> menu = new ArrayList<>();
        for (int slot = 0; slot < table.getSizeInventory(); slot++) {
            ItemStack stack = table.getStackInSlot(slot);
            if (stack != null) menu.add(new Dish(slot, pointsOf(stack), fullPointsOf(stack), Familiarity.UNKNOWN));
        }
        return menu;
    }

    private int pointsOf(ItemStack stack) {
        boolean tiredOfIt = Collections.frequency(swallowed, stack.getItem()) >= bitesUntilTired;
        return fullPointsOf(stack) - (tiredOfIt ? 1 : 0);
    }

    private int fullPointsOf(ItemStack stack) {
        return points.getOrDefault(stack.getItem(), 1);
    }

    @Override
    public int startBite(ItemStack bite) {
        return bite.getItem() == forbidden ? -1 : BITE_TICKS;
    }

    @Override
    public void playChewingSound(ItemStack bite) {
        chewingSounds++;
    }

    @Override
    public ItemStack swallow(ItemStack bite) {
        if (!withoutEffect.contains(bite.getItem())) hunger = Math.min(Chooser.FULL, hunger + pointsOf(bite));
        swallowed.add(bite.getItem());
        return ItemStack.copyItemStack(leftovers.get(bite.getItem()));
    }

    @Override
    public void takeLeftover(ItemStack leftover) {
        taken.add(leftover);
    }
}
