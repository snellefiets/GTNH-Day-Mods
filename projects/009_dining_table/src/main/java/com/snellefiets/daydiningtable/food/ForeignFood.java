package com.snellefiets.daydiningtable.food;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import com.snellefiets.daydiningtable.DayDiningTable;

/** Every call into the food of another mod goes through here. If the food fails, the world keeps running. */
final class ForeignFood {

    private static final Set<String> REPORTED = ConcurrentHashMap.newKeySet();

    private ForeignFood() {}

    /** @param otherwise The answer if the food fails */
    static <T> T ask(ItemStack food, T otherwise, Supplier<T> question) {
        try {
            return question.get();
        } catch (RuntimeException | LinkageError error) {
            reportOnce(food, error);
            return otherwise;
        }
    }

    private static void reportOnce(ItemStack food, Throwable error) {
        String name = Item.itemRegistry.getNameForObject(food.getItem());
        if (REPORTED.add(name)) DayDiningTable.LOG.error("The food " + name + " failed at the dining table", error);
    }
}
