package com.snellefiets.daycraftingstation.client.recipe;

import java.awt.Point;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;

import org.jetbrains.annotations.Nullable;

import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.GuiRecipe;

/** The ingredient under the mouse. A recipe often accepts more than the one item it shows right now. */
final class PointedIngredient {

    private PointedIngredient() {}

    /** Everything that fits in this place, null if there is no ingredient under the mouse. */
    @Nullable
    static ItemStack[] choices(GuiContainer window, int mouseX, int mouseY) {
        if (!(window instanceof GuiRecipe<?>recipes)) return null;
        NeededItem inList = NeedsList.INSTANCE.at(window, mouseX, mouseY);
        if (inList != null) return inList.choices;
        for (int recipe : PageRecipes.visible(recipes)) {
            Point mouse = recipes.getRecipeMousePosition(recipe);
            for (PositionedStack ingredient : recipes.getHandler()
                .getIngredientStacks(recipe)) {
                if (ingredient.contains(mouse.x, mouse.y)) return ingredient.items;
            }
        }
        return null;
    }
}
