package com.snellefiets.daycraftingstation.client.recipe;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import net.minecraft.item.ItemStack;

import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.IRecipeHandler;
import codechicken.nei.recipe.StackInfo;

/** Reads from NEI what a recipe needs. */
final class RecipeNeeds {

    private RecipeNeeds() {}

    static List<NeededItem> of(IRecipeHandler recipes, int recipe) {
        Needs needs = new Needs();
        List<PositionedStack> ingredients = new ArrayList<>(recipes.getIngredientStacks(recipe));
        // NEI names them column by column
        ingredients.sort(
            Comparator.comparingInt((PositionedStack stack) -> stack.rely)
                .thenComparingInt(stack -> stack.relx));
        for (PositionedStack ingredient : ingredients) {
            if (!isItem(ingredient)) continue;
            needs.add(new NeededItem(ingredient.items, () -> ingredient.item, amount(ingredient)));
        }
        return needs.items();
    }

    private static boolean isItem(PositionedStack ingredient) {
        if (ingredient.item == null || ingredient instanceof PositionedStack.Tank) return false;
        return !StackInfo.isFluidDisplayItem(ingredient.item);
    }

    /** What a machine needs but does not use up has the amount 0. */
    private static int amount(PositionedStack ingredient) {
        ItemStack first = ingredient.items[0];
        return Math.max(1, first.stackSize);
    }
}
