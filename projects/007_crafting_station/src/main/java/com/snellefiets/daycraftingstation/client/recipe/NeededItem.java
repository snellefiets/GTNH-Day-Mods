package com.snellefiets.daycraftingstation.client.recipe;

import java.util.function.Supplier;

import net.minecraft.item.ItemStack;

import com.snellefiets.daycraftingstation.storage.ItemKind;

/** An ingredient of a recipe, no matter in how many places it is needed. */
final class NeededItem {

    /** Everything that fits. */
    final ItemStack[] choices;
    /** The one that the recipe shows right now. It changes. */
    final Supplier<ItemStack> picture;
    final int amount;

    NeededItem(ItemStack[] choices, Supplier<ItemStack> picture, int amount) {
        this.choices = choices;
        this.picture = picture;
        this.amount = amount;
    }

    NeededItem plus(NeededItem other) {
        return new NeededItem(choices, picture, amount + other.amount);
    }

    /** Does the same fit there? */
    boolean isSameIngredient(NeededItem other) {
        if (choices.length != other.choices.length) return false;
        for (int i = 0; i < choices.length; i++) {
            if (choices[i] == null || other.choices[i] == null) return false;
            if (!ItemKind.isSame(choices[i], other.choices[i])) return false;
        }
        return true;
    }
}
