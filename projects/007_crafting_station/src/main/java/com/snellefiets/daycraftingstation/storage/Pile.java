package com.snellefiets.daycraftingstation.storage;

import net.minecraft.item.ItemStack;

/** Any amount of one item, also more than fits into a stack. */
public final class Pile {

    /** Its own amount means nothing. */
    public final ItemStack item;
    public final long amount;

    public Pile(ItemStack item, long amount) {
        this.item = item;
        this.amount = amount;
    }

    boolean isSame(Pile other) {
        return amount == other.amount && ItemKind.isSame(item, other.item);
    }
}
